package me.matin.extracommands.managers

import me.matin.extracommands.commands.DropCommand.commandExecute
import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.commandapi.arguments.*
import me.matin.mcore.libs.commandapi.executors.CommandExecutor
import me.matin.mcore.libs.nbtapi.NBTContainer
import org.bukkit.Material
import org.bukkit.inventory.ItemStack

val extraItems: MutableList<ExtraItem> = mutableListOf(VanillaItem())

interface ExtraItem {
	
	fun allIDs(): List<String>
	
	fun dropCommand(): CommandAPICommand
}

class VanillaItem: ExtraItem {
	
	override fun allIDs(): List<String> =
		Material.entries.filter { it.isItem && !it.isLegacy }.map { it.name.lowercase() }
	
	override fun dropCommand(): CommandAPICommand = CommandAPICommand("minecraft")
		.withArguments(
			TextArgument("material").replaceSuggestions(ArgumentSuggestions.strings {
				allIDs().toTypedArray().ifEmpty { arrayOf("id") }
			}),
			IntegerArgument("amount", 1),
			LocationArgument("location", LocationType.BLOCK_POSITION),
			WorldArgument("world"),
		)
		.withOptionalArguments(
			MultiLiteralArgument("face", "north", "south", "east", "west", "up", "down", "none"),
			NBTCompoundArgument<NBTContainer>("nbt")
		)
		.executes(CommandExecutor { _, args ->
			val item = getItem(args["material"] as String, args["amount"] as Int)
			commandExecute(item, args)
		})
	
	private fun getItem(material: String, amount: Int = 1): ItemStack =
		ItemStack(Material.getMaterial(material.uppercase()) ?: Material.AIR, amount)
}