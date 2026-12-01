# Referências e evolução da interface | Impressiona 3D

## Objetivo

Evoluir a interface do Impressiona 3D para um estúdio de modelagem Android de nível profissional, com fluxo mobile-first, área 3D ampla, ferramentas acessíveis e identidade visual consistente. A interface existente e os recursos funcionais do projeto são a base: referências externas servem para acelerar decisões, não para substituir a arquitetura ou a identidade do produto.

## Auditoria da interface atual no repositório

### Componentes existentes
- `ui/TelaInicial.kt`: página inicial com marca, chamada para novo projeto, atalhos de escultura, modelos básicos e criações.
- `ui/TelaEscultura.kt`: editor de escultura com viewport OpenGL, modos esculpir/girar, pincéis, controles de raio/intensidade/suavidade, histórico e salvamento.
- `MainActivity.kt`: contém as telas de criação, visualização, modelos, criações e a navegação principal.
- Recursos Android: ícone launcher, ícone de splash, cores, strings e temas.
- Navegação de retorno e `BackHandler` já existem.

### Pontos que precisam ser melhorados
1. O arquivo `MainActivity.kt` ainda concentra telas e componentes demais; separar cada tela e componente por responsabilidade.
2. A paleta está duplicada e divergente entre recursos XML, tela inicial, escultura e MainActivity. Deve existir uma única fonte de cores, tipografia, formas e espaçamentos.
3. A tela de escultura coloca o viewport e todos os controles em uma coluna rolável. Em celulares, isso reduz a área útil de trabalho e esconde ferramentas importantes durante a edição.
4. A área de modelagem precisa priorizar o objeto: viewport ocupando a maior parte da tela, barra superior contextual e ferramentas inferiores acessíveis sem rolar a página inteira.
5. A criação de projetos precisa de seções claras para modelo, fotos de referência, peças, transformações e preparação para impressão.
6. Ações importantes devem ter ícones consistentes, rótulos claros, estados selecionados/desabilitados e áreas de toque adequadas.
7. A interface precisa adaptar-se a telas pequenas, tablets e orientação horizontal sem exigir uma reformulação da lógica de edição.

## Pesquisa de projetos GitHub e decisões de aproveitamento

### SculptGL for Android
Repositório: https://github.com/freneticphonetic/SculptGL
Licença declarada: MIT.

Aproveitar como referência e, após revisão de cada arquivo, como possível fonte de pequenos componentes de interface com atribuição MIT:
- viewport 3D como superfície principal;
- barra superior compacta com desfazer/refazer e ações rápidas;
- ferramentas organizadas em painéis compactos;
- alternância clara entre esculpir e controlar câmera;
- opções visuais como wireframe, grade e sombreamento;
- mensagens de estado curtas e feedback visual.

Não importar seu motor de escultura nem substituir o controlador, histórico ou renderizador atuais do Impressiona 3D. Qualquer código copiado/adaptado deverá manter o aviso de copyright e a licença MIT no arquivo de terceiros.

### CanvaX
Repositório: https://github.com/CoddeM/CanvaX

Foi encontrada uma organização útil de editor em componentes: barra superior, trilho de ferramentas, painéis contextuais, camadas, folha de exportação e design system. O repositório consultado não apresentou licença declarada na API do GitHub. Portanto, usar somente como referência de arquitetura e experiência; não copiar código, ícones, imagens ou outros ativos.

### MobileCAD
Repositório: https://github.com/LucasCoraca/mobilecad
Licença: GPL-3.0.

Referência de experiência CAD em tela tátil:
- painéis de ferramentas agrupados por categoria;
- busca de comandos;
- painéis de propriedades e tarefas;
- teclado numérico contextual para dimensões;
- comandos organizados por operação.

Não copiar código ou ativos GPL-3.0 para o aplicativo sem uma decisão formal sobre licenciamento e distribuição.

### TouchSolveCAD
Repositório: https://github.com/Foadsf/TouchSolveCAD
Licença: GPL-3.0.

Referência conceitual para CAD touch-first, restrições paramétricas e organização de comandos. Não incorporar código GPL-3.0 ao aplicativo.

### SceneView
Repositório: https://github.com/sceneview/sceneview
Licença: Apache-2.0.

É um SDK de renderização 3D/AR com integração Jetpack Compose, não um kit de interface pronto. Pode ser avaliado futuramente para visualização de arquivos e AR. Não adicionar agora: o projeto já possui renderizador OpenGL ES e o SDK tem requisitos de toolchain mais recentes. A adoção exigiria comparação de desempenho, tamanho do APK, compatibilidade e migração controlada.

## Direção visual consolidada

Manter a identidade já escolhida:
- fundo profundo: `#101722`;
- superfície/cartão: `#1C2938`;
- ciano de ação: `#36D6E8`;
- laranja para avisos e destaques secundários: `#FFA34D`;
- texto principal: `#F5F5FA`;
- texto secundário: `#A7ADBD`.

Consolidar esses valores em um design system Kotlin compartilhado e alinhar os recursos XML do Android. Evitar novos tons quase iguais espalhados pelos arquivos.

## Organização de interface proposta

### 1. Início
- cabeçalho de marca e acesso às configurações;
- ação principal “Novo projeto”;
- continuar projeto recente;
- atalhos para modelagem, escultura, fotos/IA, biblioteca e impressão;
- lista de criações recentes com miniatura, nome e data;
- estados vazios com explicação e ação direta.

### 2. Estúdio de modelagem
- viewport 3D em primeiro plano, ocupando o espaço disponível;
- barra superior com voltar, nome do projeto, desfazer, refazer e salvar;
- ferramentas inferiores por categoria: criar, selecionar, transformar, esculpir, operações e medir;
- painel inferior contextual para propriedades e parâmetros;
- painel de peças/cena recolhível;
- dimensões sempre identificadas em milímetros;
- feedback visual de seleção e transformação;
- nenhuma ferramenta importante escondida numa rolagem longa.

### 3. Escultura
- viewport expandido;
- barra superior com voltar, desfazer/refazer e salvar;
- seletor de pincéis em trilho horizontal;
- controles de raio, intensidade e suavidade em painel inferior expansível;
- alternância explícita entre esculpir e girar;
- histórico preservado, com indicação de operações disponíveis;
- gestos complementares sem substituir botões visíveis.

### 4. Criação e propriedades
- separar informações do projeto, referências fotográficas, lista de peças, transformação e impressão;
- manter busca, seleção e edição de peças;
- usar campos numéricos e passos finos para X/Y/Z e rotação;
- mostrar alertas e limites sem bloquear edição válida.

### 5. Consistência e acessibilidade
- alvos de toque de pelo menos 48 dp;
- ícones com descrições acessíveis e rótulos nas ações menos óbvias;
- contraste adequado e suporte a tamanho de fonte do Android;
- estados de carregamento, sucesso, erro e vazio;
- botões de salvar/exportar com posição previsível;
- navegação de retorno consistente com botão e gesto do Android.

## Plano de implementação

1. Criar design system compartilhado: cores, tipografia, formas, espaçamento e componentes comuns.
2. Extrair as telas restantes de MainActivity para arquivos próprios, preservando contratos e estado.
3. Modernizar a tela inicial e adicionar projetos recentes com os dados já persistidos.
4. Reorganizar a escultura para viewport prioritário e painel de ferramentas compacto.
5. Reorganizar a tela de criação/modelagem em painéis contextuais e seções claras.
6. Criar componentes reutilizáveis para barra superior, botões de ícone, cartões, campos dimensionais, folhas inferiores e estados vazios.
7. Adicionar testes de navegação/estado e validar build, acessibilidade e comportamento em aparelho real.

## Regras de integração

- Não remover funcionalidades existentes para simplificar a interface.
- Não trocar o renderizador ou o modelo de dados como parte de uma mudança puramente visual.
- Não copiar código de repositórios sem licença clara.
- Registrar avisos e licenças de qualquer trecho de terceiros efetivamente incorporado.
- Cada etapa deve compilar e preservar projetos salvos.
