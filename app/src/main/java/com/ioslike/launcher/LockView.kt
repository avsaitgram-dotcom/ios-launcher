package com.ioslike.launcher

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.biometrics.BiometricPrompt
import android.os.CancellationSignal
import android.util.TypedValue
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextClock

/** Экран блокировки: проверка настоящего код-пароля (PBKDF2) + биометрия, если включена. */
class LockView(private val act: MainActivity, private val onUnlock: () -> Unit) : InsetLayout(act) {

    init {
        background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(0xFF0B1A22.toInt(), 0xFF173B46.toInt(), 0xFF141A26.toInt())
        )
        isClickable = true
        act.setBars(lightBg = false)

        val col = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        col.addView(TextClock(act).apply {
            format12Hour = "h:mm"; format24Hour = "HH:mm"
            setTextColor(Color.WHITE); setTextSize(TypedValue.COMPLEX_UNIT_SP, 72f)
            typeface = Typeface.create("sans-serif-thin", Typeface.NORMAL)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(WRAP, WRAP).apply { topMargin = act.dp(40) })

        val title = act.tv(L.t("enterPass"), 19f, Color.WHITE, center = true)
        col.addView(title, LinearLayout.LayoutParams(WRAP, WRAP).apply { topMargin = act.dp(24) })

        lateinit var pc: PasscodeView
        pc = PasscodeView(act, true) { code ->
            if (Prefs.checkPass(act, code)) onUnlock()
            else { title.text = L.t("wrong"); pc.shake(); pc.reset() }
        }
        col.addView(pc, LinearLayout.LayoutParams(WRAP, WRAP).apply { topMargin = act.dp(8) })

        if (Prefs.bool(act, "bio")) {
            col.addView(act.tv(L.t("unlock"), 17f, Color.WHITE).apply {
                setPadding(act.dp(20), act.dp(14), act.dp(20), act.dp(14))
                setOnClickListener { biometric() }
            })
            post { biometric() }
        }
        addView(col, LayoutParams(MATCH, MATCH))
    }

    private fun biometric() {
        try {
            val exec = act.mainExecutor
            val prompt = BiometricPrompt.Builder(act)
                .setTitle(L.t("unlock"))
                .setNegativeButton(L.t("cancel"), exec) { _, _ -> }
                .build()
            prompt.authenticate(CancellationSignal(), exec, object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) { onUnlock() }
            })
        } catch (e: Exception) { /* биометрия недоступна — остаётся код-пароль */ }
    }
}
