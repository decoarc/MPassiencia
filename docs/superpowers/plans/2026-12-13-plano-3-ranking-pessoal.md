# Plano 3: ranking pessoal — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Dar a cada vitória uma pontuação final de 5 dígitos, guardar as 10 melhores de cada modo no aparelho, mostrar onde a nova pontuação caiu na tela de vitória e abrir o ranking pelo menu inicial.

**Architecture:** A regra fica no `core`, que é Kotlin puro: a `Game` passa a contar os desfazeres, `FinalScore` calcula R e `Leaderboard` encaixa uma vitória no top 10. O `app` grava o ranking num arquivo JSON (`FileRankingStore`, no mesmo molde do `FileGameStore`), guarda no salvamento a marca de "reiniciada" e, ao vencer, registra a vitória pelo `GameViewModel`. A tela de vitória e a nova tela do ranking só leem o resultado.

**Tech Stack:** o mesmo do Plano 2 (Kotlin 2.4.21, Compose BOM 2026.09.00, Navigation 3, `kotlinx-serialization-json`, Robolectric, Roborazzi). Nenhuma dependência nova.

**Spec:** `docs/superpowers/specs/2026-12-13-ranking-pessoal-design.md`. Mudanças na spec base: §6.4 (desfazer conta jogada) e §6.7 (número sempre aleatório) de `docs/superpowers/specs/2026-11-17-paciencia-triplo-base-design.md`.

## Global Constraints

- Fórmula: `R = 1000 · [10 · (P / 2000) + 20 · min(J_ref / J, 2) + 20 · min(T_ref / T, 2)]`, arredondada para o inteiro mais próximo.
- Referências: vira 1 → `J_ref = 379`, `T_ref = 960` s. Vira 3 → `J_ref = 321`, `T_ref = 880` s.
- J = jogadas + desfazeres. T = tempo da partida em segundos (o mesmo cronômetro da barra).
- Só vitórias entram. Partida reiniciada ("Reiniciar este jogo") não entra, e a marca sobrevive a fechar e reabrir o app. As dicas não mudam nada.
- Um ranking por modo, 10 entradas cada. Empate: a vitória mais antiga fica na frente.
- O número do jogo é sempre sorteado; o jogador não digita número.
- Todos os textos novos em `app/src/main/res/values/strings.xml`, em pt-BR.
- Salvamentos antigos (sem os campos novos) continuam carregando: todo campo novo serializado tem valor padrão.
- Verificação sem `rtk`: `./gradlew :core:test`, `./gradlew :app:testDebugUnitTest`, `./gradlew :app:verifyRoborazziDebug`, sempre com `; echo "exit=$?"`. O exit code é o que vale.

## Review Focus

1. **Salvamento antigo, sem `undos` nem `restarted`:** carrega com 0 e `false`, sem perder a partida (testes nas Tasks 1 e 5).
2. **Reiniciar, fechar o app, reabrir e vencer:** a vitória continua fora do ranking (teste na Task 5).
3. **`ranking.json` corrompido, ausente ou disco cheio:** o ranking aparece vazio e a vitória é mostrada mesmo se a gravação falhar; o app nunca fecha (testes na Task 4).
4. **Pontuação igual à do 10º lugar:** não entra, e o "faltou" é 1 ponto (teste na Task 3).
5. **Tempo zero ou jogadas zero** (vitória com relógio parado, por exemplo pelo "Terminar" logo depois de continuar): o teto de 2 se aplica, sem divisão por zero (teste na Task 2).

---

### Task 1: desfazer conta como jogada (`core`)

**Files:**
- Modify: `core/src/main/kotlin/io/github/decarc/mpaciencia/core/engine/Game.kt`
- Modify: `app/src/main/kotlin/io/github/decarc/mpaciencia/ui/game/GameScreen.kt:112,137` (barra e vitória passam a usar `game.moveCount`)
- Test: `core/src/test/kotlin/io/github/decarc/mpaciencia/core/engine/GameTest.kt`, `core/src/test/kotlin/io/github/decarc/mpaciencia/core/engine/GameCodecTest.kt`

**Interfaces:**
- Produces: `Game.undos: Int`, `Game.moveCount: Int` (= `state.moves + undos`), `GameSnapshot.undos: Int = 0`.

- [ ] **Step 1: Escrever os testes que falham**

```kotlin
// GameTest
@Test fun `undo counts as a move`() {
    val g = Game.new(1, DrawMode.ONE).play(Move.Draw)!!.play(Move.Draw)!!
    val back = g.undo()!!
    assertEquals(1, back.state.moves)
    assertEquals(1, back.undos)
    assertEquals(2, back.moveCount)
    assertEquals(3, back.play(Move.Draw)!!.moveCount)
}

@Test fun `restart clears undos`() {
    val g = Game.new(1, DrawMode.ONE).play(Move.Draw)!!.undo()!!
    assertEquals(0, g.restart().undos)
}

// GameCodecTest
@Test fun `undos survive save and load`() {
    val g = Game.new(7, DrawMode.THREE).play(Move.Draw)!!.undo()!!.play(Move.Draw)!!
    assertEquals(1, GameCodec.decode(GameCodec.encode(g))!!.undos)
}

@Test fun `old save without undos loads with zero`() {
    val old = """{"version":1,"gameNumber":7,"drawMode":"THREE","moves":[]}"""
    assertEquals(0, GameCodec.decode(old)!!.undos)
}
```

- [ ] **Step 2: Rodar e ver falhar**

Run: `./gradlew :core:test; echo "exit=$?"`
Expected: falha de compilação (`undos`/`moveCount` não existem), `exit=1`.

- [ ] **Step 3: Implementar em `Game.kt`**

`undos` entra no construtor privado e no `GameSnapshot` (com padrão `0`; `CURRENT_VERSION` continua `1`, porque o campo é opcional). `play` mantém `undos`; `undo()` devolve o replay com `undos + 1`; `restart()` e `new` começam com `0`; `fromSnapshot` lê o campo. No `GameScreen`, troque `game.state.moves` por `game.moveCount` nas duas linhas.

- [ ] **Step 4: Rodar e ver passar**

Run: `./gradlew :core:test :app:testDebugUnitTest; echo "exit=$?"`
Expected: `exit=0`.

- [ ] **Step 5: Commit**

```bash
git add core app/src/main/kotlin/io/github/decarc/mpaciencia/ui/game/GameScreen.kt
git commit -m "feat(core): desfazer conta como jogada"
```

### Task 2: pontuação final (`core`)

**Files:**
- Create: `core/src/main/kotlin/io/github/decarc/mpaciencia/core/ranking/FinalScore.kt`
- Test: `core/src/test/kotlin/io/github/decarc/mpaciencia/core/ranking/FinalScoreTest.kt`

**Interfaces:**
- Produces: `object FinalScore { fun of(points: Int, moves: Int, elapsedMs: Long, mode: DrawMode): Int }`.

- [ ] **Step 1: Escrever os testes que falham**

```kotlin
@Test fun `reference game is worth 50000`() {
    assertEquals(50_000, FinalScore.of(2000, 379, 960_000, DrawMode.ONE))
    assertEquals(50_000, FinalScore.of(2000, 321, 880_000, DrawMode.THREE))
}

@Test fun `half the pace is worth 30000`() {
    assertEquals(30_000, FinalScore.of(2000, 758, 1_920_000, DrawMode.ONE))
}

@Test fun `ratios are capped at 2`() {
    assertEquals(91_375, FinalScore.of(2275, 10, 1_000, DrawMode.ONE))
}

@Test fun `zero moves or zero time hit the cap instead of dividing by zero`() {
    assertEquals(90_000, FinalScore.of(2000, 0, 0, DrawMode.THREE))
}

@Test fun `result is rounded`() {
    // 1000 · (10 · 2045/2000 + 20 · 379/380 + 20 · 960/1000) = 10225 + 19947,37 + 19200
    assertEquals(49_372, FinalScore.of(2045, 380, 1_000_000, DrawMode.ONE))
}
```

- [ ] **Step 2: Rodar e ver falhar**

Run: `./gradlew :core:test; echo "exit=$?"`
Expected: falha de compilação, `exit=1`.

- [ ] **Step 3: Implementar `FinalScore.of`**

Constantes privadas com os valores do Global Constraints (pesos, `P_ref`, teto, referências por `DrawMode`). T em segundos como `Double` (`elapsedMs / 1000.0`). Razão com J ou T igual a 0 vale o teto. Arredonde com `roundToInt()`.

- [ ] **Step 4: Rodar e ver passar**

Run: `./gradlew :core:test; echo "exit=$?"`
Expected: `exit=0`.

- [ ] **Step 5: Commit**

```bash
git add core/src
git commit -m "feat(core): pontuação final do ranking"
```

### Task 3: top 10 (`core`)

**Files:**
- Create: `core/src/main/kotlin/io/github/decarc/mpaciencia/core/ranking/Leaderboard.kt`
- Test: `core/src/test/kotlin/io/github/decarc/mpaciencia/core/ranking/LeaderboardTest.kt`

**Interfaces:**
- Produces:

```kotlin
@Serializable
data class RankEntry(
    val finalScore: Int,
    val points: Int,
    val moves: Int,
    val elapsedMs: Long,
    val gameNumber: Int,
    val wonAtEpochMs: Long,
)

/** [position] é 1 a 10, ou `null` se a vitória ficou fora; [missing] é quanto faltou para o 10º lugar. */
data class Placement(val entries: List<RankEntry>, val position: Int?, val missing: Int?)

object Leaderboard {
    const val SIZE = 10
    fun insert(entries: List<RankEntry>, entry: RankEntry): Placement
}
```

- [ ] **Step 1: Escrever os testes que falham**

Use um helper `entry(score: Int, at: Long = score.toLong())` no arquivo de teste.

```kotlin
@Test fun `first win is position 1`() {
    val p = Leaderboard.insert(emptyList(), entry(40_000))
    assertEquals(1, p.position); assertNull(p.missing); assertEquals(1, p.entries.size)
}

@Test fun `entries stay sorted best first and keep at most 10`() {
    val ten = (1..10).map { entry(it * 1000) }
    val p = Leaderboard.insert(ten, entry(5_500))
    assertEquals(10, p.entries.size)
    assertEquals(6, p.position)
    assertEquals(listOf(10_000, 9_000, 8_000, 7_000, 6_000, 5_500, 5_000, 4_000, 3_000, 2_000), p.entries.map { it.finalScore })
}

@Test fun `tie goes behind the older win`() {
    val old = entry(30_000, at = 1)
    val p = Leaderboard.insert(listOf(old), entry(30_000, at = 2))
    assertEquals(2, p.position)
    assertEquals(old, p.entries.first())
}

@Test fun `score equal to the 10th does not enter and misses by 1`() {
    val ten = (1..10).map { entry(it * 1000) }
    val p = Leaderboard.insert(ten, entry(1_000, at = 99_999))
    assertNull(p.position); assertEquals(1, p.missing); assertEquals(ten.sortedByDescending { it.finalScore }, p.entries)
}

@Test fun `score below the 10th reports the gap`() {
    val p = Leaderboard.insert((1..10).map { entry(it * 1000) }, entry(400))
    assertEquals(601, p.missing)
}
```

- [ ] **Step 2: Rodar e ver falhar**

Run: `./gradlew :core:test; echo "exit=$?"`
Expected: falha de compilação, `exit=1`.

- [ ] **Step 3: Implementar `Leaderboard.insert`**

Ordene por `finalScore` decrescente e, no empate, por `wonAtEpochMs` crescente; corte em `SIZE`. `position` é o índice da nova entrada + 1, se ela ficou na lista. Se ficou fora, `missing = décimo.finalScore - entry.finalScore + 1`.

- [ ] **Step 4: Rodar e ver passar**

Run: `./gradlew :core:test; echo "exit=$?"`
Expected: `exit=0`.

- [ ] **Step 5: Commit**

```bash
git add core/src
git commit -m "feat(core): top 10 do ranking com desempate pela vitória mais antiga"
```

### Task 4: arquivo do ranking (`app`)

**Files:**
- Create: `app/src/main/kotlin/io/github/decarc/mpaciencia/data/RankingStore.kt`
- Modify: `app/src/test/kotlin/io/github/decarc/mpaciencia/ui/game/Fakes.kt` (adicionar `FakeRankingStore`)
- Test: `app/src/test/kotlin/io/github/decarc/mpaciencia/data/FileRankingStoreTest.kt`

**Interfaces:**
- Consumes: `RankEntry`, `Placement`, `Leaderboard.insert` (Task 3).
- Produces:

```kotlin
interface RankingStore {
    suspend fun load(mode: DrawMode): List<RankEntry>
    /** Encaixa [entry] no ranking de [mode] e grava. Falha de disco não lança: devolve o Placement mesmo assim. */
    suspend fun record(mode: DrawMode, entry: RankEntry): Placement
}
class FileRankingStore(dir: File) : RankingStore
class FakeRankingStore : RankingStore   // em Fakes.kt, guarda em memória num Map<DrawMode, List<RankEntry>>
```

- [ ] **Step 1: Escrever os testes que falham** (no molde de `FileGameStoreTest`, com `TemporaryFolder`)

- `record then load returns the entry, per mode`: grava uma entrada em `ONE`; `load(ONE)` devolve `[entry]` e `load(THREE)` devolve `[]`.
- `ranking survives a new store instance`: grava com uma instância, lê com outra no mesmo diretório.
- `missing or corrupt file loads empty`: sem arquivo → `[]`; `ranking.json` com `"{lixo"` → `[]`.
- `record on a read-only dir still returns the placement`: diretório que não pode ser criado (um arquivo comum no lugar do diretório) → `record` devolve `position = 1` sem lançar.

- [ ] **Step 2: Rodar e ver falhar**

Run: `./gradlew :app:testDebugUnitTest --tests "*FileRankingStoreTest*"; echo "exit=$?"`
Expected: falha de compilação, `exit=1`.

- [ ] **Step 3: Implementar `FileRankingStore`**

Arquivo `ranking.json` no `filesDir`, com `@Serializable private data class RankingFile(val version: Int = 1, val one: List<RankEntry> = emptyList(), val three: List<RankEntry> = emptyList())`. Mesma escrita atômica e mesmo `runCatching` do `FileGameStore`, em `Dispatchers.IO`. Um `Mutex` em volta de `record` (ler, encaixar, gravar).

- [ ] **Step 4: Rodar e ver passar**

Run: `./gradlew :app:testDebugUnitTest --tests "*FileRankingStoreTest*"; echo "exit=$?"`
Expected: `exit=0`.

- [ ] **Step 5: Commit**

```bash
git add app/src
git commit -m "feat(app): ranking gravado em arquivo, um por modo"
```

### Task 5: partida reiniciada e registro da vitória (`app`)

**Files:**
- Modify: `app/src/main/kotlin/io/github/decarc/mpaciencia/data/GameStore.kt` (`SavedGame.restarted`, `SaveFile.restarted = false`)
- Modify: `app/src/main/kotlin/io/github/decarc/mpaciencia/ui/game/GameUiState.kt`
- Modify: `app/src/main/kotlin/io/github/decarc/mpaciencia/ui/game/GameViewModel.kt`
- Modify: `app/src/main/kotlin/io/github/decarc/mpaciencia/App.kt:61-63` (passar `FileRankingStore(context.filesDir)` à factory)
- Test: `app/src/test/kotlin/io/github/decarc/mpaciencia/ui/game/GameViewModelRankingTest.kt`, `app/src/test/kotlin/io/github/decarc/mpaciencia/data/FileGameStoreTest.kt`

**Interfaces:**
- Consumes: `Game.moveCount` (Task 1), `FinalScore.of` (Task 2), `Placement` (Task 3), `RankingStore` e `FakeRankingStore` (Task 4).
- Produces:

```kotlin
data class SavedGame(val game: Game, val elapsedMs: Long, val restarted: Boolean = false)

/** Resultado da vitória. [placement] é `null` quando a partida foi reiniciada. */
data class WinResult(val finalScore: Int, val placement: Placement?)

// GameUiState ganha:
val restarted: Boolean = false
val winResult: WinResult? = null

// GameViewModel ganha os parâmetros:
private val rankingStore: RankingStore,
private val now: () -> Long = System::currentTimeMillis,
// factory(store, settings, ranking)
```

- [ ] **Step 1: Escrever os testes que falham**

Para chegar à vitória rápido, crie no arquivo de teste `fun nearWin(): Game`: parte de `Game.new(1, DrawMode.THREE)` e joga sempre a primeira dica (`Hints.all(state, lastMove)`: `Play` → a jogada, `DrawStock` → `Move.Draw`, `Recycle` → `Move.Recycle`), e o `AutoComplete.nextMove` quando `canFinish`, até faltar uma carta para a vitória. Essa partida é vencida assim (foi a base do J_ref). O teste começa com `FakeGameStore(SavedGame(nearWin(), elapsedMs = 600_000))`, faz `continueSaved()` e vence com `vm.finish()` ou com a última jogada.

- `win records the final score in the ranking`: depois da vitória, `winResult.placement!!.position == 1`, e `FakeRankingStore.load(mode)` tem 1 entrada com `finalScore == FinalScore.of(score, moveCount, elapsedMs, mode)` e `wonAtEpochMs` igual ao `now` falso.
- `restarted game wins without entering the ranking`: `restart()` depois de uma jogada, jogar até vencer → `winResult.placement == null`, `winResult.finalScore > 0` e o ranking continua vazio.
- `restart before any move does not mark the game`: `restart()` numa partida nova sem jogadas → `restarted == false`.
- `restarted mark survives closing the app`: `restart()` depois de uma jogada; um `GameViewModel` novo com o mesmo `FakeGameStore` faz `continueSaved()` → `restarted == true`.
- `new game clears the restarted mark`: depois de `restart()`, `newGame(...)` → `restarted == false`.
- Em `FileGameStoreTest`: `restarted survives save and load` e `old save without restarted loads as false` (um `save.json` sem o campo).

- [ ] **Step 2: Rodar e ver falhar**

Run: `./gradlew :app:testDebugUnitTest; echo "exit=$?"`
Expected: falha de compilação, `exit=1`.

- [ ] **Step 3: Implementar**

- `restart()`: marca `restarted = atual.restarted || game.moves.isNotEmpty() || game.undos > 0` e começa a mesma partida com essa marca. `newGame` começa com `false`. `startWith` recebe a marca e a põe no `GameUiState`. `save()` grava a marca; `continueSaved()` a restaura.
- `onWin`: calcule `finalScore` com `game.moveCount` e o tempo em `accumulatedMs`. Se não foi reiniciada, chame `rankingStore.record(mode, RankEntry(..., wonAtEpochMs = now()))` numa corrotina e ponha `WinResult(finalScore, placement)` no estado quando voltar; se foi, `WinResult(finalScore, null)` na hora.
- Atualize os testes que constroem `GameViewModel` (`GameViewModelTest`, `GameViewModelAssistTest` e outros) para passar `FakeRankingStore()`.

- [ ] **Step 4: Rodar e ver passar**

Run: `./gradlew :app:testDebugUnitTest; echo "exit=$?"`
Expected: `exit=0`.

- [ ] **Step 5: Commit**

```bash
git add app/src
git commit -m "feat(app): vitória registrada no ranking, partida reiniciada fica fora"
```

### Task 6: número do jogo sempre sorteado (`app`)

**Files:**
- Modify: `app/src/main/kotlin/io/github/decarc/mpaciencia/ui/menu/NewGameDialog.kt`
- Modify: `app/src/main/res/values/strings.xml` (remover `game_number_label`, se não for usado em outro lugar)
- Test: `app/src/test/kotlin/io/github/decarc/mpaciencia/ui/menu/MenuFlowTest.kt`, `app/src/test/kotlin/io/github/decarc/mpaciencia/ui/menu/MenuScreenshotTest.kt`

**Interfaces:**
- Produces: `NewGameDialog(defaultMode, gameInProgress, onPlay, onDismiss, initialNumber)` com a mesma assinatura; o número vira texto fixo (`testTag("game-number")`), sem campo editável.

- [ ] **Step 1: Escrever o teste que falha**

Em `MenuFlowTest`: `new game dialog shows the number but cannot edit it` → com `initialNumber = 220`, o nó `game-number` mostra "220", não há nó editável (`onAllNodes(hasSetTextAction()).assertCountEquals(0)`) e não existe `game-number-edit`. Apague o teste `parseGameNumber accepts 1 to 99999 only`.

- [ ] **Step 2: Rodar e ver falhar**

Run: `./gradlew :app:testDebugUnitTest --tests "*MenuFlowTest*"; echo "exit=$?"`
Expected: o teste novo falha, `exit=1`.

- [ ] **Step 3: Implementar**

Tire `parseGameNumber`, o `OutlinedTextField`, o estado `editing` e o botão `game-number-edit`. O número sorteado vira `Text` com `game_number_value`. O botão "sortear outro" fica. "Jogar" sempre habilitado.

- [ ] **Step 4: Rodar, regravar a captura do diálogo e ver passar**

Run: `./gradlew :app:recordRoborazziDebug; ./gradlew :app:testDebugUnitTest; echo "exit=$?"`
Expected: `exit=0`. Confira a captura nova do diálogo antes do commit.

- [ ] **Step 5: Commit**

```bash
git add app/src
git commit -m "feat(app): número do jogo sempre sorteado, sem digitar"
```

### Task 7: tela de vitória com o ranking (`app`)

**Files:**
- Create: `app/src/main/kotlin/io/github/decarc/mpaciencia/ui/ranking/RankingList.kt`
- Modify: `app/src/main/kotlin/io/github/decarc/mpaciencia/ui/game/WinOverlay.kt`
- Modify: `app/src/main/kotlin/io/github/decarc/mpaciencia/ui/game/GameScreen.kt:135-145`
- Modify: `app/src/main/res/values/strings.xml`
- Test: `app/src/test/kotlin/io/github/decarc/mpaciencia/ui/WinRulesSettingsTest.kt`, capturas em `GameScreenshotTest`

**Interfaces:**
- Consumes: `WinResult` (Task 5), `Placement`, `RankEntry` (Task 3).
- Produces:

```kotlin
/** As linhas do ranking. [highlight] (1 a 10) é a linha nova: entra deslizando e as de baixo descem, se [animate]. */
@Composable fun RankingList(entries: List<RankEntry>, highlight: Int?, animate: Boolean, modifier: Modifier = Modifier)

// WinOverlay ganha o parâmetro `result: WinResult?` (null enquanto o ranking ainda grava).
```

Textos novos:

| Chave | Texto |
|---|---|
| `win_final_score` | `Pontuação final: %1$s` |
| `win_position` | `%1$dº lugar no ranking!` |
| `win_missing` | `Faltaram %1$s pontos para o 10º lugar` |
| `win_restarted` | `Partida reiniciada não entra no ranking` |
| `ranking_row` | `%1$dº · %2$s · %3$s · %4$d jog. · %5$s` (posição, R, tempo, jogadas, data) |

R aparece com separador de milhar (`"%,d"` com `Locale("pt", "BR")` → `52.340`). Data em `dd/MM/yy`.

- [ ] **Step 1: Escrever os testes que falham**

Em `WinRulesSettingsTest`:
- `win overlay shows final score and position`: com `WinResult(52_340, Placement(entries, position = 3, missing = null))` → aparecem "Pontuação final: 52.340", "3º lugar no ranking!" e 10 linhas no máximo.
- `win overlay shows the gap when out of the top 10`: `position = null, missing = 1_200` → "Faltaram 1.200 pontos para o 10º lugar".
- `win overlay tells a restarted game is out`: `WinResult(48_000, null)` → "Partida reiniciada não entra no ranking", sem lista.
- Ajuste o teste existente de pontos, movimentos e tempo ao parâmetro novo.

- [ ] **Step 2: Rodar e ver falhar**

Run: `./gradlew :app:testDebugUnitTest --tests "*WinRulesSettingsTest*"; echo "exit=$?"`
Expected: `exit=1`.

- [ ] **Step 3: Implementar**

O painel de vitória passa a ter duas colunas no celular deitado: à esquerda, o que já existe mais a pontuação final e a frase de posição; à direita, o `RankingList`. A animação da linha nova: ela entra com `alpha` e deslocamento horizontal, e as linhas abaixo dela descem uma altura de linha, em `AnimationSpeed.moveMillis × 3`. Com animações desligadas (`AnimationSpeed.OFF`), a lista aparece pronta. Destaque da linha nova em `Gold`.

- [ ] **Step 4: Rodar, regravar as capturas e ver passar**

Run: `./gradlew :app:recordRoborazziDebug; ./gradlew :app:testDebugUnitTest; echo "exit=$?"`
Expected: `exit=0`. Confira a captura da vitória antes do commit.

- [ ] **Step 5: Commit**

```bash
git add app/src
git commit -m "feat(app): tela de vitória mostra onde a pontuação caiu no ranking"
```

### Task 8: tela do ranking no menu (`app`)

**Files:**
- Create: `app/src/main/kotlin/io/github/decarc/mpaciencia/ui/ranking/RankingScreen.kt`
- Modify: `app/src/main/kotlin/io/github/decarc/mpaciencia/App.kt` (rota `RankingRoute` e carga do ranking)
- Modify: `app/src/main/kotlin/io/github/decarc/mpaciencia/ui/menu/MenuScreen.kt` (botão "Ranking", `testTag("menu-ranking")`)
- Modify: `app/src/main/res/values/strings.xml`
- Test: `app/src/test/kotlin/io/github/decarc/mpaciencia/ui/ranking/RankingScreenTest.kt`, `MenuFlowTest`, capturas em `MenuScreenshotTest`

**Interfaces:**
- Consumes: `RankingList` (Task 7), `RankingStore` (Task 4).
- Produces: `@Composable fun RankingScreen(ranking: Map<DrawMode, List<RankEntry>>, initialMode: DrawMode, onBack: () -> Unit)`; `@Serializable data object RankingRoute : NavKey`.

Textos novos: `ranking` = `Ranking`, `ranking_title` = `Suas 10 melhores`, `ranking_empty` = `Nenhuma vitória ainda neste modo`. As abas usam `mode_short_one` e `mode_short_three`, que já existem.

- [ ] **Step 1: Escrever os testes que falham**

- `ranking screen switches between modes`: com 2 entradas em `ONE` e nenhuma em `THREE` → mostra 2 linhas; toque na aba do vira 3 → mostra "Nenhuma vitória ainda neste modo".
- `ranking screen starts on the default mode`: `initialMode = THREE` abre na aba do vira 3.
- Em `MenuFlowTest`: `Ranking button opens the ranking screen` → toque em `menu-ranking` mostra "Suas 10 melhores"; voltar retorna ao menu.

- [ ] **Step 2: Rodar e ver falhar**

Run: `./gradlew :app:testDebugUnitTest; echo "exit=$?"`
Expected: `exit=1`.

- [ ] **Step 3: Implementar**

O `App` lê os dois rankings com `produceState` ao abrir a `RankingRoute` (relendo a cada abertura) e abre na aba do `settings.defaultDrawMode`. O botão "Ranking" entra no menu inicial ao lado de "Opções", no mesmo estilo creme. `RankingScreen` usa o fundo de feltro e o `RankingList` com `highlight = null`.

- [ ] **Step 4: Rodar, regravar as capturas e ver passar**

Run: `./gradlew :app:recordRoborazziDebug; ./gradlew :app:testDebugUnitTest; echo "exit=$?"`
Expected: `exit=0`. Confira as capturas do menu e da tela do ranking.

- [ ] **Step 5: Commit**

```bash
git add app/src
git commit -m "feat(app): tela do ranking no menu inicial, uma aba por modo"
```

### Task 9: verificação final

- [ ] **Step 1: Rodar tudo**

Run: `./gradlew :core:test :app:testDebugUnitTest :app:verifyRoborazziDebug :app:assembleDebug; echo "exit=$?"`
Expected: `exit=0`.

- [ ] **Step 2: Jogar uma partida no aparelho ou emulador**

`./gradlew :app:installDebug`. Vença uma partida pelo "Terminar" (uma partida vira 3 de número baixo é a mais rápida) e confira: a pontuação final, a animação da posição, o ranking no menu e que "Reiniciar este jogo" seguido de vitória mostra a frase de fora do ranking.

- [ ] **Step 3: Atualizar as specs**

Tire o "Ainda não está no código" das notas das §6.4 e §6.7 da spec base e mude o status da spec do ranking para "implementado".

```bash
git add docs/superpowers/specs
git commit -m "docs: ranking pessoal implementado"
```
