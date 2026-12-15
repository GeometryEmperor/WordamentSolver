package com.georgekyvelidis.wordamentsolver.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.georgekyvelidis.wordamentsolver.data.DictionaryLoader
import com.georgekyvelidis.wordamentsolver.data.TrieNode
import com.georgekyvelidis.wordamentsolver.data.WordamentSolver
import com.georgekyvelidis.wordamentsolver.model.SolverUiState
import com.georgekyvelidis.wordamentsolver.model.Tile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SolverViewModel(app: Application) : AndroidViewModel(app) {

    private val _uiState = MutableStateFlow(SolverUiState())
    val uiState: StateFlow<SolverUiState> = _uiState.asStateFlow()

    // Null until the first solve. Loaded once, kept for the lifetime of the ViewModel.
    private var trie: TrieNode? = null

    fun updateCell(row: Int, col: Int, raw: String) {
        val tile = Tile.parse(raw) ?: return
        _uiState.update { state ->
            val newBoard = state.board.map { it.toMutableList() }.toMutableList()
            newBoard[row][col] = tile
            state.copy(board = newBoard, errorMessage = null)
        }
    }

    fun clearBoard() {
        _uiState.update {
            it.copy(
                board = List(4) { List(4) { Tile.EMPTY } },
                foundWords = emptyList(),
                errorMessage = null
            )
        }
    }

    fun solveBoard() {
        val board = _uiState.value.board
        val emptyCells = board.sumOf { row -> row.count { it.isEmpty } }
        if (emptyCells > 0) {
            _uiState.update { it.copy(errorMessage = "Fill all 16 cells.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSolving = true, errorMessage = null) }

            val currentTrie = loadTrieIfNeeded()
            if (currentTrie == null) {
                _uiState.update {
                    it.copy(
                        isSolving = false,
                        errorMessage = "Dictionary could not be loaded. Try again."
                    )
                }
                return@launch
            }

            val result = withContext(Dispatchers.Default) {
                val grid = Array(4) { r -> Array(4) { c -> board[r][c] } }
                WordamentSolver(currentTrie).solve(grid)
            }

            _uiState.update {
                it.copy(
                    foundWords = result,
                    isSolving = false,
                    minLengthFilter = 0,
                    textFilter = ""
                )
            }
        }
    }

    /**
     * Returns the in-memory trie, loading it from assets on first call.
     * Returns null if the load failed (missing file, OOM, etc.).
     */
    private suspend fun loadTrieIfNeeded(): TrieNode? {
        trie?.let { return it }
        return try {
            val loaded = withContext(Dispatchers.IO) {
                DictionaryLoader.loadTrie(getApplication())
            }
            if (loaded.children.isEmpty()) {
                _uiState.update {
                    it.copy(errorMessage = "Dictionary is empty or missing (assets/words.txt).")
                }
                null
            } else {
                trie = loaded
                _uiState.update { it.copy(isDictionaryReady = true) }
                loaded
            }
        } catch (oom: OutOfMemoryError) {
            _uiState.update {
                it.copy(errorMessage = "Not enough memory on this device to load the dictionary.")
            }
            null
        } catch (e: Exception) {
            _uiState.update {
                it.copy(errorMessage = "Dictionary load failed: ${e.message}")
            }
            null
        }
    }

    fun setMinLengthFilter(minLength: Int) {
        _uiState.update { it.copy(minLengthFilter = minLength.coerceIn(0, 15)) }
    }

    fun setTextFilter(text: String) {
        _uiState.update { it.copy(textFilter = text) }
    }

    fun clearFilters() {
        _uiState.update { it.copy(minLengthFilter = 0, textFilter = "") }
    }
}