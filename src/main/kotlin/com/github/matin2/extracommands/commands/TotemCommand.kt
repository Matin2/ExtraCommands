package com.github.matin2.extracommands.commands

import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.extracommands.hooks.PacketEvents
import com.github.matin2.mcore.services.PacketService.showTotem
import com.github.matin2.mcore.services.command.context.CommandRoot
import com.github.matin2.mcore.services.command.nested.argument.invoke
import com.mojang.brigadier.arguments.FloatArgumentType
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import io.papermc.paper.datacomponent.item.CustomModelData
import org.koin.core.component.get

context(root: CommandRoot)
fun ExtraCommands.totemCommand() = root.literal("playtotem", "totem") {
	requires { get<PacketEvents>().hooked && realSender.hasPermission("extracommands.playtotem") }
	nested {
		val players = argument("players", ArgumentTypes.players())
		val model = argument.optional("model", FloatArgumentType.floatArg())
		executes {
			val model = model()?.let { CustomModelData.customModelData().addFloat(it).build() }
			players().forEach { it.showTotem(model) }
		}
	}
}
