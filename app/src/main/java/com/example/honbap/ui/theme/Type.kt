package com.example.honbap.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.honbap.R


val NanumSquareRound = FontFamily(
    Font(R.font.nanum_square_round_l, FontWeight.Light),
    Font(R.font.nanum_square_round_r, FontWeight.Normal),
    Font(R.font.nanum_square_round_b, FontWeight.Bold),
    Font(R.font.nanum_square_round_eb, FontWeight.ExtraBold),
)

// Base style: no extra font padding, so line height matches Figma
private fun honbapStyle(
    weight: FontWeight,
    size: TextUnit,
    lineHeight: TextUnit,
) = TextStyle(
    fontFamily = NanumSquareRound,
    fontWeight = weight,
    fontSize = size,
    lineHeight = lineHeight,
    letterSpacing = 0.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None,
    ),
)

/**
 * Text styles from the style guide (Figma → Style Guide → 02 Typography).
 * Usage: Text("...", style = HonbapTextStyles.headingM)
 */
object HonbapTextStyles {
    /** Bold 44 — rating on the place screen */
    val display = honbapStyle(FontWeight.Bold, 44.sp, 50.sp)

    /** Bold 36 — logo on the splash screen */
    val logo = honbapStyle(FontWeight.Bold, 36.sp, 41.sp)

    /** Bold 34 — onboarding titles */
    val headingXl = honbapStyle(FontWeight.Bold, 34.sp, 39.sp)

    /** Bold 28 — place name */
    val headingL = honbapStyle(FontWeight.Bold, 28.sp, 32.sp)

    /** Bold 26 — screen and bottom sheet title */
    val headingM = honbapStyle(FontWeight.Bold, 26.sp, 30.sp)

    /** Bold 22 — empty states and errors */
    val headingS = honbapStyle(FontWeight.Bold, 22.sp, 25.sp)

    /** Bold 20 — top bar, card title */
    val title = honbapStyle(FontWeight.Bold, 20.sp, 23.sp)

    /** Bold 17/22 — buttons */
    val button = honbapStyle(FontWeight.Bold, 17.sp, 22.sp)

    /** Regular 17/26 — text fields, list rows */
    val bodyL = honbapStyle(FontWeight.Normal, 17.sp, 26.sp)

    /** Regular horizontalArrangement = Arrangement.SpaceBetween/22 — body text, reviews, placeholders */
    val bodyM = honbapStyle(FontWeight.Normal, 15.sp, 22.sp)

    /** Bold 15/20 — ratings, emphasis in text */
    val bodyMBold = honbapStyle(FontWeight.Bold, 15.sp, 20.sp)

    /** Regular 13/19 — metadata, field labels */
    val caption = honbapStyle(FontWeight.Normal, 13.sp, 19.sp)

    /** Bold 13 — text links, school chip */
    val captionBold = honbapStyle(FontWeight.Bold, 13.sp, 15.sp)

    /** Regular 11/18 — map marker labels, small badges */
    val micro = honbapStyle(FontWeight.Normal, 11.sp, 18.sp)
}

// Material slots mapped to style guide styles, so default components (Button, TextField, etc.)
// use the right font and sizes
val Typography = Typography(
    displayLarge = HonbapTextStyles.display,
    displayMedium = HonbapTextStyles.logo,
    displaySmall = HonbapTextStyles.headingXl,
    headlineLarge = HonbapTextStyles.headingL,
    headlineMedium = HonbapTextStyles.headingM,
    headlineSmall = HonbapTextStyles.headingS,
    titleLarge = HonbapTextStyles.title,
    titleMedium = HonbapTextStyles.bodyMBold,
    titleSmall = HonbapTextStyles.captionBold,
    bodyLarge = HonbapTextStyles.bodyL,
    bodyMedium = HonbapTextStyles.bodyM,
    bodySmall = HonbapTextStyles.caption,
    labelLarge = HonbapTextStyles.button,
    labelMedium = HonbapTextStyles.captionBold,
    labelSmall = HonbapTextStyles.micro,
)
