# Interface e navegação do Impressiona 3D

## Organização das páginas

A navegação principal usa quatro destinos:
- **Início:** painel de entrada e atalhos para iniciar um projeto, modelagem por descrição, escultura e modelos básicos.
- **Modelos:** biblioteca de formas e pontos de partida.
- **Projetos:** biblioteca de criações salvas no aparelho.
- **Ajustes:** preferências e informações do aplicativo.

Os fluxos de trabalho imersivos, como criação/edição de uma peça, visualização 3D, escultura e modelagem por conversa, ocultam a barra inferior para reservar espaço à ferramenta. O botão Voltar e o tratamento de retorno do Android continuam responsáveis por voltar ao contexto anterior.

## Preferências

A unidade padrão é persistida em SharedPreferences no dispositivo. As opções disponíveis são milímetros (mm) e centímetros (cm). A preferência é aplicada aos campos manuais da tela de modelagem por descrição; a geometria continua armazenada internamente em milímetros para manter consistência e precisão.

## Identidade visual

A interface usa fundo azul-marinho profundo, cartões em tons de ardósia, ciano para ações principais e cantos arredondados. O painel inicial destaca uma ação primária e mantém ferramentas secundárias em cartões separados, com textos curtos e hierarquia visual.

## Próximas melhorias de UX

- Criar um fluxo dedicado para fotos de referência, separado do editor de geometria.
- Criar área própria de preparação para impressão e recomendações de fatiamento.
- Adicionar preferências de aparência e acessibilidade quando estiverem ligadas a comportamentos reais do aplicativo.
- Acrescentar estados vazios, carregamento e mensagens de erro padronizadas às páginas.
