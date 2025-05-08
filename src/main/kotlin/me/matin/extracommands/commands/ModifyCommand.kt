package me.matin.extracommands.commands

import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.commandapi.IStringTooltip
import me.matin.mcore.libs.commandapi.StringTooltip
import me.matin.mcore.libs.commandapi.SuggestionInfo
import me.matin.mcore.libs.commandapi.arguments.*
import me.matin.mcore.libs.commandapi.executors.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.Damageable

object ModifyCommand {
	
	val equipmentSlots: Map<String, Int>
		get() = mapOf(
			"offhand" to 40,
			"helmet" to 36,
			"chestplate" to 37,
			"leggings" to 38,
			"boots" to 39
		)
	
	@JvmStatic
	fun command(): CommandAPICommand = CommandAPICommand("modifyitem")
		.withAliases("modify")
		.withFullDescription("Modify durability/amount of an item in a player's inventory.")
		.withPermission("me.matin.extracommands.modify")
		.withArguments(
			MultiLiteralArgument("type", "amount", "durability"),
			PlayerArgument("player"),
			StringArgument("slots").replaceSuggestions(ArgumentSuggestions.stringsWithTooltipsCollection { info ->
				buildList {
					val player = info.previousArgs["player"] as Player
					addSuggestion("mainhand", player.inventory.heldItemSlot, info)
					equipmentSlots.forEach { addSuggestion(it.key, it.value, info) }
				}
			}),
			MultiLiteralArgument("modification", "set", "add", "take"),
			IntegerArgument("amount", 1),
		)
		.executes(CommandExecutor { _, args ->
			val player = args["player"] as Player
			val amount = args["amount"] as Int
			val modification = Modify.Type.valueOf((args["modification"] as String).uppercase())
			(args["slots"] as String).split('-').mapNotNull { it.toIntOrNull() ?: equipmentSlot(player, it) }.forEach {
				Modify.valueOf((args["type"] as String).uppercase()).modify(player, it, amount, modification)
			}
		})
	
	fun MutableList<IStringTooltip>.addSuggestion(name: String, slot: Int, info: SuggestionInfo<CommandSender>) {
		val suggestion = when {
			name in info.currentArg -> return
			info.currentArg.isBlank() -> name
			info.currentArg.endsWith("-") -> "${info.currentArg}$name"
			else -> "${info.currentArg}-$name"
		}
		add(StringTooltip.ofString(suggestion, "slot: $slot"))
	}
	
	private fun equipmentSlot(player: Player, slot: String) = when (slot) {
		"mainhand" -> player.inventory.heldItemSlot
		else -> equipmentSlots[slot]
	}
}

enum class Modify(val action: ItemStack.(Int, Type) -> Unit) {
	AMOUNT({ newAmount, type ->
		type.modifyAmount(this, newAmount)
		amount.coerceAtMost(itemMeta.maxStackSize)
	}),
	DURABILITY({ amount, type ->
		(itemMeta as? Damageable)?.takeIf { it.hasMaxDamage() }?.apply {
			type.modifyDurability(this, amount)
			damage.coerceAtMost(maxDamage)
		}?.let { run { itemMeta = it } }
	});
	
	fun modify(player: Player, slot: Int, amount: Int, type: Type) =
		player.inventory.getItem(slot)?.action(amount, type) ?: Unit
	
	enum class Type(val modifyAmount: ItemStack.(Int) -> Unit, val modifyDurability: Damageable.(Int) -> Unit) {
		SET({ amount = it }, { damage = maxDamage - it }),
		ADD({ amount += it }, { damage += it }),
		TAKE({ amount -= it }, { damage -= it });
	}
}
