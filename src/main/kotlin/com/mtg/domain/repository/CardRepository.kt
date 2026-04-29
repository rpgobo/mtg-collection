package com.mtg.domain.repository

import com.mtg.domain.model.Card
import com.mtg.domain.model.CardFilter

interface CardRepository {
    fun findAll(): List<Card>
    fun findById(id: String): Card?
    fun findByFilter(filter: CardFilter): List<Card>

    fun findDuplicate(name: String, setCode: String?, collectorNumber: String?,
                      condition: String, language: String, foil: Boolean, tags: Set<String>, decks: Set<String>): Card?
    fun save(card: Card): Card
    fun update(card: Card): Card
    fun deleteById(id: String): Boolean
    fun existsById(id: String): Boolean
    fun getAllTags(): Set<String>
    fun getAllDecks(): Set<String>
    fun getAllEditions(): Set<String>
    fun saveAll(cards: List<Card>)
    fun clearAll()
    fun batchLoad()
}