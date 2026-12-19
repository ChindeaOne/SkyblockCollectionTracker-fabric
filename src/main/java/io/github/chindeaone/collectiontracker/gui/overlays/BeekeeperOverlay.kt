package io.github.chindeaone.collectiontracker.gui.overlays

import io.github.chindeaone.collectiontracker.config.beekeeperInForagingIslandsOnly
import io.github.chindeaone.collectiontracker.config.beekeeperPosition
import io.github.chindeaone.collectiontracker.config.core.Position
import io.github.chindeaone.collectiontracker.config.enableBeekeeper
import io.github.chindeaone.collectiontracker.config.hideBeekeeperTimeLeft
import io.github.chindeaone.collectiontracker.utils.hotx.HotfData
import io.github.chindeaone.collectiontracker.utils.world.ForagingMapping.foragingIslands
import io.github.chindeaone.collectiontracker.utils.world.IslandTracker.currentForagingIsland

class BeekeeperOverlay : AbstractRotatingPerksOverlay() {
    override val overlayLabel: String = "Beekeeper"

    override val position: Position get() = beekeeperPosition

    override val isEnabled: Boolean get() = enableBeekeeper

    override val buffPrefix get() = "§2Beekeeper"

    override val currentBuff: String get() = HotfData.beekeeper.lastBeekeeperBuff

    override val isIslandAllowed: Boolean get() = !beekeeperInForagingIslandsOnly|| foragingIslands.contains(currentForagingIsland)

    override val hideTimeLeft: Boolean get() = hideBeekeeperTimeLeft
}
