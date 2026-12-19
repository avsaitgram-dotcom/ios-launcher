package com.ioslike.launcher

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout

/** 6 точек + цифровая клавиатура. Используется и при создании кода, и на экране блокировки. */
class PasscodeView(
    c: Context,
    private val onDark: Boolean,
    private val onComplete: (String) -> Unit
) : LinearLayout(c) {

    private val max = 6
    private val sb = StringBuilder()
    private val dots = LinearLayout(c)
    private val fg get() = if (onDark) Color.WHITE else Theme.fg
    private val keyBg get() = if (onDark) 0x33FFFFFF else Theme.card

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        dots.orientation = HORIZONTAL
        for (i in 0 until max) {
            dots.addView(View(c), LayoutParams(c.dp(14), c.dp(14)).apply {
                setMargins(c.dp(9), 0, c.dp(9), 0)
            })
        }
        addView(dots, LayoutParams(WRAP, WRAP).apply {
            topMargin = c.dp(12); bottomMargin = c.dp(28)
        })

        val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("", "0", "⌫"))
        for (r in rows) {
            val row = LinearLayout(c).apply { orientation = HORIZONTAL }
            for (k in r) row.addView(key(k), LayoutParams(c.dp(76), c.dp(76)).apply {
                setMargins(c.dp(10), c.dp(6), c.dp(10), c.dp(6))
            })
            addView(row)
        }
        refresh()
    }

    private fun key(label: String): View {
        if (label.isEmpty()) return View(context)
        val isDel = label == "⌫"
        return context.tv(label, if (isDel) 24f else 30f, fg).apply {
            gravity = Gravity.CENTER
            if (!isDel) background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(keyBg) }
            setOnClickListener {
                if (isDel) { if (sb.isNotEmpty()) sb.deleteCharAt(sb.length - 1); refresh() }
                else if (sb.length < max) {
                    sb.append(label); refresh()
                    if (sb.length == max) {
                        val code = sb.toString()
                        postDelayed({ onComplete(code) }, 120)
                    }
                }
            }
        }
    }

    private fun refresh() {
        for (i in 0 until max) {
            dots.getChildAt(i).background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                if (i < sb.length) setColor(fg) else { setColor(Color.TRANSPARENT); setStroke(context.dp(1.5f), fg) }
            }
        }
    }

    fun reset() { sb.clear(); refresh() }

    fun shake() {
        dots.animate().translationX(30f).setDuration(60).withEndAction {
            dots.animate().translationX(-30f).setDuration(60).withEndAction {
                dots.animate().translationX(0f).setDuration(60).start()
            }.start()
        }.start()
    }
}
