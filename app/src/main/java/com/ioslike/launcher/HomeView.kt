package com.ioslike.launcher

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.provider.MediaStore
import android.provider.Settings
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextClock
import android.widget.TextView

class App(val label: String, val pkg: String, val launch: Intent, val icon: Drawable)

/** Горизонтальный пейджер со «страницами» как на домашнем экране iOS. */
class Pager(c: Context, private val onPage: (Int) -> Unit) : HorizontalScrollView(c) {
    var pageW = 0
    private var lastV = 0

    override fun fling(velocityX: Int) { lastV = velocityX }

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        if (ev.actionMasked == MotionEvent.ACTION_DOWN) lastV = 0
        val r = super.onTouchEvent(ev)
        if (ev.actionMasked == MotionEvent.ACTION_UP || ev.actionMasked == MotionEvent.ACTION_CANCEL) snap()
        return r
    }

    private fun snap() {
        if (pageW <= 0) return
        val pos = scrollX.toFloat() / pageW
        var p = Math.round(pos)
        if (lastV > 600) p = Math.ceil(pos.toDouble()).toInt()
        else if (lastV < -600) p = Math.floor(pos.toDouble()).toInt()
        val count = (getChildAt(0) as? LinearLayout)?.childCount ?: 1
        smoothScrollTo(p.coerceIn(0, count - 1) * pageW, 0)
    }

    fun toPage(p: Int) { if (pageW > 0) smoothScrollTo(p * pageW, 0) }

    override fun onScrollChanged(l: Int, t: Int, oldl: Int, oldt: Int) {
        super.onScrollChanged(l, t, oldl, oldt)
        if (pageW > 0) onPage(Math.round(l.toFloat() / pageW))
    }
}

/** Домашний экран: виджет с часами и приветствием, сетка иконок 4×5, страницы, док. */
class HomeView(private val act: MainActivity) : InsetLayout(act) {

    private val pm = act.packageManager
    private val dotsRow = LinearLayout(act)
    private val pager = Pager(act) { updateDots(it) }
    private val strip = LinearLayout(act)
    private var pageCount = 1

    init {
        background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            if (Theme.dark) intArrayOf(0xFF10252E.toInt(), 0xFF1B4B57.toInt(), 0xFF1C2230.toInt())
            else intArrayOf(0xFF7FD1DF.toInt(), 0xFF2F86A6.toInt(), 0xFF22406B.toInt())
        )
        act.setBars(lightBg = false)
        build()
    }

    fun toFirstPage() = pager.toPage(0)

    private fun loadApps(): List<App> {
        val main = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(main, 0)
            .filter { it.activityInfo.packageName != act.packageName }
            .map {
                App(
                    it.loadLabel(pm).toString(), it.activityInfo.packageName,
                    Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                        .setClassName(it.activityInfo.packageName, it.activityInfo.name)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    it.loadIcon(pm)
                )
            }
            .distinctBy { it.pkg }
            .sortedBy { it.label.lowercase() }
    }

    private fun build() {
        val col = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL }
        col.addView(widget(), LinearLayout.LayoutParams(MATCH, WRAP))

        val apps = loadApps()
        val dockPkgs = listOf(
            Intent(Intent.ACTION_DIAL),
            Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")),
            Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")),
            Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        ).mapNotNull { pm.resolveActivity(it, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName }
            .filter { it != "android" }.distinct()
        val dock = dockPkgs.mapNotNull { p -> apps.firstOrNull { it.pkg == p } }.take(4)
        val grid = apps.filter { a -> dock.none { it.pkg == a.pkg } }

        val cols = 4
        val rows = 5
        val per = cols * rows
        pageCount = maxOf(1, (grid.size + per - 1) / per)
        strip.orientation = LinearLayout.HORIZONTAL
        val cellW = resources.displayMetrics.widthPixels / cols
        val isz = (cellW * 0.62f * (if (Theme.zoomed) 1.12f else 1f)).toInt()

        for (p in 0 until pageCount) {
            val page = LinearLayout(act).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(8), 0, 0) }
            for (r in 0 until rows) {
                val rowL = LinearLayout(act).apply { orientation = LinearLayout.HORIZONTAL }
                for (c in 0 until cols) {
                    val i = p * per + r * cols + c
                    rowL.addView(
                        if (i < grid.size) cell(grid[i], isz) else View(act),
                        LinearLayout.LayoutParams(0, MATCH, 1f)
                    )
                }
                page.addView(rowL, LinearLayout.LayoutParams(MATCH, 0, 1f))
            }
            strip.addView(page, LinearLayout.LayoutParams(resources.displayMetrics.widthPixels, MATCH))
        }
        pager.isHorizontalScrollBarEnabled = false
        pager.overScrollMode = OVER_SCROLL_NEVER
        pager.isFillViewport = true
        pager.addView(strip, LayoutParams(WRAP, MATCH))
        pager.addOnLayoutChangeListener { _, l, _, r, _, _, _, _, _ ->
            val w = r - l
            if (w > 0 && w != pager.pageW) {
                pager.pageW = w
                for (i in 0 until strip.childCount) strip.getChildAt(i).layoutParams = LinearLayout.LayoutParams(w, MATCH)
            }
        }
        col.addView(pager, LinearLayout.LayoutParams(MATCH, 0, 1f))

        dotsRow.gravity = Gravity.CENTER
        for (i in 0 until pageCount) {
            dotsRow.addView(View(act).apply { background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(Color.WHITE) } },
                LinearLayout.LayoutParams(dp(7), dp(7)).apply { setMargins(dp(4), 0, dp(4), 0) })
        }
        col.addView(dotsRow, LinearLayout.LayoutParams(MATCH, dp(24)))
        updateDots(0)

        val dockBar = LinearLayout(act).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = roundBg(0x40FFFFFF, dp(30))
            setPadding(dp(8), dp(12), dp(8), dp(12))
        }
        val dockIsz = (cellW * 0.62f).toInt()
        for (a in dock) dockBar.addView(cell(a, dockIsz, label = false), LinearLayout.LayoutParams(0, WRAP, 1f))
        if (dock.isNotEmpty()) col.addView(dockBar, LinearLayout.LayoutParams(MATCH, WRAP).apply {
            setMargins(dp(12), dp(4), dp(12), dp(10))
        })
        addView(col, LayoutParams(MATCH, MATCH))
    }

    private fun updateDots(page: Int) {
        for (i in 0 until dotsRow.childCount) dotsRow.getChildAt(i).alpha = if (i == page) 1f else 0.4f
    }

    private fun widget(): View {
        val w = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(28), dp(20), dp(28), dp(8))
            setOnLongClickListener { confirmReset(); true }
        }
        w.addView(TextClock(act).apply {
            format12Hour = "EEEE, d MMMM"; format24Hour = "EEEE, d MMMM"
            setTextColor(0xCCFFFFFF.toInt()); setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f * Theme.textScale)
            typeface = Typeface.DEFAULT_BOLD
        })
        w.addView(TextClock(act).apply {
            format12Hour = "h:mm"; format24Hour = "HH:mm"
            setTextColor(Color.WHITE); setTextSize(TypedValue.COMPLEX_UNIT_SP, 64f * Theme.textScale)
            typeface = Typeface.create("sans-serif-thin", Typeface.NORMAL)
        })
        val name = Prefs.get(act, "name")
        if (name.isNotEmpty()) w.addView(act.tv(String.format(L.t("hi"), name), 20f, Color.WHITE))
        return w
    }

    private fun confirmReset() {
        AlertDialog.Builder(act).setMessage(L.t("resetQ"))
            .setNegativeButton(L.t("cancel"), null)
            .setPositiveButton(L.t("reset")) { _, _ -> act.resetSetup() }
            .show()
    }

    private fun renderIcon(d: Drawable, s: Int): Bitmap {
        val bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        if (d is AdaptiveIconDrawable) {
            val o = (s * 0.25f).toInt()
            d.background?.let { it.setBounds(-o, -o, s + o, s + o); it.draw(c) }
            d.foreground?.let { it.setBounds(-o, -o, s + o, s + o); it.draw(c) }
        } else {
            c.drawColor(Color.WHITE)
            val pad = (s * 0.14f).toInt()
            d.setBounds(pad, pad, s - pad, s - pad)
            d.draw(c)
        }
        return bmp
    }

    private fun cell(app: App, isz: Int, label: Boolean = true): View {
        val col = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setOnClickListener { v ->
                v.animate().scaleX(0.9f).scaleY(0.9f).setDuration(80).withEndAction {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(80).start()
                }.start()
                try { act.startActivity(app.launch) } catch (e: Exception) { act.toast(app.label) }
            }
            setOnLongClickListener {
                AlertDialog.Builder(act).setTitle(app.label)
                    .setItems(arrayOf(L.t("appInfo"), L.t("uninstall"))) { _, which ->
                        val uri = Uri.parse("package:" + app.pkg)
                        act.startActivity(
                            if (which == 0) Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri)
                            else Intent(Intent.ACTION_DELETE, uri)
                        )
                    }.show()
                true
            }
        }
        val img = ImageView(act).apply {
            setImageBitmap(renderIcon(app.icon, isz))
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(v: View, o: Outline) {
                    o.setRoundRect(0, 0, v.width, v.height, v.width * 0.2237f)
                }
            }
            clipToOutline = true
        }
        col.addView(img, LinearLayout.LayoutParams(isz, isz))
        if (label) {
            col.addView(TextView(act).apply {
                text = app.label
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f * Theme.textScale)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                gravity = Gravity.CENTER
                setShadowLayer(4f, 0f, 1f, 0x66000000)
                setPadding(dp(2), dp(6), dp(2), 0)
            }, LinearLayout.LayoutParams(MATCH, WRAP))
        }
        return col
    }

    private fun dp(v: Number) = act.dp(v)
}
