package io.github.oke1943.azsaplayer.playback

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 再生の記録（調査用）。再生が止まった・始まった理由、操作した相手（アプリやイヤホン）、
 * 音の出力先の変化、サービスの起動・終了を端末内に残す。外部には送らない。
 * 「勝手に止まる」ときに、アプリの判断なのか、端末やイヤホンからの指示なのかを見分けるために使う。
 */
object PlaybackLog {
    private const val FILE = "playback_log.txt"
    private const val KEEP_LINES = 400
    private val time = SimpleDateFormat("MM-dd HH:mm:ss", Locale.US)
    private val lock = Any()

    private fun file(context: Context) = File(context.applicationContext.filesDir, FILE)

    fun add(context: Context, message: String) {
        synchronized(lock) {
            runCatching {
                val f = file(context)
                val line = "${time.format(Date())}  $message"
                val lines = if (f.exists()) f.readLines() else emptyList()
                f.writeText((lines + line).takeLast(KEEP_LINES).joinToString("\n", postfix = "\n"))
            }
        }
    }

    fun read(context: Context): String = synchronized(lock) { runCatching { file(context).readText() }.getOrDefault("") }

    fun clear(context: Context) {
        synchronized(lock) { runCatching { file(context).delete() } }
    }
}
