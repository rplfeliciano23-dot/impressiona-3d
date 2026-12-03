# Levantamento de funções e componentes 3D

**Projeto:** Impressiona 3D  
**Plataforma-alvo:** Android  
**Objetivo:** identificar componentes open source e fluxos que acelerem a evolução do aplicativo sem comprometer a identidade visual, a arquitetura modular, a experiência móvel ou a possibilidade de distribuição comercial.

> Este documento é um mapa de avaliação e integração. A existência de um repositório não significa que seu código, pesos de IA, modelos ou dependências possam ser incorporados automaticamente. Licenças e requisitos devem ser reavaliados na versão/tag efetivamente utilizada.

## 1. Diretriz de arquitetura

Manter o aplicativo Android nativo em Kotlin/Jetpack Compose, com módulos separados por responsabilidade. O motor geométrico nativo C++/NDK deve ser chamado por uma camada Kotlin/JNI bem definida. Componentes externos devem entrar por adaptadores, sem acoplar a interface diretamente a bibliotecas de terceiros.

Princípios:
- Priorizar execução local, sem custo por uso e com funcionamento offline sempre que possível.
- Oferecer processamento remoto como opção futura, nunca presumir conexão ou orçamento de servidor.
- Verificar memória, armazenamento, temperatura e capacidade gráfica antes de iniciar operações pesadas.
- Exibir progresso, cancelamento, limites e avisos de qualidade.
- Preservar unidades em milímetros, escala física, orientação, metadados e histórico de desfazer/refazer.
- Não apresentar reconstrução estimada como digitalização exata.
- Auditar separadamente licença do código, pesos de modelos, datasets, assets e dependências transitivas.

## 2. Captura de objeto pela câmera e geração 3D

### 2.1 Captura com câmera do próprio aplicativo

**Tecnologias a avaliar:** CameraX (Android Jetpack) e armazenamento de imagens no projeto.

Fluxo proposto:
1. Abrir câmera dentro do Impressiona 3D.
2. Orientar o usuário a fotografar o objeto com iluminação uniforme e fundo contrastante.
3. Permitir captura de uma foto ou sequência guiada de vários ângulos.
4. Registrar ordem, orientação e, quando disponível, dados de câmera/sensores.
5. Permitir revisar, excluir e repetir fotos antes do processamento.
6. Salvar originais e metadados no projeto.

A captura pode ser implementada localmente e é uma prioridade alta. Ela não deve, por si só, ser anunciada como reconstrução 3D.

### 2.2 Reconstrução a partir de uma única foto

| Projeto | Repositório | Licença/observação | Uso possível |
|---|---|---|---|
| TripoSR | https://github.com/VAST-AI-Research/TripoSR | Código MIT; conferir licença e condições dos pesos/modelos usados | Candidato para gerar uma malha inicial a partir de uma imagem. Modelo PyTorch não é solução Android pronta; estudar conversão, quantização ou processamento remoto opcional. |
| Image to 3D Studio | https://github.com/trancongtien406/image-to-3d-studio | Projeto de referência; auditar dependências e modelos | Referência de fluxo: segmentação, geração, limpeza, redução e exportação. |
| Single-Image-to-3D | https://github.com/JacobGroover/Single-Image-to-3D | Protótipo educacional; verificar licença antes de reutilizar código | Referência para profundidade monocular, nuvem de pontos e reconstrução aproximada. |
| Modelado | https://github.com/alegauss/modelado | Aplicativo desktop; componentes e pesos têm licenças próprias | Referência de distribuição de modelos ONNX, remoção de fundo, calibração de escala e exportação. |
| TripoSR-Bake | https://github.com/iffyloop/TripoSR-Bake | Repositório Unlicense; TripoSR mantém seus próprios termos | Referência para edição geométrica e bake de textura. |

**Limite essencial:** uma foto não revela a parte de trás, cavidades ocultas ou dimensões reais. A IA estima essas regiões. O resultado deve ser rotulado como “modelo estimado por IA”, com ferramentas para corrigir escala, espessura e geometria antes de imprimir.

### 2.3 Várias fotos e fotogrametria

| Projeto | Repositório | Licença/observação | Uso possível |
|---|---|---|---|
| photo-to-mesh | https://github.com/Hasasasaki/photo-to-mesh | Projeto agrega vários modelos; pesos e componentes podem ter licenças diferentes e requisitos altos de GPU | Referência de pipeline multi-view, segmentação, reconstrução e exportação. Não é integração direta para celular. |
| PicToMesh | https://github.com/dfranco-projects/PicToMesh | O repositório é MIT, mas o DUSt3R usado tem licença CC BY-NC-SA 4.0 | Não incorporar DUSt3R em produto comercial sem resolver a licença. Serve para estudar a arquitetura multi-view. |
| ScanDot | https://github.com/faizwashere/ScanDot | Captura Android; reconstrução descrita depende de ferramentas desktop | Referência para captura de vídeo/fotos e fluxo de processamento posterior. |
| 3d-recon | https://github.com/ChRotsides/3d-recon | AGPL-3.0 e componentes GPL; não reutilizar código sem decisão de licenciamento | Referência técnica para odometria visual, mapas de profundidade e fusão TSDF. |

O processamento multi-view pode exigir computador/servidor ou um modelo reduzido. A interface Android pode capturar e preparar os dados mesmo antes de o motor de reconstrução estar disponível.

## 3. Digitalização 3D com sensores do Android

### ARCore Depth API e Raw Depth

- Documentação: https://developers.google.com/ar/develop/c/depth/developer-guide
- Exemplo oficial: https://github.com/google-ar/codelab-raw-depth-api

Possibilidades:
- Capturar mapas de profundidade e mapas de confiança.
- Filtrar medições de baixa confiança.
- Combinar movimento da câmera com profundidade para obter nuvem de pontos.
- Reconstruir superfícies por fusão de várias capturas.

**Requisito de produto:** verificar suporte no aparelho em tempo de execução. Nem todo Android compatível com ARCore oferece Depth. O aplicativo deve manter alternativa de captura por fotos e nunca bloquear a instalação ou o restante das funções em aparelhos sem Depth.

### Outros projetos para estudo

- Splatman: https://github.com/HunterColes/Splatman  
  Captura Android orientada a Gaussian splatting. Splats não são malhas STL prontas; converter para superfície imprimível exige etapa adicional. Verificar licença e maturidade.
- Structura: https://github.com/sinhaankur/Structura  
  MIT; referência para fluxo de digitalização, limpeza, decimação, preenchimento de furos, medição e exportação. O projeto foi descrito como scaffold inicial, não como solução Android completa.

## 4. Modelagem CAD e escultura

| Projeto | Repositório | Licença/observação | Uso possível |
|---|---|---|---|
| Materializr | https://github.com/materializr-cad/materializr | Versões atuais GPL-3.0 com exceções; versões antigas MIT não autorizam automaticamente uso de código atual | Referência avançada para CAD paramétrico Android, esboços, extrusão, revolução, loft, sweep, roscas, filetes e chanfros. Exige avaliação jurídica antes de copiar código. |
| SculptGL for Android | https://github.com/freneticphonetic/SculptGL | MIT, confirmar estado e licença dos componentes | Referência de experiência de escultura, pincéis, viewport, câmera, grade e desfazer/refazer. Não substituir o motor atual sem avaliação. |
| MobileCAD | https://github.com/LucasCoraca/mobilecad | GPL-3.0 | Referência conceitual de interface CAD móvel e ferramentas de medida. |
| TouchSolveCAD | https://github.com/Foadsf/TouchSolveCAD | GPL-3.0 | Referência de interação tátil, restrições e esboços CAD. |

Funções CAD a priorizar no Impressiona 3D:
- Esboço 2D com linhas, círculos, retângulos e cotas.
- Extrusão, corte por extrusão e revolução.
- Filete, chanfro, casca/espessura e furação.
- Roscas e furos padronizados.
- Espelhamento, padrões lineares/radiais e alinhamento.
- Restrições geométricas e dimensionais.
- Histórico de operações paramétricas editável.

Funções de escultura:
- Pincéis de adicionar, remover, suavizar, achatar, inflar e pinçar.
- Controle de raio, intensidade e simetria.
- Máscara/proteção de regiões.
- Desfazer/refazer confiável por operação.
- Remalhamento/redistribuição de polígonos para evitar triângulos deformados.

## 5. Processamento, reparo e otimização de malhas

### Manifold
https://github.com/elalish/manifold  
Licença Apache-2.0. Candidato principal para operações booleanas robustas (união, diferença e interseção). Já existe um protótipo C++/JNI no projeto. Próxima etapa é validar a compilação NDK, implementar conversão entre DadosMalha3D e MeshGL e testar sólidos separados, interseção, cilindro de corte e entradas inválidas. Não considerar integrado até passar esses testes.

### meshoptimizer
https://github.com/zeux/meshoptimizer  
Licença MIT. Candidato para simplificação/decimação e otimização de malhas, com integração C/C++ via NDK. Avaliar preservação de forma e tolerância dimensional; simplificação visual não pode comprometer encaixes e medidas técnicas.

### libigl
https://github.com/libigl/libigl  
Licença MPL-2.0, com módulos/códigos sob licenças adicionais que podem incluir GPL. Avaliar módulo por módulo e suas dependências antes de incorporar.

Funções internas recomendadas:
- Remover faces degeneradas e duplicadas.
- Detectar bordas abertas, arestas não-manifold e normais inconsistentes.
- Fechar furos com opção de pré-visualização.
- Detectar componentes desconectados e ilhas pequenas.
- Corrigir orientação e recalcular normais.
- Detectar espessura insuficiente e paredes frágeis.
- Detectar autointerseções.
- Reparar malha com cópia de segurança e histórico de desfazer.
- Reduzir polígonos com preservação de bordas e dimensões.

## 6. Fatiamento e preparação para impressão

- OrcaSlicer: https://github.com/OrcaSlicer/OrcaSlicer — AGPL-3.0.
- MobileSlicer: https://github.com/MobileSlicerApp/MobileSlicer — AGPL-3.0; referência Android/Kotlin/Compose, motor derivado do ecossistema OrcaSlicer, importação de formatos, fatiamento local e visualização de G-code.

Esses projetos são tecnicamente relevantes, mas a licença AGPL exige análise cuidadosa antes de incorporar ou distribuir derivados. Não copiar código nem adicionar dependência sem decisão explícita sobre obrigações de disponibilização do código correspondente.

Evolução desejada:
1. Perfis de impressora editáveis e exportáveis.
2. Perfis de filamento e bico.
3. Orientação automática e análise de faces suspensas.
4. Estimativa de suportes e risco de falha.
5. Estimativa de material, tempo e custo.
6. Fatiamento real e pré-visualização por camadas.
7. Visualização e validação de G-code.
8. Exportação de arquivo para o fatiador/impressora compatível.

O assistente de impressão existente é uma análise preliminar de dimensões e parâmetros. Não anunciar estimativa precisa de tempo/material ou fatiamento até existir motor real e validação.

## 7. Interface e visualização 3D

- SceneView: https://github.com/sceneview/sceneview — Apache-2.0, SDK Compose/Filament para cenas 3D/AR. Avaliar apenas se houver necessidade concreta de substituir ou ampliar o renderizador OpenGL ES atual; não migrar apenas por estética.
- SculptGL for Android: https://github.com/freneticphonetic/SculptGL — referência de viewport e controles.
- MobileCAD e TouchSolveCAD — referências de painéis, cotas e gestos; GPL-3.0, sem copiar código.

Direção visual definida:
- Fundo #101722, superfícies #1C2938, viewport #0B1420.
- Ciano #36D6E8 para ação principal e laranja #FFA34D para destaques.
- Área de visualização dominante, ferramentas contextuais e controles compactos.
- Adaptar a telas pequenas, paisagem e tablets sem duplicar ferramentas.
- Separar telas e componentes por responsabilidade, mantendo MainActivity enxuta.

## 8. Plano de integração priorizado

| Prioridade | Entrega | Estratégia | Critério para considerar concluída |
|---|---|---|---|
| P0 | Câmera dentro do app | CameraX, captura única e múltiplas vistas, salvar no projeto | Captura, revisão, exclusão, permissões e persistência testadas em Android |
| P0 | Motor booleano | Finalizar protótipo Manifold C++/JNI | União, diferença e interseção com malhas reais, testes de volume e malha válida |
| P1 | Escala de fotos | Calibração por dimensão conhecida e ferramenta de referência | Dimensões em mm aplicadas e persistidas corretamente |
| P1 | Limpeza de malha | Integrar reparos internos e avaliar meshoptimizer | Testes para furos, ilhas, normais, degeneradas e preservação dimensional |
| P1 | Escultura e CAD | Expandir pincéis e operações paramétricas modulares | Histórico editável, cotas e testes geométricos |
| P2 | Profundidade ARCore | Suporte condicional à Depth API/Raw Depth | Detecção de suporte, confiança e fallback testados em aparelhos compatíveis/incompatíveis |
| P2 | IA de uma foto | Prova de conceito TripoSR/alternativa ONNX | Benchmark real de RAM, tempo, tamanho, qualidade e licença dos pesos |
| P2 | Reconstrução multi-view | Avaliar pipeline que rode localmente ou serviço opcional | Modelo fechado, escala calibrada e comparação com objeto de referência |
| P3 | Fatiador | Estudo de integração e obrigações AGPL | Decisão de licença/arquitetura e validação de G-code antes de distribuição |

## 9. Regras de seleção de dependências

Antes de qualquer incorporação:
1. Conferir licença no commit/tag exato e no arquivo LICENSE.
2. Conferir licença dos pesos, datasets, fontes, texturas e modelos baixados.
3. Conferir dependências transitivas e avisos de atribuição.
4. Verificar manutenção, releases, issues e compatibilidade com Android/NDK.
5. Medir tamanho do APK/AAB, RAM, tempo de processamento, bateria e temperatura.
6. Criar adaptador interno e testes, evitando espalhar APIs externas pelo aplicativo.
7. Registrar origem, versão, licença, alterações e avisos em documentação de terceiros.

## 10. Decisão técnica recomendada

A melhor rota para o Impressiona 3D é híbrida e progressiva:

- **No Android:** câmera, organização das fotos, captura ARCore quando suportada, modelagem paramétrica, escultura, edição, visualização, reparos leves e exportação.
- **No NDK:** operações geométricas robustas com Manifold e otimização com meshoptimizer após validação.
- **IA pesada:** primeiro provar viabilidade com modelos reduzidos/ONNX no aparelho. Se não couber nos limites de memória e desempenho, oferecer processamento remoto opcional, sem depender dele para as funções essenciais.
- **Impressão:** evoluir de recomendações preliminares para fatiamento real somente após selecionar motor e resolver licenças.

**Não prometer ainda:** reconstrução 360° perfeita a partir de uma única foto, digitalização AR em todos os aparelhos, estimativa exata de impressão ou integração de fatiador antes das respectivas implementações e testes.
