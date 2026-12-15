# Backlog

## Melhorias (depois da base pronta)

- [x] **Melhorar a estilização.** Visual "mesa de carteado" em todas as telas (2026-12-14), com o plural "Faltou 1 ponto", o Ranking sem mostrar "nenhuma vitória" antes de carregar e o número da partida escondido do jogador.
  - [ ] Conferir num aparelho a animação da nova linha entrando no ranking.

- [ ] **Modo com o celular em pé.** 13 colunas estreitas em que cada carta mostra só o canto (valor e naipe em tamanho grande), jogadas com o toque para mover. A base é só com o celular deitado.
  - Descartados: duas fileiras de colunas (a de cima invade a de baixo quando as colunas crescem) e mesa que desliza para o lado (não dá para arrastar para uma coluna fora da tela).
- [ ] Monetização e recursos novos, a decidir depois da base pronta.
- [ ] **Dicas como microtransação.** Hoje as dicas são livres e não afetam a pontuação final. A ideia é cobrar por elas mais tarde. Decidir junto se a dica também deve custar pontos no ranking.
- [ ] **Ranking global da semana (ou algo do tipo).** Vem depois do ranking pessoal, que usa a pontuação final (pontos, jogadas e tempo). Precisa de servidor e de alguma proteção contra fraude. Uma ideia: todos jogam o mesmo número de partida na semana, para que as pontuações sejam comparáveis.

## Antes da primeira publicação

- [ ] **Escolher o nome comercial** e verificar se já existe na Play Store e se há marca registrada.
- [ ] **Definir o identificador do pacote** (`applicationId`), que não muda depois de publicado. O provisório é `io.github.decarc.mpaciencia`.

## Depois que a versão Android estiver finalizada

- [ ] **Porte para iOS (Swift).** Só começa quando o app Android estiver pronto.
  - O motor do jogo (regras, estado, pontuação) fica em um módulo Kotlin puro, sem dependências de Android, para ser reaproveitado via Kotlin Multiplatform ou servir de referência para reescrever em Swift.
  - Precisa de um Mac com Xcode para compilar para iOS.
