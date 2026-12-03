# Editor 3D integrado

## Escopo funcional completo
O conjunto das 12 funcionalidades indispensáveis, com estado conhecido, etapas e critérios gerais de conclusão, está consolidado em [REQUISITOS_FUNCIONAIS_COMPLETOS.md](REQUISITOS_FUNCIONAIS_COMPLETOS.md). Este plano do editor integrado deve ser executado em conformidade com esse documento.

## Objetivo
Unificar visualização, seleção e edição no mesmo espaço de trabalho. O usuário não deve precisar sair da visualização do projeto para escolher uma peça e abrir outra tela de edição.

## Estrutura da tela
1. **Viewport 3D persistente**: ocupa a maior área disponível; mantém rotação por arraste e zoom por pinça. A seleção de uma peça define o alvo das ferramentas.
2. **Barra contextual de ferramentas**: acessível junto ao viewport, recolhível em telas pequenas. Modos iniciais: Selecionar, Mover, Girar, Escalar e Esculpir. Ferramentas ainda não conectadas ao motor geométrico devem aparecer desabilitadas, nunca aparentar funcionar.
3. **Adicionar (+)**: abre uma folha/modal dentro do editor com primitivas (cubo, cilindro e tubo), biblioteca local e importação de modelos. Inserção adiciona a peça ao projeto atual e seleciona-a.
4. **Painel de objetos/camadas**: lista as peças do projeto; permite selecionar, ocultar/exibir, bloquear/desbloquear, duplicar, renomear e excluir. A seleção não navega para outra tela.
5. **Painel de propriedades**: transforma e dimensiona a peça selecionada em milímetros. Atualizações refletem no viewport imediatamente.
6. **Ações do projeto**: desfazer/refazer, salvar e exportar permanecem acessíveis sem abandonar o editor.

## Estado e integração
- O projeto e a lista de peças são a única fonte de verdade do editor.
- O objeto selecionado é identificado por Peca3D.id, nunca por índice visual.
- Toda alteração passa por operações imutáveis ou callbacks centralizados e atualiza o renderizador.
- Peças ocultas não são renderizadas; peças bloqueadas não recebem transformações nem operações destrutivas.
- Camadas de escultura existentes permanecem vinculadas à peça correspondente e serão acessadas no contexto do editor, sem perder a malha-base.
- Salvar serializa o projeto completo, incluindo objetos, transformações, visibilidade, bloqueio e camadas.
- Importação usa o importador já existente e acrescenta as peças ao projeto aberto, respeitando o limite atual de 100 objetos.
- O histórico atual do editor guarda até 100 estados de peças na sessão aberta; desfazer/refazer cobre alterações da lista e das propriedades, mas ainda não é persistido nem global entre telas.

## Sequência de entrega
1. Criar a rota e o contêiner Compose do editor integrado, sem remover as telas antigas.
2. Extrair/reutilizar o viewport OpenGL existente como componente compartilhado.
3. Mover seleção, lista de objetos e propriedades para painéis do mesmo editor.
4. Ligar a barra contextual às operações já suportadas; marcar claramente o que ainda não possui implementação geométrica.
5. Integrar o seletor de objetos e importação no projeto ativo.
6. Conectar histórico global, camadas, persistência e exportação.
7. Rodar testes unitários e assembleDebug; revisar o APK em aparelho antes de considerar pronto.

## Critérios de aceite
- Abrir um projeto leva diretamente ao editor integrado.
- Girar e aproximar o modelo não fecha nem troca o painel de ferramentas.
- Selecionar outra peça muda o alvo sem navegar para outra tela.
- Adicionar/importar insere no projeto atual e a nova peça aparece selecionada.
- Ocultar, bloquear, duplicar e excluir funcionam no mesmo espaço de trabalho.
- Alterações persistem após salvar, fechar e reabrir.
- Nenhum controle é apresentado como funcional quando ainda não está conectado ao motor 3D.

## Integração de criação por foto
O editor integrado também deve oferecer **Adicionar objeto > Criar pela foto**, com escolha entre galeria e câmera. O fluxo de uma única foto será o padrão rápido; captura multiângulo e ARCore Depth ficam como opções avançadas. Requisitos, limites físicos e critérios de aceite estão em `docs/REQUISITO_RECONSTRUCAO_UMA_FOTO.md`. A peça reconstruída deve entrar diretamente no projeto atual e abrir selecionada no viewport.

## Validação contínua
O workflow Android aceita PRs direcionadas à `main` e à branch `feature/camadas-escultura`, para permitir validar esta evolução enquanto a base das camadas ainda está em revisão. A validação exigida continua sendo `gradle testDebugUnitTest assembleDebug`.
