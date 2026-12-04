# ADR-003: Separação por responsabilidade

- **Estado:** aceita
- **Data:** 2026-12-04

## Contexto

O aplicativo reúne interface, geometria, edição, armazenamento, importação e renderização. Concentrar essas responsabilidades em uma única Activity aumenta acoplamento e risco de regressões.

## Decisão

Manter responsabilidades distribuídas por pacotes de domínio, UI, editor, dados, importação, câmera e renderização. A migração deve ocorrer gradualmente, sem reescritas desnecessárias.

## Consequências

- Novas regras de negócio devem preferir classes dedicadas.
- A Activity deve coordenar fluxos, não concentrar todo o domínio.
- Interfaces entre pacotes devem ser simples e testáveis.
- Mudanças de arquitetura devem preservar dados e APIs internas.
