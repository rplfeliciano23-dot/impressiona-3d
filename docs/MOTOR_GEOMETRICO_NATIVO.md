# Motor geométrico nativo

## Estado

Primeiro protótipo Android do Manifold 3.5.2, compilado como biblioteca C++
estática e acessado por uma pequena ponte JNI.

A dependência está fixada na tag `v3.5.2` do repositório oficial:
https://github.com/elalish/manifold

Licença do Manifold: Apache-2.0. O código de integração deste projeto permanece
separado da biblioteca externa.

## O que o protótipo faz

A classe `MotorGeometricoNativo` carrega a biblioteca nativa somente quando
utilizada. O método `executarAutoteste()` cria dois cubos de 10 mm, desloca
um deles em 5 mm e executa:

- União;
- Diferença;
- Interseção.

Os volumes esperados são 1.500 mm³, 500 mm³ e 500 mm³, respectivamente.

## Limites atuais

- O teste ainda não está conectado à interface.
- Nenhuma malha do usuário é enviada ao Manifold nesta etapa.
- Não há ainda conversão entre `DadosMalha3D` e `MeshGL`.
- Entradas abertas, não orientáveis ou não manifold precisam ser recusadas
  ou reparadas antes da operação booleana.
- O protótipo precisa passar pelo workflow Android/NDK antes de ser considerado
  funcional no aplicativo.

## Próxima etapa

Validar o build nativo para as ABIs Android configuradas. Depois implementar
conversão de malhas, preservando unidades, orientação, índices e propriedades,
e criar testes de união/diferença/interseção com malhas reais antes de liberar
qualquer comando na interface.
