package com.georgekyvelidis.wordamentsolver.data

import com.georgekyvelidis.wordamentsolver.model.Tile

class WordamentSolver(private val root: TrieNode) {

    private val foundWords = mutableSetOf<String>()
    private lateinit var board: Array<Array<Tile>>
    private lateinit var visited: Array<BooleanArray>
    private var rows = 0
    private var cols = 0

    fun solve(board: Array<Array<Tile>>): List<String> {
        this.board = board
        this.rows = board.size
        this.cols = board[0].size
        this.visited = Array(rows) { BooleanArray(cols) }
        foundWords.clear()

        val path = StringBuilder()
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                dfs(i, j, root, path)
            }
        }

        return foundWords.sortedWith(
            compareByDescending<String> { it.length }.thenBy { it }
        )
    }

    private fun inBounds(x: Int, y: Int): Boolean =
        x in 0 until rows && y in 0 until cols

    private fun dfs(x: Int, y: Int, node: TrieNode, path: StringBuilder) {
        if (!inBounds(x, y) || visited[x][y]) return
        val tile = board[x][y]
        if (tile.isEmpty) return

        // Prefix tiles may only appear at the start of a word.
        if (tile.isPrefix && path.isNotEmpty()) return

        if (tile.isEitherOr) {
            visited[x][y] = true
            for (letter in tile.letters) {
                val next = node.children[letter.lowercaseChar()] ?: continue
                path.append(letter)
                if (next.isWord) foundWords.add(path.toString())
                exploreNeighbours(x, y, next, path)
                path.setLength(path.length - 1)
            }
            visited[x][y] = false
            return
        }

        // Normal / digram / prefix / suffix: advance the trie for each letter.
        var current = node
        var appended = 0
        for (letter in tile.letters) {
            val next = current.children[letter.lowercaseChar()] ?: break
            current = next
            path.append(letter)
            appended++
        }

        val complete = appended == tile.letters.size
        if (complete && current.isWord) {
            // A word ending here is valid regardless of tile kind.
            foundWords.add(path.toString())
        }

        if (complete && !tile.isSuffix) {
            // Suffix tiles must be terminal — do not recurse from them.
            visited[x][y] = true
            exploreNeighbours(x, y, current, path)
            visited[x][y] = false
        }

        path.setLength(path.length - appended)
    }

    private fun exploreNeighbours(x: Int, y: Int, node: TrieNode, path: StringBuilder) {
        for (dx in -1..1) {
            for (dy in -1..1) {
                if (dx == 0 && dy == 0) continue
                dfs(x + dx, y + dy, node, path)
            }
        }
    }
}