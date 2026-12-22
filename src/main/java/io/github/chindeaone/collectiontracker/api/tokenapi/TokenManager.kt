package io.github.chindeaone.collectiontracker.api.tokenapi

import kotlinx.serialization.Serializable
import java.util.concurrent.CompletableFuture

object TokenManager {

    @Volatile
    var token: String? = null

    @Serializable
    data class TokenResponse(val token: String)

    fun fetchAndStoreToken(notify: Boolean = false): CompletableFuture<String?> {
        return TokenFetcher.fetchToken(notify).thenApply { fetchedToken ->
            if (fetchedToken != null) {
                token = fetchedToken
            }
            fetchedToken
        }
    }
}