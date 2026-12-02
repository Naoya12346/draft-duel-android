package com.draftduel.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.draftduel.data.Db
import com.draftduel.data.Player
import com.draftduel.data.Store
import com.draftduel.game.Game
import com.draftduel.game.Mode
import com.draftduel.game.Scr
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/* ------------------------------------------------------------------ HOME */

@Composable
fun HomeScreen() {
    val lv = 1 + Game.matches / 3
    val prog = (Game.matches % 3) / 3f
    var tutorial by remember { mutableStateOf(!Store.tutorialSeen()) }
    Screen("home") {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(46.dp).clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(C.gold, C.gold2))),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("LV", style = T.tag.copy(fontSize = 8.sp, color = Color.Black))
                    Text("$lv", style = T.bodyBold.copy(fontSize = 15.sp, color = Color.Black))
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("ULTIMATE FOOTBALL DRAFT", style = T.tag.copy(fontSize = 9.sp))
                Text("DRAFT DUEL", style = T.title.copy(fontSize = 24.sp))
            }
            Pill("${Game.matches} MATCHES", bg = C.panel2, fg = C.text)
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier.size(38.dp).clip(CircleShape).background(C.panel2)
                    .clickable { Game.go(Scr.SETTINGS) },
                contentAlignment = Alignment.Center
            ) { Text("⚙", fontSize = 17.sp, color = C.text) }
        }

        Spacer(Modifier.height(6.dp))
        ProgressBar(prog, color = C.gold, height = 5.dp)
        Spacer(Modifier.height(14.dp))

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            HeroCard(0, Modifier.weight(1f))
            Column(
                Modifier.width(46.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("VS", style = T.hero.copy(fontSize = 26.sp, color = C.gold))
            }
            HeroCard(1, Modifier.weight(1f))
        }

        Spacer(Modifier.height(12.dp))
        Glass(Modifier.fillMaxWidth()) {
            Text("MODE", style = T.tag)
            Text(Game.mode.title, style = T.big.copy(fontSize = 20.sp))
            Text(Game.mode.desc, style = T.tiny)
        }

        Spacer(Modifier.height(10.dp))
        val (dm, df, de) = Game.dailyRule()
        Glass(
            Modifier.fillMaxWidth().clickable { Game.startDaily() }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🎯", fontSize = 22.sp)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text("DAILY CHALLENGE", style = T.sub)
                    Text("${dm.title} • $df" + if (de > 0) " • ${de}s" else "", style = T.bodyBold.copy(fontSize = 14.sp))
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("🔥 ${Game.dailyStreak}", style = T.bodyBold.copy(color = C.gold))
                    Text(if (Game.dailyDone) "DONE" else "+50 COINS", style = T.tag)
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GhostBtn("🏅 Achievements", { Game.go(Scr.ACH) }, Modifier.weight(1f))
            GhostBtn("📜 History", { Game.go(Scr.HISTORY) }, Modifier.weight(1f))
        }

        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) {
                DdBtn("Teams", { Game.go(Scr.TEAMS) }, Modifier.fillMaxWidth(), bg = C.panel2, fg = C.text, fontSize = 15.sp)
            }
            Column(Modifier.weight(1.4f)) {
                DdBtn("PLAY", { Game.startGame() }, Modifier.fillMaxWidth(), bg = C.gold, fontSize = 22.sp)
            }
            Column(Modifier.weight(1f)) {
                DdBtn("Mode", { Game.go(Scr.MODES) }, Modifier.fillMaxWidth(), bg = C.blue2, fg = Color.White, fontSize = 15.sp)
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            Modifier.fillMaxWidth().clip(R16).background(C.panel.copy(alpha = 0.6f))
                .border(1.dp, C.line, R16).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("H2H", style = T.tag)
            Spacer(Modifier.width(10.dp))
            Text("${Game.h2h[0]}", style = T.bodyBold.copy(color = C.p1, fontSize = 18.sp))
            Text(" - ${Game.h2h[1]} - ", style = T.bodyBold.copy(color = C.muted, fontSize = 14.sp))
            Text("${Game.h2h[2]}", style = T.bodyBold.copy(color = C.p2, fontSize = 18.sp))
            Spacer(Modifier.weight(1f))
            Text("🪙 ${Game.coins}", style = T.bodyBold.copy(color = C.gold))
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Local 2-player • spin a team, place your XI, win the duel.",
            style = T.tiny, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )
    }
    if (tutorial) {
        TutorialOverlay {
            tutorial = false
            Store.markTutorialSeen()
        }
    }
}

@Composable
fun TutorialOverlay(onDone: () -> Unit) {
    var step by remember { mutableStateOf(0) }
    val pages = listOf(
        Triple("🎰", "SPIN & DRAFT", "Spin the TEAM and ERA reels. Pick a player, then tap a glowing slot on the pitch to place him."),
        Triple("🧠", "PLAY SMART", "Every mode changes the rules — salary cap, chemistry links, blind picks, speed rounds, legends and more."),
        Triple("🏆", "DUEL & WIN", "Simulate the match, survive penalties, earn coins, unlock achievements and climb your head-to-head record.")
    )
    Dialog(onDismissRequest = {}, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.72f)).padding(26.dp),
            contentAlignment = Alignment.Center
        ) {
            Glass(Modifier.fillMaxWidth()) {
                Text("HOW TO PLAY", style = T.sub)
                Spacer(Modifier.height(6.dp))
                Text(pages[step].first, fontSize = 42.sp)
                Text(pages[step].second, style = T.title.copy(fontSize = 24.sp, color = C.gold))
                Spacer(Modifier.height(4.dp))
                Text(pages[step].third, style = T.body.copy(fontSize = 14.sp))
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    pages.indices.forEach { i ->
                        Box(
                            Modifier.padding(3.dp).size(if (i == step) 9.dp else 6.dp)
                                .clip(CircleShape).background(if (i == step) C.gold else C.line)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GhostBtn("Skip", { onDone() }, Modifier.weight(1f))
                    DdBtn(
                        if (step == pages.lastIndex) "LET'S GO" else "NEXT",
                        { if (step == pages.lastIndex) onDone() else step++ },
                        Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroCard(t: Int, modifier: Modifier = Modifier) {
    val col = if (t == 0) C.p1 else C.p2
    Column(
        modifier
            .height(178.dp)
            .clip(R20)
            .background(Brush.verticalGradient(listOf(col.copy(alpha = 0.28f), C.panel.copy(alpha = 0.9f))))
            .border(1.dp, col.copy(alpha = 0.65f), R20)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Pill(if (t == 0) "P1" else "P2", bg = col.copy(alpha = 0.22f), fg = col)
        Spacer(Modifier.height(4.dp))
        Text("👤", fontSize = 40.sp)
        Spacer(Modifier.weight(1f))
        BasicTextField(
            value = Game.names[t],
            onValueChange = { Game.names[t] = it.take(12).uppercase() },
            textStyle = T.big.copy(color = C.text, textAlign = TextAlign.Center),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Text(Game.formations[t], style = T.tag.copy(color = col))
    }
}

/* ----------------------------------------------------------------- MODES */

@Composable
fun ModesScreen() {
    Screen("modes") {
        TopBar("Game Modes", onBack = { Game.back() })
        Text("Pick a mode. Every mode changes how the draft works.", style = T.tiny)
        Spacer(Modifier.height(10.dp))
        Mode.entries.forEach { m ->
            val selected = Game.mode == m
            Row(
                Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(R16)
                    .background(if (selected) C.gold.copy(alpha = 0.12f) else C.panel.copy(alpha = 0.72f))
                    .border(1.dp, if (selected) C.gold else C.line, R16)
                    .clickable { Game.mode = m; Game.back() }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(m.icon, fontSize = 22.sp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(m.title, style = T.bodyBold.copy(fontSize = 16.sp), color = if (selected) C.gold else C.text)
                        if (m.tag.isNotBlank()) {
                            Spacer(Modifier.width(6.dp))
                            Pill(m.tag, bg = C.red.copy(alpha = 0.2f), fg = C.red)
                        }
                    }
                    Text(m.desc, style = T.tiny)
                    Text("${countFor(m)} squads • ${m.diff}", style = T.tag.copy(fontSize = 8.sp))
                }
                Text(if (selected) "✓" else "›", style = T.title.copy(fontSize = 20.sp, color = C.gold))
            }
        }
    }
}

private fun countFor(m: Mode): Int = Db.squads.count { s ->
    when (m) {
        Mode.N -> !s.club
        Mode.C -> s.club
        else -> true
    }
}

/* ----------------------------------------------------------------- TEAMS */

@Composable
fun TeamsScreen() {
    var filter by remember { mutableStateOf("ALL") }
    var open by remember { mutableStateOf<String?>(null) }
    var limit by remember { mutableStateOf(36) }
    val list = Db.squads.filter {
        when (filter) {
            "N" -> !it.club
            "C" -> it.club
            else -> true
        }
    }
    Screen("dark") {
        TopBar("Teams", onBack = { Game.back() })
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("ALL" to "ALL", "N" to "NATIONAL", "C" to "CLUB").forEach { (k, label) ->
                Box(
                    Modifier.weight(1f).clip(CircleShape)
                        .background(if (filter == k) C.gold else C.panel2)
                        .clickable { filter = k }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, style = T.tag.copy(color = if (filter == k) Color.Black else C.muted))
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("${list.size} squads", style = T.tiny)
        Spacer(Modifier.height(6.dp))
        list.take(limit).forEach { s ->
            Column(
                Modifier.fillMaxWidth().padding(bottom = 6.dp).clip(R12)
                    .background(C.panel.copy(alpha = 0.72f))
                    .border(1.dp, C.line, R12)
                    .clickable { open = if (open == s.code + s.year) null else s.code + s.year }
                    .padding(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (s.club) "🏟" else Db.flag(s.code), fontSize = 20.sp)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(s.name, style = T.bodyBold.copy(fontSize = 15.sp))
                        Text("${s.year} • ${s.players.size} players", style = T.tag)
                    }
                    Pill("${s.topOvr}", bg = C.gold.copy(alpha = 0.16f), fg = C.gold)
                }
                if (open == s.code + s.year) {
                    Spacer(Modifier.height(6.dp))
                    s.players.sortedByDescending { it.ovr }.forEach { p ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            Text("${p.ovr}", style = T.bodyBold.copy(fontSize = 13.sp, color = C.gold), modifier = Modifier.width(30.dp))
                            Text(p.pos, style = T.tag, modifier = Modifier.width(34.dp))
                            Text(p.name, style = T.body.copy(fontSize = 13.sp), modifier = Modifier.weight(1f))
                            Text("${Db.stats(p).first().second}", style = T.tag, modifier = Modifier.width(30.dp), textAlign = TextAlign.End)
                        }
                    }
                }
            }
        }
        if (list.size > limit) {
            GhostBtn("Load more", { limit += 40 }, Modifier.fillMaxWidth())
        }
    }
}

/* ------------------------------------------------------------- FORMATION */

@Composable
fun FormationScreen() {
    val p = Game.formationTurn
    val col = if (p == 0) C.p1 else C.p2
    Screen("formation") {
        TopBar("Formation", onBack = {
            if (Game.formationTurn == 1) Game.formationTurn = 0 else Game.back()
        })
        Text(
            "${Game.names[p]} — choose your shape",
            style = T.title.copy(fontSize = 22.sp, color = col)
        )
        Text("Slots must match player positions when you draft.", style = T.tiny)
        if (Game.mode == Mode.ERA) {
            Spacer(Modifier.height(10.dp))
            SectionTitle("Era decade", if (Game.era > 0) "${Game.era}s" else null)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Game.decades().take(6).forEach { d ->
                    Box(
                        Modifier.weight(1f).clip(R12)
                            .background(if (Game.era == d) C.gold else C.panel2)
                            .clickable { Game.era = d }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${d}s", style = T.bodyBold.copy(fontSize = 12.sp, color = if (Game.era == d) Color.Black else C.muted))
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        val keys = Db.FORMATIONS.keys.toList()
        keys.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { f ->
                    val sel = Game.formations[p] == f
                    Column(
                        Modifier.weight(1f).padding(bottom = 10.dp).clip(R16)
                            .background(if (sel) C.gold.copy(alpha = 0.12f) else C.panel.copy(alpha = 0.65f))
                            .border(2.dp, if (sel) C.gold else C.line, R16)
                            .clickable { Game.setFormation(f) }
                            .padding(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(f, style = T.bodyBold.copy(fontSize = 18.sp, color = if (sel) C.gold else C.text))
                            Spacer(Modifier.weight(1f))
                            if (sel) Text("✓", color = C.gold, fontSize = 16.sp)
                        }
                        Text(formationStyle(f), style = T.tag.copy(fontSize = 8.sp))
                        Spacer(Modifier.height(6.dp))
                        MiniPitch(f, Modifier.fillMaxWidth().height(118.dp))
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(4.dp))
        DdBtn(if (p == 0) "Continue → P2" else "Start Draft", { Game.formationGo() }, Modifier.fillMaxWidth())
    }
}

private fun formationStyle(f: String): String = when (f) {
    "4-3-3" -> "BALANCED • WIDE"
    "4-4-2" -> "CLASSIC • SOLID"
    "3-5-2" -> "MIDFIELD HEAVY"
    "4-2-3-1" -> "CONTROL • CREATIVE"
    "4-2-4" -> "ALL OUT ATTACK"
    "5-3-2" -> "COUNTER • DEFENSIVE"
    "3-4-3" -> "HIGH PRESS"
    else -> ""
}

/* -------------------------------------------------------------- SETTINGS */

@Composable
fun SettingsScreen() {
    Screen("panel") {
        TopBar("Settings", onBack = { Game.back() })
        val s = Game.settings
        Glass(Modifier.fillMaxWidth()) {
            SectionTitle("Audio & Feedback")
            SettingSwitch("Sound effects", s.sound) { Game.settings = s.copy(sound = it); Game.persist() }
            SettingSwitch("Haptics", s.haptics) { Game.settings = s.copy(haptics = it); Game.persist() }
            SettingSwitch("Auction / pick timer", s.timer) { Game.settings = s.copy(timer = it); Game.persist() }
            SettingSwitch("Match events", s.events) { Game.settings = s.copy(events = it); Game.persist() }
            SettingSwitch("Lite mode (less motion)", s.lite) { Game.settings = s.copy(lite = it); Game.persist() }
        }
        Spacer(Modifier.height(10.dp))
        Glass(Modifier.fillMaxWidth()) {
            SectionTitle("Card skin")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("SHIELD", "FIFA 17", "FIFA 15", "FC 25").forEachIndexed { i, name ->
                    Box(
                        Modifier.weight(1f).clip(R12)
                            .background(if (s.skin == i) C.gold else C.panel2)
                            .clickable { Game.settings = s.copy(skin = i); Game.persist() }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(name, style = T.tag.copy(color = if (s.skin == i) Color.Black else C.muted))
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("Card art style for player cards.", style = T.tiny)
        }
        Spacer(Modifier.height(10.dp))
        Glass(Modifier.fillMaxWidth()) {
            SectionTitle("Data")
            StatRow("Matches played", "${Game.matches}")
            StatRow("Coins", "${Game.coins}")
            StatRow("Achievements", "${Game.achievements.size}/${Game.ACH_LIST.size}")
            Spacer(Modifier.height(8.dp))
            GhostBtn("Admin panel", { Game.go(Scr.ADMIN) }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            DdBtn("Reset all data", { Game.wipe(); Game.say("All data reset") }, Modifier.fillMaxWidth(), bg = C.red, fg = Color.White, fontSize = 15.sp)
        }
        Spacer(Modifier.height(10.dp))
        Text("Draft Duel v1.0 • offline local 2-player", style = T.tiny, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = T.body.copy(fontSize = 14.sp), modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = C.gold,
                uncheckedThumbColor = C.muted,
                uncheckedTrackColor = C.panel2
            )
        )
    }
}

/* ---------------------------------------------------------- ACHIEVEMENTS */

@Composable
fun AchScreen() {
    Screen("panel") {
        TopBar("Achievements", onBack = { Game.back() })
        Text("${Game.achievements.size} / ${Game.ACH_LIST.size} unlocked", style = T.tiny)
        Spacer(Modifier.height(8.dp))
        Game.ACH_LIST.forEach { a ->
            val on = Game.achievements.contains(a.id)
            Row(
                Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(R16)
                    .background(if (on) C.gold.copy(alpha = 0.10f) else C.panel.copy(alpha = 0.7f))
                    .border(1.dp, if (on) C.gold.copy(alpha = 0.6f) else C.line, R16)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (on) a.emoji else "🔒", fontSize = 24.sp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(a.name, style = T.bodyBold.copy(fontSize = 16.sp, color = if (on) C.gold else C.text))
                    Text(a.desc, style = T.tiny)
                }
                Pill(if (on) "UNLOCKED" else "LOCKED", bg = if (on) C.gold.copy(alpha = 0.18f) else C.panel2, fg = if (on) C.gold else C.muted)
            }
        }
    }
}

/* -------------------------------------------------------------- HISTORY */

@Composable
fun HistoryScreen() {
    val fmt = remember { SimpleDateFormat("dd MMM • HH:mm", Locale.getDefault()) }
    Screen("panel") {
        TopBar("Match History", onBack = { Game.back() })
        if (Game.history.isEmpty()) {
            Text("No matches yet. Play your first duel!", style = T.tiny)
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Last ${Game.history.size} matches", style = T.tag, modifier = Modifier.weight(1f))
                GhostBtn("Clear", { Game.history.clear(); Game.persist() }, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            Game.history.forEach { h ->
                Column(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(R16)
                        .background(C.panel.copy(alpha = 0.72f)).border(1.dp, C.line, R16)
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(h.n1, style = T.bodyBold.copy(fontSize = 14.sp, color = C.p1), modifier = Modifier.weight(1f))
                        Text("${h.s1} - ${h.s2}", style = T.title.copy(fontSize = 20.sp))
                        Text(h.n2, style = T.bodyBold.copy(fontSize = 14.sp, color = C.p2), modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                    }
                    Row(Modifier.fillMaxWidth()) {
                        Text(h.mode, style = T.tag, modifier = Modifier.weight(1f))
                        Text("MVP ${h.mvp}", style = T.tag)
                    }
                    Text(fmt.format(Date(h.date)), style = T.tag.copy(fontSize = 8.sp))
                }
            }
        }
    }
}

/* ---------------------------------------------------------------- ADMIN */

@Composable
fun AdminScreen() {
    var pass by remember { mutableStateOf("") }
    var ok by remember { mutableStateOf(false) }
    var tab by remember { mutableStateOf("PLAYERS") }
    var search by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var pos by remember { mutableStateOf("ST") }
    var ovr by remember { mutableStateOf("85") }
    val ctx = LocalContext.current

    if (!ok) {
        Screen("panel") {
            TopBar("Admin Login", onBack = { Game.back() })
            Glass(Modifier.fillMaxWidth()) {
                Text("ADMIN ACCESS", style = T.sub)
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier.fillMaxWidth().clip(R12).background(Color.Black.copy(alpha = 0.4f))
                        .border(1.dp, C.line, R12).padding(12.dp)
                ) {
                    BasicTextField(
                        value = pass,
                        onValueChange = { pass = it },
                        textStyle = T.body.copy(color = C.text),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(8.dp))
                DdBtn("Login", {
                    if (pass == ADMIN_PASS) ok = true else Game.say("Wrong password")
                }, Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                Text("Hint: ${ADMIN_PASS}", style = T.tiny)
            }
        }
        return
    }

    Screen("panel") {
        TopBar("Admin", onBack = { Game.back() }, right = {
            GhostBtn("Logout", { ok = false }, fontSize = 12.sp)
        })
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("PLAYERS", "ADD", "TOOLS").forEach { t ->
                Box(
                    Modifier.weight(1f).clip(R12)
                        .background(if (tab == t) C.gold else C.panel2)
                        .clickable { tab = t }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) { Text(t, style = T.tag.copy(color = if (tab == t) Color.Black else C.muted)) }
            }
        }
        Spacer(Modifier.height(10.dp))

        when (tab) {
            "PLAYERS" -> {
                Box(
                    Modifier.fillMaxWidth().clip(R12).background(C.panel2).padding(10.dp)
                ) {
                    BasicTextField(
                        value = search,
                        onValueChange = { search = it },
                        textStyle = T.body.copy(color = C.text),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (search.isEmpty()) Text("Search players...", style = T.tiny)
                }
                Spacer(Modifier.height(8.dp))
                val all = Db.squads.flatMap { it.players }
                    .filter { search.isBlank() || it.name.contains(search, true) }
                    .sortedByDescending { it.ovr }
                    .take(60)
                Text("${all.size} shown • long lists trimmed", style = T.tag)
                Spacer(Modifier.height(4.dp))
                all.forEach { p ->
                    val out = p.id in Game.excluded
                    Row(
                        Modifier.fillMaxWidth().padding(bottom = 4.dp).clip(R12)
                            .background(C.panel.copy(alpha = 0.7f)).padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${p.ovr}", style = T.bodyBold.copy(color = C.gold), modifier = Modifier.width(30.dp))
                        Column(Modifier.weight(1f)) {
                            Text(p.name, style = T.body.copy(fontSize = 13.sp, color = if (out) C.muted else C.text))
                            Text("${p.pos} • ${p.teamName} ${p.year}", style = T.tag.copy(fontSize = 8.sp))
                        }
                        GhostBtn(if (out) "Restore" else "Delete", {
                            if (out) Game.addExcludedBack(p.id) else Game.removeExcluded(p.id)
                        }, fontSize = 11.sp)
                    }
                }
            }

            "ADD" -> {
                Glass(Modifier.fillMaxWidth()) {
                    Text("ADD PLAYER", style = T.sub)
                    AdminField("Name", name) { name = it }
                    AdminField("Position (GK/CB/CM/ST...)", pos) { pos = it.uppercase() }
                    AdminField("OVR (1-99)", ovr) { ovr = it }
                    Spacer(Modifier.height(8.dp))
                    DdBtn("Add to Custom XI", {
                        val o = ovr.toIntOrNull()
                        if (name.isBlank() || o == null || o !in 1..99) {
                            Game.say("Enter valid name and OVR")
                        } else {
                            Game.addCustom(Player(name, pos, o, "xx", "Custom XI", 2025, false))
                            name = ""
                        }
                    }, Modifier.fillMaxWidth())
                }
                Spacer(Modifier.height(10.dp))
                Glass(Modifier.fillMaxWidth()) {
                    Text("BULK ADD", style = T.sub)
                    Text("Format per line: Name, POS, OVR", style = T.tiny)
                    var bulk by remember { mutableStateOf("") }
                    Box(
                        Modifier.fillMaxWidth().height(110.dp).clip(R12)
                            .background(Color.Black.copy(alpha = 0.4f)).padding(10.dp)
                    ) {
                        BasicTextField(
                            value = bulk,
                            onValueChange = { bulk = it },
                            textStyle = T.body.copy(fontSize = 13.sp),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    DdBtn("Import Lines", {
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
                    }, Modifier.fillMaxWidth())
                }
                Spacer(Modifier.height(10.dp))
                Text("Custom players: ${Game.customs.size}", style = T.tiny)
            }

            else -> {
                Glass(Modifier.fillMaxWidth()) {
                    SectionTitle("Backup")
                    Text("Copy a JSON backup of your local profile, settings and custom players.", style = T.tiny)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GhostBtn("Copy backup", {
                            val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("draft-duel-backup", backupJson()))
                            Game.say("Backup copied")
                        }, Modifier.weight(1f))
                        GhostBtn("Restore", {
                            val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val text = cm.primaryClip?.getItemAt(0)?.coerceToText(ctx)?.toString()
                            if (text.isNullOrBlank()) Game.say("Clipboard empty") else {
                                val done = restoreJson(text)
                                Game.say(if (done) "Backup restored" else "Invalid backup")
                            }
                        }, Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Glass(Modifier.fillMaxWidth()) {
                    SectionTitle("Deleted players")
                    Text("${Game.excluded.size} excluded from the pool", style = T.tiny)
                    Spacer(Modifier.height(6.dp))
                    GhostBtn("Restore all deleted", {
                        Game.excluded.toList().forEach { Game.addExcludedBack(it) }
                        Game.say("All restored")
                    }, Modifier.fillMaxWidth())
                }
                Spacer(Modifier.height(10.dp))
                Glass(Modifier.fillMaxWidth()) {
                    SectionTitle("Danger zone")
                    DdBtn("Reset everything", {
                        Game.wipe()
                        Game.say("All data wiped")
                    }, Modifier.fillMaxWidth(), bg = C.red, fg = Color.White, fontSize = 15.sp)
                }
                Spacer(Modifier.height(10.dp))
                Text("Seed: ${Db.squads.size} squads • ${Db.squads.sumOf { it.players.size }} players", style = T.tiny)
            }
        }
    }
}

private const val ADMIN_PASS = "duel2026"

@Composable
private fun AdminField(label: String, value: String, onChange: (String) -> Unit) {
    Spacer(Modifier.height(6.dp))
    Text(label.uppercase(), style = T.tag)
    Box(
        Modifier.fillMaxWidth().clip(R12).background(Color.Black.copy(alpha = 0.35f))
            .border(1.dp, C.line, R12).padding(10.dp)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onChange,
            textStyle = T.body.copy(color = C.text),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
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
    if (ach.isNotBlank()) Game.achievements = ach.split(",").toSet()
    val ex = o.optString("excluded", "")
    Game.excluded = if (ex.isBlank()) emptySet() else ex.split(",").toSet()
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
