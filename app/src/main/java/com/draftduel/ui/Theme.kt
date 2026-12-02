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
    val line = Color(0xFF243352)
    val gold = Color(0xFFFACC15)
    val gold2 = Color(0xFFCA8A04)
    val blue = Color(0xFF38BDF8)
    val blue2 = Color(0xFF2563EB)
    val green = Color(0xFF22C55E)
    val grass = Color(0xFF15803D)
    val red = Color(0xFFEF4444)
    val text = Color(0xFFF8FAFC)
    val muted = Color(0xFF94A3B8)
    val p1 = Color(0xFF38BDF8)
    val p2 = Color(0xFFF43F5E)
}

object T {
    val hero = TextStyle(
        fontFamily = Barlow, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic,
        fontSize = 42.sp, color = C.text, letterSpacing = 0.5.sp
    )
    val title = TextStyle(
        fontFamily = Barlow, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic,
        fontSize = 28.sp, color = C.text
    )
    val sub = TextStyle(
        fontFamily = Barlow, fontWeight = FontWeight.Bold,
        fontSize = 12.sp, color = C.muted, letterSpacing = 1.4.sp
    )
    val tag = TextStyle(
        fontFamily = Barlow, fontWeight = FontWeight.Bold,
        fontSize = 10.sp, color = C.muted, letterSpacing = 1.2.sp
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
        fontSize = 18.sp, letterSpacing = 0.6.sp
    )
    val big = TextStyle(
        fontFamily = Barlow, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic,
        fontSize = 22.sp, color = C.text
    )
    val tiny = TextStyle(
        fontFamily = Barlow, fontWeight = FontWeight.Bold,
        fontSize = 11.sp, color = C.muted
    )
}

val R12 = RoundedCornerShape(12)
val R16 = RoundedCornerShape(16)
val R20 = RoundedCornerShape(20)
val R24 = RoundedCornerShape(24)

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
