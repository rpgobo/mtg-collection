package com.mtg.application.usecase

import com.mtg.application.CardNotFoundException
import com.mtg.domain.model.Card
import com.mtg.domain.repository.CardRepository

class RemoveCardUseCase(private val repository: CardRepository) {

    data class Result(val card: Card?, val fullyRemoved: Boolean)

    /**
     * Removes [quantity] copies. If quantity >= card.quantity the card is deleted.
     * Otherwise only the quantity is decremented.
     */
    fun execute(cardId: String, quantity: Int = Int.MAX_VALUE): Result {
        val card = repository.findById(cardId) ?: throw CardNotFoundException(cardId)
        val toRemove = quantity.coerceAtLeast(1)

        return if (toRemove >= card.quantity) {
            repository.deleteById(cardId)
            Result(card = null, fullyRemoved = true)
        } else {
            val updated = repository.update(card.withQuantity(card.quantity - toRemove))
            Result(card = updated, fullyRemoved = false)
        }
    }
}