from __future__ import annotations

import hashlib
import json
import os
import shutil
import time
import zipfile
from pathlib import Path, PurePosixPath
from typing import Protocol

from .colmap_runner import ColmapRunner
from .storage import Settings, Storage


class Reconstrutor(Protocol):
    def executar(self, diretorio_entrada: Path, diretorio_saida: Path, modo: str,
                 cancel_event=None):
        ...


class JobCancellationSignal:
    """Sinal consultável entre processos: o worker observa cancelamento no SQLite."""

    def __init__(self, storage: Storage, job_id: str):
        self.storage = storage
        self.job_id = job_id

    def is_set(self) -> bool:
        job = self.storage.get_job(self.job_id)
        return job is None or job["state"] == "canceled"


class WorkerReconstrucao:
    def __init__(self, storage: Storage, runner: Reconstrutor, modo: str = "sparse"):
        if modo not in {"sparse", "dense"}:
            raise ValueError("O modo do worker deve ser sparse ou dense.")
        self.storage = storage
        self.runner = runner
        self.modo = modo

    @staticmethod
    def _sha256(path: Path) -> str:
        digest = hashlib.sha256()
        with path.open("rb") as stream:
            for block in iter(lambda: stream.read(1024 * 1024), b""):
                digest.update(block)
        return digest.hexdigest()

    @staticmethod
    def _copy_verified(archive: zipfile.ZipFile, name: str, target: Path, expected_hash: str):
        pure = PurePosixPath(name)
        if (pure.is_absolute() or len(pure.parts) != 2 or pure.parts[0] != "images"
                or pure.parts[1] in {"", ".", ".."} or "\\" in name):
            raise ValueError("Nome de imagem inválido no pacote.")
        target.parent.mkdir(parents=True, exist_ok=True)
        digest = hashlib.sha256()
        with archive.open(name, "r") as source, target.open("xb") as output:
            for block in iter(lambda: source.read(1024 * 1024), b""):
                digest.update(block)
                output.write(block)
        if digest.hexdigest() != expected_hash:
            target.unlink(missing_ok=True)
            raise ValueError(f"Hash da imagem não confere: {pure.name}")
        with target.open("rb") as image:
            header = image.read(16)
        valid_image = (
            header.startswith(b"\xff\xd8\xff")
            or header.startswith(b"\x89PNG\r\n\x1a\n")
            or (header.startswith(b"RIFF") and header[8:12] == b"WEBP")
        )
        if not valid_image:
            target.unlink(missing_ok=True)
            raise ValueError(f"Formato de imagem não reconhecido: {pure.name}")

    def _prepare_input(self, job: dict, workspace: Path, cancel_signal=None) -> Path:
        package = self.storage.job_dir(job["id"]) / "capture.zip"
        input_dir = workspace / "input"
        images_dir = input_dir / "images"
        images_dir.mkdir(parents=True, exist_ok=True)
        expected_manifest = json.loads(job["manifest_json"])
        with zipfile.ZipFile(package, "r") as archive:
            raw_manifest = archive.read("manifest.json")
            manifest = json.loads(raw_manifest.decode("utf-8"))
            if manifest != expected_manifest:
                raise ValueError("O manifesto do ZIP não corresponde ao manifesto registrado.")
            photos = manifest.get("photos")
            if not isinstance(photos, list) or not 3 <= len(photos) <= 60:
                raise ValueError("Manifesto deve conter de 3 a 60 fotografias.")
            for photo in photos:
                if cancel_signal and cancel_signal.is_set():
                    raise RuntimeError("Reconstrução cancelada durante a preparação das imagens.")
                name = photo["name"]
                target = images_dir / PurePosixPath(name).name
                self._copy_verified(archive, name, target, photo["sha256"])
        return input_dir

    def _write_result(self, job_id: str, output_dir: Path, result) -> Path:
        names = ["sparse.ply", "cameras.json", "reconstruction.json"]
        if result.dense_disponivel and result.dense_ply:
            names.append("dense.ply")
        artifacts = []
        result_path = self.storage.job_dir(job_id) / "result.zip"
        manifest = {
            "schemaVersion": 1,
            "engine": "COLMAP 4.2.1",
            "artifactType": "point_cloud",
            "printableMesh": False,
            "mode": result.modo,
            "registeredImages": result.cameras_registradas,
            "sparsePoints": result.pontos_esparsos,
            "artifacts": [],
        }
        with zipfile.ZipFile(result_path, "w", compression=zipfile.ZIP_DEFLATED) as archive:
            for name in names:
                source = output_dir / name
                if not source.is_file() or source.stat().st_size == 0:
                    raise RuntimeError(f"Artefato obrigatório ausente: {name}")
                digest = self._sha256(source)
                archive.write(source, arcname=name)
                artifacts.append({
                    "name": name, "sizeBytes": source.stat().st_size, "sha256": digest
                })
            manifest["artifacts"] = artifacts
            archive.writestr(
                "result-manifest.json",
                json.dumps(manifest, ensure_ascii=False, indent=2),
            )
        return result_path

    def _process_claimed(self, job: dict) -> None:
        job_id = job["id"]
        workspace = self.storage.job_dir(job_id) / "processing"
        shutil.rmtree(workspace, ignore_errors=True)
        workspace.mkdir(mode=0o700, parents=True)
        signal = JobCancellationSignal(self.storage, job_id)
        try:
            if signal.is_set():
                return
            input_dir = self._prepare_input(job, workspace, signal)
            self.storage.transition_job(
                job_id, "processing", "processing", "Fotografias verificadas; iniciando COLMAP", 25
            )
            output_dir = workspace / "output"
            result = self.runner.executar(
                input_dir, output_dir, self.modo, cancel_event=signal
            )
            if signal.is_set():
                return
            if not self.storage.transition_job(
                job_id, "processing", "processing", "Validando artefatos da reconstrução", 90
            ):
                return
            self._write_result(job_id, output_dir, result)
            if signal.is_set():
                (self.storage.job_dir(job_id) / "result.zip").unlink(missing_ok=True)
                return
            completed = self.storage.transition_job(
                job_id, "processing", "completed",
                "Nuvem de pontos e metadados prontos; malha imprimível ainda não gerada", 100
            )
            if not completed:
                (self.storage.job_dir(job_id) / "result.zip").unlink(missing_ok=True)
        except Exception as exc:
            current = self.storage.get_job(job_id)
            if current and current["state"] == "processing":
                message = str(exc).replace("\n", " ")[:500] or "Falha sem detalhes"
                self.storage.transition_job(
                    job_id, "processing", "failed", message, current["progress"]
                )
        finally:
            shutil.rmtree(workspace, ignore_errors=True)

    def run_pending_once(self) -> bool:
        job = self.storage.claim_next_job()
        if not job:
            return False
        self._process_claimed(job)
        return True

    def process_job(self, job_id: str) -> bool:
        if not self.storage.claim_job(job_id):
            return False
        job = self.storage.get_job(job_id)
        if not job:
            return False
        self._process_claimed(job)
        return True

    def run_forever(self, poll_seconds: float = 2.0) -> None:
        last_cleanup = 0.0
        while True:
            now = time.monotonic()
            if now - last_cleanup >= 60:
                self.storage.purge_expired()
                last_cleanup = now
            if not self.run_pending_once():
                time.sleep(poll_seconds)


def main() -> None:
    data_dir = Path(os.environ.get("IMPRESSIONA_DATA_DIR", "./data"))
    mode = os.environ.get("IMPRESSIONA_COLMAP_MODE", "sparse").lower()
    storage = Storage(Settings(data_dir=data_dir))
    storage.requeue_interrupted_jobs()
    worker = WorkerReconstrucao(storage, ColmapRunner(), modo=mode)
    worker.run_forever()


if __name__ == "__main__":
    main()
