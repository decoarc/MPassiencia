# Ranking pessoal: pontuação final (design)

Status: em definição. As decisões marcadas como **decidido** foram tomadas com o autor em
2026-12-13. As marcadas como **provisório** são sugestões que ainda precisam de confirmação ou
de dados reais.

## 1. Objetivo

Dar a cada partida vencida uma nota única, a pontuação final R, que junta os pontos, as
jogadas e o tempo. O ranking pessoal lista as melhores notas do próprio jogador. Esse ranking
é o primeiro passo antes do ranking global da semana (ver `BACKLOG.md`).

## 2. Fórmula

```
R = 1000 · [ w_p · (P / P_ref) + w_j · (J_ref / J) + w_t · (T_ref / T) ]
```

| Variável | Significado |
|---|---|
| R | Pontuação final da partida (a nota do ranking) |
| P | Pontos da partida (seção 6.4 da spec base) |
| J | Número de jogadas, contando cada desfazer como uma jogada (seção 3) |
| T | Tempo da partida em segundos (seção 6.5 da spec base) |
| P_ref, J_ref, T_ref | Valores de referência |
| w_p, w_j, w_t | Peso de cada termo |

Se w_p + w_j + w_t = 1, uma partida jogada exatamente na referência vale R = 1000.

## 3. Regras decididas

- **Decidido: só as partidas vencidas entram no ranking.** Partidas abandonadas ou travadas
  não recebem R.
- **Decidido: cada desfazer conta como uma jogada.** Isso muda a regra da seção 6.4 da spec
  base ("Desfazer não soma movimento"). Agora o contador de jogadas também soma 1 a cada
  desfazer, e o desfazer continua devolvendo os pontos da jogada desfeita.
- **Decidido: uma partida reiniciada não entra no ranking.** Se o jogador usar "Reiniciar
  este jogo", essa partida pode ser jogada até o fim, mas a vitória não recebe R. A marca de
  "reiniciada" precisa ficar no salvamento, para sobreviver quando o app é fechado e
  reaberto.

## 4. Pontos em aberto

- **O peso de P (provisório: w_p = 0,2, w_j = 0,4, w_t = 0,4).** Como só as vitórias contam,
  P quase não varia: toda vitória leva as 156 cartas à fundação (+1560) e vira as 78 cartas
  escondidas das colunas (+390). O que muda é só o que vem do descarte para as colunas (até
  +325) e as devoluções da fundação (−15 cada), então P fica entre uns 1950 e uns 2275. Esse
  termo pesa pouco na prática. Opções: manter com peso baixo, ou tirar e deixar só as jogadas
  e o tempo.
- **As referências por modo (provisório).** Vira 1 e vira 3 têm números de jogadas e tempos
  bem diferentes, então cada modo precisa de J_ref e T_ref próprios, ou de um ranking
  separado. Os valores saem das partidas vencidas no teste interno, e não de um chute.
- **Um teto para os termos de razão (provisório).** J_ref/J e T_ref/T crescem sem limite e
  premiam muito o lado rápido. Proposta: limitar cada razão a 2, por exemplo
  `min(T_ref / T, 2)`.
- **Escolher de novo o mesmo número.** Pelo "Novo Jogo", o jogador pode digitar de novo o
  número de uma partida que já conhece, e isso funciona como um reinício. Falta decidir se o
  ranking aceita isso, por exemplo só a primeira vitória de cada número e modo.
- **As dicas.** Hoje são livres e não afetam R. Isso se liga à ideia de dicas como
  microtransação (`BACKLOG.md`).
- **A tela.** Onde o ranking aparece (menu inicial, tela de vitória), quantas partidas ele
  guarda e o que mostra em cada linha.
