# Requisitos funcionais completos — Impressiona 3D

Este documento consolida as funcionalidades indispensáveis aprovadas para o aplicativo Android Impressiona 3D. Ele complementa o plano do editor integrado e o requisito de reconstrução por fotografia. A interface-alvo é híbrida: viewport 3D amplo e persistente, ferramentas principais acessíveis e painéis avançados recolhíveis.

## Regras de produto

- O editor integrado é o espaço principal de trabalho. Selecionar, adicionar e editar peças não deve obrigar o usuário a abandonar o viewport.
- Modelagem artística e modelagem técnica convivem no mesmo projeto e no mesmo editor.
- O projeto aberto é a fonte de verdade: objetos, transformações, camadas, referências, histórico e configurações devem permanecer associados a ele.
- Recursos ainda não conectados ao motor geométrico devem ficar identificados como indisponíveis/em desenvolvimento; nunca simular uma operação concluída.
- Cada etapa deve preservar compatibilidade com projetos existentes e ser entregue com testes, compilação Android e validação adequada.
- A reconstrução por uma foto é estimativa: partes ocultas e escala absoluta não podem ser recuperadas com certeza sem referências adicionais.

## As 12 funcionalidades indispensáveis e seu estado conhecido

Legenda: **Base existente** = documentada no README atual; **Parcial** = existe uma primeira versão, com limitações; **Planejada** = requisito definido, implementação ainda necessária ou não confirmada.

1. **Editor 3D integrado — Parcial (primeira tela conectada na branch feature/editor-integrado)**
   - A tela `EditorIntegrado.kt` já mantém o viewport OpenGL existente visível enquanto a pessoa usa a barra de ferramentas e os painéis.
   - A rota principal encaminha projetos novos, projetos salvos, modelos básicos e modelos da biblioteca para o editor integrado.
   - A barra já oferece Selecionar, Mover, Girar, Escalar e acesso à escultura. Mover/girar/escalar atualizam os dados reais da peça e refletem no viewport.
   - O painel de objetos permite selecionar, ocultar/exibir, bloquear/desbloquear, duplicar e excluir.
   - Adição direta de cubo e cilindro e seleção pesquisável dos modelos do catálogo offline; importação STL/OBJ/3MF acrescenta as peças ao projeto aberto.
   - Ainda faltam manipulação direta por gizmos no viewport, biblioteca ampliada, painel contextual compacto/colapsável, undo/redo geral do projeto e escultura incorporada sobre o mesmo viewport.
   - Reutiliza o renderizador existente; não cria um segundo estado concorrente do projeto.

2. **Biblioteca de objetos e formas — Base existente/Expansão planejada**
   - Biblioteca offline inicial documentada com 26 modelos paramétricos.
   - Adicionar primitivas, componentes técnicos, peças utilitárias, personagens, animais, miniaturas e objetos decorativos.
   - Permitir inserir qualquer item no projeto atual e continuar editando suas partes.
   - Crescimento do catálogo sem remover modelos ou projetos existentes.

3. **Modelagem manual livre e escultura — Parcial**
   - Preservar o motor de escultura e o histórico já existentes.
   - Evoluir ferramentas de pincel: adicionar/remover volume, puxar/empurrar, suavizar, achatar, inflar, pinçar e deformar.
   - Ajustar raio, intensidade e suavidade; oferecer simetria quando suportada.
   - Operações devem atuar na peça/camada selecionada e ter desfazer/refazer.

4. **Modelagem técnica paramétrica — Parcial**
   - Manter criação de peças e dimensões em milímetros.
   - Evoluir furos, encaixes, roscas, extrusão, revolução, cortes, união/subtração/interseção e tolerâncias.
   - Exibir dimensões e parâmetros editáveis, com unidades explícitas.
   - Não declarar precisão mecânica ou resistência estrutural sem validação apropriada.

5. **IA para criação por texto e imagem — Parcial/Planejada**
   - Manter o assistente atual de especificação e seus rascunhos locais.
   - Planejar geração de geometria editável a partir de texto e de imagem, com provedor/modelo local ou serviço externo escolhido após avaliar custo, privacidade, licença e requisitos.
   - O resultado deve entrar como objeto editável no projeto, nunca apenas como imagem/renderização.
   - Distinguir claramente rascunho, reconstrução estimada e peça validada.

6. **Importação de foto e remoção automática de fundo — Parcial/Planejada**
   - Permitir escolher imagem existente na galeria ou usar a câmera; galeria é caminho de primeira classe.
   - Analisar orientação, resolução, nitidez, iluminação, objeto principal e oclusões.
   - Segmentar/remover fundo automaticamente, com pincel para corrigir áreas incluídas/excluídas.
   - Guardar original, máscara e parâmetros no projeto.
   - A remoção de fundo ainda não está integrada conforme o README atual.

7. **Camadas de objetos e de escultura — Parcial**
   - Camadas de objetos: criar, selecionar, renomear, ocultar/exibir, bloquear/desbloquear, duplicar, reorganizar e excluir.
   - Cada objeto/parte deve poder ser editado independentemente (por exemplo cabeça, corpo, braços, pernas e acessórios).
   - Camadas de escultura devem preservar a malha-base e permitir alternar estados sem perder trabalho.
   - Evolução desejada: histórico não destrutivo por operações/deltas e máscaras quando viável. Snapshots independentes não devem ser descritos como composição avançada por pinceladas.
   - Persistir camadas e estados ao salvar/reabrir.

8. **Ferramentas de transformação e edição — Parcial**
   - Mover, girar, escalar, espelhar, alinhar, duplicar, apagar, cortar, unir e separar.
   - Propriedades numéricas em milímetros e transformações pelo toque.
   - Operações destrutivas devem respeitar bloqueios e permitir desfazer quando tecnicamente possível.
   - Operações booleanas e ferramentas ainda não suportadas só devem aparecer ativas após integração e testes.

9. **Histórico, salvamento e recuperação — Base existente/Expansão planejada**
   - Manter salvamento local de projetos e undo/redo de escultura.
   - Evoluir histórico de ações do projeto, autosave, recuperação após encerramento inesperado e versões/estados recuperáveis.
   - Persistir objetos, transformações, camadas, fotos, parâmetros de geração e configurações relevantes.
   - Testar abertura de projetos antigos e recuperação após interrupção.

10. **Verificação e reparo de malha para impressão — Parcial**
    - Manter verificações atuais de índices, triângulos degenerados, arestas abertas, não-manifold e orientação inconsistente.
    - Evoluir análise de espessura mínima, auto-interseções, componentes soltos, cavidades e regiões frágeis.
    - Oferecer reparos assistidos e relatório claro do que foi corrigido e do que continua pendente.
    - Não prometer que uma malha está imprimível quando apenas verificações básicas foram executadas.

11. **Preparação inteligente para impressoras 3D — Parcial/Planejada**
    - Manter o assistente inicial de impressão e a calculadora de custos já documentados.
    - Evoluir orientação, suportes, altura de camada, preenchimento, velocidade, material, temperatura e limites de volume conforme impressora/bico/material informados.
    - Recomendar economia de filamento sem comprometer os requisitos de qualidade definidos pelo usuário.
    - Integrar com fatiador ou motor de fatiamento para obter estimativas reais de tempo/material; até lá, distinguir recomendações preliminares de resultados calculados.
    - Não afirmar compatibilidade universal automática: solicitar dados da impressora e material quando necessários.

12. **Exportação e intercâmbio de modelos — Parcial**
    - Preservar exportação STL e OBJ já documentada.
    - Implementar e validar exportação 3MF, além de verificar unidades, escala, orientação e integridade da malha.
    - Manter importação STL/OBJ/3MF existente e documentar limites de cada formato.
    - Exportar a montagem ou peças selecionadas, com nomes claros e sem alterar o projeto original.

## Sequência recomendada de implementação

### Etapa A — Editor integrado e fluxo central
- Construir a tela única com viewport persistente.
- Conectar seleção, transformações existentes, propriedades, biblioteca, objetos/camadas, salvar, desfazer/refazer e exportar.
- Integrar a adição/importação ao projeto aberto.
- Critério de aceite: criar/abrir projeto, selecionar peça, alterar posição/dimensões, adicionar outra peça e salvar/reabrir sem sair do editor.

### Etapa B — Modelagem e escultura
- Consolidar ferramentas manuais e paramétricas em módulos separados.
- Integrar operações geométricas reais, simetria e ferramentas de escultura.
- Evoluir camadas não destrutivas e histórico de projeto.
- Critério de aceite: editar partes independentes, alternar camadas, desfazer/refazer e recuperar o estado após reabrir.

### Etapa C — Foto e IA
- Integrar galeria e câmera ao mesmo fluxo.
- Implementar segmentação automática com correção manual.
- Avaliar e integrar reconstrução monocular estimada e geração por texto, respeitando privacidade, custos e licenças.
- Critério de aceite: resultado entra como malha editável no viewport e informa claramente limitações de escala e partes ocultas.

### Etapa D — Qualidade e fabricação
- Expandir diagnóstico e reparo de malhas.
- Integrar dados de impressora/material e fatiador.
- Evoluir recomendações de impressão e cálculo de custos.
- Critério de aceite: relatório verificável, configurações rastreáveis e estimativas provenientes do fatiador quando apresentadas como tempo/material de impressão.

### Etapa E — Exportação e robustez
- Completar exportação 3MF e validar STL/OBJ/3MF.
- Testar projetos grandes, falhas, autosave, recuperação e aparelhos Android reais.
- Critério de aceite: exportações reabrem em ferramentas externas e preservam dimensões e integridade esperadas.

## Definição de pronto

Uma funcionalidade só pode ser marcada como concluída quando:
1. estiver implementada e conectada à interface e ao estado real do projeto;
2. tiver testes apropriados;
3. passar por `testDebugUnitTest` e `assembleDebug`;
4. tiver seus limites documentados;
5. não regredir recursos existentes; e
6. quando envolver renderização, câmera ou impressão, tiver validação prática compatível com o risco.

Este documento é o escopo funcional consolidado. Ele não declara que os 12 itens já estão implementados.
