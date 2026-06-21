package com.github.matin2.extracommands.handlers.block

import org.bukkit.Axis
import org.bukkit.block.Block
import org.bukkit.block.BlockFace

inline val Block.direction
	get() = BlockHandler.handlers.firstNotNullOfOrNull {
		if (it.enabled) it.direction(this) else null
	}

sealed interface Direction

sealed class Axial(val axis: Axis) : Direction {
	
	data object X : Axial(Axis.X)
	data object Y : Axial(Axis.Y)
	data object Z : Axial(Axis.Z)
	
	companion object {
		fun of(axis: Axis) = when (axis) {
			Axis.X -> X
			Axis.Y -> Y
			Axis.Z -> Z
		}
	}
}

sealed class Facing(val face: BlockFace) : Direction {
	
	data object NORTH : Facing(BlockFace.NORTH)
	data object SOUTH : Facing(BlockFace.SOUTH)
	data object EAST : Facing(BlockFace.EAST)
	data object WEST : Facing(BlockFace.WEST)
	data object UP : Facing(BlockFace.UP)
	data object DOWN : Facing(BlockFace.DOWN)
	
	companion object {
		fun of(face: BlockFace) = when (face) {
			BlockFace.NORTH -> NORTH
			BlockFace.EAST -> EAST
			BlockFace.SOUTH -> SOUTH
			BlockFace.WEST -> WEST
			BlockFace.UP -> UP
			BlockFace.DOWN -> DOWN
			else -> null
		}
	}
}
