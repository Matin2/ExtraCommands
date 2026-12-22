@file:Suppress("NOTHING_TO_INLINE")

package com.github.matin2.extracommands.commands

import com.github.matin2.extracommands.utils.list
import com.github.matin2.mcore.services.command.context.CommandRoot
import com.github.matin2.mcore.services.command.nested.argument.invoke
import com.mojang.brigadier.arguments.IntegerArgumentType
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import io.papermc.paper.datacomponent.DataComponentTypes
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import kotlin.math.absoluteValue

fun CommandRoot.modifyCommand() = ["modifyitem", "modify"] {
	requires { realSender.hasPermission("extracommands.modifyitem") }
	nested {
		val players = argument("players", ArgumentTypes.players())
		val type = literalsArgument<Modification.Type>("type")
		val modification = literalsArgument<Modification>("modification")
		val amount = argument("amount", IntegerArgumentType.integer(1))
		val slots = argument("slots", ArgumentTypes.list(buildList {
			addAll(-40..-35)
			addAll(0..40)
		}, ::mapSlot))
		executes {
			for (player in players()) for (slot in slots())
				modification()[type(), player.slotItem(slot) ?: continue] = amount()
		}
	}
}

private inline fun mapSlot(slot: Int) = when (slot) {
	-35 -> "hand"
	-36 -> "helmet"
	-37 -> "chestplate"
	-38 -> "leggings"
	-39 -> "boots"
	-40 -> "offhand"
	else -> slot.toString()
}

private inline fun Player.slotItem(slot: Int) = when (slot) {
	-35 -> inventory.itemInMainHand
	else -> inventory.getItem(slot.absoluteValue)
}

private enum class Modification {
	SET,
	ADD,
	TAKE;
	
	operator fun set(type: Type, item: ItemStack, amount: Int) = when (type) {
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
			ADD  -> currentDamage - amount
			TAKE -> currentDamage + amount
		}.coerceIn(0, maxDamage + 1)
		if (damage > maxDamage) item.amount = 0
		else item.setData(DataComponentTypes.DAMAGE, damage)
	}
	
	enum class Type { AMOUNT, DURABILITY }
}
