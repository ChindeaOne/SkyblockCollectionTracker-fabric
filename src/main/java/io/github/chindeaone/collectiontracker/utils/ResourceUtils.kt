package io.github.chindeaone.collectiontracker.utils

object ResourceUtils {

    fun readText(path: String): String {
        val resourcePath = path.removePrefix("/")
        val stream = requireNotNull(
            ResourceUtils::class.java.getResourceAsStream("/$resourcePath")
        ) { "Resource not found: $path" }

        return stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }
}