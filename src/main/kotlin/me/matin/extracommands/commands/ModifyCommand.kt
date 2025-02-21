package me.matin.extracommands.commands

import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.commandapi.arguments.*
import me.matin.mcore.libs.commandapi.executors.CommandExecutor
import org.bukkit.entity.Player
import org.bukkit.inventory.meta.Damageable

object ModifyCommand {
	
	@JvmStatic
	fun command(): CommandAPICommand = CommandAPICommand("modifyitem")
		.withAliases("modify")
		.withFullDescription("Modify durability/amount of an item in a player's inventory.")
		.withPermission("me.matin.extracommands.modify")
		.withArguments(
			MultiLiteralArgument("type", "amount", "durability"),
			PlayerArgument("player"),
			TextArgument("slots").replaceSuggestions(ArgumentSuggestions.strings {
				arrayOf("mainhand", "offhand", "helmet", "chestplate", "leggings", "boots")
			}),
			MultiLiteralArgument("modification", "set", "add", "take"),
			IntegerArgument("amount", 1),
		)
		.executes(CommandExecutor { _, args ->
			val type = args["type"] as String
			val player = args["player"] as Player
			val slotsString = args["slots"] as String
			val amount = args["amount"] as Int
			val modification = args["modification"] as String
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
