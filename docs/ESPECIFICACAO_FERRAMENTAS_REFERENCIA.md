# Impressiona 3D: especificação de produto e meta de superioridade

O 3D Modeling App: Sculpt & Draw é uma referência de cobertura funcional, não o teto do produto. O Impressiona 3D deve superá-lo em integração do fluxo, precisão para peças técnicas, preparação para impressão, acessibilidade no Android, confiabilidade e assistência inteligente. Não copiar marca, interface ou código do produto de referência.

## Meta do produto
Entregar um estúdio de modelagem 3D Android completo, utilizável por iniciantes e avançados, que una modelagem paramétrica, edição poligonal, escultura orgânica, reconstrução por fotos e preparação para fabricação. A superioridade deve ser demonstrada por recursos funcionando, testes, qualidade dos arquivos e clareza da experiência, nunca por uma lista de promessas.

## Diferenciais que devem superar a referência

### 1. Um fluxo único, sem ferramentas isoladas
- Alternar entre Objeto, Vértice, Aresta, Face, Escultura e Preparação para impressão sem perder seleção, câmera, histórico ou projeto.
- Painéis contextuais e controles táteis adaptados ao Android, com alvos grandes, gestos configuráveis, dicas rápidas e tutorial interativo.
- Desfazer/refazer transacional para geometria, transformações, escultura, seleção, materiais e parâmetros.
- Autosave versionado, recuperação de sessão e cópias de segurança locais.

### 2. Modelagem técnica paramétrica de verdade
- Dimensões em milímetros, restrições, alinhamentos, espelhamento, padrões, medidas e edição posterior dos parâmetros.
- Ferramentas para furos, encaixes, folgas, roscas e componentes mecânicos em etapas próprias.
- Operações booleanas de união, diferença e interseção com validação robusta, separadas de simplesmente combinar objetos.
- Medição de distância, ângulo, raio, diâmetro, espessura e tolerância.

### 3. Modelagem orgânica e escultura avançada
- Seleção de vértices, arestas e faces, loops, rings, shells, cortes, extrusões, preenchimento e reparo topológico.
- Pincéis Mover/Grab, Empurrar, Puxar, Suavizar, Inflar, Achatar e Vincar, com raio, intensidade, simetria, máscaras e camadas.
- Subdivisão, suavização, remalhagem e ferramentas para controlar densidade da malha.
- Pré-visualização e histórico antes de operações destrutivas.

### 4. Foto e assistência inteligente
- Importar várias fotos, orientar, avaliar qualidade, remover fundo com refinamento de máscara e gerar relevo 2.5D ou reconstrução multiângulo quando tecnicamente possível.
- A IA deve ajudar a criar, editar, explicar erros, sugerir ferramentas e preparar impressão, sempre mostrando o que é automático, estimado ou confirmado.
- Uma única foto não deve ser apresentada como reconstrução volumétrica fiel. Informar limites e confiança do resultado.

### 5. Preparação para impressão como diferencial central
- Análise de manifold, watertight, normais, faces degeneradas, auto-interseções, espessura mínima, paredes finas, componentes soltos e volume.
- Ferramentas de reparo assistido com comparação antes/depois e possibilidade de desfazer.
- Orientação otimizada para reduzir suportes e tempo, estimativa de material e tempo, área de contato, balanços e riscos de falha.
- Perfis de impressora, tecnologia e material configuráveis, incluindo impressoras desconhecidas por configuração manual.
- Recomendações explicáveis de camada, paredes, preenchimento, suportes e temperatura conforme dados do perfil; nunca fingir que houve fatiamento real sem um motor de slicer integrado.

### 6. Arquivos e interoperabilidade
- OBJ, STL e 3MF com importação/exportação testada; preservar unidades, escala, componentes e orientação quando o formato permitir.
- Verificação de ida e volta e relatório de perda de dados em formatos que não suportem materiais ou hierarquia.
- Biblioteca de modelos offline, projetos e componentes reutilizáveis.

### 7. Confiabilidade e desempenho Android
- Trabalhar com malhas pequenas e grandes sem congelar a interface; operações pesadas fora da thread principal, progresso, cancelamento e limites de memória.
- Testar diferentes resoluções e proporções de tela, rotação, retomada de atividade e encerramento inesperado.
- Não perder projeto durante importação, exportação ou falha de uma ferramenta.
- Testes unitários, instrumentados, regressão de projetos antigos e testes com arquivos 3D reais.

## Inventário funcional de referência

### Navegação e visualização
- Órbita da câmera por arrasto de um dedo; panorâmica por dois dedos; zoom por pinça; rotação de câmera por gesto de torção.
- Câmeras perspectiva e ortográficas, vistas frontal, traseira, laterais, superior, inferior e isométrica.
- Grade configurável, eixos, sombras, wireframe, sombreado, modo de faces, contagem de triângulos, comprimento de arestas e distância entre vértices.
- Isolar seleção, enquadrar objeto/seleção, ocultar/exibir e alternar visibilidade de camadas.
- Snap à grade, rotação angular, plano de dois eixos, espaço local/global e alinhamento ortográfico. Interseção/penetração física exige teste geométrico próprio.

### Seleção e edição topológica
- Modos Objeto, Vértice, Aresta e Face.
- Seleção simples, adição/remoção por toque, janela/laço, inversão, crescer/reduzir seleção.
- Seleção de loop, ring e shell conectada.
- Vértices: mover, soldar por distância, soldagem direcionada, colapsar arestas/faces, conectar vértices e criar face por vértices.
- Arestas: corte livre por arrasto, corte ponto a ponto, loop cut, extrusão, exclusão, loop/ring select e preenchimento de contorno.
- Faces: extrusão, desenho de face por pontos, destacar/separar, clonar, selecionar shell, inverter normal, excluir e preencher abertura.
- Operações devem validar índices, degeneração, duplicatas e orientação antes de gravar o resultado.

### Objeto e malha
- Adicionar primitivas e catálogo pesquisável offline.
- Duplicar, combinar, separar, espelhar, suavizar, subdividir, isolar, ocultar e bloquear.
- Combinar objetos não deve ser confundido com união booleana: a união volumétrica é uma ferramenta separada.
- Normais suaves/planas, recálculo e inspeção de orientação.
- Importar/exportar OBJ, STL e 3MF conforme suporte real; formatos adicionais só após testes de ida e volta.

### Escultura
- Pincéis Mover, Empurrar, Puxar e Suavizar.
- Controles de raio e intensidade, simetria por eixo, máscara/proteção de região e camadas de escultura.
- Pincel com influência gradual no raio; operações com desfazer/refazer.
- Ferramentas adicionais Grab, Inflate, Flatten e Crease com testes.

### Cor e materiais
- Pintura por vértice e seleção de cor.
- Biblioteca de até 20 materiais configuráveis, com nome, cor, rugosidade e propriedades de visualização.
- Separar aparência visual de material físico real da impressora; cor/material não implica suporte a impressão multicolorida.
- Paleta, conta-gotas, preenchimento de seleção e aplicação por objeto/face.

### Precisão e transformações
- Campos numéricos para posição, rotação e escala/dimensões em mm.
- Transformação por eixo, plano, espaço local/global, pivô e espelhamento.
- Snap configurável e restrições ortográficas.
- Histórico e confirmação de medidas após importação.

### Importação por foto e reconstrução
- Importar uma ou várias fotos, corrigir orientação e avaliar nitidez/exposição.
- Remoção de fundo opcional com refinamento manual da máscara.
- Uma foto pode gerar relevo 2.5D ou reconstrução aproximada; não prometer volume completo sem estimativa de profundidade.
- Várias vistas podem alimentar reconstrução multiângulo, com indicação de qualidade/confiança.
- Inserir malha gerada no editor, permitir correção manual e validar escala.

### Preparação para impressão 3D
- Diagnóstico de malha: índices inválidos, triângulos degenerados, arestas abertas, não-manifold, normais inconsistentes e componentes desconectados.
- Espessura mínima, paredes finas, interseções, volume, dimensões, orientação e base de contato.
- Sugestão de orientação, suportes e parâmetros de fatiamento por tecnologia/material/impressora, deixando claro quando é estimativa.
- Perfis por impressora e filamento, com configuração manual quando o modelo não for conhecido.
- Exportação e validação final; não substituir o fatiador nem afirmar que um arquivo foi fatiado se isso não ocorreu.

## Fluxos de utilização
1. Criar projeto > adicionar primitiva ou importar malha > selecionar modo > editar > validar > salvar/exportar.
2. Importar OBJ/STL/3MF > inspecionar escala e normais > corrigir geometria > verificar topologia > exportar.
3. Foto > avaliar > remover fundo se necessário > gerar relevo/reconstrução compatível com as imagens > corrigir no editor > validar.
4. Escultura > escolher camada > selecionar pincel > ajustar raio/intensidade > esculpir > suavizar > validar e exportar.
5. Preparar impressão > selecionar perfil ou configurar impressora/material > executar diagnósticos > corrigir problemas > receber recomendações explicadas > exportar para o fatiador.

## Critérios de aceite e superioridade
- Cada ferramenta tem estados vazio, seleção válida e inválida, desfazer/refazer e teste unitário.
- Gestos são canceláveis e não geram dezenas de estados no histórico.
- Projetos antigos abrem e salvam sem perder especificações, fotos, objetos ou camadas.
- Operações topológicas não geram índices fora do intervalo nem triângulos degenerados silenciosamente.
- Toda recomendação de impressão informa os dados usados, limitações e o que ainda depende do fatiador.
- UI testada em telas Android compactas e grandes, com alvos de toque adequados.
- Importação/exportação passa por testes de ida e volta com arquivos de referência.
- Operações pesadas têm progresso, cancelamento e não bloqueiam a interface.
- Nenhum recurso é considerado concluído apenas por existir uma função de domínio: deve estar integrado à UI, ter testes e funcionar em fluxo real.
- A qualidade superior é medida por confiabilidade, precisão, facilidade de uso, compatibilidade e resultado de impressão, não pela quantidade de opções no menu.
