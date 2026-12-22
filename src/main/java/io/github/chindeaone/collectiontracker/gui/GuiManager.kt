/*
 * This kotlin object is derived from the SkyHanni mod.
 */
package io.github.chindeaone.collectiontracker.gui

import io.github.chindeaone.collectiontracker.SkyblockCollectionTracker.configManager
import io.github.chindeaone.collectiontracker.SkyblockCollectionTracker.screenToOpen
import io.github.chindeaone.collectiontracker.config.ModConfig
import io.github.chindeaone.collectiontracker.gui.overlays.DummyOverlay
import io.github.chindeaone.collectiontracker.gui.overlays.DummyTitle
import io.github.chindeaone.collectiontracker.utils.MinecraftUtils
import io.github.chindeaone.collectiontracker.utils.render.screen.ChangelogScreen
import io.github.chindeaone.collectiontracker.utils.render.screen.FaqScreen
import io.github.chindeaone.collectiontracker.utils.render.screen.leaderboard.LeaderboardScreen
import io.github.chindeaone.collectiontracker.utils.render.screen.milestone.MilestoneScreen
import io.github.chindeaone.collectiontracker.utils.render.screen.weight.ColeweightOverviewScreen
import io.github.chindeaone.collectiontracker.utils.render.screen.weight.FarmingweightOverviewScreen
import io.github.chindeaone.collectiontracker.utils.render.screen.weight.RiftweightOverviewScreen
import io.github.chindeaone.collectiontracker.utils.render.screen.weight.WeightBreakdownScreen
import io.github.notenoughupdates.moulconfig.gui.GuiContext
import io.github.notenoughupdates.moulconfig.gui.GuiElementComponent
import io.github.notenoughupdates.moulconfig.gui.MoulConfigEditor
import io.github.notenoughupdates.moulconfig.platform.MoulConfigScreenComponent
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.network.chat.Component

object GuiManager {

    var editor: MoulConfigEditor<ModConfig>? = null

    fun getEditorInstance() = editor ?: MoulConfigEditor(configManager.processor).also { editor = it }

    fun openConfigGui(search: String? = null) {
        val editor = getEditorInstance()

        if (search != null) {
            editor.search(search)
        }
        openEditor(editor)
    }

    fun openEditor(editor: MoulConfigEditor<*>) {
        screenToOpen = MoulConfigScreenComponent(Component.empty(), GuiContext(GuiElementComponent(editor)), null)
    }

    fun openColeweightScreen(playerName: String) {
        openScreen { oldScreen -> ColeweightOverviewScreen(oldScreen, playerName) }
    }

    fun openFarmingweightScreen(playerName: String) {
        openScreen { oldScreen -> FarmingweightOverviewScreen(oldScreen, playerName) }
    }

    fun openRiftweightScreen(playerName: String) {
        openScreen { oldScreen -> RiftweightOverviewScreen(oldScreen, playerName) }
    }

    fun openWeightBreakdownScreen(
        weightName: String,
        widgetBgColor: Int,
        weightEntries: Map<String, Double>,
        onBack: () -> Unit
    ) {
        openScreen { oldScreen ->
            WeightBreakdownScreen(
                oldScreen = oldScreen,
                weightName = weightName,
                widgetBgColor = widgetBgColor,
                weightEntries = weightEntries,
                onBack = onBack
            )
        }
    }

    fun openLeaderboardScreen() {
        openScreen(::LeaderboardScreen)
    }

    fun openMilestonesScreen() {
        openScreen(::MilestoneScreen)
    }

    private fun openScreen(createScreen: (AbstractContainerScreen<*>?) -> Screen) {
        OverlayManager.setGlobalRendering(false)

        val current = MinecraftUtils.screen
        val old = current as? AbstractContainerScreen<*>

        screenToOpen = createScreen(old)
    }

    fun openGuiPositionEditor() {
        openScreen(::DummyOverlay)
    }

    fun openChangelog() {
        openScreen(::ChangelogScreen)
    }

    fun openFaq() {
        openScreen(::FaqScreen)
    }

    fun openGuiTitlePositionEditor() {
        openScreen(::DummyTitle)
    }
}