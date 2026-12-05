package io.github.usltd.a2p.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Stitch uses browser stand-ins; use the Android system sans-serif family on device.
private fun type(size: Int, line: Int, weight: FontWeight = FontWeight.Normal, tracking: Double = 0.0) = TextStyle(
    fontFamily = FontFamily.SansSerif, fontSize = size.sp, lineHeight = line.sp,
    fontWeight = weight, letterSpacing = tracking.sp
)
internal val A2PTypography = Typography(
    displaySmall = type(36, 42, FontWeight.SemiBold, -0.5),
    headlineLarge = type(28, 34, FontWeight.SemiBold, -0.25),
    headlineMedium = type(22, 28, FontWeight.SemiBold),
    titleLarge = type(20, 26, FontWeight.SemiBold),
    titleMedium = type(16, 22, FontWeight.Medium),
    titleSmall = type(14, 20, FontWeight.SemiBold, 0.1),
    bodyLarge = type(16, 24), bodyMedium = type(14, 20, tracking = 0.1),
    bodySmall = type(12, 16, tracking = 0.2),
    labelLarge = type(14, 20, FontWeight.SemiBold, 0.1),
    labelMedium = type(12, 16, FontWeight.Medium, 0.3),
    labelSmall = type(11, 14, FontWeight.Medium, 0.3)
)
