package me.matin.extracommands.hooks.nexo

import com.nexomc.nexo.api.NexoBlocks
import me.matin.extracommands.extraCommands
import me.matin.extracommands.hooks.nexo.block.*
import me.matin.extracommands.managers.BlockHandler
import me.matin.extracommands.managers.Direction
import org.bukkit.Location
import org.bukkit.block.Block

val nexoBlockHandler
	get() = object : BlockHandler {
		override val priority: Int get() = 1
		
		override fun allIDs() = NexoBlocks.blockIDs().asSequence().map { it.lowercase() }
		
		override fun direction(block: Block): Direction? {
			if (!NexoBlocks.isNexoNoteBlock(block)) return null
			val targetID: String
			val parentBlock = NexoBlocks.noteBlockMechanic(block)!!
				.takeIf { it.isDirectional }
				.let { it ?: return null }
				.also { targetID = it.itemID }
				.directional!!.let { if (it.isParentBlock()) it else it.parentMechanic!!.directional!! }
			return when {
				parentBlock.isLog() -> parentBlock.logDirection(targetID)
				parentBlock.isFurnace() -> parentBlock.furnaceDirection(targetID)
				parentBlock.isDropper() -> parentBlock.dropperDirection(targetID)
				else -> null
			}
		}
		
		override fun placeBlock(id: String, location: Location, direction: Direction) {
			if (NexoBlocks.isCustomBlock(id)) NexoBlocks.place(getID(id, direction), location)
		}
		
		override fun enabled(): Boolean = extraCommands.getOrNull()?.hooks?.nexo ?: false
		
		private fun getID(id: String, direction: Direction): String {
			if (!NexoBlocks.isNexoNoteBlock(id)) return id
			val block = NexoBlocks.noteBlockMechanic(id)!!.takeIf { it.isDirectional }?.directional ?: return id
			if (!block.isParentBlock()) return id
			return when {
				block.isLog() -> block.logID(direction)
				block.isFurnace() -> block.furnaceID(direction)
				block.isDropper() -> block.dropperID(direction)
				else -> null
			} ?: id
		}
	}
