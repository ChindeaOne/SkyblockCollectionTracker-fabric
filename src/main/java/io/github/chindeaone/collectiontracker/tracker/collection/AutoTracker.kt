package io.github.chindeaone.collectiontracker.tracker.collection

import io.github.chindeaone.collectiontracker.collections.CollectionsManager
import io.github.chindeaone.collectiontracker.commands.CollectionTracker
import io.github.chindeaone.collectiontracker.config.autoTracking
import io.github.chindeaone.collectiontracker.config.lastTrackedCollections
import io.github.chindeaone.collectiontracker.tracker.collection.multi_tracking.MultiTrackingHandler
import io.github.chindeaone.collectiontracker.utils.EpochMark
import io.github.chindeaone.collectiontracker.utils.EpochMark.Companion.fromNow
import io.github.chindeaone.collectiontracker.utils.ServerUtils
import io.github.chindeaone.collectiontracker.utils.world.BlockEfficiencyUtils
import io.github.chindeaone.collectiontracker.utils.world.IslandTracker
import net.minecraft.world.level.block.Block
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

object AutoTracker {

    @Volatile
    private var nextStart = EpochMark(0)

    @JvmStatic
    fun onStartMining(block: Block) {
        if (!autoTracking || nextStart.isInFuture) return
        if (TrackingHandler.isTracking || MultiTrackingHandler.isMultiTracking) return
        if (!ServerUtils.serverStatus || IslandTracker.currentMiningIsland == null) return

        val collections = lastTrackedCollections
        if (!BlockEfficiencyUtils.isCollectionBlock(block, collections)) return
        if (!collections.all(CollectionsManager::isValidCollection)) return

        CollectionTracker.startTracking(collections)
    }

    // Tracking starts only after its data is fetched, so give it time to finish or fail
    fun onStartAttempt() {
        nextStart = 1.minutes.fromNow()
    }

    // Same cooldown as the track command
    fun onStop() {
        nextStart = 10.seconds.fromNow()
    }
}
