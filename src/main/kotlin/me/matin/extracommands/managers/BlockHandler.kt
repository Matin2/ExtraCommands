package me.matin.extracommands.managers

import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.commandapi.arguments.*
import me.matin.mcore.libs.commandapi.executors.CommandExecutor
import me.matin.mcore.libs.commandapi.kotlindsl.getValue
import org.bukkit.Axis
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.World
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.block.data.Directional
import org.bukkit.block.data.Orientable
import java.util.concurrent.CompletableFuture

val blockHandlers: MutableList<BlockHandler> = mutableListOf(VanillaBlockHandler())
val Block.direction: Direction?
	get() = blockHandlers.firstNotNullOfOrNull { it.direction(this) }

abstract class BlockHandler(val name: String) {
	
	abstract fun allIDs(): List<String>
	
	abstract fun direction(block: Block): Direction?
	
	open fun placeCommandConfig() = CommandConfig { _, args ->
		val id: String by args
		val location: Location by args
		val world: World by args
		location.world = world
		placeBlock(id, location, location.block.direction)
	}
	
	abstract fun placeBlock(id: String, location: Location, direction: Direction?)
	
	val placeCommand: CommandAPICommand
		get() = CommandAPICommand(name)
			.withArguments(
				TextArgument("id").replaceSuggestions(ArgumentSuggestions.stringCollectionAsync {
					CompletableFuture.supplyAsync { allIDs() }
				}),
				LocationArgument("location", LocationType.BLOCK_POSITION),
				WorldArgument("world"),
			)
			.withArguments(placeCommandConfig().arguments)
			.executes(CommandExecutor(placeCommandConfig().action))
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