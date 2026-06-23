package com.github.matin2.extracommands.commands

import com.github.matin2.extracommands.handlers.ExtraCommand
import com.github.matin2.mcore.managers.PacketManager.showTotem
import com.github.matin2.mcore.managers.hook.HooksHandler
import dev.jorel.commandapi.kotlindsl.*
import io.papermc.paper.datacomponent.item.CustomModelData
import org.bukkit.entity.Player

class TotemCommand(hooksHandler: HooksHandler) : ExtraCommand {
	
	private val enabled by hooksHandler.bind("PacketEvents")
	
	@Suppress("UnstableApiUsage")
	override fun command() = subcommand("playtotem") {
		withRequirement { enabled }
		withAliases("totem")
		withFullDescription("Plays a totem animation with an optional custom model id.")
		withPermission("extracommands.playtotem")
		entitySelectorArgumentManyPlayers("players", allowEmpty = false)
		floatArgument("model", optional = true)
		anyExecutor { _, args ->
			val players: List<Player> by args
			val model = CustomModelData.customModelData().addFloat(args["model"] as Float).build()
			players.forEach { it.showTotem(model) }
		}
	}
}
