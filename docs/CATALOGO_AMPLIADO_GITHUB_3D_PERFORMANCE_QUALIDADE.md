# Catálogo ampliado de projetos open source para o Impressiona 3D

**Data da pesquisa:** 30/11/2026  
**Alvo:** Android nativo (Kotlin, Jetpack Compose, OpenGL ES e C++/NDK)  
**Complemento de:** `docs/LEVANTAMENTO_FUNCOES_E_COMPONENTES_3D.md`

Este catálogo amplia a pesquisa de componentes e inclui ferramentas para velocidade, estabilidade, testes, diagnóstico e segurança. Ele não representa autorização automática para incorporar todos os projetos. A licença precisa ser conferida no commit/tag, nos módulos usados, nos modelos/pesos e nas dependências transitivas.

## 1. Decisões de seleção

Classificação usada:
- **Candidato direto:** tecnicamente adequado para uma prova de conceito ou integração controlada.
- **Referência técnica:** aprender arquitetura/algoritmos/UX; não copiar código automaticamente.
- **Atenção à licença:** licença copyleft, comercial/dual ou componentes com licenças diferentes exigem avaliação antes de distribuição.
- **Não incorporar agora:** grande, experimental, redundante ou incompatível com a arquitetura atual.

Regras:
1. Não adicionar dependências apenas para aumentar a lista de bibliotecas.
2. Medir APK/AAB, RAM, CPU, GPU, bateria, aquecimento e tempo de abertura antes/depois.
3. Não trocar o renderizador atual só por moda ou aparência.
4. Evitar duplicar bibliotecas que resolvem o mesmo problema.
5. Manter o núcleo geométrico independente da interface e usar adaptadores Kotlin/JNI.
6. Não fazer trabalho pesado na thread principal.
7. Cada operação destrutiva precisa de cópia de segurança/undo quando aplicável.
8. Registrar licenças, versões, avisos, origem e alterações.

## 2. Bibliotecas de geometria, CAD e malhas

| Projeto | Link | Licença / observação | Avaliação para o app |
|---|---|---|---|
| Manifold | https://github.com/elalish/manifold | Apache-2.0 | **Candidato direto prioritário.** Já há protótipo JNI. Completar união, diferença e interseção com malhas reais, conversão de dados e testes de robustez. |
| meshoptimizer | https://github.com/zeux/meshoptimizer | MIT | **Candidato direto.** Simplificação/otimização de malhas e redução de custo de renderização. Aplicar tolerância e proteger cotas/arestas críticas. |
| MeshLib | https://github.com/MeshInspector/MeshLib | Verificar licença exata e modelo comercial do SDK por versão/módulo | Referência forte para booleanas, reparo, remalhamento, offsets, triangulação de nuvem de pontos, ICP, colisão e SDF. Comparar desempenho/recursos com Manifold antes de escolher. |
| Open3D | https://github.com/isl-org/Open3D | MIT | Referência/candidato para nuvem de pontos, registro ICP, reconstrução, filtros e processamento. Avaliar tamanho e custo de portar o subconjunto necessário ao Android. |
| OpenMesh | https://www.graphics.rwth-aachen.de/software/openmesh/ | BSD-3-Clause (confirmar distribuição/versão) | Estrutura half-edge para edição topológica e operações em malhas. Comparar com estrutura própria e Manifold. |
| libigl | https://github.com/libigl/libigl | MPL-2.0; alguns componentes/dependências podem ter termos adicionais | Algoritmos de geometria, deformação, parametrização, remalhamento e processamento. Selecionar módulos individualmente. |
| CGAL | https://github.com/CGAL/cgal | GPL/comercial dual em muitos componentes; confirmar package exato | Geometria computacional, triangulação, reconstrução e operações robustas. Não incorporar sem análise da licença comercial. |
| Open CASCADE Technology | https://github.com/Open-Cascade-SAS/OCCT | LGPL-2.1 com exceção de distribuição da OCCT; revisar termos e dependências | Kernel CAD industrial: B-rep, sólidos paramétricos, STEP/IGES, operações booleanas, fillet/chamfer. Muito poderoso, mas pesado para Android e exige estudo NDK/build. |
| OpenVDB | https://github.com/AcademySoftwareFoundation/openvdb | MPL-2.0 | Volumes esparsos, voxels, SDF, hollowing e operações volumétricas. Potencial para escultura/remalhamento, mas footprint e memória altos. |
| Instant Meshes | https://github.com/wjakob/instant-meshes | BSD-3-Clause; projeto com manutenção limitada | Referência para remalhamento orientado a campos e quad-remesh. Não é prioridade para malha de impressão triangular. |
| PoissonRecon | https://github.com/mkazhdan/PoissonRecon | Verificar licença no repositório e versão | Reconstrução de superfície a partir de pontos orientados. Candidato de pesquisa para scans, não integrar sem teste de memória/escala. |
| trimesh | https://github.com/mikedh/trimesh | MIT | Excelente referência Python para leitura, análise, transformações, validação e exportação de malhas; não é biblioteca Android nativa pronta. |
| pymeshfix | https://github.com/pyvista/pymeshfix | MIT (confirmar dependências) | Referência para reparo de malhas e fechamento de furos via MeshFix. Implementação Python, não integrar diretamente ao app Android. |
| admesh | https://github.com/admesh/admesh | GPL-2.0 | Diagnóstico/reparo de STL. Útil como referência de testes; não incorporar em app distribuído sem resolver obrigações GPL. |
| meshseal | https://github.com/jkavalik/meshseal | Confirmar licença e maturidade na versão avaliada | Pipeline de reparo de STL com vários estágios e corpus de testes. Avaliar como benchmark/referência, não presumir integração pronta. |

### Capacidades geométricas a cobrir

- União, diferença, interseção e corte por plano.
- Extrusão de faces/regiões, revolução, loft e sweep.
- Filete, chanfro, casca e espessura mínima.
- Remalhamento uniforme/adaptativo e subdivisão.
- Decimação com tolerância dimensional.
- Detecção e reparo de buracos, auto-interseções e componentes desconectados.
- Normais, orientação, arestas não-manifold e faces degeneradas.
- Colisão entre peças, distância mínima e encaixe.
- Medição de volume, área, espessura, distância e ângulo.
- Conversão entre malha triangular, B-rep e representação voxel/SDF quando necessário.

## 3. Digitalização, fotogrametria e nuvens de pontos

| Projeto | Link | Licença / observação | Avaliação |
|---|---|---|---|
| Open3D | https://github.com/isl-org/Open3D | MIT | Registro ICP, filtragem, downsampling, TSDF, reconstrução e visualização de nuvens. |
| COLMAP | https://github.com/colmap/colmap | BSD-3-Clause | Fotogrametria SfM/MVS madura; normalmente exige recursos de desktop/GPU. Referência para processamento multi-view e eventual backend opcional. |
| OpenMVG | https://github.com/openMVG/openMVG | MPL-2.0 (confirmar módulos) | Structure-from-Motion, calibração e reconstrução multi-view. |
| OpenMVS | https://github.com/cdcseacave/openMVS | AGPL-3.0 | Multi-view stereo e reconstrução densa. Atenção forte à licença antes de distribuição/serviço. |
| AliceVision / Meshroom | https://github.com/alicevision/AliceVision | MPL-2.0 no núcleo, conferir dependências e módulos | Pipeline fotogramétrico completo e referência de etapas, mas desktop e pesado. |
| ARCore Raw Depth Codelab | https://github.com/google-ar/codelab-raw-depth-api | Exemplo oficial; verificar licença do código e dependências | Base para captura de profundidade e mapa de confiança em aparelhos compatíveis. |
| ScanDot | https://github.com/faizwashere/ScanDot | Verificar licença/estado atual | Exemplo Android de captura ARCore Depth e visualização de point cloud; protótipo, não scanner metrológico. |
| 3d-recon | https://github.com/ChRotsides/3d-recon | AGPL/GPL em componentes conforme projeto; revisar árvore completa | Estudo de reconstrução de ambientes com câmera/IMU, profundidade monocular e TSDF no aparelho. Não copiar sem decisão de licença. |
| DenseFrame | https://github.com/RandoTeam/denseframe | Verificar licença e maturidade; early alpha | Referência de armazenamento local determinístico de capturas Raw Depth e pipeline de processamento. |
| Splatman | https://github.com/HunterColes/Splatman | Verificar licença | Gaussian splatting no Android para visualização/captura; splats não equivalem a malha watertight para impressão. |
| Structura | https://github.com/sinhaankur/Structura | MIT conforme repositório; verificar maturidade | Referência para captura, limpeza, decimação, medição e exportação. |
| Depth Anything V2 | https://github.com/DepthAnything/Depth-Anything-V2 | Licença do código e pesos varia por variante; conferir especificamente | Estimativa monocular de profundidade; não fornece geometria oculta verdadeira nem escala métrica automaticamente. |
| DUSt3R | https://github.com/naver/dust3r | CC BY-NC-SA 4.0 | Reconstrução multi-view interessante, mas restrição não comercial impede uso comercial sem autorização/licença alternativa. |
| TripoSR | https://github.com/VAST-AI-Research/TripoSR | Código MIT; conferir pesos | Geração 3D de uma imagem; candidato para prova de conceito, não Android pronto. |

**Estratégia recomendada:** CameraX + sequência guiada de fotos como primeira etapa; ARCore Depth quando suportado; reconstrução single-image como estimativa; multi-view/photogrammetry como caminho de maior fidelidade. Não prometer escala exata sem calibração por referência conhecida.

## 4. Imagem, IA e inferência local

| Projeto | Link | Licença / observação | Uso |
|---|---|---|---|
| OpenCV | https://github.com/opencv/opencv | Apache-2.0 nas versões atuais; confirmar versão | Processamento de imagem, filtros, calibração, contornos, segmentação clássica e visão computacional. |
| ONNX Runtime | https://github.com/microsoft/onnxruntime | MIT | Execução de modelos ONNX em CPU e aceleradores suportados. Avaliar Android package size, NNAPI e delegados. |
| LiteRT (TensorFlow Lite) | https://github.com/google-ai-edge/LiteRT | Apache-2.0; conferir pacote/versão | Inferência móvel otimizada e delegados para aceleração quando disponíveis. |
| MediaPipe | https://github.com/google-ai-edge/mediapipe | Apache-2.0 | Pipelines de visão, segmentação, detecção e tarefas de câmera. |
| Segment Anything 2 | https://github.com/facebookresearch/sam2 | Código Apache-2.0; pesos e requisitos devem ser verificados | Segmentação de objeto em imagens/vídeo; modelos grandes, não presumir execução local em qualquer celular. |
| rembg | https://github.com/danielgatis/rembg | MIT; modelos/pesos devem ser verificados | Remoção de fundo como referência de pipeline. Projeto Python, não Android pronto. |
| U²-Net | https://github.com/xuebinqin/U-2-Net | Licença do código/pesos precisa ser confirmada na distribuição usada | Segmentação de primeiro plano e remoção de fundo; avaliar modelo reduzido/ONNX. |
| Real-ESRGAN | https://github.com/xinntao/Real-ESRGAN | BSD-3-Clause no código; verificar pesos | Aumento/restauração de resolução de imagens de referência, opcional. |
| Depth Anything V2 | https://github.com/DepthAnything/Depth-Anything-V2 | Verificar variante e licença dos pesos | Profundidade monocular para relevo e estimativa geométrica. |
| TripoSR | https://github.com/VAST-AI-Research/TripoSR | MIT para código; pesos separados | Geração de modelo a partir de uma foto. Benchmark Android obrigatório antes de decidir. |

Política de IA:
- Mostrar tamanho do modelo e espaço necessário antes do download.
- Permitir apagar pesos e cache.
- Executar inferência em dispatcher/background worker, com cancelamento e progresso.
- Fazer detecção de capacidade e fallback sem travar o app.
- Não enviar fotos a serviço externo sem consentimento claro.
- Proteger chaves/API em backend, nunca embutir segredo permanente no APK.
- Manter resultado editável e identificá-lo como estimativa.

## 5. Importação, exportação e formatos 3D

| Projeto | Link | Licença / observação | Uso |
|---|---|---|---|
| Assimp | https://github.com/assimp/assimp | BSD-3-Clause | Importação ampla de formatos como OBJ, STL, PLY, glTF/GLB, 3DS, FBX, DAE, DXF, STEP/IFC-STEP conforme build e módulos. É grande; compilar somente formatos necessários. |
| lib3mf | https://github.com/3MFConsortium/lib3mf | BSD-2-Clause | Leitura, gravação, conversão e validação 3MF. Candidato para preservar unidades, componentes e metadados. |
| tinygltf | https://github.com/syoyo/tinygltf | MIT | Leitor/escritor glTF/GLB em C++; opção leve para modelos e materiais. |
| fast_obj | https://github.com/thisistherk/fast_obj | MIT | Leitura OBJ enxuta; comparar com Assimp. |
| stb | https://github.com/nothings/stb | Public Domain / MIT dual conforme arquivos | Utilitários single-header para imagem e fontes; revisar avisos individuais. |
| draco | https://github.com/google/draco | Apache-2.0 | Compressão de geometria 3D para reduzir transmissão/armazenamento, quando o formato/pipeline permitir. |
| meshoptimizer | https://github.com/zeux/meshoptimizer | MIT | Otimização de índices, vértices, cache GPU e compressão de malha. |
| Open CASCADE | https://github.com/Open-Cascade-SAS/OCCT | LGPL com exceção; revisar | Importação/exportação CAD STEP/IGES e kernel paramétrico, com footprint elevado. |

Formatos a planejar: STL binário/ASCII, OBJ/MTL, PLY, GLB/glTF, 3MF, AMF, STEP/STP, IGES, DXF e formatos nativos do projeto. A importação deve validar cabeçalhos, limites de tamanho, índices, NaN/Infinity, dimensões absurdas e arquivos malformados.

## 6. Fatiadores e impressão 3D

| Projeto | Link | Licença / observação | Avaliação |
|---|---|---|---|
| OrcaSlicer | https://github.com/SoftFever/OrcaSlicer | AGPL-3.0 | Motor e perfis ricos; integração exige cumprimento AGPL e adaptação NDK. |
| PrusaSlicer | https://github.com/prusa3d/PrusaSlicer | AGPL-3.0 | Motor maduro FDM/MSLA, perfis e fatiamento. |
| CuraEngine | https://github.com/Ultimaker/CuraEngine | AGPL-3.0 | Motor C++ de geração G-code, separado da interface Cura. |
| MobileSlicer | https://github.com/MobileSlicerApp/MobileSlicer | AGPL-3.0 conforme repositório | Exemplo Android Kotlin/Compose com fatiamento local e preview. |
| OrcaSlicer-Mobile | https://github.com/Gadorach/OrcaSlicer-Mobile | Verificar licença e origem do engine/patches | Exemplo de portar Orca para Android; conferir diferenças e obrigações AGPL. |
| orcaslicer-android | https://github.com/LucasCoraca/orcaslicer-android | Verificar licença e estado do port | Referência de funcionalidades do OrcaSlicer no Android, incluindo importação, edição, perfis e G-code. |
| OrkanSlicer | https://github.com/Gpanazio/OrkanSlicer | Verificar licença upstream/fork | Fork experimental Android de slicer Orca. Não usar APK de terceiros como dependência; auditar fonte e cadeia de origem. |
| trioslicer | https://github.com/tomppi/trioslicer | Conferir licenças dos três engines e modificações | Referência para alternar Cura, Prusa e Orca no Android. |
| Lumen | https://github.com/Cuylerleon96/lumen | AGPL-3.0-or-later | Exemplo Android FDM + resina/MSLA, com hollowing, ilhas, perfis e writers. Licença copyleft forte. |

Recursos de impressão que podem diferenciar o app:
- Biblioteca de impressoras e perfis editáveis.
- Verificação de volume útil, colisão com mesa e altura.
- Orientação automática com objetivo de reduzir suportes.
- Estimativa de suporte, material, tempo e custo baseada em fatiamento real.
- Detecção de ilhas, paredes finas, pontes e saliências.
- Hollowing, furos de drenagem e suportes para resina.
- Calibração de fluxo, temperatura, retração, pressure advance e primeira camada.
- Preview por camada, tipo de linha, ferramenta e material.
- Verificação de G-code antes de enviar.
- Comunicação com impressoras por protocolos documentados e opt-in.

**Aviso:** os repositórios de slicers listados são majoritariamente AGPL. Não incorporar nem distribuir binários derivados sem resolver as obrigações legais e de disponibilização do código-fonte correspondente.

## 7. Renderização e experiência 3D

| Projeto | Link | Licença / observação | Uso |
|---|---|---|---|
| Filament | https://github.com/google/filament | Apache-2.0 | Renderização PBR de alta qualidade, Android GLES 3/Vulkan, glTF e materiais. Avaliar como alternativa/futuro backend, não trocar OpenGL atual sem benchmark comparativo. |
| SceneView | https://github.com/sceneview/sceneview | Apache-2.0 | Camada Compose/Filament/ARCore; facilita viewer GLB, gestos e AR. Atenção à versão atual e requisitos de AGP/Kotlin/compileSdk. |
| libGDX | https://github.com/libgdx/libgdx | Apache-2.0 | Framework de jogos/renderização multiplataforma; provavelmente não necessário no app nativo atual. |
| bgfx | https://github.com/bkaradzic/bgfx | BSD-2-Clause | Abstração gráfica cross-platform; alternativa de engine, mas aumenta complexidade. |
| Dear ImGui | https://github.com/ocornut/imgui | MIT | UI técnica para ferramentas internas/debug, não substituir interface Compose do usuário final. |
| KTX-Software | https://github.com/KhronosGroup/KTX-Software | Apache-2.0 | Compressão/transcodificação de texturas KTX2/Basis para reduzir memória e carga de GPU, se renderer suportar. |
| glTF Sample Assets | https://github.com/KhronosGroup/glTF-Sample-Assets | Licenças variam por asset | Arquivos de teste para validar materiais, texturas, animações e importação; checar cada asset. |

O renderizador atual OpenGL ES deve continuar até existir comparação mensurável de:
- FPS e estabilidade durante gestos;
- uso de memória gráfica;
- tamanho do APK;
- tempo de carregamento;
- compatibilidade com GPUs comuns;
- qualidade de materiais e transparência;
- consumo térmico em sessão longa.

## 8. Velocidade, fluidez e uso de memória no Android

| Projeto | Link | Licença / observação | Aplicação |
|---|---|---|---|
| Android Performance Samples | https://github.com/android/performance-samples | Apache-2.0 | **Candidato direto de referência.** Macrobenchmark, Microbenchmark, Baseline Profiles, JankStats e tracing de recomposição Compose. |
| Android Performance Codelab | https://github.com/android/codelab-android-performance | Apache-2.0 | Receitas oficiais para medir startup e gerar Baseline Profiles. |
| LeakCanary | https://github.com/square/leakcanary | Apache-2.0 | **Candidato direto para debug.** Detectar vazamentos de Activity, Context, telas, viewers e objetos grandes. Remover/desativar em release conforme configuração. |
| Coil | https://github.com/coil-kt/coil | Apache-2.0 | Carregamento de imagens Compose com cache, downsampling e cancelamento. Só adotar se houver necessidade real de thumbnails/galeria; não duplicar cache de bitmaps sem plano. |
| Sentry Android | https://github.com/getsentry/sentry-java | MIT para SDK; serviço pode ter plano pago e telemetria precisa de consentimento/política | Capturar crashes, ANRs, traces e falhas nativas com privacidade configurada. Alternativa opcional; não é necessário para build funcionar. |
| AndroidX Macrobenchmark | https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview | Biblioteca AndroidX; confirmar versão compatível | Medir inicialização fria/quente, transições e fluxos de edição. |
| AndroidX Baseline Profiles | https://developer.android.com/topic/performance/baselineprofiles/overview | Biblioteca AndroidX | Melhorar tempo de inicialização e execução dos caminhos comuns via pré-compilação ART. |
| AndroidX JankStats | https://developer.android.com/topic/performance/jankstats | Biblioteca AndroidX | Detectar frames lentos e associar jank a telas/estados. |
| Perfetto | https://github.com/google/perfetto | Apache-2.0 | Diagnóstico de CPU, GPU, scheduler, memória e travamentos com traces. |
| Android Studio Profiler | https://developer.android.com/studio/profile | Ferramenta oficial | Medir CPU, memória, rede, energia e heap no aparelho. |
| Simpleperf | https://android.googlesource.com/platform/system/extras/+/master/simpleperf/ | Código AOSP; confirmar licença/uso | Perfil de CPU nativo e Java, especialmente motor geométrico. |
| R8 | https://r8.googlesource.com/r8 | Ferramenta Android; conferir licença e integração AGP | Shrink, otimização e obfuscação de release. Usar configuração correta e validar reflection/JNI keep rules. |

Otimizações de implementação a aplicar por medição:
- Mover geração de malha, importação, exportação e IA para Dispatchers.IO/Default ou WorkManager, nunca bloquear UI.
- Cancelar jobs ao sair de telas e liberar recursos nativos/GL no ciclo de vida correto.
- Evitar recomposição Compose excessiva; estabilizar estado e separar viewport de painéis.
- Usar listas lazy para bibliotecas e galerias.
- Downsample thumbnails; não carregar fotos originais em resolução máxima na lista.
- Cache LRU limitado por bytes, não por quantidade arbitrária de bitmaps.
- Usar buffers diretos e reutilização de arrays no caminho nativo quando seguro.
- Evitar cópias completas de malha em cada gesto; usar snapshots/undo por deltas ou checkpoints.
- Decimar previews de modelos muito densos, preservando malha original para exportação.
- Fazer renderização sob demanda quando não houver interação, após benchmark que prove fluidez.
- Liberar texturas, buffers, VAOs/VBOs e contextos GL sem vazamentos.
- Restringir concorrência de operações pesadas e adaptar qualidade a memória disponível.
- Monitorar temperatura e reduzir qualidade quando houver thermal throttling.

## 9. Correção de erros, testes e prevenção de regressões

| Projeto/ferramenta | Link | Licença / observação | Aplicação |
|---|---|---|---|
| Maestro | https://github.com/mobile-dev-inc/maestro | Apache-2.0 | **Candidato direto para E2E.** Automatizar abertura, navegação, criar peça, esculpir, desfazer, salvar, reabrir, importar e exportar. |
| Robolectric | https://github.com/robolectric/robolectric | Apache-2.0 (conferir release) | Testes Android JVM mais rápidos sem emulator para lógica que depende de APIs Android simuláveis. |
| Paparazzi | https://github.com/cashapp/paparazzi | Apache-2.0 | Testes de screenshot para detectar regressões visuais em Compose sem aparelho/emulador. |
| Roborazzi | https://github.com/takahirom/roborazzi | Apache-2.0 (confirmar versão) | Alternativa/complemento de screenshot testing para Compose e testes instrumentados. |
| AndroidX Compose UI Test | https://developer.android.com/develop/ui/compose/testing | AndroidX | Testar semântica, cliques, acessibilidade, estados e navegação. |
| AndroidX Test / Espresso / UI Automator | https://github.com/android/android-test | Apache-2.0 | Testes instrumentados e integração com sistema Android. |
| JUnit | https://github.com/junit-team/junit5 | EPL-2.0 / EPL-1.0; verificar módulos | Testes unitários JVM; projeto já pode usar JUnit 4, evitar migração desnecessária. |
| MockK | https://github.com/mockk/mockk | Apache-2.0 | Mocks Kotlin para serviços, repositórios e casos de uso. |
| Turbine | https://github.com/cashapp/turbine | Apache-2.0 | Testar Flow/StateFlow e estados assíncronos. |
| Kover | https://github.com/Kotlin/kotlinx-kover | Apache-2.0 | Cobertura de testes Kotlin. |
| Detekt | https://github.com/detekt/detekt | Apache-2.0 | Análise estática, complexidade e code smells Kotlin. |
| ktlint | https://github.com/ktlint/ktlint | MIT | Formatação e regras de estilo Kotlin. |
| Android Lint | https://developer.android.com/studio/write/lint | Android SDK/AGP | Detectar erros de API, recursos, acessibilidade, compatibilidade e problemas Android. |
| Dependency Analysis Gradle Plugin | https://github.com/autonomousapps/dependency-analysis-android-gradle-plugin | Verificar licença e versão | Encontrar dependências não usadas, transitivas mal declaradas e dependências redundantes. |
| FOSSLight Android Dependency Scanning | https://github.com/fosslight/android-dependency-scanning | Verificar licença/compatibilidade Gradle | Gerar relatório de dependências, licenças e avisos OSS. |
| OSV-Scanner | https://github.com/google/osv-scanner | Apache-2.0 | Verificar vulnerabilidades conhecidas nas dependências e lockfiles. |
| CodeQL | https://github.com/github/codeql | Ferramenta GitHub; licença/uso depende do produto | Análise estática de segurança no CI. |
| Cppcheck | https://github.com/danmar/cppcheck | GPL-3.0 para ferramenta | Executar no CI como ferramenta externa de análise C/C++; não incorporar no APK. |
| clang-tidy | https://clang.llvm.org/extra/clang-tidy/ | Apache-2.0 com LLVM exceptions | Detectar problemas e padrões perigosos no C++/JNI. |
| AddressSanitizer / UndefinedBehaviorSanitizer | https://clang.llvm.org/docs/AddressSanitizer.html | Toolchain Clang/LLVM | Builds de teste para detectar acesso inválido, use-after-free e comportamento indefinido no motor nativo. |
| libFuzzer | https://llvm.org/docs/LibFuzzer.html | LLVM | Fuzzing de parser STL/OBJ/3MF e conversores geométricos com arquivos malformados. |
| GitHub Actions | https://github.com/features/actions | Serviço GitHub; runners/uso podem ter limites | CI para build, unit tests, instrumented tests, lint, análise de licença e publicação de APK de teste. |

### Matriz mínima de testes do Impressiona 3D

**Geometria**
- Cubos separados/sobrepostos, esferas, cilindros e malhas abertas.
- União/diferença/interseção com volume conhecido.
- Índices fora de faixa, NaN/Infinity, triângulos degenerados e duplicados.
- Transformações e exportação preservando coordenadas, orientação e escala.
- Undo/redo repetido, incluindo operações nativas e escultura.

**Arquivos**
- STL ASCII/binário válidos e inválidos.
- OBJ com/sem MTL, índices negativos e texturas ausentes.
- 3MF com unidades, componentes, múltiplas peças e arquivos ZIP malformados.
- Arquivos muito grandes, truncados e com dimensões extremas.
- Importar, salvar, fechar, reabrir e exportar sem perda de escala.

**Android**
- Rotação de tela, background/foreground, falta de memória e encerramento do processo.
- Permissões de câmera/galeria revogadas.
- URIs sem acesso persistente.
- Navegação voltar/gestos em cada fluxo.
- Sessões longas de escultura e visualização, abrindo/fechando telas repetidamente.
- Dispositivos com diferentes GPUs, memória e versões Android.

**Desempenho**
- Cold start e warm start.
- Carregamento de malha pequena, média e grande.
- FPS durante rotação/zoom e esculpir.
- Pico e retenção de memória após fechar projeto.
- Tempo de undo/redo, reparo, booleanas e exportação.
- Tamanho APK/AAB e tamanho de modelos opcionais.

## 10. Robustez de arquitetura e dados

Projetos de referência:
- Android Architecture Samples: https://github.com/android/architecture-samples
- Now in Android: https://github.com/android/nowinandroid
- Android Sunflower: https://github.com/android/sunflower
- Kotlin Coroutines: https://github.com/Kotlin/kotlinx.coroutines
- Kotlin Serialization: https://github.com/Kotlin/kotlinx.serialization
- Room: https://developer.android.com/training/data-storage/room
- DataStore: https://developer.android.com/topic/libraries/architecture/datastore
- WorkManager: https://developer.android.com/topic/libraries/architecture/workmanager
- Hilt: https://github.com/google/dagger
- Koin: https://github.com/InsertKoinIO/koin

Usar como referência, não como lista para adicionar tudo. O projeto deve escolher uma estratégia simples e consistente:
- Repositórios para persistência e arquivos.
- Casos de uso para operações pesadas.
- StateFlow para estado de tela quando realmente necessário.
- WorkManager para tarefas longas que precisam sobreviver à tela/processo.
- Room/DataStore apenas se a persistência atual justificar migração; não duplicar SharedPreferences/JSON/Room sem plano.
- Injeção de dependência apenas se reduzir acoplamento real, sem adicionar framework por moda.

## 11. Plano de implementação sugerido

### Fase A — Qualidade e estabilidade primeiro
1. Criar testes unitários para malhas, transforms, persistência e exportadores.
2. Adicionar lint Android e análise Kotlin gradual (detekt/ktlint).
3. Adicionar LeakCanary apenas no debug.
4. Criar testes E2E Maestro para fluxos críticos.
5. Medir startup, frames e memória com Macrobenchmark/Perfetto.
6. Gerar Baseline Profile depois de estabilizar os fluxos.
7. Adicionar testes de parser e fuzzing para formatos externos.
8. Adicionar análise de dependências/licenças e vulnerabilidades no CI.

### Fase B — Motor geométrico
1. Validar e integrar Manifold.
2. Benchmark Manifold contra alternativas antes de avaliar MeshLib.
3. Implementar importadores/exportadores adicionais com Assimp/lib3mf/tinygltf por formato.
4. Integrar meshoptimizer para preview e simplificação controlada.
5. Implementar reparos e medições com testes de referência.
6. Adicionar testes de estresse e sanitizers para C++/JNI.

### Fase C — Captura e reconstrução
1. CameraX, captura guiada e persistência.
2. Calibração de escala.
3. ARCore Depth condicional.
4. Nuvem de pontos e filtros.
5. Avaliar Open3D/ICP/TSDF.
6. Prova de conceito TripoSR/ONNX/LiteRT.
7. Reconstrução multi-view, local ou remota opcional.

### Fase D — CAD e escultura
1. Ferramentas paramétricas e histórico de operações.
2. Extrusão, revolução, corte, filete, chanfro, casca.
3. Melhorias nos pincéis e simetria.
4. Remalhamento, máscaras e seleção de faces.
5. Colisão, espessura e inspeção dimensional.

### Fase E — Impressão
1. Perfis de impressora/filamento.
2. Análise de orientação, suportes e paredes finas.
3. Fatiamento real após decisão de licença.
4. Preview G-code e validação.
5. Comunicação com impressoras e monitoramento, com protocolos e permissões.

## 12. O que NÃO fazer

- Não adicionar todos os engines de renderização, todos os kernels CAD e todos os slicers simultaneamente.
- Não incorporar AGPL/GPL/CC BY-NC-SA sem decisão consciente sobre distribuição e modelo de negócio.
- Não baixar dezenas de modelos de IA automaticamente no primeiro uso.
- Não prometer que uma foto única gera a geometria verdadeira de todos os lados.
- Não executar CSG, reconstrução, reparo pesado ou IA na UI thread.
- Não guardar todas as versões completas de malha no undo sem limite de memória.
- Não manter várias cópias de bitmaps ou meshes em caches ilimitados.
- Não usar benchmark de emulador como substituto de aparelho real.
- Não confundir build verde com ausência de bugs em execução real.

## 13. Conjunto inicial recomendado para o Impressiona 3D

**Aproveitar/avaliar primeiro**
- Manifold: booleanas nativas.
- meshoptimizer: simplificação e performance de malhas.
- CameraX: captura dentro do app.
- ARCore Depth: captura de profundidade quando suportada.
- Assimp + lib3mf: formatos, após build mínimo e testes.
- Android Performance Samples + Macrobenchmark + Baseline Profiles: medir e acelerar.
- LeakCanary: detectar vazamentos no debug.
- Maestro + testes Compose: regressões de navegação e fluxos reais.
- Detekt + Android Lint + ktlint: qualidade de código.
- OSV-Scanner + relatório de licenças: segurança e conformidade.
- Perfetto + sanitizers + libFuzzer: diagnóstico de travamentos e falhas nativas.

**Manter como alternativas ou referências**
- MeshLib, Open3D, OpenCASCADE, CGAL, OpenVDB, Filament, SceneView, COLMAP, OpenMVG, AliceVision, MediaPipe, ONNX Runtime, LiteRT, TripoSR, OrcaSlicer, PrusaSlicer e CuraEngine.

A adoção final deve ser baseada em provas de conceito, métricas e auditoria de licença. O objetivo é um aplicativo completo e confiável, não o maior APK nem a maior quantidade de dependências.
