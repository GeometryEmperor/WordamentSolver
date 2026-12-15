package com.georgekyvelidis.wordamentsolver.data

/**
 * A single node in the Trie (prefix tree).
 * Each node holds references to its children and a flag indicating if it ends a word.
 */
class TrieNode {
    val children: HashMap<Char, TrieNode> = HashMap()
    var isWord: Boolean = false
}