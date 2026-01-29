package me.matin.extracommands.commands

import dev.jorel.commandapi.kotlindsl.*
import io.papermc.paper.datacomponent.item.CustomModelData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.future.asDeferred
import kotlinx.coroutines.launch
import me.matin.extracommands.managers.ExtraCommand
import me.matin.mcore.managers.PacketManager.showTotem
import org.bukkit.entity.Player
import org.bukkit.inventory.EquipmentSlot
import java.util.concurrent.CompletableFuture

@Suppress("UNCHECKED_CAST")
class AnimationCommand(private val scope: CoroutineScope) : ExtraCommand {
	
	private fun swingHandCommand() = subcommand("swinghand") {
		asyncPlayerProfileArgument("players")
		multiLiteralArgument("hand", "mainhand", "offhand")
		anyExecutor { _, args ->
			val players: CompletableFuture<List<Player>> by args
			val hand: String by args
			scope.launch(Dispatchers.Default) {
				players.asDeferred().await().forEach {
					it.swingHand(if (hand.equals("mainhand", true)) EquipmentSlot.HAND else EquipmentSlot.OFF_HAND)
				}
			}
		}
	}
	
	@Suppress("UnstableApiUsage")
	private fun totemCommand() = subcommand("showtotem") {
		asyncPlayerProfileArgument("players")
		integerArgument("model", 1, optional = true)
		anyExecutor { _, args ->
			val players: CompletableFuture<List<Player>> by args
			val modelID: Int? by args
			scope.launch(Dispatchers.Default) {
				val model = modelID?.run { CustomModelData.customModelData().addFloat(toFloat()).build() }
				players.asDeferred().await().forEach { it.showTotem(model) }
			}
		}
	}
	
	override fun getCommand() = subcommand("animation") {
		withFullDescription("Play certain animations for someone.")
		withPermission("me.matin.extracommands.animation")
		subcommand(totemCommand())
		subcommand(swingHandCommand())
	}
}
