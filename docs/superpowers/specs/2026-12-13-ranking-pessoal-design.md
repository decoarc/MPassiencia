# Ranking pessoal: pontuação final (design)

Status: implementado (Plano 3, `docs/superpowers/plans/2026-12-13-plano-3-ranking-pessoal.md`).
As decisões marcadas como **decidido** foram tomadas com o autor em 2026-12-13. As marcadas
como **provisório** foram implementadas assim e podem mudar sem nova decisão. T_ref ainda é
uma estimativa (seção 3.1).

Nota da implementação: o contador de jogadas é `jogadas no estado + 2 × desfazeres`, porque
cada desfazer tira a jogada desfeita do estado; assim, virar o monte e desfazer conta 2.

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

### 2.1 Pesos e escala (decidido: R fica na faixa de 5 dígitos)

- **w_p = 10, w_j = 20, w_t = 20** (soma 50), com o fator 1000 da fórmula.
- **P_ref = 2000**, perto da menor pontuação possível numa vitória.
- **Teto de 2 em cada razão:** `min(J_ref / J, 2)` e `min(T_ref / T, 2)`. Sem o teto, uma
  partida muito rápida passaria de 100 000.

Com esses valores:

| Partida | P/P_ref | Jogadas e tempo | R |
|---|---|---|---|
| Na referência | ~1,0 | 1 e 1 | ~50 000 |
| Melhor possível | ~1,14 | 2 e 2 (teto) | ~91 400 |
| Metade do ritmo | ~1,0 | 0,5 e 0,5 | ~30 000 |
| Muito lenta | ~1,0 | 0,1 e 0,1 | ~14 000 |

O termo dos pontos sozinho já vale entre uns 9 750 e uns 11 400, então R fica sempre com 5
dígitos, entre uns 10 000 e uns 91 400. Jogadas e tempo valem 40% cada, e os pontos 20%, na
partida de referência.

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

- **Decidido: o número do jogo é sempre aleatório.** O jogador não pode mais digitar o
  número no "Novo Jogo" (muda a seção 6.7 da spec base). Como o mesmo número sempre gera a
  mesma mesa, isso impede que alguém escolha de propósito uma partida que já conhece.
- **Decidido: toda vitória entra no ranking**, menos as partidas reiniciadas. Se o sorteio
  repetir um número já jogado, a vitória conta normalmente.
- **Decidido: as dicas não afetam R.**
- **Decidido: ao vencer, uma animação mostra onde a nova pontuação caiu no ranking.** O
  ranking completo fica numa entrada do menu inicial.

### 3.1 Referências por modo (decidido em 2026-12-13)

| Modo | J_ref | T_ref |
|---|---|---|
| Vira 1 | 379 jogadas | 960 s (16 min) |
| Vira 3 | 321 jogadas | 880 s (cerca de 15 min) |

- **J_ref** é a média de 5 partidas vencidas por um jogador simulado que sempre segue a
  primeira dica e usa o "Terminar" quando ele aparece. Vira 1: partidas 1, 2, 4, 5 e 6, com
  359 a 394 jogadas (a partida 3 travou). Vira 3: partidas 1 a 5, com 310 a 337 jogadas. Os
  pontos dessas vitórias ficaram entre 2045 e 2120, o que confirma P_ref = 2000.
- **T_ref é uma estimativa**, porque o jogador simulado não leva tempo. Conta 1 s por toque
  no monte e 3 s por carta movida (média de 89 toques e 290 cartas movidas no vira 1, e de
  42 e 279 no vira 3). Deve ser trocado pela média das vitórias reais no teste interno.

## 4. Tela do ranking

- **Decidido: um ranking para cada modo** (vira 1 e vira 3), cada um com as **10 melhores**
  vitórias. A tela do menu inicial tem uma aba ou um seletor para trocar de modo.
- **Cada linha (provisório):** posição, pontuação final R, tempo, jogadas e data.
- **Empate (provisório):** a vitória mais antiga fica na frente.
- **Na vitória (provisório):** se R entra no top 10, a animação mostra a linha nova
  entrando na posição dela e as de baixo descendo. Se não entra, a tela mostra R e quanto
  faltou para o 10º lugar.

## 5. Pontos em aberto

Nenhum. Os itens provisórios acima podem mudar na implementação, sem nova decisão.
