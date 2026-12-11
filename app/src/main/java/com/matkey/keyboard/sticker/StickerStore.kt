package com.matkey.keyboard.sticker

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object StickerStore {
    private const val DIR = "stickers"
    private const val MAX_BYTES = 12 * 1024 * 1024 // 12 MB

    private fun dir(ctx: Context): File {
        val d = File(ctx.filesDir, DIR)
        if (!d.exists()) d.mkdirs()
        return d
    }

    fun list(ctx: Context): List<File> {
        return dir(ctx).listFiles()?.filter {
            it.isFile && (it.name.endsWith(".png", true) ||
                it.name.endsWith(".webp", true) ||
                it.name.endsWith(".jpg", true) ||
                it.name.endsWith(".jpeg", true))
        }?.sortedByDescending { it.lastModified() } ?: emptyList()
    }

    fun import(ctx: Context, uri: Uri): File {
        val resolver = ctx.contentResolver
        val type = resolver.getType(uri) ?: "image/png"
        val ext = when {
            type.contains("webp") -> "webp"
            type.contains("jpeg") || type.contains("jpg") -> "jpg"
            else -> "png"
        }
        val name = "sticker_${System.currentTimeMillis()}.$ext"
        val outFile = File(dir(ctx), name)

        resolver.openInputStream(uri)?.use { input ->
            val bytes = input.readBytes()
            if (bytes.size > MAX_BYTES) {
                throw IllegalArgumentException("File too large")
            }
            FileOutputStream(outFile).use { it.write(bytes) }
        } ?: throw IllegalStateException("Cannot open stream")

        return outFile
    }

    fun delete(ctx: Context, file: File): Boolean {
        if (file.parentFile?.absolutePath == dir(ctx).absolutePath) {
            return file.delete()
        }
        return false
    }

    fun clearAll(ctx: Context) {
        dir(ctx).listFiles()?.forEach { it.delete() }
    }
}
