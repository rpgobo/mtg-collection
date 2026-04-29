package com.mtg.application.usecase

import com.mtg.application.CardNotFoundException
import com.mtg.domain.model.Card
import com.mtg.domain.repository.CardRepository

class DeckCardUseCase(private val repository: CardRepository) {

    fun addDeck(cardId: String, deck: String): Card {
        val card = repository.findById(cardId) ?: throw CardNotFoundException(cardId)
        val updated = card.addDeck(deck)
        return repository.update(updated)
    }

    fun removeDeck(cardId: String, deck: String): Card {
        val card = repository.findById(cardId) ?: throw CardNotFoundException(cardId)
        val updated = card.removeDeck(deck)
        return repository.update(updated)
    }

    fun replaceDecks(cardId: String, decks: Set<String>): Card {
        val card = repository.findById(cardId) ?: throw CardNotFoundException(cardId)
        val normalizedDecks = decks.map { it.trim().lowercase() }.filter { it.isNotBlank() }.toSet()
        val updated = card.withTags(normalizedDecks)
        return repository.update(updated)
    }
}
