package com.mtg.infrastructure.repository

import com.mtg.domain.model.Card
import com.mtg.domain.model.CardFilter
import com.mtg.domain.repository.CardRepository
import java.util.concurrent.ConcurrentHashMap

class InMemoryCardRepository : CardRepository {

    private val store: ConcurrentHashMap<String, Card> = ConcurrentHashMap()

    override fun findAll(): List<Card> =
        store.values.sortedBy { it.name }

    override fun findById(id: String): Card? = store[id]

    override fun findByFilter(filter: CardFilter): List<Card> =
        store.values.filter { it.matchesFilter(filter) }.sortedBy { it.name }

    override fun findDuplicate(
        name: String, setCode: String?, collectorNumber: String?,
        condition: String, language: String, foil: Boolean, tags: Set<String>, decks: Set<String>
    ): Card? = store.values.firstOrNull { c ->
        c.name.equals(name, ignoreCase = true) &&
                c.setCode == setCode &&
                c.collectorNumber == collectorNumber &&
                c.condition.code == condition &&
                c.language.code == language &&
                c.foil == foil
    }

    override fun save(card: Card): Card {
        store[card.id] = card; return card
    }

    override fun update(card: Card): Card {
        store[card.id] = card; return card
    }

    override fun deleteById(id: String): Boolean = store.remove(id) != null
    override fun existsById(id: String): Boolean = store.containsKey(id)
    override fun getAllTags(): Set<String> = store.values.flatMap { it.tags }.toSet()
    override fun getAllDecks(): Set<String> = store.values.flatMap { it.decks }.toSet()
    override fun getAllEditions(): Set<String> =
        store.values.mapNotNull { it.edition?.trim()?.ifBlank { null } }.toSet()

    override fun saveAll(cards: List<Card>) {
        cards.forEach { store[it.id] = it }
    }

    override fun clearAll() {
        store.clear()
    }

    override fun batchLoad() {

    }
}