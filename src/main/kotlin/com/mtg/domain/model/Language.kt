package com.mtg.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class Language(
    val code: String,
    val label: String,
    val flag: String,
    val ligaMagicId: Int,
    val scryfallCode: String
) {
    EN_PT("ENPT", "Inglês/Português", "🇺🇸🇧🇷", 1, "en"),
    EN("EN",  "Inglês",          "🇺🇸",    3, "en"),
    PT("PT", "Português",     "🇧🇷",    2, "pt"),
    IT("IT",  "Italiano",        "🇮🇹",    6, "it"),
    ES("ES",  "Espanhol",        "🇪🇸",    4, "es"),
    DE("DE",   "Alemão",          "🇩🇪",    5, "de"),
    RU("RU",  "Russo",           "🇷🇺",    9, "ru"),
    ZHT("ZHT", "Chinês",          "🇨🇳",   10, "zht"),
    KO("KO",   "Coreano",         "🇰🇷",    8, "ko"),
    JP("JP", "Japonês",         "🇯🇵",    7, "ja");

    companion object {
        fun fromCode(code: String): Language =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN

        fun fromLigaMagicId(id: Int): Language =
            entries.firstOrNull { it.ligaMagicId == id} ?: EN
    }
}