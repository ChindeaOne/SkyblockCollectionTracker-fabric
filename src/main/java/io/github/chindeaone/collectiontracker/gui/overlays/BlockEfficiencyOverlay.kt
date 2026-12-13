package io.github.chindeaone.collectiontracker.gui.overlays

import io.github.chindeaone.collectiontracker.ModLoader
import io.github.chindeaone.collectiontracker.config.blockEfficiencyPosition
import io.github.chindeaone.collectiontracker.config.blockEfficiencyPrecision
import io.github.chindeaone.collectiontracker.config.blockEfficiencyUpdateInterval
import io.github.chindeaone.collectiontracker.config.core.Position
import io.github.chindeaone.collectiontracker.config.enableBlockEfficiency
import io.github.chindeaone.collectiontracker.utils.world.BlockEfficiencyUtils

class BlockEfficiencyOverlay: AbstractOverlay() {
    private var cachedLines: List<String> = emptyList()

    override val overlayLabel: String = "Block Efficiency"

    override val position: Position get() = blockEfficiencyPosition

    override val isEnabled: Boolean get() = enableBlockEfficiency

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
        if (!isEnabled) {
            cachedLines = emptyList()
            return
        }

        val intervalTicks = blockEfficiencyUpdateInterval.toLong().coerceAtLeast(1L)
        if (ModLoader.clientTicks % intervalTicks != 0L) return

        val efficiency = BlockEfficiencyUtils.currentEfficiency * 100
        val precision = blockEfficiencyPrecision.toInt()
        val formatted = "%.${precision}f".format(efficiency)

        val color = when {
            efficiency >= 80.0 -> "§2"
            efficiency >= 70.0 -> "§a"
            efficiency >= 60.0 -> "§e"
            efficiency >= 50.0 -> "§6"
            efficiency >= 40.0 -> "§e"
            efficiency >= 30.0 -> "§c"
            else -> "§4"
        }
        cachedLines = listOf("§3Block Efficiency: $color$formatted%")
    }
}