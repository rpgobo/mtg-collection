package com.mtg.application.usecase

import com.mtg.domain.model.Card
import com.mtg.domain.model.CardFilter
import com.mtg.domain.model.Language
import com.mtg.domain.model.Rarity
import com.mtg.domain.repository.CardRepository

class GetCardsUseCase(private val repository: CardRepository) {

    data class FilterInput(
        val name: String? = null,
        val tag: String? = null,
        val colors: Set<String> = emptySet(),
        val rarities: Set<String> = emptySet(),
        val decks: String? = null,
        val edition: String? = null,
        val language: String? = null
    )

    fun execute(input: FilterInput = FilterInput()): List<Card> {
        val rarities = input.rarities
            .mapNotNull { runCatching { Rarity.valueOf(it.uppercase()) }.getOrNull() }
            .toSet()

        val language = input.language?.let { Language.fromCode(it) }

        val filter = CardFilter(
            name      = input.name?.trim()?.ifBlank { null },
            tag       = input.tag?.trim()?.lowercase()?.ifBlank { null },
            colors    = input.colors.map { it.trim().uppercase() }.filter { it.isNotBlank() }.toSet(),
            rarities  = rarities,
            decks      = input.decks?.trim()?.ifBlank { null },
            edition   = input.edition?.trim()?.ifBlank { null },
            language  = language
        )

        return if (filter.isEmpty) repository.findAll()
        else repository.findByFilter(filter)
    }

    fun getAllTags(): Set<String>     = repository.getAllTags()
    fun getAllDecks(): Set<String>    = repository.getAllDecks()
    fun getAllEditions(): Set<String> = repository.getAllEditions()
}