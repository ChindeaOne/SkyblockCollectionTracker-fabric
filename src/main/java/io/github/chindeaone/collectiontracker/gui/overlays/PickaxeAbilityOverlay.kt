package io.github.chindeaone.collectiontracker.gui.overlays

import io.github.chindeaone.collectiontracker.ModLoader
import io.github.chindeaone.collectiontracker.config.abilityCooldownOnly
import io.github.chindeaone.collectiontracker.config.categories.Misc
import io.github.chindeaone.collectiontracker.config.core.Position
import io.github.chindeaone.collectiontracker.config.displayPickaxeAbility
import io.github.chindeaone.collectiontracker.config.pickaxeAbilityDisplayIndicator
import io.github.chindeaone.collectiontracker.config.pickaxeAbilityInMiningIslandsOnly
import io.github.chindeaone.collectiontracker.config.pickaxeAbilityPosition
import io.github.chindeaone.collectiontracker.utils.StringUtils
import io.github.chindeaone.collectiontracker.utils.ability.AbilityUtils
import io.github.chindeaone.collectiontracker.utils.hotx.HotmData
import io.github.chindeaone.collectiontracker.utils.render.RenderUtils.renderCooldownBar
import io.github.chindeaone.collectiontracker.utils.render.RenderUtils.renderCooldownCircle
import io.github.chindeaone.collectiontracker.utils.world.IslandTracker
import net.minecraft.client.gui.GuiGraphicsExtractor

class PickaxeAbilityOverlay : AbstractOverlay() {
    private var cachedLines: List<String> = emptyList()

    override val overlayLabel: String = "Pickaxe Ability"

    override val position: Position get() = pickaxeAbilityPosition

    override val isEnabled: Boolean get() = displayPickaxeAbility && (!pickaxeAbilityInMiningIslandsOnly || IslandTracker.isMiningIsland())

    override fun render(context: GuiGraphicsExtractor) {
        super.render(context)

        if (!isEnabled) return
        when (pickaxeAbilityDisplayIndicator) {
            Misc.AbilityDisplayIndicator.CROSSHAIR_CIRCLE -> renderCooldownCircle(context, "pickaxe")
            Misc.AbilityDisplayIndicator.CROSSHAIR_BAR -> renderCooldownBar(context, "pickaxe")
            else -> {}
        }
    }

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

    /* Credit to Ninjune for Coleweight's formatting */
    private fun updateLinesIfNeeded() {
        if (!isEnabled) {
            cachedLines = emptyList()
            return
        }

        if (ModLoader.clientTicks % 2L != 0L) return

        val ability = HotmData.currentPickaxeAbility
        val abilityName = ability.abilityName
        val cooldown = AbilityUtils.finalPickaxeCooldown
        val duration = AbilityUtils.finalPickaxeDuration

        val status = when {
            !abilityCooldownOnly && duration > 0 -> "§a" + StringUtils.formatTimeInSeconds(duration)
            cooldown > 0 -> "§c" + StringUtils.formatTimeInSeconds(cooldown)
            else -> "§aReady!"
        }

        cachedLines = listOf("§e$abilityName: $status")
    }
}
