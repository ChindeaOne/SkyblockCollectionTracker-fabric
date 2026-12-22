package io.github.chindeaone.collectiontracker.utils.world

import com.google.gson.JsonObject
import io.github.chindeaone.collectiontracker.config.ConfigHelper
import io.github.chindeaone.collectiontracker.config.dwarvenMetalRoutes
import io.github.chindeaone.collectiontracker.config.enableDwarvenMetalRoutes
import io.github.chindeaone.collectiontracker.config.enableMineshaftSpawnRoutes
import io.github.chindeaone.collectiontracker.config.enablePureOresRoutes
import io.github.chindeaone.collectiontracker.config.mineshaftSpawnRoutes
import io.github.chindeaone.collectiontracker.config.pureOresRoutes
import io.github.chindeaone.collectiontracker.utils.MinecraftUtils
import io.github.chindeaone.collectiontracker.utils.chat.ChatUtils
import io.github.chindeaone.collectiontracker.utils.world.IslandTracker.currentMiningIsland
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.Vec3

object WaypointsUtils {

    private val waypointCategories = mutableMapOf<String, List<Pair<String, BlockPos>>>()
    var currentCategory: String? = null
    var currentIndex = 0

    private var lastMineshaftEnabled = false
    private var lastMetalEnabled = false
    private var lastOresEnabled = false

    enum class MineshaftTypes {
        TOPA_1, TOPA_2,
        SAPP_1, SAPP_2,
        AMET_1, AMET_2,
        AMBE_1, AMBE_2,
        JADE_1, JADE_2,
        TITA_1,
        UMBE_1,
        TUNG_1,
        FAIR_1,
        LITT_L,
        RUBY_1, RUBY_2, RUBY_C,
        ONYX_1, ONYX_2, ONYX_C,
        AQUA_1, AQUA_2, AQUA_C,
        CITR_1, CITR_2, CITR_C,
        PERI_1, PERI_2, PERI_C,
        JASP_1, JASP_C,
        OPAL_1, OPAL_C;
    }

    private data class RouteState(
        val enabled: Boolean,
        val wasEnabled: Boolean,
        val disable: () -> Unit,
        val category: String
    )

    fun setWaypoints(data: JsonObject) {
        waypointCategories.clear()
        data.keySet().forEach { categoryName ->
            val obj = data.getAsJsonObject(categoryName)
            val sortedPos = obj.keySet().map { key ->
                    val pos = obj.getAsJsonObject(key)
                    val blockPos = BlockPos(
                        pos.get("x").asInt,
                        pos.get("y").asInt,
                        pos.get("z").asInt
                    )
                    Pair(key, blockPos)
                }
            waypointCategories[categoryName] = sortedPos
        }
    }

    fun selectCategory(category: String) {
        if (currentCategory == category) return
        if (waypointCategories.containsKey(category)) {
            currentCategory = category
            currentIndex = 0
        }
    }

    fun updateCurrentIndex() {
        val category = currentCategory ?: return
        val list = waypointCategories[category] ?: return
        val shouldCycle = category == pureOresRoutes.type

        while (currentIndex < list.size && isPlayerNear(list[currentIndex].second)) {
            currentIndex++

            if (shouldCycle && currentIndex >= list.size) {
                currentIndex = 0
            }
        }
    }

    fun checkConfig() {
        when {
            currentMiningIsland == "Dwarven Mines" -> checkDwarvenRoutes()
            currentMiningIsland != "Mineshaft" -> currentCategory = null
        }
    }

    fun checkDwarvenRoutes() {
        val routes = arrayOf(
            RouteState(
                enableMineshaftSpawnRoutes,
                lastMineshaftEnabled,
                { ConfigHelper.setMineshaftSpawnRoutesEnabled(false) },
                mineshaftSpawnRoutes.type
            ),
            RouteState(
                enableDwarvenMetalRoutes,
                lastMetalEnabled,
                { ConfigHelper.setDwarvenMetalRoutesEnabled(false) },
                dwarvenMetalRoutes.type
            ),
            RouteState(
                enablePureOresRoutes,
                lastOresEnabled,
                { ConfigHelper.setPureOresRoutesEnabled(false) },
                pureOresRoutes.type
            )
        )

        val enabledIndex = routes.indexOfFirst { (val enabled, val wasEnabled) ->
            enabled && !wasEnabled
        }

        if (enabledIndex != -1) {
            val otherEnabled = routes.withIndex().any { (val index, val value) ->
                index != enabledIndex && value.wasEnabled
            }

            if (otherEnabled) {
                ChatUtils.sendMessage("§cCannot enable another route. Disable the current one first.")
                routes[enabledIndex].disable()
            }
        }

        lastMineshaftEnabled = enableMineshaftSpawnRoutes
        lastMetalEnabled = enableDwarvenMetalRoutes
        lastOresEnabled = enablePureOresRoutes

        val activeRoute = routes.firstOrNull { it.enabled }

        if (activeRoute != null) {
            selectCategory(activeRoute.category)
        } else {
            currentCategory = null
            reset()
        }
    }

    private fun isPlayerNear(pos: BlockPos): Boolean {
        val player = MinecraftUtils.player ?: return false
        val targetVec = Vec3.atCenterOf(pos)
        return player.position().closerThan(targetVec, 3.0)
    }

    fun getWaypointsForCategory(category: String): List<Pair<String, BlockPos>> = waypointCategories[category] ?: emptyList()

    fun reset() {
        currentIndex = 0
    }
}