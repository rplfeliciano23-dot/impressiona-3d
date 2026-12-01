# Fase 4: Arquitetura híbrida COLMAP Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox syntax for tracking.

**Goal:** Adicionar ao Impressiona 3D um fluxo opcional e retomável de reconstrução fotogramétrica com COLMAP no servidor, preservando captura, projetos e edição offline no Android.

**Architecture:** O Android gera e valida um pacote de captura versionado, envia-o em blocos para uma API FastAPI auto-hospedável e acompanha uma tarefa persistida pelo WorkManager. Um worker isolado executa COLMAP 4.2.1, inicialmente com reconstrução esparsa em CPU e reconstrução densa opcional em GPU; os artefatos retornam ao app para a fase posterior de reparação de malha.

**Tech Stack:** Kotlin, AndroidX WorkManager 2.12.0, JUnit 4, Python 3.12, FastAPI, pytest, Docker, COLMAP 4.2.1, GitHub Actions.

**Spec:** docs/superpowers/specs/2026-12-01-arquitetura-hibrida-colmap-design.md

## Global Constraints

- Android nativo; minSdk 26, compileSdk 35, Java/Kotlin JVM 17.
- Não executar COLMAP dentro do APK.
- Não exigir servidor para abrir, visualizar ou editar projetos existentes.
- Não enviar fotos sem ação afirmativa do usuário.
- Preservar CameraX, análise de qualidade, ARCore POC, modelos, editor e exportador atuais.
- Máximo inicial de 60 fotos, mínimo de 3 para fotogrametria, pacote máximo 512 MiB e blocos de 8 MiB.
- Usar COLMAP 4.2.1; auditar licenças das dependências e da imagem antes de distribuir o servidor.
- Usar WorkManager 2.12.0 para trabalho de rede retomável; não adicionar outras dependências sem necessidade comprovada.
- Não tratar ângulos guiados como poses físicas; COLMAP estima as poses a partir das imagens.
- Não incorporar dados ARCore Depth ao pacote até comprovar sincronização RGB/depth/pose/intrínsecos.
- Trabalhar em branch e PR; não mesclar diretamente na main; preservar a identidade visual e evitar regressões.

## Review Focus

1. Arquivos URI ausentes, sem permissão de leitura ou apagados antes da criação do pacote.
2. ZIP com nomes maliciosos, caminhos relativos, duplicatas, imagens corrompidas ou expansão excessiva.
3. Upload interrompido, repetição de bloco, hash divergente, ordem de blocos e retomada após processo Android encerrado.
4. Token expirado/inválido, cancelamento simultâneo ao processamento e exclusão enquanto COLMAP ainda está ativo.
5. Coleção com poucas imagens, baixa sobreposição, EXIF ausente, múltiplos componentes ou reconstrução esparsa sem densidade.

---

## File Structure

### Android
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/models/MetadadosFotoReferencia.kt — metadados opcionais de ângulo por foto.
- Modify: app/src/main/java/com/rplfeliciano/impressiona3d/models/Projeto3D.kt — novo campo opcional metadadosFotosReferencia, default vazio.
- Modify: app/src/main/java/com/rplfeliciano/impressiona3d/data/RepositorioProjetos.kt — persistência retrocompatível dos metadados.
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/data/CodecMetadadosFotoReferencia.kt — conversão JSON testável sem Context.
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/ImagemCapturaManifesto.kt — metadados serializáveis de cada foto.
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/ManifestoPacoteCaptura.kt — manifesto versionado e limites.
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/ValidadorPacoteCaptura.kt — validação pura do manifesto e das imagens.
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/CriadorPacoteCaptura.kt — cópia segura, hashes e ZIP sem carregar todo o pacote na memória.
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/EstadoTarefaReconstrucao.kt — estados e transições.
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/ContratoReconstrucaoRemota.kt — DTOs e interface de transporte.
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/ClienteReconstrucaoHttp.kt — implementação HTTP com streaming.
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/RepositorioTarefasReconstrucao.kt — persistência local de tarefas.
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/WorkerReconstrucaoRemota.kt — execução/retry com WorkManager.
- Create tests under app/src/test/java/com/rplfeliciano/impressiona3d/reconstrucao/.

### Server
- Create: server/pyproject.toml — dependências e ferramentas Python fixadas.
- Create: server/app/main.py — criação da aplicação FastAPI.
- Create: server/app/models.py — esquemas de API e estados.
- Create: server/app/storage.py — armazenamento isolado por tarefa e blocos.
- Create: server/app/jobs.py — fila, transições, cancelamento e retenção com SQLite da biblioteca padrão.
- Create: server/app/colmap_runner.py — invocação do COLMAP sem shell interpolado.
- Create: server/app/worker.py — execução isolada e limites do processo.
- Create: server/tests/test_configuration.py — validação de configuração segura.
- Create: server/tests/ — testes de contrato, upload, segurança e worker.
- Create: server/uv.lock — resolução exata das dependências Python.
- Create: server/Dockerfile, server/compose.yaml, server/.dockerignore — protótipo auto-hospedável, com versão COLMAP fixada.
- Create: .github/workflows/reconstruction-server.yml — testes Python isolados.

---

### Task 1: Definir e validar o manifesto de captura

**Files:**
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/models/MetadadosFotoReferencia.kt
- Modify: app/src/main/java/com/rplfeliciano/impressiona3d/models/Projeto3D.kt
- Modify: app/src/main/java/com/rplfeliciano/impressiona3d/data/RepositorioProjetos.kt
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/data/CodecMetadadosFotoReferencia.kt
- Test: app/src/test/java/com/rplfeliciano/impressiona3d/models/MetadadosFotoReferenciaTest.kt
- Test: app/src/test/java/com/rplfeliciano/impressiona3d/data/CodecMetadadosFotoReferenciaTest.kt
- Modify: app/build.gradle.kts — adicionar org.json:json:20260814 somente em testImplementation.
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/ImagemCapturaManifesto.kt
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/ManifestoPacoteCaptura.kt
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/ValidadorPacoteCaptura.kt
- Test: app/src/test/java/com/rplfeliciano/impressiona3d/reconstrucao/ValidadorPacoteCapturaTest.kt

**Interfaces:**
- Produces: MetadadosFotoReferencia(uri: String, posicaoCapturaId: String?, azimuteGraus: Int?, elevacaoGraus: Int?, capturadaEmEpochMs: Long?). Projeto3D recebe metadadosFotosReferencia: List<MetadadosFotoReferencia> = emptyList().
- Modifies: RepositorioProjetos salva/carrega o campo por CodecMetadadosFotoReferencia; projetos antigos sem a chave carregam lista vazia e mantêm fotosReferenciaUris inalterado.
- Produces: CodecMetadadosFotoReferencia.serializar(lista): JSONArray e desserializar(array: JSONArray?): List<MetadadosFotoReferencia>.
- Produces: ImagemCapturaManifesto, ManifestoPacoteCaptura, ResultadoValidacaoPacote e ValidadorPacoteCaptura.validar(manifesto: ManifestoPacoteCaptura, arquivosPorNome: Map<String, File>): ResultadoValidacaoPacote.
- O manifesto usa schemaVersion = 1; cada foto registra nome interno, SHA-256, dimensões, bytes, timestamp, id/ângulos guiados opcionais e métricas de qualidade opcionais.
- Ângulos guiados são metadados de orientação, nunca poses reais de câmera.

- [ ] **Step 1: Write failing tests** para MetadadosFotoReferencia e round-trip do codec JSON; projeto JSON legado sem a chave resulta em lista vazia; manifesto válido com 3 fotos; rejeição de 2 ou menos fotos; rejeição de mais de 60; versão não suportada; nome duplicado/perigoso; dimensões/bytes inválidos; hash malformado; identificadores duplicados.
- [ ] **Step 2: Run tests to verify RED.** Run: gradle testDebugUnitTest --tests '*MetadadosFotoReferenciaTest' --tests '*CodecMetadadosFotoReferenciaTest' --tests '*ValidadorPacoteCapturaTest'. Expected: falhas porque os tipos, codec e validador ainda não existem.
- [ ] **Step 3: Implement** MetadadosFotoReferencia, CodecMetadadosFotoReferencia e a persistência retrocompatível em Projeto3D/RepositorioProjetos; adicionar org.json:json:20260814 apenas em testImplementation para testar round-trip do codec no JVM; implementar manifesto e validador com validação pura, limites centralizados e mensagens determinísticas.
- [ ] **Step 4: Run tests to verify GREEN.** Run: gradle testDebugUnitTest --tests '*MetadadosFotoReferenciaTest' --tests '*CodecMetadadosFotoReferenciaTest' --tests '*ValidadorPacoteCapturaTest'. Expected: todos os casos de metadados, compatibilidade JSON e validador passam.
- [ ] **Step 5: Run Android suite.** Run: gradle testDebugUnitTest. Expected: testes existentes e novos passam.
- [ ] **Step 6: Commit** feat(reconstrucao): define manifesto versionado de captura.

### Task 2: Criar pacote de captura verificável e econômico em memória

**Files:**
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/CriadorPacoteCaptura.kt
- Test: app/src/test/java/com/rplfeliciano/impressiona3d/reconstrucao/CriadorPacoteCapturaTest.kt

**Interfaces:**
- Consumes: ManifestoPacoteCaptura e ValidadorPacoteCaptura.
- Produces: PacoteCaptura3D(arquivo: File, manifesto: ManifestoPacoteCaptura, tamanhoBytes: Long, sha256: String).
- Produces: FonteImagemCaptura.abrir(uri: String): InputStream?; EntradaImagemCaptura(uri: String, metadados: MetadadosFotoReferencia?).\n- Produces: CriadorPacoteCaptura.criar(projectId: String, fotos: List<EntradaImagemCaptura>, fonte: FonteImagemCaptura, diretorioTemporario: File): PacoteCaptura3D.
- ZIP contém manifest.json e images/0001.ext ...; cópia por streaming, sem alterar/apagar originais. O manifesto é serializado em UTF-8.

- [ ] **Step 1: Write failing tests** para nomes internos determinísticos; hash de cada imagem; hash/tamanho total do pacote; preservação dos originais; erro para arquivo ausente/ilegível; limpeza de ZIP parcial em falha; limite de 512 MiB; validação de extensão/conteúdo permitido.
- [ ] **Step 2: Run tests to verify RED.** Run: gradle testDebugUnitTest --tests '*CriadorPacoteCapturaTest'. Expected: tipos/métodos ausentes ou asserções falham pelo comportamento ainda não implementado.
- [ ] **Step 3: Implement** criação ZIP por streaming e serialização do manifesto; não incluir URI privada nem caminho local do dispositivo no JSON.
- [ ] **Step 4: Run tests to verify GREEN.** Run: gradle testDebugUnitTest --tests '*CriadorPacoteCapturaTest'. Expected: pacote pode ser aberto, hashes conferem e originais permanecem intactos.
- [ ] **Step 5: Run Android suite.** Run: gradle testDebugUnitTest. Expected: suíte completa passa.
- [ ] **Step 6: Commit** feat(reconstrucao): empacota fotos e manifesto com integridade.

### Task 3: Implementar API e armazenamento de upload retomável

**Files:**
- Create: server/pyproject.toml
- Create: server/app/main.py
- Create: server/app/models.py
- Create: server/app/storage.py
- Create: server/app/jobs.py
- Create: server/tests/test_api_upload.py
- Create: server/tests/test_job_lifecycle.py

**Interfaces:**
- Produces endpoints POST /api/v1/jobs, PUT /api/v1/jobs/{job_id}/chunks/{index}, POST /api/v1/jobs/{job_id}/complete, GET /api/v1/jobs/{job_id}, POST /api/v1/jobs/{job_id}/cancel, GET /api/v1/jobs/{job_id}/result e DELETE /api/v1/jobs/{job_id}.
- Criação retorna jobId, uploadToken, chunkSizeBytes=8388608 e índices já recebidos.
- Token aleatório por tarefa; hash SHA-256 por bloco; limite de pacote 536870912 bytes; máximo de 60 imagens e mínimo de 3.
- Armazenamento usa nomes gerados pelo servidor, nunca caminhos enviados pelo cliente.

- [ ] **Step 1: Write failing pytest cases** para criação autorizada; token incorreto; bloco duplicado idempotente; hash incorreto; índice fora do intervalo; bloco faltante impede conclusão; excesso de tamanho; cancelamento; exclusão; acesso cruzado entre tarefas; nomes ZIP com traversal.
- [ ] **Step 2: Run tests to verify RED.** Run: python -m pytest server/tests/test_api_upload.py server/tests/test_job_lifecycle.py -q. Expected: falha porque módulos/endpoints ainda não existem.
- [ ] **Step 3: Implement** API FastAPI, armazenamento em diretório isolado, persistência SQLite de metadados e transições atômicas. Fixar dependências no pyproject.toml e uv.lock. Não executar comandos COLMAP nesta tarefa.
- [ ] **Step 4: Run tests to verify GREEN.** Run: python -m pytest server/tests/test_api_upload.py server/tests/test_job_lifecycle.py -q. Expected: todos os testes de upload e ciclo de vida passam.
- [ ] **Step 5: Run server suite.** Run: python -m pytest server/tests -q. Expected: suíte completa passa.
- [ ] **Step 6: Commit** feat(server): adiciona API de upload retomavel.

### Task 4: Integrar o executor COLMAP isolado

**Files:**
- Create: server/app/colmap_runner.py
- Create: server/app/worker.py
- Create: server/tests/test_colmap_runner.py
- Modify: server/app/jobs.py

**Interfaces:**
- Produces: ColmapRunner.executar(diretorio_entrada, diretorio_saida, modo): ResultadoColmap.
- modo aceita sparse ou dense; dense exige detecção positiva de backend GPU compatível.
- Resultado inicial contém sparse.ply, cameras.json, reconstruction.json e, quando denso disponível, dense.ply.
- COLMAP 4.2.1 fixado no contêiner; executar binário por argumentos separados, sem shell=True, com timeout, limites e cancelamento.

- [ ] **Step 1: Write failing tests** para comandos e argumentos esperados, ausência do executável, timeout, código de saída não zero, ausência de artefato, modo dense sem GPU, modo sparse CPU e sanitização de logs.
- [ ] **Step 2: Run tests to verify RED.** Run: python -m pytest server/tests/test_colmap_runner.py -q. Expected: falha por ausência do executor.
- [ ] **Step 3: Implement** adaptador de subprocesso injetável e worker que extrai pacote em sandbox, valida imagens, executa feature_extractor, exhaustive_matcher e mapper; converte o modelo esparso para PLY. Se houver GPU compatível, executa image_undistorter, patch_match_stereo e stereo_fusion. Registra progresso e limpa temporários.
- [ ] **Step 4: Run tests to verify GREEN.** Run: python -m pytest server/tests/test_colmap_runner.py -q. Expected: todos os cenários com executável simulado passam.
- [ ] **Step 5: Run server suite.** Run: python -m pytest server/tests -q. Expected: suíte completa passa.
- [ ] **Step 6: Commit** feat(server): executa pipeline COLMAP isolado.

### Task 5: Empacotar o servidor auto-hospedável e CI

**Files:**
- Create: server/Dockerfile
- Create: server/compose.yaml
- Create: server/.dockerignore
- Create: .github/workflows/reconstruction-server.yml
- Create: server/README.md
- Test: server/tests/test_configuration.py

**Interfaces:**
- Produces: serviços api e worker locais, porta configurável, volume compartilhado para SQLite e arquivos temporários, e limites configuráveis de CPU, memória, tamanho e retenção.
- O Dockerfile fixa COLMAP 4.2.1 e registra origem/licenças; perfil CPU executa SfM esparso. Perfil GPU habilita densidade somente com runtime e hardware compatíveis.
- O CI executa testes Python; build completo da imagem pode ser workflow manual para não atrasar o CI Android.

- [ ] **Step 1: Write failing configuration tests** para variáveis obrigatórias, diretórios, retenção, limite de upload e recusa de configuração insegura.
- [ ] **Step 2: Run tests to verify RED.** Run: python -m pytest server/tests/test_configuration.py -q. Expected: falha porque configuração ainda não existe.
- [ ] **Step 3: Implement** Dockerfile reprodutível, Compose local, documentação de inicialização e workflow Python. Não publicar imagem nem abrir porta pública.
- [ ] **Step 4: Run tests to verify GREEN.** Run: python -m pytest server/tests -q. Expected: suíte passa.
- [ ] **Step 5: Validate container.** Run: docker compose -f server/compose.yaml config. Expected: configuração válida; se Docker não estiver disponível no runner local, registrar como validação pendente e executar no CI dedicado.
- [ ] **Step 6: Commit** build(server): adiciona ambiente local COLMAP.

### Task 6: Implementar estados e cliente remoto no Android

**Files:**
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/EstadoTarefaReconstrucao.kt
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/ContratoReconstrucaoRemota.kt
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/ClienteReconstrucaoHttp.kt
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/RepositorioTarefasReconstrucao.kt
- Create: app/src/test/java/com/rplfeliciano/impressiona3d/reconstrucao/EstadoTarefaReconstrucaoTest.kt
- Create: app/src/test/java/com/rplfeliciano/impressiona3d/reconstrucao/ClienteReconstrucaoHttpTest.kt

**Interfaces:**
- Produces: enum class EstadoTarefaReconstrucao com estados AGUARDANDO_ENVIO, ENVIANDO, NA_FILA, PROCESSANDO, BAIXANDO, CONCLUIDA, FALHOU e CANCELADA.
- Produces: interface ClienteReconstrucaoRemota com suspend fun criarTarefa(request: CriarTarefaRequest): CriarTarefaResponse; suspend fun enviarBloco(jobId: String, token: String, indice: Int, arquivo: File, offset: Long, tamanho: Long, sha256: String): ResultadoBloco; suspend fun concluirEnvio(jobId: String, token: String, packageSha256: String); suspend fun consultarTarefa(jobId: String, token: String): EstadoRemoto; suspend fun cancelarTarefa(jobId: String, token: String); suspend fun baixarResultado(jobId: String, token: String, destino: File): ResultadoDownload; suspend fun excluirTarefa(jobId: String, token: String).
- RepositorioTarefasReconstrucao expõe salvar(tarefa), obter(jobId) e listarAtivas().
- Cliente usa transporte injetável, HTTPS fora de loopback e streaming de arquivos; nunca lê o ZIP inteiro para ByteArray.
- Persistência separada do RepositorioProjetos; não altera schema atual de Projeto3D.

- [ ] **Step 1: Write failing tests** para transições permitidas/proibidas, serialização/restauração de estado, retomada de blocos recebidos, resposta de erro HTTP, token expirado, timeout, cancelamento e streaming sem buffering integral.
- [ ] **Step 2: Run tests to verify RED.** Run: gradle testDebugUnitTest --tests '*EstadoTarefaReconstrucaoTest' --tests '*ClienteReconstrucaoHttpTest'. Expected: tipos e métodos ainda ausentes.
- [ ] **Step 3: Implement** estados, DTOs, transporte HTTP, persistência e validação de URLs. Sem adicionar interface visual nesta tarefa.
- [ ] **Step 4: Run tests to verify GREEN.** Run: gradle testDebugUnitTest --tests '*EstadoTarefaReconstrucaoTest' --tests '*ClienteReconstrucaoHttpTest'. Expected: testes de estado e cliente passam.
- [ ] **Step 5: Run Android suite.** Run: gradle testDebugUnitTest. Expected: suíte completa passa.
- [ ] **Step 6: Commit** feat(android): adiciona cliente remoto de reconstrucao.

### Task 7: Retomar tarefas em segundo plano com WorkManager

**Files:**
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/WorkerReconstrucaoRemota.kt
- Create: app/src/test/java/com/rplfeliciano/impressiona3d/reconstrucao/WorkerReconstrucaoRemotaTest.kt
- Modify: app/build.gradle.kts — adicionar androidx.work:work-runtime-ktx:2.12.0 e androidx.work:work-testing:2.12.0 em testImplementation.
- Modify: app/src/main/AndroidManifest.xml somente se a configuração do worker exigir.

**Interfaces:**
- Consumes: CriadorPacoteCaptura, ClienteReconstrucaoRemota e RepositorioTarefasReconstrucao.
- Produces: worker único por jobId, com constraints de rede, progresso persistido, retry com backoff, cancelamento e recuperação após encerramento do processo.

- [ ] **Step 1: Write failing tests** para agendamento único, restrição de rede, retry após falha transitória, falha permanente, cancelamento e recuperação do estado persistido.
- [ ] **Step 2: Run tests to verify RED.** Run: gradle testDebugUnitTest --tests '*WorkerReconstrucaoRemotaTest'. Expected: worker inexistente.
- [ ] **Step 3: Implement** WorkManager 2.12.0 e worker; manter processamento local independente do worker.
- [ ] **Step 4: Run tests to verify GREEN.** Run: gradle testDebugUnitTest --tests '*WorkerReconstrucaoRemotaTest'. Expected: cenários do worker passam.
- [ ] **Step 5: Run Android suite and APK build.** Run: gradle testDebugUnitTest assembleDebug. Expected: todos os testes e APK debug compilam.
- [ ] **Step 6: Commit** feat(android): retoma tarefas remotas com WorkManager.

### Task 8: Integrar o fluxo, consentimento e recebimento dos resultados

**Files:**
- Modify: app/src/main/java/com/rplfeliciano/impressiona3d/MainActivity.kt — somente estado e callback da captura em TelaCriacao, preservando a tela atual; capturas CameraX salvam AnguloReferencia e timestamp junto à URI no campo opcional de metadados do Projeto3D. Fotos importadas sem ângulo permanecem com metadados nulos.
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/FluxoReconstrucao3D.kt.\n- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/ConfirmacaoEnvioReconstrucao.kt — resumo de fotos/tamanho e consentimento explícito.
- Create: app/src/test/java/com/rplfeliciano/impressiona3d/reconstrucao/FluxoReconstrucao3DTest.kt.
- Modify: server/app/main.py e server/app/jobs.py somente para fechar lacunas descobertas nos testes de contrato.

**Interfaces:**
- Produces: FluxoReconstrucao3D.iniciar(projetoId: String, fotos: List<EntradaImagemCaptura>, consentimentoExplicito: Boolean): ResultadoInicioReconstrucao.
- O fluxo só agenda envio com consentimento verdadeiro e no mínimo 3 fotos válidas.
- Resultado baixado é salvo em pasta do projeto/tarefa e validado por hash antes de ser disponibilizado.
- A saída da fase 4 é PLY + metadados; integração com malha imprimível pertence à fase 5.

- [ ] **Step 1: Write failing tests** para ausência de consentimento, menos de 3 fotos, falha na criação do pacote, envio retomável, cancelamento, download com hash incorreto e projeto offline sem tarefa remota.
- [ ] **Step 2: Run tests to verify RED.** Run: gradle testDebugUnitTest --tests '*FluxoReconstrucao3DTest'. Expected: fluxo de orquestração ainda não existe.
- [ ] **Step 3: Implement** orquestração e integração mínima com a navegação existente, sem alterar telas não relacionadas ou a identidade visual.
- [ ] **Step 4: Run tests to verify GREEN.** Run: gradle testDebugUnitTest --tests '*FluxoReconstrucao3DTest'. Expected: testes do fluxo passam.
- [ ] **Step 5: Run full verification.** Run: gradle testDebugUnitTest assembleDebug e python -m pytest server/tests -q. Expected: ambos passam; o APK é gerado e o servidor passa nos testes.
- [ ] **Step 6: Commit** feat(reconstrucao): integra fluxo hibrido opcional.

---

## Final Acceptance

- Android: gradle testDebugUnitTest assembleDebug passa.
- Server: python -m pytest server/tests -q passa.
- Contrato de API é testado dos dois lados com os mesmos fixtures de manifesto.
- Docker Compose valida e o serviço executa localmente sem publicar porta pública.
- Teste de integração com conjunto de fotos licenciado/produzido pelo projeto registra número de imagens, câmeras registradas, pontos esparsos/densos, duração, pico de RAM e resultado.
- Se não houver GPU, o relatório deixa explícito que apenas o pipeline esparso foi validado.
- PR é revisado por diff e testes; só pode ser mesclado com CI verde e aprovação do responsável.
