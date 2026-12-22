package com.github.matin2.extracommands.commands.placeblock

import com.github.matin2.extracommands.hooks.nexo.Nexo
import com.github.matin2.mcore.services.command.context.CommandRoot
import com.github.matin2.mcore.services.command.nested.argument.invoke
import com.mojang.brigadier.arguments.StringArgumentType
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import io.papermc.paper.registry.RegistryAccess
import io.papermc.paper.registry.RegistryKey
import kotlinx.coroutines.Dispatchers
import net.kyori.adventure.key.Key
import org.bukkit.block.data.Directional
import org.bukkit.block.data.Orientable

val blockOwners: List<BlockOwner> = [Nexo]

fun CommandRoot.blockCommand() = ["changeblock", "block"] {
	requires { realSender.hasPermission("extracommands.changeblock") }
	
	blockOwners.forEach {
		literal(it.namespace) {
			requires { it.available }
			nested {
				val id = argument("id", StringArgumentType.word()).suggests { suggestAll(it.blockIds) }
				val location = argument("location", ArgumentTypes.blockPosition())
				val world = argument("world", ArgumentTypes.world())
				executes {
					@Suppress("UnstableApiUsage") val location = location().toLocation(world())
					it.placeBlock(id(), location, location.block.direction)
				}
			}
		}
	}
	
	nested {
		val blockRegistry = RegistryAccess.registryAccess().getRegistry(RegistryKey.BLOCK)
		val id = argument("id", ArgumentTypes.key()).suggests(Dispatchers.Default) {
			suggestAll(
				blockRegistry.keyStream()
					.filter { it.namespace() == Key.MINECRAFT_NAMESPACE }
					.map { it.asMinimalString() }
					.toList()
			)
		}
		val location = argument("location", ArgumentTypes.blockPosition())
		val world = argument("world", ArgumentTypes.world())
		executes {
			@Suppress("UnstableApiUsage") val location = location().toLocation(world())
			val id = id()
			val direction = location.block.direction
			val data = blockRegistry[id]?.takeUnless { it.isAir }?.createBlockData()
				?: fail("Invalid block id: ${id.asMinimalString()}")
			if (direction != null) when (data) {
				is Orientable if direction is Axial && direction.axis in data.axes -> data.axis = direction.axis
				is Directional if direction is Facing && direction.face in data.faces -> data.facing = direction.face
			}
			location.block.blockData = data
		}
	}
}
