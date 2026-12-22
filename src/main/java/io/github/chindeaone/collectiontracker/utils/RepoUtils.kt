package io.github.chindeaone.collectiontracker.utils

import io.github.chindeaone.collectiontracker.SkyblockCollectionTracker.VERSION
import io.github.chindeaone.collectiontracker.config.categories.About
import io.github.chindeaone.collectiontracker.config.updateStream
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

object RepoUtils {

    var latestVersion: String? = null

    @Volatile
    var latestReleaseTag: String? = null

    @Volatile
    var latestBetaTag: String? = null

    @Volatile
    var latestNotes: String? = null

    @Volatile
    var latestReleaseNotes: String? = null

    @Volatile
    var latestBetaNotes: String? = null

    @Volatile
    var latestReleaseSha256: String? = null

    @Volatile
    var latestBetaSha256: String? = null

    @Serializable
    data class RepoData(
        @SerialName("latest_tag") val latestTag: String? = null,
        @SerialName("latest_beta_tag") val latestBetaTag: String? = null,
        @SerialName("latest_release_notes") val latestReleaseNotes: String? = null,
        @SerialName("latest_beta_notes") val latestBetaNotes: String? = null,
        @SerialName("latest_release_sha256") val latestReleaseSha256: String? = null,
        @SerialName("latest_beta_sha256") val latestBetaSha256: String? = null
    )

    fun parseData(data: RepoData) {
        latestReleaseTag = data.latestTag
        latestBetaTag = data.latestBetaTag
        latestReleaseNotes = data.latestReleaseNotes
        latestBetaNotes = data.latestBetaNotes
        latestReleaseSha256 = data.latestReleaseSha256?.removePrefix("sha256:")?.lowercase()
        latestBetaSha256 = data.latestBetaSha256?.removePrefix("sha256:")?.lowercase()
    }

    fun checkLatestVersion() {
        latestReleaseTag = normalizeTags(latestReleaseTag)
        latestBetaTag = normalizeTags(latestBetaTag)

        val isBeta = updateStream == About.UpdateStream.BETA

        val chosenTag = if (isBeta) latestBetaTag else latestReleaseTag
        val chosenNotes = if (isBeta) latestBetaNotes else latestReleaseNotes

        latestNotes = chosenNotes
        latestVersion = null

        if (chosenTag == null || chosenTag == VERSION) {
            return
        }

        if (compareBaseVersion(chosenTag) >= 0) {
            latestVersion = chosenTag
        }
    }

    private fun normalizeTags(tag: String?): String? {
        tag ?: return null

        var normalizedTag = tag
        if (tag.startsWith("v")) normalizedTag = tag.substring(1)

        // Remove metadata if present
        val plusIndex = normalizedTag.indexOf('+')
        if (plusIndex != -1) {
            normalizedTag = normalizedTag.substring(0, plusIndex)
        }

        return normalizedTag
    }

    private fun compareBaseVersion(v1: String?): Int {
        v1 ?: return 0

        val a = v1.substringBefore('-').split('.')
        val b = VERSION.substringBefore('-').split('.')

        for (i in 0 until 3) {
            val n1 = a.getOrNull(i)?.toIntOrNull() ?: 0
            val n2 = b.getOrNull(i)?.toIntOrNull() ?: 0
            if (n1 != n2) return n1.compareTo(n2)
        }
        return 0 // same major.minor.beta
    }
}