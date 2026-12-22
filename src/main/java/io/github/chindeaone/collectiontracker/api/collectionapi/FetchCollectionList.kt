package io.github.chindeaone.collectiontracker.api.collectionapi

import io.github.chindeaone.collectiontracker.api.ApiManager
import io.github.chindeaone.collectiontracker.collections.CollectionsManager
import io.github.chindeaone.collectiontracker.utils.JsonUtils.jsonInstance
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import java.util.LinkedHashSet

object FetchCollectionList {

    private val logger: Logger = LogManager.getLogger(FetchCollectionList::class.java)
    @Volatile
    var hasCollectionList: Boolean = false

    fun fetchCollectionList() {
        ApiManager.requestAsync("${ApiManager.API_URL}/collections")
            .thenAccept { response ->
                if (response.statusCode() == 200) {
                    val data = jsonInstance.decodeFromString<Map<String, List<String>>>(response.body())

                    data.forEach { [category, items] ->
                        CollectionsManager.collections[category] = LinkedHashSet(items)
                    }

                    hasCollectionList = true
                    logger.info("[SCT]: Successfully received the collection list.")
                } else {
                    logger.error("[SCT]: Failed to fetch collection list. HTTP ${response.statusCode()}")
                }
            }.exceptionally { e ->
                logger.error("[SCT]: Error while receiving the collection list", e)
                null
            }
    }
}