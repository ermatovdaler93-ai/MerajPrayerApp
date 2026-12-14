package tj.meraj.prayertimes

import android.media.AudioAttributes
import android.media.MediaPlayer

class QuranAudioPlayer {
    private var player: MediaPlayer? = null
    private var queue: List<String> = emptyList()
    private var index = 0
    private var stopped = true

    fun play(urls: List<String>) {
        stop()
        queue = urls
        index = 0
        stopped = false
        playCurrent()
    }

    private fun playCurrent() {
        if (stopped || index >= queue.size) return
        val media = MediaPlayer()
        player = media
        media.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
        media.setOnPreparedListener { if (!stopped) it.start() }
        media.setOnCompletionListener {
            it.release()
            player = null
            index++
            playCurrent()
        }
        media.setOnErrorListener { mp, _, _ ->
            mp.release()
            player = null
            stopped = true
            true
        }
        try {
            media.setDataSource(queue[index])
            media.prepareAsync()
        } catch (_: Exception) {
            media.release()
            player = null
            stopped = true
        }
    }

    fun stop() {
        stopped = true
        queue = emptyList()
        index = 0
        player?.runCatching { stop() }
        player?.release()
        player = null
    }
}
