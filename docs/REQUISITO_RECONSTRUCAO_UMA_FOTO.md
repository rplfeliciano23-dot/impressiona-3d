# Reconstrução 3D a partir de uma única foto

## Requisito do produto
O usuário deve poder escolher entre (A) importar uma foto que já existe na galeria ou (B) fotografar agora. A captura pela câmera não pode ser obrigatória. O fluxo padrão deve tentar gerar um primeiro modelo utilizável a partir de uma única imagem, sem exigir dezenas de fotos.

## Diagnóstico da implementação existente
- `ProcessadorFotoReferencia.kt` já decodifica imagens, corrige orientação EXIF e permite importar/armazenar uma foto.
- `GeradorRelevoFoto.kt` gera uma placa 2.5D a partir do brilho da imagem. Isso serve para retratos, logotipos e relevos, mas não reconstrói o volume completo do objeto.
- A tela atual também contém reconstrução aproximada por três silhuetas (frente, lateral e superior).
- `CameraXCapturaGuiada.kt` oferece captura multiângulo extensa, com avaliação heurística de nitidez, exposição e movimento. Esse fluxo deve ser opcional, não o caminho obrigatório.
- Portanto, ainda não existe reconstrução volumétrica geral e precisa a partir de uma única foto. Não apresentar o relevo 2.5D como modelo 3D completo.

## Experiência desejada
1. No editor integrado, botão **Adicionar objeto > Criar pela foto**.
2. Duas opções equivalentes: **Escolher da galeria** e **Tirar foto**.
3. Analisar automaticamente a imagem: orientação, resolução, nitidez, iluminação, fundo, objeto principal e se o objeto está cortado ou parcialmente encoberto.
4. Oferecer remoção/segmentação do fundo e permitir corrigir a máscara com pincel de incluir/remover.
5. Reconhecer a categoria e características visíveis do objeto, sem assumir dimensões físicas desconhecidas.
6. Gerar uma reconstrução inicial de uma única foto, com estimativa de profundidade e forma plausível; exibir claramente as regiões inferidas/ocultas e o nível de confiança.
7. Permitir informar ao menos uma dimensão real conhecida para calibrar escala; sem referência, a escala absoluta é indeterminada.
8. Abrir o resultado imediatamente no editor integrado, como uma peça selecionada, com ferramentas de correção, suavização, espessura, fechamento de malha e inspeção.
9. Salvar a imagem original, máscara, parâmetros, malha gerada e proveniência no projeto para permitir refazer o processo.

## Estratégia de reconstrução
- **Modo rápido, uma foto:** segmentação + estimativa monocular de profundidade + reconstrução de superfície/volume com fechamento controlado. Priorizar uma silhueta coerente e malha imprimível aproximada.
- **Modo assistido:** perguntar uma dimensão conhecida e, quando necessário, uma categoria ou geometria (por exemplo, peça cilíndrica, caixa, peça mecânica). Usar essas pistas para reduzir ambiguidades.
- **Modo precisão opcional:** permitir adicionar poucas imagens complementares somente quando a análise detectar partes invisíveis relevantes ou baixa confiança. Não impor o roteiro de 38/60 fotos para todos os usuários.
- **ARCore Depth/fotogrametria:** usar como melhoria opcional quando disponível, nunca como dependência para importar uma foto da galeria.

## Limite físico que precisa ser explicado
Uma única imagem 2D não contém informação suficiente para determinar perfeitamente a parte traseira, profundidade real, cavidades ocultas ou escala absoluta de qualquer objeto arbitrário. A IA pode inferir uma forma plausível, mas não garantir cópia dimensional perfeita. Para peças técnicas que precisam encaixar, exigir dimensões/referências e validação; para objetos orgânicos/decorativos, aceitar reconstrução estimada e edição manual.

## Critérios de aceite
- O usuário consegue começar com uma foto já existente, sem abrir a câmera.
- O fluxo de uma foto não exige capturar vários ângulos.
- A imagem é analisada e segmentada, com possibilidade de corrigir a máscara.
- O modelo resultante entra no projeto aberto e aparece no viewport integrado.
- A UI distingue claramente relevo 2.5D, reconstrução estimada de uma foto e reconstrução multi-vista.
- Não afirmar precisão perfeita quando partes ocultas ou escala não são observáveis.
- Testes cobrem orientação EXIF, imagem inválida, segmentação vazia, dimensões inválidas, escala e malha fechada/validável.

## Ordem de implementação
1. Adicionar seletor da galeria ao fluxo **Criar pela foto**, reutilizando `ProcessadorFotoReferencia`.
2. Unificar os caminhos galeria/câmera no mesmo pipeline e estado de processamento.
3. Melhorar a análise da imagem e a segmentação editável.
4. Separar tecnicamente o gerador de relevo 2.5D da futura reconstrução volumétrica monocular.
5. Implementar/integrar estimativa de profundidade e reconstrução volumétrica, avaliando modelo local ou serviço de IA e seus requisitos de rede/licença/custo antes de escolher.
6. Inserir a malha gerada no editor integrado e validar malha/escala antes da exportação STL.
7. Manter multiângulo como opção avançada de maior precisão, não como obrigação.