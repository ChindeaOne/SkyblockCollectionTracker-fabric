package io.github.chindeaone.collectiontracker.collections.prices

import io.github.chindeaone.collectiontracker.utils.JsonUtils.jsonInstance
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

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

    @Serializable
    data class ItemPrices(
        @SerialName("INSTANT_BUY") val instantBuy: Double,
        @SerialName("INSTANT_SELL") val instantSell: Double
    )
    @Serializable
    data class EnchantedPrices(
        @SerialName("INSTANT_SELL") val instantSell: Map<String, Double>,
        @SerialName("INSTANT_BUY") val instantBuy: Map<String, Double>
    )

    fun setPrices(json: String, type: String) {
        when (type) {
            // normal: { "ITEM_ID": { "INSTANT_BUY": 25498.465, "INSTANT_SELL": 24380.9 } }
            "normal" -> setPrices(jsonInstance.decodeFromString<Map<String, ItemPrices>>(json))
            // enchanted: { "INSTANT_SELL": { "ENCHANTED_GOLD": 486.3, "ENCHANTED_GOLD_BLOCK": 83085.2 }, "INSTANT_BUY": { ... } }
            "enchanted" -> setPrices(jsonInstance.decodeFromString<EnchantedPrices>(json))
        }
    }
    fun setPrices(collection: String, json: String, type: String) {
        when (type) {
            "normal" -> setPrices(collection, jsonInstance.decodeFromString<Map<String, ItemPrices>>(json))
            "enchanted" -> setPrices(collection, jsonInstance.decodeFromString<EnchantedPrices>(json))
        }
    }

    fun setPrices(items: Map<String, ItemPrices>) {
        items.values.firstOrNull()?.let { (val instantBuy, val instantSell) ->
            baseInstantBuy = instantBuy
            baseInstantSell = instantSell
        }
    }

    fun setPrices(collection: String, items: Map<String, ItemPrices>) {
        items.values.firstOrNull()?.let { (val instantBuy, val instantSell) ->
            multiBaseInstantBuy[collection] = instantBuy
            multiBaseInstantSell[collection] = instantSell
        }
    }

    fun setPrices(enchanted: EnchantedPrices) {
        enchanted.instantSell.values.firstOrNull()?.let { enchantedInstantSell = it }
        enchanted.instantBuy.values.firstOrNull()?.let { enchantedInstantBuy = it }
        enchanted.instantSell.values.drop(1).firstOrNull()?.let { superEnchantedInstantSell = it }
        enchanted.instantBuy.values.drop(1).firstOrNull()?.let { superEnchantedInstantBuy = it }
    }
    fun setPrices(collection: String, enchanted: EnchantedPrices) {
        enchanted.instantSell.values.firstOrNull()?.let { multiEnchantedInstantSell[collection] = it }
        enchanted.instantBuy.values.firstOrNull()?.let { multiEnchantedInstantBuy[collection] = it }
        enchanted.instantSell.values.drop(1).firstOrNull()?.let { multiSuperEnchantedInstantSell[collection] = it }
        enchanted.instantBuy.values.drop(1).firstOrNull()?.let { multiSuperEnchantedInstantBuy[collection] = it }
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