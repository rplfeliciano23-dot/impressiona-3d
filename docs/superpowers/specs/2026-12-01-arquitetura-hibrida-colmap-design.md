# Arquitetura híbrida de reconstrução 3D com COLMAP

**Estado:** aprovada em 2026-12-01  
**Projeto:** Impressiona 3D  
**Plataforma:** Android nativo, com servidor opcional

## 1. Intenção

Transformar conjuntos de fotografias multiângulo em reconstruções 3D de maior qualidade, sem tornar a conexão com servidor obrigatória para usar o aplicativo.

O celular continua sendo o centro do fluxo: captura, avaliação das imagens, organização do projeto, visualização e edição. O servidor é um acelerador opcional para as etapas fotogramétricas pesadas.

## 2. Objetivos

- Reutilizar a captura guiada CameraX, a avaliação de qualidade e a prova de conceito ARCore Depth existentes.
- Padronizar um pacote de captura versionado, verificável e independente do fornecedor de servidor.
- Adotar COLMAP como motor principal de Structure-from-Motion e Multi-View Stereo no servidor.
- Permitir envio em partes, retomada, consulta de progresso, cancelamento e exclusão de tarefas.
- Manter projetos e edição local acessíveis offline.
- Devolver nuvens de pontos e dados da reconstrução para a próxima etapa de reparação de malha.
- Proteger as fotografias com consentimento explícito, autenticação por tarefa, limites e retenção configurável.

## 3. Fora de escopo nesta fase

- Hospedagem pública, contratação de nuvem ou escolha de fornecedor comercial.
- Integração com Meshy ou outro serviço de geração de modelos por IA.
- Executar COLMAP dentro do APK.
- Prometer reconstrução completa a partir de uma única fotografia.
- Considerar a nuvem de pontos COLMAP automaticamente pronta para impressão.
- Converter automaticamente profundidade ARCore em poses fotográficas sem sincronização comprovada.
- Substituir a modelagem manual, a biblioteca de modelos ou os fluxos atuais do aplicativo.

## 4. Arquitetura aprovada

### Android

- CameraX continua responsável pela captura multiângulo.
- O avaliador de qualidade continua oferecendo feedback de nitidez, exposição e movimento.
- O aplicativo cria um pacote de captura versionado, com fotografias originais, manifesto, dimensões, horários, identificadores das posições guiadas, métricas de qualidade e hashes SHA-256.
- O aplicativo mantém os arquivos originais e cria uma cópia temporária para envio.
- A visualização, os projetos e a edição local não dependem do servidor.
- WorkManager mantém o envio e a consulta de tarefas retomáveis após encerramento do processo, respeitando conectividade e cancelamento.

### Servidor opcional

- API HTTP versionada e independente de fornecedor.
- Recebe o manifesto e blocos do pacote, valida tamanho, integridade e autorização.
- Mantém uma fila de tarefas e executa COLMAP em processo isolado.
- CPU é suficiente para o primeiro teste de Structure-from-Motion esparso. Reconstrução densa será habilitada somente em ambiente com GPU compatível (CUDA ou backend suportado), sem bloquear o fluxo esparso.
- Devolve os resultados em um pacote de artefatos, inicialmente com nuvem de pontos PLY, câmeras/poses estimadas e metadados da execução.
- O servidor não produz nesta fase uma malha garantidamente fechada ou pronta para fatiamento.

### COLMAP

- Motor principal selecionado: COLMAP 4.2.1, release estável consultada na data desta especificação.
- Usar o fluxo CLI de extração de características, correspondência, mapeamento incremental e reconstrução.
- Reconstrução densa é um estágio opcional condicionado à disponibilidade de GPU.
- Fixar a versão e auditar licenças de dependências e da imagem/container antes de distribuir qualquer serviço. A licença BSD do COLMAP não substitui a auditoria das bibliotecas de terceiros.

## 5. Contrato de captura

O pacote conterá manifest.json e imagens numeradas com nomes seguros e determinísticos.

Cada imagem registra, quando disponível:
- nome interno e SHA-256;
- largura, altura e bytes;
- data/hora de captura;
- identificador e orientação guiada (azimute e elevação);
- métricas de qualidade calculadas durante a captura;
- metadados EXIF que possam ser lidos sem alterar a imagem original.

As posições orientadas pelo usuário são referências aproximadas, não poses físicas medidas. O COLMAP estima poses reais a partir das correspondências entre imagens. A captura guiada já entrega o objeto AnguloReferencia, mas a tela atual persiste principalmente as URIs; a fase 4 deverá passar a persistir metadados opcionais por foto. Projetos antigos continuam válidos e terão metadados ausentes, sem migração destrutiva.

A integração de dados ARCore Depth será posterior: só será incluída quando captura RGB, timestamp, intrínsecos, pose e profundidade estiverem sincronizados e cobertos por testes. A prova de conceito atual não satisfaz, sozinha, esse contrato.

## 6. Contrato HTTP inicial

Base: /api/v1.

- POST /jobs: cria tarefa e retorna jobId, token de upload, tamanho do bloco e blocos já recebidos.
- PUT /jobs/{jobId}/chunks/{index}: envia um bloco binário idempotente com hash.
- POST /jobs/{jobId}/complete: valida o pacote e coloca a tarefa na fila.
- GET /jobs/{jobId}: consulta estado, progresso e mensagem segura.
- POST /jobs/{jobId}/cancel: solicita cancelamento.
- GET /jobs/{jobId}/result: obtém o pacote de resultados quando concluído.
- DELETE /jobs/{jobId}: cancela quando necessário e solicita exclusão dos dados da tarefa.

Estados remotos: created, uploading, queued, processing, completed, failed e canceled. O aplicativo também representa estados locais waiting_upload e downloading.

Parâmetros iniciais do protótipo:
- até 60 fotografias por pacote;
- mínimo de 3 fotografias para solicitar fotogrametria;
- limite de pacote de 512 MiB;
- blocos de 8 MiB;
- hash SHA-256 do pacote e de cada bloco;
- token aleatório por tarefa, sem chave secreta global embutida no APK;
- HTTPS obrigatório fora de loopback de desenvolvimento;
- diretórios temporários isolados por tarefa;
- exclusão automática configurável, com padrão de 24 horas após conclusão ou falha.

Contrato dos corpos:
- POST /jobs recebe projectId, schemaVersion, packageName, packageSizeBytes, packageSha256, chunkCount e manifesto.
- POST /jobs responde jobId, uploadToken, chunkSizeBytes e receivedChunks.
- PUT /jobs/{jobId}/chunks/{index} recebe bytes binários e os cabeçalhos X-Chunk-SHA256 e Content-Length.
- POST /jobs/{jobId}/complete recebe packageSha256.
- GET /jobs/{jobId} responde state, progressPercent, message e updatedAt.
- GET /jobs/{jobId}/result responde application/zip com manifesto de artefatos e hashes.

Os limites serão centralizados em configuração e poderão ser ajustados após medições reais.

## 7. Segurança e privacidade

- O envio nunca começa sem ação afirmativa do usuário.
- A interface informa quantidade e tamanho aproximado das fotografias antes do envio.
- O token de tarefa concede acesso somente àquela tarefa e não substitui autenticação de conta numa futura versão multiusuário.
- Validar hash, quantidade, tamanho, formato e nomes antes de processar.
- Não aceitar caminhos fornecidos pelo cliente como caminhos de arquivo do servidor.
- Isolar processos COLMAP, limitar CPU, memória, duração e espaço temporário.
- Remover fotografias e artefatos conforme retenção configurada e oferecer exclusão antecipada.
- Não registrar tokens, imagens ou dados pessoais nos logs.

## 8. Compatibilidade com o projeto existente

A implementação deverá preservar CameraXCapturaGuiada.kt e o roteiro de 38 posições; AvaliadorQualidadeFoto.kt; ArCoreDepthCapture.kt e DepthPointCloudProjector.kt sem executar CameraX e sessão AR simultaneamente; Projeto3D, DadosMalha3D, repositório de projetos e exportador atual; visual, navegação e funcionalidades existentes.

Os novos componentes serão separados por responsabilidade. Não concentrar a lógica de reconstrução em MainActivity.kt. Não remover nem migrar os campos de fotos atuais sem necessidade comprovada. Adicionar metadados de ângulo por foto como campo opcional, com valor padrão vazio para compatibilidade retroativa.

## 9. Critérios de aceitação

1. Um pacote válido é criado sem alterar os arquivos originais.
2. Pacotes inválidos são recusados com mensagens específicas.
3. A transferência pode continuar de blocos já recebidos após interrupção.
4. Hash incorreto, bloco ausente, token inválido e pacote acima do limite são recusados.
5. Uma tarefa pode ser consultada, cancelada e excluída.
6. O processamento esparso pode ser executado sem GPU; a etapa densa é explicitamente marcada como indisponível quando não há GPU compatível.
7. O aplicativo retoma o estado de uma tarefa após encerramento do processo.
8. Abrir, visualizar e editar projetos existentes continua funcionando offline.
9. Os testes Android e os testes do servidor passam no CI.
10. Um teste físico no aparelho é documentado separadamente; sucesso em CI não será apresentado como validação de câmera/ARCore no dispositivo.

## 10. Decisões deixadas para a implementação

- O primeiro servidor será um protótipo auto-hospedável, executado por Docker, sem publicação pública.
- API em Python/FastAPI e executor COLMAP em contêiner isolado são a proposta de implementação, escolhida por simplicidade de integração e teste; não constituem compromisso com provedor de hospedagem.
- A primeira integração valida upload, fila e reconstrução esparsa. A reconstrução densa será habilitada apenas quando o ambiente de GPU estiver disponível.
- A etapa seguinte tratará de fusão de profundidade, geração/reparação de malha, topologia, escala e exportação imprimível.

## 11. Referências técnicas

- COLMAP changelog e releases: https://colmap.github.io/changelog.html
- COLMAP instalação e contêineres: https://colmap.github.io/install.html
- COLMAP repositório e licença: https://github.com/colmap/colmap
- Android WorkManager: https://developer.android.com/jetpack/androidx/releases/work/
- Android NDK/CMake já utilizado pelo projeto: app/build.gradle.kts e app/src/main/cpp/CMakeLists.txt
