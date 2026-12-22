package io.github.chindeaone.collectiontracker.api.tokenapi

import io.github.chindeaone.collectiontracker.api.ApiManager
import io.github.chindeaone.collectiontracker.utils.JsonUtils.jsonInstance
import io.github.chindeaone.collectiontracker.utils.PlayerData
import io.github.chindeaone.collectiontracker.utils.chat.ChatUtils.sendMessage
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import java.util.concurrent.CompletableFuture

object TokenFetcher {

    private val logger: Logger = LogManager.getLogger(TokenFetcher::class.java)

    fun fetchToken(notify: Boolean): CompletableFuture<String?> {
        return try {
            val serverId = ApiManager.serverId
            if (serverId == null) {
                logger.error("[SCT]: Mojang authentication was not completed.")
                return CompletableFuture.completedFuture(null)
            }

            val headers = mapOf(
                "X-UUID" to PlayerData.playerUUID,
                "X-NAME" to PlayerData.playerName,
                "X-SERVER-ID" to serverId
            )

            ApiManager.requestAsync("${ApiManager.API_URL}/token", headers)
                .thenApply { response ->
                    if (response.statusCode() != 200) {
                        logger.error("[SCT]: Failed to fetch token, response code: ${response.statusCode()}")

                        if (notify) {
                            sendMessage("§cFailed to fetch token.")
                        }

                        null
                    } else {
                        val data = jsonInstance.decodeFromString<TokenManager.TokenResponse>(response.body())

                        logger.info("[SCT]: Successfully fetched token")
                        if (notify) {
                            sendMessage("§aSuccessfully fetched a new token.")
                        }

                        data.token
                    }
                }.exceptionally { e ->
                    logger.error("[SCT]: Failed to fetch token", e)
                    null
                }
        } catch (e: Exception) {
            logger.error("[SCT]: Failed to fetch token", e)
            return CompletableFuture.completedFuture(null)
        }
    }
}
