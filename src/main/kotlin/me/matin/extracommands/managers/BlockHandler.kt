package me.matin.extracommands.managers

import org.bukkit.Axis
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.World
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.block.data.Directional
import org.bukkit.block.data.Orientable

val blockHandlers: MutableList<BlockHandler> = mutableListOf(VanillaBlockHandler())
val Block.direction: Direction?
	get() = blockHandlers.firstNotNullOfOrNull { it.direction(this) }

abstract class BlockHandler(val name: String) {
	
	abstract fun allIDs(): List<String>
	
	abstract fun direction(block: Block): Direction?
	
	abstract fun placeBlock(id: String, location: Location, direction: Direction?)
	
	open fun placeCommandConfig() = CommandConfig { _, args ->
		val id = args["id"] as String
		val location = args["location"] as Location
		val world = args["world"] as World
		location.world = world
		placeBlock(id, location, location.block.direction)
	}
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

class VanillaBlockHandler: BlockHandler("minecraft") {
	
	override fun allIDs() =
		Material.entries.filter { it.isBlock && !it.isLegacy }.map { it.name.lowercase() }
	
	override fun direction(block: Block) = when (val data = block.blockData) {
		is Directional -> runCatching { Direction.valueOf(data.facing.name) }.getOrNull()
		is Orientable -> runCatching { Direction.valueOf(data.axis.name) }.getOrNull()
		else -> null
	}
	
	override fun placeBlock(id: String, location: Location, direction: Direction?) {
		val material = Material.getMaterial(id.uppercase())?.takeIf { it.isBlock && it != Material.AIR } ?: return
		location.block.apply { type = material }
		direction ?: return
		val data = location.block.blockData
		when (data) {
			is Directional -> data.facing = direction.blockFace.takeIf { it in data.faces } ?: return
			is Orientable -> data.axis = direction.axis.takeIf { it in data.axes } ?: return
			else -> return
		}
		location.block.blockData = data
	}
}