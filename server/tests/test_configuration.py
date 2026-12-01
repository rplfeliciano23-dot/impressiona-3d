from datetime import datetime, timedelta, timezone

from app.storage import Settings, Storage


def make_payload(project_id):
    return {
        "projectId": project_id,
        "packageSizeBytes": 1024,
        "packageSha256": "a" * 64,
        "chunkCount": 1,
        "manifest": {"schemaVersion": 1, "photos": [
            {"name": f"images/{i}.jpg", "sha256": "b" * 64, "width": 10, "height": 10}
            for i in range(3)
        ]},
    }


def test_settings_keep_default_upload_and_retention_limits(tmp_path):
    settings = Settings(data_dir=tmp_path)
    store = Storage(settings)
    assert settings.max_package_bytes == 512 * 1024 * 1024
    assert settings.retention_hours == 24
    assert settings.database_path.parent == tmp_path
    assert settings.jobs_dir.is_dir()


def test_retention_removes_only_expired_terminal_jobs(tmp_path):
    store = Storage(Settings(data_dir=tmp_path, retention_hours=24))
    completed_id, _ = store.create_job(make_payload("completed"))
    active_id, _ = store.create_job(make_payload("active"))
    store.set_state(completed_id, "completed", "done", 100)
    old = (datetime.now(timezone.utc) - timedelta(hours=25)).isoformat()
    with store._connect() as db:
        db.execute("UPDATE jobs SET updated_at=? WHERE id=?", (old, completed_id))
        db.execute("UPDATE jobs SET updated_at=? WHERE id=?", (old, active_id))

    removed = store.purge_expired()

    assert removed == [completed_id]
    assert store.get_job(completed_id) is None
    assert store.get_job(active_id)["state"] == "uploading"
    assert not store.job_dir(completed_id).exists()
    assert store.job_dir(active_id).exists()


def test_job_can_be_claimed_only_once(tmp_path):
    store = Storage(Settings(data_dir=tmp_path))
    job_id, _ = store.create_job(make_payload("queued"))
    store.set_state(job_id, "queued", "ready", 0)
    assert store.claim_job(job_id) is True
    assert store.claim_job(job_id) is False
    assert store.get_job(job_id)["state"] == "processing"



def test_interrupted_processing_job_is_requeued_on_worker_restart(tmp_path):
    store = Storage(Settings(data_dir=tmp_path))
    job_id, _ = store.create_job(make_payload("interrupted"))
    store.set_state(job_id, "processing", "worker died", 55)
    (store.job_dir(job_id) / "processing").mkdir()
    recovered = store.requeue_interrupted_jobs()
    assert recovered == [job_id]
    job = store.get_job(job_id)
    assert job["state"] == "queued"
    assert job["progress"] == 0
    assert not (store.job_dir(job_id) / "processing").exists()
