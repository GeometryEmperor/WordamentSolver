package com.georgekyvelidis.wordamentsolver.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader

/**
 * Loads words from assets/words.txt into a Trie.
 * The file should contain one lowercase word per line.
 */
object DictionaryLoader {

    suspend fun loadTrie(context: Context): TrieNode = withContext(Dispatchers.IO) {
        val root = TrieNode()
        try {
            context.assets.open("words.txt").bufferedReader().use { reader: BufferedReader ->
                reader.forEachLine { line ->
                    val word = line.trim().lowercase()
                    // Wordament typically uses words of length 3+
                    if (word.length >= 3 && word.all { it in 'a'..'z' }) {
                        insert(root, word)
                    }
                }
            }
        } catch (e: Exception) {
            // Handle missing file gracefully - return empty trie
            e.printStackTrace()
        }
        root
    }

    private fun insert(root: TrieNode, word: String) {
        var node = root
        for (ch in word) {
            node = node.children.getOrPut(ch) { TrieNode() }
        }
        node.isWord = true
    }
}
