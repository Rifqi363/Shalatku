package com.example.shalatku.ui.theme

import androidx.compose.ui.graphics.Color

// The only place with hex colours. Composables ask for colour roles from MaterialTheme.

// Brand colours (from the template)
val Green40 = Color(0xFF2E7D32)
val Green80 = Color(0xFFA5D6A7)
val GreenContainerLight = Color(0xFFC8E6C9)
val GreenContainerDark = Color(0xFF1B5E20)
val Sand40 = Color(0xFF8D6E63)
val Sand80 = Color(0xFFD7CCC8)

// Supporting roles. The template only set the six colours above, so every other role fell back to the
// default purple baseline (text on the green chips, nav bar, outlines). These keep the whole scheme green and sand.
val OnGreenContainerLight = Color(0xFF0D3B12)
val OnGreenDark = Color(0xFF0B3A12)
val SandContainerLight = Color(0xFFEFEBE9)
val OnSandContainerLight = Color(0xFF3E2723)
val SandContainerDark = Color(0xFF5D4037)
val OnSandContainerDark = Color(0xFFEFEBE9)
val OnSandDark = Color(0xFF3E2723)

val SurfaceLight = Color(0xFFFBF8F1)
val OnSurfaceLight = Color(0xFF1C1B17)
val SurfaceVariantLight = Color(0xFFE6E2D6)
val OnSurfaceVariantLight = Color(0xFF49473F)
val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
val SurfaceContainerLowLight = Color(0xFFF6F2E9)
val SurfaceContainerLight = Color(0xFFF1EDE3)
val SurfaceContainerHighLight = Color(0xFFEBE7DC)
val SurfaceContainerHighestLight = Color(0xFFE6E2D6) // default Card colour
val OutlineLight = Color(0xFF7A776D)
val OutlineVariantLight = Color(0xFFCAC6BA)

val SurfaceDark = Color(0xFF12140F)
val OnSurfaceDark = Color(0xFFE3E3DA)
val SurfaceVariantDark = Color(0xFF42463C)
val OnSurfaceVariantDark = Color(0xFFC6C8BB)
val SurfaceContainerLowestDark = Color(0xFF0D0F0A)
val SurfaceContainerLowDark = Color(0xFF1A1C16)
val SurfaceContainerDark = Color(0xFF1E201A)
val SurfaceContainerHighDark = Color(0xFF292B24)
val SurfaceContainerHighestDark = Color(0xFF34362F) // default Card colour
val OutlineDark = Color(0xFF909286)
val OutlineVariantDark = Color(0xFF42463C)
