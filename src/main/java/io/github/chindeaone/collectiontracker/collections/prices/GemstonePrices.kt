package io.github.chindeaone.collectiontracker.collections.prices

import io.github.chindeaone.collectiontracker.collections.BazaarCollectionsManager
import io.github.chindeaone.collectiontracker.collections.GemstonesManager.GemstoneTier
import io.github.chindeaone.collectiontracker.utils.JsonUtils.jsonInstance
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

object GemstonePrices {
    var gemstoneInstantBuyPrices: MutableMap<String, Double> = mutableMapOf()
    var gemstoneInstantSellPrices: MutableMap<String, Double> = mutableMapOf()

    var multiGemstoneInstantBuyPrices: MutableMap<String, MutableMap<String, Double>> = mutableMapOf()
    var multiGemstoneInstantSellPrices: MutableMap<String, MutableMap<String, Double>> = mutableMapOf()

    @Serializable
    private data class GemstonePriceData(
        @SerialName("INSTANT_BUY") val instantBuy: Map<String, Double>,
        @SerialName("INSTANT_SELL") val instantSell: Map<String, Double>
    )

    fun setPrices(json: String) {
        (val instantBuy1 = instantBuy, val instantSell1 = instantSell) = jsonInstance.decodeFromString<GemstonePriceData>(json)
        gemstoneInstantBuyPrices = instantBuy1.toMutableMap()
        gemstoneInstantSellPrices = instantSell1.toMutableMap()

        BazaarCollectionsManager.hasBazaarData = true
    }

    fun setPrices(collection: String, json: String) {
        (val instantBuy1 = instantBuy, val instantSell1 = instantSell) = jsonInstance.decodeFromString<GemstonePriceData>(json)
        multiGemstoneInstantBuyPrices[collection] = instantBuy1.toMutableMap()
        multiGemstoneInstantSellPrices[collection] = instantSell1.toMutableMap()

        BazaarCollectionsManager.hasBazaarData = true
    }

    fun getInstantBuyPrice(gemstoneTier: GemstoneTier): Double = gemstoneInstantBuyPrices.getOrDefault(gemstoneTier.name, 0.0)

    fun getInstantSellPrice(gemstoneTier: GemstoneTier): Double = gemstoneInstantSellPrices.getOrDefault(gemstoneTier.name, 0.0)

    fun resetPrices() {
        gemstoneInstantBuyPrices.clear()
        gemstoneInstantSellPrices.clear()
        multiGemstoneInstantBuyPrices.clear()
        multiGemstoneInstantSellPrices.clear()
    }
}