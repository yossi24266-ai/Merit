package com.metrolist.shared.playback

import com.metrolist.shared.api.lyrics.LyricsUtils
import com.metrolist.shared.model.LyricsEntry

/** Finds the best part of a song (usually the first chorus) to jump straight to. */
object HookFinder {
    private const val LEAD_IN_MS = 400L

    /**
     * The chorus is the lyric block that repeats the most, so the hook starts at the first line of the
     * longest run of lines that comes back later in the song. Without repeated lyrics the first sung line
     * skips the intro, and without lyrics a third of the way in lands near most first choruses.
     */
    fun hookStartMs(
        lyrics: String?,
        durationMs: Long?,
    ): Long? {
        val lines = lyrics?.let { LyricsUtils.parseLyrics(it) }.orEmpty().filter { it.time >= 0 && normalize(it.text).isNotEmpty() }
        val fromLyrics = chorusStart(lines) ?: lines.firstOrNull()?.time?.takeIf { it > 5_000 }
        val start = fromLyrics ?: durationMs?.takeIf { it > 60_000 }?.let { it / 3 }
        return start?.let { (it - LEAD_IN_MS).coerceAtLeast(0) }
    }

    private fun chorusStart(lines: List<LyricsEntry>): Long? {
        if (lines.size < 6) return null
        val keys = lines.map { normalize(it.text) }
        val counts = keys.groupingBy { it }.eachCount()
        // Score each position by how many following lines also repeat elsewhere: that's a chorus block.
        var bestIndex = -1
        var bestScore = 0
        for (i in keys.indices) {
            if ((counts[keys[i]] ?: 0) < 2) continue
            var run = 0
            var j = i
            while (j < keys.size && (counts[keys[j]] ?: 0) >= 2) {
                run += counts[keys[j]] ?: 0
                j++
            }
            // Lines right at the start are more often a repeated intro hook than the chorus.
            val score = if (i == 0) run / 2 else run
            if (score > bestScore) {
                bestScore = score
                bestIndex = i
            }
            // Only the first occurrence of each block matters.
        }
        if (bestIndex < 0 || bestScore < 4) return null
        // Walk back to where this block first starts.
        var start = bestIndex
        while (start > 0 && (counts[keys[start - 1]] ?: 0) >= 2) start--
        val firstKey = keys[bestIndex]
        val firstOccurrence = keys.indexOf(firstKey).coerceAtMost(bestIndex)
        return lines[minOf(start, firstOccurrence)].time
    }

    private fun normalize(text: String): String =
        text
            .lowercase()
            .filter { it.isLetterOrDigit() || it.isWhitespace() }
            .trim()
            .replace(Regex("\\s+"), " ")
}
