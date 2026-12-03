from __future__ import annotations

import hashlib
import os
from uuid import uuid4
from pathlib import Path
from typing import Annotated

from fastapi import FastAPI, Header, HTTPException, Request, Response
from fastapi.responses import FileResponse

from .jobs import validate_uploaded_package
from .models import CHUNK_SIZE_BYTES, CompleteRequest, JobCreate, JobStatus
from .storage import Settings, Storage


def create_app(storage: Storage | None = None) -> FastAPI:
    app = FastAPI(title="Impressiona 3D Reconstruction API", version="1.0.0")
    app.state.storage = storage or Storage(Settings(
        data_dir=Path(os.environ.get("IMPRESSIONA_DATA_DIR", "./data"))
    ))

    def get_storage(request: Request) -> Storage:
        return request.app.state.storage

    def authorize(store: Storage, job_id: str, authorization: str | None):
        scheme, _, token = (authorization or "").partition(" ")
        if scheme.lower() != "bearer" or not store.authenticate(job_id, token):
            raise HTTPException(401, "Token da tarefa inválido.")

    @app.get("/health")
    def health():
        return {"status": "ok"}

    @app.post("/api/v1/jobs", status_code=201)
    def create_job(payload: JobCreate, request: Request):
        store = get_storage(request)
        if payload.package_size_bytes > store.settings.max_package_bytes:
            raise HTTPException(413, "O pacote excede o limite configurado.")
        job_id, token = store.create_job(payload.model_dump(by_alias=True))
        return {
            "jobId": job_id,
            "uploadToken": token,
            "chunkSizeBytes": CHUNK_SIZE_BYTES,
            "receivedChunks": [],
        }

    @app.put("/api/v1/jobs/{job_id}/chunks/{index}", status_code=204)
    async def upload_chunk(job_id: str, index: int, request: Request,
                           authorization: Annotated[str | None, Header()] = None,
                           x_chunk_sha256: Annotated[str | None, Header()] = None):
        store = get_storage(request)
        job = store.get_job(job_id)
        if not job:
            raise HTTPException(404, "Tarefa não encontrada.")
        authorize(store, job_id, authorization)
        if job["state"] != "uploading":
            raise HTTPException(409, "A tarefa não aceita novos blocos.")
        if index < 0 or index >= job["chunk_count"]:
            raise HTTPException(404, "Índice de bloco inválido.")
        expected_size = min(CHUNK_SIZE_BYTES, job["package_size"] - index * CHUNK_SIZE_BYTES)
        path = store.chunk_path(job_id, index)
        temporary = path.with_name(path.name + "." + uuid4().hex + ".tmp")
        digest = hashlib.sha256()
        received = 0
        try:
            with temporary.open("xb") as output:
                async for block in request.stream():
                    if not block:
                        continue
                    received += len(block)
                    if received > expected_size:
                        raise HTTPException(413, "O bloco excede o tamanho esperado.")
                    digest.update(block)
                    output.write(block)
                output.flush()
                os.fsync(output.fileno())
            if received != expected_size:
                raise HTTPException(422, "Tamanho do bloco inválido.")
            actual_hash = digest.hexdigest()
            if not x_chunk_sha256 or actual_hash != x_chunk_sha256.lower():
                raise HTTPException(422, "Hash do bloco não confere.")
            try:
                # link() publica o bloco atomicamente sem sobrescrever uma gravação concorrente.
                os.link(temporary, path)
            except FileExistsError:
                existing_digest = hashlib.sha256()
                with path.open("rb") as existing:
                    for part in iter(lambda: existing.read(1024 * 1024), b""):
                        existing_digest.update(part)
                if path.stat().st_size == received and existing_digest.hexdigest() == actual_hash:
                    return Response(status_code=204)
                raise HTTPException(409, "O bloco já existe com conteúdo diferente.")
            return Response(status_code=204)
        finally:
            temporary.unlink(missing_ok=True)

    @app.post("/api/v1/jobs/{job_id}/complete", status_code=202)
    def complete_job(job_id: str, payload: CompleteRequest, request: Request,
                     authorization: Annotated[str | None, Header()] = None):
        store = get_storage(request)
        job = store.get_job(job_id)
        if not job:
            raise HTTPException(404, "Tarefa não encontrada.")
        authorize(store, job_id, authorization)
        if job["state"] != "uploading":
            raise HTTPException(409, "A tarefa não está aguardando envio.")
        if len(store.received_chunks(job_id, job["chunk_count"])) != job["chunk_count"]:
            raise HTTPException(409, "Ainda existem blocos não recebidos.")
        if payload.package_sha256 != job["package_sha256"]:
            raise HTTPException(422, "Hash final informado não corresponde ao pacote.")
        package = validate_uploaded_package(store, job)
        if not store.transition_job(job_id, "uploading", "queued", "Pacote recebido e validado", 0):
            raise HTTPException(409, "A tarefa foi cancelada ou mudou de estado durante a validação.")
        return {"jobId": job_id, "state": "queued", "packageBytes": package.stat().st_size}

    @app.get("/api/v1/jobs/{job_id}", response_model=JobStatus, response_model_by_alias=True)
    def get_status(job_id: str, request: Request):
        store = get_storage(request)
        job = store.get_job(job_id)
        if not job:
            raise HTTPException(404, "Tarefa não encontrada.")
        authorize(store, job_id, request.headers.get("authorization"))
        return {
            "jobId": job_id, "state": job["state"], "progressPercent": job["progress"],
            "message": job["message"], "updatedAt": job["updated_at"],
            "receivedChunks": store.received_chunks(job_id, job["chunk_count"])
        }

    @app.post("/api/v1/jobs/{job_id}/cancel", status_code=202)
    def cancel_job(job_id: str, request: Request,
                   authorization: Annotated[str | None, Header()] = None):
        store = get_storage(request)
        job = store.get_job(job_id)
        if not job:
            raise HTTPException(404, "Tarefa não encontrada.")
        authorize(store, job_id, authorization)
        if job["state"] in {"completed", "failed", "canceled"}:
            raise HTTPException(409, "A tarefa já terminou.")
        if not store.transition_job(job_id, job["state"], "canceled", "Cancelamento solicitado"):
            raise HTTPException(409, "A tarefa mudou de estado antes do cancelamento.")
        return {"jobId": job_id, "state": "canceled"}

    @app.get("/api/v1/jobs/{job_id}/result")
    def get_result(job_id: str, request: Request,
                   authorization: Annotated[str | None, Header()] = None):
        store = get_storage(request)
        job = store.get_job(job_id)
        if not job:
            raise HTTPException(404, "Tarefa não encontrada.")
        authorize(store, job_id, authorization)
        if job["state"] != "completed":
            raise HTTPException(409, "O resultado ainda não está disponível.")
        result = store.job_dir(job_id) / "result.zip"
        if not result.is_file():
            raise HTTPException(404, "Arquivo de resultado não encontrado.")
        return FileResponse(result, media_type="application/zip", filename="reconstruction-result.zip")

    @app.delete("/api/v1/jobs/{job_id}", status_code=204)
    def delete_job(job_id: str, request: Request,
                   authorization: Annotated[str | None, Header()] = None):
        store = get_storage(request)
        job = store.get_job(job_id)
        if not job:
            raise HTTPException(404, "Tarefa não encontrada.")
        authorize(store, job_id, authorization)
        store.delete_job(job_id)
        return Response(status_code=204)

    return app


app = create_app()
