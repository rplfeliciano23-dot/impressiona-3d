# Documentação do Impressiona 3D

Bem-vindo ao manual do **Impressiona 3D**, aplicativo Android nativo para criação, edição, escultura, organização e preparação de modelos destinados à impressão 3D.

Esta pasta é a referência de documentação do projeto. Ela deve evoluir junto com o código e distinguir claramente funcionalidades implementadas, limitações conhecidas e ideias futuras.

## Índice

| Documento | Conteúdo |
|---|---|
| [Visão geral do produto](product-overview.md) | Propósito, público, escopo e princípios do produto |
| [Arquitetura técnica](architecture.md) | Camadas, módulos, tecnologias e responsabilidades |
| [Funcionalidades e estado](features-status.md) | O que está implementado, parcial ou planejado |
| [Guia de agentes](agents.md) | Regras obrigatórias para Copilot, agentes e colaboradores |
| [Desenvolvimento e compilação](development.md) | Ambiente, build, testes e fluxo de contribuição |
| [Modelagem e malhas 3D](modeling-and-meshes.md) | Peças, geometria, escultura, validação e persistência |
| [Fotos, câmera e IA](photos-camera-and-ai.md) | Referências visuais, captura, processamento e integração de IA |
| [Preparação para impressão](print-preparation.md) | Dimensões, materiais, perfis, validação e custos |
| [Formatos e importação/exportação](file-formats.md) | STL, OBJ, 3MF e limites atuais |
| [Plano de evolução](roadmap.md) | Prioridades, critérios de conclusão e etapas futuras |
| [Decisões técnicas](decisions/README.md) | Registro das decisões arquiteturais |

## Como usar esta documentação

1. Comece pela visão geral para entender o produto.
2. Consulte o estado das funcionalidades antes de planejar uma alteração.
3. Leia `agents.md` antes de editar código com agentes de IA.
4. Consulte a documentação específica do subsistema que será alterado.
5. Atualize os documentos afetados no mesmo conjunto de alterações do código.

## Regra de confiabilidade

A documentação não substitui a inspeção do código. Quando houver divergência, verifique a implementação atual, corrija a documentação e registre a mudança relevante. Nunca marque uma função como concluída apenas porque existe uma tela, botão, classe, protótipo ou plano para ela.

## Estado

Projeto em desenvolvimento ativo. As informações deste manual descrevem a estrutura e os recursos identificados no repositório no momento da sua elaboração. Consulte o histórico do Git e os testes para confirmar mudanças posteriores.
