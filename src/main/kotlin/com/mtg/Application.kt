package com.mtg

import com.mtg.application.CardNotFoundException
import com.mtg.application.CollectionException
import com.mtg.application.usecase.*
import com.mtg.infrastructure.repository.InMemoryCardRepository
import com.mtg.infrastructure.web.dto.ErrorResponse
import com.mtg.infrastructure.web.dto.SuccessResponse
import com.mtg.infrastructure.web.routes.cardRoutes
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        configureApp()
    }.start(wait = true)
}

fun Application.configureApp() {
    val repository  = InMemoryCardRepository()
    val addCard     = AddCardUseCase(repository)
    val removeCard  = RemoveCardUseCase(repository)
    val tagCard     = TagCardUseCase(repository)
    val deckCard    = DeckCardUseCase(repository)
    val getCards    = GetCardsUseCase(repository)
    val updateCard  = UpdateCardUseCase(repository)

    install(ContentNegotiation) {
        json(Json { prettyPrint = true; isLenient = true; ignoreUnknownKeys = true })
    }

    install(CORS) {
        allowMethod(HttpMethod.Options); allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post);    allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete);  allowMethod(HttpMethod.Patch)
        allowHeader(HttpHeaders.ContentType)
        anyHost()
    }

    install(StatusPages) {
        exception<CardNotFoundException> { call, cause ->
            call.respond(HttpStatusCode.NotFound,
                ErrorResponse("NOT_FOUND", cause.message ?: "Card not found"))
        }
        exception<CollectionException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest,
                ErrorResponse("BAD_REQUEST", cause.message ?: "Invalid request"))
        }
        exception<IllegalArgumentException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest,
                ErrorResponse("INVALID_INPUT", cause.message ?: "Invalid input"))
        }
        exception<Throwable> { call, _ ->
            call.respond(HttpStatusCode.InternalServerError,
                ErrorResponse("INTERNAL_ERROR", "An unexpected error occurred"))
        }
    }

    routing {
        get("/") {
            val html = Application::class.java.getResourceAsStream("/static/index.html")
                ?.bufferedReader()?.readText()
                ?: "<h1>Frontend not found</h1>"
            call.respondText(html, ContentType.Text.Html)
        }

        // Clear all cards
        delete("/api/cards/all") {
            repository.clearAll()
            call.respond(SuccessResponse("Collection cleared"))
        }

        cardRoutes(addCard, removeCard, tagCard, deckCard, getCards, updateCard)
    }
}