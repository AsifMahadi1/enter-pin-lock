package com.noor.wallelock

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.widget.Button

object WColors {
    val GOLD = 0xFFFFC72C.toInt()
    val RUST = 0xFF8B5A2B.toInt()
    val DARK_RUST = 0xFF6B4423.toInt()
    val SPACE = 0xFF0A0A1A.toInt()
    val EVE = 0xFF7FDB8F.toInt()
    val DANGER = 0xFFC0392B.toInt()
    val CREAM = 0xFFF3E3C3.toInt()
}

fun Context.dp(v: Int): Int = (v * resources.displayMetrics.density + 0.5f).toInt()

fun rounded(color: Int, radiusPx: Float): GradientDrawable =
    GradientDrawable().apply {
        setColor(color)
        cornerRadius = radiusPx
    }

fun Context.wButton(label: String): Button =
    Button(this).apply {
        text = label
        setTextColor(WColors.GOLD)
        typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
        letterSpacing = 0.1f
        background = rounded(WColors.RUST, dp(14).toFloat())
        stateListAnimator = null
        minHeight = 0
        minimumHeight = dp(44)
    }
