package io.github.chindeaone.collectiontracker.utils.render.screen.weight

import io.github.chindeaone.collectiontracker.gui.GuiManager
import io.github.chindeaone.collectiontracker.riftweight.RiftweightManager
import io.github.chindeaone.collectiontracker.utils.ColorUtils
import io.github.chindeaone.collectiontracker.utils.ScreenColors
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.network.chat.Component

class RiftweightOverviewScreen(oldScreen: AbstractContainerScreen<*>?, playerName: String): BaseWeightOverviewScreen(oldScreen, playerName) {

    private val storage get() = RiftweightManager.storage

    override val weightName: String = "Riftweight"
    override val totalWeight: Double get() = storage.riftweight
    override val totalWeightColor: Int get() = ScreenColors.RIFTWEIGHT_TEXT.color

    override val screenTitle: Component
        get() = Component.literal("Riftweight Profile").withColor(ColorUtils.RIFTWEIGHT)

    override fun isProfileInit(): Boolean = RiftweightManager.loadedPlayer == playerName

    override val widgetBgColor get() = ScreenColors.RIFTWEIGHT_WIDGET_BG.color

    override fun getCategories(): Pair<List<WeightCategory>, List<WeightCategory>> {
        val cards = storage.breakdown.mapIndexed { index, (val name, val weight) ->
            index to WeightCategory(
                title = name,
                total = weight,
                entries = mapOf(
                    "total" to totalWeight,
                    name to weight
                )
            )
        }
        val [left, right] = cards.partition { [index, _] -> index % 2 == 0 }
        return left.map { it.second } to right.map { it.second }
    }

    override fun reopenScreen() {
        GuiManager.openRiftweightScreen(playerName)
    }
}