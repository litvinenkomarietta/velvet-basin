package com.Bohkoxu0.Nitlas.data.local

import android.content.Context
import android.content.SharedPreferences
import com.Bohkoxu0.Nitlas.domain.model.GameSettings
import com.Bohkoxu0.Nitlas.domain.model.PlayerProgress
import com.Bohkoxu0.Nitlas.domain.model.PreviewSpeed
import com.Bohkoxu0.Nitlas.domain.model.ThumbSide

private const val STORE = "velvet_basin_store"
private const val KEY_BEST_STAGE = "best_stage"
private const val KEY_BEST_CHAIN = "best_chain"
private const val KEY_DELIVERED = "total_delivered"
private const val KEY_TUTORIAL = "tutorial_done"
private const val KEY_SPEED = "preview_speed"
private const val KEY_SIDE = "thumb_side"
private const val KEY_ASSIST = "relay_assist"

class VelvetPreferences(context: Context) {

    private val store: SharedPreferences =
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE)

    fun readProgress(): PlayerProgress = PlayerProgress(
        bestStage = store.getInt(KEY_BEST_STAGE, 0),
        bestChain = store.getInt(KEY_BEST_CHAIN, 0),
        totalDelivered = store.getInt(KEY_DELIVERED, 0),
        tutorialDone = store.getBoolean(KEY_TUTORIAL, false)
    )

    fun writeProgress(progress: PlayerProgress) {
        store.edit()
            .putInt(KEY_BEST_STAGE, progress.bestStage)
            .putInt(KEY_BEST_CHAIN, progress.bestChain)
            .putInt(KEY_DELIVERED, progress.totalDelivered)
            .putBoolean(KEY_TUTORIAL, progress.tutorialDone)
            .apply()
    }

    fun readSettings(): GameSettings = GameSettings(
        previewSpeed = speedFrom(store.getString(KEY_SPEED, null)),
        thumbSide = sideFrom(store.getString(KEY_SIDE, null)),
        relayAssist = store.getBoolean(KEY_ASSIST, true)
    )

    fun writeSettings(settings: GameSettings) {
        store.edit()
            .putString(KEY_SPEED, settings.previewSpeed.name)
            .putString(KEY_SIDE, settings.thumbSide.name)
            .putBoolean(KEY_ASSIST, settings.relayAssist)
            .apply()
    }

    private fun speedFrom(raw: String?): PreviewSpeed =
        PreviewSpeed.entries.firstOrNull { it.name == raw } ?: PreviewSpeed.NORMAL

    private fun sideFrom(raw: String?): ThumbSide =
        ThumbSide.entries.firstOrNull { it.name == raw } ?: ThumbSide.RIGHT
}
