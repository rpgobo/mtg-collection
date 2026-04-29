package com.mtg.infrastructure.web.dto

import kotlinx.serialization.Serializable

@Serializable
data class AddCardRequest(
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

@Serializable
data class RemoveRequest(val quantity: Int = Int.MAX_VALUE)

@Serializable
data class PatchCardRequest(
    val decks: Set<String>? = null,
    val imageUrl: String? = null,
    val tags: Set<String>? = null,
    val deckProvided: Boolean = false,
    val imageUrlProvided: Boolean = false
)

@Serializable
data class TagRequest(val tag: String)
@Serializable
data class DeckRequest(val deck: String)

@Serializable
data class ReplaceTagsRequest(val tags: Set<String>)

@Serializable
data class ReplaceDecksRequest(val decks: Set<String>)

@Serializable
data class ErrorResponse(val error: String, val message: String)

@Serializable
data class SuccessResponse(val message: String)

@Serializable
data class TagsResponse(val tags: Set<String>)

@Serializable
data class DecksResponse(val decks: Set<String>)

@Serializable
data class StringSetResponse(val data: Set<String>)

@Serializable
data class ImportResultResponse(val imported: Int, val skipped: Int, val errors: List<String>)

@Serializable
data class RemoveResult(val card: com.mtg.domain.model.Card?, val fullyRemoved: Boolean)

@Serializable
data class AddCardResult(val card: com.mtg.domain.model.Card?)