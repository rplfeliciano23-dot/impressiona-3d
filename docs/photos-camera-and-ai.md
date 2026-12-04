# Fotos, câmera e inteligência artificial

## Fotos de referência

O projeto permite associar múltiplas fotos a um projeto, exibir miniaturas, remover referências individualmente e persistir permissões de leitura das URIs concedidas pelo Android.

As imagens são referências visuais vinculadas ao projeto. Não confundir a presença de várias fotos com uma reconstrução 3D automática já concluída.

## Captura guiada

O repositório possui código no pacote `camera/` para fluxo de captura guiada com CameraX. O uso da câmera deve:
- explicar ao usuário o objetivo da captura;
- orientar ângulos distintos;
- evitar duplicatas desnecessárias;
- respeitar limites de imagens;
- tratar cancelamento e falhas;
- preservar as URIs e permissões necessárias.

## Relevo 2.5D

O processamento local atual pode gerar um relevo 2.5D a partir da primeira foto selecionada. Esse tipo de resultado é uma superfície com variação de altura, base e laterais, útil para placas e relevos decorativos.

**Limitação fundamental:** uma única fotografia não contém informação suficiente para reconstruir fielmente a profundidade e todos os lados de um objeto. O relevo 2.5D não é um modelo volumétrico 360°.

## Reconstrução 3D avançada

A reconstrução volumétrica por IA, especialmente a partir de múltiplas vistas, deve ser tratada como etapa futura/integração dependente. Um fluxo responsável precisa:
1. validar quantidade e qualidade das imagens;
2. orientar cobertura de ângulos;
3. informar quando a geometria é estimada;
4. permitir visualizar e editar a malha;
5. executar diagnóstico estrutural;
6. exigir revisão antes da exportação para impressão.

A geração por texto também depende de um modelo/serviço compatível e não deve ser anunciada como funcional sem integração real testada.

## Configuração de IA

O projeto possui um cofre de configuração em `data/CofreConfiguracaoIA.kt`. O código identificado:
- mantém endpoint e identificador do modelo nas preferências locais;
- protege a chave de API com Android Keystore;
- usa AES/GCM para criptografar a chave antes de persistir;
- fornece endpoint padrão `https://api.openai.com/v1`.

O endpoint padrão não significa que qualquer API compatível funcionará automaticamente. Formato de requisição, autenticação, modelo e resposta precisam ser compatíveis com a implementação efetiva.

## Segurança

- Nunca inclua chaves em arquivos de configuração versionados.
- Não registre tokens ou chaves em logs.
- Informe quando fotos ou malhas forem enviadas a um serviço remoto.
- Não envie dados sem ação informada do usuário.
- Trate falhas de rede, limites de uso, respostas inválidas e indisponibilidade do serviço.
- Não assuma que uma chave gratuita existe ou que um provedor oferece uso ilimitado.

## Próximas etapas sugeridas

- documentar o contrato exato da API depois de escolher o provedor;
- separar interface de provedor e implementação de transporte;
- adicionar teste de resposta inválida e indisponibilidade;
- permitir pré-visualização antes de substituir uma malha;
- registrar origem e parâmetros da geração para permitir repetição.
