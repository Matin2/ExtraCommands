package me.matin.extracommands.commands

import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.commandapi.arguments.IntegerArgument
import me.matin.mcore.libs.commandapi.arguments.MultiLiteralArgument
import me.matin.mcore.libs.commandapi.arguments.PlayerArgument
import me.matin.mcore.libs.commandapi.executors.CommandExecutor
import me.matin.mcore.libs.commandapi.kotlindsl.getValue
import me.matin.mcore.managers.PacketManager
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot

@Suppress("UNCHECKED_CAST")
object AnimationCommand {
	
	private fun swingHandCommand(): CommandAPICommand = CommandAPICommand("swinghand")
		.withArguments(
			PlayerArgument("player"),
			MultiLiteralArgument("hand", "mainhand", "offhand")
		)
		.executes(CommandExecutor { _, args ->
			val player: Player by args
			val hand: String by args
			player.swingHand(if (hand.equals("mainhand", true)) EquipmentSlot.HAND else EquipmentSlot.OFF_HAND)
		})
	
	private fun totemCommand(): CommandAPICommand = CommandAPICommand("showtotem")
		.withArguments(PlayerArgument("player"))
		.withOptionalArguments(IntegerArgument("model", 1))
		.executes(CommandExecutor { _, args ->
			val player: Player by args
			val model: Int? by args
			PacketManager.showTotem(player, model ?: 0)
		})
	
	@JvmStatic
	fun command(): CommandAPICommand = CommandAPICommand("animation")
		.withFullDescription("Play certain animations for someone.")
		.withPermission("me.matin.extracommands.animation")
		.withSubcommands(totemCommand(), swingHandCommand())
}
