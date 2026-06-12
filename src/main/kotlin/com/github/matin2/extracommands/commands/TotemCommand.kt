package com.github.matin2.extracommands.commands

import com.github.matin2.extracommands.handlers.ExtraCommand
import com.github.matin2.mcore.managers.PacketManager.showTotem
import dev.jorel.commandapi.kotlindsl.*
import io.papermc.paper.datacomponent.item.CustomModelData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.future.await
import kotlinx.coroutines.launch
import org.bukkit.entity.Player
import java.util.concurrent.CompletableFuture

@Suppress("UNCHECKED_CAST")
class TotemCommand(private val scope: CoroutineScope) : ExtraCommand {
	
	@Suppress("UnstableApiUsage")
	override fun command() = subcommand("playtotem") {
		withAliases("totem")
		withFullDescription("Plays a totem animation with an optional custom model id.")
		withPermission("extracommands.playtotem")
		asyncPlayerProfileArgument("players")
		integerArgument("model", 1, optional = true)
		anyExecutor { _, args ->
			val players: CompletableFuture<List<Player>> by args
			val modelID: Int? by args
			scope.launch {
				val model = modelID?.run { CustomModelData.customModelData().addFloat(toFloat()).build() }
				players.await().forEach { it.showTotem(model) }
			}
		}
	}
}
