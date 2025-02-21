package me.matin.extracommands.commands

import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.commandapi.arguments.IntegerArgument
import me.matin.mcore.libs.commandapi.arguments.MultiLiteralArgument
import me.matin.mcore.libs.commandapi.arguments.PlayerArgument
import me.matin.mcore.libs.commandapi.executors.CommandExecutor
import me.matin.mcore.managers.PacketManager
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import java.util.*
import kotlin.jvm.optionals.getOrNull

@Suppress("UNCHECKED_CAST")
object AnimationCommand {
	
	private fun swingHandCommand(): CommandAPICommand = CommandAPICommand("swinghand")
		.withArguments(
			PlayerArgument("player"),
			MultiLiteralArgument("hand", "mainhand", "offhand")
		)
		.executes(CommandExecutor { _, args ->
			val player = args["player"] as Player
			val hand = (args["hand"] as String).equals("mainhand", ignoreCase = true)
			player.swingHand(if (hand) EquipmentSlot.HAND else EquipmentSlot.OFF_HAND)
		})
	
	private fun totemCommand(): CommandAPICommand = CommandAPICommand("showtotem")
		.withArguments(PlayerArgument("player"))
		.withOptionalArguments(IntegerArgument("model", 1))
		.executes(CommandExecutor { _, args ->
			val player = args["player"] as Player
			val model = args.getOptional("model") as Optional<Int>
			PacketManager.showTotem(player, model.getOrNull() ?: 0)
		})
	
	@JvmStatic
	fun command(): CommandAPICommand = CommandAPICommand("animation")
		.withFullDescription("Play certain animations for someone.")
		.withPermission("me.matin.extracommands.animation")
		.withSubcommands(totemCommand(), swingHandCommand())
}
