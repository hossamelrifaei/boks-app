package com.hossamelrifaei.boks.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.hossamelrifaei.boks.resources.Res
import com.hossamelrifaei.boks.resources.dm_sans_black
import com.hossamelrifaei.boks.resources.dm_sans_bold
import com.hossamelrifaei.boks.resources.dm_sans_medium
import com.hossamelrifaei.boks.resources.dm_sans_regular
import com.hossamelrifaei.boks.resources.dm_sans_semibold
import com.hossamelrifaei.boks.resources.instrument_serif
import org.jetbrains.compose.resources.Font

internal val Navy = Color(0xFF14202B)
internal val Cream = Color(0xFFFCFCF7)
internal val Gold = Color(0xFFC9B88A)
internal val DarkGold = Color(0xFF6B5732)
internal val GreyOnCream = Color(0xFF666E6D)
internal val LineOnCream = Color(0xFFE2E2DA)
internal val RedOnCream = Color(0xFFB3261E)

private val Colors = darkColorScheme(
    primary = Cream,
    onPrimary = Navy,
    secondary = Gold,
    onSecondary = Navy,
    secondaryContainer = Gold,
    onSecondaryContainer = Navy,
    background = Navy,
    onBackground = Cream,
    surface = Navy,
    onSurface = Cream,
    onSurfaceVariant = Color(0xFFAEB8C1),
    surfaceContainerLow = Color(0xFF1A2733),
    surfaceContainer = Color(0xFF1D2B38),
    surfaceContainerHigh = Color(0xFF22313F),
    surfaceContainerHighest = Color(0xFF1D2B38),
    outline = Color(0xFF7C8893),
    outlineVariant = Color(0xFF35434F),
)

@Composable
internal fun serif() = FontFamily(Font(Res.font.instrument_serif))

@Composable
internal fun BoksTheme(content: @Composable () -> Unit) {
    val sans = FontFamily(
        Font(Res.font.dm_sans_regular, FontWeight.Normal),
        Font(Res.font.dm_sans_medium, FontWeight.Medium),
        Font(Res.font.dm_sans_semibold, FontWeight.SemiBold),
        Font(Res.font.dm_sans_bold, FontWeight.Bold),
        Font(Res.font.dm_sans_black, FontWeight.Black),
    )
    // Material's wide letter spacing does not suit this font.
    fun TextStyle.sans() = copy(fontFamily = sans, letterSpacing = 0.sp)
    val base = Typography()
    MaterialTheme(
        colorScheme = Colors,
        typography = Typography(
            displayLarge = base.displayLarge.sans(),
            displayMedium = base.displayMedium.sans(),
            displaySmall = base.displaySmall.sans(),
            headlineLarge = base.headlineLarge.sans(),
            headlineMedium = base.headlineMedium.sans(),
            headlineSmall = base.headlineSmall.sans(),
            titleLarge = base.titleLarge.sans(),
            titleMedium = base.titleMedium.sans(),
            titleSmall = base.titleSmall.sans(),
            bodyLarge = base.bodyLarge.sans(),
            bodyMedium = base.bodyMedium.sans(),
            bodySmall = base.bodySmall.sans(),
            labelLarge = base.labelLarge.sans(),
            labelMedium = base.labelMedium.sans(),
            labelSmall = base.labelSmall.sans(),
        ),
        content = content,
    )
}
