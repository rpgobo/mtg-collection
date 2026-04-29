package com.mtg.infrastructure.csv

import com.mtg.domain.model.Card
import com.mtg.domain.model.Condition
import com.mtg.domain.model.Language
import com.mtg.domain.model.Rarity

/**
 * LigaMagic CSV format:
 * Edicao (PTBR);Edicao (EN);Edicao (Sigla);Card (PT);Card (EN);Quantidade;
 * Qualidade (M NM SP MP HP D);Idioma (BR EN DE ES FR IT JP KO RU TW);
 * Raridade (M R U C);Cor (W U B R G M A L);Extras;Card #;Comentario
 *
 * Qualidade codes: 1=M, 2=NM, 3=SP, 4=MP, 5=HP, 6=D
 * Idioma codes:    1=BR, 2=EN, 3=DE, 4=ES, 5=FR, 6=IT, 7=JP, 8=KO, 9=RU, 10=TW
 * Extras:          1=Foil, 0=Normal
 * Raridade:        M=Mythic, R=Rare, U=Uncommon, C=Common
 * Cor:             W/U/B/R/G/M/A/L
 */
object LigaMagicCsvService {

    private const val SEPARATOR = ";"

    // ─── Header ─────────────────────────────────────────────────────────────
    private val HEADER = listOf(
        "Edicao (PTBR)", "Edicao (EN)", "Edicao (Sigla)",
        "Card (PT)", "Card (EN)",
        "Quantidade", "Qualidade (M NM SP MP HP D)",
        "Idioma (BR EN DE ES FR IT JP KO RU TW)",
        "Raridade (M R U C)", "Cor (W U B R G M A L)",
        "Extras", "Card #", "Comentario"
    )

    // ─── Export ─────────────────────────────────────────────────────────────
    fun export(cards: List<Card>): String {
        val sb = StringBuilder()
        sb.appendLine(HEADER.joinToString(SEPARATOR))
        cards.forEach { card ->
            sb.appendLine(cardToRow(card))
        }
        return sb.toString().trimEnd()
    }

    private fun cardToRow(card: Card): String {
        val rarityCode = when (card.rarity) {
            Rarity.MYTHIC   -> "M"
            Rarity.RARE     -> "R"
            Rarity.UNCOMMON -> "U"
            Rarity.COMMON   -> "C"
        }

        return listOf(
            card.edition ?: "",               // Edicao (PTBR)
            card.edition ?: "",               // Edicao (EN)
            card.setCode ?: "",               // Edicao (Sigla)
            card.name,                        // Card (PT) — use same name (no PT translation stored)
            card.name,                        // Card (EN)
            card.quantity.toString(),         // Quantidade
            card.condition.ligaMagicId.toString(),  // Qualidade
            card.language.ligaMagicId.toString(),   // Idioma
            rarityCode,                       // Raridade
            card.color,                       // Cor
            if (card.foil) "1" else "0",     // Extras (foil)
            card.collectorNumber ?: "",       // Card #
            card.notes?.replace(SEPARATOR, ",") ?: ""  // Comentario
        ).joinToString(SEPARATOR)
    }

    // ─── Import ─────────────────────────────────────────────────────────────
    data class ImportResult(
        val cards: List<Card>,
        val skipped: Int,
        val errors: List<String>
    )

    fun import(csvContent: String): ImportResult {
        val lines = csvContent.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return ImportResult(emptyList(), 0, listOf("Empty file"))

        // Detect separator (some exports use commas)
        val sep = if (lines.first().contains(";")) ";" else ","

        // Skip header rows (contains "Card" or "Edicao")
        val dataLines = lines.filter { line ->
            val first = line.split(sep).firstOrNull()?.trim() ?: ""
            !first.startsWith("Edicao") && !first.startsWith("Card")
        }

        val cards = mutableListOf<Card>()
        val errors = mutableListOf<String>()
        var skipped = 0

        dataLines.forEachIndexed { idx, line ->
            val cols = line.split(sep).map { it.trim().trimQuotes() }
            if (cols.size < 6) { skipped++; return@forEachIndexed }

            runCatching {
                val editionPtBr  = cols.getOrElse(1) { "" }.ifBlank { null }
                val editionEn    = cols.getOrElse(1) { "" }.ifBlank { null }
                val setCode      = cols.getOrElse(2) { "" }.ifBlank { null }
                val namePt       = cols.getOrElse(3) { "" }
                val nameEn       = cols.getOrElse(4) { "" }
                val qty          = cols.getOrElse(5) { "1" }.toDoubleOrNull()?.toInt() ?: 1
                val qualidade    = cols.getOrElse(6) { "2" }.toDoubleOrNull()?.toInt() ?: 2
                val idioma       = cols.getOrElse(7) { "1" }.toDoubleOrNull()?.toInt() ?: 1
                val raridade     = cols.getOrElse(8) { "C" }
                val cor          = cols.getOrElse(9) { "A" }.ifBlank { "A" }
                val extras       = cols.getOrElse(10) { "0" }.toDoubleOrNull()?.toInt() ?: 0
                val cardNumber   = cols.getOrElse(11) { "" }.ifBlank { null }
                val comment      = cols.getOrElse(12) { "" }.ifBlank { null }

                // Prefer English name, fall back to PT
                val cardName = nameEn.ifBlank { namePt }.ifBlank { "Unknown" }
                val edition  = editionEn ?: editionPtBr

                val rarity = when (raridade.uppercase()) {
                    "M" -> Rarity.MYTHIC
                    "R" -> Rarity.RARE
                    "U" -> Rarity.UNCOMMON
                    else -> Rarity.COMMON
                }

                cards.add(Card(
                    name            = cardName,
                    rarity          = rarity,
                    color           = cor.uppercase().ifBlank { "A" },
                    quantity        = qty.coerceAtLeast(1),
                    condition       = Condition.fromLigaMagicId(qualidade),
                    foil            = extras == 1,
                    language        = Language.fromLigaMagicId(idioma),
                    edition         = edition,
                    setCode         = setCode?.lowercase(),
                    collectorNumber = cardNumber,
                    notes           = comment
                ))
            }.onFailure { e ->
                errors.add("Line ${idx + 2}: ${e.message}")
                skipped++
            }
        }

        return ImportResult(cards, skipped, errors)
    }

    private fun String.trimQuotes(): String =
        this.trim().removeSurrounding("\"").removeSurrounding("'")
}