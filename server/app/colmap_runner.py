from __future__ import annotations

import json
import os
import shutil
import subprocess
import time
from dataclasses import asdict, dataclass
from pathlib import Path
from threading import Event
from typing import Callable, Sequence


class ColmapExecutionError(RuntimeError):
    """Falha controlada durante a execução do COLMAP."""


@dataclass(frozen=True)
class ResultadoColmap:
    modo: str
    cameras_registradas: int
    pontos_esparsos: int
    sparse_ply: str
    cameras_json: str
    reconstruction_json: str
    dense_disponivel: bool = False
    dense_ply: str | None = None

    def to_dict(self) -> dict:
        return asdict(self)


class ColmapRunner:
    """Executa COLMAP sem shell, com timeout, cancelamento e artefatos verificados."""

    def __init__(
        self,
        binary: str = "colmap",
        timeout_seconds: int = 6 * 60 * 60,
        gpu_detector: Callable[[], bool] | None = None,
        popen_factory: Callable = subprocess.Popen,
        poll_interval: float = 0.2,
    ):
        self.binary = binary
        self.timeout_seconds = timeout_seconds
        self.gpu_detector = gpu_detector or self._detect_cuda_gpu
        self.popen_factory = popen_factory
        self.poll_interval = poll_interval

    @staticmethod
    def _detect_cuda_gpu() -> bool:
        # A presença da GPU não prova que o binário COLMAP foi compilado com CUDA.
        # Exigimos uma confirmação explícita do ambiente após a validação da imagem.
        if os.environ.get("IMPRESSIONA_COLMAP_CUDA", "").lower() not in {"1", "true", "yes"}:
            return False
        nvidia_smi = shutil.which("nvidia-smi")
        if not nvidia_smi:
            return False
        try:
            result = subprocess.run(
                [nvidia_smi, "-L"], capture_output=True, text=True, timeout=5, check=False
            )
            return result.returncode == 0 and bool(result.stdout.strip())
        except (OSError, subprocess.TimeoutExpired):
            return False

    def _resolve_binary(self) -> str:
        if Path(self.binary).is_file():
            return str(Path(self.binary).resolve())
        resolved = shutil.which(self.binary)
        if not resolved:
            raise ColmapExecutionError(
                "Binário COLMAP não encontrado. Instale COLMAP 4.2.1 ou configure o caminho."
            )
        return resolved

    def _run(
        self,
        binary: str,
        arguments: Sequence[str],
        stage: str,
        cancel_event: Event | None,
    ) -> None:
        if cancel_event and cancel_event.is_set():
            raise ColmapExecutionError("Reconstrução cancelada antes da etapa: " + stage)
        command = [binary, *map(str, arguments)]
        try:
            process = self.popen_factory(
                command, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True
            )
        except OSError as exc:
            raise ColmapExecutionError(f"Não foi possível iniciar COLMAP em {stage}: {exc}") from exc

        started = time.monotonic()
        while True:
            if cancel_event and cancel_event.is_set():
                process.terminate()
                try:
                    process.communicate(timeout=3)
                except subprocess.TimeoutExpired:
                    process.kill()
                    process.communicate()
                raise ColmapExecutionError("Reconstrução cancelada durante a etapa: " + stage)

            elapsed = time.monotonic() - started
            if elapsed > self.timeout_seconds:
                process.kill()
                process.communicate()
                raise ColmapExecutionError(f"Tempo limite excedido na etapa COLMAP: {stage}")

            try:
                _, stderr = process.communicate(timeout=self.poll_interval)
                break
            except subprocess.TimeoutExpired:
                continue

        if process.returncode != 0:
            detail = (stderr or "").strip().splitlines()[-1:] or ["sem detalhe"]
            raise ColmapExecutionError(
                f"COLMAP falhou na etapa {stage} (código {process.returncode}): {detail[0][:400]}"
            )

    @staticmethod
    def _parse_model_text(model_text: Path) -> tuple[list[dict], int, int]:
        cameras_file = model_text / "cameras.txt"
        images_file = model_text / "images.txt"
        points_file = model_text / "points3D.txt"
        if not all(path.is_file() for path in (cameras_file, images_file, points_file)):
            raise ColmapExecutionError("COLMAP não gerou todos os metadados TXT do modelo esparso.")

        cameras: list[dict] = []
        for line in cameras_file.read_text(encoding="utf-8").splitlines():
            line = line.strip()
            if not line or line.startswith("#"):
                continue
            parts = line.split()
            if len(parts) < 5:
                continue
            cameras.append({
                "id": int(parts[0]), "model": parts[1],
                "width": int(parts[2]), "height": int(parts[3]),
                "parameters": [float(value) for value in parts[4:]],
            })

        registered_images = 0
        for line in images_file.read_text(encoding="utf-8").splitlines():
            line = line.strip()
            if not line or line.startswith("#"):
                continue
            parts = line.split()
            if len(parts) >= 10:
                try:
                    int(parts[0])
                    int(parts[8])
                except ValueError:
                    continue
                registered_images += 1

        points = 0
        for line in points_file.read_text(encoding="utf-8").splitlines():
            line = line.strip()
            if not line or line.startswith("#"):
                continue
            points += 1
        return cameras, registered_images, points

    def executar(
        self,
        diretorio_entrada: Path,
        diretorio_saida: Path,
        modo: str,
        cancel_event: Event | None = None,
    ) -> ResultadoColmap:
        if modo not in {"sparse", "dense"}:
            raise ColmapExecutionError("Modo inválido. Use 'sparse' ou 'dense'.")
        source = Path(diretorio_entrada).resolve()
        output = Path(diretorio_saida).resolve()
        images = source / "images"
        if not images.is_dir() or not any(item.is_file() for item in images.iterdir()):
            raise ColmapExecutionError("Diretório de entrada não contém imagens em images/.")
        gpu_available = bool(self.gpu_detector())
        if modo == "dense" and not gpu_available:
            raise ColmapExecutionError(
                "O modo dense exige GPU NVIDIA com CUDA compatível e runtime configurado."
            )

        output.mkdir(parents=True, exist_ok=True)
        database = output / "database.db"
        sparse_dir = output / "sparse"
        sparse_dir.mkdir(parents=True, exist_ok=True)
        binary = self._resolve_binary()

        self._run(binary, [
            "feature_extractor", "--database_path", database, "--image_path", images,
            "--ImageReader.single_camera", "1", "--SiftExtraction.use_gpu", "0",
        ], "feature_extractor", cancel_event)
        self._run(binary, [
            "exhaustive_matcher", "--database_path", database,
            "--SiftMatching.use_gpu", "0",
        ], "exhaustive_matcher", cancel_event)
        self._run(binary, [
            "mapper", "--database_path", database, "--image_path", images,
            "--output_path", sparse_dir,
        ], "mapper", cancel_event)

        models = sorted(
            (item for item in sparse_dir.iterdir() if item.is_dir() and item.name.isdigit()),
            key=lambda item: int(item.name),
        )
        if not models:
            raise ColmapExecutionError(
                "COLMAP não produziu modelo esparso. As fotos podem não ter sobreposição suficiente."
            )
        model = models[0]
        sparse_ply = output / "sparse.ply"
        model_text = output / "model_text"
        self._run(binary, [
            "model_converter", "--input_path", model, "--output_path", sparse_ply,
            "--output_type", "PLY",
        ], "model_converter_ply", cancel_event)
        self._run(binary, [
            "model_converter", "--input_path", model, "--output_path", model_text,
            "--output_type", "TXT",
        ], "model_converter_txt", cancel_event)
        if not sparse_ply.is_file() or sparse_ply.stat().st_size == 0:
            raise ColmapExecutionError("COLMAP não gerou o arquivo sparse.ply.")

        cameras, registered_images, points = self._parse_model_text(model_text)
        if registered_images == 0 or points == 0:
            raise ColmapExecutionError("Modelo esparso sem câmeras registradas ou pontos 3D.")

        cameras_json = output / "cameras.json"
        reconstruction_json = output / "reconstruction.json"
        cameras_json.write_text(
            json.dumps({"cameras": cameras}, ensure_ascii=False, indent=2), encoding="utf-8"
        )
        reconstruction = {
            "engine": "COLMAP", "mode": modo, "registeredImages": registered_images,
            "sparsePoints": points, "modelDirectory": model.name,
        }
        reconstruction_json.write_text(
            json.dumps(reconstruction, ensure_ascii=False, indent=2), encoding="utf-8"
        )

        dense_ply: Path | None = None
        if modo == "dense":
            dense_workspace = output / "dense_workspace"
            self._run(binary, [
                "image_undistorter", "--image_path", images, "--input_path", model,
                "--output_path", dense_workspace, "--output_type", "COLMAP",
            ], "image_undistorter", cancel_event)
            self._run(binary, [
                "patch_match_stereo", "--workspace_path", dense_workspace,
                "--workspace_format", "COLMAP", "--PatchMatchStereo.geom_consistency", "true",
            ], "patch_match_stereo", cancel_event)
            dense_ply = output / "dense.ply"
            self._run(binary, [
                "stereo_fusion", "--workspace_path", dense_workspace,
                "--workspace_format", "COLMAP", "--input_type", "geometric",
                "--output_path", dense_ply,
            ], "stereo_fusion", cancel_event)
            if not dense_ply.is_file() or dense_ply.stat().st_size == 0:
                raise ColmapExecutionError("COLMAP não gerou dense.ply.")
            reconstruction["densePointCloud"] = True
            reconstruction_json.write_text(
                json.dumps(reconstruction, ensure_ascii=False, indent=2), encoding="utf-8"
            )

        return ResultadoColmap(
            modo=modo, cameras_registradas=registered_images, pontos_esparsos=points,
            sparse_ply=str(sparse_ply), cameras_json=str(cameras_json),
            reconstruction_json=str(reconstruction_json),
            dense_disponivel=dense_ply is not None,
            dense_ply=str(dense_ply) if dense_ply else None,
        )
