package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

enum class ThemeModeOption(val key: String, val label: String) {
  SYSTEM("system", "Sistema"),
  LIGHT("light", "Claro"),
  DARK("dark", "Oscuro");

  companion object {
    fun fromKey(key: String): ThemeModeOption = entries.firstOrNull { it.key == key } ?: DARK
  }
}

enum class PaletteOption(val key: String, val label: String) {
  MONOCHROME("monochrome", "Negro Puro"),
  GRAPHITE("graphite", "Grafito"),
  SILVER("silver", "Plata Táctica"),
  ASH("ash", "Ceniza Mate");

  companion object {
    fun fromKey(key: String): PaletteOption = when (key) {
      "monochrome", "dynamic" -> MONOCHROME
      "graphite", "emerald" -> GRAPHITE
      "silver", "indigo" -> SILVER
      "ash", "coral", "amber" -> ASH
      else -> MONOCHROME
    }
  }
}

enum class RadarStyleOption(val key: String, val label: String) {
  NEON("neon", "Pulso Monocromo"),
  CLASSIC("classic", "Clásico"),
  COMPASS("compass", "Brújula Táctica");

  companion object {
    fun fromKey(key: String): RadarStyleOption = entries.firstOrNull { it.key == key } ?: NEON
  }
}

enum class CornerStyleOption(val key: String, val label: String) {
  SOFT("soft", "Suave"),
  PILL("pill", "Ultra Redondo"),
  CRISP("crisp", "Táctico");

  companion object {
    fun fromKey(key: String): CornerStyleOption = entries.firstOrNull { it.key == key } ?: SOFT
  }
}

enum class AnimationTierOption(val key: String, val label: String, val desc: String) {
  LOW("low", "Gama baja", "Sin transiciones ni sombras; solo barrido esencial"),
  MEDIUM("medium", "Gama media", "Transiciones ligeras sin ondas ni sombras"),
  HIGH("high", "Gama alta", "Físicas suaves, sonar y confeti 34–48 sin sombras");

  companion object {
    fun fromKey(key: String): AnimationTierOption = entries.firstOrNull { it.key == key } ?: HIGH
  }
}

@Composable
fun RadarQuestTheme(
  themeMode: String = "dark",
  paletteKey: String = "monochrome",
  cornerStyle: String = "soft",
  content: @Composable () -> Unit,
) {
  val isDark = when (ThemeModeOption.fromKey(themeMode)) {
    ThemeModeOption.SYSTEM -> isSystemInDarkTheme()
    ThemeModeOption.LIGHT -> false
    ThemeModeOption.DARK -> true
  }

  val colorScheme = when (PaletteOption.fromKey(paletteKey)) {
    PaletteOption.MONOCHROME -> if (isDark) MonoPureDark else MonoPureLight
    PaletteOption.GRAPHITE -> if (isDark) MonoGraphiteDark else MonoGraphiteLight
    PaletteOption.SILVER -> if (isDark) MonoSilverDark else MonoSilverLight
    PaletteOption.ASH -> if (isDark) MonoAshDark else MonoAshLight
  }

  val shapes = when (CornerStyleOption.fromKey(cornerStyle)) {
    CornerStyleOption.SOFT -> Shapes(
      small = RoundedCornerShape(14.dp),
      medium = RoundedCornerShape(22.dp),
      large = RoundedCornerShape(28.dp),
      extraLarge = RoundedCornerShape(36.dp),
    )
    CornerStyleOption.PILL -> Shapes(
      small = RoundedCornerShape(20.dp),
      medium = RoundedCornerShape(28.dp),
      large = RoundedCornerShape(34.dp),
      extraLarge = RoundedCornerShape(42.dp),
    )
    CornerStyleOption.CRISP -> Shapes(
      small = RoundedCornerShape(10.dp),
      medium = RoundedCornerShape(14.dp),
      large = RoundedCornerShape(18.dp),
      extraLarge = RoundedCornerShape(24.dp),
    )
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = RadarQuestTypography,
    shapes = shapes,
    content = content,
  )
}
