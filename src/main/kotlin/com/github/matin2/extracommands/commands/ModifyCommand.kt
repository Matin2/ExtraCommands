package com.github.matin2.extracommands.commands

import com.github.matin2.extracommands.handlers.ExtraCommand
import dev.jorel.commandapi.arguments.ListArgumentBuilder
import dev.jorel.commandapi.kotlindsl.*
import io.papermc.paper.datacomponent.DataComponentTypes
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import kotlin.math.absoluteValue

class ModifyCommand : ExtraCommand {
	
	override fun command() = subcommand("modifyitem") {
		withAliases("modify")
		withFullDescription("Modify durability/amount of an item in a player's inventory.")
		withPermission("extracommands.modifyitem")
		multiLiteralArgument("type", "amount", "durability")
		entitySelectorArgumentManyPlayers("players")
		multiLiteralArgument("modification", "set", "add", "take")
		integerArgument("amount", 1)
		argument(
			ListArgumentBuilder<Int>("slots").withList(
				buildList {
					addAll(-40..-35)
					addAll(0..40)
				}
			).withMapper(::mapSlot).buildGreedy()
		)
		anyExecutor { _, args ->
			val players: List<Player> by args
			val amount: Int by args
			val slots: List<Int> by args
			val type = ModificationType.valueOf((args["type"] as String).uppercase())
			val modification = Modification.valueOf((args["modification"] as String).uppercase())
			players.forEach { player ->
				slots.forEach next@{ modification[type, player.slotItem(it) ?: return@next] = amount }
			}
		}
	}
	
	fun mapSlot(slot: Int) = when (slot) {
		-35 -> "mainhand"
		-36 -> "helmet"
		-37 -> "chestplate"
		-38 -> "leggings"
		-39 -> "boots"
		-40 -> "offhand"
		else -> slot.toString()
	}
	
	fun Player.slotItem(slot: Int) = when (slot) {
		-35 -> inventory.itemInMainHand
		else -> inventory.getItem(slot.absoluteValue)
	}
	
	@Suppress("UnstableApiUsage", "NOTHING_TO_INLINE")
	enum class Modification {
		SET,
		ADD,
		TAKE;
		
		operator fun set(type: ModificationType, item: ItemStack, amount: Int) = when (type) {
			AMOUNT -> modifyAmount(item, amount)
			DURABILITY -> modifyDurability(item, amount)
		}
		
		private inline fun modifyAmount(item: ItemStack, amount: Int) {
			item.amount = when (this) {
				SET -> amount
				ADD -> item.amount + amount
				TAKE -> item.amount - amount
			}.coerceIn(0, item.getData(DataComponentTypes.MAX_STACK_SIZE)!!)
		}
		
		private inline fun modifyDurability(item: ItemStack, amount: Int) {
			val currentDamage = item.getData(DataComponentTypes.DAMAGE) ?: return
			val maxDamage = item.getData(DataComponentTypes.MAX_DAMAGE) ?: return
			val damage = when (this) {
				SET -> maxDamage - amount
				ADD -> currentDamage + amount
				TAKE -> currentDamage - amount
			}.coerceIn(0, maxDamage)
			item.setData(DataComponentTypes.DAMAGE, damage)
		}
	}
	
	enum class ModificationType { AMOUNT, DURABILITY }
}
