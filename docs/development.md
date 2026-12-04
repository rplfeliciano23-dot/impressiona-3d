# Desenvolvimento e compilação

## Ambiente do projeto

Configuração identificada nos arquivos Gradle:

- JDK 17
- Android SDK 35
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21
- CMake 3.22.1
- NDK compatível com a configuração nativa do Android
- Dependências obtidas pelos repositórios Google, Maven Central e Gradle Plugin Portal

## Abrir o projeto

Abra a raiz do repositório no Android Studio ou em ambiente compatível com Gradle Android. No celular, o GitHub permite revisar e editar arquivos, mas a compilação Android requer um ambiente de build com SDK/NDK e dependências.

## Compilar e testar

Se o repositório possuir Gradle Wrapper, prefira:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

No Windows:

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

Se o wrapper não estiver presente, use uma instalação compatível do Gradle:

```bash
gradle testDebugUnitTest assembleDebug
```

A configuração do app inclui build nativo via CMake. O ambiente precisa ter os componentes Android e NDK adequados instalados.

## Artefatos

O workflow `.github/workflows/android.yml` é descrito pelo README como responsável por executar testes unitários, compilar e publicar o APK de depuração como artefato `Impressiona-3D-APK` quando o build termina com sucesso.

Um APK de depuração é um artefato de validação. Não equivale a uma versão assinada de produção nem comprova compatibilidade com toda impressora.

## Fluxo recomendado de contribuição

1. Atualize sua branch a partir da base correta.
2. Crie uma branch curta e descritiva.
3. Leia `docs/agents.md`.
4. Faça uma alteração de escopo único.
5. Adicione ou ajuste testes.
6. Rode testes e build.
7. Revise o diff e procure alterações acidentais.
8. Atualize documentação.
9. Abra pull request com resumo, testes e limitações.

## Convenção de commits sugerida

- `feat:` nova funcionalidade
- `fix:` correção
- `docs:` documentação
- `test:` testes
- `refactor:` reorganização sem mudança funcional
- `build:` configuração e automação

## Diagnóstico de falhas

Ao reportar falha de build, inclua:
- comando executado;
- versão do JDK, Gradle e SDK;
- primeira mensagem de erro relevante;
- tarefa Gradle que falhou;
- se a falha ocorre localmente ou no GitHub Actions.

Não esconda falhas com supressões genéricas. Corrija a causa ou documente claramente a limitação.
