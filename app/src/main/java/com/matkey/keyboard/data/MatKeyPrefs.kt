package com.matkey.keyboard.data

import android.content.Context
import android.content.SharedPreferences

object MatKeyPrefs {
    private const val NAME = "matkey_prefs"

    private fun prefs(ctx: Context): SharedPreferences =
        ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun language(ctx: Context): String =
        prefs(ctx).getString("language", "fa") ?: "fa"

    fun setLanguage(ctx: Context, lang: String) =
        prefs(ctx).edit().putString("language", lang).apply()

    fun themeId(ctx: Context): String =
        prefs(ctx).getString("theme_id", "neon_purple") ?: "neon_purple"

    fun setThemeId(ctx: Context, id: String) =
        prefs(ctx).edit().putString("theme_id", id).apply()

    fun keyHeightDp(ctx: Context): Int =
        prefs(ctx).getInt("key_height", 48)

    fun setKeyHeightDp(ctx: Context, h: Int) =
        prefs(ctx).edit().putInt("key_height", h.coerceIn(36, 64)).apply()

    fun showNumberRow(ctx: Context): Boolean =
        prefs(ctx).getBoolean("number_row", true)

    fun setShowNumberRow(ctx: Context, v: Boolean) =
        prefs(ctx).edit().putBoolean("number_row", v).apply()

    fun soundEnabled(ctx: Context): Boolean =
        prefs(ctx).getBoolean("sound", false)

    fun setSoundEnabled(ctx: Context, v: Boolean) =
        prefs(ctx).edit().putBoolean("sound", v).apply()

    fun vibrateEnabled(ctx: Context): Boolean =
        prefs(ctx).getBoolean("vibrate", true)

    fun setVibrateEnabled(ctx: Context, v: Boolean) =
        prefs(ctx).edit().putBoolean("vibrate", v).apply()

    fun learningEnabled(ctx: Context): Boolean =
        prefs(ctx).getBoolean("learning", true)

    fun setLearningEnabled(ctx: Context, v: Boolean) =
        prefs(ctx).edit().putBoolean("learning", v).apply()

    fun suggestionsEnabled(ctx: Context): Boolean =
        prefs(ctx).getBoolean("suggestions", true)

    fun setSuggestionsEnabled(ctx: Context, v: Boolean) =
        prefs(ctx).edit().putBoolean("suggestions", v).apply()

    fun swipeEnabled(ctx: Context): Boolean =
        prefs(ctx).getBoolean("swipe", true)

    fun setSwipeEnabled(ctx: Context, v: Boolean) =
        prefs(ctx).edit().putBoolean("swipe", v).apply()

    /** standard | one_hand_right | one_hand_left | floating | compact */
    fun keyboardMode(ctx: Context): String =
        prefs(ctx).getString("kb_mode", "standard") ?: "standard"

    fun setKeyboardMode(ctx: Context, mode: String) =
        prefs(ctx).edit().putString("kb_mode", mode).apply()

    fun backgroundUri(ctx: Context): String? =
        prefs(ctx).getString("bg_uri", null)

    fun setBackgroundUri(ctx: Context, uri: String?) =
        prefs(ctx).edit().putString("bg_uri", uri).apply()

    fun recentEmojis(ctx: Context): List<String> {
        val raw = prefs(ctx).getString("recent_emoji", "") ?: ""
        return if (raw.isBlank()) emptyList() else raw.split("|").filter { it.isNotBlank() }
    }

    fun addRecentEmoji(ctx: Context, emoji: String) {
        val list = recentEmojis(ctx).toMutableList()
        list.remove(emoji)
        list.add(0, emoji)
        while (list.size > 40) list.removeAt(list.lastIndex)
        prefs(ctx).edit().putString("recent_emoji", list.joinToString("|")).apply()
    }

    fun favoriteEmojis(ctx: Context): Set<String> =
        prefs(ctx).getStringSet("fav_emoji", emptySet()) ?: emptySet()

    fun toggleFavoriteEmoji(ctx: Context, emoji: String) {
        val set = favoriteEmojis(ctx).toMutableSet()
        if (!set.add(emoji)) set.remove(emoji)
        prefs(ctx).edit().putStringSet("fav_emoji", set).apply()
    }

    fun learnedWordsRaw(ctx: Context): String =
        prefs(ctx).getString("learned_words", "") ?: ""

    fun setLearnedWordsRaw(ctx: Context, raw: String) =
        prefs(ctx).edit().putString("learned_words", raw).apply()
}
