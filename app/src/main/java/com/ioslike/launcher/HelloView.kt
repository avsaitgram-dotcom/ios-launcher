package com.ioslike.launcher

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.abs
import kotlin.math.sin

/** Первый экран: «Hello» рукописным шрифтом на разных языках, свайп вверх — дальше. */
class HelloView(c: Context, private val onStart: () -> Unit) : View(c) {

    private val words = listOf(
        "hello", "hola", "привет", "你好", "こんにちは", "bonjour", "hallo", "ciao", "olá",
        "안녕하세요", "مرحبا", "नमस्ते", "сәлем", "hej", "γεια σου", "merhaba", "สวัสดี", "salam", "привіт"
    )
    private var idx = 0
    private var t = 0f
    private var downY = 0f

    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        typeface = Typeface.create("cursive", Typeface.NORMAL)
    }
    private val small = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
    }
    private val bar = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    private val blob1 = Paint()
    private val blob2 = Paint()

    private val anim = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 3200
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener { t = it.animatedValue as Float; invalidate() }
        addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationRepeat(animation: Animator) {
                idx = (idx + 1) % words.size
            }
        })
    }

    override fun onAttachedToWindow() { super.onAttachedToWindow(); anim.start() }
    override fun onDetachedFromWindow() { anim.cancel(); super.onDetachedFromWindow() }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        blob1.shader = RadialGradient(
            w * 0.8f, h * 0.33f, w * 0.8f,
            intArrayOf(0xCC4FA3AE.toInt(), 0x004FA3AE), null, Shader.TileMode.CLAMP
        )
        blob2.shader = RadialGradient(
            0f, h * 0.72f, w * 0.95f,
            intArrayOf(0x88384A2A.toInt(), 0x00384A2A), null, Shader.TileMode.CLAMP
        )
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        canvas.drawColor(0xFF1F2A33.toInt())
        canvas.drawRect(0f, 0f, w, h, blob2)
        canvas.drawRect(0f, 0f, w, h, blob1)

        val word = words[idx]
        text.textSize = h * 0.13f
        while (text.measureText(word) > w * 0.72f && text.textSize > 20f) text.textSize -= 4f
        val tw = text.measureText(word)
        val x = (w - tw) / 2f
        val reveal = (t / 0.55f).coerceIn(0f, 1f)
        val eased = 1f - (1f - reveal) * (1f - reveal)
        val alpha = if (t < 0.85f) 1f else 1f - (t - 0.85f) / 0.15f
        text.alpha = (255 * alpha).toInt().coerceIn(0, 255)
        canvas.save()
        canvas.clipRect(x - 12f, 0f, x - 12f + (tw + 24f) * eased, h)
        canvas.drawText(word, x, h * 0.5f, text)
        canvas.restore()

        small.textSize = context.dp(16).toFloat()
        small.alpha = (150 + 80 * sin(t * 6.2831f)).toInt().coerceIn(0, 255)
        canvas.drawText(L.t("swipe"), w / 2f, h - context.dp(72), small)
        val bw = context.dp(134).toFloat()
        val bh = context.dp(5).toFloat()
        canvas.drawRoundRect(
            RectF(w / 2f - bw / 2f, h - context.dp(24), w / 2f + bw / 2f, h - context.dp(24) + bh),
            bh, bh, bar
        )
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> downY = e.y
            MotionEvent.ACTION_UP -> {
                val dy = downY - e.y
                if (dy > context.dp(80) || abs(dy) < context.dp(8)) onStart()
            }
        }
        return true
    }
}
