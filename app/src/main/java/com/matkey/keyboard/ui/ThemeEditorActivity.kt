package com.matkey.keyboard.ui

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.matkey.keyboard.data.MatKeyPrefs
import com.matkey.keyboard.theme.ThemePalette

class ThemeEditorActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0B0B14"))
            setPadding(dp(16), dp(24), dp(16), dp(32))
        }

        root.addView(TextView(this).apply {
            text = "انتخاب تم"
            textSize = 22f
            setTextColor(Color.parseColor("#F2F0FF"))
            setPadding(0, 0, 0, dp(16))
        })

        val current = MatKeyPrefs.themeId(this)

        ThemePalette.all.forEach { theme ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(14), dp(12), dp(14), dp(12))
                background = android.graphics.drawable.GradientDrawable().apply {
                    cornerRadius = dp(14).toFloat()
                    setColor(theme.keyBg)
                    setStroke(
                        if (theme.id == current) dp(3) else dp(1),
                        if (theme.id == current) theme.accent else theme.border
                    )
                }
                setOnClickListener {
                    MatKeyPrefs.setThemeId(this@ThemeEditorActivity, theme.id)
                    Toast.makeText(this@ThemeEditorActivity, "تم «${theme.nameFa}» اعمال شد", Toast.LENGTH_SHORT).show()
                    recreate()
                }
            }

            // Preview keys
            val preview = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            listOf("آ", "B", "۱").forEach { label ->
                val key = TextView(this).apply {
                    text = label
                    textSize = 14f
                    gravity = Gravity.CENTER
                    setTextColor(theme.keyText)
                    background = android.graphics.drawable.GradientDrawable().apply {
                        cornerRadius = dp(8).toFloat()
                        setColor(theme.keySpecialBg)
                    }
                    setPadding(dp(10), dp(8), dp(10), dp(8))
                }
                val lp = LinearLayout.LayoutParams(dp(40), dp(36)).apply {
                    setMargins(dp(2), 0, dp(2), 0)
                }
                preview.addView(key, lp)
            }
            card.addView(preview)

            card.addView(TextView(this).apply {
                text = "  ${theme.nameFa}"
                textSize = 15f
                setTextColor(theme.keyText)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })

            if (theme.id == current) {
                card.addView(TextView(this).apply {
                    text = "✓"
                    textSize = 18f
                    setTextColor(theme.accent)
                })
            }

            root.addView(card, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) })
        }

        scroll.addView(root)
        setContentView(scroll)
    }

    private fun dp(v: Int): Int =
        (v * resources.displayMetrics.density).toInt()
}
