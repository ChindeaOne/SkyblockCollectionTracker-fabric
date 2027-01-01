package io.github.chindeaone.collectiontracker.tracker.collection

import io.github.chindeaone.collectiontracker.api.eliteapi.EliteApiFetcher
import io.github.chindeaone.collectiontracker.api.hypixelapi.HypixelApiFetcher
import io.github.chindeaone.collectiontracker.collections.CollectionsManager
import io.github.chindeaone.collectiontracker.commands.CollectionTracker
import io.github.chindeaone.collectiontracker.commands.CollectionTracker.collection
import io.github.chindeaone.collectiontracker.config.apiTracking
import io.github.chindeaone.collectiontracker.config.collectionLeaderboard
import io.github.chindeaone.collectiontracker.utils.render.screen.CollectionScreen
import io.github.chindeaone.collectiontracker.tracker.collection.TrackingHandler.isTracking
import io.github.chindeaone.collectiontracker.tracker.collection.multi_tracking.MultiTrackingHandler
import io.github.chindeaone.collectiontracker.utils.EpochMark
import io.github.chindeaone.collectiontracker.utils.JsonUtils.jsonInstance
import io.github.chindeaone.collectiontracker.utils.MinecraftUtils
import io.github.chindeaone.collectiontracker.utils.ServerUtils
import io.github.chindeaone.collectiontracker.utils.chat.ChatUtils
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

object DataFetcher {

    private val collectionCache: MutableMap<String, Long> = ConcurrentHashMap()
    private val cacheTimestamps: MutableMap<String, EpochMark> = ConcurrentHashMap()
    private val leaderboardCacheTimestamps: MutableMap<String, EpochMark> = ConcurrentHashMap()
    private val CACHE_LIFESPAN: Duration = 4.minutes
    private val LEADERBOARD_CACHE_LIFESPAN: Duration = 1.hours
    private const val LEADERBOARD_RETRY_SECONDS = 30L

    private val leaderboardFetchInProgress: MutableSet<String> = ConcurrentHashMap.newKeySet()

    private val logger: Logger = LogManager.getLogger(DataFetcher::class.java)

    fun fetchData(isInitialFetch: Boolean) {
        logger.info("[SCT]: Fetching collection data")

        if (!ServerUtils.serverStatus) {
            logger.warn("[SCT]: API server not online. Stopping the tracker.")
            TrackingHandler.stopTracking()
            return
        }
        if (!isInitialFetch && !isTracking) return

        var collectionData = getCachedData(collection)
        if (collectionData == null) {
            fetchDataFromApi(collection).thenAccept { jsonData ->
                if (jsonData == null) {
                    logger.error("[SCT]: Failed to fetch data from the Hypixel API")

                    if (apiTracking) {
                        CollectionTracker.cancelScheduledTask()
                    }

                    if (isInitialFetch) {
                        MinecraftUtils.runOnClientThread {
                            MinecraftUtils.setScreen(CollectionScreen(listOf(collection)) {
                                CollectionsManager.resetCollections()
                            })
                        }
                    }
                    return@thenAccept
                }
//                collectionData = JsonParser.parseString(jsonData).asJsonObject[collection].asLong

                collectionData = jsonInstance.decodeFromString<Map<String, Long>>(jsonData)[collection]!!

                collectionCache[collection] = collectionData
                cacheTimestamps[collection] = EpochMark.now()

                if (isInitialFetch) {
                    TrackingRates.setCollection(collectionData)
                } else {
                    TrackingRates.updateCollection(collectionData)
                }
                logger.info("[SCT]: Data successfully fetched for collection: $collection")
            }.exceptionally { throwable ->
                logger.error("[SCT]: Error processing API data for collection '$collection': ${throwable.message}", throwable)
                null
            }
        } else {
            if (isInitialFetch) {
                TrackingRates.setCollection(collectionData)
            } else {
                TrackingRates.updateCollection(collectionData)
            }
            logger.info("[SCT]: Data successfully retrieved for collection: $collection")
        }
    }

    private fun getCachedData(collection: String): Long? {
        val lastFetched = cacheTimestamps[collection]

        if (lastFetched != null && lastFetched.timePassedSince() < CACHE_LIFESPAN) {
            logger.info("[SCT]: Returning cached data for collection: $collection (last fetched ${lastFetched.timePassedSince().inWholeSeconds} seconds ago)")
            return collectionCache[collection]
        }
        return null
    }

    private fun fetchDataFromApi(collection: String): CompletableFuture<String?> {
        val lastFetched = cacheTimestamps[collection]

        if (lastFetched != null) {
            logger.info("[SCT]: Cache expired for collection $collection (last fetched ${lastFetched.timePassedSince().inWholeSeconds} seconds ago). Fetching new data.")
        } else {
            logger.info("[SCT]: No cache present for collection $collection. Fetching data.")
        }

        return HypixelApiFetcher.fetchJsonData(collection)
    }

    fun clearCollectionCache() {
        collectionCache.clear()
        cacheTimestamps.clear()
        logger.info("[SCT]: Collection data caches have been cleared.")
    }

    fun clearAllCache() {
        clearCollectionCache()
        leaderboardFetchInProgress.clear()
        leaderboardCacheTimestamps.clear()
        LeaderboardManager.clear()
        logger.info("[SCT]: All data caches, including leaderboard, have been cleared.")
    }

    fun fetchLeaderboardData(targetCollection: String, isRetry: Boolean = false): CompletableFuture<Void> {
        if (targetCollection.isEmpty()) return CompletableFuture.completedFuture(null)
        if (!collectionLeaderboard) return CompletableFuture.completedFuture(null)
        if (!leaderboardFetchInProgress.add(targetCollection)) return CompletableFuture.completedFuture(null)

        return try {
            val lastFetched = leaderboardCacheTimestamps[targetCollection]
            if (lastFetched != null && lastFetched.timePassedSince() < LEADERBOARD_CACHE_LIFESPAN) {
                leaderboardFetchInProgress.remove(targetCollection)
                return CompletableFuture.completedFuture(null)
            } else {
                logger.info("[SCT]: Fetching leaderboard data for collection: $targetCollection")

                EliteApiFetcher.fetchCollectionLeaderboard(targetCollection).thenAccept { jsonData ->
                    if (jsonData == null) {
                        logger.error("[SCT]: Failed to fetch leaderboard data from the Elite API")
                        if (!isRetry) ChatUtils.sendMessage("§cFailed to fetch leaderboard data. Retrying in the background.")
                        scheduleLeaderboardRetry(targetCollection)
                        return@thenAccept
                    }

                    val entries = LeaderboardManager.parseLeaderboard(jsonData)

                    LeaderboardManager.set(targetCollection, entries)
                    leaderboardCacheTimestamps[targetCollection] = EpochMark.now()
                    logger.info("[SCT]: Leaderboard data successfully fetched and updated for collection: $targetCollection")
                }.exceptionally { throwable ->
                    logger.error("[SCT]: Error fetching leaderboard data: ${throwable.message}", throwable)
                    null
                }.whenComplete { _, _ ->
                    leaderboardFetchInProgress.remove(targetCollection)
                }
            }
        } catch (e: Exception) {
            logger.error("[SCT]: Error fetching leaderboard data: ${e.message}", e)
            leaderboardFetchInProgress.remove(targetCollection)
            CompletableFuture.failedFuture(e)
        }
    }

    private fun scheduleLeaderboardRetry(targetCollection: String) {
        CompletableFuture.delayedExecutor(LEADERBOARD_RETRY_SECONDS, TimeUnit.SECONDS).execute {
            val shownCollection = when {
                MultiTrackingHandler.isMultiTracking -> CollectionTracker.leaderboardCollection
                isTracking -> collection
                else -> null
            }
            if (shownCollection == targetCollection) fetchLeaderboardData(targetCollection, true)
        }
    }
}