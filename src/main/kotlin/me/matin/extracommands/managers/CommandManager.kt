package me.matin.extracommands.managers

import me.matin.core.libs.commandapi.CommandAPICommand
import me.matin.extracommands.commands.AnimationCommand
import me.matin.extracommands.commands.BlockCommand
import me.matin.extracommands.commands.DropCommand
import me.matin.extracommands.commands.ModifyCommand

object CommandManager {

    private val commands = arrayListOf(
        AnimationCommand.command,
        BlockCommand.command,
        DropCommand.command,
        ModifyCommand.command
    )

    private val mainCommand = CommandAPICommand("extracommands")
        .withAliases("lockp", "lprotect")
        .withSubcommands(*commands.toTypedArray())

    @JvmStatic
    fun registerAll() {
        commands.add(mainCommand)
        commands.forEach { it.register("extracommands") }
    }
}