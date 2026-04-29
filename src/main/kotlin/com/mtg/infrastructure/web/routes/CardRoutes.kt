package com.mtg.infrastructure.web.routes

import com.mtg.application.usecase.*
import com.mtg.infrastructure.csv.LigaMagicCsvService
import com.mtg.infrastructure.web.dto.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.cardRoutes(
    addCard: AddCardUseCase,
    removeCard: RemoveCardUseCase,
    tagCard: TagCardUseCase,
    deckCard: DeckCardUseCase,
    getCards: GetCardsUseCase,
    updateCard: UpdateCardUseCase
) {
    route("/api/cards") {

        // ── List / filter ──────────────────────────────────────────────────
        get {
            val p = call.request.queryParameters
            val filter = GetCardsUseCase.FilterInput(
                name     = p["name"],
                tag      = p["tag"],
                colors   = p["colors"]?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() }?.toSet() ?: emptySet(),
                rarities = p["rarities"]?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() }?.toSet() ?: emptySet(),
                decks    = p["decks"],
                edition  = p["edition"],
                language = p["language"]
            )
            call.respond(getCards.execute(filter))
        }

        // ── Add (or merge duplicate) ────────────────────────────────────
        post {
            val req  = call.receive<AddCardRequest>()
            val card = addCard.execute(AddCardUseCase.Input(
                name            = req.name,
                manaCost        = req.manaCost,
                type            = req.type,
                rarity          = req.rarity,
                color           = req.color,
                quantity        = req.quantity.coerceAtLeast(1),
                condition       = req.condition,
                foil            = req.foil,
                language        = req.language,
                decks           = req.decks,
                edition         = req.edition,
                setCode         = req.setCode,
                imageUrl        = req.imageUrl,
                collectorNumber = req.collectorNumber,
                notes           = req.notes,
                tags            = req.tags
            ))
            call.respond(HttpStatusCode.Created, card)
        }

        // ── Partial update (deck, imageUrl, tags) ─────────────────────
        patch("/{id}") {
            val id  = call.parameters["id"]!!
            val req = call.receive<PatchCardRequest>()
            val sentinel = UpdateCardUseCase.PatchInput.undefined()
            val input = UpdateCardUseCase.PatchInput(
                decks     = req.decks,
                imageUrl = if (req.imageUrlProvided) req.imageUrl else sentinel,
                tags     = req.tags
            )
            call.respond(updateCard.patch(id, input))
        }

        // ── Delete (with optional quantity) ───────────────────────────
        post("/{id}/add") {
            val id  = call.parameters["id"]
                ?: return@post call.respond(HttpStatusCode.BadRequest, "Missing id")
            val qty = call.request.queryParameters["quantity"]?.toIntOrNull() ?: 0
            val res = addCard.addQuantity(id, qty)
            call.respond(AddCardResult(card = res))
        }

        // ── Delete (with optional quantity) ───────────────────────────
        delete("/{id}") {
            val id  = call.parameters["id"]
                ?: return@delete call.respond(HttpStatusCode.BadRequest, "Missing id")
            val qty = call.request.queryParameters["quantity"]?.toIntOrNull() ?: Int.MAX_VALUE
            val res = removeCard.execute(id, qty)
            call.respond(RemoveResult(card = res.card, fullyRemoved = res.fullyRemoved))
        }

        // ── Clear all ─────────────────────────────────────────────────
        delete {
            // DELETE /api/cards (no id) → clear all
            call.respond(HttpStatusCode.BadRequest, "Use DELETE /api/cards/all to clear")
        }

        // ── Tag management ────────────────────────────────────────────
        route("/{id}/tags") {
            post {
                val id  = call.parameters["id"]!!
                val req = call.receive<TagRequest>()
                call.respond(tagCard.addTag(id, req.tag))
            }
            put {
                val id  = call.parameters["id"]!!
                val req = call.receive<ReplaceTagsRequest>()
                call.respond(tagCard.replaceTags(id, req.tags))
            }
            delete("/{tag}") {
                val id  = call.parameters["id"]!!
                val tag = call.parameters["tag"]!!
                call.respond(tagCard.removeTag(id, tag))
            }
        }

        // ── Deck management ────────────────────────────────────────────
        route("/{id}/decks") {
            post {
                val id  = call.parameters["id"]!!
                val req = call.receive<DeckRequest>()
                call.respond(deckCard.addDeck(id, req.deck))
            }
            put {
                val id  = call.parameters["id"]!!
                val req = call.receive<ReplaceDecksRequest>()
                call.respond(deckCard.replaceDecks(id, req.decks))
            }
            delete("/{deck}") {
                val id  = call.parameters["id"]!!
                val deck = call.parameters["deck"]!!
                call.respond(deckCard.removeDeck(id, deck))
            }
        }

        // ── Metadata ──────────────────────────────────────────────────
        get("/tags/all")     { call.respond(TagsResponse(getCards.getAllTags())) }
        get("/decks/all")    { call.respond(DecksResponse(getCards.getAllDecks())) }
        get("/editions/all") { call.respond(StringSetResponse(getCards.getAllEditions())) }
    }

    // ── Clear all cards ────────────────────────────────────────────────────
    route("/api/collection") {
        delete("/clear") {
            getCards.execute().forEach { } // just to use getCards; actual clear:
            // We need direct repo access - inject it via use case
            call.respond(SuccessResponse("Not implemented via this route"))
        }
    }

    // ── Import / Export ───────────────────────────────────────────────────
    route("/api") {

        get("/export/csv") {
            val cards = getCards.execute()
            val csv   = LigaMagicCsvService.export(cards)
            call.response.header(
                HttpHeaders.ContentDisposition,
                ContentDisposition.Attachment.withParameter(
                    ContentDisposition.Parameters.FileName, "collection_ligamagic.csv"
                ).toString()
            )
            call.respondText(csv, ContentType("text", "csv"), HttpStatusCode.OK)
        }

        post("/import/csv") {
            val body   = call.receiveText()
            val result = LigaMagicCsvService.import(body)
            var imported = 0
            val errors   = result.errors.toMutableList()
            result.cards.forEach { card ->
                runCatching {
                    addCard.execute(AddCardUseCase.Input(
                        name            = card.name,
                        manaCost        = card.manaCost,
                        type            = card.type,
                        rarity          = card.rarity.name,
                        color           = card.color,
                        quantity        = card.quantity,
                        condition       = card.condition.code,
                        foil            = card.foil,
                        language        = card.language.code,
                        decks           = card.decks,
                        edition         = card.edition,
                        setCode         = card.setCode,
                        imageUrl        = card.imageUrl,
                        collectorNumber = card.collectorNumber,
                        notes           = card.notes,
                        tags            = card.tags
                    ))
                    imported++
                }.onFailure { e -> errors.add("Import error: ${e.message}") }
            }
            call.respond(ImportResultResponse(imported, result.skipped, errors))
        }
    }
}