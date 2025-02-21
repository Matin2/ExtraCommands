package me.matin.extracommands.managers

import com.nexomc.nexo.api.NexoBlocks
import com.nexomc.nexo.mechanics.custom_block.noteblock.directional.DirectionalBlock
import me.matin.extracommands.Dependencies
import org.bukkit.Axis
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.block.data.Directional
import org.bukkit.block.data.Orientable

val Block.direction: Direction?
	get() {
		val extraBlocks = listOf<ExtraBlock>(NexoBlock)
		return extraBlocks.filter { it.requirements() }.firstNotNullOfOrNull { it.direction(this) } ?: VanillaBlock.direction(this)
	}

enum class Direction(internal val blockFace: BlockFace?, internal val axis: Axis?) {
	X(null, Axis.X),
	Y(null, Axis.Y),
	Z(null, Axis.Z),
	NORTH(BlockFace.NORTH, null),
	SOUTH(BlockFace.SOUTH, null),
	EAST(BlockFace.EAST, null),
	WEST(BlockFace.WEST, null),
	UP(BlockFace.UP, null),
	DOWN(BlockFace.DOWN, null);
}

interface ExtraBlock {
	
	fun requirements(): Boolean
	
	fun allIDs(): List<String>
	
	fun direction(block: Block): Direction?
	
	fun placeBlock(id: String, location: Location, direction: Direction?)
}

object VanillaBlock: ExtraBlock {
	
	override fun requirements(): Boolean = true
	override fun allIDs() =
		Material.entries.filter { it.isBlock && !it.isLegacy }.map { it.name.lowercase() }
	
	override fun direction(block: Block): Direction? {
		val data = block.blockData
		return when (data) {
			is Directional -> runCatching { Direction.valueOf(data.facing.name) }.getOrNull()
			is Orientable -> runCatching { Direction.valueOf(data.axis.name) }.getOrNull()
			else -> null
		}
	}
	
	override fun placeBlock(id: String, location: Location, direction: Direction?) {
		val material = Material.getMaterial(id.uppercase())?.takeIf { it.isBlock && it != Material.AIR } ?: return
		location.block.apply { type = material }
		direction ?: return
		val data = location.block.blockData
		when (data) {
			is Directional if direction.blockFace != null && direction.blockFace in data.faces -> {
				data.facing = direction.blockFace
				location.block.blockData = data
			}
			
			is Orientable if direction.axis != null && direction.axis in data.axes -> {
				data.axis = direction.axis
				location.block.blockData = data
			}
		}
	}
}

object NexoBlock: ExtraBlock {
	
	override fun requirements(): Boolean = Dependencies.nexo
	override fun allIDs(): List<String> = NexoBlocks.blockIDs().map { it.lowercase() }
	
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
	
	private inline val DirectionalBlock.isDirectional get() = isFurnace || isDropper
}