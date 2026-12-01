# Estratégia de integração de projetos open source

Este documento registra a seleção técnica para acelerar o Impressiona 3D sem substituir sua interface Android, seus modelos de dados, o armazenamento de projetos ou os recursos que já funcionam.

## Princípios obrigatórios

1. Integrar motores como componentes internos atrás de adaptadores Kotlin, nunca acoplar a interface diretamente a APIs de terceiros.
2. Fixar versões/commits; não usar dependências flutuantes como `latest.release` em builds de produção.
3. Antes de incorporar código ou binários, revisar licença do repositório, licenças de subdependências, modelos e arquivos de dados.
4. Medir tamanho do APK, memória, tempo de processamento e compatibilidade com arm64-v8a e armeabi-v7a quando aplicável.
5. Manter o motor atual como fallback até a nova implementação passar pelos testes de regressão.
6. Toda operação geométrica deve informar se foi executada pelo motor real ou se é apenas uma aproximação. Não apresentar concatenação de triângulos como união booleana.
7. Nunca incluir chaves de API, credenciais ou segredos dentro do APK ou do Git.

## Decisões por componente

| Área | Projeto candidato | Licença/risco | Decisão |
|---|---|---|---|
| Booleanas e sólidos | [Manifold](https://github.com/elalish/manifold) | Apache-2.0. O binding Java é externo e sua manutenção/compatibilidade Android precisa ser validada. | **Primeiro motor a prototipar via C++/NDK e JNI**, com build isolado e testes de sólidos. Não adicionar binding Java externo sem auditoria. |
| Importação de formatos | [Assimp](https://github.com/assimp/assimp) | BSD-3-Clause. Integração nativa e tamanho do binário precisam ser medidos. | Segunda etapa nativa; começar com formatos prioritários e habilitar somente importadores necessários. |
| Segmentação de fotos | [MediaPipe Tasks Vision](https://developers.google.com/edge/mediapipe/solutions/vision/image_segmenter) | SDK Android oficial; cada modelo possui origem/licença própria. A documentação atual exige minSdk 28. | Candidato aprovado tecnicamente, mas adiar a inclusão direta enquanto o app mantiver minSdk 26. Avaliar modelo TFLite compatível com API 26 ou decidir conscientemente elevar minSdk. |
| Fotogrametria | [COLMAP](https://github.com/colmap/colmap) | BSD-3-Clause; pesado para execução integral no telefone. | Pesquisa de viabilidade; não integrar no APK nesta fase. Avaliar pipeline opcional no dispositivo ou processamento remoto consentido. |
| Profundidade monocular | [MiDaS](https://github.com/isl-org/MiDaS) | Licença e licença do checkpoint/modelo precisam ser verificadas separadamente; projeto original não é a primeira opção para dependência nova. | Não adicionar ainda. Fazer avaliação comparativa de modelos móveis mantidos e seus pesos. |
| Fatiamento | [OrcaSlicer](https://github.com/OrcaSlicer/OrcaSlicer) / [MobileSlicer](https://github.com/MobileSlicerApp/MobileSlicer) | AGPL-3.0; MobileSlicer contém código nativo derivado e avisos de terceiros. Implicações de distribuição devem ser avaliadas. | Não copiar código nem binários para o app proprietário sem decisão formal de licenciamento. Manter como referência técnica e avaliar integração por processo separado. |
| Escultura | [SculptGL](https://github.com/stephomi/sculptgl) | MIT no projeto original. Não é um módulo Android/Kotlin pronto; reutilização exige adaptação de algoritmos e testes de UX/toque. | Usar como referência de algoritmos e comportamento, não incorporar aplicação inteira. Preservar o editor e o histórico próprios. |
| Modelagem paramétrica | [JSCAD](https://github.com/jscad/OpenJSCAD.org) | Licença MIT no projeto principal; verificar pacotes individuais. | Candidato futuro para um motor paramétrico isolado; avaliar runtime JavaScript, consumo e exportação antes de incluir. |
| Reparação avançada | [MeshLib](https://github.com/MeshInspector/MeshLib) | Condições gratuitas não comerciais/educacionais; licença comercial separada. | Não usar na distribuição comercial sem licença adequada. Preferir alternativas permissivas ou desenvolver adaptador para motor compatível. |

## Plano de execução

### Fase 0 - proteção da base (concluída)
- Confirmar build e testes do estado atual.
- Preservar os modelos `Malha3D` e `DadosMalha3D` como formato interno.
- Documentar limites atuais: a combinação existente concatena malhas e não executa CSG.

### Fase 1 - Manifold isolado (próxima)
- Criar módulo nativo independente com CMake e NDK, sem alterar a interface.
- Fixar o Manifold em uma versão/commit revisado.
- Criar ponte JNI pequena que recebe vértices/índices, valida o sólido, executa união/diferença/interseção e devolve uma malha.
- Converter unidades e validar índices, finitude, orientação e resultado manifold na fronteira Kotlin/JNI.
- Manter a função desativada por padrão até o CI compilar e os testes unitários/instrumentados passarem.
- Testar cubo+cubo sobreposto, cubos separados, subtração de cilindro, interseção, coplanares, entradas abertas e malhas inválidas.

### Fase 2 - importação
- Adicionar Assimp como biblioteca nativa opcional.
- Começar com OBJ, PLY, glTF/GLB e STL; avaliar 3MF/STEP separadamente.
- Converter todos os formatos para o modelo interno, sem alterar o projeto persistido sem migração versionada.
- Testar escala/unidades, materiais, arquivos grandes e arquivos malformados.

### Fase 3 - imagem e IA local
- Selecionar segmentador e pesos com licença explícita.
- Não elevar minSdk silenciosamente. MediaPipe Tasks oficial atualmente requer API 28; o app está em API 26.
- Fazer remoção de fundo como etapa opcional, sem sobrescrever a imagem original.
- Só depois adicionar estimativa de profundidade, indicando claramente que uma única foto produz aproximação 2.5D.

### Fase 4 - preparação para impressão
- Fazer estudo de integração de slicer considerando AGPL-3.0, tamanho nativo, perfis de impressora e atualização de perfis.
- Não prometer tempo/material/suportes exatos até comparar com resultados de um slicer real.
- Manter o assistente atual como estimativa preliminar.

### Fase 5 - fotogrametria
- Avaliar COLMAP e alternativas móveis com conjunto de fotos reais.
- Exigir múltiplas vistas sobrepostas, instruções de captura, processamento cancelável e medição de memória/temperatura.
- Não bloquear edição ou exportação enquanto o processamento acontece.

## Critérios de aceite para qualquer integração

- CI compila APK e executa testes.
- Testes automatizados cobrem entradas válidas, inválidas, limites e regressões.
- Falhas nativas não encerram o app; são convertidas em erro recuperável.
- O projeto salvo continua abrindo em versões anteriores ou recebe migração explícita.
- APK e AAB são medidos; não adicionar binários de ABI não suportadas.
- Créditos, licença e avisos de terceiros são incluídos quando exigidos.

## Estado

Nenhum código de terceiros ou binário externo foi copiado para o aplicativo nesta fase de planejamento técnico. A próxima implementação real é o protótipo Manifold via NDK/JNI, condicionado à confirmação do build nativo no CI. Isso evita adicionar uma dependência Java que o próprio ecossistema Manifold identifica como externa e cuja compatibilidade Android ainda não foi comprovada.
