package com.example.honbap.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Corner radius scale from the style guide (Figma → Style Guide → 03 Corner radius).
 * Rule: everything interactive is pill-shaped, containers use 20. No sharp corners.
 * Usage: RoundedCornerShape(topStart = HonbapRadius.xxl, topEnd = HonbapRadius.xxl)
 */
object HonbapRadius {
    /** radius/xs: rating track, progress */
    val xs = 4.dp

    /** radius/sm: small tags */
    val sm = 8.dp

    /** radius/md: icon background in a row */
    val md = 12.dp

    /** radius/lg: active tab, preview */
    val lg = 16.dp

    /** radius/xl: fields, list rows, cards, chip groups */
    val xl = 20.dp

    /** radius/2xl: place card on onboarding */
    val xxl = 24.dp

    /** radius/3xl: large cards and illustrations */
    val xxxl = 32.dp
}

/**
 * Ready-made shapes for the scale above.
 * Usage: Modifier.clip(HonbapShapes.xl)
 */
object HonbapShapes {
    val xs = RoundedCornerShape(HonbapRadius.xs)
    val sm = RoundedCornerShape(HonbapRadius.sm)
    val md = RoundedCornerShape(HonbapRadius.md)
    val lg = RoundedCornerShape(HonbapRadius.lg)
    val xl = RoundedCornerShape(HonbapRadius.xl)
    val xxl = RoundedCornerShape(HonbapRadius.xxl)
    val xxxl = RoundedCornerShape(HonbapRadius.xxxl)

    /** radius/full (pill): buttons, search, badges, chips */
    val full = RoundedCornerShape(percent = 50)
}

// Material slots mapped to the scale, so default components use style guide radii
val Shapes = Shapes(
    extraSmall = HonbapShapes.xs,
    small = HonbapShapes.sm,
    medium = HonbapShapes.md,
    large = HonbapShapes.lg,
    extraLarge = HonbapShapes.xl,
)
