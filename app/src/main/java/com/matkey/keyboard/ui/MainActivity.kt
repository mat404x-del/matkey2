package com.matkey.keyboard.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.matkey.keyboard.R
import com.matkey.keyboard.theme.ThemePalette

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0B0B14"))
            setPadding(dp(24), dp(48), dp(24), dp(32))
        }

        // Logo / title
        root.addView(TextView(this).apply {
            text = "MatKey"
            textSize = 36f
            setTextColor(Color.parseColor("#7C5CFF"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(4))
        })
        root.addView(TextView(this).apply {
            text = getString(R.string.app_tagline)
            textSize = 14f
            setTextColor(Color.parseColor("#B9B3D9"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(28))
        })

        // How to enable card
        root.addView(card {
            addView(TextView(this@MainActivity).apply {
                text = "فعال‌سازی"
                textSize = 16f
                setTextColor(Color.parseColor("#F2F0FF"))
                setPadding(0, 0, 0, dp(8))
            })
            addView(TextView(this@MainActivity).apply {
                text = getString(R.string.how_to_enable)
                textSize = 13f
                setTextColor(Color.parseColor("#B9B3D9"))
                setPadding(0, 0, 0, dp(16))
            })
            addView(primaryButton(getString(R.string.enable_keyboard)) {
                startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            })
            addView(space(8))
            addView(secondaryButton(getString(R.string.select_default)) {
                val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showInputMethodPicker()
            })
        })

        root.addView(space(16))

        // Themes preview
        root.addView(card {
            addView(TextView(this@MainActivity).apply {
                text = "تم‌های آماده"
                textSize = 16f
                setTextColor(Color.parseColor("#F2F0FF"))
                setPadding(0, 0, 0, dp(12))
            })
            val row = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            ThemePalette.all.take(6).forEach { theme ->
                val swatch = TextView(this@MainActivity).apply {
                    text = "Aa"
                    textSize = 12f
                    gravity = Gravity.CENTER
                    setTextColor(theme.keyText)
                    background = android.graphics.drawable.GradientDrawable().apply {
                        cornerRadius = dp(10).toFloat()
                        setColor(theme.keyBg)
                        setStroke(dp(2), theme.accent)
                    }
                    setOnClickListener {
                        com.matkey.keyboard.data.MatKeyPrefs.setThemeId(this@MainActivity, theme.id)
                        Toast.makeText(this@MainActivity, theme.nameFa, Toast.LENGTH_SHORT).show()
                    }
                }
                val lp = LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                    setMargins(dp(3), 0, dp(3), 0)
                }
                row.addView(swatch, lp)
            }
            addView(row)
        })

        root.addView(space(16))

        // Quick actions
        root.addView(card {
            addView(secondaryButton(getString(R.string.open_settings)) {
                startActivity(Intent(this@MainActivity, SettingsActivity::class.java))
            })
            addView(space(8))
            addView(secondaryButton("ویرایشگر تم") {
                startActivity(Intent(this@MainActivity, ThemeEditorActivity::class.java))
            })
        })

        root.addView(space(24))
        root.addView(TextView(this).apply {
            text = getString(R.string.privacy_note)
            textSize = 12f
            setTextColor(Color.parseColor("#7A7599"))
            gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = getString(R.string.version)
            textSize = 11f
            setTextColor(Color.parseColor("#5A5577"))
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, 0)
        })

        scroll.addView(root)
        setContentView(scroll)
    }

    private fun card(block: LinearLayout.() -> Unit): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(Color.parseColor("#161625"))
            }
            block()
        }
    }

    private fun primaryButton(text: String, action: () -> Unit): Button {
        return Button(this).apply {
            this.text = text
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = dp(12).toFloat()
                setColor(Color.parseColor("#7C5CFF"))
            }
            setOnClickListener { action() }
        }
    }

    private fun secondaryButton(text: String, action: () -> Unit): Button {
        return Button(this).apply {
            this.text = text
            isAllCaps = false
            setTextColor(Color.parseColor("#C9B8FF"))
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = dp(12).toFloat()
                setColor(Color.parseColor("#2A2348"))
            }
            setOnClickListener { action() }
        }
    }

    private fun space(h: Int) = TextView(this).apply {
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(h)
        )
    }

    private fun dp(v: Int): Int =
        (v * resources.displayMetrics.density).toInt()
}
