# ADR-001: Android nativo como plataforma-alvo

- **Estado:** aceita
- **Data:** 2026-12-04

## Contexto

O projeto é desenvolvido e utilizado como aplicativo Android, com recursos de câmera, armazenamento local e visualização 3D.

## Decisão

Manter o Impressiona 3D como aplicativo Android nativo, usando Kotlin, Android Gradle Plugin e Jetpack Compose.

## Consequências

- Integração direta com APIs Android.
- Necessidade de SDK, JDK e componentes de build Android.
- Recursos específicos de outras plataformas não devem ser adicionados sem nova decisão.
- A experiência deve ser projetada prioritariamente para toque e telas móveis.
