package com.draftduel.ui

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
import androidx.compose.runtime.LaunchedEffect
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
import com.draftduel.game.Game
import com.draftduel.game.Match
import com.draftduel.game.Mode

/* ===================================================================== */
/*                                 MATCH                                 */
/* ===================================================================== */

@Composable
fun MatchScreen() {
    val s0 by animateIntAsState(Match.score[0], tween(280), label = "score0")
    val s1 by animateIntAsState(Match.score[1], tween(280), label = "score1")

    DdPage("draft") {
        Header(
            if (Match.penActive) "PENALTY SHOOTOUT" else "MATCH DAY",
            Game.mode.title,
            onBack = { Game.home() }
        )
        Spacer(Modifier.height(4.dp))

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    Game.names[0],
                    style = T.big.copy(fontSize = 16.sp),
                    color = C.p1,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(Game.formations[0], style = T.tag.copy(fontSize = 8.sp), color = C.dim)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("$s0", style = T.hero.copy(fontSize = 50.sp), color = C.p1)
                    Text(" - ", style = T.hero.copy(fontSize = 38.sp), color = C.muted)
                    Text("$s1", style = T.hero.copy(fontSize = 50.sp), color = C.p2)
                }
                Text(
                    if (Match.penActive) "PENS ${Match.penScore[0]} - ${Match.penScore[1]}"
                    else "${Match.minute}'",
                    style = T.btn.copy(fontSize = 12.sp),
                    color = if (Match.penActive) C.gold else C.muted
                )
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    Game.names[1],
                    style = T.big.copy(fontSize = 16.sp),
                    color = C.p2,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(Game.formations[1], style = T.tag.copy(fontSize = 8.sp), color = C.dim)
            }
        }

        Spacer(Modifier.height(7.dp))
        ProgressBar(
            if (Match.penActive) 1f else Match.minute / 90f,
            color = C.gold,
            height = 6.dp
        )
        Row(Modifier.fillMaxWidth()) {
            Text("0'", style = T.tag.copy(fontSize = 7.sp), color = C.dim)
            Spacer(Modifier.weight(1f))
            Text("90'", style = T.tag.copy(fontSize = 7.sp), color = C.dim)
        }
        Spacer(Modifier.height(10.dp))

        if (Match.penActive) {
            ShootoutPanel()
        } else {
            Glass(Modifier.fillMaxWidth()) {
                SectionTitle("POSSESSION")
                PossessionBar()
                Spacer(Modifier.height(8.dp))
                StatCompare("SHOTS", Match.shots[0], Match.shots[1])
                StatCompare("ON TARGET", Match.onTarget[0], Match.onTarget[1])
                StatCompare("xG", Match.xgText(0), Match.xgText(1))
                StatCompare("CORNERS", Match.corners[0], Match.corners[1])
                StatCompare("FOULS", Match.fouls[0], Match.fouls[1])
            }
            Spacer(Modifier.height(10.dp))
            Glass(Modifier.fillMaxWidth()) {
                SectionTitle("LIVE COMMENTARY")
                if (Match.events.isEmpty()) {
                    Text("Kick off!", style = T.tiny.copy(fontSize = 10.sp), color = C.dim)
                }
                Match.events.take(12).forEach { e ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${e.min}'",
                            style = T.tag.copy(fontSize = 8.sp),
                            color = if (e.t == 0) C.p1 else C.p2,
                            modifier = Modifier.width(26.dp)
                        )
                        Text(
                            e.txt,
                            style = T.body.copy(fontSize = 12.sp),
                            color = C.text2,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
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
            kind = BtnKind.GHOST,
            height = 46.dp,
            fontSize = 14.sp
        )
        Spacer(Modifier.height(10.dp))
        GhostBtn("EXIT TO HOME", { Game.home() }, Modifier.fillMaxWidth(), fontSize = 11.sp)
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun PossessionBar() {
    val a = Match.possession[0].coerceIn(0, 100)
    Row(
        Modifier.fillMaxWidth().height(20.dp).clip(CircleShape).background(C.bg2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.weight(a.toFloat().coerceAtLeast(.01f)).height(20.dp)
                .background(C.p1.copy(alpha = .72f)),
            contentAlignment = Alignment.Center
        ) { Text("$a%", style = T.tag.copy(fontSize = 7.sp), color = Color.Black) }
        Box(
            Modifier.weight((100 - a).toFloat().coerceAtLeast(.01f)).height(20.dp)
                .background(C.p2.copy(alpha = .72f)),
            contentAlignment = Alignment.Center
        ) { Text("${100 - a}%", style = T.tag.copy(fontSize = 7.sp), color = Color.Black) }
    }
}

@Composable
private fun StatCompare(label: String, a: Int, b: Int) {
    StatCompare(label, "$a", "$b")
}

@Composable
private fun StatCompare(label: String, a: String, b: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(a, style = T.bodyBold.copy(fontSize = 12.sp), color = C.p1, modifier = Modifier.width(42.dp))
        Text(
            label.uppercase(),
            style = T.tag.copy(fontSize = 7.sp, letterSpacing = 1.1.sp),
            color = C.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
        Text(
            b,
            style = T.bodyBold.copy(fontSize = 12.sp),
            color = C.p2,
            textAlign = TextAlign.End,
            modifier = Modifier.width(42.dp)
        )
    }
}

@Composable
private fun ShootoutPanel() {
    Glass(Modifier.fillMaxWidth()) {
        Text(
            "PENALTY SHOOTOUT",
            style = T.sub,
            color = C.gold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${Match.penScore[0]}",
                style = T.hero.copy(fontSize = 46.sp),
                color = C.p1,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Text("PENS", style = T.tag, color = C.dim)
            Text(
                "${Match.penScore[1]}",
                style = T.hero.copy(fontSize = 46.sp),
                color = C.p2,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
        }
        Text(
            "KICKS TAKEN  ${Match.penTaken[0]} — ${Match.penTaken[1]}",
            style = T.tag.copy(fontSize = 8.sp),
            color = C.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Match.penLog.take(10).forEach { line ->
            Text(
                line,
                style = T.body.copy(fontSize = 12.sp),
                color = C.text2,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp)
            )
        }
        if (Match.penLast.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                Match.penLast,
                style = T.title.copy(fontSize = 20.sp),
                color = C.gold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/* ===================================================================== */
/*                                RESULT                                 */
/* ===================================================================== */

@Composable
fun ResultScreen() {
    val ctx = LocalContext.current
    val played = Game.matchPlayed
    val w = if (played) Match.win else -1
    val seriesWinner = if (Game.mode == Mode.BO3) {
        when {
            Game.seriesWins[0] >= 2 -> 0
            Game.seriesWins[1] >= 2 -> 1
            else -> -1
        }
    } else -1
    val fin = if (seriesWinner >= 0) seriesWinner else w
    var view by remember { mutableStateOf(if (w >= 0) w else 0) }
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }

    Box(Modifier.fillMaxSize()) {
        AppBg("result")
        DdPage("result") {
            Header(
                when {
                    seriesWinner >= 0 -> "SERIES COMPLETE"
                    played -> "FULL TIME"
                    else -> "SQUADS READY"
                },
                Game.mode.title,
                onBack = { Game.home() }
            )

            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    when {
                        seriesWinner >= 0 -> "${Game.names[seriesWinner].uppercase()} WINS THE SERIES!"
                        played && w >= 0 -> "${Game.names[w].uppercase()} WINS!"
                        played -> "DRAW"
                        else -> "TALE OF THE TAPE"
                    },
                    style = T.hero.copy(fontSize = 28.sp),
                    color = if (fin >= 0) C.gold else C.muted,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    if (played) {
                        "${Match.score[0]} - ${Match.score[1]}" +
                            if (Match.penScore[0] + Match.penScore[1] > 0)
                                "   (${Match.penScore[0]}-${Match.penScore[1]} PENS)" else ""
                    } else {
                        "OVR  ${Game.total(0)} - ${Game.total(1)}"
                    },
                    style = T.hero.copy(fontSize = 30.sp),
                    color = C.text,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                if (Game.mode == Mode.BO3) {
                    Text(
                        "SERIES  ${Game.seriesWins[0]} - ${Game.seriesWins[1]}",
                        style = T.tag.copy(fontSize = 9.sp, letterSpacing = 1.4.sp),
                        color = C.gold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (played && Match.mvp.isNotBlank()) {
                    Text(
                        "MVP  ${Match.mvp}",
                        style = T.tag.copy(fontSize = 9.sp, letterSpacing = 1.2.sp),
                        color = C.teal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                ResultTeamCard(0, view == 0, Modifier.weight(1f)) { view = 0 }
                ResultTeamCard(1, view == 1, Modifier.weight(1f)) { view = 1 }
            }

            if (Game.mode == Mode.A) {
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    AuctionTotal(0, Modifier.weight(1f))
                    AuctionTotal(1, Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(10.dp))
            Pitch(
                formation = Game.formations[view],
                lineup = Game.lineups[view],
                valid = emptyList(),
                onSlot = {},
                teamColor = C.player(view),
                modifier = Modifier.fillMaxWidth().height(340.dp),
                interactive = false
            )

            Spacer(Modifier.height(10.dp))
            ModeStats(view)

            Spacer(Modifier.height(14.dp))
            if (!played) {
                DdBtn(
                    "⚽ PLAY MATCH",
                    { Match.start() },
                    Modifier.fillMaxWidth(),
                    height = 56.dp,
                    fontSize = 24.sp,
                    shine = true
                )
            } else {
                if (Game.mode == Mode.BO3 && !Game.seriesOver()) {
                    DdBtn(
                        "NEXT SERIES GAME",
                        { Game.nextSeriesGame() },
                        Modifier.fillMaxWidth(),
                        kind = BtnKind.PRIMARY,
                        height = 50.dp,
                        fontSize = 18.sp,
                        shine = true
                    )
                    Spacer(Modifier.height(7.dp))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    GhostBtn("REMATCH", {
                        if (Game.mode == Mode.BO3) {
                            Game.seriesWins[0] = 0
                            Game.seriesWins[1] = 0
                        }
                        Game.rematch()
                    }, Modifier.weight(1f), fontSize = 12.sp)
                    GhostBtn("SHARE", { Game.copyShare(ctx) }, Modifier.weight(1f), fontSize = 12.sp)
                    GhostBtn("HOME", { Game.home() }, Modifier.weight(1f), fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
        }
        if (played && fin >= 0 && shown) Confetti(true)
    }
}

@Composable
private fun ResultTeamCard(t: Int, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val col = C.player(t)
    Column(
        modifier
            .clip(R14)
            .background(
                if (selected) Brush.verticalGradient(listOf(C.panel.copy(alpha = .95f), C.bg2))
                else Brush.verticalGradient(listOf(C.panel.copy(alpha = .45f), C.bg2.copy(alpha = .8f)))
            )
            .border(if (selected) 1.5.dp else 1.dp, if (selected) col else C.line.copy(alpha = .7f), R14)
            .clickable { onClick() }
            .padding(9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                Game.names[t],
                style = T.bodyBold.copy(fontSize = 12.sp),
                color = if (selected) C.text else C.muted,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(Game.formations[t], style = T.tag.copy(fontSize = 7.sp), color = C.dim)
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text("${Game.total(t)}", style = T.hero.copy(fontSize = 30.sp), color = col)
            Spacer(Modifier.width(4.dp))
            Text(
                "${Game.lineups[t].count { it != null }}/11",
                style = T.tag.copy(fontSize = 8.sp),
                color = C.dim,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
    }
}

@Composable
private fun AuctionTotal(t: Int, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(R12)
            .background(C.bg2.copy(alpha = .8f))
            .border(1.dp, C.lineSoft, R12)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("SPENT / LEFT", style = T.tag.copy(fontSize = 7.sp), color = C.dim)
        Text(
            "${com.draftduel.game.Auc.spentTotal[t]}M / ${com.draftduel.game.Auc.budgets[t]}M",
            style = T.btn.copy(fontSize = 14.sp),
            color = C.player(t)
        )
    }
}

@Composable
private fun ModeStats(t: Int) {
    val lines = mutableListOf<String>()
    if (Game.mode == Mode.CHEM) lines += "CHEMISTRY ${Game.chem(0)} - ${Game.chem(1)}"
    if (Game.mode == Mode.SALARY) lines += "SALARY ${Game.spent[0]}/${Game.budget[0]}M  -  ${Game.spent[1]}/${Game.budget[1]}M"
    if (Game.mode == Mode.LEGENDS) lines += "PLAYER 2 +4 OVR HANDICAP"
    if (Game.mode == Mode.ERA) lines += "ERA ${Game.era}s"
    if (Game.mode == Mode.BO3) lines += "BEST OF 3  •  ${Game.seriesWins[0]} - ${Game.seriesWins[1]}"
    if (lines.isEmpty()) return
    Glass(Modifier.fillMaxWidth()) {
        lines.forEach { line ->
            Text(
                line,
                style = T.tag.copy(fontSize = 9.sp, letterSpacing = 1.1.sp),
                color = C.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
            )
        }
    }
}
