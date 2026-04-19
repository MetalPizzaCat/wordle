package com.metalpizzacat.wordle

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class WordsViewModel : ViewModel() {
    var currentWord by mutableStateOf<String?>(null)
        private set

    var endMessage by mutableStateOf<String?>(null)
        private set

    val words = mutableStateListOf<String>()

    var isInvalidWord by mutableStateOf(false)
        private set

    val previousGuesses = mutableStateListOf<List<CharacterEntry>>()

    var currentEntry by mutableStateOf<String>("")
        private set

    fun resetGame() {
        currentEntry = ""
        endMessage = null
        isInvalidWord = false
        previousGuesses.clear()
        currentWord = null
    }


    fun getCharacterInfo(ch: Char): CharacterResultType {
        val results =
            previousGuesses.flatten().filter { c -> ch == c.character }.map { c -> c.type }
        if (results.isEmpty()) {
            return CharacterResultType.UNKNOWN
        }
        return if (results.contains(CharacterResultType.CORRECT)) {
            CharacterResultType.CORRECT
        } else if (results.contains(CharacterResultType.WRONG_POSITION)) {
            CharacterResultType.WRONG_POSITION
        } else {
            CharacterResultType.INCORRECT
        }
    }

    fun addCharacter(ch: Char) {
        if (endMessage != null) {
            return
        }
        if (currentEntry.length < 5) {
            isInvalidWord = false
            currentEntry += ch
        }

    }

    fun removeCharacter() {
        if (endMessage != null) {
            return
        }
        if (currentEntry.isNotEmpty()) {
            isInvalidWord = false
            currentEntry = currentEntry.take(currentEntry.length - 1)
        }
    }

    fun loose() {
        endMessage = "You failed"
    }

    fun win() {
        endMessage = "Success!"
    }

    fun loadWords(newWords: List<String>) {
        words.addAll(newWords)
    }

    fun submit() {

        if (currentWord == null || endMessage != null) {
            return
        }

        if (currentWord!! == currentEntry) {
            win()
        }

        if (!words.contains(currentEntry)) {
            isInvalidWord = true
            return
        }
        previousGuesses.add(currentEntry.mapIndexed { i, ch ->
            CharacterEntry(
                ch, if (currentWord!![i] == ch) {
                    CharacterResultType.CORRECT
                } else if (currentWord!!.contains(ch)) {
                    CharacterResultType.WRONG_POSITION
                } else {
                    CharacterResultType.INCORRECT
                }
            )
        }.toList())
        currentEntry = ""
        if (previousGuesses.size >= 5) {
            loose()
        }
    }

    fun startNewGame() {
        resetGame()
        currentWord = words.random()
    }
}