package io.github.chindeaone.collectiontracker.gui.overlays

import io.github.chindeaone.collectiontracker.ModLoader
import io.github.chindeaone.collectiontracker.config.blockEfficiencyInMiningIslandsOnly
import io.github.chindeaone.collectiontracker.config.blockEfficiencyPosition
import io.github.chindeaone.collectiontracker.config.blockEfficiencyPrecision
import io.github.chindeaone.collectiontracker.config.blockEfficiencyShowTotalBlocks
import io.github.chindeaone.collectiontracker.config.blockEfficiencyShowUptime
import io.github.chindeaone.collectiontracker.config.blockEfficiencyUpdateInterval
import io.github.chindeaone.collectiontracker.config.core.Position
import io.github.chindeaone.collectiontracker.config.enableBlockEfficiency
import io.github.chindeaone.collectiontracker.utils.EpochMark.Companion.formatClock
import io.github.chindeaone.collectiontracker.utils.world.BlockEfficiencyUtils
import io.github.chindeaone.collectiontracker.utils.world.IslandTracker.currentMiningIsland
import io.github.chindeaone.collectiontracker.utils.world.MiningMapping.miningIslands
import kotlin.time.Duration

class BlockEfficiencyOverlay: AbstractOverlay() {
    private var cachedLines: List<String> = emptyList()

    override val overlayLabel: String = "Block Efficiency"

    override val position: Position get() = blockEfficiencyPosition

    override val isEnabled: Boolean get() = enableBlockEfficiency

    private val isIslandAllowed: Boolean get() = !blockEfficiencyInMiningIslandsOnly || miningIslands.contains((currentMiningIsland))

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

        val intervalTicks = blockEfficiencyUpdateInterval.toLong().coerceAtLeast(1L)
        if (ModLoader.clientTicks % intervalTicks != 0L) return

        val efficiency = BlockEfficiencyUtils.currentEfficiency * 100
        val precision = blockEfficiencyPrecision.toInt()
        val formattedEfficiency = "%.${precision}f".format(efficiency)

        val color = when {
            efficiency >= 70.0 -> "§2"
            efficiency >= 60.0 -> "§a"
            efficiency >= 50.0 -> "§e"
            efficiency >= 40.0 -> "§6"
            efficiency >= 30.0 -> "§c"
            else -> "§4"
        }

        val blocks = BlockEfficiencyUtils.totalBlocks
        val uptime = BlockEfficiencyUtils.uptime
        val formattedUptime = uptime.formatClock()

        cachedLines = listOf(
            "§3Block Efficiency: $color$formattedEfficiency% ${if (blockEfficiencyShowTotalBlocks && blocks > 0) "§7(${blocks} blocks)" else ""}",
            if (blockEfficiencyShowUptime && uptime > Duration.ZERO) "§aUptime: §7$formattedUptime" else ""
        )
    }
}