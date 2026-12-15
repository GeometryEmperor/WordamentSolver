package com.georgekyvelidis.wordamentsolver.model

enum class TileKind { NORMAL, DIGRAM, EITHER_OR, PREFIX, SUFFIX }

data class Tile(
    val letters: List<Char>,
    val kind: TileKind = TileKind.NORMAL
) {
    val isEmpty: Boolean get() = letters.isEmpty()
    val isEitherOr: Boolean get() = kind == TileKind.EITHER_OR
    val isPrefix: Boolean get() = kind == TileKind.PREFIX
    val isSuffix: Boolean get() = kind == TileKind.SUFFIX

    /** What the cell renders and what the text field round-trips. */
    val display: String
        get() = when (kind) {
            TileKind.EITHER_OR -> letters.joinToString("/")
            TileKind.PREFIX -> letters.joinToString("") + "-"
            TileKind.SUFFIX -> "-" + letters.joinToString("")
            else -> letters.joinToString("")
        }

    val raw: String get() = display

    companion object {
        val EMPTY = Tile(emptyList())

        fun parse(raw: String): Tile? {
            val s = raw.trim().uppercase()
            if (s.isEmpty()) return EMPTY

            // Either/or: A/B
            if (s.contains('/')) {
                val parts = s.split('/')
                if (parts.size != 2) return null
                if (parts.any { it.length != 1 || !it[0].isLetter() }) return null
                return Tile(parts.map { it[0] }.sorted(), TileKind.EITHER_OR)
            }

            // Prefix: letters + trailing dash (e.g. "UN-")
            if (s.endsWith('-')) {
                val body = s.dropLast(1)
                if (body.isEmpty() || !body.all { it.isLetter() }) return null
                return Tile(body.toList(), TileKind.PREFIX)
            }

            // Suffix: leading dash + letters (e.g. "-ING")
            if (s.startsWith('-')) {
                val body = s.drop(1)
                if (body.isEmpty() || !body.all { it.isLetter() }) return null
                return Tile(body.toList(), TileKind.SUFFIX)
            }

            // Normal or digram
            if (s.length in 1..2 && s.all { it.isLetter() }) {
                val kind = if (s.length == 2) TileKind.DIGRAM else TileKind.NORMAL
                return Tile(s.toList(), kind)
            }

            return null
        }
    }
}