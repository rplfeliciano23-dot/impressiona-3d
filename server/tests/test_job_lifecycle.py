from fastapi.testclient import TestClient

from app.main import app
from app.storage import Settings, Storage


def make_client(tmp_path):
    storage = Storage(Settings(data_dir=tmp_path))
    app.state.storage = storage
    return TestClient(app), storage


def test_status_cancel_and_delete_are_scoped_to_job_token(tmp_path):
    client, storage = make_client(tmp_path)
    # Create through the API so the test exercises the public contract.
    payload = {
        "projectId": "p", "schemaVersion": 1, "packageName": "x.zip",
        "packageSizeBytes": 1024, "packageSha256": "a" * 64, "chunkCount": 1,
        "manifest": {"schemaVersion": 1, "photos": [
            {"name": f"images/{i}.jpg", "sha256": "b" * 64, "width": 10, "height": 10}
            for i in range(3)
        ]}
    }
    first = client.post("/api/v1/jobs", json=payload)
    second = client.post("/api/v1/jobs", json={**payload, "projectId": "other"})
    job, token = first.json()["jobId"], first.json()["uploadToken"]
    other_job = second.json()["jobId"]
    assert client.get(f"/api/v1/jobs/{job}").status_code == 401
    assert client.get(f"/api/v1/jobs/{job}", headers={"Authorization": f"Bearer {token}"}).status_code == 200
    assert client.get(f"/api/v1/jobs/{other_job}", headers={"Authorization": f"Bearer {token}"}).status_code == 401
    assert client.post(f"/api/v1/jobs/{other_job}/cancel",
                       headers={"Authorization": f"Bearer {token}"}).status_code == 401
    assert client.post(f"/api/v1/jobs/{job}/cancel",
                       headers={"Authorization": f"Bearer {token}"}).status_code == 202
    assert client.get(f"/api/v1/jobs/{job}", headers={"Authorization": f"Bearer {token}"}).json()["state"] == "canceled"
    assert client.delete(f"/api/v1/jobs/{job}",
                         headers={"Authorization": f"Bearer {token}"}).status_code == 204
    assert client.get(f"/api/v1/jobs/{job}").status_code == 404
