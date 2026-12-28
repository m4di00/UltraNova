package com.ultranova.app

import android.content.Context
import android.net.Uri
import android.view.View
import dalvik.system.DexClassLoader
import java.io.File
import java.net.URL
import java.security.MessageDigest

/** Loads com.ultranova.module.* from a downloaded file; code only ever comes from our own HTTPS address. */
object Modules {
    private const val SOURCE = "https://ultranova.nova-nv.top/update/module.dex"
    private fun prefs(c: Context) = c.getSharedPreferences("module", 0)
    private fun file(c: Context, version: Long) = File(c.codeCacheDir, "module-$version.apk")

    private class ChildFirst(path: String, parent: ClassLoader) : DexClassLoader(path, null, null, parent) {
        override fun loadClass(name: String, resolve: Boolean): Class<*> =
            if (name.startsWith("com.ultranova.module.")) findLoadedClass(name) ?: findClass(name)
            else super.loadClass(name, resolve)
    }

    private fun load(c: Context, f: File): View {
        val cls = ChildFirst(f.absolutePath, c.classLoader).loadClass("com.ultranova.module.Screen")
        val screen = cls.getDeclaredConstructor().newInstance()
        return cls.getMethod("view", Context::class.java).invoke(screen, c) as View
    }

    /** The downloaded module, or the one built into the app if there is none or it is broken. */
    fun view(c: Context): View {
        val v = prefs(c).getLong("version", 0)
        if (v > 0) try {
            return load(c, file(c, v))
        } catch (e: Throwable) {
            prefs(c).edit().clear().apply()
        }
        return com.ultranova.module.Screen().view(c)
    }

    /** Comment list from the installed module, or null to use the built-in one. */
    // Must go through ChildFirst: a direct reference would always resolve to the copy built into the APK.
    fun comments(c: Context, videoId: String): View? {
        val v = prefs(c.applicationContext).getLong("version", 0)
        val f = file(c.applicationContext, v)
        if (v > 0 && f.exists()) try {
            val cls = ChildFirst(f.absolutePath, c.classLoader).loadClass("com.ultranova.module.Screen")
            return cls.getMethod("comments", Context::class.java, String::class.java)
                .invoke(cls.getDeclaredConstructor().newInstance(), c, videoId) as View
        } catch (e: Throwable) {
            android.util.Log.e("UltraNova", "update failed, using built-in comments", e)
        }
        return com.ultranova.module.Screen().comments(c, videoId)
    }

    /** Blocking: call off the main thread. Returns a message for the user. */
    fun install(c: Context, update: Uri): String {
        val text = c.contentResolver.openInputStream(update)!!.use { it.readBytes().take(1000).toByteArray().decodeToString() }
        val map = text.lines().filter { "=" in it }.associate { it.substringBefore("=").trim() to it.substringAfter("=").trim() }
        val version = map["version"]?.toLongOrNull() ?: return "Это не файл обновления"
        val hash = map["hash"] ?: return "Это не файл обновления"
        if (version <= prefs(c).getLong("version", 0)) return "Это обновление уже установлено или устарело"
        val bytes = URL(SOURCE).openStream().use { it.readBytes() }
        val real = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
        if (real != hash) return "Файл обновления не совпадает с тем, что на сервере"
        val f = file(c, version)
        f.delete()
        f.outputStream().use { out -> f.setReadOnly(); out.write(bytes) } // Android 14 requires read-only code
        load(c, f) // fails here, before we switch, if the module is broken
        prefs(c).edit().putLong("version", version).apply()
        File(c.codeCacheDir, "active").writeText(version.toString())
        File(c.codeCacheDir, "booting").delete()
        return "Обновление установлено. Закройте приложение полностью и откройте снова"
    }
}
