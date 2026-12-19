package com.ioslike.launcher

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var root: FrameLayout
    private var setup: SetupFlow? = null
    private var home: HomeView? = null
    private var lock: LockView? = null
    private var permCb: ((Boolean) -> Unit)? = null

    private val screenOff = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) { showLock() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(ColorDrawable(Color.BLACK))
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        Theme.load(this)
        L.init(this)

        root = FrameLayout(this)
        setContentView(root)

        if (Prefs.bool(this, "done")) { startHome(); showLock() } else startSetup()

        val f = IntentFilter(Intent.ACTION_SCREEN_OFF)
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(screenOff, f, Context.RECEIVER_NOT_EXPORTED)
        else registerReceiver(screenOff, f)
    }

    override fun onDestroy() {
        try { unregisterReceiver(screenOff) } catch (e: Exception) {}
        super.onDestroy()
    }

    private fun startSetup() {
        root.removeAllViews()
        home = null
        setup = SetupFlow(this) { startHome() }
        root.addView(setup)
    }

    private fun startHome() {
        root.removeAllViews()
        setup = null
        lock = null
        home = HomeView(this)
        root.addView(home)
    }

    private fun showLock() {
        if (home == null || lock != null || !Prefs.hasPass(this)) return
        lock = LockView(this) {
            lock?.let { root.removeView(it) }
            lock = null
            setBars(lightBg = false)
        }
        root.addView(lock)
    }

    fun resetSetup() {
        Prefs.clear(this)
        Theme.reset()
        L.init(this)
        startSetup()
    }

    fun setBars(lightBg: Boolean) {
        var f = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        if (lightBg) f = f or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        window.decorView.systemUiVisibility = f
    }

    fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()

    fun ask(perms: Array<String>, cb: (Boolean) -> Unit) {
        permCb = cb
        requestPermissions(perms, 1)
    }

    override fun onRequestPermissionsResult(code: Int, perms: Array<out String>, res: IntArray) {
        super.onRequestPermissionsResult(code, perms, res)
        val cb = permCb
        permCb = null
        cb?.invoke(res.isNotEmpty() && res.all { it == PackageManager.PERMISSION_GRANTED })
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (lock != null) return
        if (setup?.back() == true) return
        // лаунчер: на главном экране «назад» ничего не делает
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        if (intent?.hasCategory(Intent.CATEGORY_HOME) == true) home?.toFirstPage()
    }
}
