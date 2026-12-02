package com.draftduel.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.draftduel.data.Db
import com.draftduel.data.Player
import com.draftduel.game.Auc
import com.draftduel.game.AucMode
import com.draftduel.game.Game
import com.draftduel.game.Scr

/* ===================================================================== */
/*                             AUCTION SETUP                             */
/* ===================================================================== */

@Composable
fun AucSetupScreen() {
    DdPage("auction") {
        Header("AUCTION", "SET UP YOUR BIDDING WAR", onBack = { Game.back() })

        Text("FORMAT", style = T.tag.copy(fontSize = 8.sp, letterSpacing = 1.7.sp), color = C.dim)
        Spacer(Modifier.height(6.dp))
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val cols = if (maxWidth > 560.dp) 3 else 2
            AucMode.entries.toList().chunked(cols).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { m ->
                        AuctionModeCard(m, Auc.setup == m, Modifier.weight(1f)) { Auc.setMode(m) }
                    }
                    repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(6.dp))
            }
        }

        Glass(Modifier.fillMaxWidth()) {
            SectionTitle(Auc.setup.title, "SELECTED")
            Auc.setup.rules.forEach { r ->
                Row(Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("•", style = T.bodyBold.copy(fontSize = 12.sp), color = C.gold)
                    Spacer(Modifier.width(6.dp))
                    Text(r, style = T.tiny.copy(fontSize = 10.sp), color = C.muted)
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        Glass(Modifier.fillMaxWidth()) {
            SectionTitle("BUDGET PER PLAYER", "MAX 200M")
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Stepper("−", { Auc.setBudgetValue(Auc.budget - 50) })
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${Auc.budget}M", style = T.hero.copy(fontSize = 38.sp), color = C.gold)
                    Text("STARTING BUDGET", style = T.tag.copy(fontSize = 7.sp), color = C.dim)
                }
                Stepper("+", { Auc.setBudgetValue(Auc.budget + 50) })
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf(100, 200, 300, 500).forEach { v ->
                    Chip("${v}M", Auc.budget == v, { Auc.setBudgetValue(v) }, Modifier.weight(1f))
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        Glass(Modifier.fillMaxWidth()) {
            SectionTitle("PLAYERS PER TEAM")
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Stepper("−", { Auc.setPer((Auc.perTeam - 1).coerceAtLeast(5)) })
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${Auc.perTeam}", style = T.hero.copy(fontSize = 34.sp))
                    Text("LOTS EACH", style = T.tag.copy(fontSize = 7.sp), color = C.dim)
                }
                Stepper("+", { Auc.setPer((Auc.perTeam + 1).coerceAtMost(11)) })
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "${Game.auctionPoolSize()} players in the pool  •  ${Auc.perTeam * 2} lots total",
                style = T.tag.copy(fontSize = 8.sp),
                color = C.dim,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(12.dp))
        DdBtn(
            "START AUCTION",
            { Auc.start() },
            Modifier.fillMaxWidth().widthIn(max = 320.dp).align(Alignment.CenterHorizontally),
            height = 56.dp,
            fontSize = 22.sp,
            shine = true
        )
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun AuctionModeCard(
    mode: AucMode,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier
            .clip(R14)
            .background(
                if (selected) Brush.verticalGradient(listOf(Color(0xFF3A2A05), Color(0xFF17130A)))
                else Brush.verticalGradient(listOf(C.panel.copy(alpha = .7f), C.bg2))
            )
            .border(if (selected) 1.5.dp else 1.dp, if (selected) C.gold else C.lineSoft, R14)
            .clickable { onClick() }
            .padding(9.dp)
    ) {
        Text(mode.icon, fontSize = 20.sp)
        Spacer(Modifier.height(3.dp))
        Text(
            mode.title,
            style = T.big.copy(fontSize = 15.sp),
            color = if (selected) C.gold else C.text,
            maxLines = 1
        )
        Text(
            mode.desc,
            style = T.tiny.copy(fontSize = 8.sp, lineHeight = 10.sp),
            color = C.muted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun Stepper(label: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(44.dp)
            .clip(R12)
            .background(Brush.verticalGradient(listOf(Color(0xFF2563EB), Color(0xFF0F1F58))))
            .border(1.dp, Color(0xFF60A5FA), R12)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = T.hero.copy(fontSize = 24.sp), color = Color.White)
    }
}

/* ===================================================================== */
/*                              AUCTION LIVE                             */
/* ===================================================================== */

@Composable
fun AuctionScreen() {
    when (Auc.setup) {
        AucMode.SEALED -> SealedAuction()
        AucMode.DUTCH -> DutchAuction()
        else -> ClassicAuction()
    }
}

@Composable
private fun ClassicAuction() {
    val lot = Auc.lot
    if (lot == null) {
        DdPage("auction") {
            Header("AUCTION", onBack = { Game.home() })
            EmptyNote("Preparing the next lot…")
        }
        return
    }
    val t = lot.turn
    val accent = C.player(t)
    val cur = if (lot.bid > 0) lot.bid else lot.base
    val maxBid = Auc.maxBid(t)
    val ops = if (lot.bid > 0) listOf(1, 2, 5, 10) else listOf(0, 2, 5, 10)

    DdPage("auction") {
        AuctionHead(accent)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BudgetBar(0, t, Modifier.weight(1f))
            BudgetBar(1, t, Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val cardW = if (maxWidth < 340.dp) 116.dp else 134.dp
            Row(verticalAlignment = Alignment.Top) {
                if (lot.mystery) MysteryLotCard(lot.p, cardW) else PlayerCard(lot.p, width = cardW, showStats = false)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Badge("${Db.tier(lot.p.ovr)} LOT", tierColor(lot.p.ovr))
                        if (lot.hot) Badge("🔥 HOT +4", Color(0xFFFB923C))
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        if (lot.bid > 0) "CURRENT BID" else "BASE PRICE",
                        style = T.tag.copy(fontSize = 7.sp, letterSpacing = 1.5.sp),
                        color = if (lot.hist.size >= 4) Color(0xFFFB923C) else C.muted
                    )
                    Text(
                        "$cur" + "M",
                        style = T.hero.copy(fontSize = 46.sp),
                        color = C.gold
                    )
                    Text(
                        if (lot.mystery) "${lot.p.pos}  •  ???  •  ???" else "${lot.p.teamName}  •  ${lot.p.year}",
                        style = T.bodyBold.copy(fontSize = 13.sp),
                        color = C.text2,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        if (lot.leader >= 0) "LEADING: ${Game.names[lot.leader].uppercase()}" else "NO BIDS YET",
                        style = T.tag.copy(fontSize = 7.sp, letterSpacing = 1.1.sp),
                        color = if (lot.leader >= 0) C.player(lot.leader) else C.dim,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "BASE ${lot.base}M  •  MIN NEXT ${if (lot.bid > 0) lot.bid + 1 else lot.base}M",
                        style = T.tag.copy(fontSize = 7.sp),
                        color = C.dim
                    )
                }
            }
        }
        Spacer(Modifier.height(9.dp))

        BidHistory(lot.hist)
        Spacer(Modifier.height(9.dp))

        Text(
            "${Game.names[t].uppercase()} TO BID  •  MAX ${maxBid}M",
            style = T.title.copy(fontSize = 19.sp),
            color = accent,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(7.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ops.forEach { step ->
                val value = if (step == 0) lot.base else cur + step
                BidButton(
                    top = if (step == 0) "OPEN" else "+$step",
                    value = "${value}M",
                    enabled = value <= maxBid,
                    accent = accent,
                    modifier = Modifier.weight(1f)
                ) { Auc.bid(value) }
            }
        }
        Spacer(Modifier.height(8.dp))

        Box(
            Modifier
                .fillMaxWidth()
                .clip(R14)
                .background(
                    if (lot.leader >= 0)
                        Brush.verticalGradient(listOf(Color(0xFFB91C1C), Color(0xFF450A0A)))
                    else
                        Brush.verticalGradient(listOf(C.panel2, C.bg2))
                )
                .border(1.dp, if (lot.leader >= 0) Color(0xFFFCA5A5) else C.lineSoft, R14)
                .clickable { Auc.pass() }
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (lot.leader >= 0) "PASS" else "PASS / SKIP",
                    style = T.btn.copy(fontSize = 17.sp),
                    color = if (lot.leader >= 0) Color.White else C.text2
                )
                Text(
                    if (lot.leader >= 0) "${Game.names[lot.leader]} wins for ${lot.bid}M" else "Skip this player",
                    style = T.tag.copy(fontSize = 8.sp),
                    color = if (lot.leader >= 0) Color(0xFFFECACA) else C.dim
                )
            }
        }

        if (Auc.setup == AucMode.POWER) {
            Spacer(Modifier.height(10.dp))
            PowerRow(t)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun AuctionHead(accent: Color) {
    val t = Auc.lot?.turn ?: 0
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("LOT ${Auc.lotNo}", style = T.big.copy(fontSize = 22.sp), color = C.gold)
                Spacer(Modifier.width(6.dp))
                Badge(Auc.setup.title, accent)
            }
            Text(
                "${Auc.counts[0]}/${Auc.n}  •  ${Auc.counts[1]}/${Auc.n}",
                style = T.tag.copy(fontSize = 8.sp, letterSpacing = 1.2.sp),
                color = C.muted
            )
        }
        Box(
            Modifier.size(34.dp).clip(R10).background(C.panel.copy(alpha = .8f))
                .border(1.dp, C.line, R10)
                .clickable { Game.home() },
            contentAlignment = Alignment.Center
        ) { Text("✕", fontSize = 13.sp, color = C.text2) }
    }
}

@Composable
private fun BudgetBar(t: Int, activeTurn: Int, modifier: Modifier = Modifier) {
    val col = C.player(t)
    val active = t == activeTurn
    val lot = Auc.lot
    val leader = lot != null && lot.leader == t && lot.bid > 0
    Column(
        modifier
            .clip(R12)
            .background(if (active) C.panel.copy(alpha = .95f) else C.bg2.copy(alpha = .75f))
            .border(if (active) 1.5.dp else 1.dp, if (active) col else C.line.copy(alpha = .7f), R12)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                Game.names[t],
                style = T.bodyBold.copy(fontSize = 12.sp),
                color = if (active) C.text else C.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (leader) {
                Box(
                    Modifier.clip(RoundedCornerShape(3.dp)).background(col)
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        "TOP ${lot?.bid}M",
                        style = T.tag.copy(fontSize = 6.sp),
                        color = Color(0xFF0B0F1A),
                        maxLines = 1
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text("${Auc.budgets[t]}M", style = T.btn.copy(fontSize = 18.sp), color = col)
            Spacer(Modifier.weight(1f))
            Text(
                "${Auc.counts[t]}/${Auc.n}",
                style = T.tag.copy(fontSize = 8.sp),
                color = C.dim
            )
        }
    }
}

@Composable
private fun BidHistory(hist: List<Pair<Int, Int>>) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(R12)
            .background(C.bg2.copy(alpha = .7f))
            .border(1.dp, C.line.copy(alpha = .6f), R12)
            .padding(horizontal = 9.dp, vertical = 6.dp)
    ) {
        Column {
            Text(
                "BID HISTORY" + if (hist.isNotEmpty()) "  •  ${hist.size} ENTRIES" else "",
                style = T.tag.copy(fontSize = 7.sp, letterSpacing = 1.2.sp),
                color = C.dim
            )
            Spacer(Modifier.height(3.dp))
            if (hist.isEmpty()) {
                Text("No bids yet", style = T.tiny.copy(fontSize = 10.sp), color = C.dim)
            } else {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    hist.forEachIndexed { i, (who, v) ->
                        if (i > 0) {
                            Text("›", style = T.bodyBold.copy(fontSize = 12.sp), color = C.dim, modifier = Modifier.padding(horizontal = 3.dp))
                        }
                        Box(
                            Modifier
                                .clip(CircleShape)
                                .background(C.player(who).copy(alpha = .10f))
                                .border(1.dp, C.player(who), CircleShape)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                "${Game.names[who].split(" ").firstOrNull()?.take(6)}  ${if (v < 0) "PASS" else "${v}M"}",
                                style = T.tag.copy(fontSize = 7.sp),
                                color = C.player(who),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BidButton(
    top: String,
    value: String,
    enabled: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier
            .clip(R12)
            .background(
                if (enabled)
                    Brush.verticalGradient(listOf(Color(0xFF2563EB), Color(0xFF0F1F58)))
                else
                    Brush.verticalGradient(listOf(Color(0xFF1E293B), Color(0xFF0F172A)))
            )
            .border(1.dp, if (enabled) Color(0xFF60A5FA) else C.line, R12)
            .clickable(enabled = enabled) { onClick() }
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            top,
            style = T.btn.copy(fontSize = 10.sp, letterSpacing = .8.sp),
            color = if (enabled) Color(0xFFBFDBFE) else C.dim,
            maxLines = 1
        )
        Text(
            value,
            style = T.btn.copy(fontSize = 15.sp),
            color = if (enabled) Color.White else C.dim,
            maxLines = 1
        )
    }
}

@Composable
private fun PowerRow(t: Int) {
    val lot = Auc.lot ?: return
    Glass(Modifier.fillMaxWidth()) {
        SectionTitle("POWER CARDS", "ONE USE EACH")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PowerCard("⚡", "SNATCH", "Win at min bid", lot.snatch[t], Modifier.weight(1f)) {
                Auc.useSnatch(t)
            }
            PowerCard("💸", "HALF", "Pay 50% if you win", !lot.half[t], Modifier.weight(1f)) {
                Auc.useHalf(t)
            }
            PowerCard("🧨", "TAX", "Rival loses 10M", lot.tax[t], Modifier.weight(1f)) {
                Auc.useTax(t)
            }
        }
    }
}

@Composable
private fun PowerCard(
    icon: String,
    title: String,
    desc: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier
            .clip(R12)
            .background(C.bg2.copy(alpha = .8f))
            .border(1.dp, if (enabled) C.gold.copy(alpha = .45f) else C.line, R12)
            .clickable(enabled = enabled) { onClick() }
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(icon, fontSize = 17.sp)
        Text(title, style = T.btn.copy(fontSize = 10.sp), color = if (enabled) C.text else C.dim)
        Text(desc, style = T.tag.copy(fontSize = 6.sp), color = C.dim, maxLines = 1)
    }
}

@Composable
private fun MysteryLotCard(p: Player, width: androidx.compose.ui.unit.Dp) {
    Box(
        Modifier
            .width(width)
            .height(width * 1.5f)
            .clip(R16)
            .background(Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF0F172A))))
            .border(2.dp, C.gold, R16),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("?", style = T.hero.copy(fontSize = 52.sp), color = C.gold)
            Text(p.pos, style = T.big.copy(fontSize = 20.sp), color = C.text)
            Text("MYSTERY", style = T.tag.copy(fontSize = 7.sp, letterSpacing = 1.6.sp), color = C.muted)
        }
    }
}

private fun tierColor(ovr: Int): Color = when {
    ovr >= 92 -> Color(0xFFA855F7)
    ovr >= 86 -> C.gold
    ovr >= 78 -> Color(0xFFCBD5E1)
    else -> Color(0xFFD08A5A)
}

/* ===================================================================== */
/*                              SEALED BIDS                              */
/* ===================================================================== */

@Composable
private fun SealedAuction() {
    val lot = Auc.lot
    if (lot == null) {
        DdPage("auction") { Header("SEALED BIDS", onBack = { Game.home() }); EmptyNote("Preparing lot…") }
        return
    }
    val accent = C.player(lot.turn)
    DdPage("auction") {
        AuctionHead(accent)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BudgetBar(0, lot.turn, Modifier.weight(1f))
            BudgetBar(1, lot.turn, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))

        when (lot.sbStage) {
            1 -> {
                Box(Modifier.fillMaxWidth().padding(vertical = 22.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📱", fontSize = 48.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "PASS THE PHONE TO",
                            style = T.tag.copy(fontSize = 9.sp, letterSpacing = 2.sp),
                            color = C.muted
                        )
                        Text(
                            Game.names[lot.sbTurn].uppercase(),
                            style = T.hero.copy(fontSize = 32.sp),
                            color = C.player(lot.sbTurn)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Your rival locked a secret bid. No peeking!",
                            style = T.tiny.copy(fontSize = 11.sp),
                            color = C.muted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        DdBtn(
                            "I'M READY",
                            { Auc.sealedReady() },
                            Modifier.fillMaxWidth().widthIn(max = 280.dp),
                            height = 52.dp,
                            fontSize = 20.sp
                        )
                    }
                }
            }

            2 -> {
                Text(
                    "BOTH BIDS ARE LOCKED IN",
                    style = T.tag.copy(fontSize = 8.sp, letterSpacing = 1.7.sp),
                    color = C.gold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 1).forEach { t ->
                        val bid = lot.sealed[t]
                        Column(
                            Modifier
                                .weight(1f)
                                .clip(R16)
                                .background(C.bg2.copy(alpha = .8f))
                                .border(2.dp, C.player(t), R16)
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                Game.names[t],
                                style = T.bodyBold.copy(fontSize = 12.sp),
                                color = C.player(t),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                if (bid == null || bid == 0) "PASS" else "${bid}M",
                                style = T.hero.copy(fontSize = 30.sp),
                                color = if (bid != null && bid > 0) C.gold else C.dim
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    PlayerCard(lot.p, width = 124.dp, showStats = false)
                }
                Spacer(Modifier.height(12.dp))
                DdBtn(
                    "REVEAL WINNER",
                    { Auc.sealedResolve() },
                    Modifier.fillMaxWidth().widthIn(max = 320.dp).align(Alignment.CenterHorizontally),
                    height = 54.dp,
                    fontSize = 20.sp,
                    shine = true
                )
            }

            else -> {
                Text(
                    "SEALED BID  •  ${Game.names[lot.sbTurn]}",
                    style = T.title.copy(fontSize = 20.sp),
                    color = C.player(lot.sbTurn)
                )
                Spacer(Modifier.height(6.dp))
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val cardW = if (maxWidth < 340.dp) 116.dp else 132.dp
                    Row(verticalAlignment = Alignment.Top) {
                        PlayerCard(lot.p, width = cardW, showStats = false)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Badge("${Db.tier(lot.p.ovr)} LOT", tierColor(lot.p.ovr))
                            Spacer(Modifier.height(3.dp))
                            Text(
                                "${lot.p.teamName}  •  ${lot.p.year}",
                                style = T.bodyBold.copy(fontSize = 13.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "Highest sealed bid wins and pays exactly what they bid.",
                                style = T.tiny.copy(fontSize = 10.sp),
                                color = C.muted
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                "MAX ${Auc.maxBid(lot.sbTurn)}M",
                                style = T.tag.copy(fontSize = 8.sp),
                                color = C.gold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Stepper("−", { Auc.sealedAdjust(-1) })
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${lot.cv}M", style = T.hero.copy(fontSize = 42.sp), color = C.gold)
                        Text("YOUR SECRET BID", style = T.tag.copy(fontSize = 7.sp), color = C.dim)
                    }
                    Stepper("+", { Auc.sealedAdjust(1) })
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(-5 to "−5", 5 to "+5", 10 to "+10", 0 to "MAX").forEach { (d, label) ->
                        Box(
                            Modifier
                                .weight(1f)
                                .clip(R10)
                                .background(C.panel2)
                                .border(1.dp, C.lineSoft, R10)
                                .clickable {
                                    if (label == "MAX") Auc.sealedSetMax() else Auc.sealedAdjust(d)
                                }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, style = T.btn.copy(fontSize = 12.sp), color = C.text2)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                DdBtn(
                    "LOCK IN ${lot.cv}M",
                    { Auc.sealedLock(false) },
                    Modifier.fillMaxWidth(),
                    height = 52.dp,
                    fontSize = 20.sp,
                    shine = true
                )
                Spacer(Modifier.height(6.dp))
                GhostBtn("PASS", { Auc.sealedLock(true) }, Modifier.fillMaxWidth(), fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

/* ===================================================================== */
/*                              DUTCH RUSH                               */
/* ===================================================================== */

@Composable
private fun DutchAuction() {
    val lot = Auc.lot
    if (lot == null) {
        DdPage("auction") { Header("DUTCH RUSH", onBack = { Game.home() }); EmptyNote("Preparing lot…") }
        return
    }
    val ratio = if (lot.start > lot.base) {
        ((lot.px - lot.base).toFloat() / (lot.start - lot.base)).coerceIn(0f, 1f)
    } else 0f
    val accent = C.player(lot.turn)
    DdPage("auction") {
        AuctionHead(accent)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BudgetBar(0, lot.turn, Modifier.weight(1f))
            BudgetBar(1, lot.turn, Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val cardW = if (maxWidth < 340.dp) 116.dp else 134.dp
            Row(verticalAlignment = Alignment.Top) {
                PlayerCard(lot.p, width = cardW, showStats = false)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Badge("${Db.tier(lot.p.ovr)} LOT", tierColor(lot.p.ovr))
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "${lot.p.teamName}  •  ${lot.p.year}",
                        style = T.bodyBold.copy(fontSize = 13.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "📉 PRICE DROPPING",
                        style = T.tag.copy(fontSize = 8.sp, letterSpacing = 1.2.sp),
                        color = C.red
                    )
                    Text("${lot.px}M", style = T.hero.copy(fontSize = 44.sp), color = C.gold)
                    Text("FLOOR ${lot.base}M", style = T.tag.copy(fontSize = 8.sp), color = C.dim)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        ProgressBar(ratio, color = if (ratio < .25f) C.red else C.gold, height = 9.dp)
        Spacer(Modifier.height(12.dp))
        Text(
            "FIRST TO TAP BUY WINS AT THAT PRICE",
            style = T.tag.copy(fontSize = 8.sp, letterSpacing = 1.5.sp),
            color = C.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0, 1).forEach { t ->
                val can = Auc.canBuy(t, lot.p) && lot.px <= Auc.maxBid(t)
                Column(
                    Modifier
                        .weight(1f)
                        .clip(R18)
                        .background(C.player(t).copy(alpha = if (can) .18f else .05f))
                        .border(2.dp, if (can) C.player(t) else C.line, R18)
                        .clickable(enabled = can) { Auc.dutchBuy(t) }
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        Game.names[t],
                        style = T.bodyBold.copy(fontSize = 13.sp),
                        color = C.player(t),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        if (can) "BUY ${lot.px}M" else "CAN'T",
                        style = T.hero.copy(fontSize = 24.sp),
                        color = if (can) C.player(t) else C.dim
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Price starts high and drops every moment. If it reaches the floor and nobody buys, the lot is unsold.",
            style = T.tiny.copy(fontSize = 10.sp),
            color = C.dim,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
    }
}

/* ===================================================================== */
/*                                SOLD                                   */
/* ===================================================================== */

@Composable
fun SoldScreen() {
    val info = Auc.soldInfo
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val scale by animateFloatAsState(
        targetValue = if (shown) 1f else 2.6f,
        animationSpec = spring(dampingRatio = .55f, stiffness = Spring.StiffnessLow),
        label = "stampScale"
    )

    if (info == null) {
        DdPage("sold") {
            Header("LOT CLOSED", onBack = { Game.home() })
            EmptyNote("No lot information")
            GhostBtn("HOME", { Game.home() }, Modifier.fillMaxWidth())
        }
        return
    }

    val sold = info.team >= 0
    val buyerColor = if (sold) C.player(info.team) else C.muted
    val fin = Auc.counts[0] >= Auc.n && Auc.counts[1] >= Auc.n
    val lot = Auc.lot

    Box(Modifier.fillMaxSize()) {
        AppBg("sold")
        DdPage("sold", horizontal = 16.dp) {
            Spacer(Modifier.height(6.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    if (sold) "SOLD!" else "UNSOLD",
                    style = T.hero.copy(fontSize = 62.sp, letterSpacing = 1.sp),
                    color = if (sold) C.red else Color(0xFF94A3B8),
                    modifier = Modifier
                        .graphicsLayer {
                            rotationZ = -8f
                            scaleX = scale
                            scaleY = scale
                        }
                        .border(5.dp, if (sold) C.red else Color(0xFF94A3B8), R10)
                        .padding(horizontal = 18.dp, vertical = 2.dp)
                )
            }
            Spacer(Modifier.height(18.dp))

            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(R24)
                    .background(Brush.verticalGradient(listOf(Color(0xE6111B33), Color(0xF2060C1A))))
                    .border(1.dp, C.lineSoft, R24)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PlayerCard(info.player, width = 150.dp, showStats = false)
                Spacer(Modifier.height(10.dp))
                Text(
                    info.player.name.uppercase(),
                    style = T.hero.copy(fontSize = 27.sp),
                    color = C.text,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "${info.player.pos}  •  ${info.player.ovr} OVR",
                    style = T.bodyBold.copy(fontSize = 13.sp),
                    color = C.muted
                )
                if (sold && lot?.mystery == true) {
                    Text(
                        when {
                            info.player.ovr >= 90 -> "💎 JACKPOT PULL!"
                            info.player.ovr >= 82 -> "🔥 GREAT PULL"
                            info.player.ovr >= 75 -> "👍 SOLID"
                            else -> "😬 BUST"
                        },
                        style = T.btn.copy(fontSize = 14.sp),
                        color = C.gold
                    )
                }
                if (sold && info.hot) {
                    Text("🔥 HOT LOT BOOST +4 OVR", style = T.tag.copy(fontSize = 8.sp), color = Color(0xFFFB923C))
                }
                if (sold && info.half) {
                    Text("💸 HALF PRICE CARD USED", style = T.tag.copy(fontSize = 8.sp), color = C.green)
                }
                if (sold) {
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "${Game.names[info.team].uppercase()}  BOUGHT FOR  ${info.price}M",
                        style = T.btn.copy(fontSize = 15.sp),
                        color = buyerColor,
                        textAlign = TextAlign.Center
                    )
                }
                if (info.sealedBids != null) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "SEALED  ${info.sealedBids.first}M  vs  ${info.sealedBids.second}M",
                        style = T.tag.copy(fontSize = 8.sp),
                        color = C.dim
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BudgetBar(0, info.team, Modifier.weight(1f))
                BudgetBar(1, info.team, Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
            DdBtn(
                if (fin) "FINISH AUCTION" else "NEXT LOT",
                { Auc.next() },
                Modifier.fillMaxWidth(),
                height = 56.dp,
                fontSize = 23.sp,
                shine = true
            )
            Spacer(Modifier.height(6.dp))
            GhostBtn("EXIT TO HOME", { Game.home() }, Modifier.fillMaxWidth(), fontSize = 12.sp)
            Spacer(Modifier.height(18.dp))
        }
        if (sold) Confetti(true)
    }
}
