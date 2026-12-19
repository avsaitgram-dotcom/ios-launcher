package com.ioslike.launcher

import android.content.Context
import android.util.Base64
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Локальное хранилище настроек, аккаунта и код-пароля (пароли только в виде PBKDF2-хэша с солью). */
object Prefs {
    private fun sp(c: Context) = c.getSharedPreferences("setup", Context.MODE_PRIVATE)

    fun get(c: Context, k: String, def: String = ""): String = sp(c).getString(k, def) ?: def
    fun put(c: Context, k: String, v: String) = sp(c).edit().putString(k, v).apply()
    fun bool(c: Context, k: String, def: Boolean = false): Boolean = sp(c).getBoolean(k, def)
    fun putBool(c: Context, k: String, v: Boolean) = sp(c).edit().putBoolean(k, v).apply()
    fun int(c: Context, k: String, def: Int = 0): Int = sp(c).getInt(k, def)
    fun putInt(c: Context, k: String, v: Int) = sp(c).edit().putInt(k, v).apply()
    fun has(c: Context, k: String): Boolean = sp(c).contains(k)
    fun clear(c: Context) = sp(c).edit().clear().apply()

    private fun hash(secret: String, salt: ByteArray): String {
        val spec = PBEKeySpec(secret.toCharArray(), salt, 60000, 256)
        val key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        return Base64.encodeToString(key, Base64.NO_WRAP)
    }

    private fun store(c: Context, prefix: String, secret: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        put(c, prefix + "_salt", Base64.encodeToString(salt, Base64.NO_WRAP))
        put(c, prefix + "_hash", hash(secret, salt))
    }

    private fun verify(c: Context, prefix: String, secret: String): Boolean {
        val s = get(c, prefix + "_salt")
        val h = get(c, prefix + "_hash")
        if (s.isEmpty() || h.isEmpty()) return false
        return hash(secret, Base64.decode(s, Base64.NO_WRAP)) == h
    }

    fun savePass(c: Context, code: String) = store(c, "pass", code)
    fun checkPass(c: Context, code: String) = verify(c, "pass", code)
    fun hasPass(c: Context) = has(c, "pass_hash")

    fun saveAccount(c: Context, name: String, email: String, password: String) {
        put(c, "name", name)
        put(c, "email", email)
        store(c, "acct", password)
    }

    fun checkAccount(c: Context, password: String) = verify(c, "acct", password)
}
