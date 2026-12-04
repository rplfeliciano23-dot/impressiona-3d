# AGENTS.md | Instruções para agentes e colaboradores

Este arquivo define as regras de trabalho para GitHub Copilot, agentes de programação, revisores e pessoas que contribuam com o Impressiona 3D.

## 1. Missão do produto

Desenvolver um aplicativo **Android nativo** chamado Impressiona 3D, voltado à criação de modelos técnicos e artísticos, edição de malhas, escultura, uso de referências fotográficas e preparação responsável de arquivos para impressão 3D.

Não ampliar o escopo para aplicativo desktop, iOS ou PWA sem decisão explícita do responsável pelo projeto.

## 2. Regras inegociáveis

- Preserve funcionalidades existentes, projetos salvos, identificadores, dimensões e referências dos usuários.
- Faça alterações pequenas, coesas e reversíveis. Evite reescrever telas ou subsistemas inteiros sem necessidade demonstrada.
- Não substitua a geometria selecionada por uma primitiva diferente ao abrir uma ferramenta. Exemplo: entrar no modo de escultura com um cubo selecionado deve manter o cubo e sua malha, não convertê-lo silenciosamente em esfera.
- Ao salvar uma edição/escultura, atualize a peça selecionada no projeto, preservando seu ID, nome, posição, rotação, escala e metadados que não foram editados.
- Não descarte malha personalizada em favor de uma forma padrão.
- Mantenha unidades explícitas. Dimensões do projeto são tratadas em milímetros, salvo quando um formato importado exigir conversão documentada.
- Não apresente estimativas aproximadas como se fossem resultados reais de um fatiador.
- Não invente integração, API, serviço, teste, compatibilidade ou validação que não tenha sido executada.
- Nunca grave chaves de API, tokens, senhas ou dados pessoais no código, logs, commits ou documentação.
- Não faça merge, publicação ou alteração destrutiva sem autorização apropriada.

## 3. Arquitetura e organização

Respeite a separação por responsabilidade:

- `ui/`: telas e componentes de interface.
- `models/`: modelos de domínio, geometrias, malhas e validadores.
- `editor/`: operações de edição, escultura e fluxos do editor.
- `data/`: armazenamento, configurações e serialização.
- `rendering/`: visualização e renderização 3D.
- `importacao/`: leitura e conversão de formatos externos.
- `camera/`: captura guiada e fluxos associados à câmera.

Use os pacotes e nomes reais do repositório. Não crie uma segunda implementação de uma classe existente. Evite concentrar novas regras de negócio em `MainActivity.kt`; extraia serviços, modelos e componentes por responsabilidade quando for seguro.

## 4. Processo obrigatório antes de editar

1. Leia este arquivo e o documento da funcionalidade envolvida.
2. Inspecione os arquivos atuais e suas chamadas. Não trabalhe a partir de uma versão antiga presumida.
3. Identifique os dados persistidos e os fluxos que dependem do comportamento.
4. Defina o menor conjunto de arquivos que resolve o problema.
5. Verifique compatibilidade com Kotlin, Compose, Gradle e Android SDK usados pelo projeto.
6. Preserve APIs internas existentes ou atualize todos os pontos de chamada.

## 5. Processo obrigatório depois de editar

1. Revise o diff completo.
2. Execute testes unitários relacionados.
3. Execute a compilação de depuração quando o ambiente permitir.
4. Se não puder executar build/testes, informe isso explicitamente. Não diga que compilou ou validou.
5. Adicione testes para regras de domínio e casos de regressão sempre que viável.
6. Atualize documentação quando arquitetura, comportamento, formato, configuração ou limitações mudarem.
7. Resuma arquivos alterados, comportamento, riscos, testes executados e pendências.

## 6. Regras de modelagem e escultura

- A peça selecionada é a fonte de verdade do contexto de edição.
- A geometria inicial deve refletir o tipo e as dimensões da peça.
- A malha personalizada existente tem prioridade sobre a geração de uma malha primitiva.
- Operações de escultura devem manter índices válidos e não produzir coordenadas não finitas.
- Histórico desfazer/refazer deve registrar estados coerentes e não compartilhar arrays mutáveis de forma acidental.
- A gravação deve atualizar a mesma peça do projeto, não criar uma peça duplicada sem solicitação.
- Antes de operações destrutivas na topologia, preserve uma cópia de estado para histórico/recuperação.

## 7. Regras para fotos e IA

- Uma fotografia única pode produzir uma aproximação ou relevo 2.5D, mas não revela a geometria completa de todos os lados.
- Não rotule relevo 2.5D como reconstrução volumétrica 360°.
- Múltiplas vistas devem ser tratadas como referências distintas, com limitações explícitas.
- Integrações remotas dependem de endpoint, modelo, conectividade, credenciais e compatibilidade do serviço.
- Chaves devem permanecer no armazenamento seguro do Android e nunca ser incluídas em mensagens de erro ou logs.
- Toda geração automática precisa permitir revisão antes de ser tratada como modelo pronto para fabricação.

## 8. Regras de segurança e privacidade

- Solicite permissões apenas quando necessárias.
- Respeite permissões persistentes de leitura de URIs concedidas pelo Android.
- Evite enviar fotos ou modelos para serviços externos sem ação e informação claras ao usuário.
- Não registre conteúdo de imagens, arquivos privados ou credenciais.
- Valide tamanho, estrutura, índices e limites de recursos de arquivos importados antes de processá-los.

## 9. Critério de pronto

Uma tarefa só está pronta quando:
- o comportamento solicitado está implementado no fluxo real;
- a seleção, persistência e navegação continuam corretas;
- erros e limites têm tratamento visível;
- testes relevantes passam, ou a impossibilidade de executá-los é registrada;
- documentação afetada está atualizada;
- não há afirmações exageradas sobre precisão, compatibilidade ou automação.

## 10. Formato da entrega

Ao concluir, forneça:
- resumo do que mudou;
- lista de arquivos criados/alterados;
- como o comportamento funciona;
- testes/build executados e resultados;
- limitações conhecidas;
- link do commit ou pull request, quando houver.

**Prioridade máxima:** preservar os dados e o trabalho do usuário. Uma melhoria visual não justifica perder uma peça, uma malha ou um projeto.
