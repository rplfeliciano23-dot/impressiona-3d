# Modelagem, peças e malhas 3D

## Conceitos

### Projeto
Contêiner lógico que agrupa uma ou mais peças e seus dados associados, como nome e referências fotográficas.

### Peça
Elemento selecionável dentro de um projeto. Pode representar uma primitiva, componente ou malha importada/personalizada. Sua identidade deve permanecer estável durante edição e escultura.

### Malha
Representação geométrica formada por vértices e faces/triângulos. A malha é a geometria efetiva que deve ser renderizada, editada, validada e exportada.

## Unidades e dimensões

As dimensões de trabalho do aplicativo são expressas em milímetros. A renderização pode normalizar ou transformar coordenadas para exibição, mas a conversão não pode alterar as dimensões físicas persistidas.

Ao importar formatos sem unidade padronizada, a interpretação adotada deve ser explícita. Atualmente:
- STL: coordenadas interpretadas como milímetros.
- OBJ: coordenadas interpretadas como milímetros.
- 3MF: unidades declaradas convertidas para milímetros.

## Regras de identidade e edição

- A peça selecionada define o contexto da ferramenta.
- Entrar em escultura não pode trocar a forma por outra primitiva.
- Uma malha personalizada salva deve ter prioridade sobre qualquer malha gerada automaticamente.
- Salvar alterações deve atualizar a mesma peça, preservando ID e transformações que não foram alteradas.
- Duplicação deve gerar nova identidade de peça de maneira explícita.
- Mudanças de topologia precisam manter índices e referências consistentes.

## Escultura

O fluxo de escultura deve:
1. obter a peça selecionada;
2. carregar sua malha personalizada, se existir;
3. caso contrário, gerar malha inicial compatível com o tipo e proporções da peça;
4. permitir operações de escultura sem substituir o objeto;
5. recalcular normais e limites quando necessário;
6. validar a malha;
7. registrar estados no histórico;
8. salvar de volta na peça original.

Uma nova escultura sem peça selecionada pode começar com uma forma padrão, desde que isso seja informado e não afete projetos existentes.

## Histórico

Desfazer/refazer deve trabalhar com estados reproduzíveis. Atenção a arrays mutáveis: armazenar uma referência para um array que continuará sendo modificado pode corromper estados anteriores. Considere snapshots/copias defensivas e limites de memória para malhas grandes.

## Validação geométrica

O diagnóstico atual cobre verificações básicas, incluindo:
- índices fora do intervalo;
- triângulos degenerados;
- arestas abertas;
- arestas não manifold;
- orientação inconsistente.

Isso não garante, por si só, que a peça seja imprimível. Verificações futuras podem incluir auto-interseções, espessura mínima, cavidades internas, normais, componentes desconectados e limitações do processo de fabricação.

## Renderização

A renderização é uma representação visual, não a fonte de verdade da geometria. Alterar câmera, zoom ou rotação de visualização não deve modificar coordenadas físicas da peça.

## Testes recomendados

- cubo e cilindro preservam forma ao abrir escultura;
- proporções são mantidas;
- malha personalizada sobrevive a salvar e reabrir;
- salvar escultura atualiza a peça original;
- índices de faces são válidos após cada operação;
- desfazer/refazer restaura exatamente os estados;
- exportar e reimportar não causa escala inesperada.
