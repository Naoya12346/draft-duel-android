package com.draftduel.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.draftduel.R

val Barlow = FontFamily(
    Font(R.font.barlow_condensed_regular, FontWeight.Normal),
    Font(R.font.barlow_condensed_bold, FontWeight.Bold),
    Font(R.font.barlow_condensed_bolditalic, FontWeight.Bold, FontStyle.Italic),
    Font(R.font.barlow_condensed_extrabolditalic, FontWeight.ExtraBold, FontStyle.Italic)
)

object C {
    val bg = Color(0xFF020617)
    val bg2 = Color(0xFF0B1224)
    val panel = Color(0xFF111B33)
    val panel2 = Color(0xFF16223F)
    val field = Color(0xFF0A1224)
    val line = Color(0xFF243352)
    val lineSoft = Color(0x2E94A3B8)
    val gold = Color(0xFFFACC15)
    val gold2 = Color(0xFFF5B800)
    val goldDeep = Color(0xFFCA8A04)
    val blue = Color(0xFF38BDF8)
    val blue2 = Color(0xFF2563EB)
    val blueDeep = Color(0xFF1D4ED8)
    val cyan = Color(0xFF22D3EE)
    val teal = Color(0xFF5EEAD4)
    val green = Color(0xFF22C55E)
    val grass = Color(0xFF15803D)
    val grass2 = Color(0xFF166534)
    val red = Color(0xFFEF4444)
    val red2 = Color(0xFFB91C1C)
    val violet = Color(0xFFA855F7)
    val text = Color(0xFFF8FAFC)
    val text2 = Color(0xFFE2E8F0)
    val muted = Color(0xFF94A3B8)
    val dim = Color(0xFF64748B)

    // P1 is gold, P2 is blue — matches the web game
    val p1 = Color(0xFFFACC15)
    val p2 = Color(0xFF38BDF8)

    fun player(i: Int): Color = if (i == 0) p1 else p2
}

object T {
    val hero = TextStyle(
        fontFamily = Barlow, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic,
        fontSize = 42.sp, color = C.text, letterSpacing = 0.2.sp, lineHeight = 40.sp
    )
    val display = TextStyle(
        fontFamily = Barlow, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic,
        fontSize = 34.sp, color = C.text, lineHeight = 34.sp
    )
    val title = TextStyle(
        fontFamily = Barlow, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic,
        fontSize = 26.sp, color = C.text, lineHeight = 28.sp
    )
    val sub = TextStyle(
        fontFamily = Barlow, fontWeight = FontWeight.Bold,
        fontSize = 11.sp, color = C.muted, letterSpacing = 1.8.sp
    )
    val tag = TextStyle(
        fontFamily = Barlow, fontWeight = FontWeight.Bold,
        fontSize = 9.sp, color = C.muted, letterSpacing = 1.2.sp
    )
    val body = TextStyle(
        fontFamily = Barlow, fontWeight = FontWeight.Normal,
        fontSize = 15.sp, color = C.text
    )
    val bodyBold = TextStyle(
        fontFamily = Barlow, fontWeight = FontWeight.Bold,
        fontSize = 15.sp, color = C.text
    )
    val btn = TextStyle(
        fontFamily = Barlow, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic,
        fontSize = 18.sp, letterSpacing = 0.6.sp, lineHeight = 20.sp
    )
    val big = TextStyle(
        fontFamily = Barlow, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic,
        fontSize = 22.sp, color = C.text
    )
    val tiny = TextStyle(
        fontFamily = Barlow, fontWeight = FontWeight.Bold,
        fontSize = 11.sp, color = C.muted, lineHeight = 14.sp
    )
    val num = TextStyle(
        fontFamily = Barlow, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic,
        fontSize = 30.sp, color = C.text, lineHeight = 30.sp
    )
}

val R10 = RoundedCornerShape(10)
val R12 = RoundedCornerShape(12)
val R14 = RoundedCornerShape(14)
val R16 = RoundedCornerShape(16)
val R18 = RoundedCornerShape(18)
val R20 = RoundedCornerShape(20)
val R24 = RoundedCornerShape(24)

/** Max content width used to keep the phone layout centred on tablets. */
val AppWidth = 500.dp

@Composable
fun DdTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = C.gold,
            onPrimary = Color.Black,
            secondary = C.blue,
            background = C.bg,
            surface = C.panel,
            onSurface = C.text
        ),
        typography = MaterialTheme.typography,
        content = content
    )
}
