package com.mtg.application.usecase

import com.mtg.application.InvalidCardException
import com.mtg.domain.model.Card
import com.mtg.domain.model.Condition
import com.mtg.domain.model.Language
import com.mtg.domain.model.Rarity
import com.mtg.domain.repository.CardRepository

class AddCardUseCase(private val repository: CardRepository) {

    data class Input(
        val name: String,
        val manaCost: String? = null,
        val type: String? = null,
        val rarity: String = "COMMON",
        val color: String = "A",
        val quantity: Int = 1,
        val condition: String = "NM",
        val foil: Boolean = false,
        val language: String = "EN",
        val decks: Set<String> = emptySet(),
        val edition: String? = null,
        val setCode: String? = null,
        val imageUrl: String? = null,
        val collectorNumber: String? = null,
        val notes: String? = null,
        val tags: Set<String> = emptySet()
    )

    /**
     * Adds a card. If an identical card (same name, setCode, collectorNumber,
     * condition, language, foil) already exists, increments its quantity instead.
     */
    fun execute(input: Input): Card {
        val name = input.name.trim()
        if (name.isBlank()) throw InvalidCardException("Name cannot be blank")
        val qty = input.quantity.coerceAtLeast(1)

        val rarity    = runCatching { Rarity.valueOf(input.rarity.uppercase()) }
            .getOrElse { throw InvalidCardException("Invalid rarity: ${input.rarity}") }
        val condition = Condition.fromCode(input.condition)
        val language  = Language.fromCode(input.language)

        // Merge duplicates
        val existing = repository.findDuplicate(
            name             = name,
            setCode          = input.setCode?.trim()?.lowercase()?.ifBlank { null },
            collectorNumber  = input.collectorNumber?.trim()?.ifBlank { null },
            condition        = condition.code,
            language         = language.code,
            foil             = input.foil,
            tags             = input.tags,
            decks            = input.decks
        )
        if (existing != null) {
            val merged = existing.withQuantity(existing.quantity + qty)
            return repository.update(merged)
        }

        val card = Card(
            name            = name,
            manaCost        = input.manaCost?.trim()?.ifBlank { null },
            type            = input.type?.trim()?.ifBlank { null },
            rarity          = rarity,
            color           = input.color.trim().uppercase().ifBlank { "A" },
            quantity        = qty,
            condition       = condition,
            foil            = input.foil,
            language        = language,
            decks           = input.decks.map { it.trim().lowercase() }.filter { it.isNotBlank() }.toSet(),
            edition         = input.edition?.trim()?.ifBlank { null },
            setCode         = input.setCode?.trim()?.lowercase()?.ifBlank { null },
            imageUrl        = input.imageUrl?.trim()?.ifBlank { null },
            collectorNumber = input.collectorNumber?.trim()?.ifBlank { null },
            notes           = input.notes?.trim()?.ifBlank { null },
            tags            = input.tags.map { it.trim().lowercase() }.filter { it.isNotBlank() }.toSet()
        )
        return repository.save(card)
    }

    fun addQuantity(cardId: String, quantity: Int): Card {
        val qty = quantity.coerceAtLeast(1)

        val card = repository.findById(cardId)
            ?: throw InvalidCardException("Card not found: $cardId")

        val updated = card.withQuantity(card.quantity + qty)

        return repository.update(updated)
    }
}