package com.draftduel.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.draftduel.data.Db
import com.draftduel.data.Squad
import com.draftduel.data.Store
import com.draftduel.game.Game
import com.draftduel.game.Mode
import com.draftduel.game.Scr

/* ===================================================================== */
/*                                  HOME                                 */
/* ===================================================================== */

@Composable
fun HomeScreen() {
    var tutorial by remember { mutableStateOf(!Store.tutorialSeen()) }
    val lv = 1 + Game.matches / 3
    val xp = Game.matches % 3
    val (dm, df, de) = Game.dailyRule()

    Box(Modifier.fillMaxSize()) {
        AppBg("home")
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val wide = maxWidth > AppWidth
            Column(
                Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = AppWidth)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = if (wide) 18.dp else 14.dp)
                    .padding(top = 10.dp, bottom = 154.dp)
            ) {
                HomeTopBar(level = lv, pips = xp)
                Spacer(Modifier.height(14.dp))
                HeroLogo()
                Spacer(Modifier.height(10.dp))
                HeroCards()
                Spacer(Modifier.height(12.dp))
                Text(
                    "${Game.mode.title}  •  ${Game.mode.desc}",
                    style = T.tag.copy(fontSize = 10.sp, letterSpacing = 1.3.sp),
                    color = C.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                DailyCard(dm, df, de)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GhostBtn("🏅 ACHIEVEMENTS", { Game.go(Scr.ACH) }, Modifier.weight(1f), fontSize = 12.sp)
                    GhostBtn("📜 HISTORY", { Game.go(Scr.HISTORY) }, Modifier.weight(1f), fontSize = 12.sp)
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "H2H ${Game.h2h[0]} - ${Game.h2h[1]} - ${Game.h2h[2]}   •   ${Game.coins} COINS",
                    style = T.tag.copy(fontSize = 9.sp, letterSpacing = 1.5.sp),
                    color = C.dim,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            HomeDock(Modifier.align(Alignment.BottomCenter))
        }
        if (tutorial) {
            TutorialDialog {
                Store.markTutorialSeen()
                tutorial = false
            }
        }
    }
}

@Composable
private fun HomeTopBar(level: Int, pips: Int) {
    val prog = pips / 3f
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(56.dp)) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 5.dp.toPx()
                drawArc(
                    color = Color(0xFF334155),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                )
                if (prog > 0f) {
                    drawArc(
                        brush = Brush.sweepGradient(listOf(C.gold2, C.gold, Color(0xFFFDBA74), C.gold2)),
                        startAngle = -90f,
                        sweepAngle = 360f * prog,
                        useCenter = false,
                        style = Stroke(stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    )
                }
            }
            Box(
                Modifier.fillMaxSize().padding(7.dp).clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color(0xFF1E3A8A), Color(0xFF050B1F)))),
                contentAlignment = Alignment.Center
            ) { Text("⚽", fontSize = 21.sp) }
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                "LV. $level",
                style = T.btn.copy(fontSize = 21.sp, letterSpacing = .5.sp),
                color = C.text
            )
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(3) { i ->
                    Box(
                        Modifier
                            .width(25.dp)
                            .height(8.dp)
                            .graphicsLayer { rotationZ = -20f }
                            .clip(RoundedCornerShape(1.dp))
                            .background(
                                if (i < pips) Brush.verticalGradient(listOf(Color(0xFFFDE047), Color(0xFFF97316)))
                                else Brush.verticalGradient(listOf(Color(0xFF1E293B), Color(0xFF1E293B)))
                            )
                            .border(1.dp, if (i < pips) Color(0xFFFDE68A) else Color(0xFF475569), RoundedCornerShape(1.dp))
                    )
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Row(
            Modifier
                .clip(R12)
                .background(Brush.verticalGradient(listOf(Color(0xFF1E293B), Color(0xFF020617))))
                .border(1.dp, C.gold.copy(alpha = .4f), R12)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🪙", fontSize = 15.sp)
            Spacer(Modifier.width(5.dp))
            Text("${Game.coins}", style = T.btn.copy(fontSize = 19.sp), color = C.text)
        }
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier.size(42.dp).clip(CircleShape)
                .background(C.panel.copy(alpha = .85f))
                .border(1.dp, C.line, CircleShape)
                .clickable { Game.go(Scr.SETTINGS) },
            contentAlignment = Alignment.Center
        ) { Text("⚙", fontSize = 19.sp, color = C.text2) }
    }
}

@Composable
private fun HeroLogo() {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val size = when {
            maxWidth < 330.dp -> 44.sp
            maxWidth < 400.dp -> 52.sp
            else -> 58.sp
        }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.width(28.dp).height(2.dp)
                        .background(Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFF60A5FA))))
                )
                Text(
                    "ULTIMATE FOOTBALL DRAFT",
                    style = T.tag.copy(fontSize = 9.sp, letterSpacing = 3.sp),
                    color = Color(0xFF93C5FD),
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Box(
                    Modifier.width(28.dp).height(2.dp)
                        .background(Brush.horizontalGradient(listOf(Color(0xFF60A5FA), Color.Transparent)))
                )
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "DRAFT",
                    style = T.hero.copy(fontSize = size, letterSpacing = (-0.5).sp),
                    color = Color(0xFFF1F5FF)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "DUEL",
                    style = TextStyle(
                        fontFamily = Barlow,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        fontSize = size,
                        letterSpacing = (-0.5).sp,
                        brush = Brush.linearGradient(
                            listOf(
                                Color(0xFFC98A0C), Color(0xFFFFE27A), Color.White,
                                Color(0xFFFFE27A), Color(0xFFC98A0C)
                            )
                        )
                    )
                )
            }
        }
    }
}

@Composable
private fun HeroCards() {
    val bob by rememberInfiniteTransition(label = "hero").animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(2300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob"
    )
    val vs by rememberInfiniteTransition(label = "vs").animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "vsPulse"
    )
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val raw = maxWidth * .38f
        val cardW = if (raw < 150.dp) raw else 150.dp
        Box(Modifier.fillMaxWidth().height(cardW * 1.38f)) {
            Row(
                Modifier.align(Alignment.Center).padding(top = 4.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                HeroPlayerCard(0, cardW, -6f, bob)
                Spacer(Modifier.width(2.dp))
                HeroPlayerCard(1, cardW, 6f, -bob)
            }
            Box(
                Modifier
                    .align(Alignment.Center)
                    .size(50.dp)
                    .graphicsLayer { scaleX = vs; scaleY = vs }
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFFFF9A62), Color(0xFFE2231A), Color(0xFF7A0F0F))
                        )
                    )
                    .border(2.dp, Color(0xFFFFD27A), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "VS",
                    style = T.btn.copy(fontSize = 19.sp),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun HeroPlayerCard(
    index: Int,
    width: Dp,
    rotation: Float,
    offsetY: Float
) {
    val gold = index == 0
    val brush = if (gold)
        Brush.linearGradient(listOf(Color(0xFFFFF5BD), Color(0xFFF1C232), Color(0xFFB0800A)), start = Offset(0f, 0f), end = Offset(400f, 500f))
    else
        Brush.linearGradient(listOf(Color(0xFFD9F4FF), Color(0xFF46B0EE), Color(0xFF1B5AA6)), start = Offset(0f, 0f), end = Offset(400f, 500f))
    val ink = if (gold) Color(0xFF3B2A05) else Color(0xFF06264F)
    val shape = remember { ShieldShape(0) }
    Box(
        Modifier
            .width(width)
            .height(width * 1.38f)
            .graphicsLayer {
                rotationZ = rotation
                translationY = offsetY
            }
            .clip(shape)
            .background(brush)
            .border(1.dp, Color.White.copy(alpha = .45f), shape)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            for (i in 0..7) {
                drawLine(
                    Color.White.copy(alpha = .10f),
                    Offset(w * (0.02f + i * 0.075f), 0f),
                    Offset(w * (0.44f + i * 0.075f), h * .58f),
                    strokeWidth = 2.dp.toPx()
                )
            }
            drawRect(
                Brush.radialGradient(
                    listOf(Color.White.copy(alpha = .38f), Color.Transparent),
                    center = Offset(w * .5f, h * .28f),
                    radius = w * .8f
                )
            )
            // silhouette
            drawCircle(ink.copy(alpha = .15f), w * .125f, Offset(w * .5f, h * .33f))
            val body = Path().apply {
                moveTo(w * .30f, h * .46f)
                quadraticBezierTo(w * .50f, h * .33f, w * .70f, h * .46f)
                lineTo(w * .74f, h * .79f)
                lineTo(w * .26f, h * .79f)
                close()
            }
            drawPath(body, ink.copy(alpha = .13f))
        }
        Column(Modifier.align(Alignment.TopStart).padding(start = 15.dp, top = 18.dp)) {
            Text(
                "P${index + 1}",
                style = T.hero.copy(fontSize = (width.value * .20f).sp),
                color = ink
            )
            Text(
                "PLAYER",
                style = T.tag.copy(fontSize = 7.sp, letterSpacing = 1.6.sp),
                color = ink.copy(alpha = .7f)
            )
        }
        Text(
            "★",
            fontSize = 17.sp,
            color = ink.copy(alpha = .65f),
            modifier = Modifier.align(Alignment.TopEnd).padding(end = 17.dp, top = 18.dp)
        )
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 14.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.fillMaxWidth()) {
                if (Game.names[index].isBlank()) {
                    Text(
                        "NAME",
                        style = T.btn.copy(fontSize = 17.sp, letterSpacing = 1.sp),
                        color = ink.copy(alpha = .35f),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                BasicTextField(
                    value = Game.names[index],
                    onValueChange = { Game.names[index] = it.take(14) },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = Barlow,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 17.sp,
                        color = ink,
                        textAlign = TextAlign.Center
                    ),
                    cursorBrush = SolidColor(ink),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                Game.formations[index],
                style = T.tag.copy(fontSize = 8.sp, letterSpacing = 1.4.sp),
                color = ink.copy(alpha = .6f),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ink.copy(alpha = .10f), RoundedCornerShape(6.dp))
                    .padding(vertical = 2.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DailyCard(mode: Mode, formation: String, era: Int) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(R18)
            .background(Brush.linearGradient(listOf(Color(0xFF2A2410), Color(0xFF0B1224))))
            .border(1.dp, C.gold.copy(alpha = .38f), R18)
            .padding(14.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "DAILY CHALLENGE",
                        style = T.tag.copy(fontSize = 8.sp, letterSpacing = 1.8.sp),
                        color = C.gold
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "${mode.title}  •  $formation" + if (mode == Mode.ERA && era > 0) "  •  ${era}s" else "",
                        style = T.big.copy(fontSize = 17.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${Game.dailyStreak}🔥",
                        style = T.btn.copy(fontSize = 20.sp),
                        color = C.gold
                    )
                    Text("STREAK", style = T.tag.copy(fontSize = 7.sp))
                }
            }
            Spacer(Modifier.height(3.dp))
            Text(
                if (Game.dailyDone) "Completed today ✓" else "Win a match to earn 50 coins",
                style = T.tiny.copy(fontSize = 11.sp),
                color = C.muted
            )
            Spacer(Modifier.height(9.dp))
            DdBtn(
                if (Game.dailyDone) "Completed today" else "Start daily",
                { if (!Game.dailyDone) Game.startDaily() },
                Modifier.fillMaxWidth(),
                kind = if (Game.dailyDone) BtnKind.GHOST else BtnKind.PRIMARY,
                enabled = !Game.dailyDone,
                height = 44.dp,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun HomeDock(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0f to Color.Transparent,
                    .48f to C.bg.copy(alpha = .90f),
                    1f to C.bg
                )
            )
            .navigationBarsPadding()
            .padding(top = 26.dp, bottom = 12.dp, start = 12.dp, end = 12.dp)
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Row(
                Modifier.widthIn(max = AppWidth).fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                DockSide(
                    label = "TEAMS",
                    icon = "🛡",
                    sub = "${Db.squads.size} SQUADS",
                    modifier = Modifier.weight(.82f),
                    onClick = { Game.go(Scr.TEAMS) }
                )
                DockPlay(
                    modifier = Modifier.weight(1.7f),
                    onClick = { Game.startGame() }
                )
                DockSide(
                    label = "MODE",
                    icon = "🎛",
                    sub = Game.mode.title,
                    modifier = Modifier.weight(.82f),
                    onClick = { Game.go(Scr.MODES) }
                )
            }
        }
    }
}

@Composable
private fun dockShape(inset: Dp): Shape {
    val px = with(LocalDensity.current) { inset.toPx() }
    return remember(px) {
        GenericShape { size, _ ->
            moveTo(px, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width - px, size.height)
            lineTo(0f, size.height)
            close()
        }
    }
}

@Composable
private fun DockSide(
    label: String,
    icon: String,
    sub: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val outer = dockShape(14.dp)
    val inner = dockShape(12.dp)
    Box(
        modifier
            .height(62.dp)
            .clip(outer)
            .background(Brush.verticalGradient(listOf(Color(0xFFBFDBFE), Color(0xFF2563EB))))
            .clickable { onClick() }
            .padding(2.dp)
    ) {
        Box(
            Modifier.fillMaxSize().clip(inner)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF3B82F6).copy(alpha = .35f), Color.Transparent, Color(0xFF1D4ED8))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(icon, fontSize = 15.sp)
                Text(
                    label,
                    style = T.btn.copy(fontSize = 13.sp, letterSpacing = .6.sp),
                    color = Color.White,
                    maxLines = 1
                )
                Text(
                    sub.uppercase(),
                    style = T.tag.copy(fontSize = 6.sp, letterSpacing = 1.sp),
                    color = Color(0xFFBFDBFE),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DockPlay(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val outer = dockShape(14.dp)
    val inner = dockShape(12.dp)
    val shine by rememberInfiniteTransition(label = "dockShine").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2800, easing = FastEndEasing), RepeatMode.Restart),
        label = "shine"
    )
    Box(
        modifier
            .height(76.dp)
            .clip(outer)
            .background(Brush.verticalGradient(listOf(Color(0xFFFFFBD0), Color(0xFFF5B800))))
            .clickable { onClick() }
            .padding(2.dp)
    ) {
        Box(
            Modifier.fillMaxSize().clip(inner)
                .background(Brush.verticalGradient(listOf(Color(0xFFFFE45C), Color(0xFFF5A300)))),
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val x = shine * size.width * 1.8f - size.width * .4f
                drawRect(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = .65f), Color.Transparent),
                        startX = x - 40.dp.toPx(),
                        endX = x + 40.dp.toPx()
                    ),
                    topLeft = Offset(x - 40.dp.toPx(), 0f),
                    size = Size(80.dp.toPx(), size.height)
                )
            }
            Text(
                "PLAY",
                style = T.hero.copy(fontSize = 38.sp, letterSpacing = 1.sp),
                color = Color(0xFF111111)
            )
        }
    }
}

private val FastEndEasing = androidx.compose.animation.core.CubicBezierEasing(.4f, 0f, .2f, 1f)

@Composable
private fun TutorialDialog(onClose: () -> Unit) {
    Dialog(onDismissRequest = onClose) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(R24)
                .background(Brush.verticalGradient(listOf(Color(0xFF111B33), Color(0xFF060C1A))))
                .border(1.dp, C.gold.copy(alpha = .38f), R24)
                .padding(20.dp)
        ) {
            Text("HOW TO PLAY", style = T.tag, color = C.gold)
            Spacer(Modifier.height(2.dp))
            Text("DRAFT DUEL", style = T.hero.copy(fontSize = 30.sp))
            Spacer(Modifier.height(10.dp))
            listOf(
                "SPIN the reels to reveal a squad.",
                "PICK a player from the bottom sheet.",
                "TAP a glowing shirt to place them.",
                "FILL all 11 slots, then play the match."
            ).forEachIndexed { i, line ->
                Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(20.dp).clip(CircleShape).background(C.gold.copy(alpha = .16f)),
                        contentAlignment = Alignment.Center
                    ) { Text("${i + 1}", style = T.tag.copy(fontSize = 9.sp), color = C.gold) }
                    Spacer(Modifier.width(8.dp))
                    Text(line, style = T.body.copy(fontSize = 13.sp), color = C.text2)
                }
            }
            Spacer(Modifier.height(14.dp))
            DdBtn("LET'S PLAY", onClose, Modifier.fillMaxWidth(), height = 48.dp)
        }
    }
}

/* ===================================================================== */
/*                                 MODES                                 */
/* ===================================================================== */

@Composable
fun ModesScreen() {
    DdPage("modes") {
        Header("SELECT MODE", "${Mode.entries.size} MODES", onBack = { Game.back() })
        Mode.entries.forEach { m ->
            ModeCard(m, Game.mode == m) { Game.mode = m }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(4.dp))
        GhostBtn("VIEW TEAMS", { Game.go(Scr.TEAMS) }, Modifier.fillMaxWidth(), fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ModeCard(mode: Mode, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(R18)
            .background(
                if (selected)
                    Brush.linearGradient(listOf(Color(0xFF33250B), Color(0x33FACC15), Color(0x1A0B1224)))
                else
                    Brush.linearGradient(listOf(Color(0xB31E293B), Color(0xE6080E20)))
            )
            .border(if (selected) 1.5.dp else 1.dp, if (selected) C.gold else C.lineSoft, R18)
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(54.dp)
                .clip(R16)
                .background(if (selected) C.gold.copy(alpha = .14f) else C.blue.copy(alpha = .12f))
                .border(1.dp, if (selected) C.gold.copy(alpha = .4f) else C.blue.copy(alpha = .25f), R16),
            contentAlignment = Alignment.Center
        ) { Text(mode.icon, fontSize = 25.sp) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(mode.title, style = T.big.copy(fontSize = 20.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text(mode.desc, style = T.tiny.copy(fontSize = 11.sp), color = C.muted)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                Badge(mode.diff, diffColor(mode.diff))
                if (mode.tag.isNotBlank()) Badge(mode.tag, C.cyan)
                Text(
                    if (mode == Mode.A) "${Game.auctionPoolSize()} PLAYERS" else "${modeTeamCount(mode)} TEAMS",
                    style = T.tag.copy(fontSize = 8.sp),
                    color = C.dim
                )
            }
        }
        if (selected) {
            Spacer(Modifier.width(6.dp))
            Text("✓", style = T.btn.copy(fontSize = 22.sp), color = C.gold)
        }
    }
}

private fun diffColor(d: String): Color = when (d) {
    "EASY" -> C.green
    "HARD" -> C.red
    else -> C.gold
}

private fun modeTeamCount(mode: Mode): Int = when (mode) {
    Mode.N -> Db.squads.count { !it.club }
    Mode.C -> Db.squads.count { it.club }
    Mode.LEGENDS -> Db.squads.count { it.year < 1990 }
    Mode.ERA -> {
        val e = Game.era
        val n = if (e == 0) Db.squads.size else Db.squads.count { it.decade == e }
        if (n == 0) Db.squads.size else n
    }
    else -> Db.squads.size
}

/* ===================================================================== */
/*                                 TEAMS                                 */
/* ===================================================================== */

@Composable
fun TeamsScreen() {
    var filter by remember { mutableStateOf(if (Game.mode == Mode.A) Mode.ALL else Game.mode) }
    var openKey by remember { mutableStateOf<String?>(null) }
    val squads = poolFor(filter).sortedWith(compareBy<Squad>({ it.name }, { it.year }))

    DdPage("teams") {
        Header(
            if (filter == Mode.ALL) "ALL TEAMS" else filter.title,
            "${squads.size} TEAMS",
            onBack = { Game.back() }
        )
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Mode.entries.filter { it != Mode.A }.forEach { m ->
                Chip(m.title, filter == m, onClick = { filter = m; openKey = null })
            }
        }
        Spacer(Modifier.height(10.dp))
        squads.forEach { s ->
            TeamRow(
                squad = s,
                open = openKey == "${s.code}|${s.year}",
                onToggle = {
                    val key = "${s.code}|${s.year}"
                    openKey = if (openKey == key) null else key
                }
            )
            Spacer(Modifier.height(6.dp))
        }
        if (squads.isEmpty()) EmptyNote("No squads for this filter")
        Spacer(Modifier.height(12.dp))
    }
}

private fun poolFor(mode: Mode): List<Squad> = when (mode) {
    Mode.N -> Db.squads.filter { !it.club }
    Mode.C -> Db.squads.filter { it.club }
    Mode.LEGENDS -> Db.squads.filter { it.year < 1990 }
    Mode.ERA -> {
        val e = Game.era
        if (e == 0) Db.squads else Db.squads.filter { it.decade == e }.ifEmpty { Db.squads }
    }
    else -> Db.squads
}

@Composable
private fun TeamRow(squad: Squad, open: Boolean, onToggle: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(R14)
            .background(Brush.verticalGradient(listOf(C.panel.copy(alpha = .78f), C.bg2.copy(alpha = .88f))))
            .border(1.dp, if (open) C.blue.copy(alpha = .45f) else C.lineSoft, R14)
            .clickable { onToggle() }
            .padding(11.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (squad.club) "🏟" else Db.flag(squad.code),
                fontSize = 25.sp,
                modifier = Modifier.width(38.dp),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    squad.name,
                    style = T.big.copy(fontSize = 19.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${squad.year}  •  ${squad.players.size} PLAYERS",
                    style = T.tag.copy(fontSize = 8.sp),
                    color = C.muted
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${squad.topOvr}", style = T.num.copy(fontSize = 26.sp), color = C.teal)
                Text("TOP OVR", style = T.tag.copy(fontSize = 7.sp), color = C.dim)
            }
            Spacer(Modifier.width(6.dp))
            Text(if (open) "▴" else "▾", style = T.bodyBold.copy(fontSize = 13.sp), color = C.dim)
        }
        if (open) {
            Spacer(Modifier.height(7.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(C.lineSoft))
            Spacer(Modifier.height(5.dp))
            squad.players.sortedByDescending { it.ovr }.forEach { p ->
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${p.ovr}", style = T.btn.copy(fontSize = 14.sp), color = C.gold, modifier = Modifier.width(26.dp))
                    Box(
                        Modifier.width(34.dp).clip(RoundedCornerShape(4.dp))
                            .background(posColor(p.pos).copy(alpha = .16f))
                            .padding(vertical = 1.dp),
                        contentAlignment = Alignment.Center
                    ) { Text(p.pos, style = T.tag.copy(fontSize = 8.sp), color = posColor(p.pos)) }
                    Spacer(Modifier.width(7.dp))
                    Text(p.name, style = T.body.copy(fontSize = 13.sp), modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

fun posColor(pos: String): Color = when (pos) {
    "GK" -> C.gold
    "CB", "LB", "RB", "DF" -> Color(0xFF3B82F6)
    "DM", "CM", "AM", "LM", "RM", "MF" -> Color(0xFF10B981)
    else -> C.red
}

/* ===================================================================== */
/*                               FORMATION                               */
/* ===================================================================== */

@Composable
fun FormationScreen() {
    val turn = Game.formationTurn
    val accent = C.player(turn)
    DdPage("formation") {
        Header(
            Game.names[turn],
            "FORMATION  •  PLAYER ${turn + 1} OF 2",
            onBack = {
                if (turn == 1) Game.formationTurn = 0 else Game.back()
            },
            right = { Pill("${turn + 1}/2", bg = accent.copy(alpha = .16f), fg = accent) }
        )

        if (Game.mode == Mode.ERA) {
            Text(
                "SELECT DECADE" + if (Game.era > 0) "  •  ${Game.era}s" else "",
                style = T.tag.copy(fontSize = 8.sp, letterSpacing = 1.6.sp),
                color = C.muted
            )
            Spacer(Modifier.height(5.dp))
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Game.decades().forEach { d ->
                    Chip("${d}s", Game.era == d, onClick = { Game.era = d })
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        Text(
            "PICK A FORMATION",
            style = T.tag.copy(fontSize = 8.sp, letterSpacing = 1.7.sp),
            color = C.dim
        )
        Spacer(Modifier.height(6.dp))

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val cols = if (maxWidth > 600.dp) 3 else 2
            Db.FORMATIONS.keys.toList().chunked(cols).forEach { chunk ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    chunk.forEach { f ->
                        FormationCard(
                            formation = f,
                            selected = Game.formations[turn] == f,
                            accent = accent,
                            modifier = Modifier.weight(1f),
                            onClick = { Game.setFormation(f) }
                        )
                    }
                    repeat(cols - chunk.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        Spacer(Modifier.height(4.dp))
        DdBtn(
            "GO!",
            { Game.formationGo() },
            Modifier.fillMaxWidth().widthIn(max = 300.dp).align(Alignment.CenterHorizontally),
            kind = BtnKind.PRIMARY,
            fontSize = 27.sp,
            height = 58.dp,
            shine = true
        )
        Spacer(Modifier.height(14.dp))
    }
}

private fun formationStyle(f: String): String = when (f) {
    "4-3-3", "4-2-4", "3-4-3" -> "ATTACK"
    "5-3-2" -> "DEFENSIVE"
    "3-5-2" -> "CONTROL"
    else -> "BALANCED"
}

@Composable
private fun FormationCard(
    formation: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier
            .clip(R16)
            .background(Brush.linearGradient(listOf(Color(0xD9062012), Color(0xEB03120A))))
            .border(if (selected) 2.dp else 1.dp, if (selected) C.gold else C.lineSoft, R16)
            .clickable { onClick() }
            .padding(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                formation,
                style = T.big.copy(fontSize = 22.sp),
                color = if (selected) C.gold else C.text,
                modifier = Modifier.weight(1f)
            )
            if (selected) Text("✓", style = T.btn.copy(fontSize = 15.sp), color = C.gold)
        }
        Text(
            formationStyle(formation),
            style = T.tag.copy(fontSize = 7.sp, letterSpacing = 1.5.sp),
            color = if (selected) C.gold else Color(0xFF86EFAC)
        )
        Spacer(Modifier.height(7.dp))
        MiniPitch(
            formation = formation,
            modifier = Modifier.fillMaxWidth().height(92.dp),
            accent = accent,
            active = selected
        )
    }
}
