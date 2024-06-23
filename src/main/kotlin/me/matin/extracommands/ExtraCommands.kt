package me.matin.extracommands

import me.matin.extracommands.managers.CommandManager
import me.matin.extracommands.managers.DependencyManager
import org.bukkit.plugin.java.JavaPlugin
import kotlin.system.measureTimeMillis

@Suppress("unused")
class ExtraCommands : JavaPlugin() {

    override fun onEnable() {
        val time = measureTimeMillis {
            DependencyManager.check(this)
            CommandManager.registerAll(this)
        }
        logger.info("Plugin enabled in ${time}ms.")
    }

    override fun onDisable() {
        val time = measureTimeMillis {
            CommandManager.unregisterAll(this)
        }
        logger.info("Plugin disabled in ${time}ms.")
    }
}
