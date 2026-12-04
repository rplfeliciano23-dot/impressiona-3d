# Arquitetura técnica

## Visão de alto nível

O Impressiona 3D é um aplicativo Android nativo. A interface é construída com Jetpack Compose; a visualização de geometria usa OpenGL ES; os dados e operações de domínio são organizados em pacotes Kotlin.

```text
Android / Jetpack Compose
        |
        v
Telas e fluxo de navegação (ui + Activity)
        |
        +------ Editor e operações (editor)
        |              |
        |              v
        |        Modelos e malhas (models)
        |
        +------ Persistência local (data)
        |
        +------ Importação/exportação (importacao / export)
        |
        +------ Captura de referências (camera)
        |
        v
Visualização 3D (rendering / OpenGL ES)
```

O diagrama é conceitual. A implementação real deve ser confirmada nos arquivos e pacotes presentes no branch em uso.

## Tecnologias identificadas

| Tecnologia | Uso |
|---|---|
| Kotlin 2.0.21 | Linguagem principal |
| Android Gradle Plugin 8.7.3 | Build Android |
| Jetpack Compose | Interface declarativa |
| Material 3 | Componentes visuais |
| OpenGL ES 2.0 API | Renderização via GLES20 |
| AndroidX SplashScreen | Tela de abertura |
| AndroidX Activity | Activity Compose e navegação |
| Android Keystore + AES/GCM | Proteção local da chave de API da IA |
| CameraX | Fluxo de câmera |
| ARCore | Dependência para recursos de realidade aumentada opcionais |
| ML Kit Subject Segmentation | Dependência de segmentação de assunto |
| CMake 3.22.1 / C++17 | Configuração nativa |

## Configuração Android observada

- Namespace e application ID: `com.rplfeliciano.impressiona3d`
- `compileSdk = 35`
- `targetSdk = 35`
- `minSdk = 26`
- Java e Kotlin JVM target: 17
- ABIs declaradas: `arm64-v8a`, `armeabi-v7a`, `x86_64`
- Build nativo CMake configurado em `app/src/main/cpp/CMakeLists.txt`

## Responsabilidades por pacote

### `ui/`
Telas, componentes Compose, diálogos e interação com o usuário. Deve delegar regras de geometria e persistência para componentes próprios.

### `models/`
Entidades e estruturas de domínio, malhas, conversores geométricos, geradores e validadores. Deve evitar dependência de componentes visuais.

### `editor/`
Operações de edição e escultura, histórico, assistência de impressão e processamento ligado ao fluxo do editor.

### `data/`
Persistência local, serialização de projetos e armazenamento protegido de configuração sensível.

### `rendering/`
Visualização 3D, buffers, câmera virtual e comunicação com OpenGL ES.

### `importacao/`
Leitura, validação e conversão de arquivos externos para estruturas internas.

### `camera/`
Captura guiada e gestão do fluxo de imagens capturadas.

## Fluxo de dados recomendado

1. A interface solicita uma ação.
2. O editor valida a ação e opera sobre o modelo de domínio.
3. A geometria resultante é validada.
4. O estado do projeto é atualizado preservando a identidade da peça.
5. A camada de dados persiste o projeto.
6. A visualização recebe a geometria atualizada.

A UI não deve se tornar a única fonte de verdade da geometria.

## Persistência e segurança

O projeto usa armazenamento local para projetos e preferências. A configuração de IA possui um cofre dedicado que utiliza Android Keystore e AES/GCM para proteger a chave de API armazenada. Endpoint e nome do modelo são preferências, não segredos.

Não assumir sincronização em nuvem: ela não faz parte do estado confirmado descrito nesta documentação.

## Diretrizes de evolução

- Extrair responsabilidades de Activitys extensas gradualmente.
- Manter modelos de domínio independentes de Compose e OpenGL.
- Centralizar validação de malhas e conversão de unidades.
- Definir formatos de persistência versionados antes de mudanças incompatíveis.
- Evitar operações pesadas na thread principal.
- Manter interfaces claras entre editor, renderizador e armazenamento.
