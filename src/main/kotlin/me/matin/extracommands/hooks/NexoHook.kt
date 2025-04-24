package me.matin.extracommands.hooks

import com.nexomc.nexo.api.NexoBlocks
import com.nexomc.nexo.api.NexoItems
import com.nexomc.nexo.mechanics.custom_block.noteblock.directional.DirectionalBlock
import me.matin.extracommands.commands.BlockCommand
import me.matin.extracommands.commands.DropCommand
import me.matin.extracommands.managers.*
import me.matin.mcore.libs.commandapi.kotlindsl.getValue
import me.matin.mcore.managers.hook.Hook
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.inventory.ItemStack

object NexoHook: Hook("Nexo", false, { it == "1.4" }) {
	
	override fun onFirstCheck() {
		if (!available) return
		customBlocks.addFirst(Blocks())
		customItems.addFirst(Items())
	}
	
	class Items: CustomItems {
		
		override fun allIDs(): List<String> = NexoItems.unexcludedItemNames().map { it.lowercase() }
		
		override fun dropCommand() = DropCommand.Command("nexo", this) {
			val id: String by it
			val amount: Int by it
			if (NexoItems.exists(id)) NexoItems.itemFromId(id)!!.setAmount(amount).build()
			else ItemStack(Material.AIR)
		}
	}
	
	class Blocks: CustomBlocks {
		
		private inline val DirectionalBlock.isDirectional get() = isFurnace || isDropper
		override fun allIDs(): List<String> = NexoBlocks.blockIDs().map { it.lowercase() }
		override fun placeCommand() = BlockCommand.Command("nexo", this)
		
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
