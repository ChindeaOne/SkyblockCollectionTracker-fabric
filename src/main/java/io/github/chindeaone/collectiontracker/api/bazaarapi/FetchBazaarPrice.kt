package io.github.chindeaone.collectiontracker.api.bazaarapi

import io.github.chindeaone.collectiontracker.api.ApiManager
import io.github.chindeaone.collectiontracker.api.tokenapi.TokenManager
import io.github.chindeaone.collectiontracker.collections.BazaarCollectionsManager
import io.github.chindeaone.collectiontracker.collections.CollectionsManager
import io.github.chindeaone.collectiontracker.collections.prices.GemstonePrices
import io.github.chindeaone.collectiontracker.utils.JsonUtils.jsonInstance
import io.github.chindeaone.collectiontracker.utils.PlayerData
import kotlinx.serialization.json.JsonElement
import org.apache.logging.log4j.LogManager
import java.util.concurrent.CompletableFuture

object FetchBazaarPrice {

    private val logger = LogManager.getLogger(FetchBazaarPrice::class.java)

    fun fetchData(collection: String): CompletableFuture<Void> {
        return requestHelper(collection)
            .thenAccept { response ->
                if (response.statusCode() != 200) {
                    logger.error("[SCT]: Failed to fetch bazaar price for collection $collection, response code: ${response.statusCode()}")
                    return@thenAccept
                }

                val body = jsonInstance.decodeFromString<Map<String, Map<String, JsonElement>>>(response.body())

                val typeWrapper = body.values.firstOrNull() ?: return@thenAccept
                val [type, payload] = typeWrapper.entries.firstOrNull() ?: return@thenAccept

                val data = jsonInstance.encodeToString(JsonElement.serializer(), payload)

                when (type) {
                    "gemstone" -> GemstonePrices.setPrices(data)
                    else -> BazaarCollectionsManager.setPricesAndRecipes(data, type)
                }

                CollectionsManager.collectionType = type
                logger.info("[SCT]: Successfully fetched bazaar price for collection $collection")
            }
            .exceptionally { e ->
                logger.error("[SCT]: Error fetching bazaar price for collection $collection: ${e.message}")
                null
            }
    }

    fun fetchData(collections: List<String>): CompletableFuture<Void> {
        return requestHelper(addGemstones(collections).joinToString(", "))
            .thenAccept { response ->
                if (response.statusCode() != 200) {
                    logger.error("[SCT]: Failed to fetch bazaar price for collections $collections, response code: ${response.statusCode()}")
                    return@thenAccept
                }

                val body = jsonInstance.decodeFromString<Map<String, Map<String, JsonElement>>>(response.body())

                for ([collectionId, typeWrapper] in body) {
                    val [type, payload] = typeWrapper.entries.firstOrNull() ?: continue
                    val data = jsonInstance.encodeToString(JsonElement.serializer(), payload)

                    when (type) {
                        "gemstone" -> GemstonePrices.setPrices(collectionId, data)
                        else -> BazaarCollectionsManager.setPricesAndRecipes(collectionId, data, type)
                    }

                    CollectionsManager.multiCollectionTypes[collectionId] = type
                }

                logger.info("[SCT]: Successfully fetched bazaar price for collection list $collections")
            }.exceptionally { e ->
                logger.error("[SCT]: Error fetching bazaar price for collections $collections: ${e.message}")
                null
            }
    }

    private fun requestHelper(collection: String) =
        ApiManager.requestAsync(
            "${ApiManager.API_URL}/bazaar",
            mapOf(
                "Authorization" to "Bearer ${TokenManager.token}",
                "X-UUID" to PlayerData.playerUUID,
                "X-COLLECTION" to collection
            )
        )

    private fun addGemstones(collections: List<String>): List<String> {
        val result = collections.toMutableList()

        if ("gemstone" in result) {
            result.remove("gemstone")
            result += listOf(
                "ruby",
                "sapphire",
                "topaz",
                "amethyst",
                "jade",
                "jasper",
                "amber",
                "opal",
                "aquamarine",
                "peridot",
                "citrine",
                "onyx"
            )
        }

        return result
    }
}