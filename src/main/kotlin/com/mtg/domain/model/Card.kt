package com.mtg.domain.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Card(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val manaCost: String? = null,
    val type: String? = null,
    val rarity: Rarity,
    val color: String,
    val quantity: Int,
    val condition: Condition,
    val foil: Boolean = false,
    val language: Language,
    val decks: Set<String> = emptySet(),
    val tags: Set<String> = emptySet(),
    val edition: String? = null,
    val setCode: String? = null,
    val imageUrl: String? = null,
    val collectorNumber: String? = null,
    val notes: String? = null
) {
    init {
        require(name.isNotBlank()) { "Card name must not be blank" }
        require(quantity > 0) { "Quantity must be positive" }
    }

    fun withTags(newTags: Set<String>): Card = copy(tags = newTags)
    fun withDecks(newDecks: Set<String>): Card = copy(decks = newDecks)
    fun addDeck(deck: String): Card = copy(decks = decks + deck.trim().lowercase())
    fun addTag(tag: String): Card = copy(tags = tags + tag.trim().lowercase())
    fun removeDeck(deck: String): Card = copy(decks = decks - deck.trim().lowercase())
    fun removeTag(tag: String): Card = copy(tags = tags - tag.trim().lowercase())

    fun withQuantity(newQuantity: Int): Card {
        require(newQuantity > 0) { "Quantity must be positive" }
        return copy(quantity = newQuantity)
    }

    fun matchesFilter(filter: CardFilter): Boolean {
        if (filter.name != null && !name.contains(filter.name, ignoreCase = true)) return false
        if (filter.tag != null && !tags.contains(filter.tag)) return false
        if (filter.colors.isNotEmpty() && !filter.colors.contains(color)) return false
        if (filter.rarities.isNotEmpty() && !filter.rarities.contains(rarity)) return false
        if (filter.decks != null && !tags.contains(filter.tag)) return false
        if (filter.edition != null && !edition.equals(filter.edition, ignoreCase = true)) return false
        if (filter.language != null && language != filter.language) return false
        return true
    }
}