# Pesquisa de recursos externos para evoluir o Impressiona 3D

**Data da pesquisa:** 01/12/2026  
**Plataforma-alvo:** Android nativo  
**Objetivo:** localizar bibliotecas, modelos de IA, conjuntos de arquivos 3D e referências de impressão que tragam funções reais ao aplicativo, respeitando arquitetura, desempenho, licenças e compatibilidade.

> Esta pesquisa não significa que os componentes já estejam integrados. Toda adoção depende de protótipo, teste no CI, teste em aparelho físico e conferência das licenças dos arquivos/modelos específicos.

## Resumo executivo

O projeto já possui OpenGL ES, editor de peças, escultor, importador STL/OBJ/3MF inicial, exportação STL/OBJ, biblioteca local, relevo 2.5D, assistente de impressão, diagnóstico topológico básico e Manifold 3.5.2 compilado por C++/NDK. Por isso, não é indicado instalar outro visualizador 3D ou motor geométrico sem uma prova de ganho.

Os melhores próximos candidatos são:

1. **CameraX + ARCore Depth:** captura guiada e digitalização assistida, habilitada somente em aparelhos compatíveis.
2. **Depth Anything V2 Small + ONNX Runtime:** profundidade monocular local para melhorar o relevo 2.5D, sempre identificada como profundidade relativa/aproximada.
3. **Completar a ponte Manifold Kotlin/JNI:** união, diferença e interseção reais sobre malhas válidas.
4. **meshoptimizer:** reduzir polígonos e otimizar a renderização com limite de erro controlado.
5. **lib3mf:** avaliar leitura/escrita 3MF mais completa, incluindo montagens e componentes.
6. **Perfis de impressora e filamento importáveis:** dar suporte amplo a fabricantes sem fingir que existe um fatiador integrado.
7. **Conjuntos públicos de modelos:** montar uma bateria de testes com arquivos reais e uma coleção demonstrativa cuja licença permita redistribuição.

## 1. Câmera e digitalização

### 1.1 CameraX (prioridade alta)

- Documentação: https://developer.android.com/jetpack/androidx/releases/camera
- Guia: https://developer.android.com/media/camera/camerax
- Versão estável indicada na página oficial nesta pesquisa: 1.7.0.
- Recursos: pré-visualização, captura de fotos, análise de frames e vídeo.
- Uso no app: câmera integrada, sequência orientada de ângulos, retomar/repetir capturas, detecção de fotos borradas e baixa iluminação, miniaturas e associação das fotos ao projeto.
- Compatibilidade: biblioteca oficial Jetpack com compatibilidade para ampla gama de aparelhos Android.
- Decisão: **candidata para implementação**, primeiro com Preview + ImageCapture; adicionar ImageAnalysis quando houver um caso de uso testado. Não ativar vídeo por padrão.

### 1.2 ARCore Depth API (prioridade alta, com fallback)

- Documentação: https://developers.google.com/ar/develop/java/depth/overview
- Guia Raw Depth: https://developers.google.com/ar/develop/java/depth/raw-depth
- Lista de aparelhos: https://developers.google.com/ar/devices
- O ARCore combina a câmera RGB e movimento do aparelho para estimar profundidade. Raw Depth pode oferecer dados mais detalhados, mas contém regiões sem medição e requer filtragem/fusão.
- **O Motorola moto g54 5G está listado pela Google como compatível com a Depth API.**
- Uso no app: modo “Escanear objeto”, capturar frames enquanto o usuário contorna o objeto, acumular nuvem de pontos, mostrar cobertura/confiança e gerar uma malha inicial.
- Limitação: profundidade por frame não equivale a um STL fechado. Ainda será necessário registrar/fundir frames, tratar ruído, completar regiões ocultas, estimar escala e validar a malha.
- Decisão: **prioridade alta para prova de conceito no aparelho compatível**, mantendo o fluxo de fotos como alternativa em outros aparelhos. Consultar a disponibilidade em tempo de execução.

## 2. IA local para imagens

### 2.1 Depth Anything V2 Small + ONNX Runtime

- Repositório Android de referência: https://github.com/shubham0204/Depth-Anything-Android
- Modelos: https://huggingface.co/depth-anything/Depth-Anything-V2-Small
- Documentação ONNX Runtime Android: https://onnxruntime.ai/docs/get-started/with-java.html
- NNAPI Execution Provider: https://onnxruntime.ai/docs/execution-providers/NNAPI-ExecutionProvider
- O repositório Android demonstra inferência de Depth Anything com ONNX Runtime. A variante Small do Depth Anything V2 é publicada sob Apache-2.0; as variantes maiores têm condições diferentes e incluem CC-BY-NC-4.0. Confirmar a licença do arquivo de pesos exato antes de empacotar.
- NNAPI é suportada pelo ONNX Runtime em Android 8.1 ou superior, permitindo tentar aceleração por CPU, GPU ou acelerador neural conforme o aparelho e os operadores suportados.
- Uso no app: gerar um mapa de profundidade relativa para orientar relevo, separar regiões em camadas, melhorar a estimativa de volume frontal e criar prévias 2.5D mais naturais.
- Limitação: profundidade monocular é relativa e ambígua. Não determina escala métrica sem referência e não revela a parte traseira do objeto. Não divulgar como digitalização 3D exata.
- Decisão: **fazer benchmark antes de baixar/incluir pesos**: RAM, tempo, bateria, temperatura, tamanho do APK, qualidade e estabilidade. Processar em tarefa cancelável e preservar a foto original.

### 2.2 Modelos generativos pesados: somente pesquisa para serviço externo futuro

- TRELLIS.2: https://huggingface.co/microsoft/TRELLIS.2-4B
- TripoSR: https://github.com/VAST-AI-Research/TripoSR
- TRELLIS.2-4B possui arquivos de modelo na ordem de dezenas de GB e requisitos de GPU de datacenter; não é adequado para incorporar no APK Android. TripoSR também possui pesos grandes demais para tratar como dependência móvel leve.
- Decisão: **não baixar para o aplicativo**. Guardar como referência para uma eventual geração remota opcional, com consentimento, controle de custo e política de privacidade. Não reativar qualquer integração paga/API automaticamente.

## 3. Geometria e desempenho

### 3.1 Manifold já existe: completar, não duplicar

- Projeto: https://github.com/elalish/manifold
- Licença: Apache-2.0.
- Situação atual no Impressiona 3D: Manifold 3.5.2 já é compilado pelo CMake/NDK. A ponte JNI atual executa autoteste com cubos, mas ainda não converte malhas reais Kotlin para Manifold e de volta.
- Próximo trabalho: conversor validado de vértices/índices, execução de união/diferença/interseção, retorno de malha, diagnóstico de sólidos e tratamento de erro nativo.
- Testes necessários: sólidos fechados, sólidos separados, sobreposição, coplanares, entrada aberta, auto-interseção e resultados com volume conhecido.
- Decisão: **maior prioridade geométrica**. Evitar adicionar outro motor CSG paralelo.

### 3.2 meshoptimizer

- Projeto: https://github.com/zeux/meshoptimizer
- Licença: MIT.
- Recursos: otimização de índices e vértices, cache de GPU, compressão e simplificação de malha com controle de erro.
- Uso no app: simplificar modelos pesados para visualização no celular, gerar LODs e reduzir custo de renderização. Não substituir o arquivo de alta resolução usado na exportação de impressão.
- Cuidados: preservar limites dimensionais e detalhes técnicos; não executar simplificação agressiva em roscas, encaixes ou superfícies de tolerância.
- Decisão: **candidato aprovado para protótipo C++/NDK**, com testes de desvio geométrico e comparação de bounding box.

### 3.3 lib3mf

- Projeto: https://github.com/3MFConsortium/lib3mf
- Licença do projeto: BSD-2-Clause.
- Recursos: biblioteca C++ para leitura/escrita e validação de pacotes 3MF.
- Uso no app: avaliar suporte a vários objetos, componentes, transformações, unidades, metadados e materiais.
- Cuidados: a documentação consultada não comprova suporte Android pronto. Será preciso testar build com NDK, dependências, tamanho e licenças de subcomponentes.
- Decisão: **protótipo isolado**, depois de corrigir os limites atuais do importador 3MF.

### 3.4 Assimp e OpenJSCAD

- Assimp: https://github.com/assimp/assimp (BSD-3-Clause). Possível ampliação futura da importação de formatos como PLY e glTF/GLB. Avaliar binário, importadores habilitados e consumo de memória antes de adicionar.
- OpenJSCAD: https://github.com/jscad/OpenJSCAD.org (MIT no projeto principal; conferir cada pacote). Possível motor futuro de scripts paramétricos e geração por código, mas não é componente Android/Kotlin pronto.
- Decisão: manter como candidatos secundários. Não adicionar na mesma fase que Manifold/lib3mf.

## 4. Fatiamento, perfis e impressão

### 4.1 OrcaSlicer e MobileSlicer: referência funcional, não copiar código

- OrcaSlicer: https://github.com/OrcaSlicer/OrcaSlicer
- MobileSlicer: https://github.com/MobileSlicerApp/MobileSlicer
- MobileSlicer demonstra um fluxo Android com preparação local, perfis, visualização de G-code e exportação. O ecossistema OrcaSlicer/MobileSlicer usa AGPL-3.0.
- A incorporação ou distribuição de código AGPL pode impor obrigações de disponibilização do código-fonte correspondente. Não copiar código, binários ou pacote de perfis desses projetos para o app sem decisão jurídica sobre o modelo de distribuição.
- Uso permitido nesta fase: estudar telas, categorias de configuração, preview por camada e fluxo de interação.
- Próximo passo seguro: construir formato próprio versionado de perfis de impressora/filamento e permitir importação de configurações selecionadas pelo usuário, depois de especificar e testar o mapeamento.
- Decisão: **usar como referência de produto**. Não anunciar fatiamento real até integrar um motor, produzir G-code e validar os resultados.

### 4.2 Perfil universal de impressora

Criar um modelo de perfil independente do fabricante com:
- fabricante/modelo e identificação do perfil;
- largura, profundidade, altura e áreas não imprimíveis da mesa;
- cinemática e número de extrusores, quando necessário;
- diâmetros de bico compatíveis;
- limites de temperatura, velocidade e aceleração;
- firmware/formato de G-code;
- materiais compatíveis;
- folgas e tolerâncias sugeridas como valores editáveis, não universais.

Criar também perfis de filamento com diâmetro, densidade, temperatura, velocidade, custo/kg, fabricante e observações. Não presumir que um perfil de uma impressora sirva em outra apenas por ter o mesmo volume.

## 5. Arquivos 3D externos para testes e biblioteca

### 5.1 NASA 3D Resources

- Catálogo: https://science.nasa.gov/3d-resources/
- Há modelos para baixar e alguns são especificamente identificados como imprimíveis em 3D. A NASA declara que os recursos são gratuitos para baixar e usar, mas pede consulta às diretrizes de uso de imagens e mídia.
- Uso: selecionar peças de foguetes, satélites, ferramentas e modelos educacionais como exemplos e testes. Verificar as condições do ativo individual antes de distribuir dentro do APK; modelos de visualização não são automaticamente imprimíveis.

### 5.2 Poly Haven

- Modelos: https://polyhaven.com/models
- Licença: CC0 para assets do catálogo, incluindo modelos, texturas e HDRIs, conforme a política do próprio site.
- Uso: ambientes HDRI, texturas e objetos de referência para melhorar a apresentação visual do viewport e imagens de demonstração.
- Cuidado: modelos destinados a renderização não são automaticamente sólidos fechados nem apropriados para impressão. Para a biblioteca imprimível, conferir topologia, escala, espessura e licença do arquivo individual.

### 5.3 Khronos glTF Sample Assets

- Catálogo de visualização: https://github.khronos.org/glTF-Assets/
- Repositório: https://github.com/KhronosGroup/glTF-Sample-Assets
- Modelos de teste incluem PBR, texturas, materiais, animação, extensões e arquivos de validação. Cada pasta de modelo inclui informação de licença/créditos.
- Uso: suíte de regressão futura para importar GLB/glTF e testar materiais, texturas, nós, transformações e extensões. Selecionar somente amostras com licença revisada; não assumir que toda a coleção possui uma única licença.

### 5.4 Thingi10K: conjunto de testes de malha

- Dataset: https://github.com/Thingi10K/Thingi10K
- Espelho: https://huggingface.co/datasets/Thingi10K/Thingi10K
- Contém 10.000 modelos reais de impressão 3D. A análise publicada reporta grande incidência de problemas: cerca de metade das malhas não é sólida, e há auto-interseções, componentes múltiplos, arestas não-manifold e faces degeneradas.
- Uso: selecionar um subconjunto pequeno para testes de diagnóstico e reparo, cobrindo cada defeito.
- Cuidado: os arquivos têm várias licenças abertas diferentes. Cada modelo precisa ter sua licença e origem verificadas antes de incluí-lo no repositório, nos testes distribuídos ou na biblioteca do usuário.

### 5.5 Diretriz para a biblioteca interna

Não baixar milhares de modelos para dentro do APK. Manter um catálogo leve e permitir downloads sob demanda no futuro. Para cada modelo importado, guardar origem, licença, unidade, medidas, se a malha é fechada/manifold, número de componentes e resultado da verificação para impressão.

## 6. Qualidade e desempenho Android

- Android Performance Samples: https://github.com/android/performance-samples (Apache-2.0). Aplicar Macrobenchmark/Microbenchmark e medir startup, navegação, gestos e operações de malha.
- LeakCanary: https://github.com/square/leakcanary (Apache-2.0). Adicionar apenas na variante debug para detectar vazamentos de Activity, bitmap, contexto e visualizador.
- AndroidX CameraX: usar versões estáveis fixadas, sem versões flutuantes.
- ONNX Runtime: manter como módulo isolado; tentar NNAPI somente quando suportada e medir fallback CPU.
- Testar em diferentes faixas de memória e GPU; o moto g54 não representa todos os aparelhos Android.

## 7. Ordem recomendada de trabalho

| Prioridade | Entrega | Critério de aceite |
|---|---|---|
| P0 | Confirmar build/testes atuais e estabilidade do vaso oco | CI verde; teste de topologia aprovado |
| P1 | Integrar operações reais de Manifold à malha interna | Booleanas com volumes e topologia esperados |
| P1 | Adicionar CameraX com captura e galeria de sessão | Fotos em múltiplos ângulos, cancelamento, rotação e recuperação testados |
| P1 | Prova de conceito ARCore Depth | Captura de profundidade, nuvem de pontos, fallback em aparelho sem suporte |
| P2 | Avaliar Depth Anything V2 Small + ONNX | Benchmark de memória, velocidade, bateria, qualidade e licença do peso |
| P2 | Integrar meshoptimizer | Redução de polígonos sem ultrapassar erro dimensional configurado |
| P2 | Prototipar lib3mf | Importar/explicar objetos, componentes e transformações sem perder unidades |
| P3 | Perfis de impressora/filamento importáveis | Perfis versionados, editáveis e com validação |
| P3 | Avaliar motor de fatiamento sob decisão de licença | G-code real, preview e comparação com impressora/fatiador de referência |

## 8. Regras para adoção

1. Não adicionar dependência apenas porque existe; medir benefício e custo.
2. Fixar versão e commit; auditar subdependências e pesos/modelos separadamente.
3. Preservar o motor atual até a alternativa passar em testes de regressão.
4. Não embutir modelos generativos de vários GB no APK.
5. Não enviar fotos para nuvem sem escolha explícita, explicação e controle de custo.
6. Operações demoradas devem rodar fora da thread principal, com progresso, cancelamento e recuperação.
7. Não afirmar que um modelo está pronto para impressão por ter sido apenas importado ou exibido.
8. Recursos exclusivos de determinado hardware devem ter detecção e fallback.
9. Manter créditos e avisos de licença no app quando exigidos.
10. Cada integração deve terminar com build, testes automatizados, teste em aparelho físico e validação com arquivos reais.

## Fontes principais consultadas

- CameraX: https://developer.android.com/jetpack/androidx/releases/camera
- ARCore Depth: https://developers.google.com/ar/develop/java/depth/overview
- Lista de compatibilidade ARCore: https://developers.google.com/ar/devices
- Depth Anything V2 Small: https://huggingface.co/depth-anything/Depth-Anything-V2-Small
- Exemplo Android Depth Anything: https://github.com/shubham0204/Depth-Anything-Android
- ONNX Runtime Android/NNAPI: https://onnxruntime.ai/docs/execution-providers/NNAPI-ExecutionProvider
- Manifold: https://github.com/elalish/manifold
- meshoptimizer: https://github.com/zeux/meshoptimizer
- lib3mf: https://github.com/3MFConsortium/lib3mf
- NASA 3D Resources: https://science.nasa.gov/3d-resources/
- Poly Haven License: https://polyhaven.com/license
- Khronos glTF assets: https://github.com/KhronosGroup/glTF-Sample-Assets
- Thingi10K: https://github.com/Thingi10K/Thingi10K
- MobileSlicer: https://github.com/MobileSlicerApp/MobileSlicer
- OrcaSlicer: https://github.com/OrcaSlicer/OrcaSlicer
