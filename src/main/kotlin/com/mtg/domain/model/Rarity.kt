package com.mtg.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class Rarity {
    COMMON,
    UNCOMMON,
    RARE,
    MYTHIC;

    fun displayName(): String = name.lowercase().replaceFirstChar { it.uppercase() }
}
