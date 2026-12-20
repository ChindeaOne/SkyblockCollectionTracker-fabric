package io.github.chindeaone.collectiontracker.gui.overlays

import io.github.chindeaone.collectiontracker.ModLoader
import io.github.chindeaone.collectiontracker.config.consumableChatNotification
import io.github.chindeaone.collectiontracker.config.core.Position
import io.github.chindeaone.collectiontracker.config.enableConsumableTracker
import io.github.chindeaone.collectiontracker.config.showConsumableExpiredTitle
import io.github.chindeaone.collectiontracker.config.consumablePosition
import io.github.chindeaone.collectiontracker.utils.EpochMark.Companion.formatCompact
import io.github.chindeaone.collectiontracker.utils.chat.ChatUtils
import io.github.chindeaone.collectiontracker.utils.parser.ConsumableParser
import io.github.chindeaone.collectiontracker.utils.parser.ConsumableParser.Consumables
import io.github.chindeaone.collectiontracker.utils.render.RenderUtils.showTitle
import net.minecraft.network.chat.Component
import java.util.EnumMap

class ConsumablesOverlay : AbstractOverlay() {
    private var cachedLines: List<String> = emptyList()
    private val activeStates = EnumMap<Consumables, Boolean>(Consumables::class.java)

    override val overlayLabel: String = "Consumables"

    override val position: Position get() = consumablePosition

    override val isEnabled: Boolean get() = enableConsumableTracker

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

        if (ModLoader.clientTicks % 5L != 0L) return

        val newLines = mutableListOf<String>()

        Consumables.entries.forEach { buff ->
            processConsumable(newLines, buff)
        }

        cachedLines = newLines
    }

    private fun processConsumable(lines: MutableList<String>, buff: Consumables) {
        val expireTime = ConsumableParser.getEndTime(buff) ?: return
        val isExpired = expireTime.isPassed
        val isActive = !isExpired

        val wasActive = activeStates.getOrDefault(buff, false)

        if (wasActive && isExpired) {
            if (showConsumableExpiredTitle) {
                showTitle(Component.literal("${buff.overlayName} §cExpired!"))
            }

            if (consumableChatNotification) {
                val message = "§e${buff.overlayName} §cExpired! Click here to open Active Effects to update the time."
                ChatUtils.sendCommandComponent(message, "/effects")
            }
        }

        activeStates[buff] = isActive

        if (isActive) {
            val remaining = expireTime.timeUntil()
            val formattedTime = remaining.formatCompact()

            lines.add("${buff.overlayName} §e$formattedTime")
        }
    }
}
