# Ficha técnica persistente do projeto

A especificação aprovada na entrevista agora acompanha o objeto 3D como metadado do projeto.

## Dados preservados
- Descrição original do usuário.
- Quantidade e respostas de cada pergunta, incluindo dimensões, fixação, carga, material, impressora e estilo.
- Campos complementares criados pelo provedor de IA.
- Compatibilidade retroativa: projetos antigos sem o campo `especificacao` são carregados com mapa vazio.

## Ciclo
1. O usuário responde e confirma a ficha.
2. O motor cria o rascunho geométrico e anexa a descrição e as respostas.
3. O repositório local grava a ficha em JSON junto às peças.
4. Ao reabrir o projeto, os metadados são recuperados para futuras edições, refinamentos e preparação de impressão.

A ficha preservada não significa que todos os requisitos já foram convertidos em geometria. Ela mantém o contexto original para que os próximos módulos possam fazer essa tradução sem perder decisões do usuário.
