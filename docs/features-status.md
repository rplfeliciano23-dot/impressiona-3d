# Funcionalidades e estado de implementação

Este documento evita confundir uma função existente com uma capacidade ainda em desenvolvimento. O status deve ser atualizado junto com o código.

## Implementado segundo o README e a estrutura atual do repositório

| Área | Estado documentado | Observações |
|---|---|---|
| Aplicativo Android | Implementado | Kotlin, Compose e build Android |
| Visualização 3D | Implementada | OpenGL ES e interação por toque |
| Peças primitivas | Implementadas | Dimensões em milímetros |
| Projetos com várias peças | Implementados | Seleção, busca, duplicação, posição e rotação |
| Alinhamento geométrico | Implementado | Baseado em dimensões nominais |
| Escultura | Implementação existente | Histórico desfazer/refazer; preservar forma e peça selecionada é requisito crítico |
| Persistência local | Implementada | Projetos salvos no aparelho |
| Exportação STL e OBJ | Implementada | Montagem completa |
| Importação STL | Implementada | ASCII e binário |
| Importação OBJ | Implementada | Triangulação de faces poligonais |
| Importação 3MF | Parcial | Malha triangular direta em um objeto, sem transformações |
| Diagnóstico de malha | Básico implementado | Índices, degeneração, arestas abertas/não manifold e orientação |
| Fotos de referência | Implementadas | Múltiplas fotos, miniaturas, remoção e permissões persistidas |
| Relevo 2.5D local | Implementado | A partir da primeira foto selecionada; não é reconstrução 360° |
| Assistente de impressão | Inicial implementado | Perfis de volume, material, bico, camada, preenchimento e objetivo |
| Calculadora de custos | Implementada | Usa dados informados pelo usuário/fatiador |
| Splash e ícone | Implementados | Recursos Android |
| Navegação de retorno | Implementada | Deve continuar sendo testada em mudanças de fluxo |
| Biblioteca 3D offline | Implementada | 26 modelos paramétricos iniciais segundo o README |
| Importação de modelos na biblioteca | Implementada | Abre modelo convertido como projeto pessoal |

## Parcial, experimental ou dependente de validação

- Escultura e edição avançada de topologia precisam de validação com malhas reais e fluxos longos.
- Diagnóstico de malha não cobre todas as auto-interseções, espessuras mínimas e cavidades internas.
- Assistente de impressão ainda não substitui análise de fatiador.
- Recomendações de impressão são preliminares e dependem dos dados informados.
- Integração com IA depende de endpoint, modelo, chave e compatibilidade da API configurada.
- Dependências de câmera, ARCore e segmentação não significam que todos os fluxos avançados estejam completos.

## Planejado ou não confirmado como concluído

- Reconstrução volumétrica por IA a partir de múltiplas vistas.
- Geração 3D por texto.
- Remoção de fundo integrada e validada em todo o fluxo.
- Integração real com fatiadores e perfis oficiais de fabricantes.
- Estimativa automática confiável de tempo e material via fatiador.
- Diagnóstico mais profundo de malha e validação de impressão.
- Testes extensivos em aparelhos físicos e impressoras diferentes.

## Regras de atualização

Ao concluir uma funcionalidade:
1. descreva o comportamento observável;
2. indique arquivos e subsistemas envolvidos;
3. adicione testes ou evidências;
4. atualize a linha correspondente;
5. mantenha limitações remanescentes visíveis.

Não use o status "concluído" para botão sem ação, tela demonstrativa, integração simulada ou código sem validação mínima.
