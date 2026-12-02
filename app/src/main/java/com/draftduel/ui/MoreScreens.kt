package com.draftduel.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.draftduel.data.Db
import com.draftduel.data.HistoryMatch
import com.draftduel.data.Player
import com.draftduel.game.Game
import com.draftduel.game.Scr
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/* ===================================================================== */
/*                                SETTINGS                               */
/* ===================================================================== */

@Composable
fun SettingsScreen() {
    var confirmReset by remember { mutableStateOf(false) }
    val sample = remember {
        Db.squads.flatMap { it.players }.maxByOrNull { it.ovr }
    }
    val skins = listOf("DEFAULT", "FIFA 17", "FIFA 15", "FC 25")

    DdPage("settings") {
        Header(
            "SETTINGS",
            "LV ${1 + Game.matches / 3}  •  ${Game.coins} COINS",
            onBack = { Game.back() }
        )

        SectionTitle("GAME")
        SettingToggle("🔊", "SOUND EFFECTS", "Bid, pick and goal tones", Game.settings.sound) {
            Game.settings = Game.settings.copy(sound = it); Game.persist()
        }
        SettingToggle("📳", "HAPTICS", "Vibration feedback on taps", Game.settings.haptics) {
            Game.settings = Game.settings.copy(haptics = it); Game.persist()
        }
        SettingToggle("⚡", "LITE MODE", "Fewer animations on slow devices", Game.settings.lite) {
            Game.settings = Game.settings.copy(lite = it); Game.persist()
        }
        SettingToggle("⏱", "AUCTION TIMER", "Show the bid countdown bar", Game.settings.timer) {
            Game.settings = Game.settings.copy(timer = it); Game.persist()
        }
        SettingToggle("🎲", "RANDOM EVENTS", "Extra match flavour events", Game.settings.events) {
            Game.settings = Game.settings.copy(events = it); Game.persist()
        }

        Spacer(Modifier.height(12.dp))
        SectionTitle("CARD DESIGN")
        Box(
            Modifier
                .fillMaxWidth()
                .clip(R18)
                .background(Brush.verticalGradient(listOf(C.panel.copy(alpha = .8f), C.bg2)))
                .border(1.dp, C.lineSoft, R18)
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (sample != null) {
                    PlayerCard(sample, width = 118.dp, showStats = false)
                    Spacer(Modifier.width(12.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        skins.getOrElse(Game.settings.skin) { skins[0] },
                        style = T.big.copy(fontSize = 20.sp),
                        color = C.gold
                    )
                    Text(
                        "Shield cards with tier gradients, stats and shine.",
                        style = T.tiny.copy(fontSize = 10.sp),
                        color = C.muted
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        skins.forEachIndexed { i, name ->
                            Chip(name, Game.settings.skin == i, onClick = {
                                Game.settings = Game.settings.copy(skin = i)
                                Game.persist()
                            })
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        SectionTitle("PROFILE")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatTile("${Game.matches}", "MATCHES", C.gold, Modifier.weight(1f))
            StatTile("${Game.coins}", "COINS", C.blue, Modifier.weight(1f))
            StatTile("${Game.achievements.size}/${Game.ACH_LIST.size}", "BADGES", C.teal, Modifier.weight(1f))
        }

        Spacer(Modifier.height(14.dp))
        SectionTitle("MORE")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GhostBtn("🏅 ACHIEVEMENTS", { Game.go(Scr.ACH) }, Modifier.weight(1f), fontSize = 11.sp)
            GhostBtn("📜 HISTORY", { Game.go(Scr.HISTORY) }, Modifier.weight(1f), fontSize = 11.sp)
        }
        Spacer(Modifier.height(8.dp))
        DdBtn("ADMIN PANEL", { Game.go(Scr.ADMIN) }, Modifier.fillMaxWidth(), kind = BtnKind.SECONDARY, height = 46.dp, fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))
        DdBtn(
            if (confirmReset) "TAP AGAIN TO CONFIRM" else "RESET PROGRESS",
            {
                if (confirmReset) {
                    Game.wipe()
                    Game.say("All data reset")
                    confirmReset = false
                } else {
                    confirmReset = true
                    Game.say("Tap again to reset everything")
                }
            },
            Modifier.fillMaxWidth(),
            kind = BtnKind.DANGER,
            height = 46.dp,
            fontSize = 14.sp
        )
        Spacer(Modifier.height(14.dp))
        Text(
            "DRAFT DUEL v1.0  •  OFFLINE 2-PLAYER\n${Db.squads.size} squads  •  ${Db.squads.sumOf { it.players.size }} players",
            style = T.tag.copy(fontSize = 8.sp, lineHeight = 12.sp),
            color = C.dim,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun SettingToggle(
    icon: String,
    title: String,
    sub: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(R14)
            .background(C.panel.copy(alpha = .55f))
            .border(1.dp, C.line.copy(alpha = .7f), R14)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(38.dp).clip(R12).background(C.blue.copy(alpha = .10f)),
            contentAlignment = Alignment.Center
        ) { Text(icon, fontSize = 17.sp) }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = T.btn.copy(fontSize = 13.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Normal), color = C.text2)
            Text(sub, style = T.tiny.copy(fontSize = 10.sp), color = C.dim)
        }
        Toggle(checked, onChange)
    }
}

@Composable
fun StatTile(value: String, label: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(R14)
            .background(Brush.verticalGradient(listOf(C.panel.copy(alpha = .8f), C.bg2)))
            .border(1.dp, C.lineSoft, R14)
            .padding(vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = T.num.copy(fontSize = 24.sp), color = accent)
        Text(label, style = T.tag.copy(fontSize = 7.sp, letterSpacing = 1.2.sp), color = C.dim)
    }
}

/* ===================================================================== */
/*                             ACHIEVEMENTS                              */
/* ===================================================================== */

@Composable
fun AchScreen() {
    DdPage("ach") {
        Header("ACHIEVEMENTS", "${Game.achievements.size} OF ${Game.ACH_LIST.size} UNLOCKED", onBack = { Game.back() })
        ProgressBar(
            Game.achievements.size.toFloat() / Game.ACH_LIST.size.coerceAtLeast(1),
            color = C.gold,
            height = 8.dp
        )
        Spacer(Modifier.height(12.dp))
        Game.ACH_LIST.forEach { a ->
            val on = a.id in Game.achievements
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clip(R16)
                    .background(
                        if (on) Brush.linearGradient(listOf(Color(0x26FACC15), C.panel.copy(alpha = .8f)))
                        else Brush.verticalGradient(listOf(C.panel.copy(alpha = .62f), C.bg2.copy(alpha = .8f)))
                    )
                    .border(1.dp, if (on) C.gold.copy(alpha = .55f) else C.lineSoft, R16)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(44.dp).clip(CircleShape)
                        .background(if (on) C.gold.copy(alpha = .14f) else C.bg.copy(alpha = .6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (on) a.emoji else "🔒", fontSize = 21.sp)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        a.name,
                        style = T.big.copy(fontSize = 18.sp),
                        color = if (on) C.gold else C.text
                    )
                    Text(a.desc, style = T.tiny.copy(fontSize = 10.sp), color = C.muted)
                }
                Badge(if (on) "UNLOCKED" else "LOCKED", if (on) C.gold else C.dim)
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

/* ===================================================================== */
/*                                HISTORY                                */
/* ===================================================================== */

@Composable
fun HistoryScreen() {
    val fmt = remember { SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault()) }
    DdPage("history") {
        Header(
            "MATCH HISTORY",
            "${Game.history.size} MATCHES",
            onBack = { Game.back() },
            right = {
                if (Game.history.isNotEmpty()) {
                    GhostBtn("CLEAR", { Game.history.clear(); Game.persist() }, fontSize = 10.sp)
                }
            }
        )
        if (Game.history.isEmpty()) {
            Box(
                Modifier.fillMaxWidth().padding(vertical = 36.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📜", fontSize = 44.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("NO MATCHES YET", style = T.big.copy(fontSize = 20.sp), color = C.muted)
                    Text("Play your first duel!", style = T.tiny.copy(fontSize = 11.sp), color = C.dim)
                }
            }
        } else {
            Game.history.forEach { h -> HistoryCard(h, fmt) }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun HistoryCard(h: HistoryMatch, fmt: SimpleDateFormat) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(R16)
            .background(Brush.verticalGradient(listOf(C.panel.copy(alpha = .8f), C.bg2.copy(alpha = .9f))))
            .border(1.dp, C.lineSoft, R16)
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                h.n1,
                style = T.big.copy(fontSize = 16.sp),
                color = C.p1,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${h.s1} - ${h.s2}",
                style = T.hero.copy(fontSize = 25.sp),
                color = C.text,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Text(
                h.n2,
                style = T.big.copy(fontSize = 16.sp),
                color = C.p2,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(5.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Badge(h.mode, C.cyan)
            Spacer(Modifier.width(6.dp))
            Text(
                "MVP  ${h.mvp}",
                style = T.tag.copy(fontSize = 8.sp),
                color = C.gold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                fmt.format(Date(h.date)),
                style = T.tag.copy(fontSize = 7.sp),
                color = C.dim
            )
        }
    }
}

/* ===================================================================== */
/*                                 ADMIN                                 */
/* ===================================================================== */

private const val ADMIN_PASS = "duel2026"

@Composable
fun AdminScreen() {
    var pass by remember { mutableStateOf("") }
    var ok by remember { mutableStateOf(false) }
    var tab by remember { mutableStateOf(0) }
    var search by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var pos by remember { mutableStateOf("ST") }
    var ovr by remember { mutableStateOf("85") }
    var bulk by remember { mutableStateOf("") }
    val ctx = LocalContext.current

    if (!ok) {
        DdPage("admin") {
            Header("ADMIN LOGIN", "RESTRICTED", onBack = { Game.back() })
            Spacer(Modifier.height(14.dp))
            Glass(Modifier.fillMaxWidth()) {
                Text("ADMIN ACCESS", style = T.sub, color = C.gold)
                Spacer(Modifier.height(8.dp))
                DdInput(pass, { pass = it }, "Password", fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                DdBtn(
                    "LOGIN",
                    { if (pass == ADMIN_PASS) ok = true else Game.say("Wrong password") },
                    Modifier.fillMaxWidth(),
                    height = 46.dp,
                    fontSize = 16.sp
                )
                Spacer(Modifier.height(6.dp))
                Text("Hint: $ADMIN_PASS", style = T.tag.copy(fontSize = 8.sp), color = C.dim)
            }
        }
        return
    }

    DdPage("admin") {
        Header(
            "ADMIN PANEL",
            "${Db.squads.size} SQUADS  •  ${Db.squads.sumOf { it.players.size }} PLAYERS",
            onBack = { Game.back() },
            right = { GhostBtn("LOGOUT", { ok = false }, fontSize = 10.sp) }
        )
        Segmented(listOf("PLAYERS", "ADD", "TOOLS"), tab, onSelect = { tab = it })
        Spacer(Modifier.height(10.dp))

        when (tab) {
            0 -> {
                DdInput(search, { search = it }, "Search players…", fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                val all = Db.squads.flatMap { it.players }
                    .filter { search.isBlank() || it.name.contains(search, ignoreCase = true) || it.teamName.contains(search, ignoreCase = true) }
                    .sortedByDescending { it.ovr }
                    .take(80)
                Text(
                    "${all.size} SHOWN  •  ${Game.excluded.size} EXCLUDED",
                    style = T.tag.copy(fontSize = 8.sp),
                    color = C.dim
                )
                Spacer(Modifier.height(5.dp))
                all.forEach { p ->
                    val out = p.id in Game.excluded
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp)
                            .clip(R12)
                            .background(C.panel.copy(alpha = if (out) .35f else .7f))
                            .border(1.dp, C.line.copy(alpha = .6f), R12)
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${p.ovr}",
                            style = T.btn.copy(fontSize = 15.sp),
                            color = if (out) C.dim else C.gold,
                            modifier = Modifier.width(29.dp)
                        )
                        Column(Modifier.weight(1f)) {
                            Text(
                                p.name,
                                style = T.body.copy(fontSize = 13.sp),
                                color = if (out) C.dim else C.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${p.pos}  •  ${p.teamName} ${p.year}",
                                style = T.tag.copy(fontSize = 7.sp),
                                color = C.dim,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        GhostBtn(
                            if (out) "RESTORE" else "DELETE",
                            { if (out) Game.addExcludedBack(p.id) else Game.removeExcluded(p.id) },
                            fontSize = 9.sp
                        )
                    }
                }
            }

            1 -> {
                Glass(Modifier.fillMaxWidth()) {
                    SectionTitle("ADD PLAYER")
                    DdInput(name, { name = it }, "Player name", fontSize = 14.sp)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DdInput(pos, { pos = it.uppercase().take(3) }, "POS", Modifier.weight(1f), fontSize = 14.sp)
                        DdInput(ovr, { ovr = it.filter { c -> c.isDigit() }.take(2) }, "OVR", Modifier.weight(1f), fontSize = 14.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    DdBtn(
                        "ADD TO CUSTOM XI",
                        {
                            val o = ovr.toIntOrNull()
                            if (name.isBlank() || o == null || o !in 1..99) {
                                Game.say("Enter a valid name and OVR")
                            } else {
                                Game.addCustom(Player(name.trim(), pos, o, "xx", "Custom XI", 2025, false))
                                name = ""
                                Game.say("Player added")
                            }
                        },
                        Modifier.fillMaxWidth(),
                        height = 46.dp,
                        fontSize = 15.sp
                    )
                }
                Spacer(Modifier.height(10.dp))
                Glass(Modifier.fillMaxWidth()) {
                    SectionTitle("BULK ADD")
                    Text("One player per line:  Name, POS, OVR", style = T.tiny.copy(fontSize = 10.sp))
                    Spacer(Modifier.height(6.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(112.dp)
                            .clip(R12)
                            .background(C.bg.copy(alpha = .7f))
                            .border(1.dp, C.lineSoft, R12)
                            .padding(9.dp)
                    ) {
                        if (bulk.isEmpty()) Text("Kaka, AM, 94", style = T.tiny.copy(fontSize = 11.sp), color = C.dim)
                        BasicTextField(
                            value = bulk,
                            onValueChange = { bulk = it },
                            textStyle = T.body.copy(fontSize = 13.sp),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    DdBtn(
                        "IMPORT LINES",
                        {
                            var added = 0
                            bulk.lines().forEach { line ->
                                val q = line.split(",").map { it.trim() }
                                val o = q.getOrNull(2)?.toIntOrNull()
                                if (q.size >= 3 && q[0].isNotBlank() && o != null) {
                                    Game.addCustom(Player(q[0], q[1].uppercase(), o.coerceIn(1, 99), "xx", "Custom XI", 2025, false))
                                    added++
                                }
                            }
                            bulk = ""
                            Game.say("$added players imported")
                        },
                        Modifier.fillMaxWidth(),
                        kind = BtnKind.SECONDARY,
                        height = 46.dp,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(5.dp))
                    Text("Custom players: ${Game.customs.size}", style = T.tag.copy(fontSize = 8.sp), color = C.dim)
                }
            }

            else -> {
                Glass(Modifier.fillMaxWidth()) {
                    SectionTitle("BACKUP")
                    Text(
                        "Copy a JSON backup of your profile, settings and exclusions, or restore from the clipboard.",
                        style = T.tiny.copy(fontSize = 10.sp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GhostBtn("COPY BACKUP", {
                            val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("draft-duel-backup", backupJson()))
                            Game.say("Backup copied")
                        }, Modifier.weight(1f), fontSize = 10.sp)
                        GhostBtn("RESTORE", {
                            val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val text = cm.primaryClip?.getItemAt(0)?.coerceToText(ctx)?.toString()
                            if (text.isNullOrBlank()) Game.say("Clipboard empty")
                            else Game.say(if (restoreJson(text)) "Backup restored" else "Invalid backup")
                        }, Modifier.weight(1f), fontSize = 10.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Glass(Modifier.fillMaxWidth()) {
                    SectionTitle("EXCLUDED PLAYERS", "${Game.excluded.size}")
                    Text(
                        "Deleted players stay out of the draft and auction pools.",
                        style = T.tiny.copy(fontSize = 10.sp)
                    )
                    Spacer(Modifier.height(7.dp))
                    GhostBtn("RESTORE ALL", {
                        Game.excluded.toList().forEach { Game.addExcludedBack(it) }
                        Game.say("All players restored")
                    }, Modifier.fillMaxWidth(), fontSize = 11.sp)
                }
                Spacer(Modifier.height(10.dp))
                Glass(Modifier.fillMaxWidth()) {
                    SectionTitle("DANGER ZONE")
                    DdBtn(
                        "RESET EVERYTHING",
                        { Game.wipe(); Game.say("All data wiped") },
                        Modifier.fillMaxWidth(),
                        kind = BtnKind.DANGER,
                        height = 46.dp,
                        fontSize = 15.sp
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

private fun backupJson(): String {
    val o = JSONObject()
    o.put("matches", Game.matches)
    o.put("coins", Game.coins)
    o.put("h2h", "${Game.h2h[0]},${Game.h2h[1]},${Game.h2h[2]}")
    o.put("ach", Game.achievements.joinToString(","))
    o.put("excluded", Game.excluded.joinToString(","))
    o.put("sound", Game.settings.sound)
    o.put("haptics", Game.settings.haptics)
    o.put("timer", Game.settings.timer)
    o.put("events", Game.settings.events)
    o.put("lite", Game.settings.lite)
    o.put("skin", Game.settings.skin)
    return o.toString()
}

private fun restoreJson(text: String): Boolean = runCatching {
    val o = JSONObject(text)
    Game.matches = o.optInt("matches", Game.matches)
    Game.coins = o.optInt("coins", Game.coins)
    val h = o.optString("h2h", "").split(",")
    if (h.size == 3) {
        Game.h2h[0] = h[0].toIntOrNull() ?: 0
        Game.h2h[1] = h[1].toIntOrNull() ?: 0
        Game.h2h[2] = h[2].toIntOrNull() ?: 0
    }
    val ach = o.optString("ach", "")
    if (ach.isNotBlank()) Game.achievements = ach.split(",").filter { it.isNotBlank() }.toSet()
    val ex = o.optString("excluded", "")
    Game.excluded = if (ex.isBlank()) emptySet() else ex.split(",").filter { it.isNotBlank() }.toSet()
    Game.settings = Game.settings.copy(
        sound = o.optBoolean("sound", true),
        haptics = o.optBoolean("haptics", true),
        timer = o.optBoolean("timer", true),
        events = o.optBoolean("events", true),
        lite = o.optBoolean("lite", false),
        skin = o.optInt("skin", 0)
    )
    Game.persist()
    true
}.getOrElse { false }
