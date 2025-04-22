package me.matin.extracommands.hooks

import com.nexomc.nexo.api.NexoBlocks
import com.nexomc.nexo.api.NexoItems
import com.nexomc.nexo.mechanics.custom_block.noteblock.directional.DirectionalBlock
import me.matin.extracommands.commands.DropCommand.commandExecute
import me.matin.extracommands.managers.*
import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.commandapi.arguments.*
import me.matin.mcore.libs.commandapi.executors.CommandExecutor
import me.matin.mcore.libs.nbtapi.NBTContainer
import me.matin.mcore.managers.hook.Hook
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.World
import org.bukkit.block.Block
import org.bukkit.inventory.ItemStack

object NexoHook: Hook("Nexo", false, { it == "1.4" }) {
	
	override fun onCheck() {
		if (!available) return
		extraBlocks.addFirst(NexoBlock())
		extraItems.addFirst(NexoItem())
	}
	
	class NexoItem: ExtraItem {
		
		override fun allIDs(): List<String> = NexoItems.unexcludedItemNames().map { it.lowercase() }
		
		override fun dropCommand(): CommandAPICommand = CommandAPICommand("nexo")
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
				NBTCompoundArgument<NBTContainer>("nbt")
			)
			.executes(CommandExecutor { _, args ->
				val item = getItem(args["id"] as String, args["amount"] as Int)
				commandExecute(item, args)
			})
		
		private fun getItem(id: String, amount: Int = 1): ItemStack {
			if (!NexoItems.exists(id)) return ItemStack(Material.AIR)
			return NexoItems.itemFromId(id)!!.setAmount(amount).build()
		}
	}
	
	class NexoBlock: ExtraBlock {
		
		private inline val DirectionalBlock.isDirectional get() = isFurnace || isDropper
		override fun allIDs(): List<String> = NexoBlocks.blockIDs().map { it.lowercase() }
		override fun placeCommand(): CommandAPICommand = CommandAPICommand("nexo")
			.withArguments(
				TextArgument("id").replaceSuggestions(ArgumentSuggestions.strings {
					allIDs().toTypedArray().ifEmpty { arrayOf("id") }
				}),
				LocationArgument("location", LocationType.BLOCK_POSITION),
				WorldArgument("world")
			)
			.executes(CommandExecutor { _, args ->
				val id = args["id"] as String
				val location = args["location"] as Location
				val world = args["world"] as World
				location.world = world
				placeBlock(id, location, location.block.direction)
			})
		
		override fun direction(block: Block): Direction? {
			if (!NexoBlocks.isNexoNoteBlock(block)) return null
			val noteBlock = NexoBlocks.noteBlockMechanic(block)!!.takeIf { it.isDirectional } ?: return null
			val directional = noteBlock.directional!!
			val parent = if (!directional.isParentBlock()) directional.parentMechanic!!.directional!! else directional
			return when (noteBlock.itemID) {
				parent.xBlock if parent.isLog -> Direction.Z
				parent.yBlock if parent.isLog -> Direction.Y
				parent.zBlock if parent.isLog -> Direction.X
				parent.northBlock if parent.isDirectional -> Direction.NORTH
				parent.southBlock if parent.isDirectional -> Direction.SOUTH
				parent.eastBlock if parent.isDirectional -> Direction.EAST
				parent.westBlock if parent.isDirectional -> Direction.WEST
				parent.upBlock if parent.isDropper -> Direction.UP
				parent.downBlock if parent.isDropper -> Direction.DOWN
				else -> null
			}
		}
		
		override fun placeBlock(id: String, location: Location, direction: Direction?) {
			if (!NexoBlocks.isCustomBlock(id)) return
			val newID = getID(id, direction)
			NexoBlocks.place(newID ?: id, location)
		}
		
		private fun getID(id: String, direction: Direction?): String? {
			direction ?: return null
			if (!NexoBlocks.isNexoNoteBlock(id)) return null
			val noteBlock = NexoBlocks.noteBlockMechanic(id)!!
			if (!noteBlock.isDirectional) return null
			val block = noteBlock.directional!!
			if (!block.isParentBlock()) return null
			return when (direction) {
				Direction.X if block.isLog -> block.zBlock
				Direction.Y if block.isLog -> block.yBlock
				Direction.Z if block.isLog -> block.xBlock
				Direction.NORTH if block.isDirectional -> block.northBlock
				Direction.SOUTH if block.isDirectional -> block.southBlock
				Direction.EAST if block.isDirectional -> block.eastBlock
				Direction.WEST if block.isDirectional -> block.westBlock
				Direction.UP if block.isDropper -> block.upBlock
				Direction.DOWN if block.isDropper -> block.downBlock
				else -> null
			}
		}
	}
}
