# Servidor opcional de reconstrução do Impressiona 3D

Servidor auto-hospedável para receber pacotes de captura e executar COLMAP 4.2.1. O aplicativo Android continua sendo o centro do fluxo e deve funcionar offline; este servidor é opcional e só recebe fotografias após consentimento explícito no aplicativo.

## Modo padrão: CPU e reconstrução esparsa

Requisitos: Docker Engine e Docker Compose v2.

Na raiz do repositório:

```bash
docker compose -f server/compose.yaml build
docker compose -f server/compose.yaml up -d
docker compose -f server/compose.yaml ps
```

A API fica vinculada somente a `127.0.0.1:8000`. Para alterar a porta local:

```bash
IMPRESSIONA_API_PORT=8010 docker compose -f server/compose.yaml up -d
```

Verificação local:

```bash
curl http://127.0.0.1:8000/health
```

O serviço `worker` processa tarefas esparsas em CPU. Os limites padrão são 4 CPUs e 8 GiB de RAM para o worker, e 1 CPU/1 GiB para a API. Ajuste `IMPRESSIONA_WORKER_CPUS` e `IMPRESSIONA_WORKER_MEMORY` conforme o computador. Não há publicação de imagem, túnel, domínio ou porta pública nesta fase.

## Modo denso: CUDA opcional

O modo denso exige:
- GPU NVIDIA compatível;
- driver NVIDIA no host;
- NVIDIA Container Toolkit configurado para Docker;
- construção do COLMAP com CUDA habilitado.

Primeiro pare o worker CPU para evitar que ele reivindique tarefas destinadas ao worker denso:

```bash
docker compose -f server/compose.yaml stop worker
docker compose -f server/compose.yaml --profile cuda build worker-cuda
docker compose -f server/compose.yaml --profile cuda up -d api worker-cuda
```

O serviço CUDA define `IMPRESSIONA_COLMAP_CUDA=1` somente no container construído com `CUDA_ENABLED=ON`. A presença de uma GPU no host, sozinha, não habilita o modo denso. Se a inicialização do CUDA falhar, volte ao worker CPU.

Para retornar ao modo CPU:

```bash
docker compose -f server/compose.yaml --profile cuda stop worker-cuda
docker compose -f server/compose.yaml up -d worker
```

## Limites e privacidade

- Máximo de 60 fotos, mínimo de 3.
- Pacote máximo de 512 MiB, blocos de 8 MiB.
- ZIP e manifesto são verificados antes do processamento, incluindo caminhos, links simbólicos, hashes e assinaturas JPEG/PNG/WebP.
- Cada tarefa tem token aleatório próprio; o banco armazena somente o hash do token.
- Diretórios e resultados são isolados por tarefa.
- Cancelamento é observado pelo worker através do SQLite.
- Tarefas concluídas, falhas ou canceladas são removidas após 24 horas; a exclusão manual também está disponível pela API.
- Os dados persistem no volume Docker `impressiona-data`. Faça backup apenas se desejar conservar capturas e resultados.
- Não exponha a API diretamente à internet. HTTPS, autenticação de usuário e operação multiusuário ainda não fazem parte deste protótipo.

## O que o resultado significa

COLMAP gera uma nuvem de pontos esparsa ou densa e metadados de câmeras/reconstrução. O arquivo PLY **não é uma malha imprimível**: não garante superfície fechada, espessura, manifold ou ausência de buracos. A geração/reparação de malha e a exportação STL/3MF pertencem à etapa posterior.

## Desenvolvimento e testes

```bash
cd server
python -m venv .venv
. .venv/bin/activate
pip install -e ".[test]"
python -m pytest tests -q
```

## Versão e licenças

A construção fixa COLMAP em `4.2.1`, obtido do repositório oficial. COLMAP usa licença BSD de três cláusulas; suas dependências de compilação e runtime têm licenças próprias. Antes de redistribuir a imagem ou o aplicativo, gere e revise um inventário SBOM/licenças para todos os pacotes do sistema e bibliotecas Python. Este protótipo não redistribui a imagem pronta.
