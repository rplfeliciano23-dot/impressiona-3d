import hashlib
import io
import json
import zipfile

from fastapi.testclient import TestClient

from app.main import app
from app.storage import Settings, Storage


def make_client(tmp_path):
    settings = Settings(data_dir=tmp_path, max_package_bytes=32 * 1024 * 1024)
    storage = Storage(settings)
    app.state.storage = storage
    return TestClient(app), storage


def valid_package():
    buffer = io.BytesIO()
    photos = []
    with zipfile.ZipFile(buffer, "w", zipfile.ZIP_DEFLATED) as archive:
        for i in range(3):
            name = f"images/{i}.jpg"
            content = bytes([255, 216, 255]) + f"photo-{i}".encode()
            archive.writestr(name, content)
            photos.append({"name": name, "sha256": hashlib.sha256(content).hexdigest(),
                           "width": 100, "height": 100})
        archive.writestr("manifest.json", json.dumps({"schemaVersion": 1, "photos": photos}))
    return buffer.getvalue(), {"schemaVersion": 1, "photos": photos}


def valid_manifest():
    return valid_package()[1]


def create_job(client, payload=None, data=None):
    if data is None:
        data, manifest = valid_package()
    else:
        manifest = valid_manifest()
    payload = payload or {
        "projectId": "project-1", "schemaVersion": 1, "packageName": "capture.zip",
        "packageSizeBytes": len(data), "packageSha256": hashlib.sha256(data).hexdigest(),
        "chunkCount": 1, "manifest": manifest
    }
    return client.post("/api/v1/jobs", json=payload), data, payload


def test_create_job_returns_single_task_token_and_chunk_size(tmp_path):
    client, storage = make_client(tmp_path)
    response, _, _ = create_job(client)
    assert response.status_code == 201
    body = response.json()
    assert body["jobId"]
    assert body["uploadToken"]
    assert body["chunkSizeBytes"] == 8 * 1024 * 1024
    assert body["receivedChunks"] == []
    assert "uploadToken" not in storage.get_job(body["jobId"])


def test_rejects_package_with_too_few_photos(tmp_path):
    client, _ = make_client(tmp_path)
    payload = {
        "projectId": "p", "schemaVersion": 1, "packageName": "x.zip",
        "packageSizeBytes": 100, "packageSha256": "a" * 64, "chunkCount": 1,
        "manifest": {"schemaVersion": 1, "photos": [{"name": "a.jpg"}, {"name": "b.jpg"}]}
    }
    assert client.post("/api/v1/jobs", json=payload).status_code == 422


def test_rejects_wrong_token_and_wrong_chunk_hash(tmp_path):
    client, _ = make_client(tmp_path)
    response, data, _ = create_job(client)
    job = response.json()["jobId"]
    digest = hashlib.sha256(data).hexdigest()
    wrong_token = client.put(f"/api/v1/jobs/{job}/chunks/0", content=data,
                             headers={"Authorization": "Bearer wrong", "X-Chunk-SHA256": digest})
    assert wrong_token.status_code == 401
    token = response.json()["uploadToken"]
    wrong_hash = client.put(f"/api/v1/jobs/{job}/chunks/0", content=data,
                            headers={"Authorization": f"Bearer {token}", "X-Chunk-SHA256": "0" * 64})
    assert wrong_hash.status_code == 422


def test_chunk_upload_is_idempotent_and_completion_checks_package_hash(tmp_path):
    client, _ = make_client(tmp_path)
    response, data, payload = create_job(client)
    job, token = response.json()["jobId"], response.json()["uploadToken"]
    headers = {"Authorization": f"Bearer {token}", "X-Chunk-SHA256": hashlib.sha256(data).hexdigest()}
    url = f"/api/v1/jobs/{job}/chunks/0"
    assert client.put(url, content=data, headers=headers).status_code == 204
    assert client.put(url, content=data, headers=headers).status_code == 204
    conflict = b"z" * len(data)
    conflict_headers = {"Authorization": f"Bearer {token}",
                        "X-Chunk-SHA256": hashlib.sha256(conflict).hexdigest()}
    assert client.put(url, content=conflict, headers=conflict_headers).status_code == 409
    status = client.get(f"/api/v1/jobs/{job}", headers={"Authorization": f"Bearer {token}"})
    assert status.json()["receivedChunks"] == [0]
    assert client.post(f"/api/v1/jobs/{job}/complete", json={"packageSha256": "f" * 64},
                       headers={"Authorization": f"Bearer {token}"}).status_code == 422
    assert client.post(f"/api/v1/jobs/{job}/complete", json={"packageSha256": payload["packageSha256"]},
                       headers={"Authorization": f"Bearer {token}"}).status_code == 202


def test_rejects_missing_chunk_and_invalid_index(tmp_path):
    client, _ = make_client(tmp_path)
    response, _, payload = create_job(client)
    job, token = response.json()["jobId"], response.json()["uploadToken"]
    auth = {"Authorization": f"Bearer {token}"}
    assert client.put(f"/api/v1/jobs/{job}/chunks/1", content=b"x", headers=auth).status_code == 404
    assert client.post(f"/api/v1/jobs/{job}/complete", json={"packageSha256": payload["packageSha256"]},
                       headers=auth).status_code == 409


def test_package_limit_is_enforced(tmp_path):
    client, _ = make_client(tmp_path)
    payload = {
        "projectId": "p", "schemaVersion": 1, "packageName": "x.zip",
        "packageSizeBytes": 40 * 1024 * 1024, "packageSha256": "a" * 64,
        "chunkCount": 5, "manifest": valid_manifest()
    }
    assert client.post("/api/v1/jobs", json=payload).status_code == 413


def test_complete_rejects_zip_traversal(tmp_path):
    client, _ = make_client(tmp_path)
    buffer = io.BytesIO()
    with zipfile.ZipFile(buffer, "w") as archive:
        archive.writestr("../escape.txt", "bad")
    data = buffer.getvalue()
    payload = {
        "projectId": "p", "schemaVersion": 1, "packageName": "capture.zip",
        "packageSizeBytes": len(data), "packageSha256": hashlib.sha256(data).hexdigest(),
        "chunkCount": 1, "manifest": valid_manifest()
    }
    response = client.post("/api/v1/jobs", json=payload)
    job, token = response.json()["jobId"], response.json()["uploadToken"]
    headers = {"Authorization": f"Bearer {token}", "X-Chunk-SHA256": hashlib.sha256(data).hexdigest()}
    assert client.put(f"/api/v1/jobs/{job}/chunks/0", content=data, headers=headers).status_code == 204
    completed = client.post(f"/api/v1/jobs/{job}/complete",
                            json={"packageSha256": payload["packageSha256"]},
                            headers={"Authorization": f"Bearer {token}"})
    assert completed.status_code == 422



def test_rejects_oversized_chunk_before_persisting_it(tmp_path):
    client, _ = make_client(tmp_path)
    response, data, _ = create_job(client)
    job, token = response.json()["jobId"], response.json()["uploadToken"]
    oversized = data + b"x"
    headers = {"Authorization": f"Bearer {token}",
               "X-Chunk-SHA256": hashlib.sha256(oversized).hexdigest()}
    assert client.put(f"/api/v1/jobs/{job}/chunks/0", content=oversized,
                      headers=headers).status_code == 413
