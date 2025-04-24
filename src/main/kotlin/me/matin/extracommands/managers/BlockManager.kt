package me.matin.extracommands.managers

import me.matin.extracommands.commands.BlockCommand
import org.bukkit.Axis
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.block.data.Directional
import org.bukkit.block.data.Orientable

val customBlocks: MutableList<CustomBlocks> = mutableListOf(VanillaBlock())
val Block.direction: Direction?
	get() = customBlocks.firstNotNullOfOrNull { it.direction(this) }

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

interface CustomBlocks {
	
	fun allIDs(): List<String>
	
	fun placeCommand(): BlockCommand.Command
	
	fun direction(block: Block): Direction?
	
	fun placeBlock(id: String, location: Location, direction: Direction?)
}

class VanillaBlock: CustomBlocks {
	
	override fun allIDs() =
		Material.entries.filter { it.isBlock && !it.isLegacy }.map { it.name.lowercase() }
	
	override fun placeCommand() = BlockCommand.Command("minecraft", this)
	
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