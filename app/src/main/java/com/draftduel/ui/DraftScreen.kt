package com.draftduel.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.draftduel.data.Db
import com.draftduel.data.Player
import com.draftduel.game.Game
import com.draftduel.game.Mode

/* ===================================================================== */
/*                              DRAFT SCREEN                             */
/* ===================================================================== */

@Composable
fun DraftScreen() {
    val turn = Game.turn
    val accent = C.player(turn)
    var sheetOpen by remember { mutableStateOf(Game.pack != null) }
    var query by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(Game.pack) {
        if (Game.pack != null) {
            sheetOpen = true
            query = ""
            runCatching { listState.scrollToItem(0) }
        }
    }
    LaunchedEffect(Game.selected) {
        if (Game.selected != null) sheetOpen = false
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val sheetH = (maxHeight * .55f).coerceIn(220.dp, 430.dp)
        Box(Modifier.fillMaxSize()) {
            AppBg("draft")
            Column(
                Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = AppWidth)
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 11.dp)
                    .padding(top = 5.dp, bottom = 6.dp)
            ) {
                DraftTopBar()
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DraftScoreCard(0, turn == 0, Modifier.weight(1f))
                    DraftScoreCard(1, turn == 1, Modifier.weight(1f))
                }
                Spacer(Modifier.height(6.dp))
                ModeStrip()
                Spacer(Modifier.height(6.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Reel(
                        label = "TEAM",
                        value = Game.reelTeam,
                        top = Color(0xFFFEF08A),
                        bottom = Color(0xFFCA8A04),
                        fg = Color.Black,
                        modifier = Modifier.weight(1f),
                        spinning = Game.spinning
                    )
                    Reel(
                        label = "ERA",
                        value = Game.reelEra,
                        top = Color(0xFF93C5FD),
                        bottom = Color(0xFF1D4ED8),
                        fg = Color.White,
                        modifier = Modifier.weight(1f),
                        spinning = Game.spinning
                    )
                }
                Spacer(Modifier.height(6.dp))

                if (Game.pack == null) {
                    DdBtn(
                        if (Game.spinning) "SPINNING…" else "SPIN",
                        { Game.spin() },
                        Modifier.fillMaxWidth(),
                        kind = BtnKind.PRIMARY,
                        enabled = !Game.spinning,
                        height = 50.dp,
                        fontSize = 24.sp,
                        shine = !Game.spinning
                    )
                } else {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DdBtn(
                            "↻ RE-SPIN ${Game.rerolls[turn]}",
                            { Game.spin(true) },
                            Modifier.weight(1f),
                            kind = BtnKind.GHOST,
                            enabled = Game.rerolls[turn] > 0 && !Game.spinning,
                            height = 40.dp,
                            fontSize = 12.sp
                        )
                        if (Game.selected != null) {
                            DdBtn(
                                "CHANGE PLAYER",
                                { Game.selected = null; sheetOpen = true },
                                Modifier.weight(1f),
                                kind = BtnKind.SECONDARY,
                                height = 40.dp,
                                fontSize = 12.sp
                            )
                        } else {
                            DdBtn(
                                "PLAYER LIST ▴",
                                { sheetOpen = !sheetOpen },
                                Modifier.weight(1f),
                                kind = BtnKind.SECONDARY,
                                height = 40.dp,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Text(
                    when {
                        Game.selected != null -> "TAP A GLOWING SLOT  •  ${Game.selected?.name?.uppercase()}"
                        Game.pack != null -> "PICK A PLAYER, THEN TAP A SLOT"
                        else -> "SPIN TO REVEAL A SQUAD"
                    },
                    style = T.tag.copy(fontSize = 8.sp, letterSpacing = 1.4.sp),
                    color = if (Game.selected != null) C.cyan else C.muted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                )

                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Pitch(
                        formation = Game.formations[turn],
                        lineup = Game.lineups[turn],
                        valid = Game.validSlotsFor(Game.selected),
                        onSlot = { i ->
                            if (Game.selected != null) {
                                Game.placeAt(i)
                            } else if (Game.pack != null) {
                                sheetOpen = true
                            }
                        },
                        teamColor = accent,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (Game.mode == Mode.SPEED) {
                    Spacer(Modifier.height(4.dp))
                    ProgressBar(
                        (Game.speedLeft / 12.0).toFloat().coerceIn(0f, 1f),
                        color = if (Game.speedLeft < 4) C.red else C.gold,
                        height = 5.dp
                    )
                }
                Spacer(Modifier.height(3.dp))
            }

            AnimatedVisibility(
                visible = sheetOpen && Game.pack != null,
                enter = slideInVertically(tween(300)) { it } + fadeIn(tween(180)),
                exit = slideOutVertically(tween(230)) { it } + fadeOut(tween(160)),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                DraftSheet(
                    modifier = Modifier
                        .widthIn(max = AppWidth)
                        .fillMaxWidth()
                        .height(sheetH)
                        .imePadding(),
                    query = query,
                    onQuery = { query = it },
                    onClose = { sheetOpen = false },
                    listState = listState
                )
            }

            AnimatedVisibility(
                visible = !sheetOpen && Game.pack != null,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(120)),
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 14.dp)
            ) {
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(Color(0xFFFFE45C), Color(0xFFF5A300))))
                        .clickable { sheetOpen = true }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        "PICK PLAYER ▴",
                        style = T.btn.copy(fontSize = 15.sp),
                        color = Color(0xFF111111)
                    )
                }
            }
        }
    }
}

@Composable
private fun DraftTopBar() {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(34.dp).clip(R10).background(C.panel.copy(alpha = .8f))
                .border(1.dp, C.line, R10)
                .clickable { Game.home() },
            contentAlignment = Alignment.Center
        ) { Text("✕", fontSize = 14.sp, color = C.text2) }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "${Game.names[Game.turn].uppercase()}'S TURN",
                style = T.big.copy(fontSize = 18.sp),
                color = C.player(Game.turn),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "ROUND ${Game.round}/11  •  ${Game.mode.title}",
                style = T.tag.copy(fontSize = 7.sp, letterSpacing = 1.3.sp),
                color = C.muted
            )
        }
        Text("DRAFT", style = T.hero.copy(fontSize = 24.sp), color = C.gold)
    }
}

@Composable
private fun DraftScoreCard(t: Int, active: Boolean, modifier: Modifier = Modifier) {
    val col = C.player(t)
    Column(
        modifier
            .clip(R12)
            .background(
                if (active) Brush.verticalGradient(listOf(C.panel.copy(alpha = .95f), C.bg2))
                else Brush.verticalGradient(listOf(C.panel.copy(alpha = .45f), C.bg2.copy(alpha = .75f)))
            )
            .border(if (active) 1.5.dp else 1.dp, if (active) col else C.line.copy(alpha = .7f), R12)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                Game.names[t],
                style = T.bodyBold.copy(fontSize = 12.sp),
                color = if (active) C.text else C.muted,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                Game.formations[t],
                style = T.tag.copy(fontSize = 7.sp),
                color = C.dim
            )
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                "${Game.total(t)}",
                style = T.hero.copy(fontSize = 27.sp),
                color = col
            )
            Spacer(Modifier.width(5.dp))
            Text(
                "${Game.lineups[t].count { it != null }}/11",
                style = T.tag.copy(fontSize = 8.sp),
                color = C.dim,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Spacer(Modifier.weight(1f))
            Text(
                modeExtra(t),
                style = T.tag.copy(fontSize = 7.sp),
                color = col,
                textAlign = TextAlign.End,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
    }
}

private fun modeExtra(t: Int): String = when (Game.mode) {
    Mode.SALARY -> "${Game.spent[t]}/${Game.budget[t]}M"
    Mode.CHEM -> "CHEM ${Game.chem(t)}"
    Mode.BO3 -> "SERIES ${Game.seriesWins[t]}"
    Mode.LEGENDS -> if (t == 1) "+4 HANDICAP" else "CHAMPIONS"
    else -> ""
}

@Composable
private fun ModeStrip() {
    val text = when (Game.mode) {
        Mode.SALARY -> "SALARY CAP  •  ${Game.budget[Game.turn] - Game.spent[Game.turn]}M LEFT"
        Mode.CHEM -> "CHEMISTRY  •  ${Game.chem(Game.turn)} BONUS"
        Mode.SPEED -> "TIME LEFT  •  ${"%.1f".format(Game.speedLeft)}s"
        Mode.LEGENDS -> "PLAYER 2 GETS +4 OVR HANDICAP"
        Mode.ERA -> "ERA ${Game.era}s ONLY"
        Mode.BO3 -> "BEST OF 3  •  ${Game.seriesWins[0]} - ${Game.seriesWins[1]}"
        Mode.BLIND -> "STATS HIDDEN UNTIL PICKED"
        Mode.MYSTERY -> "TWIST  •  ${Game.mysteryTwist.ifBlank { "RANDOM" }.uppercase()}"
        else -> return
    }
    Box(
        Modifier.fillMaxWidth()
            .clip(R10)
            .background(C.panel.copy(alpha = .55f))
            .border(1.dp, C.line.copy(alpha = .7f), R10)
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            style = T.tag.copy(fontSize = 8.sp, letterSpacing = 1.2.sp),
            color = if (Game.mode == Mode.SPEED && Game.speedLeft < 4) C.red else C.muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/* ===================================================================== */
/*                             PLAYER SHEET                              */
/* ===================================================================== */

@Composable
private fun DraftSheet(
    modifier: Modifier,
    query: String,
    onQuery: (String) -> Unit,
    onClose: () -> Unit,
    listState: androidx.compose.foundation.lazy.LazyListState
) {
    val pack = Game.pack ?: return
    val all = Game.packPlayers
        .filter { p ->
            when (Game.tab) {
                "GK" -> p.pos == "GK"
                "DEF" -> p.pos in listOf("CB", "LB", "RB", "DF")
                "MID" -> p.pos in listOf("DM", "CM", "AM", "LM", "RM", "MF")
                "FWD" -> p.pos in listOf("ST", "LW", "RW", "FW")
                else -> true
            }
        }
        .filter { p -> query.isBlank() || p.name.contains(query, true) || p.pos.contains(query, true) }
        .sortedByDescending { it.ovr }

    Column(
        modifier
            .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF040914))))
            .border(1.dp, C.blue.copy(alpha = .5f), RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            .padding(horizontal = 12.dp)
            .padding(top = 6.dp, bottom = 8.dp)
    ) {
        Box(
            Modifier.align(Alignment.CenterHorizontally).width(42.dp).height(4.dp)
                .clip(CircleShape).background(C.muted.copy(alpha = .5f))
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("PICK ONE", style = T.tag.copy(fontSize = 7.sp, letterSpacing = 1.7.sp), color = C.gold)
                Text(
                    "${if (pack.club) "🏟" else Db.flag(pack.code)} ${pack.name}  •  ${pack.year}",
                    style = T.big.copy(fontSize = 17.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                Modifier.size(30.dp).clip(R10).background(C.panel2)
                    .clickable { onClose() },
                contentAlignment = Alignment.Center
            ) { Text("▾", fontSize = 14.sp, color = C.text2) }
        }
        Spacer(Modifier.height(5.dp))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            listOf("ALL", "GK", "DEF", "MID", "FWD").forEach { t ->
                Chip(t, Game.tab == t, onClick = { Game.tab = t })
            }
        }
        Spacer(Modifier.height(6.dp))
        DdInput(
            query,
            onQuery,
            "Search players…",
            fontSize = 13.sp,
            minHeight = 38.dp
        )
        Spacer(Modifier.height(6.dp))

        if (all.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        if (Game.packPlayers.isEmpty()) "NO PLAYERS AVAILABLE" else "NO MATCHES",
                        style = T.big.copy(fontSize = 18.sp),
                        color = C.muted
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Try another filter or re-spin.",
                        style = T.tiny.copy(fontSize = 10.sp),
                        color = C.dim
                    )
                    Spacer(Modifier.height(8.dp))
                    DdBtn(
                        "RE-SPIN ${Game.rerolls[Game.turn]}",
                        { Game.spin(true) },
                        Modifier.widthIn(max = 220.dp),
                        kind = BtnKind.PRIMARY,
                        enabled = Game.rerolls[Game.turn] > 0,
                        height = 42.dp,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(all, key = { it.id }) { p -> PickRow(p) }
            }
        }
    }
}

@Composable
private fun PickRow(p: Player) {
    val blind = Game.mode == Mode.BLIND
    val slots = Game.validSlotsFor(p)
    val usable = slots.isNotEmpty()
    val price = if (Game.mode == Mode.SALARY) Db.salaryPrice(p.ovr) else 0
    val over = price > 0 && Game.spent[Game.turn] + price > Game.budget[Game.turn]

    Row(
        Modifier
            .fillMaxWidth()
            .clip(R10)
            .background(C.panel.copy(alpha = if (usable) .68f else .28f))
            .border(1.dp, C.line.copy(alpha = .55f), R10)
            .clickable(enabled = usable) { Game.selectPlayer(p) }
            .padding(vertical = 6.dp, horizontal = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.width(3.dp).height(30.dp).clip(CircleShape)
                .background(if (usable) posColor(p.pos) else C.dim)
        )
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (blind) "HIDDEN PLAYER" else p.name,
                style = T.bodyBold.copy(fontSize = 14.sp),
                color = if (usable) C.text else C.dim,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    p.pos,
                    style = T.tag.copy(fontSize = 8.sp),
                    color = posColor(p.pos)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    if (blind) "??? • ???" else "${p.teamCode}  •  ${p.year}",
                    style = T.tag.copy(fontSize = 7.sp),
                    color = C.dim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (over) {
                    Spacer(Modifier.width(5.dp))
                    Badge("OVER CAP", C.red)
                }
            }
        }
        if (!usable) {
            Badge("NO SLOT", C.dim)
            Spacer(Modifier.width(5.dp))
        }
        Text(
            if (blind) "?" else "${p.ovr}",
            style = T.num.copy(fontSize = 22.sp),
            color = if (!usable) C.dim else if (p.ovr >= 88) C.gold else C.text
        )
        if (price > 0) {
            Spacer(Modifier.width(5.dp))
            Text(
                "${price}M",
                style = T.tag.copy(fontSize = 8.sp),
                color = if (over) C.red else C.green
            )
        }
    }
}
