package com.draftduel.game

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.draftduel.data.Db
import com.draftduel.data.HistoryMatch
import com.draftduel.data.Player
import com.draftduel.data.Settings
import com.draftduel.data.Squad
import com.draftduel.data.Store
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class Scr {
    HOME, MODES, TEAMS, FORMATION, DRAFT, AUC_SETUP, AUCTION, SOLD, MATCH, RESULT,
    SETTINGS, ACH, HISTORY, ADMIN
}

enum class Mode(
    val title: String,
    val icon: String,
    val desc: String,
    val diff: String,
    val tag: String
) {
    ALL("CLASSIC", "⚽", "Pick 11 players from any era.", "EASY", ""),
    N("NATIONAL", "🌍", "Country squads from every era.", "EASY", ""),
    C("CLUB", "🏟️", "Iconic club squads.", "NORMAL", ""),
    A("AUCTION", "🔨", "Set a budget and bid for players.", "HARD", "HOT"),
    BLIND("BLIND DRAFT", "❓", "Stats hidden until picked.", "NORMAL", ""),
    SALARY("SALARY CAP", "💲", "900M budget, prices matter.", "HARD", ""),
    CHEM("CHEMISTRY", "✖", "Club / nation / era links.", "NORMAL", ""),
    SPEED("SPEED DRAFT", "⏱", "12 seconds per pick.", "HARD", "NEW"),
    LEGENDS("LEGENDS", "🏆", "Player 2 gets +4 OVR.", "EASY", ""),
    ERA("ERA CLASH", "📅", "One decade only.", "NORMAL", ""),
    BO3("BEST OF 3", "3️⃣", "Three match series.", "NORMAL", ""),
    MYSTERY("MYSTERY", "🎲", "Random twist.", "HARD", "NEW")
}

data class AchDef(val id: String, val name: String, val desc: String, val emoji: String)

object Game {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    // ---------- navigation ----------
    var screen by mutableStateOf(Scr.HOME)
    private val stack = ArrayDeque<Scr>()

    fun go(s: Scr) {
        if (s == screen) return
        stack.addLast(screen)
        screen = s
    }

    fun back() {
        screen = stack.removeLastOrNull() ?: Scr.HOME
    }

    fun replace(s: Scr) {
        screen = s
    }

    fun home() {
        stack.clear()
        screen = Scr.HOME
        Auc.reset()
        Match.reset()
    }

    // ---------- profile / settings ----------
    var settings by mutableStateOf(Settings())
    var coins by mutableStateOf(0)
    var matches by mutableStateOf(0)
    val h2h = mutableStateListOf(0, 0, 0)
    var achievements by mutableStateOf<Set<String>>(emptySet())
    val history = mutableStateListOf<HistoryMatch>()
    val customs = mutableStateListOf<Player>()
    var dailyStreak by mutableStateOf(0)
    var dailyDone by mutableStateOf(false)
    var dailyActive by mutableStateOf(false)
    var excluded by mutableStateOf<Set<String>>(emptySet())

    // ---------- setup ----------
    val names = mutableStateListOf("PLAYER 1", "PLAYER 2")
    var mode by mutableStateOf(Mode.ALL)
    val formations = mutableStateListOf("4-3-3", "4-3-3")
    var formationTurn by mutableStateOf(0)
    var era by mutableStateOf(0)

    // ---------- draft ----------
    private fun newLine(): SnapshotStateList<Player?> =
        mutableStateListOf<Player?>().apply { repeat(11) { add(null) } }

    val lineups = mutableStateListOf(newLine(), newLine())
    var turn by mutableStateOf(0)
    var round by mutableStateOf(1)
    val rerolls = mutableStateListOf(1, 1)
    var pack by mutableStateOf<Squad?>(null)
    var packPlayers by mutableStateOf<List<Player>>(emptyList())
    var selected by mutableStateOf<Player?>(null)
    var used by mutableStateOf<Set<String>>(emptySet())
    var usedNames by mutableStateOf<Set<String>>(emptySet())
    var tab by mutableStateOf("ALL")
    var spinning by mutableStateOf(false)
    var reelTeam by mutableStateOf("?")
    var reelEra by mutableStateOf("?")
    val budget = mutableStateListOf(900, 900)
    val spent = mutableStateListOf(0, 0)
    val seriesWins = mutableStateListOf(0, 0)
    var mysteryTwist by mutableStateOf("")
    var speedLeft by mutableStateOf(12.0)
    private var speedJob: Job? = null
    var matchPlayed by mutableStateOf(false)
    var lastWinner by mutableStateOf(-1)

    // ---------- toast ----------
    var toast by mutableStateOf<String?>(null)
    var toastSeq by mutableStateOf(0)

    fun say(msg: String) {
        toast = msg
        toastSeq++
    }

    // ---------- load ----------
    fun load() {
        settings = Store.loadSettings()
        matches = Store.matches()
        coins = Store.coins()
        h2h.clear()
        h2h.addAll(Store.h2h())
        achievements = Store.achievements()
        history.clear()
        history.addAll(Store.history())
        val d = Store.daily()
        dailyStreak = d.second
        dailyDone = d.first == today()
        excluded = Store.excluded()
        customs.clear()
        customs.addAll(Store.customPlayers())
        customs.forEach { Db.addCustom(it) }
    }

    fun addCustom(p: Player) {
        customs.add(p)
        Db.addCustom(p)
        Store.saveCustomPlayers(customs.toList())
        say("${p.name} added")
    }

    fun persist() {
        Store.saveSettings(settings)
        Store.saveProfile(matches, coins, h2h.toList(), achievements)
        Store.saveHistory(history.toList())
        Store.saveExcluded(excluded)
    }

    fun today(): Long = System.currentTimeMillis() / 86400000L

    // ---------- daily ----------
    fun decades(): List<Int> = Db.squads.map { it.decade }.distinct().sorted()

    fun dailyRule(): Triple<Mode, String, Int> {
        val day = (System.currentTimeMillis() / 86400000L).toInt()
        val modes = Mode.entries
        val m = modes[day % modes.size]
        val fs = Db.FORMATIONS.keys.toList()
        val f = fs[(day / 3) % fs.size]
        val decs = decades().ifEmpty { listOf(2000) }
        val e = if (m == Mode.ERA) decs[(day / 5) % decs.size] else 0
        return Triple(m, f, e)
    }

    fun startDaily() {
        val (m, f, e) = dailyRule()
        mode = m
        formations[0] = f
        formations[1] = f
        era = e
        dailyActive = true
        matchPlayed = false
        if (m == Mode.A) {
            Auc.setupScreen()
            return
        }
        formationTurn = 0
        go(Scr.FORMATION)
    }

    // ---------- game setup ----------
    fun startGame() {
        matchPlayed = false
        dailyActive = false
        Auc.reset()
        Match.reset()
        if (mode == Mode.A) {
            go(Scr.AUC_SETUP)
            return
        }
        formationTurn = 0
        if (mode == Mode.ERA && era == 0) era = decades().lastOrNull() ?: 2020
        go(Scr.FORMATION)
    }

    fun setFormation(f: String) {
        formations[formationTurn] = f
    }

    fun formationGo() {
        if (mode == Mode.ERA && era == 0) {
            say("Pick a decade first")
            return
        }
        if (formationTurn == 0) {
            formationTurn = 1
        } else {
            startDraft()
        }
    }

    fun startDraft() {
        resetDraftState()
        if (mode == Mode.LEGENDS) rerolls[1] = 3
        if (mode == Mode.MYSTERY) {
            mysteryTwist = listOf(
                "BONUS RE-SPIN: both players get +1 re-spin",
                "STARS ONLY: only squads with a 90+ star",
                "UNDERDOGS: only squads without a 90+ star"
            ).random()
            if (mysteryTwist.startsWith("BONUS")) {
                rerolls[0] += 1
                rerolls[1] += 1
            }
        }
        go(Scr.DRAFT)
    }

    fun resetDraftState() {
        resetLineups()
        turn = 0
        round = 1
        rerolls[0] = 1
        rerolls[1] = 1
        pack = null
        packPlayers = emptyList()
        selected = null
        used = emptySet()
        usedNames = emptySet()
        tab = "ALL"
        spinning = false
        reelTeam = "?"
        reelEra = "?"
        spent[0] = 0
        spent[1] = 0
        mysteryTwist = ""
        speedJob?.cancel()
        seriesWins[0] = 0
        seriesWins[1] = 0
    }

    fun resetLineups() {
        lineups.forEach { l -> for (i in 0 until 11) l[i] = null }
    }

    fun prepareAuction() {
        formations[0] = "4-3-3"
        formations[1] = "4-3-3"
        resetLineups()
        turn = 0
        round = 1
        used = emptySet()
        usedNames = emptySet()
        selected = null
        pack = null
        packPlayers = emptyList()
        matchPlayed = false
        Match.reset()
    }

    // ---------- pool ----------
    fun pool(): List<Squad> {
        var list = Db.squads.filter { s ->
            when (mode) {
                Mode.N -> !s.club
                Mode.C -> s.club
                Mode.ERA -> era == 0 || s.decade == era
                else -> true
            }
        }
        if (mode == Mode.MYSTERY) {
            if (mysteryTwist.startsWith("STARS")) list = list.filter { it.topOvr >= 90 }
            if (mysteryTwist.startsWith("UNDERDOGS")) list = list.filter { it.topOvr < 90 }
        }
        return list.ifEmpty { Db.squads }
    }

    private fun weightedPick(list: List<Squad>): Squad {
        val w = list.map { s ->
            when {
                s.topOvr >= 95 -> 1
                s.topOvr >= 90 -> 3
                s.topOvr >= 85 -> 5
                else -> 8
            }
        }
        var r = Math.random() * w.sum()
        var i = 0
        while (i < list.size - 1 && r > w[i]) {
            r -= w[i]
            i++
        }
        return list[i]
    }

    // ---------- spin ----------
    fun spin(re: Boolean = false) {
        if (spinning) return
        if (re && (pack == null || rerolls[turn] < 1)) return
        if (re) rerolls[turn] = rerolls[turn] - 1
        selected = null
        speedJob?.cancel()
        val p = pool()
        if (p.isEmpty()) {
            say("No teams available")
            return
        }
        pack = null
        packPlayers = emptyList()
        tab = "ALL"
        spinning = true
        scope.launch {
            val start = System.currentTimeMillis()
            while (System.currentTimeMillis() - start < 2100) {
                val s = p.random()
                reelTeam = s.name
                reelEra = s.year.toString()
                delay(65)
            }
            val target = weightedPick(p)
            reelTeam = target.name
            reelEra = target.year.toString()
            delay(320)
            val avail = target.players.filter {
                it.id !in used && Db.norm(it.name) !in usedNames && canPlaceAny(it)
            }
            pack = target
            packPlayers = avail
            spinning = false
            if (avail.isEmpty()) {
                say("No players left for your formation")
            } else if (mode == Mode.SPEED) {
                startSpeed()
            }
        }
    }

    // ---------- placement ----------
    fun canPlaceAny(p: Player): Boolean {
        val slots = Db.slots(formations[turn])
        return slots.indices.any { i ->
            lineups[turn][i] == null && Db.canPlay(slots[i], p.pos)
        }
    }

    fun validSlotsFor(p: Player?): List<Int> {
        val pp = p ?: return emptyList()
        val slots = Db.slots(formations[turn])
        return slots.indices.filter { i ->
            lineups[turn][i] == null && Db.canPlay(slots[i], pp.pos)
        }
    }

    fun selectPlayer(p: Player) {
        if (!canPlaceAny(p)) {
            say("No free slot for ${p.pos}")
            return
        }
        selected = p
    }

    fun placeAt(slot: Int) {
        val p = selected ?: return
        val slots = Db.slots(formations[turn])
        if (slot !in slots.indices) return
        val slotPos = slots[slot]
        if (lineups[turn][slot] != null) return
        if (!Db.canPlay(slotPos, p.pos)) {
            say("${p.pos} cannot play $slotPos")
            return
        }
        if (mode == Mode.SALARY && spent[turn] + Db.salaryPrice(p.ovr) > budget[turn]) {
            say("Not enough salary budget")
            return
        }
        lineups[turn][slot] = p
        used = used + p.id
        usedNames = usedNames + Db.norm(p.name)
        if (mode == Mode.SALARY) spent[turn] = spent[turn] + Db.salaryPrice(p.ovr)
        selected = null
        speedJob?.cancel()
        if (complete()) {
            finishDraft()
            return
        }
        advance()
    }

    fun complete(): Boolean =
        lineups[0].all { it != null } && lineups[1].all { it != null }

    private fun advance() {
        if (turn == 0) {
            turn = 1
        } else {
            turn = 0
            round = (round + 1).coerceAtMost(11)
        }
        pack = null
        packPlayers = emptyList()
        tab = "ALL"
        if (lineups[turn].all { it != null }) {
            if (complete()) finishDraft() else advance()
        }
    }

    fun finishDraft() {
        speedJob?.cancel()
        matchPlayed = false
        lastWinner = -1
        Match.reset()
        go(Scr.RESULT)
    }

    fun rematch() {
        speedJob?.cancel()
        resetLineups()
        turn = 0
        round = 1
        rerolls[0] = 1
        rerolls[1] = 1
        if (mode == Mode.LEGENDS) rerolls[1] = 3
        pack = null
        packPlayers = emptyList()
        selected = null
        used = emptySet()
        usedNames = emptySet()
        tab = "ALL"
        spent[0] = 0
        spent[1] = 0
        mysteryTwist = ""
        Match.reset()
        matchPlayed = false
        lastWinner = -1
        if (mode == Mode.A) {
            Auc.reset()
            go(Scr.AUC_SETUP)
        } else {
            go(Scr.DRAFT)
        }
    }

    fun nextSeriesGame() {
        speedJob?.cancel()
        resetLineups()
        turn = 0
        round = 1
        rerolls[0] = 1
        rerolls[1] = 1
        pack = null
        packPlayers = emptyList()
        selected = null
        used = emptySet()
        usedNames = emptySet()
        tab = "ALL"
        spent[0] = 0
        spent[1] = 0
        Match.reset()
        matchPlayed = false
        lastWinner = -1
        go(Scr.DRAFT)
    }

    fun seriesOver(): Boolean = mode == Mode.BO3 && (seriesWins[0] >= 2 || seriesWins[1] >= 2)

    private fun startSpeed() {
        speedJob?.cancel()
        if (mode != Mode.SPEED) return
        speedLeft = 12.0
        speedJob = scope.launch {
            while (speedLeft > 0.0) {
                delay(100)
                speedLeft = (speedLeft - 0.1).coerceAtLeast(0.0)
            }
            autoPick()
        }
    }

    private fun autoPick() {
        if (pack == null) return
        val pick = packPlayers.sortedByDescending { it.ovr }.firstOrNull { canPlaceAny(it) } ?: return
        val slot = validSlotsFor(pick).firstOrNull() ?: return
        selected = pick.copy(ovr = (pick.ovr - 2).coerceAtLeast(1))
        say("Time up! Auto-pick (OVR -2)")
        placeAt(slot)
    }

    // ---------- ratings ----------
    fun chem(t: Int): Int {
        val ps = lineups[t].filterNotNull()
        if (ps.size < 3) return 0
        var links = 0
        for (i in ps.indices) {
            for (j in i + 1 until ps.size) {
                val a = ps[i]
                val b = ps[j]
                if (a.teamCode == b.teamCode) links += 2
                if (a.year / 10 == b.year / 10) links += 1
                if (a.club == b.club) links += 1
            }
        }
        return (links / 6).coerceIn(0, 10)
    }

    fun total(t: Int): Int {
        val ps = lineups[t].filterNotNull()
        if (ps.isEmpty()) return 0
        var v = (ps.sumOf { it.ovr }.toDouble() / ps.size).roundToInt()
        if (mode == Mode.LEGENDS && t == 1) v += 4
        if (mode == Mode.CHEM) v += (chem(t) * 0.6).roundToInt()
        return v.coerceAtMost(99)
    }

    fun bestPlayer(t: Int): Player? = lineups[t].filterNotNull().maxByOrNull { it.ovr }

    // ---------- match recording ----------
    fun recordMatch(s1: Int, s2: Int, w: Int) {
        matches++
        coins += if (w >= 0) 30 else 10
        when (w) {
            0 -> h2h[0] = h2h[0] + 1
            1 -> h2h[2] = h2h[2] + 1
            else -> h2h[1] = h2h[1] + 1
        }
        history.add(
            0,
            HistoryMatch(
                System.currentTimeMillis(), names[0], names[1], s1, s2,
                mode.title, Match.mvp
            )
        )
        while (history.size > 40) history.removeAt(history.lastIndex)
        if (dailyActive && w >= 0) {
            coins += 50
            if (!dailyDone) {
                dailyDone = true
                dailyStreak += 1
                Store.saveDaily(today(), dailyStreak)
            }
        }
        if (mode == Mode.BO3 && w >= 0) seriesWins[w] = seriesWins[w] + 1
        checkAchievements(w)
        persist()
    }

    private fun checkAchievements(w: Int) {
        unlock("first")
        if (w >= 0) unlock("win")
        if (complete()) unlock("full")
        if (lineups.any { l -> l.filterNotNull().any { it.ovr >= 90 } }) unlock("star")
        if (mode == Mode.CHEM && maxOf(chem(0), chem(1)) >= 8) unlock("chem")
        if (mode == Mode.SALARY && minOf(budget[0] - spent[0], budget[1] - spent[1]) > 0) unlock("cap")
    }

    fun unlock(id: String) {
        if (id in achievements) return
        achievements = achievements + id
        val def = ACH_LIST.firstOrNull { it.id == id }
        if (def != null) say("🏅 ${def.name} unlocked!")
    }

    val ACH_LIST = listOf(
        AchDef("first", "First Draft", "Complete your first draft", "🥇"),
        AchDef("win", "First Win", "Win a match", "🏆"),
        AchDef("full", "Perfect XI", "Fill all 11 slots", "🧩"),
        AchDef("star", "Superstar", "Draft a 90+ player", "⭐"),
        AchDef("chem", "Chemistry Master", "Reach 8 chemistry", "🔗"),
        AchDef("cap", "Moneyball", "Finish under budget", "💰")
    )

    fun shareText(): String {
        val mvp = if (matchPlayed && Match.mvp.isNotBlank()) "\nMVP: ${Match.mvp}" else ""
        return "DRAFT DUEL\n${names[0]} ${total(0)} OVR vs ${names[1]} ${total(1)} OVR\nMode: ${mode.title}$mvp"
    }

    fun copyShare(ctx: Context) {
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Draft Duel", shareText()))
        say("Copied to clipboard")
    }

    fun wipe() {
        Store.resetAll()
        matches = 0
        coins = 0
        h2h[0] = 0
        h2h[1] = 0
        h2h[2] = 0
        achievements = emptySet()
        history.clear()
        dailyStreak = 0
        dailyDone = false
        excluded = emptySet()
        settings = Settings()
    }

    fun removeExcluded(id: String) {
        excluded = excluded + id
        Store.saveExcluded(excluded)
    }

    fun addExcludedBack(id: String) {
        excluded = excluded - id
        Store.saveExcluded(excluded)
    }

    fun auctionPoolSize(): Int =
        (Db.squads.sumOf { it.players.size } - excluded.size).coerceAtLeast(60)
}
