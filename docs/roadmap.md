# Plano de evolução

Este roteiro organiza o trabalho por dependência e risco. Não representa promessa de prazo. Prioridades podem mudar conforme testes e feedback.

## Prioridade 0 | Estabilidade e preservação

- [ ] Garantir que abrir escultura preserve a forma e as proporções da peça selecionada.
- [ ] Garantir que salvar escultura atualize a peça original sem duplicação.
- [ ] Testar persistência de malhas personalizadas após fechar e reabrir o app.
- [ ] Validar desfazer/refazer com operações sucessivas.
- [ ] Executar testes e build Android em CI.

**Critério de saída:** nenhum fluxo básico perde a geometria ou identidade da peça.

## Prioridade 1 | Núcleo de modelagem

- [ ] Consolidar modelo de malha e conversões.
- [ ] Melhorar seleção de vértices/faces e operações de edição.
- [ ] Adicionar operações de transformação com unidades coerentes.
- [ ] Fortalecer histórico com snapshots seguros.
- [ ] Ampliar diagnóstico topológico e geométrico.
- [ ] Testar malhas pequenas, grandes, abertas e não manifold.

**Critério de saída:** edição reproduzível, persistente e com erros detectáveis.

## Prioridade 2 | Fluxo fotográfico

- [ ] Refinar captura guiada por ângulos.
- [ ] Melhorar organização das fotos por projeto.
- [ ] Integrar remoção de fundo e validar em aparelhos reais.
- [ ] Criar pré-visualização do objeto isolado.
- [ ] Definir integração de reconstrução multi-vista.
- [ ] Permitir revisar e corrigir a malha gerada.

**Critério de saída:** o usuário entende o que é referência, relevo 2.5D e reconstrução volumétrica.

## Prioridade 3 | IA assistiva

- [ ] Definir provedores e contrato de API suportados.
- [ ] Implementar geração/edição com tratamento de erros e limites.
- [ ] Manter credenciais protegidas.
- [ ] Exibir custos, dependências e envio de dados antes de chamadas remotas.
- [ ] Adicionar avaliação de qualidade da geometria gerada.

**Critério de saída:** integração real, testada e transparente, sem simular recursos.

## Prioridade 4 | Preparação para impressão

- [ ] Modelar perfis de impressoras e materiais.
- [ ] Adicionar validações de volume e orientação.
- [ ] Investigar integração com fatiadores.
- [ ] Importar métricas reais de tempo, material e suportes.
- [ ] Evoluir cálculo de custos com dados reais.
- [ ] Testar em impressoras e materiais diferentes.

**Critério de saída:** recomendações rastreáveis e sem promessas de precisão não comprovada.

## Prioridade 5 | Qualidade e distribuição

- [ ] Testes em diferentes tamanhos e versões de Android.
- [ ] Avaliação de desempenho e consumo de memória.
- [ ] Acessibilidade e usabilidade móvel.
- [ ] Política de privacidade para recursos online.
- [ ] Assinatura e pipeline de release.
- [ ] Checklist de publicação na Play Store.

## Regra de priorização

Estabilidade, preservação de dados e correção geométrica vêm antes de efeitos visuais ou novas telas. Não iniciar integração grande enquanto o fluxo básico correspondente ainda falhar.
