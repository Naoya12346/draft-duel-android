package com.draftduel.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.draftduel.data.Db
import com.draftduel.data.Player
import com.draftduel.game.Game
import com.draftduel.game.Mode

@Composable
fun DraftScreen() {
    val t = Game.turn
    val col = if (t == 0) C.p1 else C.p2
    var tab by remember { mutableStateOf("ALL") }

    Screen("draft") {
        TopBar("Draft", onBack = { Game.home() })

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ScoreMini(0, Modifier.weight(1f))
            ScoreMini(1, Modifier.weight(1f))
        }

        Spacer(Modifier.height(10.dp))
        Text(
            "${Game.names[t]}'S TURN",
            style = T.title.copy(fontSize = 24.sp, color = col),
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )
        Text(
            "ROUND ${Game.round} / 11 • ${Game.mode.title}",
            style = T.sub, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )
        if (Game.mode == Mode.MYSTERY && Game.mysteryTwist.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                "🎲 ${Game.mysteryTwist}",
                style = T.tag.copy(color = C.gold),
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
            )
        }

        if (Game.mode == Mode.SPEED && Game.pack != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                "⏱ ${String.format("%.1f", Game.speedLeft)}s",
                style = T.hero.copy(fontSize = 26.sp, color = if (Game.speedLeft < 4) C.red else C.gold),
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Reel("TEAM", Game.reelTeam, Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFCA8A04))), Color.Black, Modifier.weight(1f))
            Reel("ERA", Game.reelEra, Brush.verticalGradient(listOf(Color(0xFF93C5FD), Color(0xFF1D4ED8))), Color.White, Modifier.weight(1f))
        }

        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (Game.pack == null) {
                DdBtn(
                    if (Game.spinning) "SPINNING…" else "🎰 SPIN",
                    { Game.spin(false) },
                    Modifier.weight(1f),
                    enabled = !Game.spinning
                )
            } else {
                DdBtn(
                    "RE-SPIN (${Game.rerolls[t]})",
                    { Game.spin(true) },
                    Modifier.weight(1f),
                    bg = C.blue2, fg = Color.White,
                    enabled = !Game.spinning && Game.rerolls[t] > 0
                )
            }
            if (Game.selected != null) {
                GhostBtn("Cancel", { Game.selected = null }, Modifier.weight(0.5f))
            }
        }

        Spacer(Modifier.height(10.dp))
        val hint = Game.selected?.let { "Tap a glowing slot to place ${it.name}" }
            ?: if (Game.pack != null) "Pick a player below" else "Spin to land a squad"
        Text(
            hint, style = T.tiny.copy(color = if (Game.selected != null) C.gold else C.muted),
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(6.dp))
        Pitch(
            formation = Game.formations[t],
            lineup = Game.lineups[t],
            valid = Game.validSlotsFor(Game.selected),
            onSlot = { Game.placeAt(it) },
            teamColor = col,
            modifier = Modifier.fillMaxWidth().height(310.dp)
        )

        Spacer(Modifier.height(8.dp))
        if (Game.mode == Mode.SALARY) {
            Text(
                "💲 Budget left ${Db.eur(Game.budget[t] - Game.spent[t])} / ${Db.eur(Game.budget[t])}",
                style = T.bodyBold.copy(fontSize = 12.sp, color = C.gold),
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
            )
        }
        if (Game.mode == Mode.CHEM) {
            Text(
                "✖ Chemistry ${Game.chem(t)}/10 • bonus +${(Game.chem(t) * 0.6).toInt()} OVR",
                style = T.bodyBold.copy(fontSize = 12.sp, color = C.blue),
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(10.dp))
        if (Game.spinning) {
            Glass(Modifier.fillMaxWidth()) {
                Text("Spinning the reels…", style = T.bodyBold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            }
        } else {
            AnimatedVisibility(
                visible = Game.pack != null && !Game.spinning,
                enter = fadeIn(tween(180)) + slideInVertically { it / 5 }
            ) {
            Glass(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(Game.pack?.name ?: "", style = T.bodyBold.copy(fontSize = 15.sp), modifier = Modifier.weight(1f))
                    Pill("${Game.pack?.year ?: ""}", bg = C.panel2, fg = C.gold)
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("ALL", "GK", "DEF", "MID", "FWD").forEach { k ->
                        Box(
                            Modifier.weight(1f).clip(CircleShape)
                                .background(if (tab == k) C.gold else C.panel2)
                                .clickable { tab = k }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(k, style = T.tag.copy(fontSize = 9.sp, color = if (tab == k) Color.Black else C.muted))
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                val shown = Game.packPlayers.filter { inTab(it, tab) }
                if (shown.isEmpty()) {
                    Text("No ${tab} players available in this squad.", style = T.tiny)
                }
                shown.forEach { p ->
                    PlayerRow(p)
                }
            }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun ScoreMini(t: Int, modifier: Modifier = Modifier) {
    val col = if (t == 0) C.p1 else C.p2
    val count = Game.lineups[t].count { it != null }
    val active = Game.turn == t
    Column(
        modifier
            .clip(R16)
            .background(if (active) col.copy(alpha = 0.14f) else C.panel.copy(alpha = 0.6f))
            .border(1.dp, if (active) col else C.line, R16)
            .padding(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(Game.names[t], style = T.bodyBold.copy(fontSize = 12.sp, color = col), modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${count}/11", style = T.tag.copy(fontSize = 8.sp))
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text("${Game.total(t)}", style = T.title.copy(fontSize = 24.sp))
            Text(" OVR", style = T.tag.copy(fontSize = 8.sp))
            Spacer(Modifier.weight(1f))
            Text(Game.formations[t], style = T.tag.copy(fontSize = 9.sp, color = col))
        }
        if (Game.mode == Mode.LEGENDS && t == 1) {
            Text("+4 HANDICAP", style = T.tag.copy(fontSize = 7.sp, color = C.gold))
        }
        if (Game.mode == Mode.CHEM) {
            Text("CHEM ${Game.chem(t)}", style = T.tag.copy(fontSize = 7.sp, color = C.blue))
        }
        if (Game.mode == Mode.SALARY) {
            Text("€${Game.spent[t]}M spent", style = T.tag.copy(fontSize = 7.sp, color = C.gold))
        }
    }
}

@Composable
private fun Reel(label: String, value: String, brush: Brush, fg: Color, modifier: Modifier = Modifier) {
    val sc by animateFloatAsState(
        targetValue = if (Game.spinning) 0.965f else 1f,
        animationSpec = tween(120),
        label = "reel-scale"
    )
    Column(
        modifier
            .scale(sc)
            .clip(R16)
            .background(brush)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = T.tag.copy(color = fg.copy(alpha = 0.7f), fontSize = 8.sp))
        Spacer(Modifier.height(2.dp))
        Text(
            value.uppercase(),
            style = T.bodyBold.copy(fontSize = 16.sp, color = fg),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(fg.copy(alpha = 0.25f)))
    }
}

@Composable
private fun PlayerRow(p: Player) {
    val can = Game.canPlaceAny(p)
    val selected = Game.selected?.id == p.id
    val blind = Game.mode == Mode.BLIND && !selected
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(R12)
            .background(if (selected) C.gold.copy(alpha = 0.16f) else C.panel2.copy(alpha = 0.55f))
            .border(1.dp, if (selected) C.gold else Color.Transparent, R12)
            .clickable(enabled = can) { Game.selectPlayer(p) }
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            if (blind) "?" else "${p.ovr}",
            style = T.bodyBold.copy(fontSize = 16.sp, color = if (can) C.gold else C.muted),
            modifier = Modifier.width(30.dp)
        )
        Text(p.pos, style = T.tag.copy(fontSize = 9.sp), modifier = Modifier.width(30.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (blind) "HIDDEN PLAYER" else p.name,
                style = T.body.copy(fontSize = 13.sp, color = if (can) C.text else C.muted),
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            if (!blind) {
                Text(
                    Db.stats(p).joinToString("  ") { "${it.first} ${it.second}" },
                    style = T.tag.copy(fontSize = 7.sp), maxLines = 1
                )
            }
        }
        Text(if (p.club) "🏟" else Db.flag(p.teamCode), fontSize = 14.sp)
        if (!can) {
            Spacer(Modifier.width(4.dp))
            Pill("N/A", bg = C.red.copy(alpha = 0.15f), fg = C.red)
        }
    }
}

private fun inTab(p: Player, tab: String): Boolean = when (tab) {
    "GK" -> p.pos == "GK"
    "DEF" -> p.pos in listOf("CB", "LB", "RB")
    "MID" -> p.pos in listOf("DM", "CM", "AM", "LM", "RM")
    "FWD" -> p.pos in listOf("ST", "LW", "RW")
    else -> true
}
