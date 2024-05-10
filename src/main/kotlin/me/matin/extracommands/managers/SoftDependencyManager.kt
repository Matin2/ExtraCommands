package me.matin.extracommands.managers

import me.matin.core.managers.DependencyManager
import org.bukkit.plugin.Plugin

@Suppress("UnstableApiUsage", "unused")
object SoftDependencyManager {

    @JvmStatic
    fun checkSoftDepends(plugin: Plugin, softDepends: Array<String>, info: String = "{plugin} is installed... Successfully hooked into it."): Map<String, Boolean> {
        val map = HashMap<String, Boolean>()
        softDepends.forEach {
            if (DependencyManager.isPluginInstalled(it)) {
                map[it] = true
                if (info.isNotBlank()) {
                    val log = info.replace("{plugin}", it)
                    plugin.logger.info(log)
                }
            } else map[it] = false
        }
        return map
    }

    @JvmStatic
    fun checkSoftDepends(plugin: Plugin, info: String = "{plugin} is installed... Successfully hooked into it."): Map<String, Boolean> {
        val map = HashMap<String, Boolean>()
        plugin.pluginMeta.pluginSoftDependencies.forEach {
            if (DependencyManager.isPluginInstalled(it)) {
                map[it] = true
                val log = info.replace("{plugin}", it)
                plugin.logger.info(log)
            } else map[it] = false
        }
        return map
    }
}