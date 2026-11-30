package io.github.chindeaone.collectiontracker.collections.prices

import com.google.gson.JsonParser

object BazaarPrices {

    enum class BazaarPriceType(private val displayName: String) {
        INSTANT_SELL("Instant Sell"),
        INSTANT_BUY("Instant Buy");

        override fun toString(): String = displayName
    }

    enum class BazaarType(private val displayName: String, val shortName: String) {
        ENCHANTED_VERSION("Enchanted", "ench"),
        SUPER_ENCHANTED_VERSION("Super Enchanted", "super ench");

        override fun toString(): String = displayName
    }

    var baseInstantBuy: Double = 0.0
    var baseInstantSell: Double = 0.0
    var enchantedInstantBuy: Double = 0.0
    var enchantedInstantSell: Double = 0.0
    var superEnchantedInstantBuy: Double = 0.0
    var superEnchantedInstantSell: Double = 0.0

    val multiBaseInstantBuy: MutableMap<String, Double> = mutableMapOf()
    val multiBaseInstantSell: MutableMap<String, Double> = mutableMapOf()
    val multiEnchantedInstantBuy: MutableMap<String, Double> = mutableMapOf()
    val multiEnchantedInstantSell: MutableMap<String, Double> = mutableMapOf()
    val multiSuperEnchantedInstantBuy: MutableMap<String, Double> = mutableMapOf()
    val multiSuperEnchantedInstantSell: MutableMap<String, Double> = mutableMapOf()

    fun setPrices(json: String, type: String) {
        val jsonObject = JsonParser.parseString(json).getAsJsonObject()

        if (type == "normal") {
            // normal: { "ITEM_ID": { "INSTANT_BUY": 25498.465, "INSTANT_SELL": 24380.9 } }
            for ((_, value) in jsonObject.entrySet()) {
                val prices = value.getAsJsonObject()
                baseInstantBuy = prices.get("INSTANT_BUY").asDouble
                baseInstantSell = prices.get("INSTANT_SELL").asDouble
                break // Should only be one item
            }
        } else if (type == "enchanted") {
            // enchanted: { "INSTANT_SELL": { "ENCHANTED_GOLD": 486.3, "ENCHANTED_GOLD_BLOCK": 83085.2 }, "INSTANT_BUY": { ... } }
            val instantSell = jsonObject.getAsJsonObject("INSTANT_SELL")
            val instantBuy = jsonObject.getAsJsonObject("INSTANT_BUY")

            val sellIterator = instantSell.entrySet().iterator()
            val buyIterator = instantBuy.entrySet().iterator()

            if (sellIterator.hasNext()) {
                enchantedInstantSell = sellIterator.next().value.asDouble
            }
            if (buyIterator.hasNext()) {
                enchantedInstantBuy = buyIterator.next().value.asDouble
            }

            if (sellIterator.hasNext()) {
                superEnchantedInstantSell = sellIterator.next().value.asDouble
            }
            if (buyIterator.hasNext()) {
                superEnchantedInstantBuy = buyIterator.next().value.asDouble
            }
        }
    }

    fun setPrices(collection: String, json: String, type: String) {
        val jsonObject = JsonParser.parseString(json).getAsJsonObject()

        if (type == "normal") {
            for ((_, value) in jsonObject.entrySet()) {
                val prices = value.getAsJsonObject()
                multiBaseInstantBuy[collection] = prices.get("INSTANT_BUY").asDouble
                multiBaseInstantSell[collection] = prices.get("INSTANT_SELL").asDouble
                break
            }
        } else if (type == "enchanted") {
            val instantSell = jsonObject.getAsJsonObject("INSTANT_SELL")
            val instantBuy = jsonObject.getAsJsonObject("INSTANT_BUY")

            val sellIterator = instantSell.entrySet().iterator()
            val buyIterator = instantBuy.entrySet().iterator()

            if (sellIterator.hasNext()) {
                multiEnchantedInstantSell[collection] = sellIterator.next().value.asDouble
            }
            if (buyIterator.hasNext()) {
                multiEnchantedInstantBuy[collection] = buyIterator.next().value.asDouble
            }

            if (sellIterator.hasNext()) {
                multiSuperEnchantedInstantSell[collection] = sellIterator.next().value.asDouble
            }
            if (buyIterator.hasNext()) {
                multiSuperEnchantedInstantBuy[collection] = buyIterator.next().value.asDouble
            }
        }
    }

    fun resetPrices() {
        baseInstantBuy = 0.0
        baseInstantSell = 0.0
        enchantedInstantBuy = 0.0
        enchantedInstantSell = 0.0
        superEnchantedInstantBuy = 0.0
        superEnchantedInstantSell = 0.0

        multiBaseInstantBuy.clear()
        multiBaseInstantSell.clear()
        multiEnchantedInstantBuy.clear()
        multiEnchantedInstantSell.clear()
        multiSuperEnchantedInstantBuy.clear()
        multiSuperEnchantedInstantSell.clear()
    }
}