package com.draftduel.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.draftduel.data.Player
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.random.Random

data class MEvent(val min: Int, val t: Int, val kind: String, val txt: String)

object Match {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var job: Job? = null
    private var penJob: Job? = null

    var minute by mutableStateOf(0)
    val score = mutableStateListOf(0, 0)
    val possession = mutableStateListOf(50, 50)
    val shots = mutableStateListOf(0, 0)
    val onTarget = mutableStateListOf(0, 0)
    val xg = mutableStateListOf(0.0, 0.0)
    val corners = mutableStateListOf(0, 0)
    val fouls = mutableStateListOf(0, 0)
    val events = mutableStateListOf<MEvent>()
    var mvp by mutableStateOf("")
    var running by mutableStateOf(false)
    var done by mutableStateOf(false)
    var win by mutableStateOf(-1)
    var penActive by mutableStateOf(false)
    val penScore = mutableStateListOf(0, 0)
    val penTaken = mutableStateListOf(0, 0)
    val penLog = mutableStateListOf<String>()
    var penTurn by mutableStateOf(0)
    var penLast by mutableStateOf("")

    private var atk = listOf(70.0, 70.0)
    private var dfn = listOf(70.0, 70.0)
    private val goalsBy = mutableMapOf<String, Int>()

    fun reset() {
        job?.cancel()
        penJob?.cancel()
        minute = 0
        score[0] = 0; score[1] = 0
        possession[0] = 50; possession[1] = 50
        shots[0] = 0; shots[1] = 0
        onTarget[0] = 0; onTarget[1] = 0
        xg[0] = 0.0; xg[1] = 0.0
        corners[0] = 0; corners[1] = 0
        fouls[0] = 0; fouls[1] = 0
        events.clear()
        mvp = ""
        running = false
        done = false
        win = -1
        penActive = false
        penScore[0] = 0; penScore[1] = 0
        penTaken[0] = 0; penTaken[1] = 0
        penLog.clear()
        penTurn = 0
        penLast = ""
        goalsBy.clear()
    }

    private fun strength(): Pair<List<Double>, List<Double>> {
        val out = mutableListOf<Double>()
        val dfv = mutableListOf<Double>()
        for (t in 0..1) {
            val ps = Game.lineups[t].filterNotNull()
            val fw = ps.filter { it.pos in listOf("ST", "LW", "RW", "AM", "LM", "RM", "CM", "MF", "FW") }
            val d = ps.filter { it.pos in listOf("CB", "LB", "RB", "DM", "DF") }
            val gk = ps.filter { it.pos == "GK" }
            var o = if (fw.isEmpty()) 60.0 else fw.map { it.ovr }.average()
            var d2 = if (d.isEmpty()) 60.0 else d.map { it.ovr }.average()
            val g = if (gk.isEmpty()) 60.0 else gk.map { it.ovr }.average()
            d2 = (d2 + g) / 2.0
            if (Game.mode == Mode.LEGENDS && t == 1) { o += 4; d2 += 4 }
            if (Game.mode == Mode.CHEM) { o += Game.chem(t) * 0.6; d2 += Game.chem(t) * 0.6 }
            out.add(o)
            dfv.add(d2)
        }
        return out to dfv
    }

    fun start() {
        reset()
        Game.matchPlayed = false
        val s = strength()
        atk = s.first
        dfn = s.second
        running = true
        Game.replace(Scr.MATCH)
        job = scope.launch {
            while (running && minute < 90) {
                delay(if (Game.settings.lite) 45 else 115)
                if (!running) break
                minute += 1
                tick(minute)
            }
            if (running && minute >= 90) fullTime()
        }
    }

    private fun tick(m: Int) {
        possession[0] = (possession[0] + Random.nextInt(-3, 4)).coerceIn(24, 76)
        possession[1] = 100 - possession[0]
        for (t in 0..1) {
            val diff = atk[t] - dfn[1 - t]
            val pShot = (0.115 + diff / 480.0).coerceIn(0.06, 0.22)
            if (Random.nextDouble() < pShot) shot(t, m)
            if (Random.nextDouble() < 0.035) {
                fouls[t] += 1
                if (Random.nextDouble() < 0.16) {
                    val p = Game.lineups[t].filterNotNull().randomOrNull()
                    if (p != null) events.add(0, MEvent(m, t, "card", "🟨 ${p.name} booked"))
                }
            }
        }
    }

    private fun shot(t: Int, m: Int) {
        shots[t] += 1
        val diff = atk[t] - dfn[1 - t]
        val q = (0.16 + diff / 420.0).coerceIn(0.07, 0.36)
        val roll = Random.nextDouble()
        val squad = Game.lineups[t].filterNotNull()
        val scorer = pickScorer(squad)
        val x = 0.06 + Random.nextDouble() * 0.42
        xg[t] += x
        when {
            roll < q -> {
                score[t] += 1
                onTarget[t] += 1
                val name = scorer?.name ?: Game.names[t]
                if (scorer != null) goalsBy[scorer.name] = (goalsBy[scorer.name] ?: 0) + 1
                val assist = squad.filter { it.name != name }.randomOrNull()
                val txt = if (assist != null && Random.nextDouble() < 0.65)
                    "⚽ GOAL! $name scores  (assist ${assist.name})"
                else "⚽ GOAL! $name scores"
                events.add(0, MEvent(m, t, "goal", txt))
            }
            roll < q + 0.34 -> {
                onTarget[t] += 1
                events.add(0, MEvent(m, t, "save", "🧤 Great save! ${scorer?.name ?: ""} denied"))
            }
            roll < q + 0.42 -> {
                events.add(0, MEvent(m, t, "post", "🟥 Off the woodwork! ${scorer?.name ?: ""} so close"))
            }
            roll < q + 0.58 -> {
                events.add(0, MEvent(m, t, "miss", "↗️ ${scorer?.name ?: "Shot"} drags it wide"))
            }
            else -> {
                corners[t] += 1
                events.add(0, MEvent(m, t, "corner", "🚩 Corner won by ${Game.names[t]}"))
            }
        }
    }

    private fun pickScorer(squad: List<Player>): Player? {
        if (squad.isEmpty()) return null
        val weighted = squad.map { p ->
            val w = when (p.pos) {
                "ST" -> 9
                "LW", "RW", "AM" -> 6
                "CM", "LM", "RM" -> 3
                "DM" -> 1
                "CB", "LB", "RB" -> 1
                else -> 0
            } * 10 + p.ovr / 4
            p to w.coerceAtLeast(1)
        }
        var total = weighted.sumOf { it.second }
        var r = Random.nextInt(total)
        for ((p, w) in weighted) {
            if (r < w) return p
            r -= w
        }
        return squad.last()
    }

    private fun fullTime() {
        running = false
        job?.cancel()
        if (score[0] == score[1]) startPens() else finish(-1)
    }

    private fun startPens() {
        penActive = true
        penScore[0] = 0; penScore[1] = 0
        penTaken[0] = 0; penTaken[1] = 0
        penLog.clear()
        penTurn = 0
        penLast = ""
        penJob = scope.launch {
            delay(600)
            var guard = 0
            while (penActive && guard < 60) {
                guard++
                delay(950)
                if (!penActive) break
                kick()
            }
        }
    }

    fun kick() {
        if (!penActive) return
        val t = penTurn
        val squad = Game.lineups[t].filterNotNull()
        val taker = squad.filter { it.pos != "GK" }.maxByOrNull { it.ovr } ?: return
        val gk = squad.firstOrNull { it.pos == "GK" }
        val p = (0.76 + (taker.ovr - 78) / 260.0 - ((gk?.ovr ?: 75) - 78) / 420.0)
            .coerceIn(0.55, 0.94)
        val scored = Random.nextDouble() < p
        penTaken[t] += 1
        if (scored) penScore[t] += 1
        penLast = if (scored) "GOAL" else "MISS"
        penLog.add(
            0,
            "${if (scored) "✅" else "❌"} ${Game.names[t]} — ${taker.name}"
        )
        if (checkPens()) return
        penTurn = 1 - penTurn
    }

    private fun checkPens(): Boolean {
        if (penTaken[0] < 5 || penTaken[1] < 5) {
            val rem0 = (5 - penTaken[0]).coerceAtLeast(0)
            val rem1 = (5 - penTaken[1]).coerceAtLeast(0)
            if (penScore[0] > penScore[1] + rem1) { endPens(0); return true }
            if (penScore[1] > penScore[0] + rem0) { endPens(1); return true }
            return false
        }
        if (penTaken[0] == penTaken[1] && penScore[0] != penScore[1]) {
            endPens(if (penScore[0] > penScore[1]) 0 else 1)
            return true
        }
        return false
    }

    private fun endPens(t: Int) {
        penActive = false
        penJob?.cancel()
        finish(t)
    }

    private fun finish(penWinner: Int) {
        running = false
        done = true
        win = when {
            penWinner >= 0 -> penWinner
            score[0] > score[1] -> 0
            score[1] > score[0] -> 1
            else -> -1
        }
        mvp = computeMvp()
        Game.matchPlayed = true
        Game.lastWinner = win
        Game.recordMatch(score[0], score[1], win)
        Game.replace(Scr.RESULT)
    }

    private fun computeMvp(): String {
        val top = goalsBy.entries.maxByOrNull { it.value }
        if (top != null) return top.key
        val all = (Game.lineups[0] + Game.lineups[1]).filterNotNull()
        return all.maxByOrNull { it.ovr }?.name ?: "—"
    }

    fun skip() {
        if (penActive) {
            skipPens()
            return
        }
        job?.cancel()
        var guard = 0
        while (minute < 90 && guard < 200) {
            guard++
            minute += 1
            tick(minute)
        }
        fullTime()
    }

    private fun skipPens() {
        penJob?.cancel()
        var guard = 0
        while (penActive && guard < 80) {
            guard++
            kick()
            if (penActive && penTaken[0] + penTaken[1] >= 60) break
        }
        if (penActive) endPens(if (Random.nextBoolean()) 0 else 1)
    }

    fun possText(): String = "${possession[0]}% – ${possession[1]}%"

    fun xgText(t: Int): String = String.format("%.2f", xg[t])
}
