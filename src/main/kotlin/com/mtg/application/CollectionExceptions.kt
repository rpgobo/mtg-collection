package com.mtg.application

sealed class CollectionException(message: String) : RuntimeException(message)

class CardNotFoundException(id: String) : CollectionException("Card not found: $id")

class CardAlreadyExistsException(name: String) : CollectionException("Card already exists: $name")

class InvalidCardException(reason: String) : CollectionException("Invalid card: $reason")
