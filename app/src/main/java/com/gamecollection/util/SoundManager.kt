package com.gamecollection.util

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

/**
 * 音效管理器
 * 播放落子、胜利、按钮点击等音效
 */
class SoundManager(context: Context) {

    private val soundPool: SoundPool
    private val sounds = mutableMapOf<String, Int>()

    var enabled = true

    init {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(attrs)
            .build()
    }

    /** 加载音效资源 */
    fun load(name: String, resId: Int, context: Context) {
        val soundId = soundPool.load(context, resId, 1)
        sounds[name] = soundId
    }

    /** 播放音效 */
    fun play(name: String) {
        if (!enabled) return
        val soundId = sounds[name] ?: return
        soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
    }

    /** 释放资源 */
    fun release() {
        soundPool.release()
    }

    companion object {
        // 音效名称常量
        const val CLICK = "click"
        const val PLACE = "place"
        const val WIN = "win"
        const val STAR = "star"
    }
}