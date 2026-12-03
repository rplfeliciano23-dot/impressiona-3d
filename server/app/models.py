from __future__ import annotations

import math
import re
from typing import Any

from pydantic import BaseModel, ConfigDict, Field, field_validator, model_validator

SHA256_RE = re.compile(r"^[a-fA-F0-9]{64}$")
CHUNK_SIZE_BYTES = 8 * 1024 * 1024
MAX_PHOTOS = 60
MIN_PHOTOS = 3
MAX_PACKAGE_BYTES = 512 * 1024 * 1024


class JobCreate(BaseModel):
    model_config = ConfigDict(populate_by_name=True, extra="forbid")

    project_id: str = Field(alias="projectId", min_length=1, max_length=128)
    schema_version: int = Field(alias="schemaVersion", ge=1)
    package_name: str = Field(alias="packageName", min_length=1, max_length=128)
    package_size_bytes: int = Field(alias="packageSizeBytes", gt=0, le=MAX_PACKAGE_BYTES)
    package_sha256: str = Field(alias="packageSha256")
    chunk_count: int = Field(alias="chunkCount", ge=1)
    manifest: dict[str, Any]

    @field_validator("package_sha256")
    @classmethod
    def valid_package_hash(cls, value: str) -> str:
        if not SHA256_RE.fullmatch(value):
            raise ValueError("packageSha256 deve ser SHA-256 hexadecimal.")
        return value.lower()

    @model_validator(mode="after")
    def consistent_package(self):
        expected = math.ceil(self.package_size_bytes / CHUNK_SIZE_BYTES)
        if self.chunk_count != expected:
            raise ValueError("chunkCount não corresponde ao tamanho e ao bloco de 8 MiB.")
        if self.manifest.get("schemaVersion") != self.schema_version:
            raise ValueError("A versão do manifesto não corresponde ao pacote.")
        photos = self.manifest.get("photos")
        if not isinstance(photos, list) or not MIN_PHOTOS <= len(photos) <= MAX_PHOTOS:
            raise ValueError("O manifesto deve conter de 3 a 60 fotografias.")
        for photo in photos:
            if not isinstance(photo, dict):
                raise ValueError("Entrada de fotografia inválida.")
            name = photo.get("name")
            digest = photo.get("sha256")
            if not isinstance(name, str) or not name.startswith("images/"):
                raise ValueError("Cada fotografia deve usar um nome interno em images/.")
            if not isinstance(digest, str) or not SHA256_RE.fullmatch(digest):
                raise ValueError("Cada fotografia deve conter SHA-256 válido.")
        return self


class JobCreated(BaseModel):
    job_id: str = Field(serialization_alias="jobId")
    upload_token: str = Field(serialization_alias="uploadToken")
    chunk_size_bytes: int = Field(default=CHUNK_SIZE_BYTES, serialization_alias="chunkSizeBytes")
    received_chunks: list[int] = Field(default_factory=list, serialization_alias="receivedChunks")


class CompleteRequest(BaseModel):
    package_sha256: str = Field(alias="packageSha256")

    @field_validator("package_sha256")
    @classmethod
    def valid_hash(cls, value: str) -> str:
        if not SHA256_RE.fullmatch(value):
            raise ValueError("packageSha256 deve ser SHA-256 hexadecimal.")
        return value.lower()


class JobStatus(BaseModel):
    job_id: str = Field(alias="jobId")
    state: str
    progress_percent: int = Field(alias="progressPercent")
    message: str
    updated_at: str = Field(alias="updatedAt")
    received_chunks: list[int] = Field(default_factory=list, alias="receivedChunks")
