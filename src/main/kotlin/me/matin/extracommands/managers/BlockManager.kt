package me.matin.extracommands.managers

import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.commandapi.arguments.*
import me.matin.mcore.libs.commandapi.executors.CommandExecutor
import org.bukkit.Axis
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.World
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.block.data.Directional
import org.bukkit.block.data.Orientable

val extraBlocks: MutableList<ExtraBlock> = mutableListOf(VanillaBlock())
val Block.direction: Direction?
	get() = extraBlocks.firstNotNullOfOrNull { it.direction(this) }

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
	
	fun allIDs(): List<String>
	
	fun placeCommand(): CommandAPICommand
	
	fun direction(block: Block): Direction?
	
	fun placeBlock(id: String, location: Location, direction: Direction?)
}

class VanillaBlock: ExtraBlock {
	
	override fun allIDs() =
		Material.entries.filter { it.isBlock && !it.isLegacy }.map { it.name.lowercase() }
	
	override fun placeCommand(): CommandAPICommand = CommandAPICommand("minecraft")
		.withArguments(
			TextArgument("material").replaceSuggestions(ArgumentSuggestions.strings {
				allIDs().toTypedArray().ifEmpty { arrayOf("id") }
			}),
			LocationArgument("location", LocationType.BLOCK_POSITION),
			WorldArgument("world")
		)
		.executes(CommandExecutor { _, args ->
			val material = args["material"] as String
			val location = args["location"] as Location
			val world = args["world"] as World
			location.world = world
			placeBlock(material, location, location.block.direction)
		})
	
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