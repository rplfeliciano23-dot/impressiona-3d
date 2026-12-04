# Visão geral do produto

## Identidade

- **Nome:** Impressiona 3D
- **Plataforma:** Android nativo
- **Pacote:** `com.rplfeliciano.impressiona3d`
- **Linguagem principal:** Kotlin
- **Interface:** Jetpack Compose
- **Renderização:** OpenGL ES
- **Público:** pessoas que projetam, personalizam ou imprimem objetos em 3D, de peças funcionais a criações artísticas.

## Problema que o aplicativo pretende resolver

O fluxo de criação para impressão 3D costuma estar dividido entre ferramentas de modelagem, escultura, conversão de imagens, validação de malhas e preparação no fatiador. O Impressiona 3D pretende aproximar essas etapas em uma experiência Android acessível.

## Proposta de valor

Um espaço móvel para:
- criar peças técnicas com dimensões;
- montar projetos com várias peças;
- editar formas e esculpir modelos orgânicos;
- usar fotos e câmera como referências;
- importar e exportar formatos 3D comuns;
- avaliar dimensões e parâmetros preliminares de impressão;
- organizar projetos e criações locais.

## Dois modos de criação complementares

### Modelagem técnica
Prioriza medidas, proporções, repetibilidade e peças funcionais. Exemplos: suportes, espaçadores, adaptadores, caixas, conectores e componentes personalizados.

### Modelagem artística
Prioriza forma, silhueta e liberdade criativa. Exemplos: personagens, miniaturas, esculturas, ornamentos e objetos decorativos.

Os dois modos devem compartilhar o mesmo núcleo de projeto e geometria sempre que possível.

## Princípios de experiência

1. **Preservação:** nenhuma ferramenta deve destruir silenciosamente a peça ou o projeto selecionado.
2. **Clareza:** diferenciar dimensões nominais, medidas calculadas e estimativas.
3. **Controle:** permitir revisar resultados automáticos antes de aceitá-los.
4. **Acessibilidade móvel:** controles adequados a toque e telas pequenas.
5. **Transparência:** explicar quando um recurso depende de internet, IA externa, serviço pago ou fatiador.
6. **Portabilidade:** favorecer formatos de intercâmbio conhecidos e projetos que possam ser recuperados.

## Fora do escopo confirmado

- Aplicativo para desktop, iOS ou PWA.
- Substituir integralmente um fatiador profissional.
- Garantir impressão perfeita em qualquer impressora sem perfil e validação específicos.
- Reconstruir fielmente um objeto 3D completo a partir de uma única foto.

## Indicadores de qualidade

- Projetos reabrem sem perda de peças, malhas ou referências.
- Ferramentas mantêm a identidade da peça selecionada.
- Exportações são válidas e reimportáveis nos limites documentados.
- A interface diferencia recursos locais, remotos e ainda não disponíveis.
- Builds e testes são reproduzíveis.
