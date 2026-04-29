package com.mtg.domain.model

data class CardFilter(
    val name: String? = null,
    val tag: String? = null,
    val colors: Set<String> = emptySet(),
    val rarities: Set<Rarity> = emptySet(),
    val decks: String? = null,
    val edition: String? = null,
    val language: Language? = null
) {
    val isEmpty: Boolean
        get() = name == null && tag == null && colors.isEmpty() &&
                rarities.isEmpty() && decks == null &&
                edition == null && language == null
}