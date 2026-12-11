package com.matkey.keyboard.theme

import android.graphics.Color

data class MatTheme(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val background: Int,
    val keyBg: Int,
    val keySpecialBg: Int,
    val keyText: Int,
    val keySpecialText: Int,
    val accent: Int,
    val highlight: Int,
    val border: Int,
    val isDark: Boolean = true
)

object ThemePalette {

    val all: List<MatTheme> = listOf(
        MatTheme(
            id = "neon_purple",
            nameFa = "نئون بنفش",
            nameEn = "Neon Purple",
            background = Color.parseColor("#0B0B14"),
            keyBg = Color.parseColor("#1E1E32"),
            keySpecialBg = Color.parseColor("#2A2348"),
            keyText = Color.parseColor("#F2F0FF"),
            keySpecialText = Color.parseColor("#C9B8FF"),
            accent = Color.parseColor("#7C5CFF"),
            highlight = Color.parseColor("#00E5C8"),
            border = Color.parseColor("#3D2E6B")
        ),
        MatTheme(
            id = "glass_dark",
            nameFa = "شیشه‌ای تیره",
            nameEn = "Glass Dark",
            background = Color.parseColor("#0F1419"),
            keyBg = Color.parseColor("#1A2332"),
            keySpecialBg = Color.parseColor("#243044"),
            keyText = Color.parseColor("#E8F0FF"),
            keySpecialText = Color.parseColor("#8EC5FF"),
            accent = Color.parseColor("#3D8BFF"),
            highlight = Color.parseColor("#00D4FF"),
            border = Color.parseColor("#2A3A55")
        ),
        MatTheme(
            id = "midnight_blue",
            nameFa = "آبی نیمه‌شب",
            nameEn = "Midnight Blue",
            background = Color.parseColor("#060B18"),
            keyBg = Color.parseColor("#101A2E"),
            keySpecialBg = Color.parseColor("#182640"),
            keyText = Color.parseColor("#DCE8FF"),
            keySpecialText = Color.parseColor("#7EB6FF"),
            accent = Color.parseColor("#3B82F6"),
            highlight = Color.parseColor("#22D3EE"),
            border = Color.parseColor("#1E3A5F")
        ),
        MatTheme(
            id = "emerald",
            nameFa = "زمردی",
            nameEn = "Emerald",
            background = Color.parseColor("#07140F"),
            keyBg = Color.parseColor("#0F241C"),
            keySpecialBg = Color.parseColor("#163528"),
            keyText = Color.parseColor("#E6FFF4"),
            keySpecialText = Color.parseColor("#6EE7B7"),
            accent = Color.parseColor("#10B981"),
            highlight = Color.parseColor("#34D399"),
            border = Color.parseColor("#1A3D2E")
        ),
        MatTheme(
            id = "sunset",
            nameFa = "غروب",
            nameEn = "Sunset",
            background = Color.parseColor("#140C0A"),
            keyBg = Color.parseColor("#2A1814"),
            keySpecialBg = Color.parseColor("#3D221C"),
            keyText = Color.parseColor("#FFF0E8"),
            keySpecialText = Color.parseColor("#FFB088"),
            accent = Color.parseColor("#FF6B35"),
            highlight = Color.parseColor("#FFB347"),
            border = Color.parseColor("#4A2C22")
        ),
        MatTheme(
            id = "rose_gold",
            nameFa = "رزگلد",
            nameEn = "Rose Gold",
            background = Color.parseColor("#140F12"),
            keyBg = Color.parseColor("#2A1F24"),
            keySpecialBg = Color.parseColor("#3D2C33"),
            keyText = Color.parseColor("#FFF0F5"),
            keySpecialText = Color.parseColor("#F9A8D4"),
            accent = Color.parseColor("#EC4899"),
            highlight = Color.parseColor("#F472B6"),
            border = Color.parseColor("#4A3340")
        ),
        MatTheme(
            id = "cyber",
            nameFa = "سایبر",
            nameEn = "Cyber",
            background = Color.parseColor("#050508"),
            keyBg = Color.parseColor("#12121A"),
            keySpecialBg = Color.parseColor("#1C1C2A"),
            keyText = Color.parseColor("#E0FFFC"),
            keySpecialText = Color.parseColor("#00FFD5"),
            accent = Color.parseColor("#00FFD5"),
            highlight = Color.parseColor("#FF00E5"),
            border = Color.parseColor("#00A88A")
        ),
        MatTheme(
            id = "light_clean",
            nameFa = "روشن تمیز",
            nameEn = "Light Clean",
            background = Color.parseColor("#F4F5F8"),
            keyBg = Color.parseColor("#FFFFFF"),
            keySpecialBg = Color.parseColor("#E8EAF0"),
            keyText = Color.parseColor("#1A1A2E"),
            keySpecialText = Color.parseColor("#4A4A6A"),
            accent = Color.parseColor("#5B5FC7"),
            highlight = Color.parseColor("#00B4A0"),
            border = Color.parseColor("#D0D4E0"),
            isDark = false
        ),
        MatTheme(
            id = "amoled",
            nameFa = "آمولد سیاه",
            nameEn = "AMOLED Black",
            background = Color.parseColor("#000000"),
            keyBg = Color.parseColor("#121212"),
            keySpecialBg = Color.parseColor("#1E1E1E"),
            keyText = Color.parseColor("#FFFFFF"),
            keySpecialText = Color.parseColor("#AAAAAA"),
            accent = Color.parseColor("#BB86FC"),
            highlight = Color.parseColor("#03DAC6"),
            border = Color.parseColor("#2C2C2C")
        ),
        MatTheme(
            id = "ocean",
            nameFa = "اقیانوس",
            nameEn = "Ocean",
            background = Color.parseColor("#04121A"),
            keyBg = Color.parseColor("#0C2230"),
            keySpecialBg = Color.parseColor("#143040"),
            keyText = Color.parseColor("#E0F7FF"),
            keySpecialText = Color.parseColor("#7DD3FC"),
            accent = Color.parseColor("#0EA5E9"),
            highlight = Color.parseColor("#38BDF8"),
            border = Color.parseColor("#1A3A4A")
        ),
        MatTheme(
            id = "lavender",
            nameFa = "اسطوخودوس",
            nameEn = "Lavender",
            background = Color.parseColor("#100F18"),
            keyBg = Color.parseColor("#1E1C2E"),
            keySpecialBg = Color.parseColor("#2C2844"),
            keyText = Color.parseColor("#F0E8FF"),
            keySpecialText = Color.parseColor("#C4B5FD"),
            accent = Color.parseColor("#8B5CF6"),
            highlight = Color.parseColor("#A78BFA"),
            border = Color.parseColor("#3B3460")
        ),
        MatTheme(
            id = "forest",
            nameFa = "جنگل",
            nameEn = "Forest",
            background = Color.parseColor("#0A120C"),
            keyBg = Color.parseColor("#142018"),
            keySpecialBg = Color.parseColor("#1E3024"),
            keyText = Color.parseColor("#E8F5E9"),
            keySpecialText = Color.parseColor("#86EFAC"),
            accent = Color.parseColor("#22C55E"),
            highlight = Color.parseColor("#4ADE80"),
            border = Color.parseColor("#244030")
        ),
        MatTheme(
            id = "crimson",
            nameFa = "زرشکی",
            nameEn = "Crimson",
            background = Color.parseColor("#12080A"),
            keyBg = Color.parseColor("#241014"),
            keySpecialBg = Color.parseColor("#361820"),
            keyText = Color.parseColor("#FFE8EC"),
            keySpecialText = Color.parseColor("#FCA5A5"),
            accent = Color.parseColor("#EF4444"),
            highlight = Color.parseColor("#F87171"),
            border = Color.parseColor("#4A2028")
        ),
        MatTheme(
            id = "sand",
            nameFa = "شنی",
            nameEn = "Sand",
            background = Color.parseColor("#16120C"),
            keyBg = Color.parseColor("#2A2418"),
            keySpecialBg = Color.parseColor("#3C3424"),
            keyText = Color.parseColor("#FFF8E8"),
            keySpecialText = Color.parseColor("#FCD34D"),
            accent = Color.parseColor("#F59E0B"),
            highlight = Color.parseColor("#FBBF24"),
            border = Color.parseColor("#4A3C20")
        ),
        MatTheme(
            id = "ice",
            nameFa = "یخی",
            nameEn = "Ice",
            background = Color.parseColor("#0A1218"),
            keyBg = Color.parseColor("#142028"),
            keySpecialBg = Color.parseColor("#1E303C"),
            keyText = Color.parseColor("#E8F4FF"),
            keySpecialText = Color.parseColor("#93C5FD"),
            accent = Color.parseColor("#60A5FA"),
            highlight = Color.parseColor("#93C5FD"),
            border = Color.parseColor("#284058")
        )
    )

    fun byId(id: String): MatTheme =
        all.find { it.id == id } ?: all.first()
}
