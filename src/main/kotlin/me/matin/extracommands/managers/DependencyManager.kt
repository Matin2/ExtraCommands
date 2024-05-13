package me.matin.extracommands.managers

import me.matin.core.managers.dependency.CheckedDepend
import me.matin.core.managers.dependency.DependencyListener
import me.matin.core.managers.dependency.DependencyManager
import org.bukkit.Bukkit
import org.bukkit.plugin.Plugin

object DependencyManager {

    private val depends = mapOf("MCore" to "1.2.8")
    private val softDepends = mapOf("Oraxen" to ">2.", "ExecutableItems" to ">6.", "MythicMobs" to ">5.")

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
        DependencyManager.checkDepends(depends) { pl, check ->
            when (check) {
                CheckedDepend.INSTALLED -> return@checkDepends
                CheckedDepend.NOT_INSTALLED -> {
                    plugin.logger.warning("$pl is required but not installed! Disabling plugin.")
                    Bukkit.getPluginManager().disablePlugin(plugin)
                }
                CheckedDepend.WRONG_VERSION -> {
                    plugin.logger.warning("Unsupported version of $pl is installed! Disabling plugin.")
                    Bukkit.getPluginManager().disablePlugin(plugin)
                }
            }
        }
        Bukkit.getPluginManager().registerEvents(DependencyListener(depends) { pl, check ->
            when (check) {
                CheckedDepend.NOT_INSTALLED -> {
                    plugin.logger.warning("$pl got disabled but is required! Disabling plugin.")
                    Bukkit.getPluginManager().disablePlugin(plugin)
                }
                else -> {}
            }
        }, plugin)
    }

    private fun checkSoftDependencies(plugin: Plugin) {
        DependencyManager.checkDepends(softDepends, plugin) { pl, check ->
            when (pl) {
                "Oraxen" -> oraxen = check.value
                "ExecutableItems" -> executableItems = check.value
                "MythicMobs" -> mythicMobs = check.value
            }
            when (check) {
                CheckedDepend.INSTALLED ->
                    plugin.logger.info("$pl is installed! Hooked into it.")
                CheckedDepend.NOT_INSTALLED ->
                    plugin.logger.info("$pl is not installed! Skipping hook.")
                CheckedDepend.WRONG_VERSION ->
                    plugin.logger.info("Unsupported version of $pl is installed! Skipping hook.")
            }
        }
    }
}