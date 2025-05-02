package me.matin.extracommands.hooks

import com.ssomar.score.api.executableitems.ExecutableItemsAPI
import me.matin.extracommands.managers.CommandConfig
import me.matin.extracommands.managers.ItemHandler
import me.matin.extracommands.managers.itemHandlers
import me.matin.mcore.libs.commandapi.arguments.IntegerArgument
import me.matin.mcore.libs.commandapi.arguments.PlayerArgument
import me.matin.mcore.libs.commandapi.kotlindsl.getValue
import me.matin.mcore.managers.hook.Hook
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.*

object ExecutableItemsHook: Hook("ExecutableItems", false) {
	
	override fun onFirstCheck() {
		if (!available) return
		itemHandlers.addFirst(ExecutableItemHandler())
	}
}

class ExecutableItemHandler: ItemHandler("executableitems") {
	
	override fun allIDs(): List<String> =
		ExecutableItemsAPI.getExecutableItemsManager().executableItemIdsList.filterNotNull()
			.map { it.lowercase() }
	
	override fun getItem(id: String, amount: Int) = ItemStack.empty()
	
	@Suppress("UNCHECKED_CAST")
	override fun dropCommandConfig() = CommandConfig(IntegerArgument("usage", -1), PlayerArgument("owner")) { _, args ->
		val id: String by args
		val amount: Int by args
		val owner = args.getOptional("owner") as Optional<Player>
		val usage = args.getOptional("usage").takeUnless { it.get() as Int == -1 } as? Optional<Int> ?: Optional.empty()
		if (ExecutableItemsAPI.getExecutableItemsManager().isValidID(id)) ExecutableItemsAPI.getExecutableItemsManager()
			.getExecutableItem(id).get().buildItem(amount, usage, owner)!! else ItemStack(Material.AIR)
	}
}
