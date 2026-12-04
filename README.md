# Impressiona 3D

Aplicativo Android de modelagem, escultura e preparação de modelos para impressão 3D.

> Projeto em desenvolvimento. O APK gerado pelo GitHub Actions é uma compilação de validação, não uma declaração de que todos os recursos planejados estejam concluídos.

## Objetivo

Reunir em um único aplicativo ferramentas para criar peças técnicas paramétricas, montar projetos com várias peças, esculpir formas orgânicas, visualizar modelos em 3D e exportar arquivos STL.

## Recursos implementados

- Aplicativo Android nativo com Kotlin e Jetpack Compose.
- Visualização 3D com OpenGL ES e interação por toque.
- Criação de peças primitivas e componentes com dimensões em milímetros.
- Projetos com múltiplas peças, seleção, busca, duplicação, posicionamento e rotação.
- Alinhamento geométrico entre peças usando dimensões nominais.
- Ferramentas de escultura com histórico de desfazer/refazer.
- Salvamento local de projetos.
- Exportação STL e OBJ da montagem completa.
- Importação inicial de malhas STL (ASCII e binário), OBJ com triangulação de faces poligonais e 3MF com malha triangular direta; arquivos são validados e convertidos em peça editável por escala/posição no projeto.
- Diagnóstico estrutural e topológico básico de malhas: índices, triângulos degenerados, arestas abertas, arestas não manifold e orientação inconsistente.
- Testes unitários para validação de malhas e análise dimensional/rotação.
- Importação de múltiplas fotos de referência por projeto, com miniaturas, remoção individual e persistência das permissões de leitura.
- Geração local de relevo 2.5D imprimível a partir da primeira foto selecionada, com malha superior, base e laterais.
- Assistente inicial de impressão com perfis de volume padrão/grande ou dimensões personalizadas, seleção de material, bico, camada, preenchimento e objetivo da peça. Analisa a caixa delimitadora considerando a rotação nominal das peças, apresenta recomendações preliminares e salva as preferências localmente.\n- Núcleo de calculadora de custos: estima custo de filamento com desperdício, consumo elétrico e custo total a partir dos dados reais informados pelo usuário/fatiador (gramas, duração, potência média, preço do rolo e tarifa). Inclui testes unitários. A calculadora agora possui interface integrada ao Assistente de Impressão, cálculo em tempo real e salvamento local dos campos.
- Splash screen nativa, ícone próprio e navegação de retorno do Android.

## Foto de referência

O editor permite selecionar várias imagens do dispositivo, adicionar novas referências e remover cada uma individualmente. As referências são vinculadas ao projeto e as permissões de leitura são persistidas para que continuem disponíveis após fechar o aplicativo.

As imagens ficam vinculadas ao projeto como referências visuais. A primeira foto também pode gerar um relevo 2.5D local, em forma de placa com alturas derivadas dos tons da imagem. **Isso não reconstrói o objeto fotografado em 360 graus.** Uma única fotografia não contém informação suficiente para recuperar com precisão todos os lados de um objeto. A reconstrução futura deverá considerar múltiplas vistas ou um serviço/modelo especializado, com aviso de aproximação e revisão da malha gerada.

## Limitações conhecidas e próximas etapas

- Reconstrução volumétrica de objetos por IA a partir de várias vistas e geração por texto: requer integração com um modelo/serviço compatível e configuração de credenciais. O relevo 2.5D local não substitui esses recursos.
- Remoção de fundo das fotos: ainda não integrada.
- Assistente de impressão ainda não se conecta a perfis oficiais de fabricantes nem a um fatiador. A análise de dimensões usa caixas delimitadoras nominais e não detecta colisões complexas, suportes, ilhas, malhas abertas ou folgas reais.
- Assistente inicial de impressão com perfis de volume padrão/grande ou dimensões personalizadas, seleção de material, bico, camada, preenchimento e objetivo da peça. Analisa a caixa delimitadora considerando a rotação nominal das peças, apresenta recomendações preliminares e salva as preferências localmente.
- Estimativas de tempo e material ainda dependem de integração com um fatiador. A calculadora de custos já consegue converter os dados de gramas e duração fornecidos pelo usuário/fatiador em custo estimado, mas ainda não recebe esses dados automaticamente. O aplicativo não deve apresentar estimativas geométricas simplificadas como resultado de fatiamento.
- Diagnóstico de malha ainda não detecta todas as auto-interseções, espessuras mínimas, cavidades internas ou problemas específicos de cada fatiador; precisa de testes com modelos reais.
- Testes finais em aparelhos físicos e validação em diferentes impressoras ainda são necessários.

## Estrutura principal

- `app/src/main/java/com/rplfeliciano/impressiona3d/`: telas e fluxo principal do aplicativo.
- `editor/`: operações, assistente de impressão, processamento de fotos e histórico de edição/escultura.
- `data/`: persistência local e serialização dos projetos.
- `models/`: estruturas de dados, validação e geração de malhas/relevos.
- `rendering/`: visualização e renderização OpenGL ES.

A separação por responsabilidade será ampliada gradualmente para reduzir a concentração de código na Activity principal.

## Compilação

O projeto usa Gradle, Kotlin, Java 17 e Android SDK 35. O importador fica em `importacao/`.

Para compilar localmente:

```bash
gradle testDebugUnitTest assembleDebug
```

O workflow `.github/workflows/android.yml` executa os testes unitários, compila e publica o APK de depuração como artefato `Impressiona-3D-APK` quando o build termina com sucesso.

## Estado do projeto

O foco atual é consolidar o editor, preservar projetos, ampliar a importação de referências e preparar a arquitetura para recursos avançados de modelagem e impressão. Cada recurso deve ser considerado concluído somente após implementação, compilação e validação compatível com sua finalidade.


## Biblioteca 3D

O aplicativo inclui uma biblioteca offline com 26 modelos paramétricos iniciais para abrir e personalizar no editor, incluindo utilidades, personagens geométricos e miniaturas. A aba "Minhas modelagens" reúne projetos e esculturas salvos no aparelho. A inclusão automática de novas criações vem ativada por padrão e pode ser configurada na própria biblioteca. O catálogo inicial usa sólidos existentes no editor; não é ainda um catálogo online de STL/3MF de terceiros.


## Importação de modelos externos

Na Biblioteca 3D, a ação **Importar STL, OBJ ou 3MF** abre o seletor de arquivos do Android. O arquivo é processado fora da thread principal, convertido para uma malha personalizada, salvo como projeto pessoal e aberto na visualização 3D.

- STL: ASCII e binário; como o formato não padroniza unidade física, o aplicativo interpreta as coordenadas como milímetros.
- OBJ: vértices e faces, incluindo índices negativos e triangulação em leque de polígonos; as coordenadas também são interpretadas como milímetros.
- 3MF: pacote ZIP com malha triangular direta em um único objeto e sem transformação; as unidades declaradas são convertidas para milímetros.
- Limites iniciais: 50 MB por arquivo, 150 mil vértices e 50 mil triângulos.
- A importação não substitui reparo de malha nem validação para impressão. Montagens, componentes e transformações de 3MF ainda não são aceitos e são recusados com mensagem; materiais, cores, texturas e hierarquia de objetos OBJ também não são preservados.

## Documentação técnica

A documentação detalhada do projeto está em [docs/README.md](docs/README.md). Ela reúne visão do produto, arquitetura, instruções para agentes, desenvolvimento, modelagem e malhas, fotos e IA, preparação para impressão, formatos de arquivo, roteiro de evolução e decisões técnicas.

Antes de alterar o código com GitHub Copilot ou outro agente, consulte [docs/agents.md](docs/agents.md).
