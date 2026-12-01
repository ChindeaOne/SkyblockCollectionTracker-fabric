package io.github.chindeaone.collectiontracker.utils

import com.google.gson.JsonObject
import io.github.chindeaone.collectiontracker.SkyblockCollectionTracker
import io.github.chindeaone.collectiontracker.api.serverapi.FetchVersions
import java.util.concurrent.CompletableFuture

object VersionUtils {

    val mcVersions = mutableListOf<String>()

    fun parseVersions(json: JsonObject) {
        val obj = json.getAsJsonArray("versions")
        for (element in obj) {
            val version = element.asString
            mcVersions.add(version)
        }
    }

    fun isVersionIsSupported(): CompletableFuture<Boolean> =
        FetchVersions.fetchVersions().thenApply {
            if (mcVersions.isEmpty()) return@thenApply true
            val currentVersion = SkyblockCollectionTracker.MC_VERSION
            mcVersions.any { currentVersion.startsWith(it) }
        }
}