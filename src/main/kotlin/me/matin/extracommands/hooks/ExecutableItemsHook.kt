package me.matin.extracommands.hooks

import com.ssomar.score.api.executableitems.ExecutableItemsAPI
import me.matin.extracommands.commands.DropCommand
import me.matin.extracommands.managers.CustomItems
import me.matin.extracommands.managers.customItems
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
		customItems.addFirst(Items())
	}
	
	class Items: CustomItems {
		
		override fun allIDs(): List<String> =
			ExecutableItemsAPI.getExecutableItemsManager().executableItemIdsList.filterNotNull()
				.map { it.lowercase() }
		
		@Suppress("UNCHECKED_CAST")
		override fun dropCommand() = DropCommand.Command(
			"executableitems",
			this,
			IntegerArgument("usage", -1),
			PlayerArgument("owner")
		) {
			val owner = it.getOptional("owner") as Optional<Player>
			var usage = it.getOptional("usage") as Optional<Int>
			if (usage.get() == -1) usage = Optional.empty()
			val id: String by it
			val amount: Int by it
			if (ExecutableItemsAPI.getExecutableItemsManager().isValidID(id))
				ExecutableItemsAPI.getExecutableItemsManager().getExecutableItem(id).get()
					.buildItem(amount, usage, owner) else ItemStack(Material.AIR)
		}
	}
}
