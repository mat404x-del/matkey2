package com.matkey.keyboard.core

import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputContentInfo
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.matkey.keyboard.clipboard.ClipboardStore
import com.matkey.keyboard.clipboard.MatKeyClipboardPrefs
import com.matkey.keyboard.data.MatKeyPrefs
import com.matkey.keyboard.emoji.EmojiCatalog
import com.matkey.keyboard.gesture.SwipeTracker
import com.matkey.keyboard.prediction.WordPredictor
import com.matkey.keyboard.sticker.StickerProvider
import com.matkey.keyboard.sticker.StickerStore
import com.matkey.keyboard.theme.MatTheme
import com.matkey.keyboard.theme.ThemePalette

class MatKeyService : InputMethodService() {

    private var language = "fa"
    private var symbolsMode = false
    private var emojiMode = false
    private var stickerMode = false
    private var clipboardMode = false
    private var shiftOn = false
    private var emojiCategory = "چهره"
    private var emojiQuery = ""

    private lateinit var outer: FrameLayout
    private lateinit var root: LinearLayout
    private lateinit var theme: MatTheme
    private var keyHeightPx = 0
    private var suggestionBar: LinearLayout? = null
    private val swipeTracker = SwipeTracker()

    override fun onCreateInputView(): View {
        language = MatKeyPrefs.language(this)
        theme = ThemePalette.byId(MatKeyPrefs.themeId(this))
        keyHeightPx = dp(MatKeyPrefs.keyHeightDp(this))
        outer = FrameLayout(this)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(theme.background)
            setPadding(dp(4), dp(6), dp(4), dp(6))
        }
        outer.addView(root, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM
        ))
        applyBackgroundImage()
        applyKeyboardMode()
        rebuild()
        return outer
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        val newTheme = ThemePalette.byId(MatKeyPrefs.themeId(this))
        val newH = dp(MatKeyPrefs.keyHeightDp(this))
        if (newTheme.id != theme.id || newH != keyHeightPx) {
            theme = newTheme
            keyHeightPx = newH
            applyBackgroundImage()
            applyKeyboardMode()
            rebuild()
        }
        captureSystemClipboard()
        updateSuggestions()
    }

    override fun onUpdateSelection(
        oldSelStart: Int, oldSelEnd: Int,
        newSelStart: Int, newSelEnd: Int,
        candidatesStart: Int, candidatesEnd: Int
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        updateSuggestions()
    }

    private fun applyKeyboardMode() {
        val mode = MatKeyPrefs.keyboardMode(this)
        val screenW = resources.displayMetrics.widthPixels
        val lp = (root.layoutParams as? FrameLayout.LayoutParams)
            ?: FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT)
        when (mode) {
            "one_hand_right" -> {
                lp.width = (screenW * 0.72f).toInt()
                lp.gravity = Gravity.BOTTOM or Gravity.END
            }
            "one_hand_left" -> {
                lp.width = (screenW * 0.72f).toInt()
                lp.gravity = Gravity.BOTTOM or Gravity.START
            }
            "compact" -> {
                lp.width = FrameLayout.LayoutParams.MATCH_PARENT
                lp.gravity = Gravity.BOTTOM
                keyHeightPx = dp((MatKeyPrefs.keyHeightDp(this) * 0.85f).toInt().coerceAtLeast(36))
            }
            else -> {
                lp.width = FrameLayout.LayoutParams.MATCH_PARENT
                lp.gravity = Gravity.BOTTOM
            }
        }
        root.layoutParams = lp
    }

    private fun rebuild() {
        if (!::root.isInitialized) return
        root.removeAllViews()
        when {
            clipboardMode -> showClipboardPanel()
            emojiMode -> showEmojiPanel()
            stickerMode -> showStickerPanel()
            symbolsMode -> showSymbols()
            else -> showLetters()
        }
    }

    private fun addSuggestionBar() {
        if (!MatKeyPrefs.suggestionsEnabled(this)) return
        suggestionBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(4), dp(4), dp(4))
            setBackgroundColor(adjustAlpha(theme.keySpecialBg, 0xCC))
        }
        root.addView(suggestionBar, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(40)
        ).apply { bottomMargin = dp(2) })
        updateSuggestions()
    }

    private fun updateSuggestions() {
        val bar = suggestionBar ?: return
        bar.removeAllViews()
        val ic = currentInputConnection ?: return
        val before = try { ic.getTextBeforeCursor(40, 0)?.toString() ?: "" } catch (_: Exception) { "" }
        val word = WordPredictor.lastWord(before)
        val suggestions = WordPredictor.suggestions(this, word, language, 4)
        if (suggestions.isEmpty()) {
            addMiniTool(bar, "📋") {
                clipboardMode = true; emojiMode = false; stickerMode = false; rebuild()
            }
            return
        }
        suggestions.forEach { s ->
            val chip = TextView(this).apply {
                text = s
                textSize = 13f
                gravity = Gravity.CENTER
                setTextColor(theme.keyText)
                setPadding(dp(12), dp(6), dp(12), dp(6))
                background = keyDrawable(theme.keyBg, theme.border)
                setOnClickListener {
                    val len = word.length
                    if (len > 0) ic.deleteSurroundingText(len, 0)
                    ic.commitText("$s ", 1)
                    WordPredictor.learn(this@MatKeyService, s)
                    feedback()
                    updateSuggestions()
                }
            }
            bar.addView(chip, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.MATCH_PARENT
            ).apply { setMargins(dp(3), 0, dp(3), 0) })
        }
    }

    private fun addMiniTool(parent: LinearLayout, label: String, action: () -> Unit) {
        parent.addView(TextView(this).apply {
            text = label
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(dp(14), dp(4), dp(14), dp(4))
            setOnClickListener { action() }
        })
    }

    private fun showLetters() {
        addSuggestionBar()
        if (MatKeyPrefs.showNumberRow(this)) {
            addRow(listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"))
        }
        val rows = when (language) {
            "fa" -> listOf(
                listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح"),
                listOf("ش", "س", "ی", "ب", "ل", "ا", "ت", "ن", "م", "ک"),
                listOf("ظ", "ط", "ز", "ر", "ذ", "د", "پ", "و", "چ", "ج")
            )
            "ar" -> listOf(
                listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح"),
                listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك"),
                listOf("ظ", "ط", "ز", "ر", "ذ", "د", "ء", "و", "ة", "ج")
            )
            "tr" -> listOf(
                listOf("q", "w", "e", "r", "t", "y", "u", "ı", "o", "p", "ğ", "ü"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", "ş", "i"),
                listOf("z", "x", "c", "v", "b", "n", "m", "ö", "ç")
            )
            "de" -> listOf(
                listOf("q", "w", "e", "r", "t", "z", "u", "i", "o", "p", "ü"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l", "ö", "ä"),
                listOf("y", "x", "c", "v", "b", "n", "m", "ß")
            )
            "fr" -> listOf(
                listOf("a", "z", "e", "r", "t", "y", "u", "i", "o", "p"),
                listOf("q", "s", "d", "f", "g", "h", "j", "k", "l", "m"),
                listOf("w", "x", "c", "v", "b", "n", "é", "è", "à", "ç")
            )
            else -> listOf(
                listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
                listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
                listOf("z", "x", "c", "v", "b", "n", "m")
            )
        }
        rows.forEachIndexed { index, keys ->
            if (index == rows.lastIndex && language in listOf("en", "tr", "de", "fr")) {
                val row = LinearLayout(this).apply { gravity = Gravity.CENTER }
                addSpecial(row, "⇧", 1.2f) { shiftOn = !shiftOn; rebuild() }
                keys.forEach { k ->
                    val label = if (shiftOn) k.uppercase() else k
                    addKey(row, label, 1f) { commitLetter(if (shiftOn) k.uppercase() else k) }
                }
                addSpecial(row, "⌫", 1.2f) { delete() }
                root.addView(row)
            } else {
                addRow(keys)
            }
        }
        val bottom = LinearLayout(this).apply { gravity = Gravity.CENTER }
        addSpecial(bottom, "?123", 1.2f) {
            symbolsMode = true; emojiMode = false; stickerMode = false; clipboardMode = false; rebuild()
        }
        addSpecial(bottom, if (language == "fa" || language == "ar") "،" else ",", 0.85f) {
            commit(if (language == "fa" || language == "ar") "،" else ",")
        }
        addSpecial(bottom, "🌐", 1.0f) { cycleLanguage() }
        addSpecial(bottom, "space", 3.0f) { commitSpace() }
        addSpecial(bottom, ".", 0.85f) { commit(".") }
        addSpecial(bottom, "😀", 1.0f) {
            emojiMode = true; stickerMode = false; symbolsMode = false; clipboardMode = false; rebuild()
        }
        addSpecial(bottom, "📋", 1.0f) {
            clipboardMode = true; emojiMode = false; stickerMode = false; symbolsMode = false; rebuild()
        }
        addSpecial(bottom, "↵", 1.2f) { enterAction() }
        root.addView(bottom)
    }

    private fun showSymbols() {
        listOf(
            listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
            listOf("@", "#", "$", "%", "&", "-", "+", "(", ")"),
            listOf("*", "\"", "'", ":", ";", "!", "?", "/", "\\"),
            listOf("=", "_", "<", ">", "[", "]", "{", "}", "|")
        ).forEach { addRow(it) }
        val bottom = LinearLayout(this).apply { gravity = Gravity.CENTER }
        addSpecial(bottom, "ABC", 1.5f) { symbolsMode = false; rebuild() }
        addSpecial(bottom, "space", 4f) { commitSpace() }
        addSpecial(bottom, "⌫", 1.2f) { delete() }
        addSpecial(bottom, "↵", 1.3f) { enterAction() }
        root.addView(bottom)
    }

    private fun showClipboardPanel() {
        root.addView(TextView(this).apply {
            text = "کلیپ‌بورد"
            setTextColor(theme.keyText)
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(0, dp(6), 0, dp(6))
        })
        val items = ClipboardStore.list(this)
        if (items.isEmpty()) {
            root.addView(TextView(this).apply {
                text = "تاریخچه خالی است.\nمتن‌هایی که کپی می‌کنید اینجا ظاهر می‌شوند."
                setTextColor(theme.keySpecialText)
                textSize = 13f
                gravity = Gravity.CENTER
                setPadding(dp(16), dp(24), dp(16), dp(24))
            })
        } else {
            val scroll = ScrollView(this)
            val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            items.take(40).forEach { item ->
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(8), dp(8), dp(8), dp(8))
                    background = keyDrawable(theme.keyBg, theme.border)
                    setOnClickListener {
                        currentInputConnection?.commitText(item.text, 1)
                        feedback()
                    }
                }
                val pin = if (item.pinned) "📌 " else ""
                val preview = item.text.replace("\n", " ").take(60)
                row.addView(TextView(this).apply {
                    text = "$pin$preview"
                    setTextColor(theme.keyText)
                    textSize = 13f
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                })
                row.addView(TextView(this).apply {
                    text = "📌"
                    textSize = 16f
                    setPadding(dp(8), 0, dp(4), 0)
                    setOnClickListener {
                        ClipboardStore.togglePin(this@MatKeyService, item.id)
                        rebuild()
                    }
                })
                row.addView(TextView(this).apply {
                    text = "🗑"
                    textSize = 16f
                    setPadding(dp(4), 0, dp(4), 0)
                    setOnClickListener {
                        ClipboardStore.delete(this@MatKeyService, item.id)
                        rebuild()
                    }
                })
                list.addView(row, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(4) })
            }
            scroll.addView(list)
            root.addView(scroll, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ))
        }
        val tools = LinearLayout(this).apply { gravity = Gravity.CENTER }
        addTool(tools, "🧹") { ClipboardStore.clear(this); rebuild() }
        addTool(tools, "⌨") { clipboardMode = false; rebuild() }
        root.addView(tools)
    }

    private fun captureSystemClipboard() {
        if (!MatKeyClipboardPrefs.enabled(this)) return
        try {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
            val clip = cm.primaryClip ?: return
            if (clip.itemCount > 0) {
                val text = clip.getItemAt(0).coerceToText(this)?.toString()
                if (!text.isNullOrBlank()) ClipboardStore.add(this, text)
            }
        } catch (_: Exception) {}
    }

    private fun showEmojiPanel() {
        val search = EditText(this).apply {
            hint = "جست‌وجوی ایموجی…"
            setSingleLine(true)
            textSize = 14f
            setTextColor(theme.keyText)
            setHintTextColor(theme.keySpecialText)
            setBackgroundColor(theme.keyBg)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setText(emojiQuery)
            addTextChangedListener(SimpleTextWatcher { s -> emojiQuery = s; renderEmojiGrid() })
        }
        root.addView(search, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(42)
        ).apply { bottomMargin = dp(4) })
        val hsv = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val cats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        listOf("چهره", "اشاره", "انسان", "حیوان", "غذا", "فعالیت", "سفر", "اشیا", "نماد", "پرچم", "اخیر", "علاقه‌مندی‌ها")
            .forEach { cat ->
                cats.addView(makeChip(cat, emojiCategory == cat) {
                    emojiCategory = cat; emojiQuery = ""; search.setText(""); rebuild()
                })
            }
        hsv.addView(cats)
        root.addView(hsv, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(40)
        ).apply { bottomMargin = dp(4) })
        val gridHolder = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            tag = "emoji-grid"
        }
        root.addView(gridHolder, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        renderEmojiGrid()
        val tools = LinearLayout(this).apply { gravity = Gravity.CENTER }
        addTool(tools, "🖼") { stickerMode = true; emojiMode = false; rebuild() }
        addTool(tools, "⌨") { emojiMode = false; emojiQuery = ""; rebuild() }
        root.addView(tools)
    }

    private fun renderEmojiGrid() {
        val holder = root.findViewWithTag<LinearLayout>("emoji-grid") ?: return
        holder.removeAllViews()
        val items = when {
            emojiQuery.isNotBlank() -> EmojiCatalog.search(emojiQuery)
            emojiCategory == "اخیر" -> {
                val recent = MatKeyPrefs.recentEmojis(this)
                EmojiCatalog.all().filter { it.glyph in recent }.sortedBy { recent.indexOf(it.glyph) }
            }
            emojiCategory == "علاقه‌مندی‌ها" -> {
                val fav = MatKeyPrefs.favoriteEmojis(this)
                EmojiCatalog.all().filter { it.glyph in fav }
            }
            else -> EmojiCatalog.byCategory(emojiCategory)
        }
        val scroll = ScrollView(this)
        val grid = GridLayout(this).apply { columnCount = 8 }
        items.take(240).forEach { item ->
            val tv = TextView(this).apply {
                text = item.glyph
                textSize = 22f
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(8), dp(4), dp(8))
                setOnClickListener {
                    commit(item.glyph)
                    MatKeyPrefs.addRecentEmoji(this@MatKeyService, item.glyph)
                    feedback()
                }
                setOnLongClickListener {
                    MatKeyPrefs.toggleFavoriteEmoji(this@MatKeyService, item.glyph)
                    Toast.makeText(
                        this@MatKeyService,
                        if (item.glyph in MatKeyPrefs.favoriteEmojis(this@MatKeyService))
                            "به علاقه‌مندی‌ها اضافه شد" else "از علاقه‌مندی‌ها حذف شد",
                        Toast.LENGTH_SHORT
                    ).show()
                    true
                }
            }
            grid.addView(tv, GridLayout.LayoutParams().apply {
                width = 0
                height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            })
        }
        scroll.addView(grid)
        holder.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT
        ))
    }

    private fun showStickerPanel() {
        root.addView(TextView(this).apply {
            text = "استیکرهای شخصی"
            setTextColor(theme.keyText)
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(0, dp(6), 0, dp(6))
        })
        val files = StickerStore.list(this)
        if (files.isEmpty()) {
            root.addView(TextView(this).apply {
                text = "هنوز استیکری ندارید.\nاز تنظیمات برنامه استیکر اضافه کنید."
                setTextColor(theme.keySpecialText)
                textSize = 13f
                gravity = Gravity.CENTER
                setPadding(dp(16), dp(24), dp(16), dp(24))
            })
        } else {
            val scroll = ScrollView(this)
            val grid = GridLayout(this).apply { columnCount = 4 }
            files.forEach { file ->
                val btn = TextView(this).apply {
                    text = "🖼"
                    textSize = 28f
                    gravity = Gravity.CENTER
                    background = keyDrawable(theme.keyBg, theme.border)
                    setOnClickListener { sendSticker(file.name) }
                    setOnLongClickListener {
                        StickerStore.delete(this@MatKeyService, file); rebuild(); true
                    }
                }
                grid.addView(btn, GridLayout.LayoutParams().apply {
                    width = 0
                    height = dp(72)
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(dp(3), dp(3), dp(3), dp(3))
                })
            }
            scroll.addView(grid)
            root.addView(scroll, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ))
        }
        val tools = LinearLayout(this).apply { gravity = Gravity.CENTER }
        addTool(tools, "😀") { stickerMode = false; emojiMode = true; rebuild() }
        addTool(tools, "⌨") { stickerMode = false; emojiMode = false; rebuild() }
        root.addView(tools)
    }

    private fun sendSticker(fileName: String) {
        val ic = currentInputConnection ?: return
        val uri = StickerProvider.contentUri(packageName, fileName)
        val mime = when {
            fileName.endsWith(".png", true) -> "image/png"
            fileName.endsWith(".webp", true) -> "image/webp"
            else -> "image/jpeg"
        }
        val desc = ClipDescription(fileName, arrayOf(mime))
        val content = InputContentInfo(uri, desc)
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1)
            InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION else 0
        val ok = try { ic.commitContent(content, flags, null) } catch (_: Exception) { false }
        Toast.makeText(this, if (ok) "استیکر ارسال شد" else "این برنامه از دریافت تصویر پشتیبانی نمی‌کند", Toast.LENGTH_SHORT).show()
    }

    private fun addRow(keys: List<String>) {
        val row = LinearLayout(this).apply { gravity = Gravity.CENTER }
        keys.forEach { k -> addKey(row, k, 1f) { commitLetter(k) } }
        root.addView(row)
    }

    private fun addKey(parent: LinearLayout, label: String, weight: Float, action: () -> Unit) {
        val btn = TextView(this).apply {
            text = label
            textSize = if (label.length > 1) 13f else 17f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(theme.keyText)
            background = keyDrawable(theme.keyBg, theme.border)
            tag = label
            if (MatKeyPrefs.swipeEnabled(this@MatKeyService) && label.length == 1) {
                setOnTouchListener { v, e ->
                    val keyLabel = v.tag as? String
                    when (e.action) {
                        MotionEvent.ACTION_DOWN -> {
                            v.background = keyDrawable(theme.accent, theme.highlight)
                            swipeTracker.onDown(e.rawX, e.rawY, keyLabel)
                        }
                        MotionEvent.ACTION_MOVE -> swipeTracker.onMove(e.rawX, e.rawY, keyLabel)
                        MotionEvent.ACTION_UP -> {
                            v.background = keyDrawable(theme.keyBg, theme.border)
                            val swipeWord = swipeTracker.onUp()
                            if (swipeWord != null) {
                                commit(swipeWord)
                                WordPredictor.learn(this@MatKeyService, swipeWord)
                                feedback()
                            } else {
                                action(); feedback()
                            }
                        }
                        MotionEvent.ACTION_CANCEL -> {
                            v.background = keyDrawable(theme.keyBg, theme.border)
                            swipeTracker.cancel()
                        }
                    }
                    true
                }
            } else {
                setOnClickListener { action(); feedback() }
                setOnTouchListener { v, e ->
                    when (e.action) {
                        MotionEvent.ACTION_DOWN -> v.background = keyDrawable(theme.accent, theme.highlight)
                        MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                            v.background = keyDrawable(theme.keyBg, theme.border)
                    }
                    false
                }
            }
        }
        parent.addView(btn, LinearLayout.LayoutParams(0, keyHeightPx, weight).apply {
            setMargins(dp(2), dp(2), dp(2), dp(2))
        })
    }

    private fun addSpecial(parent: LinearLayout, label: String, weight: Float, action: () -> Unit) {
        val btn = TextView(this).apply {
            text = label
            textSize = if (label == "space") 13f else 15f
            gravity = Gravity.CENTER
            setTextColor(theme.keySpecialText)
            background = keyDrawable(theme.keySpecialBg, theme.border)
            setOnClickListener { action(); feedback() }
            setOnTouchListener { v, e ->
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> v.background = keyDrawable(theme.accent, theme.highlight)
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                        v.background = keyDrawable(theme.keySpecialBg, theme.border)
                }
                false
            }
        }
        parent.addView(btn, LinearLayout.LayoutParams(0, keyHeightPx, weight).apply {
            setMargins(dp(2), dp(2), dp(2), dp(2))
        })
    }

    private fun addTool(parent: LinearLayout, label: String, action: () -> Unit) {
        parent.addView(TextView(this).apply {
            text = label
            textSize = 20f
            gravity = Gravity.CENTER
            setTextColor(theme.keyText)
            setPadding(dp(16), dp(8), dp(16), dp(8))
            setOnClickListener { action() }
        })
    }

    private fun makeChip(label: String, selected: Boolean, action: () -> Unit): TextView {
        return TextView(this).apply {
            text = label
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(6), dp(12), dp(6))
            setTextColor(if (selected) Color.WHITE else theme.keySpecialText)
            background = keyDrawable(if (selected) theme.accent else theme.keySpecialBg, theme.border)
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(dp(3), 0, dp(3), 0) }
        }
    }

    private fun keyDrawable(bg: Int, border: Int) = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(10).toFloat()
        setColor(bg)
        setStroke(dp(1), border)
    }

    private fun commit(text: String) {
        currentInputConnection?.commitText(text, 1)
        updateSuggestions()
    }

    private fun commitLetter(text: String) {
        commit(text)
        if (shiftOn && text.length == 1 && text[0].isLetter()) {
            shiftOn = false
            if (!symbolsMode && !emojiMode && !stickerMode && !clipboardMode) rebuild()
        }
    }

    private fun commitSpace() {
        val ic = currentInputConnection
        if (ic != null) {
            val before = try { ic.getTextBeforeCursor(32, 0)?.toString() ?: "" } catch (_: Exception) { "" }
            val w = WordPredictor.lastWord(before)
            if (w.isNotBlank()) WordPredictor.learn(this, w)
        }
        commit(" ")
    }

    private fun delete() {
        currentInputConnection?.deleteSurroundingText(1, 0)
        updateSuggestions()
    }

    private fun enterAction() {
        val ic = currentInputConnection ?: return
        val before = try { ic.getTextBeforeCursor(32, 0)?.toString() ?: "" } catch (_: Exception) { "" }
        val w = WordPredictor.lastWord(before)
        if (w.isNotBlank()) WordPredictor.learn(this, w)
        val ei = currentInputEditorInfo
        if (ei != null && (ei.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0) {
            val action = ei.imeOptions and EditorInfo.IME_MASK_ACTION
            if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
                ic.performEditorAction(action)
                return
            }
        }
        ic.commitText("\n", 1)
    }

    private fun cycleLanguage() {
        val langs = listOf("fa", "en", "ar", "tr", "de", "fr")
        val idx = langs.indexOf(language).let { if (it < 0) 0 else it }
        language = langs[(idx + 1) % langs.size]
        MatKeyPrefs.setLanguage(this, language)
        shiftOn = false
        symbolsMode = false
        rebuild()
        Toast.makeText(this, languageLabel(language), Toast.LENGTH_SHORT).show()
    }

    private fun languageLabel(code: String) = when (code) {
        "fa" -> "فارسی"; "en" -> "English"; "ar" -> "العربية"
        "tr" -> "Türkçe"; "de" -> "Deutsch"; "fr" -> "Français"
        else -> code
    }

    private fun feedback() {
        if (MatKeyPrefs.vibrateEnabled(this)) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    getSystemService(VibratorManager::class.java)
                        ?.defaultVibrator
                        ?.vibrate(VibrationEffect.createOneShot(18, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    val v = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        v?.vibrate(VibrationEffect.createOneShot(18, VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        @Suppress("DEPRECATION")
                        v?.vibrate(18)
                    }
                }
            } catch (_: Exception) {}
        }
    }

    private fun applyBackgroundImage() {
        val uriStr = MatKeyPrefs.backgroundUri(this) ?: run {
            if (::root.isInitialized) root.setBackgroundColor(theme.background)
            return
        }
        try {
            contentResolver.openInputStream(Uri.parse(uriStr))?.use { stream ->
                val opts = BitmapFactory.Options().apply {
                    inSampleSize = 4
                    inPreferredConfig = android.graphics.Bitmap.Config.RGB_565
                }
                val bmp = BitmapFactory.decodeStream(stream, null, opts)
                if (bmp != null) root.background = android.graphics.drawable.BitmapDrawable(resources, bmp)
            }
        } catch (_: Exception) {
            root.setBackgroundColor(theme.background)
        }
    }

    private fun adjustAlpha(color: Int, alpha: Int): Int = (color and 0x00FFFFFF) or (alpha shl 24)
    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private class SimpleTextWatcher(val onChange: (String) -> Unit) : android.text.TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            onChange(s?.toString().orEmpty())
        }
        override fun afterTextChanged(s: android.text.Editable?) {}
    }
}
