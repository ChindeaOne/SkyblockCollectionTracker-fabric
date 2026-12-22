package io.github.chindeaone.collectiontracker.collections

import io.github.chindeaone.collectiontracker.collections.prices.BazaarPrices
import io.github.chindeaone.collectiontracker.collections.prices.BazaarPrices.ItemPrices
import io.github.chindeaone.collectiontracker.collections.prices.BazaarPrices.EnchantedPrices
import io.github.chindeaone.collectiontracker.collections.prices.GemstonePrices
import io.github.chindeaone.collectiontracker.utils.JsonUtils.jsonInstance
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.decodeFromJsonElement

object BazaarCollectionsManager {
    var hasBazaarData: Boolean = false

    val enchantedRecipe: MutableMap<String, Int> = mutableMapOf()
    val superEnchantedRecipe: MutableMap<String, Int> = mutableMapOf()

    val multiEnchantedRecipes: MutableMap<String, MutableMap<String, Int>> = mutableMapOf()
    val multiSuperEnchantedRecipes: MutableMap<String, MutableMap<String, Int>> = mutableMapOf()

    @Serializable
    private data class BazaarCollectionData(
        val prices: JsonElement? = null,
        val recipe: Map<String, Int>? = null
    )

    fun setPricesAndRecipes(json: String, type: String) {
        val (prices, recipe) = jsonInstance.decodeFromString<BazaarCollectionData>(json)
        if (prices == null && recipe == null) {
            BazaarPrices.setPrices(json, type)
        } else {
            applyRecipes(recipe)
            applyPrices(prices, type, collection = null)
        }

        hasBazaarData = true
    }

    fun setPricesAndRecipes(collection: String, json: String, type: String) {
        (val prices, val recipe) = jsonInstance.decodeFromString<BazaarCollectionData>(json)
        if (prices == null && recipe == null) {
            BazaarPrices.setPrices(collection, json, type) // raw shape
        } else {
            val recipeEntries = recipe.orEmpty().entries.toList()
            multiEnchantedRecipes[collection] = recipeEntries.getOrNull(0)?.let { mutableMapOf(it.key to it.value) } ?: mutableMapOf()
            multiSuperEnchantedRecipes[collection] = recipeEntries.getOrNull(1)?.let { mutableMapOf(it.key to it.value) } ?: mutableMapOf()
            applyPrices(prices, type, collection)
        }

        hasBazaarData = true
    }

    private fun applyRecipes(recipe: Map<String, Int>?) {
        val entries = recipe.orEmpty().entries.iterator()
        if (entries.hasNext()) {
            val first = entries.next()
            enchantedRecipe[first.key] = first.value
        }
        if (entries.hasNext()) {
            val second = entries.next()
            superEnchantedRecipe[second.key] = second.value
        }
    }
    private fun applyPrices(element: JsonElement?, type: String, collection: String?) {
        if (element == null) return
        when (type) {
            "normal" -> {
                val items = jsonInstance.decodeFromJsonElement<Map<String, ItemPrices>>(element)
                if (collection == null) BazaarPrices.setPrices(items)
                else BazaarPrices.setPrices(collection, items)
            }
            "enchanted" -> {
                val enchanted = jsonInstance.decodeFromJsonElement<EnchantedPrices>(element)
                if (collection == null) BazaarPrices.setPrices(enchanted)
                else BazaarPrices.setPrices(collection, enchanted)
            }
        }
    }

    fun resetBazaarData() {
        hasBazaarData = false
        enchantedRecipe.clear()
        superEnchantedRecipe.clear()
        multiEnchantedRecipes.clear()
        multiSuperEnchantedRecipes.clear()
        BazaarPrices.resetPrices()
        GemstonePrices.resetPrices()
    }
}