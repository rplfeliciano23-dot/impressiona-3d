# Inventário completo do que falta implementar — Impressiona 3D

**Data:** 01/12/2026  
**Plataforma:** Android nativo  
**Repositório:** rplfeliciano23-dot/impressiona-3d  
**Objetivo:** transformar a visão do produto em uma lista granular de entregas, sem contar telas ou protótipos como funcionalidades concluídas.

## Como ler este inventário

- **FALTA:** não foi encontrada implementação funcional no código/dependências examinados.
- **PARCIAL:** existe uma base, mas faltam partes importantes para entregar o recurso completo.
- **VALIDAR:** existe código ou documentação indicando o recurso, mas falta comprovação suficiente por testes funcionais no aparelho ou com arquivos reais.
- **DECISÃO:** depende de escolha técnica, de licença, de serviço externo ou de definição do produto.

A classificação reflete a auditoria do repositório e os documentos disponíveis nesta data. Não é uma certificação de testes físicos.

---

# A. Estabilidade, arquitetura e ciclo de vida

## A1. Processamento e confiabilidade
- [ ] **PARCIAL** Migrar toda decodificação, segmentação, compressão e geração de geometria de imagem para processamento fora da thread principal.
- [ ] **FALTA** Progresso por etapa para cada tarefa demorada.
- [ ] **FALTA** Cancelamento real de tarefas em andamento.
- [ ] **FALTA** Retomada segura ou descarte controlado após interrupção do Android.
- [ ] **FALTA** Limites de memória configuráveis para fotos, texturas e malhas.
- [ ] **FALTA** Política de liberação de bitmaps, buffers OpenGL e objetos JNI em todos os caminhos de sucesso/erro/cancelamento.
- [ ] **FALTA** Tratamento uniforme de falta de memória sem encerrar o aplicativo.
- [ ] **FALTA** Diagnóstico técnico por etapa, sem registrar imagens ou dados privados.
- [ ] **VALIDAR** Importar imagens grandes, corrompidas, sem orientação EXIF, rotacionadas, duplicadas e com URI/permissão expirada.
- [ ] **VALIDAR** Alternar para outros aplicativos, bloquear tela, receber ligação, voltar ao app e retomar o projeto.
- [ ] **VALIDAR** Repetir operações pesadas para detectar vazamento de memória e degradação progressiva.
- [ ] **FALTA** Tela de recuperação após encerramento inesperado com opção de recuperar ou descartar rascunho.

## A2. Arquitetura
- [ ] **PARCIAL** Reduzir a concentração de lógica em MainActivity.kt, separando navegação, estado, telas, controladores e serviços.
- [ ] **FALTA** ViewModels dedicados por fluxo (projetos, fotos, modelagem, escultura, impressão).
- [ ] **FALTA** Camada de casos de uso para operações demoradas.
- [ ] **FALTA** Estados de UI padronizados: inicial, carregando, sucesso, vazio, erro recuperável, cancelado e sem permissão.
- [ ] **FALTA** Injeção/fornecimento centralizado de dependências e configuração.
- [ ] **FALTA** Migração versionada do formato de projeto para preservar projetos antigos quando o modelo de dados evoluir.
- [ ] **FALTA** Logs técnicos com rotação e opção de compartilhar relatório de erro.
- [ ] **DECISÃO** Definir quais recursos funcionam totalmente offline e quais podem usar serviços externos.

# B. Fotos, câmera e digitalização

## B1. Entrada de imagens
- [ ] **PARCIAL** Normalizar fotos da câmera pelo mesmo pipeline de importação otimizada da galeria.
- [ ] **FALTA** Câmera integrada usando CameraX, com pré-visualização dentro do aplicativo.
- [ ] **FALTA** Controles de foco, exposição, flash e troca de câmera quando suportados.
- [ ] **FALTA** Captura sequencial guiada de vários ângulos.
- [ ] **FALTA** Indicador de ângulos já capturados e ângulos ainda necessários.
- [ ] **FALTA** Orientação de distância, enquadramento, iluminação e sobreposição entre fotos.
- [ ] **FALTA** Verificação de desfoque, baixa iluminação e exposição excessiva antes de aceitar uma foto.
- [ ] **FALTA** Revisar, repetir, reordenar, marcar como principal e excluir fotos de uma sessão.
- [ ] **FALTA** Captura de vídeo para extrair quadros úteis, se aprovada como fluxo do produto.
- [ ] **VALIDAR** Permissões persistentes de leitura, armazenamento privado, limpeza de arquivos temporários e recuperação das referências.

## B2. Edição fotográfica
- [ ] **PARCIAL** Remoção de fundo via ML Kit integrada ao fluxo de edição e executada por API suspensa, sem bloquear a thread chamadora; ainda faltam testes de cancelamento/ciclo de vida em aparelho, comparação antes/depois e refinamento manual da máscara.
- [ ] **FALTA** API assíncrona de remoção de fundo, com progresso, cancelamento e gestão explícita do ciclo de vida do segmentador.
- [ ] **FALTA** Comparação lado a lado/antes e depois.
- [ ] **FALTA** Pincel para incluir manualmente partes do objeto na máscara.
- [ ] **FALTA** Pincel para apagar partes da máscara.
- [ ] **FALTA** Inverter, suavizar, expandir e contrair máscara.
- [ ] **FALTA** Refinar bordas e tratar objetos com transparência/cabelos/detalhes finos quando suportado.
- [ ] **FALTA** Recorte manual e proporções predefinidas.
- [ ] **FALTA** Rotação e espelhamento não destrutivos.
- [ ] **FALTA** Correção de perspectiva e alinhamento.
- [ ] **FALTA** Ajustes de brilho, contraste, exposição e nitidez.
- [ ] **FALTA** Preservar original e histórico de alterações fotográficas.
- [ ] **FALTA** Ferramenta para marcar uma dimensão conhecida na fotografia e calibrar escala em milímetros.

## B3. Geração de geometria a partir de fotos
- [ ] **PARCIAL** Relevo 2.5D a partir da primeira foto existe; não equivale a reconstrução volumétrica de um objeto.
- [ ] **FALTA** Reconstrução multi-view real usando várias imagens, estimativa de câmeras e correspondência de características.
- [ ] **FALTA** Alinhamento e registro das imagens de diferentes ângulos.
- [ ] **FALTA** Estimativa de escala e orientação global da reconstrução.
- [ ] **FALTA** Detecção de fotos insuficientes/incompatíveis antes de iniciar reconstrução.
- [ ] **FALTA** Visualização de nuvem de pontos e confiança/qualidade da reconstrução.
- [ ] **FALTA** Conversão da reconstrução para malha editável e imprimível.
- [ ] **FALTA** Ferramentas para fechar a parte inferior/traseira não capturada, com indicação de regiões estimadas.
- [ ] **DECISÃO** Avaliar ARCore Depth apenas em aparelhos compatíveis, com alternativa para aparelhos sem sensor/suporte.
- [ ] **DECISÃO** Avaliar TripoSR ou outro modelo de imagem-para-3D por benchmark de RAM, armazenamento, temperatura, tempo, qualidade e licença dos pesos.
- [ ] **FALTA** Informar claramente quando o resultado for aproximação gerada por uma foto, e não digitalização métrica.

# C. Criação e modelagem técnica/CAD

## C1. Primitivas e construção
- [ ] **PARCIAL** Ampliar e validar biblioteca de primitivas: cubo, esfera, cilindro, cone, toro, pirâmide, prismas e tubos.
- [ ] **FALTA** Primitivas paramétricas com edição posterior dos parâmetros.
- [ ] **FALTA** Perfis 2D e esboços com linhas, arcos, círculos e polígonos.
- [ ] **FALTA** Restrições geométricas: horizontal, vertical, coincidente, tangente, paralela, perpendicular e concêntrica.
- [ ] **FALTA** Extrusão de esboço com profundidade numérica.
- [ ] **FALTA** Revolução de perfil em torno de eixo.
- [ ] **FALTA** Varredura de perfil por caminho.
- [ ] **FALTA** Loft entre perfis.
- [ ] **FALTA** Furos paramétricos com diâmetro, profundidade, escareado e padrão.
- [ ] **FALTA** Roscas métricas configuráveis.
- [ ] **FALTA** Engrenagens parametrizadas.
- [ ] **FALTA** Chanfro e filete paramétricos com pré-visualização e limites robustos.
- [ ] **FALTA** Padrões lineares e circulares de componentes.
- [ ] **FALTA** Espelhamento de componentes com manutenção de vínculo.
- [ ] **FALTA** Recursos de casca/espessura e nervuras de reforço.

## C2. Precisão e montagem
- [ ] **PARCIAL** Edição numérica consistente de posição, rotação e dimensões de cada peça.
- [ ] **FALTA** Sistema de unidades configurável, mantendo mm como padrão.
- [ ] **FALTA** Grade e encaixe (snap) configuráveis.
- [ ] **FALTA** Alinhamento por face, centro, eixo, ponto e plano.
- [ ] **FALTA** Medição de distância, ângulo, raio, diâmetro e espessura diretamente no viewport.
- [ ] **FALTA** Restrições de montagem e relações entre componentes.
- [ ] **FALTA** Árvore de componentes/objetos com visibilidade, bloqueio, renomeação e agrupamento.
- [ ] **FALTA** Ocultar, isolar, bloquear e selecionar múltiplos componentes.
- [ ] **FALTA** Detecção de interferência entre componentes da montagem.
- [ ] **FALTA** Folgas paramétricas para encaixes e tolerâncias de fabricação.
- [ ] **FALTA** Desenho técnico 2D com vistas, cotas e exportação.
- [ ] **FALTA** Biblioteca pessoal de componentes reutilizáveis.

# D. Escultura orgânica e edição de malha

## D1. Escultura
- [ ] **PARCIAL** Completar e testar pincéis de adicionar/remover volume, suavizar, inflar, achatar, pinçar, mover e marcar sulcos.
- [ ] **FALTA** Controle de raio, intensidade, queda (falloff) e pressão compatível com stylus.
- [ ] **FALTA** Pincéis de dobra, torção, raspagem, polimento e desenho de detalhes.
- [ ] **FALTA** Subdivisão dinâmica ou remalhagem para manter distribuição adequada de polígonos.
- [ ] **FALTA** Remalhagem uniforme/voxel remesh.
- [ ] **FALTA** Suavização localizada e relaxamento de topologia.
- [ ] **FALTA** Simetria em tempo real durante a escultura, com plano e tolerância configuráveis.
- [ ] **FALTA** Máscara de escultura com pintar, apagar, inverter, suavizar e proteger.
- [ ] **FALTA** Camadas de escultura para separar alterações.
- [ ] **FALTA** Referências visuais no viewport durante a escultura.

## D2. Edição de vértices, arestas e faces
- [ ] **PARCIAL** Operações geométricas de vértice existem em código, mas falta uma experiência completa de seleção e edição no editor.
- [ ] **FALTA** Modos de seleção de vértice, aresta e face.
- [ ] **FALTA** Seleção por toque com tolerância e destaque visual inequívoco.
- [ ] **FALTA** Seleção por caixa, laço e região.
- [ ] **FALTA** Seleção por conectividade, normal, material e similaridade.
- [ ] **FALTA** Extrusão de faces/regiões com paredes laterais e fechamento topológico confiável.
- [ ] **FALTA** Inset de faces.
- [ ] **FALTA** Loop cut e subdivisão de arestas.
- [ ] **FALTA** Dissolver, colapsar, unir e separar vértices/arestas/faces.
- [ ] **FALTA** Soldagem por tolerância e merge no plano de simetria.
- [ ] **FALTA** Preenchimento de contornos com controle de triângulos/quadriláteros.
- [ ] **FALTA** Normais por face/vértice e recálculo consistente.
- [ ] **FALTA** Pré-visualização não destrutiva das operações e confirmação/cancelamento.

## D3. Histórico
- [ ] **PARCIAL** Há histórico de escultura/edição com limite de estados; falta verificar integração em todas as ferramentas e projetos.
- [ ] **FALTA** Histórico unificado para operações CAD, fotos, transformações, malha, reparação e preparação de impressão.
- [ ] **FALTA** Histórico nomeado por operação, com parâmetros.
- [ ] **FALTA** Pontos de salvamento/versões do projeto.
- [ ] **FALTA** Histórico eficiente em memória para malhas grandes, sem duplicar cópias integrais desnecessariamente.

# E. Motor geométrico, malhas e reparação

## E1. Operações robustas
- [ ] **PARCIAL** Manifold 3.5.2 recebe vértices/índices reais via JNI, executa união/diferença/interseção e devolve malha ao Kotlin; falta validar com corpus de sólidos reais em aparelho/CI e cobrir casos-limite.
- [ ] **CONCLUÍDO NO CÓDIGO, VALIDAR** Conversão de malha real Kotlin para Manifold via JNI; falta ampliar testes com arquivos reais e geometrias-limite.
- [ ] **CONCLUÍDO NO CÓDIGO, VALIDAR** Conversão do resultado Manifold para Malha3D/DadosMalha3D; falta validação em dispositivo e corpus de regressão.
- [ ] **PARCIAL** União, diferença e interseção reais já estão ligadas à UI do editor; falta comprovar resultados em malhas reais e ampliar cobertura de casos-limite, coplanares e vazios.
- [ ] **FALTA** Tolerâncias, validação de sólidos e mensagens para entradas inválidas.
- [ ] **FALTA** Testes com malhas reais, casos coplanares, cavidades, componentes múltiplos e escalas diferentes.
- [ ] **PARCIAL** Combinar malhas apenas concatena superfícies; não solda nem executa união booleana.
- [ ] **FALTA** Separar componentes desconectados em objetos independentes.

## E2. Diagnóstico e reparação
- [ ] **PARCIAL** Diagnóstico básico de índices, degeneração, arestas abertas/não manifold e orientação está descrito no projeto; precisa de corpus de teste e cobertura adicional.
- [ ] **FALTA** Detecção robusta de auto-interseções.
- [ ] **FALTA** Detecção de espessura mínima e paredes frágeis.
- [ ] **FALTA** Detecção de cavidades internas e volumes internos não desejados.
- [ ] **FALTA** Detecção de shells/componentes soltos.
- [ ] **FALTA** Reparação automática de buracos com triangulação adequada.
- [ ] **FALTA** Reorientação global consistente das faces.
- [ ] **FALTA** Soldagem de vértices próximos com tolerância configurável.
- [ ] **FALTA** Remoção de ilhas desconectadas por tamanho/volume.
- [ ] **FALTA** Correção de auto-interseções.
- [ ] **FALTA** Espessamento de superfícies abertas para gerar sólido.
- [ ] **FALTA** Relatório de reparação com lista de problemas, ações executadas e alterações.
- [ ] **FALTA** Prévia antes/depois e opção de desfazer reparação.

## E3. Otimização
- [ ] **FALTA** Simplificação de malha com limite de erro geométrico.
- [ ] **FALTA** Preservação de arestas duras, furos e dimensões críticas durante simplificação.
- [ ] **FALTA** Remoção de vértices não utilizados.
- [ ] **FALTA** Reordenação/otimização de índices e buffers para renderização.
- [ ] **FALTA** Níveis de detalhe (LOD) para modelos pesados.
- [ ] **FALTA** Estatísticas de vértices, arestas, faces, shells, volume e dimensões.
- [ ] **FALTA** Limites e avisos para malhas excessivamente grandes.

# F. Inteligência artificial

## F1. Geração
- [ ] **FALTA** Geração de modelo 3D a partir de texto.
- [ ] **FALTA** Geração de modelo volumétrico a partir de imagem única por IA.
- [ ] **FALTA** Geração multi-view ou reconstrução a partir de várias imagens.
- [ ] **FALTA** Conversão de desenho/rascunho em geometria editável.
- [ ] **FALTA** Criação assistida de peças paramétricas por descrição em linguagem natural.
- [ ] **FALTA** Biblioteca de prompts/modelos e histórico de gerações.
- [ ] **DECISÃO** Definir provedor remoto, modelo local ou arquitetura híbrida.
- [ ] **DECISÃO** Definir orçamento, autenticação, limites de uso, privacidade e política para imagens enviadas.
- [ ] **FALTA** Gestão segura de credenciais fora do APK e do repositório.

## F2. Assistente de modelagem
- [ ] **FALTA** Chat contextual que conheça o projeto e a peça selecionada.
- [ ] **FALTA** Explicação passo a passo de ferramentas e operações.
- [ ] **FALTA** Sugestão de próximos comandos conforme objetivo.
- [ ] **FALTA** Conversão de instrução em operação geométrica com prévia e confirmação.
- [ ] **FALTA** Detecção assistida de erros e recomendação de correções.
- [ ] **FALTA** Geração de variações de um mesmo modelo.
- [ ] **FALTA** Registro do que a IA alterou e possibilidade de desfazer.

## F3. IA para fabricação
- [ ] **FALTA** Recomendar orientação de impressão.
- [ ] **FALTA** Recomendar espessura, reforços e folgas com base em material e finalidade.
- [ ] **FALTA** Comparar alternativas de geometria e consumo.
- [ ] **FALTA** Explicar incerteza e fatores que impedem garantia de resistência/precisão.

# G. Visualizador 3D e interface

## G1. Visualizador
- [ ] **PARCIAL** Visualizador OpenGL ES atual é básico; precisa de validação de desempenho e evolução visual.
- [ ] **FALTA** Controles de câmera com gestos independentes e previsíveis: órbita, pan, zoom e foco.
- [ ] **FALTA** Vistas frontal, traseira, laterais, superior, inferior e isométrica.
- [ ] **FALTA** Projeção ortográfica e perspectiva selecionáveis.
- [ ] **FALTA** Enquadrar seleção e enquadrar todos.
- [ ] **FALTA** Grade, eixos, origem e planos de trabalho configuráveis.
- [ ] **FALTA** Wireframe, sólido, sólido com arestas e visualização de normais.
- [ ] **FALTA** Materiais, cores por objeto e transparência.
- [ ] **FALTA** Iluminação e ambiente configuráveis.
- [ ] **FALTA** Gizmos de mover, girar e escalar com arraste.
- [ ] **FALTA** Plano de corte/seção.
- [ ] **FALTA** Destaque de seleção, hover/touch e pré-visualização de ferramenta.
- [ ] **FALTA** Visualização de texturas e materiais PBR, se suportados pelo motor escolhido.

## G2. Interface e navegação
- [ ] **PARCIAL** Existe tela inicial e tela de escultura; ainda não existe o estúdio completo com todos os fluxos planejados.
- [ ] **FALTA** Navegação dedicada para Capturar, Modelar, IA, Verificar, Imprimir e Projetos.
- [ ] **FALTA** Barra contextual de ferramentas por modo.
- [ ] **FALTA** Painel de propriedades numéricas e árvore de objetos/componentes.
- [ ] **FALTA** Painéis recolhíveis sem ocultar o viewport.
- [ ] **FALTA** Design system único para cores, tipografia, botões, ícones, estados e espaçamento.
- [ ] **FALTA** Tema claro/escuro configurável.
- [ ] **FALTA** Ajuda contextual em cada ferramenta.
- [ ] **FALTA** Tutoriais interativos e projetos de exemplo.
- [ ] **FALTA** Acessibilidade: descrições, contraste, escalabilidade de texto e navegação assistiva.
- [ ] **FALTA** Alvos de toque e gestos com prevenção de conflitos entre câmera e seleção.
- [ ] **VALIDAR** Voltar por gesto/botão físico, splash e ícone em diferentes versões Android.

# H. Projetos, arquivos e formatos

## H1. Gerenciamento de projetos
- [ ] **PARCIAL** Salvamento local em SharedPreferences/JSON existe; precisa ser preparado para projetos grandes e migração de esquema.
- [ ] **FALTA** Banco de dados adequado para biblioteca e metadados de projetos grandes.
- [ ] **FALTA** Salvamento incremental/atômico e prevenção de corrupção.
- [ ] **FALTA** Miniaturas automáticas dos projetos.
- [ ] **FALTA** Pesquisa, ordenação e filtros por data/tipo.
- [ ] **FALTA** Pastas, etiquetas e favoritos.
- [ ] **FALTA** Duplicar, renomear, arquivar e excluir com confirmação.
- [ ] **FALTA** Backup/exportação do projeto completo com fotos e recursos associados.
- [ ] **FALTA** Importar/restaurar pacote de projeto.
- [ ] **FALTA** Versionamento e recuperação de versões anteriores.
- [ ] **DECISÃO** Sincronização em nuvem e contas, caso o produto passe a exigir conta.
- [ ] **FALTA** Política clara para limpeza de cache e arquivos temporários sem apagar referências válidas.

## H2. Importação e exportação
- [ ] **PARCIAL** Exportação STL e OBJ existe; precisa validar unidades, orientação, normais, montagem e malhas grandes em fatiadores reais.
- [ ] **FALTA** Importação STL.
- [ ] **FALTA** Importação OBJ e materiais/MTL.
- [ ] **FALTA** Importação e exportação 3MF.
- [ ] **FALTA** Importação/exportação GLB/GLTF.
- [ ] **FALTA** Importação PLY.
- [ ] **FALTA** Importação/exportação STEP/STP por motor CAD compatível.
- [ ] **FALTA** AMF, se necessário ao público-alvo.
- [ ] **FALTA** Exportar peça selecionada, montagem inteira ou componentes separados.
- [ ] **FALTA** Opções de unidade, precisão e resolução de malha.
- [ ] **FALTA** Prévia e validação do arquivo exportado.
- [ ] **FALTA** Compartilhamento Android e fluxo de salvar em local escolhido pelo usuário.
- [ ] **FALTA** Testes de importação com arquivos malformados e proteção contra arquivos excessivamente grandes.

# I. Preparação e impressão 3D

## I1. Impressoras e materiais
- [ ] **PARCIAL** Assistente inicial com volume de impressão, material, bico, camada, preenchimento e objetivo existe, mas é preliminar.
- [ ] **FALTA** Cadastro completo de impressoras por fabricante/modelo.
- [ ] **FALTA** Perfis oficiais verificados e versionados.
- [ ] **FALTA** Perfil personalizado editável e duplicável.
- [ ] **FALTA** Dimensões de mesa, origem, limites e restrições de máquina.
- [ ] **FALTA** Perfis de bico, extrusor, firmware e diâmetros.
- [ ] **FALTA** Biblioteca de filamentos/resinas com fabricante, material e faixa recomendada.
- [ ] **FALTA** Configurações de temperatura, velocidade, ventilação, retração e mesa por perfil.
- [ ] **FALTA** Perfis por tecnologia: FDM/FFF, resina e outras apenas se houver suporte real.

## I2. Análise e posicionamento
- [ ] **FALTA** Posicionar, girar, duplicar e organizar modelos na mesa virtual.
- [ ] **FALTA** Detectar colisões entre objetos e limites da mesa em geometria real.
- [ ] **FALTA** Orientação automática com critérios de superfície, suporte, resistência e acabamento.
- [ ] **FALTA** Análise de saliências e ilhas.
- [ ] **FALTA** Geração e edição de suportes.
- [ ] **FALTA** Brim, raft e skirt configuráveis.
- [ ] **FALTA** Dividir modelos grandes em partes com pinos, encaixes e identificação.
- [ ] **FALTA** Nesting/organização automática de várias peças.
- [ ] **FALTA** Estimativa de área de contato e risco de descolamento.

## I3. Fatiamento e G-code
- [ ] **FALTA** Integrar um motor de fatiamento real e compatível com a estratégia de distribuição do aplicativo.
- [ ] **FALTA** Gerar G-code válido para perfis de impressoras suportados.
- [ ] **FALTA** Pré-visualizar camadas, perímetros, preenchimento, suportes e movimentos.
- [ ] **FALTA** Estimar tempo e consumo a partir do fatiamento real.
- [ ] **FALTA** Exibir custo estimado se o usuário informar preço do material/energia.
- [ ] **FALTA** Comparar perfis de qualidade, velocidade e economia.
- [ ] **FALTA** Verificar compatibilidade do G-code com a impressora selecionada.
- [ ] **FALTA** Exportar G-code e relatório de impressão.
- [ ] **DECISÃO** Avaliar licenças de motores e projetos de referência; MobileSlicer/OrcaSlicer podem impor obrigações AGPL-3.0 se código coberto for incorporado.

# J. Conectividade e recursos adicionais

- [ ] **DECISÃO** Definir se haverá integração direta com impressoras via Wi-Fi/USB e quais fabricantes/protocolos serão suportados.
- [ ] **FALTA** Envio de arquivo para impressora ou servidor compatível, com confirmação e controle de permissões.
- [ ] **FALTA** Monitoramento de impressão e status, somente para máquinas/protocolos suportados.
- [ ] **FALTA** Biblioteca de modelos prontos com categorias e filtros.
- [ ] **FALTA** Texto 3D com fontes, extrusão e relevo.
- [ ] **FALTA** Gerador de placas, letreiros, logotipos e imagens em relevo.
- [ ] **FALTA** Ferramentas de montagem, parafusos, pinos e encaixes.
- [ ] **FALTA** Catálogo de componentes paramétricos.
- [ ] **FALTA** Ajuda, glossário e tutoriais de impressão/modelagem.
- [ ] **FALTA** Relatórios técnicos exportáveis do modelo e da preparação.

# K. Testes, desempenho, segurança e lançamento

- [ ] **FALTA** Testes unitários para todas as operações geométricas e transformações.
- [ ] **FALTA** Testes instrumentados dos fluxos de câmera, galeria, permissões e ciclo de vida.
- [ ] **FALTA** Testes de regressão visual/navegação.
- [ ] **FALTA** Testes com corpus de STL/OBJ/3MF válidos e malformados.
- [ ] **FALTA** Testes de geometria com casos degenerados, coplanares, auto-interseções e tolerâncias.
- [ ] **FALTA** Macrobenchmark de inicialização, navegação e interação.
- [ ] **FALTA** Microbenchmark das operações geométricas críticas.
- [ ] **FALTA** Profiling de GPU/CPU/memória com modelos pequenos, médios e grandes.
- [ ] **FALTA** Testes em aparelhos Android físicos de diferentes capacidades.
- [ ] **FALTA** Automação E2E para fluxos essenciais.
- [ ] **FALTA** Verificação de licenças e dependências transitivas.
- [ ] **FALTA** Análise de vulnerabilidades e atualização controlada de dependências.
- [ ] **FALTA** Sanitizers/fuzzing para parsers e código C++/JNI.
- [ ] **FALTA** Política de privacidade, termos e explicação sobre processamento local/remoto.
- [ ] **FALTA** Assinatura de versão de lançamento com segredo fora do Git.
- [ ] **FALTA** Configuração de release, versionamento e notas de versão.
- [ ] **FALTA** Ficha da Play Store, ícones/capturas finais e classificação de conteúdo.
- [ ] **VALIDAR** Instalação/atualização do APK em aparelho real e teste completo de regressão antes de publicação.

---

# L. Itens já encontrados no projeto — não contar como ausentes

Esta lista evita retrabalho. Os itens abaixo aparecem no código ou na documentação, mas podem continuar precisando de testes e acabamento:

1. Aplicativo Android nativo com Kotlin e Jetpack Compose.
2. Visualizador OpenGL ES próprio.
3. Primitivas e peças com dimensões em milímetros.
4. Projetos com múltiplas peças.
5. Seleção, busca, duplicação, posicionamento e rotação de peças, conforme README.
6. Alinhamento geométrico básico.
7. Tela de escultura e controlador de escultura.
8. Histórico de escultura/desfazer/refazer.
9. Malha personalizada e estruturas de vértices/faces.
10. Operações básicas de mover, deslocar e escalar vértices/malhas.
11. Espelhamento de malha nos eixos X/Y/Z em operação de geometria; isso não prova simetria interativa em tempo real.
12. Combinação por concatenação de malhas; isso não é união booleana.
13. Remoção de faces inválidas, repetidas e degeneradas.
14. Diagnóstico topológico básico.
15. Fotos de referência múltiplas por projeto, miniaturas e remoção individual, conforme README.
16. Importação de foto otimizada para armazenamento privado no helper existente.
17. Geração de relevo 2.5D local a partir da primeira foto.
18. Exportação OBJ/STL.
19. Assistente inicial de impressão com volume, material, bico, camada e preenchimento.
20. Persistência local em JSON/SharedPreferences.
21. Splash screen, ícone próprio e navegação de retorno, conforme plano técnico.
22. Protótipo Manifold 3.5.2 em C++/JNI, limitado a autoteste de cubos.

# M. Ordem de execução sugerida

## Lote 1 — estabilização e fluxo de fotos
1. Corrigir importação e ciclo de vida de imagens.
2. Refatorar remoção de fundo para processamento assíncrono.
3. Normalizar captura de câmera e galeria.
4. Progresso, cancelamento, tratamento de erros e recuperação.
5. Testes em aparelho físico.

## Lote 2 — completar a oficina de modelagem
1. Seleção real de vértices/arestas/faces.
2. Extrusão/inset/corte e atualização topológica.
3. Simetria interativa e máscara manual.
4. Pincéis e remalhagem.
5. Histórico unificado.

## Lote 3 — motor geométrico e reparação
1. Converter malhas reais para Manifold e de volta.
2. Booleans reais com testes.
3. Reparação e diagnóstico avançado.
4. Simplificação e otimização de malhas.

## Lote 4 — captura e criação inteligente
1. CameraX.
2. Captura multiângulo guiada.
3. Escala calibrada.
4. Reconstrução multi-view.
5. Prova de conceito de IA texto/imagem para 3D com benchmark e licenças.

## Lote 5 — interface e projetos
1. Estúdio mobile completo.
2. Árvore de objetos e propriedades.
3. Biblioteca de projetos robusta.
4. Formatos adicionais.
5. Ajuda e tutoriais.

## Lote 6 — impressão
1. Perfis reais de máquinas e materiais.
2. Posicionamento e análise na mesa.
3. Motor de fatiamento.
4. G-code e estimativas reais.
5. Integrações de impressoras, se aprovadas.

## Lote 7 — qualidade e publicação
1. Testes automatizados e benchmarks.
2. Segurança, privacidade e licenças.
3. Testes em aparelhos e impressoras reais.
4. Assinatura e publicação.

---

## Regra de conclusão

Um item só pode ser marcado como concluído quando:
1. O código estiver implementado e integrado à interface.
2. A compilação e os testes aplicáveis passarem.
3. O fluxo for exercitado com dados reais.
4. Recursos de alto risco (foto, memória, geometria, exportação e impressão) forem validados em aparelho Android e/ou fatiador real.
5. Limitações conhecidas estiverem documentadas.

**Não considerar como concluído apenas porque existe uma tela, botão, classe, dependência ou protótipo.**
