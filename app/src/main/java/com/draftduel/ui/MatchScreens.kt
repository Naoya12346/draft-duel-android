package com.draftduel.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.draftduel.data.Db
import com.draftduel.game.Auc
import com.draftduel.game.Game
import com.draftduel.game.Match
import com.draftduel.game.Mode

/* ----------------------------------------------------------------- MATCH */

@Composable
fun MatchScreen() {
    val s0 by animateIntAsState(Match.score[0], tween(280), label = "score0")
    val s1 by animateIntAsState(Match.score[1], tween(280), label = "score1")
    Screen("draft") {
        TopBar("Match Day", onBack = { Game.home() })
        Text(
            Game.mode.title, style = T.sub,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(Game.names[0], style = T.bodyBold.copy(fontSize = 12.sp, color = C.p1), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("$s0", style = T.hero.copy(fontSize = 46.sp))
                Text(Game.formations[0], style = T.tag.copy(fontSize = 8.sp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${Match.minute}'", style = T.title.copy(fontSize = 22.sp, color = C.gold))
                Text("VS", style = T.tag.copy(fontSize = 9.sp))
                if (Match.penActive) {
                    Text(
                        "${Match.penScore[0]} - ${Match.penScore[1]} pens",
                        style = T.tag.copy(fontSize = 8.sp, color = C.gold)
                    )
                }
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(Game.names[1], style = T.bodyBold.copy(fontSize = 12.sp, color = C.p2), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("$s1", style = T.hero.copy(fontSize = 46.sp))
                Text(Game.formations[1], style = T.tag.copy(fontSize = 8.sp))
            }
        }

        Spacer(Modifier.height(6.dp))
        ProgressBar(Match.minute / 90f, color = C.gold, height = 6.dp)
        Row(Modifier.fillMaxWidth()) {
            Text("0'", style = T.tag.copy(fontSize = 8.sp))
            Spacer(Modifier.weight(1f))
            Text("90'", style = T.tag.copy(fontSize = 8.sp))
        }

        Spacer(Modifier.height(12.dp))
        if (Match.penActive) {
            ShootoutPanel()
        } else {
            PossessionBar()
            Spacer(Modifier.height(10.dp))
            Glass(Modifier.fillMaxWidth()) {
                SectionTitle("Match stats")
                StatCompare("Shots", Match.shots[0], Match.shots[1])
                StatCompare("On target", Match.onTarget[0], Match.onTarget[1])
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(Match.xgText(0), style = T.bodyBold.copy(fontSize = 12.sp, color = C.p1), modifier = Modifier.width(46.dp))
                    Text("EXPECTED GOALS (xG)", style = T.tag, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Text(Match.xgText(1), style = T.bodyBold.copy(fontSize = 12.sp, color = C.p2), modifier = Modifier.width(46.dp), textAlign = TextAlign.End)
                }
                StatCompare("Corners", Match.corners[0], Match.corners[1])
                StatCompare("Fouls", Match.fouls[0], Match.fouls[1])
            }

            Spacer(Modifier.height(10.dp))
            Glass(Modifier.fillMaxWidth()) {
                SectionTitle("Live commentary")
                if (Match.events.isEmpty()) Text("Kick off!", style = T.tiny)
                Match.events.take(24).forEach { e ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${e.min}'", style = T.tag.copy(fontSize = 9.sp, color = C.gold), modifier = Modifier.width(28.dp))
                        Text(
                            e.txt, style = T.body.copy(fontSize = 12.sp, color = if (e.t == 0) C.text else C.text),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        DdBtn(
            if (Match.penActive) "SIMULATE SHOOTOUT" else "SKIP TO FULL TIME",
            { Match.skip() },
            Modifier.fillMaxWidth(),
            bg = C.panel2, fg = C.text, fontSize = 15.sp
        )
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun PossessionBar() {
    val a = Match.possession[0]
    Row(
        Modifier.fillMaxWidth().height(22.dp).clip(CircleShape).background(C.panel2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.weight(a.toFloat()).fillMaxWidth().height(22.dp).background(C.p1.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) { Text("$a%", style = T.tag.copy(fontSize = 8.sp, color = Color.Black)) }
        Box(
            Modifier.weight((100 - a).toFloat()).fillMaxWidth().height(22.dp).background(C.p2.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) { Text("${100 - a}%", style = T.tag.copy(fontSize = 8.sp)) }
    }
}

@Composable
private fun StatCompare(label: String, a: Int, b: Int) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("$a", style = T.bodyBold.copy(fontSize = 12.sp, color = C.p1), modifier = Modifier.width(46.dp))
        Text(label.uppercase(), style = T.tag, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
        Text("$b", style = T.bodyBold.copy(fontSize = 12.sp, color = C.p2), modifier = Modifier.width(46.dp), textAlign = TextAlign.End)
    }
}

@Composable
private fun ShootoutPanel() {
    Glass(Modifier.fillMaxWidth()) {
        Text("PENALTY SHOOTOUT", style = T.sub, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("${Match.penScore[0]}", style = T.hero.copy(fontSize = 46.sp, color = C.p1), modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Text("PENS", style = T.tag)
            Text("${Match.penScore[1]}", style = T.hero.copy(fontSize = 46.sp, color = C.p2), modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
        }
        Text(
            "Kicks taken: ${Match.penTaken[0]} — ${Match.penTaken[1]}",
            style = T.tiny, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Match.penLog.take(12).forEach { l ->
            Text(l, style = T.body.copy(fontSize = 12.sp), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        }
        if (Match.penLast.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(Match.penLast, style = T.title.copy(fontSize = 18.sp, color = C.gold), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        }
    }
}

/* ---------------------------------------------------------------- RESULT */

@Composable
fun ResultScreen() {
    val ctx = LocalContext.current
    val played = Game.matchPlayed
    val w = if (played) Match.win else -1
    var view by remember { mutableStateOf(0) }
    val winScale by animateFloatAsState(
        targetValue = if (played) 1f else 0.92f,
        animationSpec = tween(420),
        label = "win"
    )
    Box(Modifier.fillMaxSize()) {
    Screen("result") {
        TopBar(if (played) "Full Time" else "Squads Ready", onBack = { Game.home() })

        if (played) {
            Text(
                if (w < 0) "DRAW" else "${Game.names[w].uppercase()} WINS!",
                style = T.hero.copy(fontSize = 34.sp, color = if (w < 0) C.muted else C.gold),
                modifier = Modifier.fillMaxWidth().scale(winScale), textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "${Match.score[0]} - ${Match.score[1]}" +
                    if (Match.penScore[0] + Match.penScore[1] > 0)
                        "  (${Match.penScore[0]}-${Match.penScore[1]} pens)" else "",
                style = T.title.copy(fontSize = 30.sp),
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
            )
            if (Game.mode == Mode.BO3) {
                Text(
                    "SERIES ${Game.seriesWins[0]} - ${Game.seriesWins[1]}",
                    style = T.sub.copy(color = C.gold),
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(
                Modifier.fillMaxWidth().clip(R12).background(C.panel.copy(alpha = 0.7f)).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🏅 MVP", style = T.tag)
                Spacer(Modifier.width(8.dp))
                Text(Match.mvp.ifBlank { "—" }, style = T.bodyBold.copy(fontSize = 15.sp, color = C.gold), modifier = Modifier.weight(1f))
                Text("🎉", fontSize = 18.sp)
            }
        } else {
            Text(
                "${Game.names[0]}  vs  ${Game.names[1]}",
                style = T.title.copy(fontSize = 20.sp),
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
            )
            Text(
                "Both squads are ready. Kick off when you are.",
                style = T.tiny, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
            )
            if (Game.mode == Mode.BO3) {
                Text(
                    "SERIES ${Game.seriesWins[0]} - ${Game.seriesWins[1]}",
                    style = T.sub.copy(color = C.gold),
                    modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (t in 0..1) {
                Column(
                    Modifier.weight(1f).clip(R16)
                        .background(if (t == 0) C.p1.copy(alpha = 0.12f) else C.p2.copy(alpha = 0.12f))
                        .border(1.dp, if (t == 0) C.p1.copy(alpha = 0.6f) else C.p2.copy(alpha = 0.6f), R16)
                        .padding(10.dp)
                ) {
                    Text(Game.names[t], style = T.bodyBold.copy(fontSize = 13.sp, color = if (t == 0) C.p1 else C.p2), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("${Game.total(t)}", style = T.title.copy(fontSize = 26.sp))
                        Text(" OVR", style = T.tag.copy(fontSize = 8.sp))
                    }
                    Text("${Game.lineups[t].count { it != null }}/11 • ${Game.formations[t]}", style = T.tag.copy(fontSize = 8.sp))
                    if (Game.mode == Mode.CHEM) Text("CHEM ${Game.chem(t)}/10 • bonus +${(Game.chem(t) * 0.6).toInt()}", style = T.tag.copy(fontSize = 8.sp, color = C.blue))
                    if (Game.mode == Mode.LEGENDS && t == 1) Text("+4 LEGENDS HANDICAP", style = T.tag.copy(fontSize = 8.sp, color = C.gold))
                    if (Game.mode == Mode.SALARY) Text("€${Game.spent[t]}M spent • €${Game.budget[t] - Game.spent[t]}M left", style = T.tag.copy(fontSize = 8.sp, color = C.gold))
                }
            }
        }

        if (Game.mode == Mode.A) {
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (t in 0..1) {
                    Row(
                        Modifier.weight(1f).clip(R12).background(C.panel.copy(alpha = 0.7f)).padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("SPENT ${Db.eur(Auc.spentTotal[t])}", style = T.tag.copy(fontSize = 8.sp))
                        Spacer(Modifier.weight(1f))
                        Text("LEFT ${Db.eur(Auc.budgets[t])}", style = T.tag.copy(fontSize = 8.sp, color = C.gold))
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (t in 0..1) {
                Box(
                    Modifier.weight(1f).clip(CircleShape)
                        .background(if (view == t) (if (t == 0) C.p1 else C.p2) else C.panel2)
                        .clickable { view = t }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "${Game.names[t]} XI",
                        style = T.tag.copy(color = if (view == t) Color.Black else C.muted),
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Pitch(
            formation = Game.formations[view],
            lineup = Game.lineups[view],
            valid = emptyList(),
            onSlot = {},
            teamColor = if (view == 0) C.p1 else C.p2,
            modifier = Modifier.fillMaxWidth().height(320.dp)
        )

        Spacer(Modifier.height(12.dp))
        if (!played) {
            DdBtn("▶ PLAY MATCH", { Match.start() }, Modifier.fillMaxWidth(), fontSize = 20.sp)
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GhostBtn("Share", {
                    val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val txt = Game.shareText() + "\nScore: ${Match.score[0]}-${Match.score[1]}"
                    cm.setPrimaryClip(ClipData.newPlainText("Draft Duel", txt))
                    Game.say("Result copied")
                }, Modifier.weight(1f))
                GhostBtn("Home", { Game.home() }, Modifier.weight(1f))
            }
            if (Game.mode == Mode.BO3 && !Game.seriesOver()) {
                Spacer(Modifier.height(8.dp))
                DdBtn("NEXT SERIES GAME", { Game.nextSeriesGame() }, Modifier.fillMaxWidth(), bg = C.blue2, fg = Color.White)
            }
            Spacer(Modifier.height(8.dp))
            DdBtn("REMATCH", { Game.rematch() }, Modifier.fillMaxWidth())
        }
        if (played && Game.mode == Mode.BO3 && Game.seriesOver()) {
            Spacer(Modifier.height(6.dp))
            Text(
                "SERIES WON BY ${Game.names[if (Game.seriesWins[0] > Game.seriesWins[1]) 0 else 1].uppercase()}",
                style = T.sub.copy(color = C.gold), modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(20.dp))
    }
    Confetti(played && w >= 0)
    }
}
