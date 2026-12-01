# IA generativa na especificação do Impressiona 3D

## O que foi acrescentado
- Cliente Android para endpoints compatíveis com OpenAI Chat Completions.
- Configuração de URL base, identificador do modelo e chave de API pelo menu Configurações.
- Chave criptografada com AES/GCM e protegida por chave do Android Keystore; não é persistida em texto puro.
- Perguntas geradas a partir da descrição, perguntas-base e respostas já fornecidas.
- Até duas rodadas de perguntas complementares para aprofundar pontos ainda ambíguos.
- Validação de IDs, tamanho de títulos/ajudas, limite de opções e descarte de perguntas repetidas.
- Fallback para o motor local quando não há provedor configurado ou a chamada falha.

## Configuração pelo aplicativo
1. Abra Configurações.
2. Na seção Inteligência Artificial, informe a URL base HTTPS do provedor.
3. Informe o nome exato do modelo e a chave de API fornecidos pelo serviço.
4. Salve a configuração.
5. Inicie a modelagem por descrição. A IA poderá formular perguntas adicionais durante a entrevista.

O endpoint padrão sugerido é `https://api.openai.com/v1`, mas o usuário escolhe o provedor e o modelo. A integração espera uma rota `/chat/completions` ou uma URL que já termine nesse caminho.

## Custos e privacidade
- Não existe chave embutida no aplicativo.
- A chamada é feita diretamente do Android ao provedor escolhido.
- O usuário precisa fornecer credencial própria; cobranças, cotas e disponibilidade dependem do fornecedor.
- Descrição e respostas da entrevista são enviadas ao endpoint configurado.
- Sem credencial, o modo local continua funcionando sem chamadas externas.

## Limites
- O provedor precisa aceitar o formato OpenAI Chat Completions e retornar JSON no campo `choices[0].message.content`.
- Esta integração gera perguntas, não geometria CAD validada.
- Saídas do modelo são tratadas como texto/opções não confiáveis e nunca executadas como código.
- Medidas, encaixes, carga, segurança, tolerâncias e imprimibilidade ainda exigem validação independente.
