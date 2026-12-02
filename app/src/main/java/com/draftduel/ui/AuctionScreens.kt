package com.draftduel.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.draftduel.data.Db
import com.draftduel.game.Auc
import com.draftduel.game.AucMode
import com.draftduel.game.Game
import com.draftduel.game.Scr

/* ------------------------------------------------------------ AUC SETUP */

@Composable
fun AucSetupScreen() {
    Screen("auction") {
        TopBar("Auction Setup", onBack = { Game.back() })
        Text("Choose the auction format, budget and squad size.", style = T.tiny)
        Spacer(Modifier.height(10.dp))

        AucMode.entries.toList().chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { m ->
                    val sel = Auc.setup == m
                    Column(
                        Modifier.weight(1f).padding(bottom = 8.dp).clip(R16)
                            .background(if (sel) C.gold.copy(alpha = 0.14f) else C.panel.copy(alpha = 0.72f))
                            .border(2.dp, if (sel) C.gold else C.line, R16)
                            .clickable { Auc.setMode(m) }
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(m.icon, fontSize = 18.sp)
                            Spacer(Modifier.width(6.dp))
                            Text(m.title, style = T.bodyBold.copy(fontSize = 13.sp, color = if (sel) C.gold else C.text))
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(m.desc, style = T.tag.copy(fontSize = 8.sp), maxLines = 2)
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(4.dp))
        Glass(Modifier.fillMaxWidth()) {
            SectionTitle("Rules")
            Auc.setup.rules.forEach { r ->
                Text("• $r", style = T.body.copy(fontSize = 13.sp))
            }
        }

        Spacer(Modifier.height(10.dp))
        Glass(Modifier.fillMaxWidth()) {
            SectionTitle("Budget per player")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Stepper("−") { Auc.setBudgetValue(Auc.budget - 10) }
                Text(Db.eur(Auc.budget), style = T.hero.copy(fontSize = 30.sp), modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                Stepper("+") { Auc.setBudgetValue(Auc.budget + 10) }
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(100, 150, 200, 300, 500).forEach { v ->
                    Box(
                        Modifier.weight(1f).clip(CircleShape)
                            .background(if (Auc.budget == v) C.gold else C.panel2)
                            .clickable { Auc.setBudgetValue(v) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$v", style = T.bodyBold.copy(fontSize = 13.sp, color = if (Auc.budget == v) Color.Black else C.muted))
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Glass(Modifier.fillMaxWidth()) {
            SectionTitle("Players per team")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(3, 5, 7, 9, 11).forEach { v ->
                    Box(
                        Modifier.weight(1f).clip(R12)
                            .background(if (Auc.perTeam == v) C.gold else C.panel2)
                            .clickable { Auc.setPer(v) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$v", style = T.bodyBold.copy(fontSize = 15.sp, color = if (Auc.perTeam == v) Color.Black else C.muted))
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "≈ ${Db.eur(Auc.budget / Auc.perTeam)} per player • keep 1M for every empty slot",
                style = T.tiny
            )
        }

        Spacer(Modifier.height(12.dp))
        DdBtn("Start Auction", { Auc.start() }, Modifier.fillMaxWidth())
    }
}

@Composable
private fun Stepper(text: String, onClick: () -> Unit) {
    Box(
        Modifier.size(42.dp).clip(CircleShape).background(C.panel2)
            .border(1.dp, C.line, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) { Text(text, style = T.title.copy(fontSize = 22.sp)) }
}

/* ----------------------------------------------------------- LIVE AUCTION */

@Composable
fun AuctionScreen() {
    val lot = Auc.lot
    if (lot == null) {
        Screen("auction") {
            TopBar("Auction", onBack = { Game.home() })
            Text("Preparing lots…", style = T.tiny)
        }
        return
    }
    val mode = Auc.setup
    Screen("auction") {
        TopBar("LOT ${Auc.lotNo}", onBack = { Game.home() }, right = {
            Pill(mode.title, bg = C.gold.copy(alpha = 0.16f), fg = C.gold)
        })

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (t in 0..1) {
                val col = if (t == 0) C.p1 else C.p2
                Column(
                    Modifier.weight(1f).clip(R12).background(C.panel.copy(alpha = 0.8f))
                        .border(1.dp, if (lot.turn == t) col else C.line, R12).padding(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(Game.names[t], style = T.bodyBold.copy(fontSize = 11.sp, color = col), modifier = Modifier.weight(1f))
                        Text("${Auc.counts[t]}/${Auc.n}", style = T.tag.copy(fontSize = 8.sp))
                    }
                    Text(Db.eur(Auc.budgets[t]), style = T.title.copy(fontSize = 18.sp))
                    ProgressBar(
                        if (Auc.budget > 0) Auc.budgets[t].toFloat() / Auc.budget else 0f,
                        color = col, height = 4.dp
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PlayerCard(
                    lot.p,
                    width = 168.dp,
                    hidden = lot.mystery
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Pill(Db.tier(lot.p.ovr), bg = C.panel2, fg = C.gold)
                    if (lot.hot) Pill("🔥 HOT +4", bg = C.red.copy(alpha = 0.2f), fg = C.red)
                    if (lot.mystery) Pill("MYSTERY", bg = C.blue2.copy(alpha = 0.3f), fg = C.blue)
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    if (lot.mystery) "??? • ???" else "${lot.p.teamName} ${lot.p.year}",
                    style = T.tag, textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        Glass(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("CURRENT BID", style = T.tag)
                    Text(
                        if (lot.bid > 0) Db.eur(lot.bid) else "—",
                        style = T.hero.copy(fontSize = 30.sp, color = C.gold)
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("BASE ${Db.eur(lot.base)}", style = T.tag)
                    Text(
                        when {
                            lot.leader >= 0 -> "Leader: ${Game.names[lot.leader]}"
                            else -> "${Game.names[lot.turn]}'s turn"
                        },
                        style = T.bodyBold.copy(fontSize = 12.sp, color = if (lot.leader >= 0) C.gold else C.text)
                    )
                }
            }
            if (lot.hist.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    lot.hist.forEach { (t, v) ->
                        Pill(
                            if (v < 0) "P${t + 1} PASS" else "P${t + 1} ${Db.eur(v)}",
                            bg = if (v < 0) C.panel2 else (if (t == 0) C.p1 else C.p2).copy(alpha = 0.18f),
                            fg = if (v < 0) C.muted else (if (t == 0) C.p1 else C.p2)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        when (mode) {
            AucMode.SEALED -> SealedPanel()
            AucMode.DUTCH -> DutchPanel()
            else -> ClassicPanel()
        }

        if (mode == AucMode.POWER) {
            Spacer(Modifier.height(8.dp))
            Glass(Modifier.fillMaxWidth()) {
                SectionTitle("Power cards • ${Game.names[lot.turn]}")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PowerBtn("⚡ SNATCH", lot.snatch[lot.turn], Modifier.weight(1f)) { Auc.useSnatch(lot.turn) }
                    PowerBtn("½ HALF", !lot.half[lot.turn], Modifier.weight(1f)) { Auc.useHalf(lot.turn) }
                    PowerBtn("🧨 TAX", lot.tax[lot.turn], Modifier.weight(1f)) { Auc.useTax(lot.turn) }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ClassicPanel() {
    val lot = Auc.lot ?: return
    val t = lot.turn
    val col = if (t == 0) C.p1 else C.p2
    val next = if (lot.bid > 0) lot.bid + 2 else lot.base
    Glass(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("${Game.names[t]}'s move", style = T.bodyBold.copy(fontSize = 13.sp, color = col), modifier = Modifier.weight(1f))
            Text("max ${Db.eur(Auc.maxBid(t))}", style = T.tag)
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DdBtn("+2", { Auc.bid(next) }, Modifier.weight(1f), fontSize = 15.sp, paddingV = 12.dp)
            DdBtn("+5", { Auc.bid(if (lot.bid > 0) lot.bid + 5 else lot.base + 5) }, Modifier.weight(1f), fontSize = 15.sp, paddingV = 12.dp)
            DdBtn("+10", { Auc.bid(if (lot.bid > 0) lot.bid + 10 else lot.base + 10) }, Modifier.weight(1f), fontSize = 15.sp, paddingV = 12.dp)
            DdBtn("MAX", { Auc.bid(Auc.maxBid(t)) }, Modifier.weight(1f), bg = C.blue2, fg = Color.White, fontSize = 15.sp, paddingV = 12.dp)
        }
        Spacer(Modifier.height(6.dp))
        DdBtn(
            if (lot.leader >= 0) "PASS → SELL" else "PASS",
            { Auc.pass() },
            Modifier.fillMaxWidth(),
            bg = C.panel2, fg = C.text, fontSize = 15.sp
        )
    }
}

@Composable
private fun SealedPanel() {
    val lot = Auc.lot ?: return
    val mode = Auc.setup
    if (mode != AucMode.SEALED) return
    Glass(Modifier.fillMaxWidth()) {
        when (lot.sbStage) {
            0 -> {
                val t = lot.sbTurn
                val col = if (t == 0) C.p1 else C.p2
                Text("${Game.names[t]} — SECRET BID", style = T.bodyBold.copy(fontSize = 14.sp, color = col))
                Text("Other manager, look away.", style = T.tiny)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Stepper("−") { Auc.sealedAdjust(-5) }
                    Text(Db.eur(lot.cv), style = T.hero.copy(fontSize = 30.sp), modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Stepper("+") { Auc.sealedAdjust(5) }
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GhostBtn("Max", { Auc.sealedSetMax() }, Modifier.weight(1f))
                    DdBtn("LOCK", { Auc.sealedLock(false) }, Modifier.weight(1.4f), fontSize = 15.sp)
                    GhostBtn("Pass", { Auc.sealedLock(true) }, Modifier.weight(1f))
                }
            }
            1 -> {
                val t = lot.sbTurn
                Text("PASS THE PHONE", style = T.sub)
                Text("${Game.names[t]}, it's your turn to bid.", style = T.title.copy(fontSize = 20.sp))
                Spacer(Modifier.height(8.dp))
                DdBtn("I'm ${Game.names[t]} → continue", { Auc.sealedReady() }, Modifier.fillMaxWidth(), bg = C.blue2, fg = Color.White)
            }
            else -> {
                Text("BOTH BIDS LOCKED", style = T.sub)
                Text("Reveal the sealed bids.", style = T.tiny)
                Spacer(Modifier.height(8.dp))
                DdBtn("REVEAL", { Auc.sealedResolve() }, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun DutchPanel() {
    val lot = Auc.lot ?: return
    if (Auc.setup != AucMode.DUTCH) return
    Glass(Modifier.fillMaxWidth()) {
        Text("DROPPING PRICE", style = T.tag)
        Text(Db.eur(lot.px), style = T.hero.copy(fontSize = 40.sp, color = C.gold))
        Spacer(Modifier.height(4.dp))
        ProgressBar(
            if (lot.start > lot.base) (lot.px - lot.base).toFloat() / (lot.start - lot.base) else 0f,
            color = C.gold
        )
        Spacer(Modifier.height(4.dp))
        Text("Starts ${Db.eur(lot.start)} • drops to base ${Db.eur(lot.base)}", style = T.tiny)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (t in 0..1) {
                val col = if (t == 0) C.p1 else C.p2
                DdBtn(
                    "BUY P${t + 1}",
                    { Auc.dutchBuy(t) },
                    Modifier.weight(1f),
                    bg = col,
                    fg = if (t == 0) Color.Black else Color.White,
                    enabled = Auc.canBuy(t, lot.p) && lot.px <= Auc.maxBid(t),
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
private fun PowerBtn(label: String, enabled: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.clip(R12)
            .background(if (enabled) C.panel2 else C.panel.copy(alpha = 0.3f))
            .border(1.dp, if (enabled) C.gold.copy(alpha = 0.5f) else C.line, R12)
            .clickable(enabled = enabled) { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = T.tag.copy(fontSize = 9.sp, color = if (enabled) C.text else C.muted))
    }
}

/* -------------------------------------------------------------- SOLD LOT */

@Composable
fun SoldScreen() {
    val info = Auc.soldInfo
    var show by remember(info) { mutableStateOf(false) }
    LaunchedEffect(info) { show = true }
    Screen("result") {
        TopBar("Lot Result", onBack = { Game.home() })
        if (info == null) {
            Text("…", style = T.tiny)
        } else {
            val sold = info.team >= 0
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            AnimatedVisibility(
                visible = show,
                enter = scaleIn(initialScale = 1.9f) + fadeIn(tween(150))
            ) {
                Text(
                    if (sold) "SOLD!" else "UNSOLD",
                    style = T.hero.copy(
                        fontSize = 52.sp,
                        color = if (sold) C.gold else C.muted
                    )
                )
            }
            Spacer(Modifier.height(8.dp))
            AnimatedVisibility(
                visible = show,
                enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.82f)
            ) {
                PlayerCard(info.player, width = 180.dp)
            }
            Spacer(Modifier.height(10.dp))
            if (sold) {
                Text(
                    "${Game.names[info.team].uppercase()} • ${Db.eur(info.price)}",
                    style = T.title.copy(fontSize = 20.sp, color = if (info.team == 0) C.p1 else C.p2)
                )
            } else {
                Text("No buyer for this lot", style = T.title.copy(fontSize = 18.sp, color = C.muted))
            }
            Spacer(Modifier.height(4.dp))
            if (info.hot) Text("🔥 HOT lot applied: +4 OVR", style = T.tag.copy(color = C.red))
            if (info.half) Text("½ HALF PRICE power used", style = T.tag.copy(color = C.blue))
            if (info.mystery) Text("🎁 Mystery player revealed", style = T.tag.copy(color = C.gold))
            info.sealedBids?.let { (b0, b1) ->
                Text("Sealed bids — P1 ${Db.eur(b0)} • P2 ${Db.eur(b1)}", style = T.tiny)
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (t in 0..1) {
                Column(Modifier.weight(1f).clip(R16).background(C.panel.copy(alpha = 0.8f)).padding(10.dp)) {
                    Text(Game.names[t], style = T.tag)
                    Text(Db.eur(Auc.budgets[t]), style = T.bodyBold.copy(color = if (t == 0) C.p1 else C.p2))
                    Text("${Auc.counts[t]}/${Auc.n} players", style = T.tag.copy(fontSize = 8.sp))
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        DdBtn(
            if (Auc.counts[0] >= Auc.n && Auc.counts[1] >= Auc.n) "Finish Auction" else "Next Lot →",
            { Auc.next() },
            Modifier.fillMaxWidth()
        )
        }
    }
}
