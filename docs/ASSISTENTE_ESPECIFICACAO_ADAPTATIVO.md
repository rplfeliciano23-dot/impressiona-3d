# Assistente de especificação adaptativo

## Fluxo implementado
1. O usuário informa nome e descrição do objeto.
2. O motor local classifica a intenção por palavras-chave (suporte/ferramentas, decorativo/orgânico ou mecânico).
3. O aplicativo apresenta perguntas específicas por etapa, com progresso e possibilidade de voltar.
4. Perguntas opcionais podem ser deixadas para sugestão posterior; quantidade e dimensões externas são solicitadas como campos essenciais.
5. O usuário revisa uma ficha técnica preliminar.
6. Após confirmação explícita, é criado um rascunho paramétrico e aberto no editor 3D.

## Arquivos
- `editor/MotorEspecificacao.kt`: catálogo adaptativo de perguntas, conversão de medidas e criação do rascunho.
- `ui/TelaAssistenteEspecificacao.kt`: experiência Compose de entrevista, progresso e revisão.
- `MainActivity.kt`: encaminha o fluxo de modelagem por texto para o novo assistente.
- `MotorEspecificacaoTest.kt`: testes unitários para perguntas por intenção, conversão cm/mm e montagem do rascunho.

## Limitações explícitas desta etapa
- A seleção de perguntas é local e baseada em regras/palavras-chave. Ainda não existe integração com LLM nem geração de perguntas em linguagem natural por IA.
- A prévia 3D inicial de suportes é uma placa e apoios cilíndricos genéricos, não um CAD final de ganchos, berços ou encaixes dimensionados para cada ferramenta.
- Medidas não informadas recebem dimensões provisórias padrão no rascunho. Elas precisam ser confirmadas no editor antes da fabricação.
- Capacidade de carga, resistência, tolerâncias, fixadores e compatibilidade com a parede não são certificados por este assistente.
- A impressora e o material são coletados para orientar uma futura preparação; ainda não há verificação automática do volume de impressão nem fatiamento real.

## Validação
A suíte de testes unitários cobre o motor de perguntas e a criação do rascunho. A compilação Android e os testes completos devem ser confirmados pelo GitHub Actions desta ramificação.
