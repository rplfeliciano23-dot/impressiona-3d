# syntax=docker/dockerfile:1

ARG BUILD_BASE=ubuntu:24.04
ARG RUNTIME_BASE=ubuntu:24.04
FROM ${BUILD_BASE} AS colmap-builder

ARG COLMAP_VERSION=4.2.1
ARG CUDA_ENABLED=OFF
ARG CUDA_ARCHITECTURES=all-major
ARG BUILD_JOBS=2
ENV DEBIAN_FRONTEND=noninteractive

RUN apt-get update && apt-get install -y --no-install-recommends \
    ca-certificates git cmake ninja-build build-essential \
    libboost-program-options-dev libboost-graph-dev libboost-system-dev \
    libeigen3-dev libopenimageio-dev openimageio-tools libmetis-dev \
    libgoogle-glog-dev libgtest-dev libgmock-dev libsqlite3-dev \
    libceres-dev libcurl4-openssl-dev libssl-dev libopenblas-dev \
    && mkdir -p /usr/include/opencv4 \
    && rm -rf /var/lib/apt/lists/*

RUN git clone --depth 1 --branch "${COLMAP_VERSION}" \
    https://github.com/colmap/colmap.git /src/colmap \
    && cmake -S /src/colmap -B /src/colmap/build -GNinja \
       -DCMAKE_BUILD_TYPE=Release \
       -DCMAKE_INSTALL_PREFIX=/opt/colmap \
       -DCUDA_ENABLED=${CUDA_ENABLED} \
       -DCMAKE_CUDA_ARCHITECTURES=${CUDA_ARCHITECTURES} \
       -DGUI_ENABLED=OFF \
       -DOPENGL_ENABLED=OFF \
       -DTESTS_ENABLED=OFF \
       -DCGAL_ENABLED=OFF \
       -DONNX_ENABLED=OFF \
       -DDOWNLOAD_ENABLED=OFF \
       -DBLA_VENDOR=OpenBLAS \
    && cmake --build /src/colmap/build --target install --parallel ${BUILD_JOBS}

FROM ${RUNTIME_BASE} AS runtime

ENV DEBIAN_FRONTEND=noninteractive
RUN apt-get update && apt-get install -y --no-install-recommends \
    ca-certificates \
    libboost-program-options1.83.0 libboost-graph1.83.0 libboost-system1.83.0 \
    libeigen3-dev libomp5 libmetis5 libceres4t64 libopenimageio2.4t64 \
    libgoogle-glog0v6t64 libsqlite3-0 libcurl4 libssl3t64 libopenblas0-pthread \
    python3.12 python3.12-venv python3-pip \
    && rm -rf /var/lib/apt/lists/*

COPY --from=colmap-builder /opt/colmap /opt/colmap
ENV PATH="/opt/colmap/bin:/opt/venv/bin:${PATH}"
ENV PYTHONUNBUFFERED=1
ENV PYTHONDONTWRITEBYTECODE=1
ENV IMPRESSIONA_DATA_DIR=/data

WORKDIR /app
COPY pyproject.toml ./
COPY app ./app
RUN python3.12 -m venv /opt/venv \
    && /opt/venv/bin/pip install --no-cache-dir .

RUN useradd --system --uid 10001 --create-home impressiona \
    && mkdir -p /data \
    && chown -R impressiona:impressiona /data /app /opt/venv /opt/colmap

USER impressiona
EXPOSE 8000
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]
