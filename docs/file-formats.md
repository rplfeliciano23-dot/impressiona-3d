# Formatos de arquivo e interoperabilidade

## Formatos documentados

| Formato | Importação | Exportação | Observações |
|---|---|---|---|
| STL | Sim | Sim | ASCII e binário na importação; coordenadas interpretadas como milímetros |
| OBJ | Sim | Sim | Faces poligonais trianguladas na importação |
| 3MF | Parcial | Não confirmado | Importação de malha triangular direta em objeto único, sem transformações |

## Limites iniciais de importação

O importador descrito no README aplica:
- tamanho máximo de arquivo: 50 MB;
- máximo de vértices: 150.000;
- máximo de triângulos: 50.000.

Esses limites são proteções de recursos e devem ser mantidos ou alterados com testes em dispositivos Android reais.

## STL

O importador aceita STL ASCII e binário. Como STL não padroniza unidade física, o aplicativo interpreta as coordenadas como milímetros. A exportação deve preservar escala e geometria esperadas.

## OBJ

O importador lê vértices e faces, incluindo índices negativos, e triangula polígonos em leque. As coordenadas são interpretadas como milímetros.

Materiais, cores, texturas e hierarquia de objetos OBJ não são preservados no fluxo descrito atualmente.

## 3MF

O fluxo inicial lê pacote ZIP com malha triangular direta em um único objeto e sem transformação. As unidades declaradas são convertidas para milímetros.

Montagens, componentes, transformações e estruturas mais complexas ainda não são aceitos e devem ser recusados com mensagem clara, em vez de importados silenciosamente de forma incorreta.

## Validação antes de importar

- conferir tamanho e estrutura do arquivo;
- validar contagem de vértices e faces;
- rejeitar índices inválidos;
- detectar dados não finitos;
- evitar alocações descontroladas;
- converter unidades de forma explícita;
- gerar mensagem compreensível em caso de falha.

## Exportação

Exportar uma montagem não deve perder a escala, a posição relativa das peças ou a geometria personalizada. Sempre que possível, testar ciclo exportar/importar e comparar limites, contagens e dimensões.

## Compatibilidade

A aceitação de um arquivo não garante que ele esteja pronto para impressão. Importação, reparo de malha, validação geométrica e fatiamento são etapas distintas.
