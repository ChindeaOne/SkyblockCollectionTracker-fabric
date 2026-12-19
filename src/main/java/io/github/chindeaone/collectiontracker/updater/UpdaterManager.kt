package io.github.chindeaone.collectiontracker.updater

import io.github.chindeaone.collectiontracker.SkyblockCollectionTracker
import io.github.chindeaone.collectiontracker.config.categories.About
import io.github.chindeaone.collectiontracker.config.updateStream
import io.github.chindeaone.collectiontracker.utils.RepoUtils
import io.github.chindeaone.modrinthautoupdater.UpdateContext
import io.github.chindeaone.modrinthautoupdater.UpdateSetup
import io.github.chindeaone.modrinthautoupdater.UpdateTarget
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import java.security.MessageDigest
import java.util.concurrent.CompletableFuture

object UpdaterManager {

    private var activePromise: CompletableFuture<*>? = null
    private var potentialUpdate: UpdateSetup? = null
    private val version = SkyblockCollectionTracker.MC_VERSION
    private val logger: Logger = LogManager.getLogger(UpdaterManager::class.java)

    private val context = UpdateContext(
        SkyblockCollectionTracker.NAMESPACE,
        version,
        SkyblockCollectionTracker.VERSION,
        "none",
        SkyblockCollectionTracker.MODID,
        UpdateTarget.deleteAndSaveInTheSameFolder(UpdaterManager::class.java)
    )

    init {
        context.cleanup()
    }

    private fun setUpdateStream(): String {
        val currentStream = updateStream
        return when (currentStream) {
            About.UpdateStream.RELEASE -> "release"
            About.UpdateStream.BETA -> "beta"
            else -> "none"
        }
    }

    fun update() {
        val stream = setUpdateStream()
        context.setStream(stream)
        activePromise = context.checkUpdate().thenAcceptAsync {update ->
            if (update == null) {
                logger.info("[SCT]: No compatible Modrinth update found for Minecraft $version.")
                return@thenAcceptAsync
            }
            potentialUpdate = update
            queueUpdate()
        }
    }

    private fun queueUpdate() {
        val update = potentialUpdate ?: return

        activePromise = CompletableFuture.supplyAsync {
            update.prepareUpdate()
        }.thenAcceptAsync {
            if (!verifyUpdate(update)) return@thenAcceptAsync
            update.executeUpdater()
        }
    }

    private fun verifyUpdate(update: UpdateSetup): Boolean {
        val expectedSha256 = if (updateStream == About.UpdateStream.RELEASE) {
            RepoUtils.latestReleaseSha256
        } else {
            RepoUtils.latestBetaSha256
        }

        if (expectedSha256 == null) {
            logger.error("[SCT]: No SHA-256 digest provided for this update. Won't update :(")
            return false
        }

        val actualSha256 = try {
            val digest = MessageDigest.getInstance("SHA-256")
            update.tempJarFile.inputStream().use { input ->
                val buffer = ByteArray(8192)
                var read = input.read(buffer)
                while (read != -1) {
                    digest.update(buffer, 0, read)
                    read = input.read(buffer)
                }
            }
            digest.digest().joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            logger.error("[SCT]: Failed to compute SHA-256 digest for the downloaded update.", e)
            return false
        }

        if (!actualSha256.equals(expectedSha256, ignoreCase = true)) {
            logger.error("[SCT]: SHA-256 mismatch. Expected $expectedSha256, but got $actualSha256. Won't update :(")
            return false
        }

        logger.info("[SCT]: Update verified (SHA-256 $actualSha256). Updated queued.")
        return true
    }
}