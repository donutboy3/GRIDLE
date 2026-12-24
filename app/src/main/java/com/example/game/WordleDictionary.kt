package com.example.game

import android.content.Context
import com.example.R
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Offline dictionary of real 5-letter English words bundled in res/raw/wordle_words.txt.
 * Used to validate Wordle guesses and reject non-real letter combinations.
 */
object WordleDictionary {

    @Volatile
    private var words: Set<String> = emptySet()

    fun ensureLoaded(context: Context) {
        if (words.isNotEmpty()) return
        synchronized(this) {
            if (words.isNotEmpty()) return
            val loaded = HashSet<String>(4096)
            context.resources.openRawResource(R.raw.wordle_words).use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).useLines { lines ->
                    lines.forEach { raw ->
                        val w = raw.trim().uppercase()
                        if (w.length == 5 && w.all { it in 'A'..'Z' }) {
                            loaded.add(w)
                        }
                    }
                }
            }
            words = loaded
        }
    }

    /**
     * Returns true if [word] is a valid 5-letter real English word (or matches [extraAllowed],
     * guaranteeing the active puzzle's target word is always accepted).
     */
    fun isValidWord(word: String, extraAllowed: String = ""): Boolean {
        val normalized = word.trim().uppercase()
        if (normalized.length != 5 || !normalized.all { it in 'A'..'Z' }) return false
        if (extraAllowed.isNotBlank() && normalized == extraAllowed.trim().uppercase()) return true
        if (words.isEmpty()) return true
        return normalized in words
    }

    fun size(): Int = words.size
}
