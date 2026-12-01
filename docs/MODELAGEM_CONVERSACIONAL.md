# Modelagem 3D por conversa

## Primeira entrega Android

A tela `TelaModelagemConversacional` oferece uma experiência inicial de descrição textual, histórico de conversa e edição manual dos parâmetros da peça selecionada.

O interpretador `InterpretadorDescricao3D` é local e determinístico. Nesta versão ele cria bases paramétricas de cubo/caixa e cilindro, reconhece dimensões em milímetros, centímetros e metros, e aplica alterações de largura, profundidade e altura por mensagens.

## Arquitetura

- A tela de conversa mantém a experiência de interação e o histórico.
- O interpretador transforma comandos suportados em atualizações de `Peca3D`.
- A mesma peça pode ser ajustada pelos campos manuais.
- O projeto segue para o editor 3D existente, sem criar um segundo formato de malha.
- O interpretador fica isolado para permitir trocar sua implementação por um adaptador de IA no futuro.

## Próxima etapa: IA generativa

Para entender pedidos livres, gerar modelos complexos e preservar a intenção entre várias mensagens, a próxima camada deverá usar um serviço de IA acessado por backend seguro. Chaves privadas não devem ser incluídas no APK Android.

Fluxo recomendado:
1. Enviar a descrição, o histórico relevante e a especificação paramétrica atual ao backend.
2. Solicitar saída estruturada e validável, não executar código arbitrário retornado pelo modelo.
3. Validar tipos, limites dimensionais, operações permitidas e unidades.
4. Converter a especificação para as primitivas/operadores geométricos do Impressiona 3D.
5. Gerar e validar a malha antes de apresentá-la.
6. Registrar uma versão para permitir desfazer e comparar.
7. Aplicar alterações textuais à mesma árvore paramétrica, preservando os parâmetros não mencionados.

## Limites atuais

- O interpretador inicial não é um LLM e não compreende qualquer descrição.
- Ainda não gera superfícies orgânicas, furos booleanos ou conjuntos complexos por texto.
- O editor manual atual é usado depois da geração; nesta primeira tela os campos manuais editam dimensões básicas.
- A geometria gerada deve ser revisada e validada antes de impressão.
