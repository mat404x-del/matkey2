package com.matkey.keyboard.prediction

import android.content.Context
import com.matkey.keyboard.data.MatKeyPrefs

/**
 * Lightweight local word predictor.
 * - Built-in common FA / EN words
 * - Learns user words locally (SharedPreferences)
 * - No network, no cloud
 */
object WordPredictor {

    private val FA_COMMON = listOf(
        "سلام", "خوبی", "ممنون", "لطفا", "بله", "خیر", "باشه", "حتما",
        "امروز", "فردا", "دیروز", "صبح", "ظهر", "شب", "وقت", "ساعت",
        "خانه", "کار", "مدرسه", "دانشگاه", "دوست", "خانواده", "مادر", "پدر",
        "برادر", "خواهر", "عشق", "دوستت", "دارم", "می‌خوام", "می‌رم", "می‌آیم",
        "خوب", "بد", "عالی", "فوق‌العاده", "ممنونم", "خواهش", "متشکرم",
        "کجا", "چی", "کی", "چرا", "چطور", "چگونه", "چند", "کدام",
        "این", "آن", "من", "تو", "او", "ما", "شما", "آنها",
        "است", "هست", "بود", "شد", "می‌شود", "کرد", "کردم", "کردی",
        "برو", "بیا", "بده", "بگیر", "ببین", "بگو", "بخوان", "بنویس",
        "کتاب", "فیلم", "موسیقی", "غذا", "آب", "چای", "قهوه", "نان",
        "ایران", "تهران", "اصفهان", "شیراز", "مشهد", "تبریز", "کرج",
        "پیام", "تماس", "ایمیل", "عکس", "ویدیو", "لینک", "فایل",
        "صبح‌بخیر", "شب‌بخیر", "خداحافظ", "موفق", "باشید", "خوشحال"
    )

    private val EN_COMMON = listOf(
        "the", "be", "to", "of", "and", "a", "in", "that", "have", "I",
        "it", "for", "not", "on", "with", "he", "as", "you", "do", "at",
        "this", "but", "his", "by", "from", "they", "we", "say", "her", "she",
        "or", "an", "will", "my", "one", "all", "would", "there", "their",
        "what", "so", "up", "out", "if", "about", "who", "get", "which", "go",
        "me", "when", "make", "can", "like", "time", "no", "just", "him", "know",
        "take", "people", "into", "year", "your", "good", "some", "could", "them",
        "see", "other", "than", "then", "now", "look", "only", "come", "its", "over",
        "think", "also", "back", "after", "use", "two", "how", "our", "work",
        "first", "well", "way", "even", "new", "want", "because", "any", "these",
        "give", "day", "most", "us", "hello", "thanks", "please", "yes", "no",
        "ok", "okay", "love", "home", "work", "school", "friend", "family",
        "today", "tomorrow", "yesterday", "morning", "night", "time", "hour"
    )

    private fun learned(ctx: Context): MutableMap<String, Int> {
        val raw = MatKeyPrefs.learnedWordsRaw(ctx)
        if (raw.isBlank()) return mutableMapOf()
        return raw.split("|").mapNotNull {
            val p = it.split(":")
            if (p.size == 2) p[0] to (p[1].toIntOrNull() ?: 1) else null
        }.toMap().toMutableMap()
    }

    fun learn(ctx: Context, word: String) {
        if (!MatKeyPrefs.learningEnabled(ctx)) return
        val w = word.trim()
        if (w.length < 2 || w.length > 32) return
        if (!w.any { it.isLetter() }) return
        val map = learned(ctx)
        map[w] = (map[w] ?: 0) + 1
        // Keep top 500
        val sorted = map.entries.sortedByDescending { it.value }.take(500)
        val encoded = sorted.joinToString("|") { "${it.key}:${it.value}" }
        MatKeyPrefs.setLearnedWordsRaw(ctx, encoded)
    }

    fun suggestions(ctx: Context, prefix: String, language: String, limit: Int = 4): List<String> {
        if (prefix.isBlank() || prefix.length < 1) return emptyList()
        val p = prefix.lowercase()
        val pool = mutableListOf<String>()
        pool.addAll(if (language == "fa" || language == "ar") FA_COMMON else EN_COMMON)
        if (language == "en") pool.addAll(EN_COMMON)
        // learned words first
        val learnedWords = learned(ctx).entries
            .sortedByDescending { it.value }
            .map { it.key }
        pool.addAll(0, learnedWords)

        return pool
            .filter { it.startsWith(p, ignoreCase = true) && !it.equals(prefix, ignoreCase = true) }
            .distinctBy { it.lowercase() }
            .take(limit)
    }

    /** Extract last word being typed from surrounding text */
    fun lastWord(before: String): String {
        val trimmed = before.trimEnd()
        if (trimmed.isEmpty()) return ""
        val idx = trimmed.indexOfLast { it.isWhitespace() || it in ".,!?;:()[]{}\"'" }
        return if (idx < 0) trimmed else trimmed.substring(idx + 1)
    }
}
