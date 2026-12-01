from __future__ import annotations

import hashlib
import json
import os
import stat
import zipfile
from pathlib import Path, PurePosixPath

from fastapi import HTTPException

from .models import CHUNK_SIZE_BYTES, MAX_PHOTOS, MIN_PHOTOS
from .storage import Storage


def sha256_file(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(block)
    return digest.hexdigest()


def validate_uploaded_package(storage: Storage, job: dict) -> Path:
    job_dir = storage.job_dir(job["id"])
    package = job_dir / "capture.zip"
    digest = hashlib.sha256()
    written = 0
    with package.open("wb") as output:
        for index in range(job["chunk_count"]):
            chunk = storage.chunk_path(job["id"], index)
            if not chunk.is_file():
                raise HTTPException(409, "Ainda existem blocos não recebidos.")
            with chunk.open("rb") as source:
                for block in iter(lambda: source.read(1024 * 1024), b""):
                    written += len(block)
                    digest.update(block)
                    output.write(block)
    if written != job["package_size"] or digest.hexdigest() != job["package_sha256"]:
        package.unlink(missing_ok=True)
        raise HTTPException(422, "O tamanho ou hash do pacote não confere.")

    try:
        with zipfile.ZipFile(package) as archive:
            entries = archive.infolist()
            if not entries or len(entries) > 256:
                raise HTTPException(422, "O pacote ZIP está vazio ou contém entradas demais.")
            seen: set[str] = set()
            expanded = 0
            photos = []
            for entry in entries:
                name = entry.filename
                path = PurePosixPath(name)
                mode = entry.external_attr >> 16
                if (path.is_absolute() or ".." in path.parts or "." in path.parts
                        or not path.parts or "\\" in name or "//" in name):
                    raise HTTPException(422, "O pacote contém caminho ZIP inválido.")
                if name in seen:
                    raise HTTPException(422, "O pacote contém nomes de arquivo duplicados.")
                seen.add(name)
                if stat.S_ISLNK(mode):
                    raise HTTPException(422, "Links simbólicos não são permitidos no pacote.")
                if entry.file_size > 64 * 1024 * 1024:
                    raise HTTPException(413, "Uma entrada do pacote excede 64 MiB.")
                expanded += entry.file_size
                if expanded > 1024 * 1024 * 1024:
                    raise HTTPException(413, "O conteúdo descompactado excede 1 GiB.")
                if name.startswith("images/") and not entry.is_dir():
                    if len(path.parts) != 2 or path.parts[0] != "images":
                        raise HTTPException(422, "Cada imagem deve ficar diretamente em images/.")
                    photos.append(name)
                elif name not in {"manifest.json"} and not entry.is_dir():
                    raise HTTPException(422, "O ZIP contém arquivo fora do manifesto de captura.")
            if not MIN_PHOTOS <= len(photos) <= MAX_PHOTOS:
                raise HTTPException(422, "O ZIP deve conter de 3 a 60 fotografias em images/.")
            if "manifest.json" not in seen:
                raise HTTPException(422, "O pacote não contém manifest.json.")
            if archive.getinfo("manifest.json").file_size > 1024 * 1024:
                raise HTTPException(413, "O manifesto excede 1 MiB.")
            manifest_data = archive.read("manifest.json")
            manifest = json.loads(manifest_data.decode("utf-8"))
            if (not isinstance(manifest, dict) or manifest.get("schemaVersion") != 1
                    or not isinstance(manifest.get("photos"), list)):
                raise HTTPException(422, "Manifesto do pacote inválido.")
            if manifest != json.loads(job["manifest_json"]):
                raise HTTPException(422, "O manifesto ZIP difere dos metadados registrados.")
            manifest_by_name = {}
            for photo in manifest["photos"]:
                if not isinstance(photo, dict):
                    raise HTTPException(422, "Entrada de fotografia inválida no manifesto.")
                name = photo.get("name")
                photo_hash = photo.get("sha256")
                if (not isinstance(name, str) or name in manifest_by_name
                        or not isinstance(photo_hash, str) or len(photo_hash) != 64):
                    raise HTTPException(422, "Nome ou SHA-256 inválido no manifesto.")
                manifest_by_name[name] = photo_hash.lower()
            if set(manifest_by_name) != set(photos):
                raise HTTPException(422, "As fotografias do manifesto não correspondem ao ZIP.")
            for name, expected_hash in manifest_by_name.items():
                digest = hashlib.sha256()
                with archive.open(name, "r") as photo_stream:
                    header = photo_stream.read(16)
                    digest.update(header)
                    for block in iter(lambda: photo_stream.read(1024 * 1024), b""):
                        digest.update(block)
                valid_image = (
                    header.startswith(b"\xff\xd8\xff")
                    or header.startswith(b"\x89PNG\r\n\x1a\n")
                    or (header.startswith(b"RIFF") and header[8:12] == b"WEBP")
                )
                if not valid_image or digest.hexdigest() != expected_hash:
                    raise HTTPException(422, f"Imagem inválida ou hash incorreto: {PurePosixPath(name).name}")
    except (zipfile.BadZipFile, UnicodeDecodeError, json.JSONDecodeError, KeyError):
        raise HTTPException(422, "O pacote ZIP ou o manifesto está corrompido.")
    return package
