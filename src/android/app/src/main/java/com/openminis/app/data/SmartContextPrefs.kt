package com.openminis.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * [T-smart-context] Lean fixed-context mode: same tools, same abilities,
 * less fixed prompt. Tool schemas keep every parameter, type, enum and
 * required field; only verbose prose descriptions are shortened to their
 * first paragraph/sentence (see ToolDescriptionTrimmer). Memory injection
 * is size-capped with an explicit marker; the full text stays on disk and
 * reachable via memory_get.
 *
 * Default ON for small windows (<= 64K, where a ~22K fixed prompt eats a
 * third of the window and slow local/hosted providers time out ingesting
 * it), OFF for large windows unless the user turns it on. The setting is
 * tri-state in effect: unset = auto by window, set = user wins.
 */
object SmartContextPrefs {
    const val PREFS = "minis_smart_context_prefs"
    const val KEY_LEAN = "leanFixedContext"
    const val SMALL_WINDOW_TOKENS = 65_536

    /** Caps (chars) for injected memory in lean mode. ~4 chars/token. */
    const val LEAN_GLOBAL_MEMORY_CHARS = 6_000
    const val LEAN_DAILY_MEMORY_CHARS = 6_000

    @Volatile
    private var appContext: Context? = null

    private val _leanOverride = MutableStateFlow<Boolean?>(null)
    val leanOverride: StateFlow<Boolean?> = _leanOverride.asStateFlow()

    fun prime(context: Context) {
        appContext = context.applicationContext
        val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        _leanOverride.value = if (p.contains(KEY_LEAN)) p.getBoolean(KEY_LEAN, false) else null
    }

    fun setLean(context: Context, on: Boolean?) {
        val e = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        if (on == null) e.remove(KEY_LEAN) else e.putBoolean(KEY_LEAN, on)
        e.apply()
        _leanOverride.value = on
    }

    /** Lean when the user forced it, or (unset) the window is small/unknown-small. */
    fun leanForWindow(windowTokens: Int?): Boolean =
        _leanOverride.value ?: (windowTokens != null && windowTokens in 1..SMALL_WINDOW_TOKENS)

    /** Memory caps apply in lean mode; without a window, only when forced on. */
    fun leanMemory(): Boolean = _leanOverride.value == true
}
