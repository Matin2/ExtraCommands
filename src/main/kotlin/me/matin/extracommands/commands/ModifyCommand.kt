package me.matin.extracommands.commands

import me.matin.core.libs.commandapi.CommandAPICommand
import me.matin.core.libs.commandapi.arguments.*
import me.matin.core.libs.commandapi.executors.CommandExecutor
import me.matin.core.managers.item.ItemManager
import me.matin.core.managers.item.ItemModificationType
import me.matin.core.managers.item.ItemModifyType
import org.bukkit.entity.Player

object ModifyCommand {

    private fun getSlotsSuggestions(): Array<String> = arrayOf("mainhand", "offhand", "helmet", "chestplate", "leggings", "boots")

    @JvmStatic
    fun command(): CommandAPICommand = CommandAPICommand("modifyitem")
        .withAliases("modify")
        .withFullDescription("Modify durability/amount of an item in a player's inventory.")
        .withPermission("me.matin.extracommands.modify")
        .withArguments(
            MultiLiteralArgument("type", "amount", "durability"),
            PlayerArgument("player"),
            TextArgument("slots").replaceSuggestions(ArgumentSuggestions.strings { getSlotsSuggestions() }),
            MultiLiteralArgument("modification", "set", "add", "take"),
            IntegerArgument("amount", 1),
        )
        .executes(CommandExecutor { _, args ->
            val type = ItemModifyType.valueOf((args["type"] as String).uppercase())
            val player = args["player"] as Player
            val slots = args["slots"] as String
            val amount = args["amount"] as Int
            val modification = ItemModificationType.valueOf((args["modification"] as String).uppercase())
            val slotsList = ItemManager.getSlots(player, slots)
            if (slotsList.isNotEmpty()) ItemManager.modify(type, modification, amount, player, slotsList)
        })
}
