package io.github.chindeaone.collectiontracker.api.npcpriceapi

import io.github.chindeaone.collectiontracker.api.ApiManager
import io.github.chindeaone.collectiontracker.collections.prices.NpcPrices
import io.github.chindeaone.collectiontracker.utils.JsonUtils.jsonInstance
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

object FetchNpcPrices {

    private val logger: Logger = LogManager.getLogger(FetchNpcPrices::class.java)
    @Volatile
    var hasNpcPrice: Boolean = false

    fun fetchPrices() {
        ApiManager.requestAsync("${ApiManager.API_URL}/npc")
            .thenAccept { response ->
                if (response.statusCode() == 200) {
                    val prices = jsonInstance.decodeFromString<Map<String, Double>>(response.body())

                    NpcPrices.collectionPrices.putAll(prices)
                    hasNpcPrice = true
                    logger.info("[SCT]: Successfully received the npc prices.")
                } else {
                    logger.error("[SCT]: Failed to fetch NPC prices. HTTP ${response.statusCode()}")
                }
            }.exceptionally { e ->
                logger.error("[SCT]: Error while receiving the npc prices", e)
                null
            }
    }
}