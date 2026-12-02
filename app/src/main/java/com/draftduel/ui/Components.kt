package com.draftduel.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.draftduel.data.Db
import com.draftduel.data.Player
import com.draftduel.game.Game
import kotlinx.coroutines.delay

fun bgBrush(kind: String): Brush = when (kind) {
    "home" -> Brush.verticalGradient(listOf(Color(0xFF04121F), Color(0xFF020617), Color(0xFF071B12)))
    "formation" -> Brush.verticalGradient(listOf(Color(0xFF07301C), Color(0xFF020617)))
    "modes" -> Brush.verticalGradient(listOf(Color(0xFF071A33), Color(0xFF020617)))
    "draft" -> Brush.verticalGradient(listOf(Color(0xFF0A1226), Color(0xFF020617)))
    "auction" -> Brush.verticalGradient(listOf(Color(0xFF241A03), Color(0xFF0B0A05)))
    "result" -> Brush.verticalGradient(listOf(Color(0xFF241C02), Color(0xFF020617)))
    "pitch" -> Brush.verticalGradient(listOf(Color(0xFF0B3A22), Color(0xFF05231A)))
    else -> Brush.verticalGradient(listOf(Color(0xFF0B1224), Color(0xFF020617)))
}

fun accentBrush(kind: String): Brush = when (kind) {
    "home" -> Brush.radialGradient(
        listOf(Color(0x5538BDF8), Color.Transparent),
        radius = 900f
    )
    "auction", "result" -> Brush.radialGradient(
        listOf(Color(0x44FACC15), Color.Transparent),
        radius = 900f
    )
    "formation" -> Brush.radialGradient(
        listOf(Color(0x3322C55E), Color.Transparent),
        radius = 800f
    )
    else -> Brush.radialGradient(listOf(Color(0x2238BDF8), Color.Transparent), radius = 900f)
}

@Composable
fun Screen(kind: String = "dark", content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(bgBrush(kind))) {
        Box(Modifier.fillMaxSize().background(accentBrush(kind)))
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            content = content
        )
    }
}

@Composable
fun DdBtn(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    bg: Color = C.gold,
    fg: Color = Color.Black,
    enabled: Boolean = true,
    shape: RoundedCornerShape = R16,
    fontSize: TextUnit = 18.sp,
    paddingV: Dp = 14.dp
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val sc by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.965f else 1f,
        animationSpec = tween(90),
        label = "press"
    )
    val haptic = LocalHapticFeedback.current
    Box(
        modifier
            .scale(sc)
            .clip(shape)
            .background(if (enabled) bg else C.panel2)
            .border(1.dp, if (enabled) bg else C.line, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled
            ) {
                if (Game.settings.haptics) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                Sfx.click()
                onClick()
            }
            .padding(vertical = paddingV, horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text.uppercase(),
            style = T.btn.copy(fontSize = fontSize, color = if (enabled) fg else C.muted),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GhostBtn(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 15.sp,
    color: Color = C.text
) {
    Box(
        modifier
            .clip(R12)
            .background(C.panel.copy(alpha = 0.6f))
            .border(1.dp, C.line, R12)
            .clickable { onClick() }
            .padding(vertical = 9.dp, horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text.uppercase(), style = T.btn.copy(fontSize = fontSize, color = color))
    }
}

@Composable
fun Glass(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .clip(R20)
            .background(C.panel.copy(alpha = 0.78f))
            .border(1.dp, C.line.copy(alpha = 0.7f), R20)
            .padding(14.dp),
        content = content
    )
}

@Composable
fun Pill(text: String, bg: Color = C.panel2, fg: Color = C.muted, border: Color = Color.Transparent) {
    Box(
        Modifier
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, border, CircleShape)
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(text.uppercase(), style = T.tag.copy(color = fg))
    }
}

@Composable
fun TopBar(title: String, onBack: (() -> Unit)? = null, right: @Composable RowScope.() -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Box(
                Modifier.size(38.dp).clip(CircleShape).background(C.panel2).clickable { onBack() },
                contentAlignment = Alignment.Center
            ) { Text("‹", fontSize = 26.sp, color = C.text, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(10.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title.uppercase(), style = T.title.copy(fontSize = 20.sp))
        }
        right()
    }
}

@Composable
fun SectionTitle(text: String, right: String? = null) {
    Row(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text.uppercase(), style = T.sub, modifier = Modifier.weight(1f))
        if (right != null) Text(right.uppercase(), style = T.tag, color = C.gold)
    }
}

@Composable
fun MiniPitch(formation: String, modifier: Modifier = Modifier) {
    Box(modifier.clip(R12).background(Brush.verticalGradient(listOf(Color(0xFF1F7A44), Color(0xFF0B4A28))))) {
        Box(Modifier.fillMaxSize().border(1.dp, Color.White.copy(alpha = 0.18f), R12))
        Column(
            Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Db.minPitch(formation).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    row.forEach { pos ->
                        Box(
                            Modifier.size(9.dp).clip(CircleShape)
                                .background(Color.White.copy(alpha = if (pos == "GK") 0.55f else 0.92f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Pitch(
    formation: String,
    lineup: List<Player?>,
    valid: List<Int>,
    onSlot: (Int) -> Unit,
    teamColor: Color = C.p1,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "pitch")
    val pulse by infinite.animateFloat(
        initialValue = 0.68f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(760, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "valid"
    )
    var k = 0
    Box(
        modifier
            .clip(R20)
            .background(Brush.verticalGradient(listOf(Color(0xFF1B7F45), Color(0xFF0A3A20))))
            .border(1.dp, Color.White.copy(alpha = 0.15f), R20)
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Db.minPitch(formation).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    row.forEach { pos ->
                        val i = k++
                        val p = lineup.getOrNull(i)
                        val isValid = valid.contains(i)
                        Column(
                            Modifier
                                .weight(1f)
                                .padding(horizontal = 1.dp)
                                .clickable { onSlot(i) },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            p != null -> teamColor.copy(alpha = 0.85f)
                                            isValid -> C.gold.copy(alpha = 0.55f + 0.4f * pulse)
                                            else -> Color.Black.copy(alpha = 0.28f)
                                        }
                                    )
                                    .border(
                                        if (isValid) 2.dp else 1.dp,
                                        if (isValid) Color.White else Color.White.copy(alpha = 0.25f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (p != null) "${p.ovr}" else pos,
                                    style = T.bodyBold.copy(
                                        fontSize = if (p != null) 13.sp else 8.sp,
                                        color = if (p == null && !isValid) Color.White.copy(alpha = 0.6f) else Color.White
                                    )
                                )
                            }
                            Text(
                                p?.name?.split(" ")?.last()?.take(9) ?: "",
                                style = T.tag.copy(fontSize = 8.sp, color = Color.White.copy(alpha = 0.85f)),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun tierColors(ovr: Int): List<Color> = when {
    ovr >= 90 -> listOf(Color(0xFF3B2B00), Color(0xFFF0C846), Color(0xFF241A00))
    ovr >= 75 -> listOf(Color(0xFF3A2E00), Color(0xFFD9A521), Color(0xFF1F1800))
    ovr >= 65 -> listOf(Color(0xFF31363F), Color(0xFFB9C2D0), Color(0xFF1B1F26))
    else -> listOf(Color(0xFF3D2515), Color(0xFFB4713F), Color(0xFF22140B))
}

@Composable
fun PlayerCard(
    p: Player,
    modifier: Modifier = Modifier,
    hidden: Boolean = false,
    width: Dp = 150.dp,
    showStats: Boolean = true
) {
    val cols = tierColors(p.ovr)
    val stats = remember(p.id) { Db.stats(p) }
    val shape = when (Game.settings.skin) {
        1 -> RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
        2 -> RoundedCornerShape(4.dp)
        3 -> RoundedCornerShape(10.dp)
        else -> R16
    }
    Column(
        modifier
            .width(width)
            .clip(shape)
            .background(Brush.verticalGradient(cols))
            .border(1.dp, Color.White.copy(alpha = 0.25f), shape)
            .padding(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(if (hidden) "?" else "${p.ovr}", style = T.hero.copy(fontSize = 30.sp, color = Color.White))
                Text(if (hidden) "---" else p.pos, style = T.bodyBold.copy(fontSize = 11.sp, color = Color.White.copy(alpha = 0.9f)))
            }
            Text(if (p.club) "🏟" else Db.flag(p.teamCode), fontSize = 18.sp)
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Text("👤", fontSize = 26.sp)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            if (hidden) "MYSTERY" else p.name.uppercase(),
            style = T.bodyBold.copy(fontSize = 12.sp, color = Color.White),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            "${p.teamName} ${p.year}",
            style = T.tag.copy(fontSize = 8.sp, color = Color.White.copy(alpha = 0.72f)),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (showStats && !hidden) {
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                stats.take(3).forEach { (label, value) ->
                    Text("$label $value", style = T.tag.copy(fontSize = 7.sp, color = Color.White.copy(alpha = 0.85f)))
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                stats.drop(3).forEach { (label, value) ->
                    Text("$label $value", style = T.tag.copy(fontSize = 7.sp, color = Color.White.copy(alpha = 0.85f)))
                }
            }
        }
    }
}

@Composable
fun ToastHost() {
    val msg = Game.toast
    var visible by remember { mutableStateOf(false) }
    var shown by remember { mutableStateOf("") }
    LaunchedEffect(Game.toastSeq) {
        if (msg != null) {
            shown = msg
            visible = true
            delay(2200)
            visible = false
        }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(220))
        ) {
            Box(
                Modifier
                    .padding(bottom = 84.dp)
                    .clip(R12)
                    .background(Color(0xFF0F172A).copy(alpha = 0.96f))
                    .border(1.dp, C.gold.copy(alpha = 0.5f), R12)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(shown, style = T.bodyBold.copy(fontSize = 13.sp))
            }
        }
    }
}

@Composable
fun StatRow(label: String, value: String, accent: Color = C.text) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label.uppercase(), style = T.tag, modifier = Modifier.weight(1f))
        Text(value, style = T.bodyBold.copy(fontSize = 13.sp, color = accent))
    }
}

@Composable
fun TeamBadge(name: String, color: Color, ovr: Int, formation: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(R16)
            .background(C.panel.copy(alpha = 0.8f))
            .border(1.dp, color.copy(alpha = 0.5f), R16)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(name.uppercase(), style = T.bodyBold.copy(fontSize = 13.sp, color = color), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("$ovr OVR", style = T.hero.copy(fontSize = 24.sp))
        Text(formation, style = T.tag)
    }
}

@Composable
fun ProgressBar(progress: Float, modifier: Modifier = Modifier, color: Color = C.gold, height: Dp = 8.dp) {
    val animated by animateFloatAsState(targetValue = progress.coerceIn(0f, 1f), animationSpec = tween(320), label = "pb")
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.12f))
    ) {
        Box(
            Modifier
                .fillMaxWidth(animated)
                .height(height)
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.7f), color)))
        )
    }
}


@Composable
fun Confetti(visible: Boolean) {
    if (!visible || Game.settings.lite) return
    val trans = rememberInfiniteTransition(label = "confetti")
    val t by trans.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fall"
    )
    Canvas(Modifier.fillMaxSize()) {
        val palette = listOf(C.gold, C.p1, C.p2, Color.White, C.green)
        repeat(44) { i ->
            val seed = ((i * 37) % 100) / 100f
            val speed = 0.55f + ((i * 13) % 45) / 100f
            val x = seed * size.width
            val y = (((t * speed) + i * 0.137f) % 1f) * size.height
            drawRect(
                color = palette[i % palette.size].copy(alpha = 0.85f),
                topLeft = Offset(x, y),
                size = Size(7.dp.toPx(), 12.dp.toPx())
            )
        }
    }
}
