package com.draftduel.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.draftduel.data.Db
import com.draftduel.data.Player
import com.draftduel.game.Game
import kotlinx.coroutines.delay
import kotlin.math.min
import kotlin.math.roundToInt

/* ===================================================================== */
/*                              BACKGROUND                               */
/* ===================================================================== */

fun bgBrush(kind: String): Brush = when (kind) {
    "home" -> Brush.verticalGradient(listOf(Color(0xFF1B3C86), Color(0xFF0B1538), Color(0xFF03050F)))
    "modes" -> Brush.verticalGradient(listOf(Color(0xFF0C2A5E), Color(0xFF050B1C), Color(0xFF020617)))
    "formation" -> Brush.verticalGradient(listOf(Color(0xFF14532D), Color(0xFF052E16), Color(0xFF020617)))
    "draft", "match" -> Brush.verticalGradient(listOf(Color(0xFF0B2A4A), Color(0xFF061326), Color(0xFF020617)))
    "auction" -> Brush.verticalGradient(listOf(Color(0xFF3A2A05), Color(0xFF0D1326), Color(0xFF020617)))
    "result", "sold" -> Brush.verticalGradient(listOf(Color(0xFF3B2A06), Color(0xFF12101F), Color(0xFF020617)))
    "settings", "panel", "teams", "ach", "history", "admin" ->
        Brush.verticalGradient(listOf(Color(0xFF0B1730), Color(0xFF040A16), Color(0xFF020617)))
    else -> Brush.verticalGradient(listOf(Color(0xFF0B1224), Color(0xFF020617)))
}

@Composable
fun AppBg(kind: String) {
    Box(Modifier.fillMaxSize().background(bgBrush(kind))) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        when (kind) {
                            "home" -> Color(0x6624479E)
                            "auction", "result", "sold" -> Color(0x443A2A05)
                            "formation" -> Color(0x3314532D)
                            "modes" -> Color(0x330C2A5E)
                            else -> Color(0x3324479E)
                        },
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, 0f),
                    radius = size.height * 0.95f
                ),
                size = size
            )
        }
    }
}

/** Scrollable, width-limited page that mirrors the web `.dd-screen`. */
@Composable
fun DdPage(
    kind: String = "panel",
    scroll: Boolean = true,
    horizontal: Dp = 14.dp,
    bottom: Dp = 26.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        AppBg(kind)
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val side = if (maxWidth > AppWidth + 40.dp) ((maxWidth - AppWidth) / 2) else horizontal
            Column(
                Modifier
                    .fillMaxSize()
                    .then(if (scroll) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = side, vertical = 8.dp)
                    .padding(bottom = bottom),
                content = content
            )
        }
    }
}

/* Backwards-compatible alias */
@Composable
fun Screen(kind: String = "panel", content: @Composable ColumnScope.() -> Unit) =
    DdPage(kind = kind, content = content)

/* ===================================================================== */
/*                                BUTTONS                                */
/* ===================================================================== */

enum class BtnKind { PRIMARY, SECONDARY, GHOST, SUCCESS, DANGER, DARK }

private data class BtnSkin(
    val top: Color,
    val bottom: Color,
    val border: Color,
    val shadow: Color,
    val fg: Color
)

private fun skinFor(kind: BtnKind): BtnSkin = when (kind) {
    BtnKind.PRIMARY -> BtnSkin(Color(0xFFFFF3A3), Color(0xFFF5B800), Color(0xFFFFE27A), Color(0xFF8A5A00), Color(0xFF1A1200))
    BtnKind.SECONDARY -> BtnSkin(Color(0xFF3B82F6), Color(0xFF1D4ED8), Color(0xFF60A5FA), Color(0xFF0B1437), Color.White)
    BtnKind.SUCCESS -> BtnSkin(Color(0xFF4ADE80), Color(0xFF16A34A), Color(0xFF86EFAC), Color(0xFF0B4A25), Color(0xFF04140A))
    BtnKind.DANGER -> BtnSkin(Color(0xFFF87171), Color(0xFFB91C1C), Color(0xFFFCA5A5), Color(0xFF450A0A), Color.White)
    BtnKind.GHOST -> BtnSkin(Color(0x221E293B), Color(0xCC0F172A), Color(0x4D94A3B8), Color(0x00000000), Color(0xFFE2E8F0))
    BtnKind.DARK -> BtnSkin(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF334155), Color(0xFF030712), Color.White)
}

@Composable
fun DdBtn(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: BtnKind = BtnKind.PRIMARY,
    enabled: Boolean = true,
    fontSize: TextUnit = 18.sp,
    height: Dp = 50.dp,
    shine: Boolean = false
) {
    val skin = skinFor(kind)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val down by animateFloatAsState(if (pressed && enabled) 1f else 0f, tween(80), label = "press")
    val haptic = LocalHapticFeedback.current
    val shape = R14
    val shineT by rememberInfiniteTransition(label = "shine").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "shineX"
    )
    Box(
        modifier
            .height(height)
            .padding(bottom = 3.dp)
            .drawBehind {
                drawRoundRect(
                    color = if (enabled) skin.shadow else Color(0xFF020617),
                    topLeft = Offset(0f, 3.dp.toPx()),
                    size = size,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(14.dp.toPx())
                )
            }
            .clip(shape)
            .background(
                if (kind == BtnKind.GHOST) Brush.verticalGradient(listOf(skin.top, skin.bottom))
                else Brush.verticalGradient(listOf(skin.top, skin.bottom))
            )
            .border(1.dp, if (enabled) skin.border else C.line, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled
            ) {
                if (Game.settings.haptics) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                Sfx.click()
                onClick()
            }
    ) {
        if (shine && !Game.settings.lite) {
            Canvas(Modifier.fillMaxSize()) {
                val x = (shineT * 2.4f - 0.4f) * size.width
                rotate(18f) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.45f), Color.Transparent),
                            startX = x - 60.dp.toPx(),
                            endX = x + 60.dp.toPx()
                        ),
                        topLeft = Offset(x - 60.dp.toPx(), -size.height),
                        size = Size(120.dp.toPx(), size.height * 3)
                    )
                }
            }
        }
        Box(
            Modifier.fillMaxSize().padding(bottom = (3f - down * 2f).dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text.uppercase(),
                style = T.btn.copy(fontSize = fontSize, color = if (enabled) skin.fg else C.muted),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GhostBtn(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 14.sp,
    color: Color = C.text2
) {
    DdBtn(text, onClick, modifier, BtnKind.GHOST, fontSize = fontSize, height = 44.dp)
}

@Composable
fun Pill(
    text: String,
    bg: Color = C.panel2,
    fg: Color = C.muted,
    border: Color = Color.Transparent
) {
    Box(
        Modifier
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, border, CircleShape)
            .padding(horizontal = 9.dp, vertical = 2.dp)
    ) {
        Text(text.uppercase(), style = T.tag.copy(fontSize = 8.sp, color = fg), maxLines = 1)
    }
}

@Composable
fun Badge(text: String, color: Color = C.gold, bgAlpha: Float = 0.15f) {
    Box(
        Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = bgAlpha))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 1.dp)
    ) {
        Text(text.uppercase(), style = T.tag.copy(fontSize = 8.sp, color = color), maxLines = 1)
    }
}

@Composable
fun Chip(text: String, selected: Boolean = false, onClick: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(CircleShape)
            .background(if (selected) C.gold.copy(alpha = 0.13f) else C.bg.copy(alpha = 0.7f))
            .border(1.dp, if (selected) C.gold else C.lineSoft, CircleShape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 11.dp, vertical = 6.dp)
    ) {
        Text(
            text.uppercase(),
            style = T.tag.copy(fontSize = 9.sp, color = if (selected) C.gold else C.text2),
            maxLines = 1
        )
    }
}

@Composable
fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(R14)
            .background(C.bg.copy(alpha = 0.72f))
            .border(1.dp, C.lineSoft, R14)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { i, label ->
            Box(
                Modifier
                    .weight(1f)
                    .clip(R10)
                    .background(if (i == selected) Brush.verticalGradient(listOf(Color(0xFFFDE047), Color(0xFFEAB308))) else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent)))
                    .clickable { onSelect(i) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label.uppercase(),
                    style = T.btn.copy(fontSize = 12.sp, color = if (i == selected) Color(0xFF0B0F1A) else C.muted),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/* ===================================================================== */
/*                              CONTAINERS                               */
/* ===================================================================== */

@Composable
fun Glass(
    modifier: Modifier = Modifier,
    radius: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier
            .clip(RoundedCornerShape(radius))
            .background(Brush.verticalGradient(listOf(Color(0xE61E293B), Color(0xF20A1122))))
            .border(1.dp, C.lineSoft, RoundedCornerShape(radius))
            .padding(12.dp),
        content = content
    )
}

@Composable
fun Header(
    title: String,
    sub: String? = null,
    onBack: (() -> Unit)? = null,
    right: @Composable RowScope.() -> Unit = {}
) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Box(
                Modifier.size(40.dp).clip(R12).background(C.panel.copy(alpha = 0.65f))
                    .border(1.dp, C.line, R12)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) { Text("✕", style = T.bodyBold.copy(fontSize = 15.sp, color = C.text2)) }
            Spacer(Modifier.width(10.dp))
        } else {
            Spacer(Modifier.width(2.dp))
        }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title.uppercase(), style = T.title.copy(fontSize = 24.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (sub != null) Text(sub.uppercase(), style = T.sub.copy(fontSize = 9.sp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) { right() }
    }
}

@Composable
fun SectionTitle(text: String, right: String? = null) {
    Row(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text.uppercase(), style = T.sub, modifier = Modifier.weight(1f))
        if (right != null) Text(right.uppercase(), style = T.tag.copy(color = C.gold))
    }
}

@Composable
fun StatRow(label: String, value: String, accent: Color = C.text) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label.uppercase(), style = T.tag, modifier = Modifier.weight(1f))
        Text(value, style = T.bodyBold.copy(fontSize = 14.sp, color = accent))
    }
}

@Composable
fun ProgressBar(progress: Float, modifier: Modifier = Modifier, color: Color = C.gold, height: Dp = 8.dp) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(360), label = "pb")
    Box(
        modifier.fillMaxWidth().height(height).clip(CircleShape)
            .background(Color(0x2E94A3B8))
    ) {
        Box(
            Modifier.fillMaxHeight().fillMaxWidth(animated).clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.7f), color)))
        )
    }
}

@Composable
fun DdInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minHeight: Dp = 46.dp,
    fontSize: TextUnit = 15.sp
) {
    Box(
        modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .clip(R12)
            .background(C.bg.copy(alpha = 0.7f))
            .border(1.dp, C.lineSoft, R12)
            .padding(horizontal = 11.dp, vertical = 11.dp)
    ) {
        if (value.isEmpty() && placeholder.isNotEmpty()) {
            Text(placeholder, style = T.body.copy(fontSize = fontSize, color = C.dim))
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = T.body.copy(color = C.text, fontSize = fontSize),
            singleLine = singleLine,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun Toggle(checked: Boolean, onChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color(0xFF0B0F1A),
            checkedTrackColor = C.gold,
            uncheckedThumbColor = C.muted,
            uncheckedTrackColor = C.panel2
        )
    )
}

@Composable
fun EmptyNote(text: String) {
    Box(Modifier.fillMaxWidth().padding(vertical = 20.dp), contentAlignment = Alignment.Center) {
        Text(text, style = T.tiny, textAlign = TextAlign.Center)
    }
}

/* ===================================================================== */
/*                            SHIELD CARDS                               */
/* ===================================================================== */

class ShieldShape(private val kind: Int = 0) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: androidx.compose.ui.unit.Density): Outline =
        Outline.Generic(shieldPath(kind, size))
}

private fun shieldPath(kind: Int, size: Size): Path {
    val w = size.width
    val h = size.height
    val p = Path()
    when (kind) {
        1 -> {
            val sx = w / 146f
            val sy = h / 220f
            p.moveTo(24 * sx, 0f)
            p.lineTo(122 * sx, 0f)
            p.cubicTo(122 * sx, 15 * sy, 133 * sx, 25 * sy, 146 * sx, 26 * sy)
            p.lineTo(146 * sx, 186 * sy)
            p.cubicTo(146 * sx, 197 * sy, 138 * sx, 204 * sy, 126 * sx, 208 * sy)
            p.lineTo(81 * sx, 220 * sy)
            p.quadraticBezierTo(73 * sx, 224 * sy, 65 * sx, 220 * sy)
            p.lineTo(20 * sx, 208 * sy)
            p.cubicTo(8 * sx, 204 * sy, 0f, 197 * sy, 0f, 186 * sy)
            p.lineTo(0f, 26 * sy)
            p.cubicTo(13 * sx, 25 * sy, 24 * sx, 15 * sy, 24 * sx, 0f)
            p.close()
        }
        2 -> {
            val sx = w / 146f
            val sy = h / 212f
            p.moveTo(73 * sx, 0f)
            p.lineTo(131 * sx, 12 * sy)
            p.quadraticBezierTo(146 * sx, 15 * sy, 146 * sx, 30 * sy)
            p.lineTo(146 * sx, 176 * sy)
            p.lineTo(73 * sx, 212 * sy)
            p.lineTo(0f, 176 * sy)
            p.lineTo(0f, 30 * sy)
            p.quadraticBezierTo(0f, 15 * sy, 15 * sx, 12 * sy)
            p.close()
        }
        3 -> {
            val sx = w / 146f
            val sy = h / 217f
            p.moveTo(22 * sx, 0f)
            p.lineTo(124 * sx, 0f)
            p.cubicTo(124 * sx, 14 * sy, 134 * sx, 20 * sy, 146 * sx, 20 * sy)
            p.lineTo(146 * sx, 186 * sy)
            p.cubicTo(146 * sx, 195 * sy, 138 * sx, 200 * sy, 128 * sx, 203 * sy)
            p.lineTo(80 * sx, 214 * sy)
            p.quadraticBezierTo(73 * sx, 217 * sy, 66 * sx, 214 * sy)
            p.lineTo(18 * sx, 203 * sy)
            p.cubicTo(8 * sx, 200 * sy, 0f, 195 * sy, 0f, 186 * sy)
            p.lineTo(0f, 20 * sy)
            p.cubicTo(12 * sx, 20 * sy, 22 * sx, 14 * sy, 22 * sx, 0f)
            p.close()
        }
        else -> {
            p.moveTo(w * 0.5f, 0f)
            p.lineTo(w, h * 0.07f)
            p.lineTo(w, h * 0.84f)
            p.lineTo(w * 0.5f, h)
            p.lineTo(0f, h * 0.84f)
            p.lineTo(0f, h * 0.07f)
            p.close()
        }
    }
    return p
}

private data class CardPalette(
    val c1: Color, val c2: Color, val c3: Color, val c4: Color, val c5: Color, val tx: Color
)

private fun cardPalette(ovr: Int): CardPalette = when {
    ovr >= 75 -> CardPalette(
        Color(0xFFFFFCB4), Color(0xFFF9F3A7), Color(0xFFDCCF73),
        Color(0xFFC8AD54), Color(0xFFBDAA43), Color(0xFF3A2D0A)
    )
    ovr >= 65 -> CardPalette(
        Color(0xFFFBFDFF), Color(0xFFEEF1F6), Color(0xFFCDD3DB),
        Color(0xFFADB5C0), Color(0xFF98A1AE), Color(0xFF1F2733)
    )
    else -> CardPalette(
        Color(0xFFFFE7CF), Color(0xFFF6D3B3), Color(0xFFDBA877),
        Color(0xFFBF8654), Color(0xFFA56F3F), Color(0xFF35200D)
    )
}

@Composable
fun PlayerCard(
    p: Player,
    modifier: Modifier = Modifier,
    hidden: Boolean = false,
    width: Dp = 150.dp,
    showStats: Boolean = true
) {
    val skin = Game.settings.skin.coerceIn(0, 3)
    val shape = remember(skin) { ShieldShape(skin) }
    val pal = cardPalette(p.ovr)
    val ratio = when (skin) { 1 -> 220f / 146f; 2 -> 212f / 146f; 3 -> 217f / 146f; else -> 222f / 146f }
    val height = width * ratio
    val scale = width.value / 146f
    val stats = remember(p.id) { Db.stats(p) }
    val glow = when {
        p.ovr >= 92 -> Color(0x668A5CF6)
        p.ovr >= 75 -> Color(0x55F0C850)
        p.ovr >= 65 -> Color(0x44BECDE1)
        else -> Color(0x44CD8246)
    }
    val trans = rememberInfiniteTransition(label = "card")
    val sweep by trans.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(tween(4600, easing = LinearEasing), RepeatMode.Restart),
        label = "sweep"
    )
    val iconPulse by trans.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Reverse),
        label = "iconGlow"
    )
    Box(
        modifier
            .width(width)
            .height(height)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(glow.copy(alpha = if (p.ovr >= 92) 0.35f * iconPulse else 0.28f), Color.Transparent),
                        center = center,
                        radius = size.minDimension * 0.62f
                    ),
                    radius = size.minDimension * 0.62f
                )
            }
    ) {
        Box(Modifier.fillMaxSize().clip(shape)) {
            Canvas(Modifier.fillMaxSize()) {
                drawRect(Brush.linearGradient(listOf(pal.c1, pal.c3, pal.c5)))
                drawCardPattern(skin, pal, size)
                if (!Game.settings.lite) {
                    val x = sweep * size.width * 1.9f - size.width * 0.3f
                    rotate(18f) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, Color.White.copy(alpha = 0.38f), Color.Transparent),
                                startX = x - size.width * 0.18f,
                                endX = x + size.width * 0.18f
                            ),
                            topLeft = Offset(x - size.width * 0.18f, -size.height),
                            size = Size(size.width * 0.36f, size.height * 2.4f)
                        )
                    }
                }
                // central silhouette
                val cw = size.width
                val ch = size.height
                val cx = cw * 0.5f
                val headR = cw * 0.135f
                val top = ch * 0.20f
                drawCircle(pal.tx.copy(alpha = 0.22f), headR, Offset(cx, top + headR))
                val body = Path().apply {
                    moveTo(cx - cw * 0.25f, top + headR * 2.6f)
                    cubicTo(cx - cw * 0.25f, top + headR * 1.8f, cx + cw * 0.25f, top + headR * 1.8f, cx + cw * 0.25f, top + headR * 2.6f)
                    lineTo(cx + cw * 0.29f, ch * 0.66f)
                    lineTo(cx - cw * 0.29f, ch * 0.66f)
                    close()
                }
                drawPath(body, pal.tx.copy(alpha = 0.20f))
            }

            // top-left OVR + position
            Column(
                Modifier.align(Alignment.TopStart)
                    .padding(start = (19 * scale).dp, top = (24 * scale).dp)
            ) {
                Text(
                    if (hidden) "?" else "${p.ovr}",
                    style = TextStyle(
                        fontFamily = Barlow, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic,
                        fontSize = (32 * scale).sp, color = pal.tx, lineHeight = (29 * scale).sp
                    )
                )
                Text(
                    if (hidden) "---" else p.pos,
                    style = TextStyle(
                        fontFamily = Barlow, fontWeight = FontWeight.Bold,
                        fontSize = (11 * scale).sp, color = pal.tx.copy(alpha = 0.85f), letterSpacing = 0.4.sp
                    )
                )
                Spacer(Modifier.height((4 * scale).dp))
                Box(Modifier.width((18 * scale).dp).height(1.dp).background(pal.tx.copy(alpha = 0.35f)))
            }
            // flag / crest
            Text(
                if (p.club) "🏟" else Db.flag(p.teamCode),
                fontSize = (16 * scale).sp,
                modifier = Modifier.align(Alignment.TopEnd).padding(end = (18 * scale).dp, top = (22 * scale).dp)
            )

            // name + stats
            Column(
                Modifier.align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = (18 * scale).dp, vertical = (16 * scale).dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    if (hidden) "MYSTERY" else p.name.uppercase(),
                    style = TextStyle(
                        fontFamily = Barlow, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic,
                        fontSize = (if (p.name.length > 13) 14f else if (p.name.length > 9) 16f else 18f).times(scale).sp,
                        color = pal.tx, letterSpacing = 0.4.sp, lineHeight = (17 * scale).sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (showStats && !hidden) {
                    Spacer(Modifier.height((4 * scale).dp))
                    Column(Modifier.fillMaxWidth()) {
                        stats.chunked(2).forEach { row ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                row.forEach { (label, value) ->
                                    Row(
                                        Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        Text(
                                            "$value",
                                            style = TextStyle(
                                                fontFamily = Barlow, fontWeight = FontWeight.ExtraBold,
                                                fontSize = (12 * scale).sp, color = pal.tx, lineHeight = (13 * scale).sp
                                            )
                                        )
                                        Spacer(Modifier.width((3 * scale).dp))
                                        Text(
                                            label,
                                            style = TextStyle(
                                                fontFamily = Barlow, fontWeight = FontWeight.Bold,
                                                fontSize = (9 * scale).sp, color = pal.tx.copy(alpha = 0.72f),
                                                lineHeight = (12 * scale).sp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (!hidden) {
                    Text(
                        p.teamName.uppercase(),
                        style = TextStyle(
                            fontFamily = Barlow, fontWeight = FontWeight.Bold,
                            fontSize = (9 * scale).sp, color = pal.tx.copy(alpha = 0.7f)
                        ),
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // outline
            Canvas(Modifier.fillMaxSize()) {
                val path = shieldPath(skin, size)
                drawPath(path, Color.White.copy(alpha = if (p.ovr >= 92) 0.75f else 0.42f), style = Stroke(width = 1.4.dp.toPx()))
                if (p.ovr >= 92) {
                    drawPath(path, Color(0xFFD8B4FE).copy(alpha = 0.5f), style = Stroke(width = 2.6.dp.toPx()))
                }
            }
        }
        if (hidden) {
            Box(
                Modifier.fillMaxSize().clip(shape).background(Color(0xCC020617)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("?", style = T.hero.copy(fontSize = (52 * scale).sp, color = C.gold))
                    Text("MYSTERY", style = T.tag.copy(fontSize = (9 * scale).sp, color = C.muted))
                }
            }
        }
    }
}

private fun DrawScope.drawCardPattern(skin: Int, pal: CardPalette, size: Size) {
    val w = size.width
    val h = size.height
    when (skin) {
        1 -> {
            drawRect(
                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.30f), Color.Transparent)),
                size = Size(w, h * 0.52f)
            )
            for (i in 0..12) {
                val x = w * (0.30f + i * 0.055f)
                drawLine(
                    Color.White.copy(alpha = 0.13f),
                    Offset(x, 0f),
                    Offset(x - w * 0.24f, h * 0.52f),
                    strokeWidth = 3.dp.toPx()
                )
            }
            drawRect(pal.c1.copy(alpha = 0.8f), topLeft = Offset(0f, h * 0.52f), size = Size(w, h * 0.062f))
            drawRect(pal.c5.copy(alpha = 0.28f), topLeft = Offset(0f, h * 0.58f), size = Size(w, h * 0.42f))
        }
        2 -> {
            drawRect(pal.c4.copy(alpha = 0.35f), size = Size(w, h * 0.25f))
            drawRect(pal.c3.copy(alpha = 0.65f), topLeft = Offset(0f, h * 0.25f), size = Size(w, h * 0.27f))
            drawCircle(pal.c1.copy(alpha = 0.45f), w * 0.24f, Offset(w * 0.62f, h * 0.25f))
            drawCircle(pal.c3.copy(alpha = 0.35f), w * 0.21f, Offset(w * 0.62f, h * 0.25f))
            drawRect(pal.c3.copy(alpha = 0.5f), topLeft = Offset(0f, h * 0.52f), size = Size(w, h * 0.08f))
        }
        3 -> {
            drawRect(
                Brush.radialGradient(listOf(Color.White.copy(alpha = 0.42f), Color.Transparent), center = Offset(w * 0.78f, h * 0.28f), radius = w * 0.7f)
            )
            drawRect(pal.c2.copy(alpha = 0.55f), topLeft = Offset(0f, h * 0.655f), size = Size(w, h * 0.345f))
            for (i in 0..5) {
                drawLine(
                    pal.c4.copy(alpha = 0.35f),
                    Offset(0f, h * (0.42f + i * 0.05f)),
                    Offset(w, h * (0.20f + i * 0.05f)),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }
        else -> {
            drawRect(
                Brush.radialGradient(listOf(Color.White.copy(alpha = 0.34f), Color.Transparent), center = Offset(w * 0.5f, h * 0.26f), radius = w * 0.75f)
            )
            for (i in 0..8) {
                drawLine(
                    Color.White.copy(alpha = 0.10f),
                    Offset(w * (0.08f + i * 0.06f), 0f),
                    Offset(w * (0.30f + i * 0.06f), h * 0.46f),
                    strokeWidth = 2.dp.toPx()
                )
            }
            drawRect(pal.c1.copy(alpha = 0.28f), topLeft = Offset(0f, h * 0.56f), size = Size(w, h * 0.44f))
        }
    }
}

/* ===================================================================== */
/*                                PITCH                                  */
/* ===================================================================== */

@Composable
fun MiniPitch(formation: String, modifier: Modifier = Modifier, accent: Color = C.gold, active: Boolean = false) {
    val rows = Db.minPitch(formation)
    Box(
        modifier
            .clip(R10)
            .background(Brush.verticalGradient(listOf(Color(0xFF15803D), Color(0xFF166534))))
            .border(1.dp, Color.White.copy(alpha = 0.75f), R10)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val step = size.height / 12f
            for (i in 0 until 12) {
                if (i % 2 == 1) {
                    drawRect(Color(0xFF166534).copy(alpha = 0.8f), topLeft = Offset(0f, i * step), size = Size(size.width, step))
                }
            }
            drawLine(Color.White.copy(alpha = 0.55f), Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 1.dp.toPx())
            drawCircle(
                Color.Transparent,
                radius = size.width * 0.16f,
                center = center,
                style = Stroke(1.dp.toPx())
            )
            drawCircle(Color.White.copy(alpha = 0.55f), 1.6.dp.toPx(), center)
            val boxW = size.width * 0.46f
            val boxH = size.height * 0.11f
            drawRect(Color.White.copy(alpha = 0.0f), topLeft = Offset((size.width - boxW) / 2, 0f), size = Size(boxW, boxH), style = Stroke(1.dp.toPx()))
            drawRect(Color.White.copy(alpha = 0.0f), topLeft = Offset((size.width - boxW) / 2, size.height - boxH), size = Size(boxW, boxH), style = Stroke(1.dp.toPx()))
        }
        Column(
            Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            rows.forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    row.forEach { _ ->
                        Box(
                            Modifier.size(if (active) 7.dp else 6.dp).clip(CircleShape)
                                .background(if (active) accent else Color.White.copy(alpha = 0.92f))
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawShirt(color: Color, valid: Boolean, stroke: Color) {
    val w = size.width
    val h = size.height
    val p = Path().apply {
        moveTo(w * 0.34f, h * 0.05f)
        lineTo(w * 0.02f, h * 0.24f)
        lineTo(w * 0.14f, h * 0.50f)
        lineTo(w * 0.27f, h * 0.43f)
        lineTo(w * 0.27f, h * 0.95f)
        lineTo(w * 0.73f, h * 0.95f)
        lineTo(w * 0.73f, h * 0.43f)
        lineTo(w * 0.86f, h * 0.50f)
        lineTo(w * 0.98f, h * 0.24f)
        lineTo(w * 0.66f, h * 0.05f)
        quadraticBezierTo(w * 0.55f, h * 0.20f, w * 0.50f, h * 0.20f)
        quadraticBezierTo(w * 0.45f, h * 0.20f, w * 0.34f, h * 0.05f)
        close()
    }
    drawPath(p, if (valid) C.gold else color)
    drawPath(p, stroke, style = Stroke(width = if (valid) 2.dp.toPx() else 1.4.dp.toPx()))
    if (valid) {
        drawPath(p, Color.White.copy(alpha = 0.55f), style = Stroke(width = 1.dp.toPx()))
    }
}

@Composable
fun Pitch(
    formation: String,
    lineup: List<Player?>,
    valid: List<Int>,
    onSlot: (Int) -> Unit,
    teamColor: Color = C.p1,
    modifier: Modifier = Modifier,
    interactive: Boolean = true
) {
    val rows = Db.minPitch(formation)
    val pulse by rememberInfiniteTransition(label = "slot").animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(720, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    BoxWithConstraints(
        modifier
            .clip(R16)
            .background(Brush.verticalGradient(listOf(Color(0xFF0B3B2E), Color(0xFF05231A))))
            .border(2.dp, Color(0xFF064E3B), R16)
    ) {
        val shirt = min(maxWidth.value * 0.18f, maxHeight.value / (rows.size + 1.2f)).coerceIn(26f, 58f)
        Canvas(Modifier.fillMaxSize()) {
            val stripe = size.height / 12f
            for (i in 0 until 12) {
                if (i % 2 == 0) {
                    drawRect(Color(0xFF15803D).copy(alpha = 0.55f), topLeft = Offset(0f, i * stripe), size = Size(size.width, stripe))
                }
            }
            drawLine(Color.White.copy(alpha = 0.30f), Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 1.6.dp.toPx())
            drawCircle(Color.Transparent, size.width * 0.135f, center, style = Stroke(1.6.dp.toPx()))
            drawCircle(Color.White.copy(alpha = 0.5f), 2.dp.toPx(), center)
            val boxW = size.width * 0.593f
            val boxH = size.height * 0.157f
            drawRect(Color.Transparent, Offset((size.width - boxW) / 2f, 0f), Size(boxW, boxH), style = Stroke(1.6.dp.toPx()))
            drawRect(Color.Transparent, Offset((size.width - boxW) / 2f, size.height - boxH), Size(boxW, boxH), style = Stroke(1.6.dp.toPx()))
            val gaW = size.width * 0.27f
            val gaH = size.height * 0.055f
            drawRect(Color.Transparent, Offset((size.width - gaW) / 2f, 0f), Size(gaW, gaH), style = Stroke(1.4.dp.toPx()))
            drawRect(Color.Transparent, Offset((size.width - gaW) / 2f, size.height - gaH), Size(gaW, gaH), style = Stroke(1.4.dp.toPx()))
        }
        Column(
            Modifier.fillMaxSize().padding(vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            var index = 0
            rows.forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    row.forEach { slotPos ->
                        val i = index++
                        val player = lineup.getOrNull(i)
                        val isValid = valid.contains(i)
                        Column(
                            Modifier
                                .weight(1f)
                                .padding(horizontal = 1.dp)
                                .then(if (interactive) Modifier.clickable { onSlot(i) } else Modifier),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                Modifier.size((shirt * 1.12f).dp, shirt.dp).scale(
                                    when {
                                        isValid -> 1f + 0.09f * (pulse - 0.6f) / 0.4f
                                        else -> 1f
                                    }
                                ),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(Modifier.fillMaxSize()) {
                                    drawShirt(
                                        color = if (player != null) teamColor else Color(0xFF334155),
                                        valid = isValid,
                                        stroke = if (player != null) Color.White else Color(0xFF0F172A)
                                    )
                                }
                                Text(
                                    if (player != null) "${player.ovr}" else slotPos,
                                    style = T.btn.copy(
                                        fontSize = (shirt * 0.34f).coerceIn(8f, 16f).sp,
                                        color = if (isValid) Color(0xFF1A1200) else if (player != null) Color(0xFF0B0F1A) else Color(0xFF94A3B8)
                                    ),
                                    maxLines = 1
                                )
                            }
                            Text(
                                player?.name?.split(" ")?.last()?.take(10) ?: "",
                                style = T.tag.copy(
                                    fontSize = (shirt * 0.23f).coerceIn(7f, 10f).sp,
                                    color = Color.White.copy(alpha = 0.9f)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/* ===================================================================== */
/*                             SMALL UI BITS                             */
/* ===================================================================== */

@Composable
fun Reel(
    label: String,
    value: String,
    top: Color,
    bottom: Color,
    fg: Color,
    modifier: Modifier = Modifier,
    spinning: Boolean = false
) {
    Column(
        modifier
            .clip(R14)
            .background(Brush.verticalGradient(listOf(top, bottom)))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            label.uppercase(),
            style = T.btn.copy(fontSize = 11.sp, color = if (fg == Color.Black) Color.Black.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.85f), letterSpacing = 1.5.sp)
        )
        Box(
            Modifier.fillMaxWidth().height(52.dp).clip(R12)
                .background(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF0F172A))))
                .border(2.dp, Color(0xFF475569), R12),
            contentAlignment = Alignment.Center
        ) {
            Text(
                value.uppercase(),
                style = T.btn.copy(fontSize = if (value.length > 10) 15.sp else 19.sp, color = Color.White),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            if (spinning) {
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.35f), Color.Transparent, Color.Black.copy(alpha = 0.35f)))))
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
        AnimatedVisibility(visible = visible, enter = fadeIn(tween(180)), exit = fadeOut(tween(220))) {
            Box(
                Modifier
                    .padding(bottom = 88.dp)
                    .clip(R12)
                    .background(Color(0xFF0F172A).copy(alpha = 0.97f))
                    .border(1.dp, C.gold.copy(alpha = 0.55f), R12)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(shown, style = T.bodyBold.copy(fontSize = 13.sp), textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun Confetti(visible: Boolean) {
    if (!visible || Game.settings.lite) return
    val t by rememberInfiniteTransition(label = "confetti").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2800, easing = LinearEasing), RepeatMode.Restart),
        label = "fall"
    )
    Canvas(Modifier.fillMaxSize()) {
        val palette = listOf(C.gold, C.p2, Color.White, C.green, C.violet)
        repeat(48) { i ->
            val seed = ((i * 37) % 100) / 100f
            val speed = 0.55f + ((i * 13) % 45) / 100f
            val x = seed * size.width
            val y = (((t * speed) + i * 0.137f) % 1f) * size.height
            drawRect(
                color = palette[i % palette.size].copy(alpha = 0.85f),
                topLeft = Offset(x, y),
                size = Size(6.dp.toPx(), 11.dp.toPx())
            )
        }
    }
}

@Composable
fun Meter(value: Float, color: Color = C.gold, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(Color(0xFF1E293B))) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(value.coerceIn(0f, 1f)).clip(CircleShape).background(color))
    }
}
