package me.matin.extracommands.commands

import me.matin.core.libs.commandapi.CommandAPICommand
import me.matin.core.libs.commandapi.arguments.MultiLiteralArgument
import me.matin.core.libs.commandapi.arguments.PlayerArgument
import me.matin.core.libs.commandapi.executors.CommandExecutor
import me.matin.core.managers.AnimationManager
import org.bukkit.entity.Player

object AnimationCommand {

    private val swingHandCommand: CommandAPICommand = CommandAPICommand("swinghand")
        .withArguments(PlayerArgument("player"),
            MultiLiteralArgument("hand", "mainhand", "offhand"))
        .executes(CommandExecutor { _, args ->
            val player = args["player"] as Player
            val hand = (args["hand"] as String).lowercase() == "mainhand"
            AnimationManager.swingHand(player, hand)
        })

    @JvmStatic
    val command: CommandAPICommand = CommandAPICommand("animation")
        .withFullDescription("Play certain animations for someone.")
        .withPermission("me.matin.extracommands.animation")
        .withSubcommands(swingHandCommand)
}
