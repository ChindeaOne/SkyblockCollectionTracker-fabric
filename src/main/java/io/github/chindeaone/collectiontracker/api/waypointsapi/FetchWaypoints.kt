package io.github.chindeaone.collectiontracker.api.waypointsapi

import io.github.chindeaone.collectiontracker.api.ApiManager
import io.github.chindeaone.collectiontracker.utils.JsonUtils.jsonInstance
import io.github.chindeaone.collectiontracker.utils.world.WaypointsUtils
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

object FetchWaypoints {

    private val logger: Logger = LogManager.getLogger(FetchWaypoints::class.java)
    @Volatile
    var hasWaypoints: Boolean = false

    fun fetchWaypoints() {
        ApiManager.requestAsync("${ApiManager.API_URL}/waypoints")
            .thenAccept { response ->
                if (response.statusCode() == 200) {

                    val data = jsonInstance.decodeFromString<Map<String, Map<String, WaypointsUtils.WaypointPos>>>(response.body())

                    WaypointsUtils.setWaypoints(data)
                    hasWaypoints = true
                    logger.info("[SCT]: Successfully fetched waypoints.")
                } else {
                    logger.error("[SCT]: Failed to fetch waypoints. Server responded with code: ${response.statusCode()}")
                }
            }.exceptionally { e ->
                logger.error("[SCT]: An error occurred while fetching waypoints: ", e)
                null
            }
    }
}
