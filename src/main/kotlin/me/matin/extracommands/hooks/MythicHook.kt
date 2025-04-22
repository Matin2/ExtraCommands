package me.matin.extracommands.hooks

import io.lumine.mythic.bukkit.MythicBukkit
import me.matin.extracommands.commands.DropCommand.commandExecute
import me.matin.extracommands.managers.ExtraItem
import me.matin.extracommands.managers.extraItems
import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.commandapi.arguments.*
import me.matin.mcore.libs.commandapi.executors.CommandExecutor
import me.matin.mcore.libs.nbtapi.iface.ReadWriteNBT
import me.matin.mcore.managers.hook.Hook
import org.bukkit.Material
import org.bukkit.inventory.ItemStack

object MythicHook: Hook("MythicMobs", false) {
	
	override fun onCheck() {
		if (!available) return
		extraItems.addFirst(MythicItem())
	}
	
	class MythicItem: ExtraItem {
		
		override fun allIDs(): List<String> =
			MythicBukkit.inst().itemManager.itemNames.filterNotNull().map { it.lowercase() }
		
		override fun dropCommand(): CommandAPICommand = CommandAPICommand("mythicmobs")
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
				NBTCompoundArgument<ReadWriteNBT>("nbt")
			)
			.executes(CommandExecutor { _, args ->
				val id = args["id"] as String
				val amount = args["amount"] as Int
				val item = MythicBukkit.inst().itemManager.run {
					if (itemNames.contains(id)) getItemStack(id, amount) else ItemStack(Material.AIR)
				}
				commandExecute(item, args)
			})
	}
}
