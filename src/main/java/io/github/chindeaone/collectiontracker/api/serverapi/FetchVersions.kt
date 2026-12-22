package io.github.chindeaone.collectiontracker.api.serverapi

import io.github.chindeaone.collectiontracker.api.ApiManager
import io.github.chindeaone.collectiontracker.utils.JsonUtils.jsonInstance
import io.github.chindeaone.collectiontracker.utils.VersionUtils
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import java.util.concurrent.CompletableFuture

object FetchVersions {

    private val logger: Logger = LogManager.getLogger(FetchVersions::class.java)

    @Volatile
    var hasVersions = false

    fun fetchVersions(): CompletableFuture<Void> {
        return ApiManager.requestAsync("${ApiManager.API_URL}/versions")
            .thenAccept { response ->
                if (response.statusCode() == 200) {
                    val data = jsonInstance.decodeFromString<VersionUtils.VersionData>(response.body())

                    VersionUtils.parseVersions(data)
                    hasVersions = true
                    logger.info("[SCT]: Successfully fetched versions data.")
                } else {
                    logger.error("[SCT]: Failed to fetch versions data. Server responded with code: ${response.statusCode()}")
                }
            }.exceptionally { e ->
                logger.error("[SCT]: Exception occurred while fetching versions data.", e)
                null
            }
    }
}