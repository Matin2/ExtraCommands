package me.matin.extracommands.commands

import dev.jorel.commandapi.CommandAPICommand
import dev.jorel.commandapi.arguments.ArgumentSuggestions
import dev.jorel.commandapi.arguments.CustomArgument
import dev.jorel.commandapi.arguments.StringArgument
import dev.jorel.commandapi.kotlindsl.*
import io.papermc.paper.datacomponent.DataComponentTypes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.future.asCompletableFuture
import me.matin.extracommands.managers.ExtraCommand
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

class ModifyCommand(private val scope: CoroutineScope) : ExtraCommand {
	
	val equipmentSlots: Map<String, Int>
		get() = mapOf(
			"mainhand" to -1,
			"offhand" to 40,
			"helmet" to 36,
			"chestplate" to 37,
			"leggings" to 38,
			"boots" to 39
		)
	
	@Throws(CustomArgument.CustomArgumentException::class)
	fun CommandAPICommand.slotsArgument(
		nodeName: String,
		delimiters: Char = ',',
		optional: Boolean = false,
	) = CustomArgument(StringArgument(nodeName)) { info ->
		val exception = CustomArgument.CustomArgumentException.fromString("Invalid slots node")
		val list = info.input.split(delimiters).map { (equipmentSlots[it] ?: it.toIntOrNull()) ?: throw exception }
		Slots(list)
	}.setOptional(optional).replaceSuggestions(ArgumentSuggestions.stringCollectionAsync { info ->
		scope.async(Dispatchers.Default) {
			buildList {
				equipmentSlots.keys.forEach { name ->
					val suggestion = when {
						name in info.currentArg -> return@forEach
						info.currentArg.isBlank() -> name
						info.currentArg.endsWith(",") -> "${info.currentArg}$name"
						else -> "${info.currentArg},$name"
					}
					add(suggestion)
				}
			}
		}.asCompletableFuture()
	}).let { argument(it) }
	
	override fun getCommand() = subcommand("modifyitem") {
		aliases += "modify"
		withFullDescription("Modify durability/amount of an item in a player's inventory.")
		withPermission("me.matin.extracommands.modify")
		multiLiteralArgument("type", "amount", "durability")
		entitySelectorArgumentOnePlayer("player")
		slotsArgument("slots")
		multiLiteralArgument("modification", "set", "add", "take")
		integerArgument("amount", 1)
		anyExecutor { _, args ->
			val player: Player by args
			val amount: Int by args
			val slots: Slots by args
			val modify = Modify.valueOf((args["type"] as String).uppercase())
			val modifyType = Modify.Type.valueOf((args["modification"] as String).uppercase())
			slots[player].forEach { modify.modify(player, it, amount, modifyType) }
		}
	}
	
	@JvmInline
	value class Slots(private val slots: List<Int>) {
		
		operator fun get(player: Player) = slots.map { if (it == -1) player.inventory.heldItemSlot else it }.toSet()
	}
}

@Suppress("UnstableApiUsage")
enum class Modify(val action: (item: ItemStack, amount: Int, modifyType: Type) -> Unit) {
	
	AMOUNT({ item, amount, modifyType ->
		val maxStackSize = item.getData(DataComponentTypes.MAX_STACK_SIZE)!!
		item.amount = modifyType.newAmount(item, amount).coerceAtMost(maxStackSize)
	}),
	DURABILITY(action@{ item, amount, modifyType ->
		val damage = item.getData(DataComponentTypes.DAMAGE) ?: return@action
		val maxDamage = item.getData(DataComponentTypes.MAX_DAMAGE) ?: return@action
		item.setData(DataComponentTypes.DAMAGE, modifyType.newDurability(damage to maxDamage, amount))
	});
	
	fun modify(player: Player, slot: Int, amount: Int, type: Type) =
		player.inventory.getItem(slot)?.let { action(it, amount, type) } ?: Unit
	
	enum class Type(val newAmount: ItemStack.(Int) -> Int, val newDurability: Pair<Int, Int>.(Int) -> Int) {
		SET({ it }, { second - it }),
		ADD({ amount + it }, { first + it }),
		TAKE({ amount - it }, { first - it });
	}
}
