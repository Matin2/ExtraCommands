package com.github.matin2.extracommands.commands.dropitem

import com.github.matin2.extracommands.hooks.CraftEngine
import com.github.matin2.extracommands.hooks.Mythic
import com.github.matin2.extracommands.hooks.nexo.Nexo
import com.github.matin2.extracommands.hooks.ssomar.ExecutableItems
import com.github.matin2.mcore.services.command.context.CommandRoot
import com.github.matin2.mcore.services.command.nested.argument.invoke
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import io.papermc.paper.registry.RegistryAccess
import io.papermc.paper.registry.RegistryKey
import kotlinx.coroutines.Dispatchers
import net.kyori.adventure.key.Key

private val itemOwners: List<ItemOwner> = [CraftEngine, Mythic, ExecutableItems, Nexo]

fun CommandRoot.dropCommand() = ["dropitem", "drop"] {
	requires { realSender.hasPermission("extracommands.dropitem") }
	
	itemOwners.forEach {
		literal(it.namespace) {
			requires { it.available }
			nested { with(it) { dropItemCommand() } }
		}
	}
	
	nested {
		val itemRegistry = RegistryAccess.registryAccess().getRegistry(RegistryKey.ITEM)
		val id = argument("id", ArgumentTypes.key()).suggests(Dispatchers.Default) {
			suggestAll(
				itemRegistry.keyStream()
					.filter { it.namespace() == Key.MINECRAFT_NAMESPACE }
					.map { it.asMinimalString() }
					.toList()
			)
		}
		val args = DropCommandArgs()
		executes {
			val id = id()
			val item = itemRegistry[id()]?.createItemStack(args.amount())
				?: fail("Invalid item id: ${id.asMinimalString()}")
			args.location().run { world.dropItemNaturally(this, item) }
		}
	}
}
