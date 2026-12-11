package com.matkey.keyboard.clipboard

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class ClipItem(
    val id: Long,
    val text: String,
    val pinned: Boolean,
    val timestamp: Long
)

object ClipboardStore {
    private const val PREF = "matkey_clipboard"
    private const val KEY = "items"
    private const val MAX_ITEMS = 100

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)

    fun list(ctx: Context): List<ClipItem> {
        if (!MatKeyClipboardPrefs.enabled(ctx)) return emptyList()
        val raw = prefs(ctx).getString(KEY, "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.getJSONObject(i)
                ClipItem(
                    id = o.getLong("id"),
                    text = o.getString("text"),
                    pinned = o.optBoolean("pinned", false),
                    timestamp = o.optLong("ts", 0L)
                )
            }.sortedWith(compareByDescending<ClipItem> { it.pinned }.thenByDescending { it.timestamp })
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun add(ctx: Context, text: String) {
        if (!MatKeyClipboardPrefs.enabled(ctx)) return
        val t = text.trim()
        if (t.isEmpty() || t.length > 5000) return
        val items = list(ctx).toMutableList()
        // dedupe
        items.removeAll { it.text == t }
        items.add(0, ClipItem(System.currentTimeMillis(), t, false, System.currentTimeMillis()))
        // keep pinned + newest
        val pinned = items.filter { it.pinned }
        val rest = items.filter { !it.pinned }.take(MAX_ITEMS - pinned.size)
        save(ctx, pinned + rest)
    }

    fun togglePin(ctx: Context, id: Long) {
        val items = list(ctx).map {
            if (it.id == id) it.copy(pinned = !it.pinned) else it
        }
        save(ctx, items)
    }

    fun delete(ctx: Context, id: Long) {
        save(ctx, list(ctx).filter { it.id != id })
    }

    fun clear(ctx: Context) {
        val pinned = list(ctx).filter { it.pinned }
        save(ctx, pinned)
    }

    fun search(ctx: Context, query: String): List<ClipItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return list(ctx)
        return list(ctx).filter { it.text.lowercase().contains(q) }
    }

    private fun save(ctx: Context, items: List<ClipItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("text", item.text)
                put("pinned", item.pinned)
                put("ts", item.timestamp)
            })
        }
        prefs(ctx).edit().putString(KEY, arr.toString()).apply()
    }
}

object MatKeyClipboardPrefs {
    private const val NAME = "matkey_prefs"

    fun enabled(ctx: Context): Boolean =
        ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE)
            .getBoolean("clipboard_enabled", true)

    fun setEnabled(ctx: Context, v: Boolean) =
        ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE)
            .edit().putBoolean("clipboard_enabled", v).apply()
}
