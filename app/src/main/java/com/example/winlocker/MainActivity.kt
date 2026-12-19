package com.example.winlocker

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * Honest "focus lock" screen.
 *
 * - Fullscreen immersive mode on start.
 * - Volume and screen brightness pushed to maximum on start.
 * - The BACK button is disabled while locked.
 * - The ONLY way out is entering the correct password, which:
 *     1. actually unlocks (no fake "wrong password" when it's right),
 *     2. restores the original volume/brightness,
 *     3. finishes the activity for real.
 *
 * HOME / RECENTS:
 * If this app is enrolled as the device's Device Owner (one-time adb command,
 * run by the device's own owner -- see README), it uses Android's official
 * Lock Task Mode to also block Home and Recents. If it is NOT Device Owner,
 * those buttons behave normally -- the app never pretends otherwise.
 */
class MainActivity : AppCompatActivity() {

    private val correctPassword = "1234"

    private var originalVolume = 0
    private var originalBrightness = -1 // -1 = "wasn't able to read it"
    private var originalBrightnessMode = -1

    private lateinit var audioManager: AudioManager
    private var lockSoundPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        enableImmersiveMode()
        maximizeVolumeAndBrightness()
        tryStartLockTask()
        startLockSound()

        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val unlockButton = findViewById<Button>(R.id.unlockButton)
        val errorText = findViewById<TextView>(R.id.errorText)

        unlockButton.setOnClickListener {
            val entered = passwordInput.text.toString()
            if (entered == correctPassword) {
                // Correct password -> really unlock. No deception: this always works.
                unlockAndExit()
            } else {
                errorText.visibility = View.VISIBLE
                passwordInput.text.clear()
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enableImmersiveMode()
    }

    private fun enableImmersiveMode() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            )
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun maximizeVolumeAndBrightness() {
        // --- Volume ---
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        originalVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxVolume, 0)

        // --- Screen brightness (window-level; doesn't need WRITE_SETTINGS permission) ---
        val layoutParams = window.attributes
        originalBrightness =
            (layoutParams.screenBrightness * 255).toInt().coerceIn(-1, 255)
        layoutParams.screenBrightness = 1.0f // 0f..1f, 1f = max
        window.attributes = layoutParams
    }

    private fun restoreVolumeAndBrightness() {
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, originalVolume, 0)

        val layoutParams = window.attributes
        layoutParams.screenBrightness =
            WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE // hand control back to the system
        window.attributes = layoutParams
    }

    private fun unlockAndExit() {
        restoreVolumeAndBrightness()
        tryStopLockTask()
        stopLockSound()
        finishAndRemoveTask() // really closes the app, no trick, no residual lock
    }

    /** Loops the res/raw/lock_sound audio for as long as the screen is locked. */
    private fun startLockSound() {
        lockSoundPlayer = MediaPlayer.create(this, R.raw.lock_sound)?.apply {
            isLooping = true
            start()
        }
    }

    private fun stopLockSound() {
        lockSoundPlayer?.let {
            if (it.isPlaying) it.stop()
            it.release()
        }
        lockSoundPlayer = null
    }

    override fun onDestroy() {
        stopLockSound()
        super.onDestroy()
    }

    /**
     * Starts Lock Task Mode (blocks Home/Recents too) ONLY if this app has been
     * set as Device Owner on this device. If it hasn't, this does nothing and
     * the app simply behaves like an ordinary fullscreen app -- no crash, no
     * fake lock claimed.
     */
    private fun tryStartLockTask() {
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val admin = ComponentName(this, LockDeviceAdminReceiver::class.java)
        if (dpm.isDeviceOwnerApp(packageName)) {
            dpm.setLockTaskPackages(admin, arrayOf(packageName))
            startLockTask()
        }
    }

    private fun tryStopLockTask() {
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        if (dpm.isDeviceOwnerApp(packageName)) {
            stopLockTask()
        }
    }

    // Back button does nothing while locked -- the password is the only way out.
    override fun onBackPressed() {
        // intentionally not calling super.onBackPressed()
    }
}
