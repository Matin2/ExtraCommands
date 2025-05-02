package me.matin.extracommands.commands

import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.commandapi.StringTooltip
import me.matin.mcore.libs.commandapi.arguments.*
import me.matin.mcore.libs.commandapi.executors.CommandExecutor
import me.matin.mcore.libs.commandapi.kotlindsl.getValue
import org.bukkit.entity.Player
import org.bukkit.inventory.meta.Damageable

object ModifyCommand {
	
	@JvmStatic
	fun command(): CommandAPICommand = CommandAPICommand("modifyitem")
		.withAliases("modify")
		.withFullDescription("Modify durability/amount of an item in a player's inventory.")
		.withPermission("me.matin.extracommands.modify")
		.withArguments(
			MultiLiteralArgument("type", "amount", "durability").replaceSuggestions(
				ArgumentSuggestions.stringsWithTooltips(
					StringTooltip.ofString("amount", "Modify the amount of the item."),
					StringTooltip.ofString("durability", "Modify the durability of the item."),
				)
			),
			PlayerArgument("player"),
			TextArgument("slots").replaceSuggestions(ArgumentSuggestions.stringsWithTooltipsCollection {
				buildList {
					val player: Player by it.previousArgs
					val addSuggestion: (String, Int) -> Unit = { name, slot ->
						if (name !in it.currentArg) add(StringTooltip.ofString("${it.currentArg},$name", "slot: $slot"))
					}
					addSuggestion("mainhand", player.inventory.heldItemSlot)
					addSuggestion("offhand", 40)
					addSuggestion("helmet", 39)
					addSuggestion("chestplate", 38)
					addSuggestion("leggings", 37)
					addSuggestion("boots", 36)
				}
			}),
			MultiLiteralArgument("modification", "set", "add", "take"),
			IntegerArgument("amount", 1),
		)
		.executes(CommandExecutor { _, args ->
			val type: String by args
			val player: Player by args
			val slotsString: String by args
			val amount: Int by args
			val modification: String by args
			val slots = slotsString.split(',').mapNotNull { it.toIntOrNull() ?: equipmentSlot(player, it) }
			when (type) {
				"amount" -> slots.forEach { modifyAmount(player, it, amount, modification) }
				"durability" -> slots.forEach { modifyDurability(player, it, amount, modification) }
			}
		})
	
	private fun modifyAmount(player: Player, slot: Int, amount: Int, type: String) {
		val item = player.inventory.getItem(slot) ?: return
		val maxAmount = if (item.itemMeta.hasMaxStackSize()) item.itemMeta.maxStackSize else return
		when (type) {
			"set" -> item.amount = amount
			"add" -> item.amount += amount
			"take" -> item.amount -= amount
		}
		item.amount.coerceAtMost(maxAmount)
		player.inventory.setItem(slot, item)
	}
	
	private fun modifyDurability(player: Player, slot: Int, amount: Int, type: String) {
		val item = player.inventory.getItem(slot) ?: return
		val meta = if (item.hasItemMeta()) item.itemMeta!! else return
		if (meta !is Damageable) return
		val maxDamage = if (meta.hasMaxDamage()) meta.maxDamage else return
		when (type) {
			"set" -> meta.damage = maxDamage - amount
			"add" -> meta.damage += amount
			"take" -> meta.damage -= amount
		}
		meta.damage.coerceAtMost(maxDamage)
		player.inventory.setItem(slot, item.apply { itemMeta = meta })
	}
	
	private fun equipmentSlot(player: Player, slot: String) = when (slot) {
		"mainhand" -> player.inventory.heldItemSlot
		"offhand" -> 40
		"helmet" -> 36
		"chestplate" -> 37
		"leggings" -> 38
		"boots" -> 39
		else -> null
	}
}
