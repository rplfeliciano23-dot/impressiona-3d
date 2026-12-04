# Preparação para impressão 3D

## Objetivo

O assistente de impressão reúne dados básicos da impressora, material e objetivo de fabricação para oferecer orientações preliminares. Ele não deve ser apresentado como substituto de um fatiador.

## Parâmetros conhecidos no fluxo inicial

O assistente inclui:
- perfil de volume padrão/grande ou dimensões personalizadas;
- material;
- diâmetro do bico;
- altura de camada;
- preenchimento;
- objetivo da peça;
- análise da caixa delimitadora com consideração da rotação nominal;
- salvamento local das preferências.

Os valores finais devem sempre ser conferidos com a impressora, o material e o fatiador utilizados.

## Limitações atuais

- Não há conexão confirmada com perfis oficiais de fabricantes.
- Não há integração confirmada com fatiador.
- A análise de dimensões usa caixas delimitadoras nominais.
- Não detecta de forma abrangente colisões complexas, suportes, ilhas, malhas abertas ou folgas reais.
- Estimativas automáticas de tempo e material dependem de integração com fatiador.

Não inventar perfis ou afirmar compatibilidade universal com base apenas em dimensões.

## Calculadora de custos

A calculadora estima:
- custo de filamento, incluindo desperdício informado;
- consumo elétrico;
- custo total.

Ela utiliza dados fornecidos pelo usuário ou pelo fatiador, como massa em gramas, duração, potência média, preço do rolo e tarifa elétrica. O cálculo não significa que o aplicativo tenha calculado automaticamente o fatiamento.

## Recomendações de evolução

1. Criar um modelo de perfil de impressora com dimensões úteis e restrições.
2. Diferenciar dados fornecidos pelo usuário de dados detectados automaticamente.
3. Integrar um fatiador somente após definir contrato, licença e compatibilidade.
4. Importar resultados reais de tempo, massa e suportes.
5. Adicionar verificações de orientação, espessura, manifold e volume.
6. Apresentar avisos claros e permitir revisão antes de exportar.

## Critério de segurança da recomendação

Toda recomendação deve indicar os dados que a sustentam e seu nível de confiança. Quando faltarem dados da impressora ou do material, mostrar uma recomendação genérica como preliminar, nunca como garantia de sucesso.
