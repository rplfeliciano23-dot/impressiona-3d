import json
import subprocess
from pathlib import Path
from threading import Event

import pytest

from app.colmap_runner import ColmapRunner, ColmapExecutionError


class FakeProcess:
    def __init__(self, command, **kwargs):
        self.command = command
        self.returncode = None
        self.stdout = iter([])
        self.stderr = iter([])
        self.terminated = False

    def communicate(self, timeout=None):
        if self.terminated:
            self.returncode = -15
            raise subprocess.TimeoutExpired(self.command, timeout)
        self.returncode = 0
        args = self.command
        if "mapper" in args:
            output = Path(args[args.index("--output_path") + 1]) / "0"
            output.mkdir(parents=True, exist_ok=True)
            (output / "cameras.txt").write_text("1 PINHOLE 640 480 500 500 320 240\n")
            (output / "images.txt").write_text("1 1 0 0 0 0 0 0 1 image.jpg\n\n")
            (output / "points3D.txt").write_text("1 0 0 0 255 255 255 0.1\n")
        if "model_converter" in args:
            output = Path(args[args.index("--output_path") + 1])
            if args[args.index("--output_type") + 1] == "TXT":
                output.mkdir(parents=True, exist_ok=True)
                (output / "cameras.txt").write_text("1 PINHOLE 640 480 500 500 320 240\n")
                (output / "images.txt").write_text("1 1 0 0 0 0 0 0 1 image.jpg\n\n")
                (output / "points3D.txt").write_text("1 0 0 0 255 255 255 0.1\n")
            else:
                output.parent.mkdir(parents=True, exist_ok=True)
                output.write_text("ply\nformat ascii 1.0\nelement vertex 1\nend_header\n0 0 0\n")
        if "image_undistorter" in args:
            output = Path(args[args.index("--output_path") + 1])
            output.mkdir(parents=True, exist_ok=True)
        if "stereo_fusion" in args:
            output = Path(args[args.index("--output_path") + 1])
            output.write_text("ply\nformat ascii 1.0\nelement vertex 1\nend_header\n0 0 0\n")
        return ("", "")

    def poll(self):
        return self.returncode

    def terminate(self):
        self.terminated = True

    def kill(self):
        self.terminated = True


def prepare_input(tmp_path):
    source = tmp_path / "input"
    (source / "images").mkdir(parents=True)
    (source / "images" / "image.jpg").write_bytes(b"fake-jpeg")
    return source


def runner(monkeypatch, gpu=False):
    monkeypatch.setattr("app.colmap_runner.shutil.which", lambda _: "/usr/bin/colmap")
    return ColmapRunner(binary="colmap", timeout_seconds=5,
                        gpu_detector=lambda: gpu,
                        popen_factory=FakeProcess)


def test_sparse_pipeline_runs_cpu_and_emits_required_artifacts(tmp_path, monkeypatch):
    source = prepare_input(tmp_path)
    output = tmp_path / "out"
    result = runner(monkeypatch).executar(source, output, "sparse")

    assert result.modo == "sparse"
    assert result.dense_disponivel is False
    assert result.cameras_registradas == 1
    assert result.pontos_esparsos == 1
    assert (output / "sparse.ply").is_file()
    assert json.loads((output / "cameras.json").read_text())["cameras"][0]["model"] == "PINHOLE"
    assert json.loads((output / "reconstruction.json").read_text())["registeredImages"] == 1


def test_sparse_pipeline_disables_sift_gpu(monkeypatch, tmp_path):
    commands = []
    class CapturingFake(FakeProcess):
        def __init__(self, command, **kwargs):
            commands.append(command)
            super().__init__(command, **kwargs)
    monkeypatch.setattr("app.colmap_runner.shutil.which", lambda _: "/usr/bin/colmap")
    engine = ColmapRunner(binary="colmap", gpu_detector=lambda: False,
                           popen_factory=CapturingFake)
    engine.executar(prepare_input(tmp_path), tmp_path / "out", "sparse")
    feature = next(command for command in commands if "feature_extractor" in command)
    assert "--SiftExtraction.use_gpu" in feature
    assert feature[feature.index("--SiftExtraction.use_gpu") + 1] == "0"


def test_missing_colmap_binary_fails_clearly(monkeypatch, tmp_path):
    monkeypatch.setattr("app.colmap_runner.shutil.which", lambda _: None)
    engine = ColmapRunner(binary="colmap")
    with pytest.raises(ColmapExecutionError, match="não encontrado"):
        engine.executar(prepare_input(tmp_path), tmp_path / "out", "sparse")


def test_dense_mode_requires_cuda_gpu(monkeypatch, tmp_path):
    engine = runner(monkeypatch, gpu=False)
    with pytest.raises(ColmapExecutionError, match="CUDA"):
        engine.executar(prepare_input(tmp_path), tmp_path / "out", "dense")


def test_dense_mode_runs_when_gpu_is_available(monkeypatch, tmp_path):
    engine = runner(monkeypatch, gpu=True)
    result = engine.executar(prepare_input(tmp_path), tmp_path / "out", "dense")
    assert result.modo == "dense"
    assert result.dense_disponivel is True
    assert (tmp_path / "out" / "dense.ply").is_file()


def test_nonzero_exit_code_fails(monkeypatch, tmp_path):
    class FailedProcess(FakeProcess):
        def communicate(self, timeout=None):
            self.returncode = 2
            return ("", "COLMAP failed")
    monkeypatch.setattr("app.colmap_runner.shutil.which", lambda _: "/usr/bin/colmap")
    engine = ColmapRunner(binary="colmap", popen_factory=FailedProcess)
    with pytest.raises(ColmapExecutionError, match="código 2"):
        engine.executar(prepare_input(tmp_path), tmp_path / "out", "sparse")


def test_missing_sparse_artifact_fails(monkeypatch, tmp_path):
    class NoMapperOutput(FakeProcess):
        def communicate(self, timeout=None):
            if "mapper" in self.command:
                self.returncode = 0
                return ("", "")
            return super().communicate(timeout)
    monkeypatch.setattr("app.colmap_runner.shutil.which", lambda _: "/usr/bin/colmap")
    engine = ColmapRunner(binary="colmap", popen_factory=NoMapperOutput)
    with pytest.raises(ColmapExecutionError, match="modelo esparso"):
        engine.executar(prepare_input(tmp_path), tmp_path / "out", "sparse")


def test_cancel_event_stops_before_starting_next_command(monkeypatch, tmp_path):
    calls = []
    class CancelAfterFirst(FakeProcess):
        def communicate(self, timeout=None):
            result = super().communicate(timeout)
            cancel.set()
            return result
    cancel = Event()
    monkeypatch.setattr("app.colmap_runner.shutil.which", lambda _: "/usr/bin/colmap")
    engine = ColmapRunner(binary="colmap", popen_factory=CancelAfterFirst)
    with pytest.raises(ColmapExecutionError, match="cancelada"):
        engine.executar(prepare_input(tmp_path), tmp_path / "out", "sparse", cancel_event=cancel)



def test_timeout_kills_stalled_colmap_process(monkeypatch, tmp_path):
    class StalledProcess(FakeProcess):
        def communicate(self, timeout=None):
            if self.terminated:
                return ("", "")
            raise subprocess.TimeoutExpired(self.command, timeout)
        def kill(self):
            self.terminated = True
            self.returncode = -9
    monkeypatch.setattr("app.colmap_runner.shutil.which", lambda _: "/usr/bin/colmap")
    engine = ColmapRunner(binary="colmap", timeout_seconds=0.01,
                          poll_interval=0.001, popen_factory=StalledProcess)
    with pytest.raises(ColmapExecutionError, match="Tempo limite"):
        engine.executar(prepare_input(tmp_path), tmp_path / "out", "sparse")
