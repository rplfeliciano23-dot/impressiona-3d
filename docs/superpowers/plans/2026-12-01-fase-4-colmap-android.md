# Fase 4 Android: cliente de reconstrução híbrida Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox syntax for tracking.

**Goal:** Preparar capturas multiângulo, criar pacotes verificáveis e permitir reconstrução remota opcional, retomável e segura no Impressiona 3D Android.

**Architecture:** O Android preserva as fotos originais, registra metadados de captura retrocompatíveis, cria ZIP por streaming e usa um cliente HTTP injetável com WorkManager. O servidor é tratado por contrato e pode ser simulado em todos os testes do app.

**Tech Stack:** Kotlin, AndroidX WorkManager 2.12.0, JUnit 4, org.json 20260814 somente em testes JVM.

**Spec:** docs/superpowers/specs/2026-12-01-arquitetura-hibrida-colmap-design.md  
**API Contract:** docs/superpowers/plans/2026-12-01-arquitetura-hibrida-colmap.md

## Global Constraints

- Android nativo; minSdk 26, compileSdk 35, Java/Kotlin JVM 17.
- Preservar CameraXCapturaGuiada, AvaliadorQualidadeFoto, ARCore POC, Projeto3D, editor e exportador.
- Não mudar fotosReferenciaUris nem quebrar projetos salvos antigos.
- Metadados de ângulo são opcionais; projetos antigos e fotos importadas carregam metadados ausentes.
- Pacote: mínimo 3 e máximo 60 imagens; máximo 512 MiB; blocos de 8 MiB.
- ZIP e upload por streaming; não carregar o pacote inteiro em memória.
- Consentimento explícito antes de qualquer envio.
- HTTPS fora de loopback de desenvolvimento; nenhum segredo global embutido no APK.
- WorkManager 2.12.0 para retomar trabalho de rede.
- Não integrar profundidade ARCore até sincronização RGB/depth/pose/intrínsecos ser comprovada.
- Não alterar a aparência geral do app nem concentrar novas regras em MainActivity.kt.

## Review Focus

1. URI local expirada, arquivo removido ou falta de permissão de leitura.
2. Projeto legado sem metadados e fotos importadas sem ângulos guiados.
3. ZIP interrompido, tamanho acima do limite e hash incorreto.
4. Upload parcialmente concluído, processo encerrado, token expirado e retry duplicado.
5. Projeto aberto offline, cancelamento durante envio e download corrompido.

---

### Task 1: Persistir metadados de captura e validar manifesto

**Files:**
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/models/MetadadosFotoReferencia.kt
- Modify: app/src/main/java/com/rplfeliciano/impressiona3d/models/Projeto3D.kt
- Modify: app/src/main/java/com/rplfeliciano/impressiona3d/data/RepositorioProjetos.kt
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/data/CodecMetadadosFotoReferencia.kt
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/ImagemCapturaManifesto.kt
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/ManifestoPacoteCaptura.kt
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/ValidadorPacoteCaptura.kt
- Test: app/src/test/java/com/rplfeliciano/impressiona3d/models/MetadadosFotoReferenciaTest.kt
- Test: app/src/test/java/com/rplfeliciano/impressiona3d/data/CodecMetadadosFotoReferenciaTest.kt
- Test: app/src/test/java/com/rplfeliciano/impressiona3d/reconstrucao/ValidadorPacoteCapturaTest.kt
- Modify: app/build.gradle.kts — org.json:json:20260814 somente em testImplementation.

**Interfaces:**
- MetadadosFotoReferencia(uri: String, posicaoCapturaId: String?, azimuteGraus: Int?, elevacaoGraus: Int?, capturadaEmEpochMs: Long?).
- Projeto3D.metadadosFotosReferencia: List<MetadadosFotoReferencia> = emptyList().
- CodecMetadadosFotoReferencia.serializar(lista): JSONArray e desserializar(array: JSONArray?): List<MetadadosFotoReferencia>.
- ImagemCapturaManifesto registra fileName, sha256, width, height, byteCount, capturedAtEpochMs e metadados de posição opcionais.
- ManifestoPacoteCaptura contém schemaVersion=1, projectId, createdAtEpochMs e imagens.
- ValidadorPacoteCaptura.validar(manifesto: ManifestoPacoteCaptura, arquivosPorNome: Map<String, File>): ResultadoValidacaoPacote.

- [ ] **Step 1: Write failing tests** para round-trip do codec, JSON legado sem a chave (lista vazia), metadados ausentes, manifesto válido com 3 fotos, rejeição de 2 ou menos e mais de 60, versão desconhecida, nomes duplicados/perigosos, dimensões/bytes inválidos e hash malformado.
- [ ] **Step 2: Run tests to verify RED.** Run: gradle testDebugUnitTest --tests '*MetadadosFotoReferenciaTest' --tests '*CodecMetadadosFotoReferenciaTest' --tests '*ValidadorPacoteCapturaTest'. Expected: falhas por ausência das classes e comportamento.
- [ ] **Step 3: Implement** modelo opcional, codec, persistência retrocompatível e manifesto/validador puros. Projetos antigos sem o campo continuam carregando sem alteração das URIs.
- [ ] **Step 4: Run tests to verify GREEN.** Run: gradle testDebugUnitTest --tests '*MetadadosFotoReferenciaTest' --tests '*CodecMetadadosFotoReferenciaTest' --tests '*ValidadorPacoteCapturaTest'. Expected: todos os testes passam.
- [ ] **Step 5: Run Android suite.** Run: gradle testDebugUnitTest. Expected: suíte existente e nova passa.
- [ ] **Step 6: Commit** feat(android): preserva metadados e valida manifesto de captura.

### Task 2: Criar pacote ZIP verificável por streaming

**Files:**
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/CriadorPacoteCaptura.kt
- Test: app/src/test/java/com/rplfeliciano/impressiona3d/reconstrucao/CriadorPacoteCapturaTest.kt

**Interfaces:**
- FonteImagemCaptura.abrir(uri: String): InputStream?.
- EntradaImagemCaptura(uri: String, metadados: MetadadosFotoReferencia?).
- PacoteCaptura3D(arquivo: File, manifesto: ManifestoPacoteCaptura, tamanhoBytes: Long, sha256: String).
- CriadorPacoteCaptura.criar(projectId: String, fotos: List<EntradaImagemCaptura>, fonte: FonteImagemCaptura, diretorioTemporario: File): PacoteCaptura3D.
- ZIP contém manifest.json e images/0001.ext ...; nunca inclui URI privada nem caminho local do dispositivo.

- [ ] **Step 1: Write failing tests** para ordem determinística, hash por imagem, hash/tamanho do pacote, preservação de originais, URI sem stream, erro de leitura, remoção de ZIP parcial, limite 512 MiB e extensão/conteúdo permitido.
- [ ] **Step 2: Run tests to verify RED.** Run: gradle testDebugUnitTest --tests '*CriadorPacoteCapturaTest'. Expected: classe/métodos ausentes.
- [ ] **Step 3: Implement** ZIP e SHA-256 por streaming; usar ContentResolver na implementação Android e fonte falsa baseada em arquivos temporários nos testes.
- [ ] **Step 4: Run tests to verify GREEN.** Run: gradle testDebugUnitTest --tests '*CriadorPacoteCapturaTest'. Expected: ZIP válido, hashes conferem e originais permanecem intactos.
- [ ] **Step 5: Run Android suite.** Run: gradle testDebugUnitTest. Expected: suíte completa passa.
- [ ] **Step 6: Commit** feat(android): cria pacote de captura por streaming.

### Task 3: Implementar contrato HTTP e persistência de tarefas

**Files:**
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/EstadoTarefaReconstrucao.kt
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/ContratoReconstrucaoRemota.kt
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/ClienteReconstrucaoHttp.kt
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/RepositorioTarefasReconstrucao.kt
- Test: app/src/test/java/com/rplfeliciano/impressiona3d/reconstrucao/EstadoTarefaReconstrucaoTest.kt
- Test: app/src/test/java/com/rplfeliciano/impressiona3d/reconstrucao/ClienteReconstrucaoHttpTest.kt

**Interfaces:**
- EstadoTarefaReconstrucao: AGUARDANDO_ENVIO, ENVIANDO, NA_FILA, PROCESSANDO, BAIXANDO, CONCLUIDA, FALHOU, CANCELADA.
- ClienteReconstrucaoRemota: suspend criarTarefa(request): CriarTarefaResponse; enviarBloco(jobId, token, indice, arquivo, offset, tamanho, sha256): ResultadoBloco; concluirEnvio(jobId, token, packageSha256); consultarTarefa(jobId, token): EstadoRemoto; cancelarTarefa(jobId, token); baixarResultado(jobId, token, destino): ResultadoDownload; excluirTarefa(jobId, token).
- RepositorioTarefasReconstrucao: salvar(tarefa), obter(jobId), listarAtivas().
- Transporte injetável para testes; HTTPS fora de loopback; streaming sem ByteArray do pacote completo.
- API usa POST /jobs, PUT /jobs/{id}/chunks/{index}, POST /complete, GET /jobs/{id}, POST /cancel, GET /result e DELETE /jobs/{id} sob /api/v1.

- [ ] **Step 1: Write failing tests** para transições válidas/inválidas, serialização/restauração, criação de tarefa, blocos enviados, retomada usando receivedChunks, token inválido, timeout, respostas HTTP, cancelamento e streaming.
- [ ] **Step 2: Run tests to verify RED.** Run: gradle testDebugUnitTest --tests '*EstadoTarefaReconstrucaoTest' --tests '*ClienteReconstrucaoHttpTest'. Expected: classes e métodos ausentes.
- [ ] **Step 3: Implement** DTOs, cliente HTTP com transporte injetável e repositório separado do RepositorioProjetos; não alterar schema de Projeto3D nesta tarefa.
- [ ] **Step 4: Run tests to verify GREEN.** Run: gradle testDebugUnitTest --tests '*EstadoTarefaReconstrucaoTest' --tests '*ClienteReconstrucaoHttpTest'. Expected: todos os cenários passam.
- [ ] **Step 5: Run Android suite.** Run: gradle testDebugUnitTest. Expected: suíte completa passa.
- [ ] **Step 6: Commit** feat(android): adiciona cliente e estados de tarefa remota.

### Task 4: Retomar operações com WorkManager

**Files:**
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/WorkerReconstrucaoRemota.kt
- Test: app/src/test/java/com/rplfeliciano/impressiona3d/reconstrucao/WorkerReconstrucaoRemotaTest.kt
- Modify: app/build.gradle.kts — androidx.work:work-runtime-ktx:2.12.0 e androidx.work:work-testing:2.12.0 em testImplementation.

**Interfaces:**
- Worker único por jobId; constraints de rede, progresso persistido, retry com backoff, cancelamento e recuperação após encerramento do processo.
- Consome CriadorPacoteCaptura, ClienteReconstrucaoRemota e RepositorioTarefasReconstrucao.

- [ ] **Step 1: Write failing tests** para agendamento único, rede indisponível, retry transitório, falha permanente, cancelamento e restauração após recriação do worker.
- [ ] **Step 2: Run tests to verify RED.** Run: gradle testDebugUnitTest --tests '*WorkerReconstrucaoRemotaTest'. Expected: worker ausente.
- [ ] **Step 3: Implement** worker e WorkManager 2.12.0; trabalho local e visualização de projetos não dependem dele.
- [ ] **Step 4: Run tests to verify GREEN.** Run: gradle testDebugUnitTest --tests '*WorkerReconstrucaoRemotaTest'. Expected: testes passam.
- [ ] **Step 5: Run Android suite and APK build.** Run: gradle testDebugUnitTest assembleDebug. Expected: testes e APK debug compilam.
- [ ] **Step 6: Commit** feat(android): retoma envio e processamento com WorkManager.

### Task 5: Integrar consentimento e resultado à tela atual

**Files:**
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/FluxoReconstrucao3D.kt
- Create: app/src/main/java/com/rplfeliciano/impressiona3d/reconstrucao/ConfirmacaoEnvioReconstrucao.kt
- Test: app/src/test/java/com/rplfeliciano/impressiona3d/reconstrucao/FluxoReconstrucao3DTest.kt
- Modify: app/src/main/java/com/rplfeliciano/impressiona3d/MainActivity.kt — somente estado e callback de TelaCriacao; manter a interface atual e salvar AnguloReferencia/timestamp junto à URI da foto CameraX.

**Interfaces:**
- FluxoReconstrucao3D.iniciar(projetoId: String, fotos: List<EntradaImagemCaptura>, consentimentoExplicito: Boolean): ResultadoInicioReconstrucao.
- ConfirmacaoEnvioReconstrucao mostra quantidade/tamanho estimado e exige confirmação explícita.
- Fotos importadas sem ângulo continuam com metadados nulos.
- Resultado PLY e metadados são salvos em pasta da tarefa e validados por hash; não integrar à malha imprimível nesta fase.

- [ ] **Step 1: Write failing tests** para ausência de consentimento, menos de 3 fotos, falha ao criar pacote, envio retomável, cancelamento, hash de download incorreto e projeto offline sem tarefa remota.
- [ ] **Step 2: Run tests to verify RED.** Run: gradle testDebugUnitTest --tests '*FluxoReconstrucao3DTest'. Expected: fluxo ausente.
- [ ] **Step 3: Implement** orquestração e confirmação de envio, conectando apenas o ponto necessário de TelaCriacao sem reestruturar MainActivity.
- [ ] **Step 4: Run tests to verify GREEN.** Run: gradle testDebugUnitTest --tests '*FluxoReconstrucao3DTest'. Expected: testes passam.
- [ ] **Step 5: Run full verification.** Run: gradle testDebugUnitTest assembleDebug. Expected: suíte passa e APK é gerado.
- [ ] **Step 6: Commit** feat(android): integra reconstrução remota opcional com consentimento.

## Final Acceptance

- gradle testDebugUnitTest assembleDebug passa.
- Testes do cliente usam servidor falso e não dependem de internet.
- Projetos antigos sem metadados carregam normalmente.
- O fluxo offline continua disponível.
- Um teste físico separado verifica permissões, acesso às URIs e retorno de rede; CI não substitui esse teste.
