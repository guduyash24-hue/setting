package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.CustomGesture
import com.example.model.GesturePoint
import org.json.JSONArray
import org.json.JSONObject

data class PersistedAssistiveConfig(
    val enabled: Boolean,
    val idleOpacity: Float,
    val singleTapAction: String,
    val doubleTapAction: String,
    val longPressAction: String,
    val topLevelIcons: List<String>,
    val customGestures: List<CustomGesture>
)

/**
 * Shared persistence bridge between the Compose UI and the real system-wide
 * [com.example.service.AssistiveAccessibilityService] so changes apply instantly across all apps.
 */
object AssistiveConfigStore {
    const val PREFS_NAME = "ios_assistive_touch_prefs"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_IDLE_OPACITY = "idle_opacity"
    private const val KEY_SINGLE_TAP = "single_tap"
    private const val KEY_DOUBLE_TAP = "double_tap"
    private const val KEY_LONG_PRESS = "long_press"
    private const val KEY_TOP_ICONS = "top_icons"
    private const val KEY_GESTURES = "custom_gestures"

    private const val KEY_MIGRATED_SINGLE_TAP = "migrated_single_tap_v2"

    fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(context: Context, defaults: PersistedAssistiveConfig): PersistedAssistiveConfig {
        val p = prefs(context)
        if (!p.contains(KEY_ENABLED)) {
            save(context, defaults)
            p.edit().putBoolean(KEY_MIGRATED_SINGLE_TAP, true).apply()
            return defaults
        }
        val iconsJson = p.getString(KEY_TOP_ICONS, null)
        val icons = if (iconsJson != null) {
            try {
                val arr = JSONArray(iconsJson)
                (0 until arr.length()).map { arr.getString(it) }
            } catch (_: Exception) {
                defaults.topLevelIcons
            }
        } else defaults.topLevelIcons

        val gesturesJson = p.getString(KEY_GESTURES, null)
        val gestures = if (gesturesJson != null) {
            parseGestures(gesturesJson)
        } else defaults.customGestures

        var singleTap = p.getString(KEY_SINGLE_TAP, defaults.singleTapAction) ?: defaults.singleTapAction
        var doubleTap = p.getString(KEY_DOUBLE_TAP, defaults.doubleTapAction) ?: defaults.doubleTapAction
        if (!p.getBoolean(KEY_MIGRATED_SINGLE_TAP, false)) {
            if (singleTap == "None" && doubleTap == "Open Menu") {
                singleTap = "Open Menu"
                doubleTap = "None"
                p.edit()
                    .putString(KEY_SINGLE_TAP, singleTap)
                    .putString(KEY_DOUBLE_TAP, doubleTap)
                    .putBoolean(KEY_MIGRATED_SINGLE_TAP, true)
                    .apply()
            } else {
                p.edit().putBoolean(KEY_MIGRATED_SINGLE_TAP, true).apply()
            }
        }

        return PersistedAssistiveConfig(
            enabled = p.getBoolean(KEY_ENABLED, defaults.enabled),
            idleOpacity = p.getFloat(KEY_IDLE_OPACITY, defaults.idleOpacity).coerceIn(0.15f, 1f),
            singleTapAction = singleTap,
            doubleTapAction = doubleTap,
            longPressAction = p.getString(KEY_LONG_PRESS, defaults.longPressAction) ?: defaults.longPressAction,
            topLevelIcons = icons.ifEmpty { defaults.topLevelIcons },
            customGestures = gestures
        )
    }

    fun save(context: Context, config: PersistedAssistiveConfig) {
        val iconsArr = JSONArray()
        config.topLevelIcons.forEach { iconsArr.put(it) }

        val gesturesArr = JSONArray()
        config.customGestures.forEach { g ->
            val gObj = JSONObject()
            gObj.put("id", g.id)
            gObj.put("name", g.name)
            val strokesArr = JSONArray()
            g.strokes.forEach { stroke ->
                val ptsArr = JSONArray()
                stroke.forEach { pt ->
                    val ptObj = JSONObject()
                    ptObj.put("x", pt.xNorm.toDouble())
                    ptObj.put("y", pt.yNorm.toDouble())
                    ptObj.put("t", pt.timeMs)
                    ptsArr.put(ptObj)
                }
                strokesArr.put(ptsArr)
            }
            gObj.put("strokes", strokesArr)
            gesturesArr.put(gObj)
        }

        prefs(context).edit()
            .putBoolean(KEY_ENABLED, config.enabled)
            .putFloat(KEY_IDLE_OPACITY, config.idleOpacity.coerceIn(0.15f, 1f))
            .putString(KEY_SINGLE_TAP, config.singleTapAction)
            .putString(KEY_DOUBLE_TAP, config.doubleTapAction)
            .putString(KEY_LONG_PRESS, config.longPressAction)
            .putString(KEY_TOP_ICONS, iconsArr.toString())
            .putString(KEY_GESTURES, gesturesArr.toString())
            .apply()
    }

    private fun parseGestures(raw: String): List<CustomGesture> {
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val gObj = arr.getJSONObject(i)
                val strokesArr = gObj.getJSONArray("strokes")
                val strokes = (0 until strokesArr.length()).map { sIdx ->
                    val ptsArr = strokesArr.getJSONArray(sIdx)
                    (0 until ptsArr.length()).map { pIdx ->
                        val pObj = ptsArr.getJSONObject(pIdx)
                        GesturePoint(
                            xNorm = pObj.getDouble("x").toFloat(),
                            yNorm = pObj.getDouble("y").toFloat(),
                            timeMs = pObj.getLong("t")
                        )
                    }
                }
                CustomGesture(
                    id = gObj.getString("id"),
                    name = gObj.getString("name"),
                    strokes = strokes
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
