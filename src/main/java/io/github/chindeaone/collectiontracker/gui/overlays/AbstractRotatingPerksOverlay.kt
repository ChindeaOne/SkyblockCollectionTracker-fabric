package io.github.chindeaone.collectiontracker.gui.overlays

import io.github.chindeaone.collectiontracker.utils.EpochMark.Companion.formatClock
import io.github.chindeaone.collectiontracker.utils.ScoreboardUtils.nextBuffTime

/**
 * Another abstract class for Sky Mall, Lottery and Beekeeper overlays
 */
abstract class AbstractRotatingPerksOverlay: AbstractOverlay() {

    private var cachedLines: List<String> = emptyList()

    abstract val buffPrefix: String

    abstract val currentBuff: String?

    abstract val isIslandAllowed: Boolean

    abstract val hideTimeLeft: Boolean

    override fun updateDimensions() {
        if (!isEnabled) return
        updateLinesIfNeeded()

        super.updateDimensions()
    }

    override val lines: List<String>
        get() {
            updateLinesIfNeeded()
            return cachedLines
        }

    private fun updateLinesIfNeeded() {
        if (!isIslandAllowed) {
            cachedLines = emptyList()
            return
        }

        cachedLines = listOf("$buffPrefix: $currentBuff", updateTimer())
    }

    private fun updateTimer(): String {
        if (hideTimeLeft) return ""

        val target = nextBuffTime ?: return "§aTime left: §cSoon"

        if (target.isSoon) return "§aTime left: §cSoon"

        return "§aTime left: §e${target.timeUntil().formatClock()}"
    }
}