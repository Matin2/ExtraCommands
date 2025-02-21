package me.matin.extracommands.managers

import me.matin.extracommands.commands.AnimationCommand
import me.matin.extracommands.commands.BlockCommand
import me.matin.extracommands.commands.DropCommand
import me.matin.extracommands.commands.ModifyCommand
import me.matin.mcore.libs.commandapi.CommandAPI
import me.matin.mcore.libs.commandapi.CommandAPICommand
import org.bukkit.plugin.Plugin

object CommandManager {

    private fun getCommands(): ArrayList<CommandAPICommand> = arrayListOf(
        AnimationCommand.command(),
        BlockCommand.command(),
        DropCommand.command(),
        ModifyCommand.command()
    )

    private fun mainCommand() = CommandAPICommand("extracommands")
        .withAliases("lockp", "lprotect")
        .withSubcommands(*getCommands().toTypedArray())

    @JvmStatic
    fun registerAll(plugin: Plugin) {
        plugin.logger.info("Registering commands...")
        mainCommand().register(mainCommand().name)
        getCommands().forEach { it.register(mainCommand().name) }
        plugin.logger.info("Commands got registered.")
    }

    @JvmStatic
    fun unregisterAll(plugin: Plugin) {
        plugin.logger.info("Unregistering commands...")
        CommandAPI.unregister(mainCommand().name)
        getCommands().forEach { CommandAPI.unregister(it.name) }
        plugin.logger.info("Commands got unregistered.")
    }
}