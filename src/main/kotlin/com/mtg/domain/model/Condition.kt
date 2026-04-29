package com.mtg.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class Condition(val code: String, val label: String, val ligaMagicId: Int) {
    MINT("M",  "Mint",              1),
    NEAR_MINT("NM", "Near Mint",    2),
    SLIGHTLY_PLAYED("SP", "Slightly Played", 3),
    MODERATELY_PLAYED("MP", "Moderately Played", 4),
    HEAVILY_PLAYED("HP", "Heavily Played", 5),
    DAMAGED("D", "Damaged",         6);

    companion object {
        fun fromCode(code: String): Condition =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NEAR_MINT

        fun fromLigaMagicId(id: Int): Condition =
            entries.firstOrNull { it.ligaMagicId == id } ?: NEAR_MINT
    }
}