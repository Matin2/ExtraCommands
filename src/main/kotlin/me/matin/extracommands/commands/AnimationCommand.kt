package me.matin.extracommands.commands

import me.matin.core.libs.commandapi.CommandAPICommand
import me.matin.core.libs.commandapi.arguments.IntegerArgument
import me.matin.core.libs.commandapi.arguments.MultiLiteralArgument
import me.matin.core.libs.commandapi.arguments.PlayerArgument
import me.matin.core.libs.commandapi.executors.CommandExecutor
import me.matin.core.managers.packet.PacketManager
import org.bukkit.entity.Player
import java.util.Optional

@Suppress("UNCHECKED_CAST")
object AnimationCommand {

    private fun swingHandCommand(): CommandAPICommand = CommandAPICommand("swinghand")
        .withArguments(PlayerArgument("player"),
            MultiLiteralArgument("hand", "mainhand", "offhand"))
        .executes(CommandExecutor { _, args ->
            val player = args["player"] as Player
            val hand = (args["hand"] as String).lowercase() == "mainhand"
            PacketManager.swingHand(player, hand)
        })

    private fun totemCommand(): CommandAPICommand = CommandAPICommand("showtotem")
        .withArguments(PlayerArgument("player"))
        .withOptionalArguments(IntegerArgument("model", 1))
        .executes(CommandExecutor { _, args ->
            val player = args["player"] as Player
            val model = args.getOptional("model") as Optional<Int>
            PacketManager.showTotem(player, model.orElse(null))
        })

    @JvmStatic
    fun command(): CommandAPICommand = CommandAPICommand("animation")
        .withFullDescription("Play certain animations for someone.")
        .withPermission("me.matin.extracommands.animation")
        .withSubcommands(totemCommand(), swingHandCommand())
}
