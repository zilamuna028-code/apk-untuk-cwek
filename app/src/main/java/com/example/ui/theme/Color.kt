package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Exclusive Monochromatic Blue & White Palette
val MidnightNavy = Color(0xFF14243A)
val SapphireBlue = Color(0xFF2456A6)
val SteelBlue = Color(0xFF54718F)
val SilverBlue = Color(0xFF8C9BAD)
val BackgroundIce = Color(0xFFEDF1F6)
val PureWhite = Color(0xFFFFFFFF)

// Derived Tints & Hairlines (strictly translucent layers of the 6 core colors above)
val SapphireTintSoft = Color(0x142456A6)      // 8% Sapphire Blue
val SapphireTintMedium = Color(0x212456A6)    // 13% Sapphire Blue
val SteelTintSoft = Color(0x1A54718F)         // 10% Steel Blue
val SilverBorder = Color(0x408C9BAD)          // 25% Silver Blue
val SilverDivider = Color(0x268C9BAD)         // 15% Silver Blue
val NavyTintSoft = Color(0x1214243A)          // 7% Midnight Navy

// Lively Tinted Card Surfaces (distinct against #EDF1F6 background)
val CardPredictionTint = Color(0xFFDCE7F7)    // Soft Sapphire wash for Prediction card
val CardSapphireTint = Color(0xFFE3ECFA)      // Soft Sapphire card
val CardSteelTint = Color(0xFFDEE7F2)         // Soft Steel card
val CardNavyTint = Color(0xFFD7E0ED)          // Soft Navy-Slate card

// Menstrual / Blood Indicator Accent (explicitly requested by user)
val BloodRed = Color(0xFFC62828)              // Rich medical crimson/blood red
val BloodRedLight = Color(0xFFEF5350)         // High-contrast red for dark surfaces
val BloodRedDark = Color(0xFF8E1B1B)          // High-contrast dark red text on soft tint
val BloodRedCardTint = Color(0xFFFCE8E8)      // Soft blush-red card surface
val BloodRedBorder = Color(0x52C62828)        // 32% Blood Red border

