# Pesquisa complementar no GitHub — 01/12/2026

**Projeto:** Impressiona 3D  
**Alvo confirmado:** Android nativo (Kotlin, Jetpack Compose, OpenGL ES e C++/NDK)  
**Objetivo:** identificar componentes e práticas que agreguem ao fluxo de fotos, modelagem, interface, estabilidade e impressão, sem adicionar dependências redundantes.

Esta pesquisa complementa:
- `docs/REFERENCIAS_INTERFACE_GITHUB.md`
- `docs/LEVANTAMENTO_FUNCOES_E_COMPONENTES_3D.md`
- `docs/CATALOGO_AMPLIADO_GITHUB_3D_PERFORMANCE_QUALIDADE.md`
- `docs/INTEGRACAO_COMPONENTES_EXTERNOS.md`

## 1. Auditoria rápida do código atual

A busca no repositório encontrou:
- Importação de fotos da galeria com cópia otimizada para armazenamento privado, no commit `e4d1967`.
- Segmentação de primeiro plano via ML Kit em `editor/RemovedorFundo.kt`. A implementação atual usa `Tasks.await()` de forma síncrona; mover o processamento para execução assíncrona/IO, com progresso, cancelamento e liberação explícita dos bitmaps, é uma prioridade de estabilidade.
- Renderizador próprio OpenGL ES e visualizador de escultura existentes. Evitar substituir o renderizador sem benchmark.
- Máscara/proteção por vértice, simetria no eixo X, seleção, extrusão de faces e chanfro já aparecem no código atual. Antes de adicionar novas ferramentas, completar testes, consistência de topologia, feedback visual e integração no editor principal.
- Protótipo Manifold 3.5.2 por C++/JNI já está no projeto, mas o código JNI encontrado executa autoteste com cubos; ainda falta a conversão de malhas reais Kotlin para Manifold e retorno de resultados ao modelo interno.
- O módulo Android declara `minSdk = 26`; isso afeta a escolha de bibliotecas de IA.

## 2. Projetos e bibliotecas com maior potencial

| Projeto | Link | Licença / situação verificada | Recomendação |
|---|---|---|---|
| CameraX | https://developer.android.com/media/camera/camerax | Biblioteca oficial AndroidX; verificar versão compatível com o projeto | Prioridade alta: câmera nativa dentro do app, preview, captura de alta qualidade, foco/exposição e captura sequencial. Persistir fotos no projeto e permitir revisar/remover antes de gerar modelo. |
| MediaPipe | https://github.com/google-ai-edge/mediapipe | Repositório Apache-2.0; modelos/pesos têm licenças próprias. A integração Tasks Vision citada na documentação do projeto exige minSdk 28 | Não adicionar diretamente sem resolver minSdk 26 vs 28. Avaliar modelo TFLite/LiteRT compatível com API 26 ou mudança de minSdk deliberada. |
| OpenCV | https://github.com/opencv/opencv | Apache-2.0 no repositório consultado | Opcional para recorte assistido, contornos, correção de perspectiva, alinhamento, redução/normalização e pré-processamento. Não é necessário apenas para reduzir tamanho de foto; medir o impacto nativo antes. |
| TripoSR | https://github.com/VAST-AI-Research/TripoSR | Código MIT; licença dos pesos/modelos precisa ser conferida separadamente | Prova de conceito de imagem única para gerar uma malha inicial. Não é biblioteca Android pronta; avaliar conversão/quantização, RAM, tempo, calor e qualidade. Resultado deve ser rotulado como estimativa. |
| Manifold | https://github.com/elalish/manifold | Apache-2.0; README descreve biblioteca C++ focada em malhas sólidas/manifold | Já há integração experimental no projeto. Completar a ponte de malha real e testes de união, diferença e interseção antes de expor as operações ao usuário. |
| meshoptimizer | https://github.com/zeux/meshoptimizer | MIT; API C/C++ | Candidato direto para otimizar buffers de renderização e reduzir polígonos. Usar limites de erro geométrico e preservar cotas/arestas de peças técnicas. |
| SceneView | https://github.com/sceneview/sceneview | Apache-2.0; README consultado anuncia 4.78.0 e integração Filament/ARCore/Compose | Não migrar agora. Fazer uma branch de prova de conceito apenas para comparar viewer GLB, materiais PBR e AR; o app já tem OpenGL ES próprio. |
| ARCore Raw Depth | https://github.com/google-ar/codelab-raw-depth-api | Exemplo oficial; verificar termos e requisitos da versão | Recurso opcional para aparelhos compatíveis: capturar profundidade e confiança, gerar nuvem de pontos e apoiar digitalização. Não presumir suporte em todos os celulares. |
| MobileSlicer | https://github.com/MobileSlicerApp/MobileSlicer | README e LICENSE consultados indicam AGPL-3.0; usa motor nativo derivado do ecossistema OrcaSlicer | Excelente referência Android de fluxo, perfis e preview G-code, mas não copiar nem incorporar sem decisão formal sobre obrigações AGPL e distribuição. |
| Android Performance Samples | https://github.com/android/performance-samples | Apache-2.0 | Adotar práticas de Macrobenchmark, Microbenchmark e Baseline Profiles para medir startup, telas e gestos. |
| LeakCanary | https://github.com/square/leakcanary | Apache-2.0 | Adicionar somente em debug para investigar vazamentos de Activity, Context, bitmap e visualizador. |
| Maestro | https://github.com/mobile-dev-inc/maestro | Licença do projeto a confirmar na versão usada | Avaliar automação de fluxos reais: abrir projeto, importar foto, remover fundo, gerar modelo, salvar, voltar e reabrir. |

## 3. Melhorias concretas para o sistema de fotos

### P0 — estabilidade antes de novos efeitos
1. Fazer toda decodificação, segmentação, compressão e geração de relevo fora da thread principal.
2. Limitar resolução de trabalho por etapa, sem destruir o original.
3. Evitar manter bitmap original, bitmap segmentado, miniatura e cópia de trabalho simultaneamente.
4. Fechar o segmentador ML Kit em `finally`, reciclar/liberar imagens intermediárias e tratar falhas por foto.
5. Mostrar progresso e permitir cancelar. Um erro de uma foto não pode fechar o app nem travar o projeto.
6. Registrar diagnóstico técnico de exceções e etapas, sem registrar conteúdo privado das imagens.
7. Normalizar também fotos feitas pela câmera para o mesmo armazenamento interno otimizado usado pela galeria.

### P1 — fluxo fotográfico profissional
- CameraX embutida no Impressiona 3D, sem abrir outro aplicativo.
- Captura única ou sequência guiada de vários ângulos, com instruções de distância, iluminação e sobreposição.
- Galeria do projeto com miniaturas, ordem das fotos, retake, excluir individualmente e escolher foto principal.
- Recorte, rotação, espelhamento e ajuste simples de perspectiva.
- Remoção de fundo como etapa opcional e reversível, com comparação antes/depois.
- Pincel para adicionar/remover áreas da máscara quando a segmentação automática errar.
- Ferramenta de escala: informar uma medida conhecida presente na foto e calibrar o modelo em milímetros.
- Preservar EXIF/orientação quando útil, sem depender de URI temporária da galeria.

### P2 — geração 3D a partir das imagens
- Foto única: relevo/2.5D ou IA generativa aproximada; avisar que a parte traseira e dimensões ocultas são estimadas.
- Múltiplas vistas: reconstrução multi-view, após capturar fotos sobrepostas e validar escala.
- ARCore Depth: usar somente quando o aparelho suportar; manter fallback por fotos.
- Benchmarkar TripoSR ou alternativa móvel antes de baixar pesos no aparelho. Exibir tamanho do modelo e espaço necessário; permitir remoção dos pesos.

## 4. Modelagem e malhas: o que agregar

O código já possui elementos de máscara, simetria X, seleção, extrusão e chanfro. O maior ganho imediato é tornar essas ferramentas previsíveis e seguras:

1. Seleção de vértices, arestas e faces com destaque visual e seleção por caixa/laço.
2. Simetria X com plano configurável, tolerância para soldar vértices no plano e opção de espelhar geometria.
3. Máscara com pintar, apagar, inverter, suavizar e proteger seleção.
4. Extrusão de região com paredes laterais consistentes, distância numérica em mm e prevenção de faces invertidas.
5. Chanfro/filete com pré-visualização, segmentos e limite automático para evitar colapso.
6. Operações booleanas reais com Manifold, só depois de implementar conversão de malha e validar sólidos.
7. meshoptimizer para simplificação com limite de erro e preservação de dimensões.
8. Reparação: furos, normais, faces degeneradas, ilhas desconectadas, espessura mínima e auto-interseção.
9. Histórico por operação, com desfazer/refazer e recuperação após falha.

## 5. Interface e experiência de uso

Manter a identidade visual já documentada no projeto. A direção com maior valor:
- Viewport 3D ocupa a maior parte da tela.
- Barra superior curta: voltar, nome do projeto, desfazer, refazer e salvar.
- Ferramentas inferiores agrupadas: Criar, Selecionar, Transformar, Esculpir, Operações e Medir.
- Painel contextual expansível para parâmetros; evitar uma coluna longa que esconda o objeto.
- Painel recolhível de peças/cena e propriedades.
- Cotas e medidas sempre identificadas em mm.
- Estados claros: carregando, processando, sucesso, aviso, erro recuperável e cancelado.
- Alvos de toque adequados, rótulos para ações menos óbvias e acessibilidade.
- Um design system centralizado para cores, tipografia, espaçamentos, botões e cartões.
- Extrair telas e componentes de `MainActivity.kt` para arquivos próprios sem concentrar novas funções nesse arquivo.

SceneView é uma alternativa de visualização, não uma melhoria automática. Só substituir/usar em tela específica se um benchmark provar ganho de qualidade, estabilidade ou suporte a GLB/AR sem aumentar demais o APK.

## 6. Segurança, testes e qualidade

Adicionar gradualmente:
- Testes unitários de operações geométricas e de processamento de fotos.
- Testes de importação com imagens enormes, corrompidas, rotacionadas, sem permissão e com URI expirada.
- Testes de ciclo de vida: alternar apps, girar tela, cancelar, bloquear/desbloquear e reabrir projeto.
- Macrobenchmark de inicialização e navegação; Perfetto para travamentos e jank.
- LeakCanary apenas no debug.
- Testes instrumentados em aparelho físico de memória intermediária.
- CI para build, testes, lint, auditoria de dependências e publicação de APK de teste.
- Fuzzing dos parsers STL/OBJ/3MF e sanitizers no código C++/JNI.

## 7. Impressão 3D

MobileSlicer é uma referência de UX e fluxo completo no Android, incluindo perfis, fatiamento local e visualização G-code. Porém, AGPL-3.0 é um bloqueio jurídico relevante para incorporar código ao produto sem decidir o modelo de distribuição. A recomendação é estudar arquitetura e recursos, não copiar código.

Continuar evoluindo perfis editáveis de impressora/filamento, orientação, análise de suportes, paredes finas, estimativa de material e validação. Só chamar de fatiamento real quando um motor efetivo gerar G-code e os resultados forem comparados.

## 8. Ordem recomendada

| Ordem | Entrega | Por que vem agora |
|---|---|---|
| 1 | Corrigir e instrumentar todo o fluxo de foto, incluindo câmera, segmentação assíncrona e tratamento de memória | O app está fechando após selecionar/enviar foto; estabilidade é pré-requisito |
| 2 | CameraX + captura multiângulo + galeria de projeto | Completa o fluxo fotográfico que o usuário espera |
| 3 | Escala por medida conhecida + máscara manual + revisão de recorte | Aumenta utilidade e controle do resultado |
| 4 | Seleção/topologia e acabamento das ferramentas existentes | Evita duplicar funções e transforma protótipos em ferramentas confiáveis |
| 5 | Completar Manifold e integrar meshoptimizer após testes | Avanço geométrico mensurável |
| 6 | Redesenhar o estúdio com viewport prioritário e design system | Melhora uso em tela pequena sem trocar o motor |
| 7 | Benchmark de IA single-image e ARCore multi-view | Só adotar depois de medir aparelho, licença e qualidade |
| 8 | Estudo de fatiador e G-code | Alto valor, mas exige decisão de licença e validação técnica |

## 9. Decisões negativas importantes

- Não adicionar SceneView, Filament e outro engine 3D simultaneamente ao OpenGL atual.
- Não adicionar MediaPipe Tasks sem resolver a incompatibilidade potencial entre minSdk 26 do app e minSdk 28 do SDK indicado.
- Não embutir modelos de IA grandes sem medir RAM, armazenamento, bateria, temperatura e licença dos pesos.
- Não incorporar MobileSlicer/OrcaSlicer ao código do app sem análise formal da AGPL-3.0.
- Não tratar uma foto como digitalização exata nem Gaussian splats como STL imprimível.
- Não adicionar OpenCV se o problema for resolvido com APIs Android mais leves.
- Não declarar nenhuma integração concluída só por incluir a dependência; exigir teste funcional no celular.

## 10. Fontes principais

- https://github.com/sceneview/sceneview
- https://github.com/elalish/manifold
- https://github.com/zeux/meshoptimizer
- https://github.com/google-ai-edge/mediapipe
- https://github.com/opencv/opencv
- https://github.com/VAST-AI-Research/TripoSR
- https://github.com/google-ar/arcore-android-sdk
- https://github.com/MobileSlicerApp/MobileSlicer
- https://github.com/android/performance-samples
- https://github.com/square/leakcanary
