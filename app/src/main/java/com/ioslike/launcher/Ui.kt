package com.ioslike.launcher

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.view.WindowInsets
import android.widget.FrameLayout
import android.widget.TextView

const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

object Theme {
    var dark = false
    var textScale = 1f
    var zoomed = false
    val accent = 0xFF007AFF.toInt()
    val bg get() = if (dark) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
    val fg get() = if (dark) 0xFFFFFFFF.toInt() else 0xFF000000.toInt()
    val sub get() = if (dark) 0xFF9A9AA0.toInt() else 0xFF6E6E73.toInt()
    val card get() = if (dark) 0xFF1C1C1E.toInt() else 0xFFEFEFF1.toInt()
    val sep get() = if (dark) 0xFF38383A.toInt() else 0xFFD1D1D6.toInt()

    fun scaleFor(level: Int) = when (level) { 1 -> 1.12f; 2 -> 1.25f; else -> 1f }

    fun load(c: Context) {
        dark = Prefs.bool(c, "dark")
        textScale = scaleFor(Prefs.int(c, "size", 0))
        zoomed = Prefs.bool(c, "zoom")
    }

    fun save(c: Context) {
        Prefs.putBool(c, "dark", dark)
        Prefs.putBool(c, "zoom", zoomed)
    }

    fun reset() { dark = false; textScale = 1f; zoomed = false }
}

fun Context.dp(v: Number): Int = (v.toFloat() * resources.displayMetrics.density).toInt()

fun roundBg(color: Int, radiusPx: Int): GradientDrawable =
    GradientDrawable().apply { setColor(color); cornerRadius = radiusPx.toFloat() }

fun Context.tv(text: String, sp: Float, color: Int, bold: Boolean = false, center: Boolean = false): TextView =
    TextView(this).apply {
        this.text = text
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sp * Theme.textScale)
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
        if (center) gravity = Gravity.CENTER_HORIZONTAL
    }

fun Context.primaryBtn(text: String, onClick: () -> Unit): TextView =
    tv(text, 18f, Color.WHITE, bold = true).apply {
        gravity = Gravity.CENTER
        background = roundBg(Theme.accent, dp(14))
        setOnClickListener { onClick() }
    }

fun Context.linkBtn(text: String, onClick: () -> Unit): TextView =
    tv(text, 18f, Theme.accent).apply {
        gravity = Gravity.CENTER
        setOnClickListener { onClick() }
    }

/** FrameLayout, который сам отступает от системных панелей, но фон рисует под ними. */
open class InsetLayout(c: Context) : FrameLayout(c) {
    @Suppress("DEPRECATION")
    override fun onApplyWindowInsets(insets: WindowInsets): WindowInsets {
        setPadding(
            insets.systemWindowInsetLeft, insets.systemWindowInsetTop,
            insets.systemWindowInsetRight, insets.systemWindowInsetBottom
        )
        return insets
    }
}
