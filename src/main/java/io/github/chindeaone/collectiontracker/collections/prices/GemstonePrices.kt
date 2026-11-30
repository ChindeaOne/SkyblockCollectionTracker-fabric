package io.github.chindeaone.collectiontracker.collections.prices

import com.google.gson.JsonParser
import io.github.chindeaone.collectiontracker.collections.BazaarCollectionsManager
import io.github.chindeaone.collectiontracker.collections.GemstonesManager.GemstoneTier

object GemstonePrices {
    var gemstoneInstantBuyPrices: MutableMap<String, Double> = mutableMapOf()
    var gemstoneInstantSellPrices: MutableMap<String, Double> = mutableMapOf()

    var multiGemstoneInstantBuyPrices: MutableMap<String, MutableMap<String, Double>> = mutableMapOf()
    var multiGemstoneInstantSellPrices: MutableMap<String, MutableMap<String, Double>> = mutableMapOf()

    fun setPrices(json: String) {
        val jsonObject = JsonParser.parseString(json).getAsJsonObject()
        val instantSell = jsonObject.getAsJsonObject("INSTANT_SELL")
        val instantBuy = jsonObject.getAsJsonObject("INSTANT_BUY")

        for ((key, value) in instantSell.entrySet()) {
            gemstoneInstantSellPrices[key] = value.asDouble
        }

        for ((key, value) in instantBuy.entrySet()) {
            gemstoneInstantBuyPrices[key] = value.asDouble
        }

        BazaarCollectionsManager.hasBazaarData = true
    }

    fun setPrices(collection: String, json: String) {
        val jsonObject = JsonParser.parseString(json).getAsJsonObject()
        val instantSell = jsonObject.getAsJsonObject("INSTANT_SELL")
        val instantBuy = jsonObject.getAsJsonObject("INSTANT_BUY")

        val sellPrices: MutableMap<String, Double> = mutableMapOf()
        for ((key, value) in instantSell.entrySet()) {
            sellPrices[key] = value.asDouble
        }
        multiGemstoneInstantSellPrices[collection] = sellPrices

        val buyPrices: MutableMap<String, Double> = mutableMapOf()
        for ((key, value) in instantBuy.entrySet()) {
            buyPrices[key] = value.asDouble
        }
        multiGemstoneInstantBuyPrices[collection] = buyPrices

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