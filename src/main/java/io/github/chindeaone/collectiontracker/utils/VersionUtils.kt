package io.github.chindeaone.collectiontracker.utils

import io.github.chindeaone.collectiontracker.SkyblockCollectionTracker.MC_VERSION
import io.github.chindeaone.collectiontracker.api.serverapi.FetchVersions
import kotlinx.serialization.Serializable
import java.util.concurrent.CompletableFuture

object VersionUtils {

    var mcVersions = mutableListOf<String>()

    @Serializable
    data class VersionData(
        val versions: List<String>
    )

    fun parseVersions(data: VersionData) {
        mcVersions = data.versions.toMutableList()
    }

    fun isVersionIsSupported(): CompletableFuture<Boolean> =
        FetchVersions.fetchVersions().thenApply {
            if (mcVersions.isEmpty()) return@thenApply true
            val currentVersion = MC_VERSION
            mcVersions.any { currentVersion.startsWith(it) }
        }
}