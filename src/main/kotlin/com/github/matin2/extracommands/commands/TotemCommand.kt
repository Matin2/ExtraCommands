package com.github.matin2.extracommands.commands

import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.extracommands.hooks.PacketEvents
import com.github.matin2.mcore.services.PacketService.showTotem
import dev.jorel.commandapi.CommandAPICommand
import dev.jorel.commandapi.kotlindsl.*
import io.papermc.paper.datacomponent.item.CustomModelData
import org.bukkit.entity.Player
import org.koin.core.component.get

@Suppress("UnstableApiUsage")
context(parentCommand: CommandAPICommand)
fun ExtraCommands.totemCommand() = parentCommand.subcommand("playtotem") {
	withRequirement { get<PacketEvents>().hooked }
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
