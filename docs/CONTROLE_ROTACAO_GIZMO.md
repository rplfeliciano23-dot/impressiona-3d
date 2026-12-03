# Controle de rotação pelo gizmo

## Comportamento
- No modo Girar, o toque identifica o eixo/plano do anel X, Y ou Z.
- O editor projeta pontos amostrados do anel usando a câmera e a transformação atuais da peça.
- Durante o arrasto, encontra o ponto do anel projetado mais próximo do dedo e calcula a diferença angular incremental.
- A diferença é normalizada para o menor percurso entre -180° e +180°, evitando saltos na passagem de 360°/0°.
- O eixo Y recebe correção de orientação porque o plano XZ tem parametrização inversa em relação aos planos XY e YZ.
- O histórico agrupa o gesto completo em uma única operação de desfazer/refazer.

## Testes automatizados
- Casos unitários cobrem passagem 359°→1°, passagem 1°→359°, diferença comum, normalização acima de uma volta e menor percurso angular.

## Limites atuais
- A seleção do anel e o parâmetro angular usam amostragem de 360 pontos, com resolução angular de aproximadamente 1 grau; a rotação é aproximada pela resolução da amostra.
- A transformação local é aplicada aos ângulos de Euler existentes da peça; não é ainda um sistema de quaternion.
- A validação de toque, perspectiva extrema e rotação contínua deve ser feita em aparelho Android físico.
