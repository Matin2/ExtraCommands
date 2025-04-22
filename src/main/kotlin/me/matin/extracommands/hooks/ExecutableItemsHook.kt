package me.matin.extracommands.hooks

import com.ssomar.score.api.executableitems.ExecutableItemsAPI
import me.matin.extracommands.commands.DropCommand.commandExecute
import me.matin.extracommands.managers.ExtraItem
import me.matin.extracommands.managers.extraItems
import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.commandapi.arguments.*
import me.matin.mcore.libs.commandapi.executors.CommandExecutor
import me.matin.mcore.libs.nbtapi.NBTContainer
import me.matin.mcore.managers.hook.Hook
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.*

object ExecutableItemsHook: Hook("ExecutableItems", false) {
	
	override fun onCheck() {
		if (!available) return
		extraItems.addFirst(ExecutableItem())
	}
	
	class ExecutableItem: ExtraItem {
		
		override fun allIDs(): List<String> =
			ExecutableItemsAPI.getExecutableItemsManager().executableItemIdsList.filterNotNull()
				.map { it.lowercase() }
		
		@Suppress("UNCHECKED_CAST")
		override fun dropCommand(): CommandAPICommand = CommandAPICommand("executableitems")
			.withArguments(
				TextArgument("id").replaceSuggestions(ArgumentSuggestions.strings {
					allIDs().toTypedArray().ifEmpty { arrayOf("id") }
				}),
				IntegerArgument("amount", 1),
				LocationArgument("location", LocationType.BLOCK_POSITION),
				WorldArgument("world"),
			)
			.withOptionalArguments(
				MultiLiteralArgument("face", "north", "south", "east", "west", "up", "down", "none"),
				NBTCompoundArgument<NBTContainer>("nbt"),
				IntegerArgument("usage", -1),
				PlayerArgument("owner")
			)
			.executes(CommandExecutor { _, args ->
				val owner = args.getOptional("owner") as Optional<Player>
				var usage = args.getOptional("usage") as Optional<Int>
				if (usage.get() == -1) usage = Optional.empty()
				val id = args["id"] as String
				val amount = args["amount"] as Int
				val item = if (ExecutableItemsAPI.getExecutableItemsManager().isValidID(id))
					ExecutableItemsAPI.getExecutableItemsManager().getExecutableItem(id).get()
						.buildItem(amount, usage, owner) else ItemStack(Material.AIR)
				commandExecute(item, args)
			})
	}
}
