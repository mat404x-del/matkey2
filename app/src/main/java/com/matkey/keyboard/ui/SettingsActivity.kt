package com.matkey.keyboard.ui

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.matkey.keyboard.clipboard.MatKeyClipboardPrefs
import com.matkey.keyboard.data.MatKeyPrefs
import com.matkey.keyboard.sticker.StickerStore
import com.matkey.keyboard.theme.ThemePalette

class SettingsActivity : AppCompatActivity() {

    private val pickerCode = 1001
    private val stickerPickerCode = 1002

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0B0B14"))
            setPadding(dp(20), dp(24), dp(20), dp(32))
        }

        root.addView(header("تنظیمات MatKey"))

        // Appearance
        root.addView(section("ظاهر"))
        root.addView(label("تم فعلی: ${ThemePalette.byId(MatKeyPrefs.themeId(this)).nameFa}"))
        root.addView(actionButton("انتخاب تم") {
            startActivity(Intent(this, ThemeEditorActivity::class.java))
        })
        root.addView(space(8))
        root.addView(label("ارتفاع کلیدها: ${MatKeyPrefs.keyHeightDp(this)} dp"))
        root.addView(SeekBar(this).apply {
            max = 28
            progress = MatKeyPrefs.keyHeightDp(this@SettingsActivity) - 36
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                    if (fromUser) MatKeyPrefs.setKeyHeightDp(this@SettingsActivity, p + 36)
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        })
        root.addView(toggle("ردیف اعداد", MatKeyPrefs.showNumberRow(this)) {
            MatKeyPrefs.setShowNumberRow(this, it)
        })
        root.addView(actionButton("انتخاب تصویر پس‌زمینه") { chooseImage() })
        root.addView(actionButton("حذف پس‌زمینه") {
            MatKeyPrefs.setBackgroundUri(this, null)
            Toast.makeText(this, "پس‌زمینه حذف شد", Toast.LENGTH_SHORT).show()
        })

        // Keyboard mode
        root.addView(section("حالت کیبورد"))
        val modes = listOf(
            "standard" to "استاندارد",
            "one_hand_right" to "یک‌دستی راست",
            "one_hand_left" to "یک‌دستی چپ",
            "compact" to "فشرده"
        )
        val currentMode = MatKeyPrefs.keyboardMode(this)
        modes.forEach { (id, name) ->
            root.addView(actionButton(
                if (id == currentMode) "✓ $name" else name
            ) {
                MatKeyPrefs.setKeyboardMode(this, id)
                Toast.makeText(this, "حالت «$name» اعمال شد", Toast.LENGTH_SHORT).show()
                recreate()
            })
        }

        // Typing
        root.addView(section("تایپ"))
        root.addView(toggle("پیشنهاد کلمات", MatKeyPrefs.suggestionsEnabled(this)) {
            MatKeyPrefs.setSuggestionsEnabled(this, it)
        })
        root.addView(toggle("یادگیری الگوی تایپ (محلی)", MatKeyPrefs.learningEnabled(this)) {
            MatKeyPrefs.setLearningEnabled(this, it)
        })
        root.addView(toggle("تایپ با کشیدن (Swipe)", MatKeyPrefs.swipeEnabled(this)) {
            MatKeyPrefs.setSwipeEnabled(this, it)
        })

        // Sound & haptic
        root.addView(section("صدا و لرزش"))
        root.addView(toggle("لرزش کلید", MatKeyPrefs.vibrateEnabled(this)) {
            MatKeyPrefs.setVibrateEnabled(this, it)
        })
        root.addView(toggle("صدای کلید", MatKeyPrefs.soundEnabled(this)) {
            MatKeyPrefs.setSoundEnabled(this, it)
        })

        // Clipboard
        root.addView(section("کلیپ‌بورد"))
        root.addView(toggle("ذخیره تاریخچه کلیپ‌بورد", MatKeyClipboardPrefs.enabled(this)) {
            MatKeyClipboardPrefs.setEnabled(this, it)
        })

        // Stickers
        root.addView(section("استیکر"))
        root.addView(actionButton("افزودن استیکر از گالری") { chooseSticker() })
        root.addView(label("تعداد استیکرهای ذخیره‌شده: ${StickerStore.list(this).size}"))

        // Privacy
        root.addView(section("حریم خصوصی"))
        root.addView(TextView(this).apply {
            text = "هیچ متن تایپ‌شده‌ای به سرور ارسال نمی‌شود.\nمجوز اینترنت در برنامه وجود ندارد.\nهمه داده‌ها فقط روی دستگاه شما ذخیره می‌شوند.\nیادگیری کلمات کاملاً محلی است."
            setTextColor(Color.parseColor("#B9B3D9"))
            textSize = 13f
            setPadding(0, dp(4), 0, dp(8))
        })

        // About
        root.addView(section("درباره"))
        root.addView(TextView(this).apply {
            text = "MatKey نسخه ۱.۲.۰\nکیبورد اندرویدی با تمرکز روی شخصی‌سازی و حریم خصوصی"
            setTextColor(Color.parseColor("#7A7599"))
            textSize = 12f
        })

        scroll.addView(root)
        setContentView(scroll)
    }

    private fun chooseImage() {
        try {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }, pickerCode)
        } catch (_: Exception) {
            Toast.makeText(this, "باز کردن انتخاب‌گر تصویر ممکن نشد", Toast.LENGTH_LONG).show()
        }
    }

    private fun chooseSticker() {
        try {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }, stickerPickerCode)
        } catch (_: Exception) {
            Toast.makeText(this, "باز کردن انتخاب‌گر ممکن نشد", Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Legacy")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK) return
        val uri: Uri = data?.data ?: return
        if (requestCode == stickerPickerCode) {
            try {
                StickerStore.import(this, uri)
                Toast.makeText(this, "استیکر ذخیره شد", Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
                Toast.makeText(this, "فایل تصویری معتبر زیر ۱۲ مگابایت انتخاب کنید", Toast.LENGTH_LONG).show()
            }
            return
        }
        if (requestCode != pickerCode) return
        try {
            val readFlag = data.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION
            if (readFlag != 0) {
                try {
                    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: SecurityException) {}
            }
            MatKeyPrefs.setBackgroundUri(this, uri.toString())
            Toast.makeText(this, "تصویر پس‌زمینه تنظیم شد", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(this, "استفاده از این تصویر ممکن نیست", Toast.LENGTH_LONG).show()
        }
    }

    private fun header(t: String) = TextView(this).apply {
        text = t; textSize = 22f; setTextColor(Color.parseColor("#F2F0FF")); setPadding(0, 0, 0, dp(16))
    }
    private fun section(t: String) = TextView(this).apply {
        text = t; textSize = 15f; setTextColor(Color.parseColor("#7C5CFF")); setPadding(0, dp(20), 0, dp(8))
    }
    private fun label(t: String) = TextView(this).apply {
        text = t; textSize = 13f; setTextColor(Color.parseColor("#B9B3D9")); setPadding(0, dp(4), 0, dp(4))
    }
    private fun actionButton(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text; isAllCaps = false; setTextColor(Color.parseColor("#C9B8FF"))
        background = android.graphics.drawable.GradientDrawable().apply {
            cornerRadius = dp(10).toFloat(); setColor(Color.parseColor("#2A2348"))
        }
        setOnClickListener { action() }
    }
    private fun toggle(text: String, initial: Boolean, save: (Boolean) -> Unit) = Switch(this).apply {
        this.text = text; setTextColor(Color.WHITE); isChecked = initial
        setOnCheckedChangeListener { _, checked -> save(checked) }
        setPadding(0, dp(6), 0, dp(6))
    }
    private fun space(h: Int) = TextView(this).apply {
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(h))
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
