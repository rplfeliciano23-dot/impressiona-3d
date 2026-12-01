# Plano técnico: Scanner 3D por câmera e fotografias

**Projeto:** Impressiona 3D  
**Data:** 01/12/2026  
**Escopo:** Android nativo; planejamento e auditoria, sem alteração do código funcional nesta etapa.  
**Branch:** `planejamento/scanner-3d-fotogrametria-android`

## 1. Objetivo e resultado esperado

Evoluir a área de câmera de um fluxo de cinco fotografias e reconstrução aproximada por silhuetas para um sistema de digitalização progressivo, capaz de produzir modelos 3D editáveis e preparar malhas para impressão.

O sistema deve oferecer três níveis claramente identificados:

1. **Reconstrução por silhuetas:** método atual, mantido como fallback e ferramenta de volume aproximado.
2. **Digitalização assistida por profundidade:** ARCore Depth/Raw Depth, quando o dispositivo suportar.
3. **Fotogrametria multi-imagem:** SfM + MVS, para reconstrução geométrica de maior fidelidade a partir de muitas fotos.

Uma fotografia isolada poderá gerar uma estimativa 2.5D/3D assistida por IA, mas nunca será apresentada como recuperação exata das partes ocultas.

## 2. Auditoria do estado atual do repositório

Arquivos examinados na branch `main`:

- `camera/CameraXCapturaGuiada.kt`
- `models/ConversorSilhuetaFoto.kt`
- `models/ReconstrutorCascaVisual.kt`
- `app/build.gradle.kts`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/cpp/CMakeLists.txt`
- `.github/workflows/android.yml`

### O que já existe

- CameraX 1.4.2 com Preview + ImageCapture, captura JPEG em qualidade 95 e armazenamento local.
- Roteiro de cinco posições: frente, lado direito, traseira, lado esquerdo e superior.
- Identificação do ângulo associado à fotografia.
- Permissão de câmera e FileProvider já configurados.
- ML Kit Subject Segmentation 16.0.0-beta1 já declarado.
- Conversão de imagem segmentada em máscara binária.
- Reconstrução de volume por interseção de três silhuetas, com resolução configurável de 8 a 96.
- Manifold 3.5.2 já integrado ao CMake/NDK, com opções de recursos opcionais desligadas.
- Android minSdk 26, compileSdk 35, Java 17 e Kotlin/JVM 17.
- Workflow GitHub Actions executa testes unitários e assembleDebug.

### Limitações observadas

- O roteiro de captura é fixo e tem somente cinco fotos. Não existe cobertura angular contínua nem indicador de regiões ainda não capturadas.
- A captura não implementa análise contínua de nitidez, exposição, sobreposição ou qualidade de textura.
- O algoritmo de silhuetas exige vistas ortogonais alinhadas. Não estima poses de câmera, não resolve perspectiva e não recupera concavidades invisíveis.
- Não foi encontrado pipeline SfM/MVS, nuvem de pontos multi-foto, registro de frames de profundidade nem texturização fotogramétrica.
- Não foi encontrada integração ARCore no Gradle/Manifest ou no código inspecionado.
- O ML Kit de segmentação é uma ferramenta de isolamento, não um reconstrutor 3D.
- A ponte Manifold existente deve ser reutilizada e ampliada; não adicionar outro kernel geométrico em paralelo.

## 3. Arquitetura-alvo

Separar captura, preparação, reconstrução e reparo em módulos com contratos de dados explícitos. Os nomes abaixo são propostas de organização, não arquivos já criados.

### 3.1 Captura e sessão

- `camera/ScannerSession`: identificador, timestamps, objeto, parâmetros e estado de sessão.
- `camera/CapturaMultiAngulo`: sequência de fotos configurável por anéis de elevação e posições.
- `camera/AnaliseQualidadeCaptura`: nitidez, exposição, tremor, enquadramento e sobreposição estimada.
- `camera/CoberturaCaptura`: mapa visual das áreas e ângulos cobertos, pendentes e repetidos.
- `camera/MetadadosFoto`: URI local, orientação, intrínsecos disponíveis, pose estimada, ângulo sugerido e qualidade.
- `camera/ScannerCameraX`: encapsula CameraX sem misturar UI com processamento.

Manter a captura local e utilizável sem rede. Preservar fotos originais e permitir repetir, excluir, reordenar, pausar e retomar a sessão.

### 3.2 Preparação das imagens

- `scan/segmentacao`: máscara automática e refinamento manual.
- `scan/normalizacao`: orientação EXIF, dimensões, balanço de resolução e conversão de cor.
- `scan/qualidade`: rejeição explicada de imagens borradas, escuras, estouradas ou redundantes.
- `scan/calibracao`: metadados/intrínsecos da câmera quando disponíveis.

A segmentação deve ser opcional na fotogrametria: remover o fundo indiscriminadamente pode eliminar textura útil, bordas finas ou partes do objeto. Guardar imagem original e máscara separadamente.

### 3.3 Motores de reconstrução com interface comum

Criar uma interface de domínio semelhante a `Reconstrutor3D`, com entradas de sessão, opções, progresso e cancelamento, e saída padronizada de nuvem de pontos, malha, textura, escala estimada, confiança e diagnóstico.

Implementações planejadas:

- `ReconstrutorSilhuetas`: adaptar o atual sem removê-lo.
- `ReconstrutorARCore`: captura e acumulação de depth + poses de câmera.
- `ReconstrutorFotogrametria`: SfM + MVS executado por backend ou binário nativo validado.
- `EstimadorProfundidadeIA`: estimativa monocular para prévia e fluxo 2.5D, não substituto de fotogrametria.

### 3.4 Pós-processamento e impressão

- Registro e fusão de nuvens de pontos.
- Remoção de outliers e ruído.
- Reconstrução de superfície e geração de malha.
- Reparação com Manifold já existente, após conversão de dados e testes.
- Suavização e simplificação com limites de erro.
- Estimativa de escala com referência física conhecida ou dimensão informada.
- Diagnóstico de malha fechada, normais, componentes, faces degeneradas e auto-interseções.
- Exportação de alta fidelidade em 3MF; STL como formato de compatibilidade.
- Preservar textura e malha original separadamente da malha reparada para impressão.

## 4. Avaliação de tecnologias, licenças e compatibilidade

| Tecnologia | Papel possível | Licença/condição | Compatibilidade e decisão |
|---|---|---|---|
| CameraX | Captura e análise de frames | AndroidX; verificar notices das dependências transitivas | Já usada em 1.4.2. Não atualizar agora sem teste; adicionar ImageAnalysis somente para qualidade/overlap comprovados. |
| ARCore Depth / Raw Depth | Profundidade por frame e nuvem de pontos | SDK Google; revisar termos do SDK e serviços Google aplicáveis | Disponibilidade limitada por aparelho e sessão. Detectar suporte em runtime; não tornar requisito obrigatório. |
| COLMAP | SfM + MVS | BSD-3-Clause para COLMAP; dependências de terceiros têm licenças próprias | Pipeline amplo, mas dependências nativas pesadas e desktop-first. Não embutir no APK nesta fase. Avaliar backend isolado e/ou extração de componentes após auditoria de dependências. |
| AliceVision / Meshroom | Referência de pipeline fotogramétrico | MPL-2.0; verificar licenças dos componentes e executáveis distribuídos | Meshroom é toolbox desktop. Usar como referência de fluxo e benchmark; não copiar pacote desktop para Android. |
| openMVG | Geometria multi-view e SfM | MPL-2.0 com subcomponentes MIT/BSD/LGPL documentados | Candidato para prova nativa isolada; revisar build ARM64/NDK e todas as dependências antes de adoção. |
| ARCore Depth | Mapas de profundidade | Documentação Google | Compatibilidade varia. A lista oficial inclui moto g54 5G com Depth API, mas o app deve testar suporte na sessão antes de ativar. |
| Depth Anything V2 Small | Profundidade monocular estimada | Pesos Small Apache-2.0; Base/Large/Giant CC-BY-NC-4.0 | Candidato a experimento ONNX/Android; não adicionar pesos ao APK antes de medir tamanho, RAM, latência, temperatura e qualidade. |
| ML Kit Subject Segmentation | Isolamento do objeto | SDK Google; conferir termos/versão do artefato | Já declarado como 16.0.0-beta1. Manter como etapa opcional; avaliar estabilidade e comportamento offline antes de atualizar. |
| Manifold 3.5.2 | Booleanas e malhas robustas | Apache-2.0 | Já integrado ao CMake. Priorizar completar ponte JNI; não duplicar motor. |
| meshoptimizer | Otimização/simplificação de malhas | MIT | Candidato secundário para LOD/visualização. Não simplificar a malha de impressão sem limite de erro. |
| lib3mf | Leitura/escrita 3MF | BSD-2-Clause no projeto principal; auditar subdependências | Protótipo isolado posterior; não adicionar junto com o primeiro scanner. |

### Regras de licenciamento

1. Auditar não só a licença do repositório, mas também pesos, submódulos, modelos pré-treinados, bibliotecas transitivas e binários redistribuídos.
2. COLMAP BSD não significa que todo pacote de dependências compilado com ele seja automaticamente BSD.
3. MPL-2.0 exige atenção a modificações de arquivos cobertos e distribuição de código-fonte desses arquivos conforme a licença.
4. Não usar modelos Depth Anything Base/Large/Giant em um produto comercial sem resolver a restrição CC-BY-NC-4.0.
5. Manter inventário de dependências, versão/tag/commit, licença, notices e origem em documentação do projeto.
6. Não incorporar código AGPL de fatiadores ou scanners sem decisão específica de licenciamento.

## 5. Estratégia recomendada: híbrida, local-first

### Modo A — Fotos guiadas (fallback universal)

- Funciona em dispositivos sem ARCore Depth.
- Captura dois ou mais anéis ao redor do objeto, com ângulos de elevação distintos.
- Permite fotos de topo e base quando possível.
- Meta inicial configurável: 36 a 60 fotos, ajustável por tamanho/complexidade.
- Usa fotogrametria quando houver motor disponível; mantém silhuetas como prévia/fallback.
- Não exige conexão para capturar.

### Modo B — Escaneamento com ARCore Depth

- Verificar instalação/compatibilidade do ARCore.
- Consultar `isDepthModeSupported` e habilitar Depth somente se suportado.
- Coletar depth, confidence e pose da câmera.
- Filtrar pixels de baixa confiança e acumular pontos em coordenadas comuns.
- Exibir cobertura e instruções para mover o aparelho lentamente.
- Salvar dados de sessão para reconstrução e recuperação.
- Não assumir que Depth gera uma malha fechada pronta; completar com fusão, reconstrução e reparo.

### Modo C — Uma ou poucas fotos com IA

- Depth Anything V2 Small como prova de conceito.
- Gerar prévia 2.5D/volume aproximado e informar explicitamente a incerteza.
- Não inventar geometria oculta como se fosse medida.
- Sem upload de imagem por padrão; qualquer serviço remoto futuro exige consentimento explícito, explicação de custo e opção de exclusão.

## 6. Estratégia de processamento: não embutir desktop no APK

Recomendação inicial:

- **No aparelho:** captura, análise de qualidade, segmentação, ARCore depth quando disponível, visualização, armazenamento e operações leves.
- **Processamento local opcional:** apenas componentes que passem em benchmark real ARM64/NDK.
- **Backend remoto futuro:** fotogrametria de alta qualidade para sessões grandes, com consentimento, fila, progresso, cancelamento, limite de custo e política de retenção.
- **Sem integração paga automática:** qualquer provedor comercial/API permanece fora do escopo até aprovação separada.

A camada de domínio deve ser independente do local de execução para permitir alternar entre motor local e remoto sem reescrever a interface.

## 7. Plano por fases e critérios de aceite

### Fase 0 — Segurança e baseline (antes de qualquer integração)

- Confirmar build e testes da main.
- Guardar hash do commit base e relatório de tamanho do APK.
- Criar conjunto de fotos de teste com objetos pequenos, médios, orgânicos, técnicos, lisos, brilhantes e com textura.
- Criar arquivos de referência com dimensões medidas.
- Não alterar telas nem dependências nesta fase.

**Aceite:** baseline documentado; todos os testes atuais passam; nenhum arquivo funcional alterado.

### Fase 1 — Melhorar captura CameraX

- Criar sessão de digitalização persistente.
- Expandir captura para anéis configuráveis, com retomada e repetição.
- Adicionar análise de foco/nitidez, exposição e movimento.
- Criar guia de cobertura e avisos de sobreposição insuficiente.
- Preservar fotos originais, EXIF e metadados.
- Permitir escolher captura com ou sem segmentação.

**Aceite:** sessão de 36+ fotos completa, retomável, sem perda de arquivos; fotos borradas são sinalizadas; fotos originais continuam acessíveis; fluxo antigo de câmera continua funcional.

### Fase 2 — Prova de conceito ARCore Depth

- Adicionar ARCore como dependência isolada, fixada em versão estável escolhida após conferir release notes.
- Implementar verificação de disponibilidade e suporte Depth em runtime.
- Capturar mapas de profundidade e confidence com poses.
- Converter depth para nuvem de pontos e acumular frames.
- Criar fallback automático para fotos guiadas.
- Testar no moto g54 5G e ao menos um aparelho sem Depth.

**Aceite:** profundidade disponível no aparelho compatível; app não quebra quando indisponível; pontos com baixa confiança são filtrados; sessão pode ser cancelada e retomada; nenhuma exigência de Depth no Manifest que exclua aparelhos sem suporte.

### Fase 3 — Prova de conceito fotogrametria

- Benchmark comparativo de openMVG, COLMAP e processamento remoto controlado.
- Testar build ARM64/NDK apenas em branch experimental.
- Auditar dependências transitivas e licenças antes de compilar/distribuir.
- Comparar qualidade, tempo, RAM, tamanho binário, consumo térmico e estabilidade.
- Escolher um único caminho para MVP; não adicionar dois pipelines completos.

**Aceite:** reconstrução reproduzível em conjunto de fotos; câmeras estimadas; nuvem de pontos e malha geradas; métricas de erro documentadas; dependências/licenças aprovadas. Se o processamento local exceder os limites, escolher backend opcional sem comprometer captura offline.

### Fase 4 — IA monocular experimental

- Provar Depth Anything V2 Small via ONNX/NNAPI ou runtime alternativo.
- Verificar licença do arquivo de pesos exato e redistribuição.
- Medir tamanho, RAM de pico, tempo por imagem, bateria e temperatura.
- Comparar com silhueta atual e ARCore depth.

**Aceite:** desempenho estável em aparelho-alvo; resultado rotulado como estimativa; memória liberada corretamente; modelo não aumenta o APK principal sem justificativa.

### Fase 5 — Fusão, malha e impressão

- Registrar nuvens de pontos e reconstruções.
- Gerar malha e textura.
- Converter para representação Manifold por JNI.
- Implementar reparo e diagnóstico sem destruir a malha original.
- Gerar 3MF e STL.
- Comparar dimensões e tolerâncias com objeto físico medido.

**Aceite:** malha exportada reabre; dimensões físicas dentro da tolerância definida para cada classe de objeto; diagnóstico identifica malha aberta/degenerada; sólidos de teste passam na validação topológica; modelo original permanece recuperável.

### Fase 6 — Experiência final

- Tela de sessão com miniaturas, cobertura e progresso.
- Comparação lado a lado entre foto, nuvem, malha e modelo final.
- Ferramentas de recorte, escala, orientação, suavização e edição manual.
- Explicação sobre confiança e áreas estimadas.
- Opção de apagar fotos e dados intermediários.

**Aceite:** fluxo completo testado por usuário sem conhecimento técnico; todos os passos podem ser cancelados; nenhum dado é enviado à rede sem consentimento.

## 8. Testes e proteção contra regressões

- Executar `testDebugUnitTest` e `assembleDebug` em cada PR.
- Manter testes atuais de silhueta e malha sem relaxar as asserções para fazer build passar.
- Criar testes de sessão, orientação EXIF, persistência, cancelamento e recuperação.
- Criar testes com fotos sintéticas de geometria conhecida.
- Criar testes de qualidade de nuvem de pontos e erro de escala.
- Testar rotação de tela, interrupção de câmera, falta de espaço, permissão negada e processo encerrado.
- Testar aparelhos com e sem ARCore Depth.
- Registrar tamanho do APK/AAB, memória máxima e tempo de processamento.
- Manter a malha de origem e resultados intermediários até o usuário aceitar o resultado final.

### Política de branch e merge

- Implementar cada fase em branch própria.
- Não fazer commits diretamente na main.
- PR deve conter somente o escopo de uma fase.
- Não mesclar sem CI verde e revisão de diff.
- Se houver regressão visual ou funcional, reverter somente o commit da fase, sem restaurar snapshots antigos por cima de melhorias posteriores.
- Não substituir arquivos inteiros por versões históricas sem comparação de diff e testes.

## 9. Primeira sequência de implementação recomendada

1. Criar testes de regressão e fixtures de fotos, sem tocar na UI.
2. Refatorar a sessão de captura por trás da API atual, mantendo compatibilidade de callbacks.
3. Implementar cobertura multiângulo e qualidade de captura.
4. Criar spike ARCore Depth em branch separada.
5. Comparar openMVG/COLMAP para decisão de fotogrametria local ou remota.
6. Só então aprovar dependências definitivas.

**Fora do escopo desta etapa:** alterar telas, adicionar dependências, baixar pesos de IA, modificar o Manifest, mudar o CMake ou substituir o reconstrutor atual.

## 10. Referências oficiais

- CameraX: https://developer.android.com/media/camera/camerax
- CameraX ImageCapture: https://developer.android.com/media/camera/camerax/take-photo
- ARCore Depth: https://developers.google.com/ar/develop/java/depth/developer-guide
- ARCore Raw Depth: https://developers.google.com/ar/develop/c/depth/raw-depth
- Dispositivos compatíveis com ARCore: https://developers.google.com/ar/devices
- COLMAP: https://github.com/colmap/colmap
- Licença COLMAP: https://github.com/colmap/colmap/blob/main/doc/license.rst
- AliceVision: https://github.com/alicevision/AliceVision
- Meshroom: https://github.com/alicevision/meshroom
- openMVG: https://github.com/openMVG/openMVG
- Depth Anything V2: https://github.com/DepthAnything/Depth-Anything-V2
- Android Depth Anything: https://github.com/shubham0204/Depth-Anything-Android
- Manifold: https://github.com/elalish/manifold
- Licença Manifold: https://github.com/elalish/manifold/blob/master/LICENSE

---

**Status:** plano técnico registrado para revisão. Nenhuma dependência nova ou arquivo funcional do aplicativo foi alterado nesta entrega.
