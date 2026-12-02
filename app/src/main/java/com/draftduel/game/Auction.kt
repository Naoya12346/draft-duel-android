package com.draftduel.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.draftduel.data.Db
import com.draftduel.data.Player
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.roundToInt

enum class AucMode(
    val title: String,
    val icon: String,
    val desc: String,
    val rules: List<String>
) {
    CLASSIC(
        "CLASSIC", "🔨", "Open bidding, highest bid wins.",
        listOf("Bid in turns", "Leader can be outbid", "Pass with a leader = SOLD")
    ),
    SEALED(
        "SEALED", "✉️", "Secret bids, highest bid wins.",
        listOf("Both lock a secret bid", "Pass the phone between bids", "Winner pays the exact bid")
    ),
    DUTCH(
        "DUTCH", "📉", "Price drops until someone buys.",
        listOf("Price starts high", "Drops every moment", "First BUY wins")
    ),
    POWER(
        "POWER", "⚡", "One-use power cards.",
        listOf("Snatch: win at min bid", "Half Price: pay 50%", "Tax: rival loses 10M")
    ),
    HOT(
        "HOT", "🔥", "Random lots get +4 OVR.",
        listOf("Hot lots are marked", "Winner gets +4 OVR", "Bid carefully")
    ),
    MYST(
        "MYSTERY", "🎁", "Hidden lot until sold.",
        listOf("Identity hidden", "Position is visible", "Reveal on SOLD")
    )
}

data class SoldInfo(
    val team: Int,
    val player: Player,
    val price: Int,
    val mystery: Boolean,
    val hot: Boolean,
    val half: Boolean,
    val sealedBids: Pair<Int, Int>? = null
)

class Lot(val p: Player, val base: Int) {
    var bid by mutableStateOf(0)
    var leader by mutableStateOf(-1)
    var turn by mutableStateOf(0)
    val hist = mutableStateListOf<Pair<Int, Int>>()
    var hot by mutableStateOf(false)
    var mystery by mutableStateOf(false)
    val half = mutableStateListOf(false, false)
    val snatch = mutableStateListOf(true, true)
    val tax = mutableStateListOf(true, true)
    var px by mutableStateOf(0)
    var start by mutableStateOf(0)
    var step by mutableStateOf(1)
    var dr by mutableStateOf(false)
    var hold by mutableStateOf(0)
    val sealed = mutableStateListOf<Int?>(null, null)
    var sbTurn by mutableStateOf(0)
    var sbStage by mutableStateOf(0)
    var cv by mutableStateOf(base)
}

object Auc {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    var setup by mutableStateOf(AucMode.CLASSIC)
    var budget by mutableStateOf(200)
    var perTeam by mutableStateOf(7)
    var active by mutableStateOf(false)
    var lotNo by mutableStateOf(0)
    var lot by mutableStateOf<Lot?>(null)
    val budgets = mutableStateListOf(0, 0)
    val counts = mutableStateListOf(0, 0)
    val spentTotal = mutableStateListOf(0, 0)
    var n by mutableStateOf(7)
    var soldInfo by mutableStateOf<SoldInfo?>(null)
    var finished by mutableStateOf(false)
    private var pool: List<Player> = emptyList()
    private var dutchJob: Job? = null

    fun reset() {
        dutchJob?.cancel()
        active = false
        lotNo = 0
        lot = null
        soldInfo = null
        finished = false
        budgets[0] = 0
        budgets[1] = 0
        counts[0] = 0
        counts[1] = 0
        spentTotal[0] = 0
        spentTotal[1] = 0
    }

    fun setupScreen() {
        reset()
        Game.go(Scr.AUC_SETUP)
    }

    fun setMode(m: AucMode) {
        setup = m
    }

    fun setBudgetValue(v: Int) {
        budget = v.coerceIn(50, 1000)
    }

    fun setPer(v: Int) {
        perTeam = v
    }

    fun start() {
        n = perTeam
        budgets[0] = budget
        budgets[1] = budget
        counts[0] = 0
        counts[1] = 0
        spentTotal[0] = 0
        spentTotal[1] = 0
        lotNo = 0
        soldInfo = null
        finished = false
        active = true
        Game.prepareAuction()
        pool = Db.squads.flatMap { it.players }
            .filter { it.id !in Game.excluded }
            .shuffled()
            .take(420)
        nextLot()
    }

    fun maxBid(t: Int): Int {
        val emptyAfter = (n - counts[t] - 1).coerceAtLeast(0)
        return (budgets[t] - emptyAfter).coerceAtLeast(0)
    }

    fun freeSlot(t: Int, p: Player): Int {
        val slots = Db.slots(Game.formations[t])
        return slots.indices.firstOrNull { i ->
            Game.lineups[t][i] == null && Db.canPlay(slots[i], p.pos)
        } ?: -1
    }

    fun canBuy(t: Int, p: Player): Boolean =
        counts[t] < n && freeSlot(t, p) >= 0

    private fun canBid(t: Int): Boolean {
        val l = lot ?: return false
        if (counts[t] >= n) return false
        return maxBid(t) >= l.base && freeSlot(t, l.p) >= 0
    }

    private fun nextLot(attempt: Int = 0) {
        if (counts[0] >= n && counts[1] >= n) {
            finishAuction()
            return
        }
        if (attempt > 60) {
            finishAuction()
            return
        }
        lotNo++
        soldInfo = null
        val need = mutableListOf<String>()
        for (t in 0..1) {
            if (counts[t] >= n) continue
            val slots = Db.slots(Game.formations[t])
            slots.forEachIndexed { i, pos -> if (Game.lineups[t][i] == null) need.add(pos) }
        }
        val needPos = need.randomOrNull() ?: "ST"

        fun free(p: Player) = p.id !in Game.used && Db.norm(p.name) !in Game.usedNames
        fun affordable(p: Player) = (0..1).any { t ->
            counts[t] < n && canBuy(t, p) && maxBid(t) >= Db.basePrice(p.ovr)
        }

        var cand = pool.filter { free(it) && affordable(it) && Db.canPlay(needPos, it.pos) }
        if (cand.isEmpty()) cand = pool.filter { free(it) && affordable(it) }
        if (cand.isEmpty()) {
            finishAuction()
            return
        }

        val tiers = listOf(
            Triple(92, 99, 0.15),
            Triple(86, 91, 0.30),
            Triple(78, 85, 0.35),
            Triple(0, 77, 0.20)
        )
        var r = Math.random()
        var tier = tiers.last()
        for (q in tiers) {
            if (r < q.third) {
                tier = q
                break
            }
            r -= q.third
        }
        var pc = cand.filter { it.ovr in tier.first..tier.second }
        if (pc.isEmpty()) pc = cand
        val pick = pc.random()
        val l = Lot(pick, Db.basePrice(pick.ovr))
        l.hot = setup == AucMode.HOT && Math.random() < 0.4
        l.mystery = setup == AucMode.MYST
        l.turn = if (lotNo % 2 == 1) 0 else 1
        if (!canBidFor(l, l.turn)) l.turn = 1 - l.turn
        if (!canBidFor(l, l.turn)) {
            nextLot(attempt + 1)
            return
        }
        if (setup == AucMode.SEALED) {
            l.sbStage = 0
            l.sbTurn = l.turn
            l.cv = l.base
        }
        lot = l
        Game.replace(Scr.AUCTION)
        if (setup == AucMode.DUTCH) startDutch()
    }

    private fun canBidFor(l: Lot, t: Int): Boolean {
        if (counts[t] >= n) return false
        return maxBid(t) >= l.base && freeSlot(t, l.p) >= 0
    }

    fun bid(v: Int) {
        val l = lot ?: return
        val t = l.turn
        if (v > maxBid(t)) {
            Game.say("Max bid is ${maxBid(t)}M")
            return
        }
        if (l.bid > 0 && v <= l.bid) {
            Game.say("Bid must beat ${l.bid}M")
            return
        }
        if (v < l.base) return
        l.bid = v
        l.leader = t
        l.hist.add(t to v)
        if (canBidFor(l, 1 - t)) {
            l.turn = 1 - t
        } else {
            sold()
        }
    }

    fun pass() {
        val l = lot ?: return
        val t = l.turn
        if (l.leader >= 0) {
            sold()
            return
        }
        if (l.hist.any { it.first == t && it.second < 0 }) {
            unsold()
            return
        }
        l.hist.add(t to -1)
        if (canBidFor(l, 1 - t)) {
            l.turn = 1 - t
        } else {
            unsold()
        }
    }

    fun sold() {
        val l = lot ?: return
        val t = l.leader
        if (t < 0) {
            unsold()
            return
        }
        val half = l.half[t]
        val price = if (half) ceil(l.bid / 2.0).toInt() else l.bid
        budgets[t] = budgets[t] - price
        counts[t] = counts[t] + 1
        spentTotal[t] = spentTotal[t] + price
        var p = l.p
        if (l.hot) p = p.copy(ovr = (p.ovr + 4).coerceAtMost(99))
        val slot = freeSlot(t, p)
        if (slot >= 0) Game.lineups[t][slot] = p
        Game.used = Game.used + l.p.id
        Game.usedNames = Game.usedNames + Db.norm(l.p.name)
        dutchJob?.cancel()
        soldInfo = SoldInfo(
            t, p, price, l.mystery, l.hot, half,
            if (setup == AucMode.SEALED) (l.sealed[0] ?: 0) to (l.sealed[1] ?: 0) else null
        )
        Game.replace(Scr.SOLD)
    }

    fun unsold() {
        val l = lot ?: return
        dutchJob?.cancel()
        soldInfo = SoldInfo(-1, l.p, 0, l.mystery, false, false)
        Game.replace(Scr.SOLD)
    }

    fun next() {
        if (counts[0] >= n && counts[1] >= n) {
            finishAuction()
            return
        }
        nextLot()
    }

    fun finishAuction() {
        active = false
        finished = true
        Game.matchPlayed = false
        Game.replace(Scr.RESULT)
    }

    // ---------- SEALED ----------
    fun sealedAdjust(delta: Int) {
        val l = lot ?: return
        val t = l.sbTurn
        val mb = maxBid(t)
        l.cv = (l.cv + delta).coerceIn(l.base, maxOf(mb, l.base))
    }

    fun sealedSetMax() {
        val l = lot ?: return
        l.cv = maxBid(l.sbTurn)
    }

    fun sealedLock(pass: Boolean = false) {
        val l = lot ?: return
        val t = l.sbTurn
        val value = if (pass) 0 else l.cv
        if (value > 0 && (value > maxBid(t) || value < l.base)) {
            Game.say("Bid must be ${l.base}M to ${maxBid(t)}M")
            return
        }
        l.sealed[t] = value
        val other = 1 - t
        if (l.sealed[other] == null) {
            l.sbTurn = other
            l.sbStage = 1
            l.cv = l.base
        } else {
            l.sbStage = 2
        }
    }

    fun sealedReady() {
        val l = lot ?: return
        l.sbStage = 0
    }

    fun sealedResolve() {
        val l = lot ?: return
        val b0 = l.sealed[0] ?: 0
        val b1 = l.sealed[1] ?: 0
        val w = when {
            b0 > b1 -> 0
            b1 > b0 -> 1
            b0 > 0 -> when {
                budgets[0] > budgets[1] -> 0
                budgets[1] > budgets[0] -> 1
                else -> if (Math.random() < 0.5) 0 else 1
            }
            else -> -1
        }
        if (w < 0) {
            unsold()
            return
        }
        l.leader = w
        l.bid = if (w == 0) b0 else b1
        sold()
    }

    // ---------- DUTCH ----------
    fun startDutch() {
        val l = lot ?: return
        l.start = l.base * 3 + if (l.p.ovr >= 90) 10 else 5
        l.px = l.start
        l.step = (l.start / 35.0).roundToInt().coerceAtLeast(1)
        l.dr = true
        l.hold = 0
        dutchJob?.cancel()
        dutchJob = scope.launch {
            while (true) {
                delay(420)
                val cur = lot ?: break
                if (!cur.dr) break
                if (cur.px > cur.base) {
                    cur.px = (cur.px - cur.step).coerceAtLeast(cur.base)
                } else {
                    cur.hold += 1
                    if (cur.hold > 6) {
                        unsold()
                        break
                    }
                }
            }
        }
    }

    fun dutchBuy(t: Int) {
        val l = lot ?: return
        if (!l.dr) return
        if (!canBuy(t, l.p)) {
            Game.say("Cannot buy this player")
            return
        }
        if (l.px > maxBid(t)) {
            Game.say("Not enough budget")
            return
        }
        l.bid = l.px
        l.leader = t
        sold()
    }

    // ---------- POWER ----------
    fun useSnatch(t: Int) {
        val l = lot ?: return
        if (!l.snatch[t]) return
        val m = if (l.bid > 0) l.bid + 1 else l.base
        if (!canBuy(t, l.p) || m > maxBid(t)) {
            Game.say("Cannot snatch this lot")
            return
        }
        l.snatch[t] = false
        l.bid = m
        l.leader = t
        l.hist.add(t to m)
        sold()
    }

    fun useHalf(t: Int) {
        val l = lot ?: return
        if (!l.half[t]) {
            l.half[t] = true
            Game.say("Half price active if you win")
        }
    }

    fun useTax(t: Int) {
        val l = lot ?: return
        if (!l.tax[t]) return
        val o = 1 - t
        val reserve = (n - counts[o] - 1).coerceAtLeast(0)
        val cut = minOf(10, budgets[o] - reserve)
        if (cut <= 0) {
            Game.say("Rival has no spare budget")
            return
        }
        l.tax[t] = false
        budgets[o] = budgets[o] - cut
        Game.say("🧨 Tax! ${Game.names[o]} loses ${cut}M")
    }

    fun soldDot(): Boolean = soldInfo != null
}
