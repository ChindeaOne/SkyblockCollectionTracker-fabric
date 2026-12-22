package io.github.chindeaone.collectiontracker.updater

import io.github.chindeaone.collectiontracker.SkyblockCollectionTracker
import io.github.chindeaone.collectiontracker.api.ApiManager.HTTP_CLIENT
import io.github.chindeaone.collectiontracker.api.ApiManager.agent
import io.github.chindeaone.collectiontracker.utils.JsonUtils.jsonInstance
import io.github.chindeaone.collectiontracker.utils.RepoUtils
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import java.net.URI
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.time.Duration

object ModrinthData {
    private val logger: Logger = LogManager.getLogger(ModrinthData::class.java)
    private const val MODRINTH_API = "https://api.modrinth.com/v2/project/sct/version"

    @Serializable
    private data class ModrinthVersion(
        @SerialName("version_number") val versionNumber: String? = null
    )

    fun getModLink(): String? {
        val mcVersion = SkyblockCollectionTracker.MC_VERSION
        val modVersion = RepoUtils.latestVersion ?: return null

        return try {

            val queryParams = listOf(
                "loaders=fabric",
                "game_versions=$mcVersion",
                "version=$modVersion"
            ).joinToString("&")

            val url = "$MODRINTH_API?$queryParams"

            val request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(5))
                .header("User-Agent", agent)
                .header("Accept", "application/json")
                .GET()
                .build()

            val response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))

            if (response.statusCode() != 200) {
                logger.warn("[SCT]: Modrinth API returned status code ${response.statusCode()}")
                return null
            }

            val versions = jsonInstance.decodeFromString<List<ModrinthVersion>>(response.body())
            if (versions.isEmpty()) {
                logger.warn("[SCT]: No versions found on Modrinth for mc=$mcVersion, mod=$modVersion")
                return null
            }

            val versionNumber = versions.first().versionNumber
            if (versionNumber == null) {
                logger.warn("[SCT]: `version_number` missing in Modrinth version object")
                return null
            }

            val versionPageUrl = "https://modrinth.com/mod/sct/version/$versionNumber"

            logger.info("[SCT]: Found mod version page: $versionPageUrl")
            versionPageUrl

        } catch (e: Exception) {
            logger.error("[SCT]: Failed to fetch mod link from Modrinth", e)
            null
        }
    }
}