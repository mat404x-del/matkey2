package com.matkey.keyboard

import com.matkey.keyboard.emoji.EmojiCatalog
import org.junit.Assert.assertTrue
import org.junit.Test

class EmojiCatalogTest {
    @Test
    fun catalogIsNotEmpty() {
        assertTrue(EmojiCatalog.all().isNotEmpty())
    }

    @Test
    fun searchFindsHeart() {
        val results = EmojiCatalog.search("قلب")
        assertTrue(results.any { it.glyph.contains("❤") || it.keywords.any { k -> k.contains("قلب") } })
    }

    @Test
    fun categoriesExist() {
        assertTrue(EmojiCatalog.categories.isNotEmpty())
        val faces = EmojiCatalog.byCategory("چهره")
        assertTrue(faces.isNotEmpty())
    }
}
