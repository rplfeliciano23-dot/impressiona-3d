from pathlib import Path

import yaml


def test_compose_is_local_only_and_cuda_worker_is_opt_in():
    root = Path(__file__).parents[1]
    compose = yaml.safe_load((root / "compose.yaml").read_text())
    dockerfile = (root / "Dockerfile").read_text()

    assert compose["services"]["api"]["ports"] == [
        "127.0.0.1:${IMPRESSIONA_API_PORT:-8000}:8000"
    ]
    assert compose["services"]["worker"]["environment"]["IMPRESSIONA_COLMAP_MODE"] == "sparse"
    cuda = compose["services"]["worker-cuda"]
    assert "cuda" in cuda["profiles"]
    assert cuda["environment"]["IMPRESSIONA_COLMAP_MODE"] == "dense"
    assert cuda["environment"]["IMPRESSIONA_COLMAP_CUDA"] == "1"
    assert "COLMAP_VERSION=4.2.1" in dockerfile
    assert "CUDA_ENABLED=${CUDA_ENABLED}" in dockerfile
