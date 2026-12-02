package com.draftduel.data

import android.content.Context
import kotlin.math.max

data class Player(
    val name: String,
    val pos: String,
    val ovr: Int,
    val teamCode: String,
    val teamName: String,
    val year: Int,
    val club: Boolean
) {
    val id: String get() = "$name|$teamCode|$year"
}

data class Squad(
    val code: String,
    val name: String,
    val year: Int,
    val club: Boolean,
    val players: List<Player>
) {
    val topOvr: Int get() = players.maxOfOrNull { it.ovr } ?: 0
    val decade: Int get() = year / 10 * 10
}

object Db {

    var squads: List<Squad> = emptyList()
        private set

    fun load(ctx: Context) {
        if (squads.isNotEmpty()) return
        val nat = runCatching { ctx.assets.open("seed_national.txt").bufferedReader().readText() }.getOrDefault("")
        val clb = runCatching { ctx.assets.open("seed_club.txt").bufferedReader().readText() }.getOrDefault("")
        squads = parse(nat, false) + parse(clb, true)
    }

    private fun parse(text: String, club: Boolean): List<Squad> =
        text.lines().filter { it.isNotBlank() }.mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size < 4) return@mapNotNull null
            val code = parts[0].trim()
            val name = parts[1].trim()
            val year = parts[2].trim().toIntOrNull() ?: return@mapNotNull null
            val players = parts.drop(3).joinToString("|").split(",").mapNotNull { raw ->
                val q = raw.trim().split(":")
                if (q.size < 3) return@mapNotNull null
                val ovr = q[2].trim().toIntOrNull() ?: return@mapNotNull null
                Player(q[0].trim(), q[1].trim().uppercase(), ovr, code, name, year, club)
            }
            if (players.isEmpty()) null else Squad(code, name, year, club, players)
        }

    fun addCustom(p: Player) {
        val custom = p.copy(teamCode = "xx", teamName = "Custom XI", club = false)
        val i = squads.indexOfFirst { it.code == "xx" }
        squads = if (i >= 0) {
            squads.toMutableList().also { list ->
                list[i] = list[i].copy(players = list[i].players + custom)
            }
        } else {
            squads + Squad("xx", "Custom XI", 2025, false, listOf(custom))
        }
    }

    val FORMATIONS: LinkedHashMap<String, List<List<String>>> = linkedMapOf(
        "4-3-3" to listOf(
            listOf("LW", "ST", "RW"),
            listOf("CM", "CM", "CM"),
            listOf("LB", "CB", "CB", "RB"),
            listOf("GK")
        ),
        "4-4-2" to listOf(
            listOf("ST", "ST"),
            listOf("LM", "CM", "CM", "RM"),
            listOf("LB", "CB", "CB", "RB"),
            listOf("GK")
        ),
        "3-5-2" to listOf(
            listOf("ST", "ST"),
            listOf("LM", "CM", "DM", "CM", "RM"),
            listOf("CB", "CB", "CB"),
            listOf("GK")
        ),
        "4-2-3-1" to listOf(
            listOf("ST"),
            listOf("LW", "AM", "RW"),
            listOf("DM", "DM"),
            listOf("LB", "CB", "CB", "RB"),
            listOf("GK")
        ),
        "4-2-4" to listOf(
            listOf("LW", "ST", "ST", "RW"),
            listOf("CM", "CM"),
            listOf("LB", "CB", "CB", "RB"),
            listOf("GK")
        ),
        "5-3-2" to listOf(
            listOf("ST", "ST"),
            listOf("CM", "CM", "CM"),
            listOf("LB", "CB", "CB", "CB", "RB"),
            listOf("GK")
        ),
        "3-4-3" to listOf(
            listOf("LW", "ST", "RW"),
            listOf("LM", "CM", "CM", "RM"),
            listOf("CB", "CB", "CB"),
            listOf("GK")
        )
    )

    fun slots(formation: String): List<String> =
        (FORMATIONS[formation] ?: FORMATIONS["4-3-3"]!!).flatten()

    fun minPitch(formation: String): List<List<String>> =
        FORMATIONS[formation] ?: FORMATIONS["4-3-3"]!!

    private val ACCEPT = mapOf(
        "GK" to listOf("GK"),
        "CB" to listOf("CB", "DF"),
        "LB" to listOf("LB", "RB", "DF"),
        "RB" to listOf("RB", "LB", "DF"),
        "DM" to listOf("DM", "CM", "MF"),
        "CM" to listOf("CM", "DM", "AM", "MF"),
        "AM" to listOf("AM", "CM", "LW", "RW", "ST", "LM", "RM", "MF"),
        "LM" to listOf("LM", "RM", "LW", "RW", "ST", "MF"),
        "RM" to listOf("RM", "LM", "RW", "LW", "ST", "MF"),
        "LW" to listOf("LW", "RW", "LM", "RM", "ST", "AM", "FW"),
        "RW" to listOf("RW", "LW", "RM", "LM", "ST", "AM", "FW"),
        "ST" to listOf("ST", "LW", "RW", "AM", "FW")
    )

    fun canPlay(slot: String, pos: String): Boolean =
        slot == pos || (ACCEPT[slot]?.contains(pos) == true)

    fun stats(p: Player): List<Pair<String, Int>> {
        val labels = if (p.pos == "GK")
            listOf("DIV", "HAN", "KIC", "REF", "SPE", "POS")
        else
            listOf("PAC", "SHO", "PAS", "DRI", "DEF", "PHY")
        return labels.mapIndexed { i, label ->
            val h = (p.id + label + i).hashCode()
            var base = p.ovr + ((h shr 3) % 9) - 4
            if (p.pos == "GK") base += when (label) {
                "DIV", "HAN" -> 3
                "SPE" -> -6
                else -> 0
            } else {
                base += when (label) {
                    "PAC" -> if (p.pos in listOf("LW", "RW", "ST")) 5 else if (p.pos in listOf("CB", "DM")) -4 else 0
                    "SHO" -> if (p.pos in listOf("ST", "LW", "RW", "AM")) 5 else -2
                    "DEF" -> if (p.pos in listOf("CB", "LB", "RB", "DM")) 6 else -5
                    "PHY" -> if (p.pos in listOf("CB", "ST", "DM")) 4 else 0
                    else -> 0
                }
            }
            label to base.coerceIn(35, 99)
        }
    }

    fun salaryPrice(ovr: Int): Int = max(1, (ovr - 55) * 2)

    fun basePrice(ovr: Int): Int = when {
        ovr >= 94 -> 15
        ovr >= 90 -> 12
        ovr >= 86 -> 8
        ovr >= 80 -> 5
        ovr >= 72 -> 2
        else -> 1
    }

    fun isNational(code: String): Boolean = code.length == 2

    fun flag(code: String): String {
        if (code.length != 2) return ""
        val cc = code.uppercase()
        return buildString {
            for (ch in cc) {
                appendCodePoint(0x1F1E6 + (ch - 'A'))
            }
        }
    }

    fun tier(ovr: Int): String = when {
        ovr >= 90 -> "ICON"
        ovr >= 75 -> "GOLD"
        ovr >= 65 -> "SILVER"
        else -> "BRONZE"
    }

    fun norm(s: String): String = s.lowercase().replace(Regex("[^a-z0-9 ]"), "").trim()

    fun eur(n: Int): String = "€${n}M"
}
