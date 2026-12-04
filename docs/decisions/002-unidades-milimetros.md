# ADR-002: Dimensões de trabalho em milímetros

- **Estado:** aceita
- **Data:** 2026-12-04

## Contexto

O aplicativo cria e organiza peças destinadas à fabricação física. A escala precisa ser previsível entre edição, importação e exportação.

## Decisão

Usar milímetros como unidade de trabalho para dimensões físicas das peças, documentando conversões específicas de cada formato importado.

## Consequências

- Interface deve identificar dimensões em mm.
- Conversões devem ocorrer em pontos controlados.
- Renderização pode normalizar coordenadas apenas para visualização.
- Formatos sem unidade padronizada precisam de convenção explícita.
