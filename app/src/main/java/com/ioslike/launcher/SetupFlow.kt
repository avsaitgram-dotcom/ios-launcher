package com.ioslike.launcher

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.Patterns
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import java.text.Collator
import java.util.Locale

/**
 * Мастер первоначальной настройки в стиле iOS Setup Assistant.
 * Порядок: Hello → язык → регион → оформление → Quick Start → Wi-Fi → активация → приватность →
 * биометрия → код-пароль → приложения и данные → регистрация → условия → обновления →
 * геолокация → экранное время → аналитика → экран → добро пожаловать.
 */
class SetupFlow(private val act: MainActivity, private val onFinished: () -> Unit) : InsetLayout(act) {

    private var idx = 0
    private var current: View? = null
    private val history = ArrayList<Int>()
    private val handler = Handler(Looper.getMainLooper())
    private var tmpPass: String? = null

    private companion object {
        const val HELLO = 0; const val LANG = 1; const val REGION = 2; const val APPEARANCE = 3
        const val QUICK = 4; const val WIFI = 5; const val ACTIVATING = 6; const val PRIVACY = 7
        const val BIO = 8; const val PASS = 9; const val DATA = 10; const val ACCOUNT = 11
        const val TERMS = 12; const val UPDATES = 13; const val IMESSAGE = 14; const val LOCATION = 15
        const val SIRI = 16; const val SCREENTIME = 17; const val ANALYTICS = 18; const val APPANALYTICS = 19
        const val DISPLAY = 20; const val WELCOME = 21
    }

    init {
        setBackgroundColor(Theme.bg)
        show(HELLO, true)
    }

    private fun dp(v: Number) = act.dp(v)

    // ---------- навигация ----------

    private fun show(i: Int, forward: Boolean) {
        val v = build(i)
        val old = current
        addView(v, LayoutParams(MATCH, MATCH))
        if (old != null) {
            val w = width.toFloat().coerceAtLeast(1f)
            v.translationX = if (forward) w else -w * 0.3f
            v.animate().translationX(0f).setDuration(280).start()
            old.animate().translationX(if (forward) -w * 0.3f else w).setDuration(280)
                .withEndAction { removeView(old) }.start()
        }
        current = v
        idx = i
        setBackgroundColor(if (i == HELLO) 0xFF1F2A33.toInt() else Theme.bg)
        act.setBars(lightBg = i != HELLO && !Theme.dark)
    }

    private fun rebuild() {
        val v = build(idx)
        removeAllViews()
        addView(v, LayoutParams(MATCH, MATCH))
        current = v
        setBackgroundColor(Theme.bg)
        act.setBars(lightBg = !Theme.dark)
    }

    private fun go(i: Int) { history.add(idx); show(i, true) }
    private fun next() = go(idx + 1)

    fun back(): Boolean {
        tmpPass = null
        if (history.isEmpty()) return false
        var h = history.removeAt(history.size - 1)
        while (h == ACTIVATING && history.isNotEmpty()) h = history.removeAt(history.size - 1)
        show(h, false)
        return true
    }

    private fun build(i: Int): View = when (i) {
        HELLO -> HelloView(act) { go(LANG) }
        LANG -> language()
        REGION -> region()
        APPEARANCE -> appearance()
        QUICK -> quick()
        WIFI -> wifi()
        ACTIVATING -> activating()
        PRIVACY -> info("🤝", L.t("privTitle"), L.t("privBody"))
        BIO -> bio()
        PASS -> passcode()
        DATA -> data()
        ACCOUNT -> account()
        TERMS -> terms()
        UPDATES -> info("🔄", L.t("updTitle"), L.t("updBody"))
        IMESSAGE -> info("💬", L.t("imTitle"), L.t("imBody"), L.t("later"))
        LOCATION -> location()
        SIRI -> info("🎙", L.t("siriTitle"), L.t("siriBody"), L.t("later"))
        SCREENTIME -> info("⏳", L.t("stTitle"), L.t("stBody"), L.t("later"))
        ANALYTICS -> analytics("📊", "anTitle", "anBody", "analytics")
        APPANALYTICS -> analytics("📱", "appAnTitle", "appAnBody", "app_analytics")
        DISPLAY -> display()
        else -> welcome()
    }

    // ---------- каркас экрана ----------

    private fun page(
        showBack: Boolean = true, icon: String? = null, title: String? = null, sub: String? = null,
        scroll: Boolean = true, content: (LinearLayout) -> Unit = {},
        primary: String? = null, onPrimary: () -> Unit = { next() },
        secondary: String? = null, onSecondary: () -> Unit = { next() }
    ): View {
        val root = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Theme.bg)
        }
        val bar = act.tv(if (showBack) "‹ " + L.t("back") else " ", 18f, Theme.accent).apply {
            setPadding(dp(20), dp(14), dp(20), dp(14))
            if (showBack) setOnClickListener { back() }
        }
        root.addView(bar, LinearLayout.LayoutParams(WRAP, WRAP))

        val body = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), 0, dp(24), dp(8))
        }
        icon?.let { body.addView(act.tv(it, 56f, Theme.fg, center = true).apply { setPadding(0, dp(4), 0, dp(12)) }) }
        title?.let { body.addView(act.tv(it, 30f, Theme.fg, bold = true, center = true).apply { setPadding(0, 0, 0, dp(12)) }) }
        sub?.let { body.addView(act.tv(it, 17f, Theme.sub, center = true).apply { setPadding(0, 0, 0, dp(20)) }) }
        content(body)

        if (scroll) {
            val sv = ScrollView(act).apply { isFillViewport = true; addView(body) }
            root.addView(sv, LinearLayout.LayoutParams(MATCH, 0, 1f))
        } else {
            root.addView(body, LinearLayout.LayoutParams(MATCH, 0, 1f))
        }

        if (primary != null || secondary != null) {
            val bottom = LinearLayout(act).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(24), dp(8), dp(24), dp(16))
            }
            primary?.let { bottom.addView(act.primaryBtn(it) { onPrimary() }, LinearLayout.LayoutParams(MATCH, dp(56))) }
            secondary?.let { bottom.addView(act.linkBtn(it) { onSecondary() }, LinearLayout.LayoutParams(MATCH, dp(52))) }
            root.addView(bottom, LinearLayout.LayoutParams(MATCH, WRAP))
        }
        return root
    }

    private fun info(icon: String, title: String, body: String, secondary: String? = null): View =
        page(icon = icon, title = title, sub = body, primary = L.t("continue"), secondary = secondary)

    private fun row(text: String, sep: Boolean, onClick: () -> Unit): View {
        val w = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        val line = LinearLayout(act).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            setOnClickListener { onClick() }
        }
        line.addView(act.tv(text, 19f, Theme.fg), LinearLayout.LayoutParams(0, WRAP, 1f))
        line.addView(act.tv("›", 22f, Theme.sub))
        w.addView(line)
        if (sep) w.addView(View(act).apply { setBackgroundColor(Theme.sep) },
            LinearLayout.LayoutParams(MATCH, 1).apply { leftMargin = dp(18) })
        return w
    }

    private fun field(hint: String, type: Int): EditText = EditText(act).apply {
        this.hint = hint
        inputType = type
        maxLines = 1
        setTextColor(Theme.fg)
        setHintTextColor(Theme.sub)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f * Theme.textScale)
        background = roundBg(Theme.card, dp(12))
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }

    // ---------- экраны ----------

    private fun language(): View = page(showBack = false, icon = "🌐", content = { b ->
        val card = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            background = roundBg(Theme.card, dp(16))
        }
        L.langs.forEachIndexed { i, (code, name) ->
            card.addView(row(name, i < L.langs.size - 1) {
                L.cur = code
                L.apply()
                Prefs.put(act, "lang", code)
                next()
            })
        }
        b.addView(card, LinearLayout.LayoutParams(MATCH, WRAP))
    })

    private fun region(): View {
        val all = Locale.getISOCountries()
            .map { it to Locale("", it).getDisplayCountry(L.locale()) }
            .filter { it.second.isNotBlank() }
            .sortedWith(compareBy(Collator.getInstance(L.locale())) { it.second })
        val sug = all.firstOrNull { it.first == L.sysCountry }
        val initial = if (sug != null) listOf(sug) + all.filter { it !== sug } else all
        var shown: List<Pair<String, String>> = initial

        val adapter = object : BaseAdapter() {
            override fun getCount() = shown.size
            override fun getItem(p: Int) = shown[p]
            override fun getItemId(p: Int) = p.toLong()
            override fun getView(p: Int, cv: View?, parent: ViewGroup?): View {
                val t = (cv as? TextView) ?: act.tv("", 19f, Theme.fg).apply {
                    setPadding(dp(18), dp(16), dp(18), dp(16))
                    layoutParams = AbsListView.LayoutParams(MATCH, WRAP)
                }
                t.text = shown[p].second
                return t
            }
        }
        val lv = ListView(act).apply {
            divider = ColorDrawable(Theme.sep)
            dividerHeight = 1
            background = roundBg(Theme.card, dp(16))
            this.adapter = adapter
            setOnItemClickListener { _, _, p, _ ->
                L.region = shown[p].first
                Prefs.put(act, "region", L.region)
                L.apply()
                next()
            }
        }
        val search = field(L.t("search"), InputType.TYPE_CLASS_TEXT).apply {
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    val q = s.toString().trim().lowercase()
                    shown = if (q.isEmpty()) initial else all.filter { it.second.lowercase().contains(q) }
                    adapter.notifyDataSetChanged()
                }
            })
        }
        return page(title = L.t("region"), scroll = false, content = { b ->
            b.addView(search, LinearLayout.LayoutParams(MATCH, WRAP).apply { bottomMargin = dp(12) })
            b.addView(lv, LinearLayout.LayoutParams(MATCH, 0, 1f))
        })
    }

    private fun appearance(): View {
        var level = Prefs.int(act, "size", 0)
        val sample = act.tv("9:41", 44f, Color.WHITE, bold = true, center = true)
        fun applySample() { sample.setTextSize(TypedValue.COMPLEX_UNIT_SP, 44f * Theme.scaleFor(level)) }
        applySample()
        return page(title = L.t("appearance"), sub = L.t("appearanceSub"), content = { b ->
            val card = LinearLayout(act).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    intArrayOf(0xFFFF9E9E.toInt(), 0xFFE9B56C.toInt(), 0xFF1D7FA0.toInt())
                ).apply { cornerRadius = dp(24).toFloat() }
            }
            card.addView(sample)
            card.addView(act.tv("Aa  ⚙  ✉", 22f, Color.WHITE, center = true).apply { setPadding(0, dp(12), 0, 0) })
            b.addView(card, LinearLayout.LayoutParams(dp(220), dp(240)))

            val seek = SeekBar(act).apply {
                max = 2
                progress = level
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) { level = p; applySample() }
                    override fun onStartTrackingTouch(sb: SeekBar?) {}
                    override fun onStopTrackingTouch(sb: SeekBar?) {}
                })
            }
            b.addView(seek, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(32) })
            val labels = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
            labels.addView(act.tv(L.t("sizeDefault"), 14f, Theme.fg), LinearLayout.LayoutParams(0, WRAP, 1f))
            labels.addView(act.tv(L.t("sizeMedium"), 14f, Theme.fg).apply { gravity = Gravity.CENTER }, LinearLayout.LayoutParams(0, WRAP, 1f))
            labels.addView(act.tv(L.t("sizeLarge"), 14f, Theme.fg).apply { gravity = Gravity.END }, LinearLayout.LayoutParams(0, WRAP, 1f))
            b.addView(labels, LinearLayout.LayoutParams(MATCH, WRAP))
        }, primary = L.t("continue"), onPrimary = {
            Prefs.putInt(act, "size", level)
            Theme.textScale = Theme.scaleFor(level)
            next()
        })
    }

    private fun quick(): View = page(icon = "📲", title = L.t("quickTitle"), sub = L.t("quickSub"), content = { b ->
        val r = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        r.addView(ProgressBar(act), LinearLayout.LayoutParams(dp(28), dp(28)))
        r.addView(act.tv("  " + L.t("quickLooking"), 17f, Theme.fg))
        b.addView(r)
    }, secondary = L.t("manual"))

    private fun hasLocPerm() =
        act.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    private var askedLoc = false

    private fun wifi(): View {
        val list = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            background = roundBg(Theme.card, dp(16))
        }
        val hint = act.tv(L.t("wifiNone"), 15f, Theme.sub, center = true)

        fun openWifi() {
            val i = if (Build.VERSION.SDK_INT >= 29) Intent(Settings.Panel.ACTION_WIFI) else Intent(Settings.ACTION_WIFI_SETTINGS)
            try { act.startActivity(i) } catch (e: Exception) { act.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) }
        }

        @Suppress("DEPRECATION")
        fun refresh() {
            list.removeAllViews()
            if (!hasLocPerm()) { hint.visibility = View.VISIBLE; list.visibility = View.GONE; return }
            hint.visibility = View.GONE
            try {
                val wm = act.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
                wm.startScan()
                val cur = wm.connectionInfo?.ssid?.trim('"')
                val nets = wm.scanResults.filter { it.SSID.isNotBlank() }
                    .groupBy { it.SSID }
                    .map { e -> e.value.maxByOrNull { it.level }!! }
                    .sortedByDescending { it.level }
                    .take(12)
                list.visibility = if (nets.isEmpty()) View.GONE else View.VISIBLE
                nets.forEachIndexed { i, r ->
                    val bars = when { r.level > -55 -> 4; r.level > -65 -> 3; r.level > -75 -> 2; else -> 1 }
                    val secure = r.capabilities.contains("WEP") || r.capabilities.contains("PSK") ||
                        r.capabilities.contains("EAP") || r.capabilities.contains("SAE")
                    val mark = (if (r.SSID == cur) "✓ " else "") + (if (secure) "🔒 " else "") + "▂▄▆█".substring(0, bars)
                    val line = LinearLayout(act).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        setPadding(dp(18), dp(16), dp(18), dp(16))
                        setOnClickListener { openWifi() }
                    }
                    line.addView(act.tv(r.SSID, 18f, Theme.fg), LinearLayout.LayoutParams(0, WRAP, 1f))
                    line.addView(act.tv(mark, 15f, Theme.sub))
                    list.addView(line)
                    if (i < nets.size - 1) list.addView(View(act).apply { setBackgroundColor(Theme.sep) },
                        LinearLayout.LayoutParams(MATCH, 1).apply { leftMargin = dp(18) })
                }
            } catch (e: Exception) { /* нет прав / Wi-Fi выключен */ }
        }

        val v = page(icon = "📶", title = L.t("wifiTitle"), content = { b ->
            b.addView(list, LinearLayout.LayoutParams(MATCH, WRAP))
            b.addView(hint, LinearLayout.LayoutParams(MATCH, WRAP))
            b.addView(act.linkBtn(L.t("wifiOpen")) { openWifi() }, LinearLayout.LayoutParams(MATCH, dp(52)).apply { topMargin = dp(8) })
        }, primary = L.t("next"))

        val tick = object : Runnable {
            override fun run() {
                if (idx != WIFI) return
                refresh()
                handler.postDelayed(this, 4000)
            }
        }
        handler.post(tick)
        if (!hasLocPerm() && !askedLoc) {
            askedLoc = true
            act.ask(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)) { refresh() }
        }
        return v
    }

    private fun activating(): View {
        val v = page(showBack = false, content = { b ->
            b.gravity = Gravity.CENTER
            b.addView(ProgressBar(act), LinearLayout.LayoutParams(dp(40), dp(40)).apply { bottomMargin = dp(20) })
            b.addView(act.tv(L.t("activating"), 19f, Theme.sub, center = true))
        })
        handler.postDelayed({ if (idx == ACTIVATING) next() }, 3200)
        return v
    }

    private fun bio(): View = page(icon = "🔐", title = L.t("bioTitle"), sub = L.t("bioBody"),
        primary = L.t("bioEnable"), onPrimary = { Prefs.putBool(act, "bio", true); next() },
        secondary = L.t("later"), onSecondary = { Prefs.putBool(act, "bio", false); next() })

    private fun passcode(): View {
        val confirm = tmpPass != null
        return page(icon = "🔓", title = L.t(if (confirm) "passConfirm" else "passTitle"), sub = L.t("passBody"),
            content = { b ->
                b.addView(PasscodeView(act, false) { code ->
                    val first = tmpPass
                    when {
                        first == null -> { tmpPass = code; show(PASS, true) }
                        first == code -> { Prefs.savePass(act, code); tmpPass = null; next() }
                        else -> { tmpPass = null; act.toast(L.t("passMismatch")); show(PASS, true) }
                    }
                })
            },
            secondary = L.t("later"), onSecondary = { tmpPass = null; next() })
    }

    private fun data(): View = page(icon = "📦", title = L.t("dataTitle"), sub = L.t("dataBody"), content = { b ->
        val card = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            background = roundBg(Theme.card, dp(16))
        }
        card.addView(row(L.t("dataNew"), true) { next() })
        card.addView(row(L.t("dataRestore"), false) { act.toast(L.t("unavailable")) })
        b.addView(card, LinearLayout.LayoutParams(MATCH, WRAP))
    })

    /** Реальная регистрация: валидация + локальное хранение, пароль — только PBKDF2-хэш. */
    private fun account(): View {
        val name = field(L.t("fName"), InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS)
        val email = field(L.t("fEmail"), InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS)
        val pass = field(L.t("fPass"), InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        val pass2 = field(L.t("fPass2"), InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        name.setText(Prefs.get(act, "name"))
        email.setText(Prefs.get(act, "email"))
        val err = act.tv("", 15f, 0xFFFF3B30.toInt(), center = true)

        return page(icon = "🧑", title = L.t("acctTitle"), sub = L.t("acctSub"), content = { b ->
            for (f in listOf(name, email, pass, pass2))
                b.addView(f, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(10) })
            b.addView(err, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(12) })
        }, primary = L.t("acctTitle"), onPrimary = {
            val n = name.text.toString().trim()
            val e = email.text.toString().trim()
            val p = pass.text.toString()
            val msg = when {
                n.isEmpty() -> L.t("errName")
                !Patterns.EMAIL_ADDRESS.matcher(e).matches() -> L.t("errEmail")
                p.length < 8 -> L.t("errPass")
                p != pass2.text.toString() -> L.t("errPass2")
                else -> ""
            }
            if (msg.isNotEmpty()) err.text = msg
            else { Prefs.saveAccount(act, n, e, p); next() }
        }, secondary = L.t("later"))
    }

    private fun terms(): View = page(icon = "📄", title = L.t("termsTitle"), content = { b ->
        b.addView(act.tv(L.t("termsBody"), 16f, Theme.sub))
    }, primary = L.t("agree"))

    private fun location(): View = page(icon = "📍", title = L.t("locTitle"), sub = L.t("locBody"),
        primary = L.t("locEnable"), onPrimary = {
            Prefs.putBool(act, "loc", true)
            if (hasLocPerm()) next() else act.ask(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)) { next() }
        },
        secondary = L.t("locDisable"), onSecondary = { Prefs.putBool(act, "loc", false); next() })

    private fun analytics(icon: String, title: String, body: String, key: String): View =
        page(icon = icon, title = L.t(title), sub = L.t(body),
            primary = L.t("anShare"), onPrimary = { Prefs.putBool(act, key, true); next() },
            secondary = L.t("anNo"), onSecondary = { Prefs.putBool(act, key, false); next() })

    private fun display(): View = page(title = L.t("dispTitle"), content = { b ->
        val rowL = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        fun card(label: String, dark: Boolean) {
            val col = LinearLayout(act).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setOnClickListener { Theme.dark = dark; rebuild() }
            }
            val prev = FrameLayout(act).apply {
                background = roundBg(if (dark) 0xFF111114.toInt() else 0xFFF2F2F7.toInt(), dp(20)).apply {
                    setStroke(dp(if (dark == Theme.dark) 3 else 1), if (dark == Theme.dark) Theme.accent else Theme.sep)
                }
            }
            prev.addView(act.tv("9:41", 28f, if (dark) Color.WHITE else Color.BLACK, bold = true).apply {
                gravity = Gravity.CENTER
            }, FrameLayout.LayoutParams(MATCH, MATCH))
            col.addView(prev, LinearLayout.LayoutParams(dp(120), dp(210)))
            col.addView(act.tv((if (dark == Theme.dark) "● " else "○ ") + label, 17f, Theme.fg).apply {
                setPadding(0, dp(10), 0, 0)
            })
            rowL.addView(col, LinearLayout.LayoutParams(WRAP, WRAP).apply { setMargins(dp(14), 0, dp(14), 0) })
        }
        card(L.t("light"), false)
        card(L.t("dark"), true)
        b.addView(rowL, LinearLayout.LayoutParams(MATCH, WRAP))

        val sw = Switch(act).apply {
            text = L.t("zoom")
            isChecked = Theme.zoomed
            setTextColor(Theme.fg)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f * Theme.textScale)
            setOnCheckedChangeListener { _, c -> Theme.zoomed = c }
        }
        b.addView(sw, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(28) })
    }, primary = L.t("continue"), onPrimary = { Theme.save(act); next() })

    private fun welcome(): View {
        val name = Prefs.get(act, "name")
        val sub = (if (name.isNotEmpty()) String.format(L.t("hi"), name) + "\n" else "") + L.t("ready")
        return page(showBack = false, icon = "👋", title = L.t("welcome"), sub = sub, content = { b ->
            b.gravity = Gravity.CENTER_HORIZONTAL
        }, primary = L.t("start"), onPrimary = { Prefs.putBool(act, "done", true); onFinished() })
    }
}
