package io.github.chindeaone.collectiontracker.collections.prices

object NpcPrices {
    val collectionPrices: MutableMap<String, Double> = mutableMapOf()

    fun getNpcPrice(collection: String): Double = collectionPrices.getOrDefault(collection, -1.0)
}