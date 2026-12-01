# Fase 4 Servidor: API e motor COLMAP Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox syntax for tracking.

**Goal:** Criar um servidor opcional auto-hospedável que receba pacotes de captura de forma segura e execute COLMAP 4.2.1 para reconstrução fotogramétrica.

**Architecture:** FastAPI recebe uploads em blocos e persiste tarefas em SQLite. Um worker separado processa os pacotes em diretórios isolados, executa COLMAP sem shell interpolado e disponibiliza PLY e metadados. O protótipo não será publicado na internet.

**Tech Stack:** Python 3.12, FastAPI, Pydantic, pytest, SQLite, uv, Docker Compose, COLMAP 4.2.1.

**Spec:** docs/superpowers/specs/2026-12-01-arquitetura-hibrida-colmap-design.md  
**API Contract:** docs/superpowers/plans/2026-12-01-arquitetura-hibrida-colmap.md

## Global Constraints

- COLMAP 4.2.1 fixado; auditar dependências e licenças da imagem/container.
- Limite de pacote 512 MiB, blocos de 8 MiB, máximo 60 fotos e mínimo 3.
- Token aleatório por tarefa; armazenar hash do token, nunca registrá-lo em logs.
- Nomes de arquivos e caminhos são gerados pelo servidor; impedir ZIP traversal e symlink.
- Isolar diretórios e processos por tarefa; timeout, limites de CPU/memória e cancelamento.
- CPU executa reconstrução esparsa; densidade só com GPU CUDA compatível.
- Retenção padrão de 24 horas após término, com exclusão antecipada.
- Não publicar endpoint público nem abrir portas externas nesta fase.

## Review Focus

1. Upload concorrente e repetição idempotente de blocos.
2. ZIP malicioso, expansão excessiva, nomes duplicados e imagens corrompidas.
3. Token de outra tarefa, token expirado, exclusão e cancelamento concorrentes.
4. COLMAP ausente, travado, sem memória ou com saída parcial.
5. Coleção que não permite reconstrução, modelos múltiplos e ausência de GPU.

---

### Task 1: API FastAPI e armazenamento retomável

**Files:**
- Create: server/pyproject.toml
- Create: server/uv.lock
- Create: server/app/main.py
- Create: server/app/models.py
- Create: server/app/storage.py
- Create: server/app/jobs.py
- Create: server/tests/test_api_upload.py
- Create: server/tests/test_job_lifecycle.py
- Create: server/tests/test_configuration.py

**Interfaces:**
- POST /api/v1/jobs recebe projectId, schemaVersion, packageName, packageSizeBytes, packageSha256, chunkCount e manifesto; responde jobId, uploadToken, chunkSizeBytes=8388608 e receivedChunks.
- PUT /api/v1/jobs/{jobId}/chunks/{index} recebe bytes binários, Authorization: Bearer uploadToken e X-Chunk-SHA256.
- POST /api/v1/jobs/{jobId}/complete recebe packageSha256.
- GET /api/v1/jobs/{jobId} responde state, progressPercent, message e updatedAt.
- POST /api/v1/jobs/{jobId}/cancel, GET /api/v1/jobs/{jobId}/result e DELETE /api/v1/jobs/{jobId}.
- SQLite armazena metadados e estado; arquivos são isolados em diretório gerado pelo servidor.
- Token de upload é aleatório por tarefa; armazenar apenas hash seguro.

- [ ] **Step 1: Write failing pytest cases** para criação, token incorreto, bloco repetido idempotente, hash incorreto, índice inválido, bloco faltante, limite de tamanho, cancelamento, exclusão, acesso cruzado, ZIP traversal e configuração insegura.
- [ ] **Step 2: Run tests to verify RED.** Run: python -m pytest server/tests/test_api_upload.py server/tests/test_job_lifecycle.py server/tests/test_configuration.py -q. Expected: falha porque os módulos ainda não existem.
- [ ] **Step 3: Implement** FastAPI, modelos Pydantic, SQLite, armazenamento em blocos e transições atômicas; travar dependências com uv.lock.
- [ ] **Step 4: Run tests to verify GREEN.** Run: python -m pytest server/tests/test_api_upload.py server/tests/test_job_lifecycle.py server/tests/test_configuration.py -q. Expected: todos os testes passam.
- [ ] **Step 5: Run server suite.** Run: python -m pytest server/tests -q. Expected: suíte completa passa.
- [ ] **Step 6: Commit** feat(server): cria API e upload retomável.

### Task 2: Executor COLMAP isolado e ciclo de tarefa

**Files:**
- Create: server/app/colmap_runner.py
- Create: server/app/worker.py
- Test: server/tests/test_colmap_runner.py
- Modify: server/app/jobs.py

**Interfaces:**
- ColmapRunner.executar(diretorio_entrada: Path, diretorio_saida: Path, modo: str): ResultadoColmap.
- modo aceita sparse ou dense; dense exige GPU CUDA compatível detectada.
- Pipeline esparso: feature_extractor, exhaustive_matcher, mapper e model_converter para PLY; desabilitar SIFT GPU quando executar em CPU.
- Pipeline denso opcional: image_undistorter, patch_match_stereo e stereo_fusion.
- Artefatos: sparse.ply, cameras.json, reconstruction.json e, quando disponível, dense.ply.
- Invocar binário com lista de argumentos, nunca shell=True; timeout, cancelamento, limites e logs sanitizados.

- [ ] **Step 1: Write failing tests** para comandos, parâmetros, ausência de binário, timeout, exit code não zero, artefato ausente, sparse CPU, dense sem GPU, dense com GPU simulada e cancelamento.
- [ ] **Step 2: Run tests to verify RED.** Run: python -m pytest server/tests/test_colmap_runner.py -q. Expected: executor ausente.
- [ ] **Step 3: Implement** adaptador de subprocesso injetável e worker; validar manifesto/imagens antes do COLMAP, registrar progresso, interromper processo ao cancelar e limpar temporários.
- [ ] **Step 4: Run tests to verify GREEN.** Run: python -m pytest server/tests/test_colmap_runner.py -q. Expected: todos os cenários passam usando runner simulado.
- [ ] **Step 5: Run server suite.** Run: python -m pytest server/tests -q. Expected: suíte completa passa.
- [ ] **Step 6: Commit** feat(server): executa COLMAP em worker isolado.

### Task 3: Docker Compose, documentação e CI

**Files:**
- Create: server/Dockerfile
- Create: server/compose.yaml
- Create: server/.dockerignore
- Create: server/README.md
- Create: .github/workflows/reconstruction-server.yml

**Interfaces:**
- Compose sobe serviços api e worker com volume compartilhado para SQLite e arquivos temporários.
- COLMAP 4.2.1 é fixado no build; perfil CPU atende SfM esparso; perfil CUDA só ativa densidade com runtime NVIDIA compatível.
- Porta local configurável, sem bind público por padrão.
- Workflow executa pytest em Python 3.12; build completo da imagem fica manual para não atrasar o CI Android.
- Registrar origem e licenças de COLMAP/dependências antes de qualquer distribuição.

- [ ] **Step 1: Write failing tests** para configuração de diretórios, retenção, tamanho, porta local e modo GPU.
- [ ] **Step 2: Run tests to verify RED.** Run: python -m pytest server/tests/test_configuration.py -q. Expected: falha se configuração ainda não existir.
- [ ] **Step 3: Implement** Dockerfile/Compose, README e workflow de CI; não publicar imagem nem expor serviço.
- [ ] **Step 4: Run tests to verify GREEN.** Run: python -m pytest server/tests -q. Expected: suíte passa.
- [ ] **Step 5: Validate Compose.** Run: docker compose -f server/compose.yaml config. Expected: configuração válida.
- [ ] **Step 6: Commit** build(server): adiciona ambiente local COLMAP e CI.

## Final Acceptance

- python -m pytest server/tests -q passa.
- Docker Compose valida e sobe API/worker em ambiente local.
- Teste com imagens próprias/licenciadas registra fotos recebidas, câmeras registradas, pontos esparsos, duração, pico de RAM e saída PLY.
- Se não houver GPU, o relatório declara explicitamente que a etapa densa não foi executada.
- Nenhuma fotografia é enviada para serviço externo nem o servidor é publicado nesta fase.
