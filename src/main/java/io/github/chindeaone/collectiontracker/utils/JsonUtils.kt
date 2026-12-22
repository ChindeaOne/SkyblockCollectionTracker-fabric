package io.github.chindeaone.collectiontracker.utils

import kotlinx.serialization.json.Json

object JsonUtils {

    val jsonInstance: Json = Json { ignoreUnknownKeys = true }
}