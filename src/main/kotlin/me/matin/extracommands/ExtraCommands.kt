package me.matin.extracommands

import me.matin.core.managers.DependencyManager
import me.matin.extracommands.managers.CommandManager
import org.bukkit.plugin.java.JavaPlugin

@Suppress("unused")
class ExtraCommands : JavaPlugin() {

    companion object {
        @JvmStatic
        var oraxen = false
        @JvmStatic
        var executableItems = false
        @JvmStatic
        var mythicMobs = false
    }

    override fun onEnable() {
        val depends = mapOf("MCore" to "1.2.7\\1.2.8")
        DependencyManager.checkDepends(depends) { plugin, installed ->
            if (installed) return@checkDepends
            logger.warning("$plugin is not installed! Disabling plugin.")

        }
        val softDepends = mapOf(
            "Oraxen" to ">2.",
            "ExecutableItems" to ">4.",
            "MythicMobs" to ">5.4.\\>5.5.\\>5.6.\\>5.7.")
        DependencyManager.checkDepends(softDepends) { plugin, installed ->
            when (plugin) {
                "Oraxen" -> oraxen = installed
                "ExecutableItems" -> executableItems = installed
                "MythicMobs" -> mythicMobs = installed
            }
            if (installed) logger.info("Hooked to $plugin.")
        }
        CommandManager.registerAll(this)
        logger.info("Plugin enabled.")
    }

    override fun onDisable() {
        logger.info("Plugin disabled.")
    }
}
