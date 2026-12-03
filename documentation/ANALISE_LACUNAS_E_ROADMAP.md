# Análise de lacunas e evolução do Impressiona 3D

Data da revisão: 2026-12-01

## Direção do produto

O Impressiona 3D é um aplicativo Android de criação, edição e preparação de modelos para impressão 3D, com foco em servir diferentes marcas e modelos de impressoras. O primeiro alvo de impressão é FDM; a arquitetura deve permitir expansão posterior sem presumir compatibilidade universal automática.

## Estado confirmado no código

Já existem: editor de peças paramétricas, montagem com várias peças, escultura digital, visualização OpenGL, referências fotográficas, relevo 2.5D, importação/exportação STL/OBJ, persistência local, análise dimensional preliminar e diagnóstico topológico básico.

Limitações confirmadas: não há fatiador integrado; não há cálculo confiável de tempo/filamento vindo de toolpaths; não há perfis oficiais de fabricantes; a verificação de mesa usa caixas delimitadoras; o diagnóstico de malha não cobre todos os defeitos; remoção de fundo e reconstrução 3D multi-vista ainda precisam de validação e/ou serviço/modelo especializado.

## Lacunas priorizadas

### P0 — Segurança e confiabilidade antes de imprimir
1. **PARCIAL** Importação inicial de STL (ASCII/binário), OBJ (faces trianguladas) e 3MF (um objeto com malha direta), com limite de 50 MB, 150 mil vértices e 50 mil triângulos e validação básica; o 3MF aceita apenas um objeto com malha direta e sem transformação; faltam assemblies/transformações, reparo e validação topológica completa.
2. Análise de malha: watertight/manifold, normais, auto-interseções, triângulos degenerados, componentes desconectados, espessura mínima e volume fechado.
3. Verificação real de colisão e sobreposição entre peças, não apenas caixa delimitadora.
4. Verificação de mesa com margem de segurança, área não imprimível, brim/raft e limites Z.
5. Relatório de preparação com erros bloqueantes, avisos e itens apenas informativos.
6. Nunca afirmar que uma peça está pronta para imprimir apenas porque passou em verificações simplificadas.

### P1 — Fluxo de fatiamento e custos
1. Integração com motor de fatiamento compatível com Android ou serviço local/remoto opcional.
2. Perfis de impressora, extrusor, mesa, firmware, volume, bicos e limites de velocidade/aceleração.
3. Perfis de filamento por fabricante/lote: diâmetro, densidade, temperaturas, custo/kg e tolerâncias.
4. Pré-visualização por camada e por tipo de linha, incluindo paredes, preenchimento, suportes, brim, skirt e deslocamentos.
5. Estimativa baseada no fatiamento: tempo, gramas, metros, energia, trocas de filamento e custo.
6. Exportação G-code apenas para perfil/firmware compatível e com avisos claros.
7. A calculadora de custos criada nesta revisão recebe dados de gramas/duração fornecidos pelo usuário ou fatiador; não inventa consumo a partir da caixa delimitadora.

### P2 — Ferramentas de projeto
1. Ferramentas de corte/divisão e encaixe de partes.
2. Folgas configuráveis para encaixes, roscas e peças móveis, com padrões editáveis por material/processo.
3. Medição entre pontos, faces e eixos; régua e cotas.
4. Alinhamento por face, centro, eixo e plano; distribuição e espelhamento.
5. Operações booleanas confiáveis: união, diferença e interseção.
6. Chanfro, arredondamento, casca, espessura e furos parametrizados.
7. Histórico de versões, desfazer/refazer persistente e duplicação de projeto.
8. Modelagem manual livre e ferramentas orgânicas sem depender somente de primitivas.

### P3 — Assistência inteligente e fotografia
1. Remoção de fundo opcional, com visualização antes/depois e restauração.
2. Reconstrução aproximada por múltiplas fotos com instruções de captura, escala de referência e indicação de confiança.
3. Geração por texto/imagem somente com serviço/modelo configurado, informando limitações e custo/conectividade.
4. Assistente conversacional de edição que transforma pedidos em operações concretas, mostra prévia e permite desfazer.
5. Perguntas curtas e contextuais quando faltarem medidas, tolerâncias, uso, quantidade ou fixação.
6. Detecção de orientação sugerida, regiões de suporte e riscos de fragilidade, sempre como recomendações verificáveis.

### P4 — Experiência e operação
1. Perfis para várias impressoras e troca rápida entre elas.
2. Biblioteca de materiais, projetos-modelo e configurações favoritas.
3. Exportação de pacote do projeto com malhas, referências e configurações.
4. Salvamento automático, recuperação após falha e cópia de segurança.
5. Acessibilidade, interface adaptada a telas pequenas, mensagens de erro claras e onboarding.
6. Registro de impressão: sucesso/falha, material usado, tempo real e notas para calibrar estimativas.
7. Conexão com impressoras e monitoramento apenas quando houver protocolo/API suportado, com controles explícitos de pausa/cancelamento.

## Biblioteca de modelagens adicionada

- Criada biblioteca offline com 26 modelos paramétricos iniciais: suporte de celular, porta-canetas, caixa organizadora, vaso decorativo, base redonda, calço nivelador, organizador de cabos, pé para móvel, torre modular, bloco de fixação, pedestal decorativo e puxador.
- Os modelos abrem no editor como projetos editáveis, com peças separadas e dimensões em milímetros.
- Criada aba de biblioteca pessoal para mostrar projetos e esculturas salvos pelo usuário.
- A inclusão automática de novas criações começa ativada por padrão e pode ser ligada/desligada na própria biblioteca.
- O sinalizador de inclusão é persistido junto com cada projeto. Projetos existentes são tratados como incluídos por padrão para preservar a coleção já criada.
- O catálogo inicial é local/offline e usa sólidos paramétricos existentes no app. Ainda não é um catálogo online de arquivos STL/3MF de terceiros, nem contém miniaturas renderizadas de cada modelo.

## Implementação iniciada nesta revisão

- Criado `editor/CalculadoraCustos.kt`: cálculo de custo de filamento com desperdício, energia estimada a partir de potência média e duração, e custo total.
- Criados testes unitários cobrindo cálculo, valores inválidos e caso sem consumo elétrico informado.
- Interface da calculadora integrada ao Assistente de Impressão, com campos editáveis, cálculo em tempo real, custo de filamento/energia/total e persistência local dos valores.\n- Documentação atualizada para esclarecer que os dados ainda são inseridos manualmente ou copiados do fatiador; não há integração automática com um motor de fatiamento.\n- A execução do workflow de compilação/testes ainda precisa ser confirmada.

## Sequência recomendada de entrega

1. Integrar a calculadora de custos à tela do assistente e persistir preferências.
2. Criar perfis completos de impressora e filamento, com validação e importação/exportação.
3. Fortalecer diagnóstico de malha e testes com arquivos de referência.
4. Melhorar análise da mesa com margem, peças fora da área e colisões.
5. Implementar importação robusta e operações de corte/encaixe.
6. Avaliar tecnicamente motor de fatiamento e licença antes de incorporá-lo ao Android.
7. Só então adicionar preview de camadas, estimativas de tempo/material e G-code.
8. Avançar para IA de imagem/texto com avaliação de qualidade, privacidade e custos.

## Critérios de qualidade

- Cada recurso deve ter testes unitários ou instrumentados compatíveis.
- Nenhuma estimativa simplificada pode ser apresentada como resultado de fatiamento.
- Perfis devem ser configuráveis e não amarrados a uma única marca.
- Operações destrutivas devem permitir prévia e desfazer quando tecnicamente possível.
- Exportações devem ser reabertas/validadas por ferramentas independentes antes de serem consideradas confiáveis.

## Referências de fluxo de trabalho

- OrcaSlicer: preparo com perfis, preview por camada/tipo de linha, calibração e dados de tempo/filamento: https://www.orcaslicer.com/
- Guia do OrcaSlicer: reparo de malha, organização de objetos e revisão da prévia por camadas: https://orcaslicer.org/guide/
- Documentação do Cura: fluxo Prepare, Preview e Monitor, visualização de trajetórias, camadas e monitoramento: https://support.ultimaker.com/s/article/1667411295200
- Exportação estruturada do OrcaSlicer: resumo de tempo, peso, volume, custo, filamentos e dados por camada: https://github.com/OrcaSlicer/OrcaSlicer/wiki/import_export


## Evolução da biblioteca e importação (01/12/2026)

- Catálogo ampliado de 12 para 26 modelos paramétricos offline, incluindo robô de mesa, pinguim, foguete, castelo miniatura, cadeira miniatura, luminária, suporte para headset e organizador de ferramentas, gancho de parede, calço de dobradiça, batente de porta, guia de cabos, pé nivelador e tampa protetora.
- Adicionada ação de importação na Biblioteca 3D pelo seletor de documentos do Android.
- Criado `importacao/ImportadorModelos3D.kt`: leitura de STL ASCII/binário, OBJ com índices positivos/negativos e triangulação em leque, e 3MF ZIP com malha direta de um único objeto.
- Unidades 3MF reconhecidas são convertidas para milímetros. Arquivos passam por limites iniciais de tamanho (50 MB) e 150 mil vértices e triângulos (50 mil), além de validação de índices, coordenadas finitas e triângulos não degenerados.
- O modelo importado é convertido para uma malha personalizada, salvo como criação pessoal e aberto na visualização 3D.
- Criados testes para STL ASCII/binário, OBJ, faces poligonais, índices negativos, 3MF e rejeição de entradas inválidas.
- Limitações: montagens/componentes e transformações do 3MF são recusados nesta versão, preservação de cores/materiais/texturas, nem reparo automático. A aprovação no importador não significa que o arquivo esteja pronto para impressão.

## Próximas ações atualizadas

1. Executar e corrigir o build Android e todos os testes, incluindo os novos testes de importação.
2. Criar o gerenciador de perfis de impressoras e filamentos, conectando os limites do equipamento às recomendações.
3. Expandir a importação 3MF para assemblies e transformações; adicionar arquivos reais de referência à suíte de testes.
4. Fortalecer o diagnóstico e oferecer reparos assistidos com prévia e opção de desfazer.
5. Implementar colisão/encaixe, operações booleanas e corte de peças.
6. Avaliar e integrar um motor de fatiamento compatível com Android antes de oferecer preview por camadas, tempo, material ou G-code.
