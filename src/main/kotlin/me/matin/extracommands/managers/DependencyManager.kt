package me.matin.extracommands.managers

import me.matin.core.managers.dependency.DependencyManager
import org.bukkit.Bukkit
import org.bukkit.plugin.Plugin

object DependencyManager {

    var oraxen = false
    var executableItems = false
    var mythicMobs = false

    @JvmStatic
    fun check(plugin: Plugin) {
        plugin.logger.info("Checking for dependencies...")
        checkDependencies(plugin)
        checkSoftDependencies(plugin)
        plugin.logger.info("dependency check completed.")
    }

    private fun checkDependencies(plugin: Plugin) {
        val depends = setOf("MCore")
        DependencyManager(depends) { name, state ->
            when (state) {
                false -> {
                    plugin.logger.warning("$name is required but not installed! Disabling plugin.")
                    Bukkit.getPluginManager().disablePlugin(plugin)
                }
                else -> return@DependencyManager
            }
        }
    }

    private fun checkSoftDependencies(plugin: Plugin) {
        val softDepends = setOf("Oraxen", "ExecutableItems", "MythicMobs")
        DependencyManager(softDepends) { name, state ->
            when (name) {
                "Oraxen" -> oraxen = state
                "ExecutableItems" -> executableItems = state
                "MythicMobs" -> mythicMobs = state
            }
            when (state) {
                true -> plugin.logger.info("$name is installed! Hooked into it.")
                false -> plugin.logger.info("$name is not installed! Skipping hook.")
            }
        }
    }
}