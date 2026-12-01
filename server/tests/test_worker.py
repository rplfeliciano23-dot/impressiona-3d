import hashlib
import json
import zipfile
from pathlib import Path

from app.storage import Settings, Storage
from app.worker import WorkerReconstrucao


class FakeColmap:
    def executar(self, source, output, mode, cancel_event=None):
        output.mkdir(parents=True, exist_ok=True)
        artifacts = {
            "sparse.ply": b"ply sparse",
            "cameras.json": b'{"cameras":[]}',
            "reconstruction.json": b'{"registeredImages":3,"sparsePoints":5}',
        }
        for name, data in artifacts.items():
            (output / name).write_bytes(data)
        class Result:
            modo = mode
            cameras_registradas = 3
            pontos_esparsos = 5
            dense_disponivel = False
            dense_ply = None
        return Result()


def prepare_job(tmp_path):
    store = Storage(Settings(data_dir=tmp_path))
    photo = b"\xff\xd8\xfffakejpeg"
    digest = hashlib.sha256(photo).hexdigest()
    manifest = {"schemaVersion": 1, "photos": [
        {"name": f"images/{i}.jpg", "sha256": digest, "width": 100, "height": 100}
        for i in range(3)
    ]}
    job_id, token = store.create_job({
        "projectId": "project", "packageSizeBytes": 100, "packageSha256": "0" * 64,
        "chunkCount": 1, "manifest": manifest,
    })
    package = store.job_dir(job_id) / "capture.zip"
    with zipfile.ZipFile(package, "w") as archive:
        for i in range(3):
            archive.writestr(f"images/{i}.jpg", photo)
        archive.writestr("manifest.json", json.dumps(manifest))
    store.set_state(job_id, "queued", "Pacote validado", 0)
    return store, job_id, token


def test_worker_claims_job_and_publishes_verified_point_cloud_bundle(tmp_path):
    store, job_id, _ = prepare_job(tmp_path)
    worker = WorkerReconstrucao(store, FakeColmap())
    assert worker.run_pending_once() is True
    job = store.get_job(job_id)
    assert job["state"] == "completed"
    assert job["progress"] == 100
    result = store.job_dir(job_id) / "result.zip"
    assert result.is_file()
    with zipfile.ZipFile(result) as archive:
        names = set(archive.namelist())
        assert {"sparse.ply", "cameras.json", "reconstruction.json", "result-manifest.json"} <= names
        metadata = json.loads(archive.read("result-manifest.json"))
        assert metadata["printableMesh"] is False
        assert metadata["artifactType"] == "point_cloud"


def test_worker_marks_failure_without_claiming_completion(tmp_path):
    store, job_id, _ = prepare_job(tmp_path)
    class BrokenColmap:
        def executar(self, *args, **kwargs):
            raise RuntimeError("simulated engine failure")
    worker = WorkerReconstrucao(store, BrokenColmap())
    assert worker.run_pending_once() is True
    job = store.get_job(job_id)
    assert job["state"] == "failed"
    assert "simulated engine failure" in job["message"]
    assert not (store.job_dir(job_id) / "result.zip").exists()



def test_worker_does_not_publish_result_if_job_is_canceled_mid_run(tmp_path):
    store, job_id, _ = prepare_job(tmp_path)
    class CancelingColmap(FakeColmap):
        def executar(self, source, output, mode, cancel_event=None):
            result = super().executar(source, output, mode, cancel_event)
            store.transition_job(job_id, "processing", "canceled", "Cancelado pelo usuário")
            return result
    worker = WorkerReconstrucao(store, CancelingColmap())
    assert worker.run_pending_once() is True
    assert store.get_job(job_id)["state"] == "canceled"
    assert not (store.job_dir(job_id) / "result.zip").exists()
