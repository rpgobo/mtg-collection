package com.mtg.application.usecase

import com.mtg.application.CardNotFoundException
import com.mtg.domain.model.Card
import com.mtg.domain.repository.CardRepository

class TagCardUseCase(private val repository: CardRepository) {

    fun addTag(cardId: String, tag: String): Card {
        val card = repository.findById(cardId) ?: throw CardNotFoundException(cardId)
        val updated = card.addTag(tag)
        return repository.update(updated)
    }

    fun removeTag(cardId: String, tag: String): Card {
        val card = repository.findById(cardId) ?: throw CardNotFoundException(cardId)
        val updated = card.removeTag(tag)
        return repository.update(updated)
    }

    fun replaceTags(cardId: String, tags: Set<String>): Card {
        val card = repository.findById(cardId) ?: throw CardNotFoundException(cardId)
        val normalizedTags = tags.map { it.trim().lowercase() }.filter { it.isNotBlank() }.toSet()
        val updated = card.withTags(normalizedTags)
        return repository.update(updated)
    }
}
