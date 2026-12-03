# Impressiona 3D: especificação funcional baseada no app de referência

Este documento converte o estudo do 3D Modeling App: Sculpt & Draw em requisitos próprios do Impressiona 3D. A referência orienta a cobertura funcional e os fluxos, não a identidade visual, o código ou a cópia literal da interface.

## Princípios
- Android nativo, uso confortável em tela pequena e controles acessíveis ao toque.
- Editor por contexto: Objeto, Vértice, Aresta, Face e Escultura.
- Ferramentas aparecem conforme o modo e a seleção; operações destrutivas pedem confirmação quando necessário.
- Desfazer/refazer deve abranger geometria, seleção, materiais e parâmetros, com agrupamento de gestos.
- Autosave seguro, recuperação após encerramento inesperado e compatibilidade com projetos antigos.
- Modelagem artística e paramétrica coexistem; dimensões físicas são exibidas em milímetros.
- Nenhuma ferramenta pode declarar uma malha pronta para impressão sem executar diagnóstico adequado.

## Inventário funcional obrigatório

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
- Ferramentas adicionais como Grab, Inflate, Flatten e Crease podem ser acrescentadas em etapa própria com testes.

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

## Critérios de aceite
- Cada ferramenta tem estado vazio, seleção válida, seleção inválida, desfazer/refazer e teste unitário.
- Gestos são canceláveis e não geram dezenas de estados no histórico.
- Projetos antigos abrem e salvam sem perder especificações, fotos, objetos ou camadas.
- Operações topológicas não geram índices fora do intervalo nem triângulos degenerados silenciosamente.
- Toda recomendação de impressão informa os dados usados e o que ainda depende do fatiador.
- UI testada em telas Android compactas e grandes, com alvos de toque adequados.
