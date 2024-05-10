package me.matin.extracommands

import me.matin.core.managers.DependencyManager
import me.matin.extracommands.managers.CommandManager
import me.matin.extracommands.managers.SoftDependencyManager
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
        DependencyManager.checkDepends(this)
        val softDepends = SoftDependencyManager.checkSoftDepends(this, arrayOf("Oraxen", "ExecutableItems", "MythicMobs"))
        softDepends.forEach {
            when (it.key.lowercase()) {
                "oraxen" -> oraxen = true
                "executableitems" -> executableItems = true
                "mythicmobs" -> mythicMobs = true
            }
        }
        CommandManager.registerAll(this)
        logger.info("Plugin enabled.")
    }

    override fun onDisable() {
        logger.info("Plugin disabled.")
    }
}
