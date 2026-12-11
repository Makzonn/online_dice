package com.example.megatron3000.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool

enum class GameSound(val prefix: String) {
    CLICK("sfx_click"),
    DICE_ROLL("sfx_dice"),
    VICTORY("sfx_victory"),
    DEFEAT("sfx_defeat")
}

enum class BgMusic(val prefix: String) {
    MENU("bg_menu"),
    GAMEPLAY("bg_game")
}

class SoundManager(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var currentCategory: BgMusic? = null
    private var lastPlayedMusicResId: Int? = null

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val loadedSfxPools = mutableMapOf<GameSound, List<Int>>()
    private val musicTrackPools = mutableMapOf<BgMusic, List<Int>>()

    init {
        GameSound.entries.forEach { category ->
            val resIds = findRawResources(category.prefix)
            val soundIds = resIds.map { resId -> soundPool.load(context, resId, 1) }
            if (soundIds.isNotEmpty()) {
                loadedSfxPools[category] = soundIds
            }
        }

        BgMusic.entries.forEach { category ->
            val resIds = findRawResources(category.prefix)
            if (resIds.isNotEmpty()) {
                musicTrackPools[category] = resIds
            }
        }
    }

    fun playSfx(sound: GameSound, volume: Float = 1.0f) {
        val pool = loadedSfxPools[sound] ?: return
        if (pool.isEmpty()) return

        val randomSoundId = pool.random()
        soundPool.play(randomSoundId, volume, volume, 1, 0, 1.0f)
    }

    fun playMusic(category: BgMusic, volume: Float = 0.55f) {
        if (currentCategory == category && mediaPlayer?.isPlaying == true) return

        stopMusic()
        currentCategory = category
        playNextRandomTrack(category, volume)
    }

    private fun playNextRandomTrack(category: BgMusic, volume: Float) {
        val tracks = musicTrackPools[category] ?: return
        if (tracks.isEmpty()) return

        val candidates = if (tracks.size > 1 && lastPlayedMusicResId != null) {
            tracks.filter { it != lastPlayedMusicResId }
        } else {
            tracks
        }

        val nextResId = candidates.random()
        lastPlayedMusicResId = nextResId

        mediaPlayer?.release()
        mediaPlayer = MediaPlayer.create(context, nextResId)?.apply {
            isLooping = false
            setVolume(volume, volume)
            setOnCompletionListener {
                if (currentCategory == category) {
                    playNextRandomTrack(category, volume)
                }
            }
            start()
        }
    }

    fun stopMusic() {
        currentCategory = null
        mediaPlayer?.let {
            it.setOnCompletionListener(null)
            if (it.isPlaying) it.stop()
            it.release()
        }
        mediaPlayer = null
    }

    fun release() {
        stopMusic()
        soundPool.release()
    }

    private fun findRawResources(prefix: String): List<Int> {
        val foundIds = mutableListOf<Int>()

        val singleId = getRawResId(prefix)
        if (singleId != 0) foundIds.add(singleId)

        for (i in 1..30) {
            val numberedId = getRawResId("${prefix}_$i")
            if (numberedId != 0) {
                foundIds.add(numberedId)
            }
        }

        return foundIds
    }

    private fun getRawResId(name: String): Int {
        return context.resources.getIdentifier(name, "raw", context.packageName)
    }
}
