package com.georgekyvelidis.wordamentsolver.model

data class SolverUiState(
    val board: List<List<Tile>> = List(4) { List(4) { Tile.EMPTY } },
    val foundWords: List<String> = emptyList(),          // full list, untouched
    val minLengthFilter: Int = 0,                        // 0 = show all
    val textFilter: String = "",                         // substring match, case-insensitive
    val isSolving: Boolean = false,
    val isDictionaryReady: Boolean = false,
    val errorMessage: String? = null
) {
    /** What the UI should actually display. */
    val visibleWords: List<String>
        get() = foundWords.filter { word ->
            word.length >= minLengthFilter &&
                    (textFilter.isBlank() || word.contains(textFilter, ignoreCase = true))
        }
}
