package com.mtg.application.usecase

import com.mtg.application.CardNotFoundException
import com.mtg.application.InvalidCardException
import com.mtg.application.usecase.UpdateCardUseCase.PatchInput.Companion.isUndefined
import com.mtg.domain.model.Card
import com.mtg.domain.repository.CardRepository

class UpdateCardUseCase(private val repository: CardRepository) {

    data class PatchInput(
        val decks: Set<String>? = null,
        val imageUrl: String? = undefined(),
        val tags: Set<String>? = null
    ) {
        companion object {
            // Sentinel so we can distinguish "not provided" from "set to null"
            private const val SENTINEL = "__UNDEFINED__"
            fun undefined(): String? = SENTINEL
            fun String?.isUndefined() = this == SENTINEL
        }
    }

    fun patch(cardId: String, input: PatchInput): Card {
        var card = repository.findById(cardId) ?: throw CardNotFoundException(cardId)

        if (input.decks!= null) {
            val normalized = input.decks.map { it.trim().lowercase() }.filter { it.isNotBlank() }.toSet()
            card = card.withDecks(normalized)
        }
        if (!input.imageUrl.isUndefined())  card = card.copy(imageUrl = input.imageUrl?.ifBlank { null })
        if (input.tags != null) {
            val normalized = input.tags.map { it.trim().lowercase() }.filter { it.isNotBlank() }.toSet()
            card = card.withTags(normalized)
        }
        return repository.update(card)
    }
}