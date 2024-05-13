package me.matin.extracommands

import me.matin.extracommands.managers.CommandManager
import me.matin.extracommands.managers.DependencyManager
import org.bukkit.plugin.java.JavaPlugin

@Suppress("unused")
class ExtraCommands : JavaPlugin() {

    override fun onEnable() {
        DependencyManager.check(this)
        CommandManager.registerAll(this)
        logger.info("Plugin enabled.")
    }

    override fun onDisable() {
        logger.info("Plugin disabled.")
    }
}
