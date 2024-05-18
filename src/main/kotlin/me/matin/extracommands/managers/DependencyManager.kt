package me.matin.extracommands.managers

import me.matin.core.managers.dependency.DependencyListener
import me.matin.core.managers.dependency.DependencyManager
import me.matin.core.managers.dependency.DependencyState
import org.bukkit.Bukkit
import org.bukkit.plugin.Plugin

object DependencyManager {

    @JvmStatic
    var oraxen = false
    @JvmStatic
    var executableItems = false
    @JvmStatic
    var mythicMobs = false

    @JvmStatic
    fun check(plugin: Plugin) {
        checkDependencies(plugin)
        checkSoftDependencies(plugin)
    }

    private fun checkDependencies(plugin: Plugin) {
        val depends = mapOf("MCore" to "1.2.8")
        DependencyManager.checkDepends(depends) { name, state ->
            when (state) {
                DependencyState.INSTALLED -> return@checkDepends
                DependencyState.NOT_INSTALLED -> {
                    plugin.logger.warning("$name is required but not installed! Disabling plugin.")
                    Bukkit.getPluginManager().disablePlugin(plugin)
                }
                DependencyState.WRONG_VERSION -> {
                    plugin.logger.warning("Unsupported version of $name is installed! Disabling plugin.")
                    Bukkit.getPluginManager().disablePlugin(plugin)
                }
            }
        }
        Bukkit.getPluginManager().registerEvents(DependencyListener(depends) { name, state ->
            when (state) {
                DependencyState.NOT_INSTALLED -> {
                    plugin.logger.warning("$name got disabled but is required! Disabling plugin.")
                    Bukkit.getPluginManager().disablePlugin(plugin)
                }
                else -> {}
            }
        }, plugin)
    }

    private fun checkSoftDependencies(plugin: Plugin) {
        val softDepends = mapOf("Oraxen" to ">2.", "ExecutableItems" to ">6.", "MythicMobs" to ">5.")
        DependencyManager.checkDepends(softDepends, plugin) { name, state ->
            when (name) {
                "Oraxen" -> oraxen = state.value
                "ExecutableItems" -> executableItems = state.value
                "MythicMobs" -> mythicMobs = state.value
            }
            when (state) {
                DependencyState.INSTALLED ->
                    plugin.logger.info("$name is installed! Hooked into it.")
                DependencyState.NOT_INSTALLED ->
                    plugin.logger.info("$name is not installed! Skipping hook.")
                DependencyState.WRONG_VERSION ->
                    plugin.logger.info("Unsupported version of $name is installed! Skipping hook.")
            }
        }
    }
}