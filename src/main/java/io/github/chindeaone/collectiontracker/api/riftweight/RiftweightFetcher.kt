package io.github.chindeaone.collectiontracker.api.riftweight

import io.github.chindeaone.collectiontracker.api.ApiManager
import io.github.chindeaone.collectiontracker.api.tokenapi.TokenManager
import io.github.chindeaone.collectiontracker.riftweight.RiftweightManager
import io.github.chindeaone.collectiontracker.utils.chat.ChatUtils
import org.apache.logging.log4j.LogManager
import java.util.concurrent.CompletableFuture

object RiftweightFetcher {

    private val logger = LogManager.getLogger(RiftweightFetcher::class.java)

    @Volatile
    var hasRiftweightLb = false

    @Volatile
    var hasRiftweightTopColors = false

    fun fetchRiftweightData(playerName: String, uuid: String): CompletableFuture<String?> {
        return ApiManager.requestAsync("${ApiManager.API_URL}/riftweight", authHeaders(uuid, playerName))
            .thenApply { response ->
                when (response.statusCode()) {
                    200 -> {
                        val body = response.body()

                        if (body.isNullOrBlank()) {
                            ChatUtils.sendMessage("§cCouldn't find $playerName's riftweight.")
                            logger.warn("[SCT]: Empty response for $playerName")
                            null
                        } else body
                    }
                    429 -> {
                        logger.warn("[SCT]: Riftweight API rate limit exceeded.")
                        ChatUtils.sendMessage("§cRiftweight fetching limit reached! Try again later.")
                        null
                    }
                    else -> {
                        logger.warn("[SCT]: Failed to fetch Riftweight for $playerName. HTTP ${response.statusCode()}")
                        ChatUtils.sendMessage("§cCouldn't find $playerName's riftweight.")
                        null
                    }
                }
            }.exceptionally {
                logger.error("[SCT]: Error fetching Riftweight.", it)
                null
            }
    }

    fun fetchRiftweightProfile(playerName: String, uuid: String): CompletableFuture<String?> {
        return ApiManager.requestAsync("${ApiManager.API_URL}/riftweight/profile", authHeaders(uuid, playerName))
            .thenApply { response ->
                when (response.statusCode()) {
                    200 -> {
                        val body = response.body()

                        if (body.isNullOrBlank()) {
                            ChatUtils.sendMessage("§cCouldn't find $playerName's Riftweight profile.")
                            logger.warn("[SCT]: Empty response for $playerName")
                            null
                        } else body
                    }
                    429 -> {
                        ChatUtils.sendMessage("§cRate limit exceeded for $playerName's Riftweight profile.")
                        logger.warn("[SCT]: Rate limit exceeded for $playerName")
                        null
                    }
                    else -> {
                        ChatUtils.sendMessage("§cError fetching Riftweight profile for $playerName.")
                        logger.warn("[SCT]: Error fetching Riftweight profile for $playerName: HTTP ${response.statusCode()}")
                        null
                    }
                }
            }
            .exceptionally {
                logger.error("[SCT]: Error fetching Riftweight profile.", it)
                null
            }
    }

    fun fetchRiftweightLeaderboard(): CompletableFuture<String?> {
        return ApiManager.requestAsync("${ApiManager.API_URL}/riftweight/lb")
            .thenApply { response ->
                when (response.statusCode()) {
                    200 -> {
                        val body = response.body()

                        if (body.isNullOrBlank()) {
                            logger.warn("[SCT]: Received empty response when fetching Riftweight leaderboard.")
                            null
                        } else body
                    }
                    else -> {
                        logger.warn("[SCT]: Failed to fetch Riftweight leaderboard. HTTP ${response.statusCode()}")
                        null
                    }
                }
            }.exceptionally {
                logger.error("[SCT]: Error fetching Riftweight leaderboard.", it)
                null
            }
    }

    fun fetchRiftweightLbTop() {
        ApiManager.requestAsync("${ApiManager.API_URL}/riftweight/top")
            .thenApply { response ->
                when (response.statusCode()) {
                    200 -> {
                        val body = response.body()

                        if (body.isNullOrBlank()) {
                            logger.warn("[SCT]: Received empty response when fetching Riftweight top 1k.")
                            null
                        } else body
                    }
                    else -> {
                        logger.warn("[SCT]: Failed to fetch Riftweight top 1k. HTTP ${response.statusCode()}")
                        null
                    }
                }
            }.thenAccept { body ->
                if (body != null) {
                    RiftweightManager.updateRiftweightLb(body, true)
                    hasRiftweightLb = true
                    logger.info("[SCT]: Successfully fetched Riftweight top 1k.")
                }
            }.exceptionally {
                logger.error("[SCT]: Error fetching Riftweight top 1k.", it)
                null
            }
    }

    fun setGlobalColor(playerName: String, uuid: String, color: String): CompletableFuture<Boolean> {
        return ApiManager.postAsync("${ApiManager.API_URL}/riftweight/color", authHeaders(uuid, playerName).apply {
            remove("X-NAME")
            put("X-COLOR", color)
        }).thenApply { response ->
            if (response.statusCode() == 200) {
                logger.info("[SCT]: Successfully set global color for $playerName")
                true
            } else {
                logger.warn("[SCT]: Failed to set global color for $playerName. HTTP ${response.statusCode()}")
                false
            }
        }.exceptionally { e ->
            logger.error("[SCT]: Error setting Riftweight color.", e)
            false
        }
    }

    fun fetchRiftweightTopColors() {
        ApiManager.requestAsync("${ApiManager.API_URL}/riftweight/colors")
            .thenApply { response ->
                when (response.statusCode()) {
                    200 -> {
                        val body = response.body()

                        if (body.isNullOrBlank()) {
                            logger.warn("[SCT]: Received empty response when fetching Riftweight top colors.")
                            null
                        } else body
                    }
                    else -> {
                        logger.warn("[SCT]: Failed to fetch Riftweight top colors. HTTP ${response.statusCode()}")
                        null
                    }
                }
            }.thenAccept { body ->
                if (body != null) {
                    RiftweightManager.updateRiftweightTopColors(body)
                    hasRiftweightTopColors = true
                    logger.info("[SCT]: Successfully fetched Riftweight top colors.")
                }
            }.exceptionally {
                logger.error("[SCT]: Error fetching Riftweight top colors.", it)
                null
            }
    }

    private fun authHeaders(uuid: String, playerName: String) = mutableMapOf(
        "Authorization" to "Bearer ${TokenManager.token}",
        "X-UUID" to uuid,
        "X-NAME" to playerName
    )
}