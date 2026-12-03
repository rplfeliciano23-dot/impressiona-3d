# Fase 4: Planos de implementação da arquitetura híbrida COLMAP

> **For agentic workers:** Use os planos de Android e servidor separadamente, seguindo superpowers:executing-plans. Cada plano contém tarefas TDD independentes e critérios de aceitação.

**Goal:** Entregar a arquitetura híbrida aprovada para o Impressiona 3D, com COLMAP no servidor opcional e o Android mantendo captura, projetos e edição offline.

**Architecture:** O contrato de pacote e API é compartilhado. O servidor é implementado e testado como serviço independente; o Android é implementado e testado contra transporte simulado, e depois integrado ao servidor real.

**Tech Stack:** Kotlin, AndroidX WorkManager 2.12.0, JUnit 4, Python 3.12, FastAPI, pytest, SQLite, Docker, COLMAP 4.2.1.

**Spec:** docs/superpowers/specs/2026-12-01-arquitetura-hibrida-colmap-design.md

## Global Constraints

- Android nativo; minSdk 26, compileSdk 35, Java/Kotlin JVM 17.
- Não executar COLMAP dentro do APK.
- Projetos e edição local continuam acessíveis offline.
- Nenhuma fotografia é enviada sem ação afirmativa do usuário.
- Preservar CameraX, análise de qualidade, ARCore POC, modelos, editor e exportador.
- Máximo inicial de 60 fotos, mínimo de 3 para fotogrametria, pacote máximo 512 MiB e blocos de 8 MiB.
- Usar COLMAP 4.2.1 e auditar licenças de dependências e imagem antes de distribuir o servidor.
- Usar WorkManager 2.12.0; não adicionar outras dependências sem necessidade comprovada.
- Ângulos guiados são metadados aproximados, não poses físicas; COLMAP estima poses reais.
- Não incorporar ARCore Depth até comprovar sincronização RGB/depth/pose/intrínsecos.
- Trabalhar em branches e PRs; não mesclar diretamente na main.

## Divisão dos subprojetos

1. **Servidor COLMAP:** API, armazenamento, fila, executor, Docker e CI. Plano: docs/superpowers/plans/2026-12-01-fase-4-colmap-servidor.md.
2. **Android:** metadados de captura, pacote, cliente HTTP, retomada WorkManager, consentimento e integração. Plano: docs/superpowers/plans/2026-12-01-fase-4-colmap-android.md.

## Contrato compartilhado entre os planos

- POST /api/v1/jobs recebe projectId, schemaVersion, packageName, packageSizeBytes, packageSha256, chunkCount e manifesto; responde jobId, uploadToken, chunkSizeBytes=8388608 e receivedChunks.
- PUT /api/v1/jobs/{jobId}/chunks/{index} recebe bytes binários, Authorization: Bearer uploadToken e X-Chunk-SHA256.
- POST /api/v1/jobs/{jobId}/complete recebe packageSha256.
- GET /api/v1/jobs/{jobId} responde state, progressPercent, message e updatedAt.
- POST /api/v1/jobs/{jobId}/cancel cancela a tarefa.
- GET /api/v1/jobs/{jobId}/result devolve application/zip com manifesto de artefatos e hashes.
- DELETE /api/v1/jobs/{jobId} cancela quando necessário e solicita exclusão.
- Estados remotos: created, uploading, queued, processing, completed, failed, canceled.
- O Android representa também waiting_upload e downloading.
- O token é aleatório por tarefa e não existe segredo global embutido no APK.
- HTTPS é obrigatório fora de loopback de desenvolvimento.

## Ordem recomendada

1. Implementar o plano do servidor até a API e executor estarem testados.
2. Implementar o plano Android, usando transporte falso para testes unitários.
3. Executar integração local Android ↔ API ↔ COLMAP.
4. Revisar ambos os diffs e executar os dois conjuntos de testes antes de qualquer merge.

Os subplanos podem avançar separadamente porque compartilham apenas o contrato versionado; nenhum deles exige que o outro esteja implantado para executar sua suíte automatizada.
