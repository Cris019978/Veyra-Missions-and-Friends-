package com.example.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt

/**
 * Convierte cualquier color hex (incluyendo valores antiguos guardados en perfil)
 * a su equivalente monocromático por luminancia percibida.
 */
fun parseMonochromeColor(hex: String, fallback: Color): Color {
  val parsed = runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrElse { fallback }
  return parsed.toMonochrome()
}

fun Color.toMonochrome(): Color {
  val luma = (0.299f * red + 0.587f * green + 0.114f * blue).coerceIn(0f, 1f)
  return Color(red = luma, green = luma, blue = luma, alpha = alpha)
}

fun Color.contrastOnColor(): Color {
  val luma = 0.299f * red + 0.587f * green + 0.114f * blue
  return if (luma > 0.48f) Color.Black else Color.White
}

fun Int.toMonochromeArgb(): Int {
  val a = (this ushr 24) and 0xFF
  val r = (this ushr 16) and 0xFF
  val g = (this ushr 8) and 0xFF
  val b = this and 0xFF
  val luma = (0.299f * r + 0.587f * g + 0.114f * b).roundToInt().coerceIn(0, 255)
  return (a shl 24) or (luma shl 16) or (luma shl 8) or luma
}

// 1. Negro Puro (Monocromo Alto Contraste)
val MonoPureLight = lightColorScheme(
  primary = Color(0xFF111111),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFE0E0E0),
  onPrimaryContainer = Color(0xFF000000),
  secondary = Color(0xFF474747),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFEAEAEA),
  onSecondaryContainer = Color(0xFF000000),
  tertiary = Color(0xFF6B6B6B),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFDCDCDC),
  onTertiaryContainer = Color(0xFF000000),
  background = Color(0xFFFAFAFA),
  onBackground = Color(0xFF000000),
  surface = Color(0xFFFAFAFA),
  onSurface = Color(0xFF000000),
  surfaceVariant = Color(0xFFE2E2E2),
  onSurfaceVariant = Color(0xFF2E2E2E),
  surfaceContainerLowest = Color(0xFFFFFFFF),
  surfaceContainerLow = Color(0xFFF3F3F3),
  surfaceContainer = Color(0xFFECECEC),
  surfaceContainerHigh = Color(0xFFE3E3E3),
  surfaceContainerHighest = Color(0xFFDADADA),
  outline = Color(0xFF666666),
  outlineVariant = Color(0xFFCFCFCF),
  error = Color(0xFF262626),
  onError = Color(0xFFFFFFFF),
  errorContainer = Color(0xFFE5E5E5),
  onErrorContainer = Color(0xFF000000),
)

val MonoPureDark = darkColorScheme(
  primary = Color(0xFFFFFFFF),
  onPrimary = Color(0xFF000000),
  primaryContainer = Color(0xFF1A1A1A),
  onPrimaryContainer = Color(0xFFFFFFFF),
  secondary = Color(0xFFD4D4D4),
  onSecondary = Color(0xFF000000),
  secondaryContainer = Color(0xFF141414),
  onSecondaryContainer = Color(0xFFE5E5E5),
  tertiary = Color(0xFFA3A3A3),
  onTertiary = Color(0xFF000000),
  tertiaryContainer = Color(0xFF101010),
  onTertiaryContainer = Color(0xFFD4D4D4),
  background = Color(0xFF000000),
  onBackground = Color(0xFFF5F5F5),
  surface = Color(0xFF000000),
  onSurface = Color(0xFFF5F5F5),
  surfaceVariant = Color(0xFF161616),
  onSurfaceVariant = Color(0xFFA3A3A3),
  surfaceContainerLowest = Color(0xFF000000),
  surfaceContainerLow = Color(0xFF050505),
  surfaceContainer = Color(0xFF0A0A0A),
  surfaceContainerHigh = Color(0xFF111111),
  surfaceContainerHighest = Color(0xFF181818),
  outline = Color(0xFF3D3D3D),
  outlineVariant = Color(0xFF202020),
  error = Color(0xFFE5E5E5),
  onError = Color(0xFF000000),
  errorContainer = Color(0xFF1A1A1A),
  onErrorContainer = Color(0xFFFFFFFF),
)

// 2. Grafito (Carbón Oscuro)
val MonoGraphiteLight = lightColorScheme(
  primary = Color(0xFF242424),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFDADADA),
  onPrimaryContainer = Color(0xFF000000),
  secondary = Color(0xFF545454),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFE5E5E5),
  onSecondaryContainer = Color(0xFF000000),
  tertiary = Color(0xFF737373),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFD6D6D6),
  onTertiaryContainer = Color(0xFF000000),
  background = Color(0xFFF4F4F4),
  onBackground = Color(0xFF000000),
  surface = Color(0xFFF4F4F4),
  onSurface = Color(0xFF000000),
  surfaceVariant = Color(0xFFDCDCDC),
  onSurfaceVariant = Color(0xFF333333),
  surfaceContainerLowest = Color(0xFFFCFCFC),
  surfaceContainerLow = Color(0xFFEDEDED),
  surfaceContainer = Color(0xFFE6E6E6),
  surfaceContainerHigh = Color(0xFFDFDFDF),
  surfaceContainerHighest = Color(0xFFD6D6D6),
  outline = Color(0xFF6B6B6B),
  outlineVariant = Color(0xFFC9C9C9),
  error = Color(0xFF2E2E2E),
  onError = Color(0xFFFFFFFF),
  errorContainer = Color(0xFFE0E0E0),
  onErrorContainer = Color(0xFF000000),
)

val MonoGraphiteDark = darkColorScheme(
  primary = Color(0xFFEBEBEB),
  onPrimary = Color(0xFF000000),
  primaryContainer = Color(0xFF1E1E1E),
  onPrimaryContainer = Color(0xFFF5F5F5),
  secondary = Color(0xFFC4C4C4),
  onSecondary = Color(0xFF000000),
  secondaryContainer = Color(0xFF171717),
  onSecondaryContainer = Color(0xFFE0E0E0),
  tertiary = Color(0xFF969696),
  onTertiary = Color(0xFF000000),
  tertiaryContainer = Color(0xFF121212),
  onTertiaryContainer = Color(0xFFCFCFCF),
  background = Color(0xFF050505),
  onBackground = Color(0xFFEDEDED),
  surface = Color(0xFF050505),
  onSurface = Color(0xFFEDEDED),
  surfaceVariant = Color(0xFF1A1A1A),
  onSurfaceVariant = Color(0xFFA3A3A3),
  surfaceContainerLowest = Color(0xFF020202),
  surfaceContainerLow = Color(0xFF090909),
  surfaceContainer = Color(0xFF0E0E0E),
  surfaceContainerHigh = Color(0xFF151515),
  surfaceContainerHighest = Color(0xFF1D1D1D),
  outline = Color(0xFF424242),
  outlineVariant = Color(0xFF242424),
  error = Color(0xFFDCDCDC),
  onError = Color(0xFF000000),
  errorContainer = Color(0xFF1D1D1D),
  onErrorContainer = Color(0xFFF2F2F2),
)

// 3. Plata Táctica
val MonoSilverLight = lightColorScheme(
  primary = Color(0xFF333333),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFD4D4D4),
  onPrimaryContainer = Color(0xFF000000),
  secondary = Color(0xFF5E5E5E),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFE3E3E3),
  onSecondaryContainer = Color(0xFF000000),
  tertiary = Color(0xFF7D7D7D),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFD8D8D8),
  onTertiaryContainer = Color(0xFF000000),
  background = Color(0xFFF6F6F6),
  onBackground = Color(0xFF000000),
  surface = Color(0xFFF6F6F6),
  onSurface = Color(0xFF000000),
  surfaceVariant = Color(0xFFE0E0E0),
  onSurfaceVariant = Color(0xFF363636),
  surfaceContainerLowest = Color(0xFFFFFFFF),
  surfaceContainerLow = Color(0xFFEFEFEF),
  surfaceContainer = Color(0xFFE8E8E8),
  surfaceContainerHigh = Color(0xFFE1E1E1),
  surfaceContainerHighest = Color(0xFFD8D8D8),
  outline = Color(0xFF6E6E6E),
  outlineVariant = Color(0xFFCCCCCC),
  error = Color(0xFF363636),
  onError = Color(0xFFFFFFFF),
  errorContainer = Color(0xFFE2E2E2),
  onErrorContainer = Color(0xFF000000),
)

val MonoSilverDark = darkColorScheme(
  primary = Color(0xFFD8D8D8),
  onPrimary = Color(0xFF000000),
  primaryContainer = Color(0xFF202020),
  onPrimaryContainer = Color(0xFFF5F5F5),
  secondary = Color(0xFFB3B3B3),
  onSecondary = Color(0xFF000000),
  secondaryContainer = Color(0xFF161616),
  onSecondaryContainer = Color(0xFFE0E0E0),
  tertiary = Color(0xFF8C8C8C),
  onTertiary = Color(0xFF000000),
  tertiaryContainer = Color(0xFF121212),
  onTertiaryContainer = Color(0xFFCCCCCC),
  background = Color(0xFF040404),
  onBackground = Color(0xFFEBEBEB),
  surface = Color(0xFF040404),
  onSurface = Color(0xFFEBEBEB),
  surfaceVariant = Color(0xFF191919),
  onSurfaceVariant = Color(0xFFA6A6A6),
  surfaceContainerLowest = Color(0xFF010101),
  surfaceContainerLow = Color(0xFF080808),
  surfaceContainer = Color(0xFF0D0D0D),
  surfaceContainerHigh = Color(0xFF141414),
  surfaceContainerHighest = Color(0xFF1C1C1C),
  outline = Color(0xFF454545),
  outlineVariant = Color(0xFF242424),
  error = Color(0xFFD4D4D4),
  onError = Color(0xFF000000),
  errorContainer = Color(0xFF1D1D1D),
  onErrorContainer = Color(0xFFF0F0F0),
)

// 4. Ceniza Mate
val MonoAshLight = lightColorScheme(
  primary = Color(0xFF474747),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFD8D8D8),
  onPrimaryContainer = Color(0xFF000000),
  secondary = Color(0xFF666666),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFE4E4E4),
  onSecondaryContainer = Color(0xFF000000),
  tertiary = Color(0xFF828282),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFDCDCDC),
  onTertiaryContainer = Color(0xFF000000),
  background = Color(0xFFF0F0F0),
  onBackground = Color(0xFF000000),
  surface = Color(0xFFF0F0F0),
  onSurface = Color(0xFF000000),
  surfaceVariant = Color(0xFFDADADA),
  onSurfaceVariant = Color(0xFF383838),
  surfaceContainerLowest = Color(0xFFFBFBFB),
  surfaceContainerLow = Color(0xFFEAEAEA),
  surfaceContainer = Color(0xFFE3E3E3),
  surfaceContainerHigh = Color(0xFFDCDCDC),
  surfaceContainerHighest = Color(0xFFD3D3D3),
  outline = Color(0xFF707070),
  outlineVariant = Color(0xFFC8C8C8),
  error = Color(0xFF3D3D3D),
  onError = Color(0xFFFFFFFF),
  errorContainer = Color(0xFFDFDFDF),
  onErrorContainer = Color(0xFF000000),
)

val MonoAshDark = darkColorScheme(
  primary = Color(0xFFC4C4C4),
  onPrimary = Color(0xFF000000),
  primaryContainer = Color(0xFF222222),
  onPrimaryContainer = Color(0xFFF0F0F0),
  secondary = Color(0xFFA3A3A3),
  onSecondary = Color(0xFF000000),
  secondaryContainer = Color(0xFF181818),
  onSecondaryContainer = Color(0xFFDBDBDB),
  tertiary = Color(0xFF858585),
  onTertiary = Color(0xFF000000),
  tertiaryContainer = Color(0xFF141414),
  onTertiaryContainer = Color(0xFFC9C9C9),
  background = Color(0xFF080808),
  onBackground = Color(0xFFE5E5E5),
  surface = Color(0xFF080808),
  onSurface = Color(0xFFE5E5E5),
  surfaceVariant = Color(0xFF1D1D1D),
  onSurfaceVariant = Color(0xFF9E9E9E),
  surfaceContainerLowest = Color(0xFF040404),
  surfaceContainerLow = Color(0xFF0C0C0C),
  surfaceContainer = Color(0xFF111111),
  surfaceContainerHigh = Color(0xFF181818),
  surfaceContainerHighest = Color(0xFF202020),
  outline = Color(0xFF474747),
  outlineVariant = Color(0xFF262626),
  error = Color(0xFFCFCFCF),
  onError = Color(0xFF000000),
  errorContainer = Color(0xFF202020),
  onErrorContainer = Color(0xFFEBEBEB),
)
