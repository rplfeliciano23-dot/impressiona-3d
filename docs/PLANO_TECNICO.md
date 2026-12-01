# Plano técnico de consolidação | Impressiona 3D

Este documento separa o que já funciona, o que pode ser feito localmente e o que depende de componentes externos. Nenhum item é considerado concluído apenas por existir uma tela ou uma interface.

## Já disponível no aplicativo
- Editor Android nativo, visualizador OpenGL ES, peças primitivas e montagem multip peça.
- Escultura digital com histórico de desfazer/refazer.
- Referências fotográficas e geração de relevo 2.5D local.
- Diagnóstico estrutural/topológico básico.
- Exportação OBJ/STL e assistente inicial de volume/material.
- Persistência local, splash, ícone e navegação de retorno.

## Melhorias locais implementadas nesta rodada
- Espelhamento de malha nos eixos X/Y/Z com inversão da ordem das faces para preservar a orientação.
- Combinação de duas malhas em um único conjunto de vértices/faces. A operação mantém as superfícies independentes; não é uma união booleana.
- Limpeza de faces inválidas, repetidas e degeneradas.
- Testes unitários das novas operações.

## Recursos que exigem engenharia adicional
1. Operações booleanas reais (união, diferença e interseção): exigem algoritmo robusto de CSG, tratamento de coplanares, tolerâncias, auto-interseções e malhas não manifold. Concatenar triângulos não equivale a uma união booleana.
2. Extrusão e edição de regiões: exigem seleção consistente de faces/arestas, geração de paredes laterais, fechamento e atualização das normais.
3. Reparação avançada: auto-interseções, espessura mínima, cavidades, buracos, não manifold e orientação global precisam de algoritmo dedicado e corpus de modelos para teste.
4. Reconstrução 3D por fotos: fotogrametria requer múltiplas imagens sobrepostas, calibração/estimativa de câmera e processamento pesado. Uma foto gera apenas relevo/aproximação 2.5D.
5. Remoção de fundo: pode ser local com modelo ML embarcado, mas exige escolher e incluir um modelo compatível, avaliar tamanho/latência e validar licenças.
6. Geração/edição por IA: requer provedor ou modelo local especializado, contrato de API, credenciais, limites, tratamento de falhas e política de privacidade. Chaves secretas não devem ser incluídas no APK nem no Git.
7. Fatiamento e estimativas confiáveis: requer integrar um slicer compatível ou interpretar seus resultados. Tempo, consumo, suportes e colisões não devem ser inventados pelo app.
8. Perfis oficiais: exigem dados verificados por modelo de impressora, firmware, bico, material e fabricante.

## Validação e lançamento
- Rodar testes e compilação em CI após cada lote integrado.
- Instalar o APK em aparelho Android real e validar toque, gestos, rotação, importação de fotos, persistência e exportação.
- Testar STL/OBJ em pelo menos um fatiador real e comparar dimensões/unidades.
- Fazer revisão de acessibilidade, tamanhos de toque, rolagem e desempenho em modelos grandes.
- Preparar assinatura de release fora do repositório, política de privacidade, ficha da Play Store e testes de distribuição.
