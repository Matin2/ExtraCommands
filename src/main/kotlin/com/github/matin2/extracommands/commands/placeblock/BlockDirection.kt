package com.github.matin2.extracommands.commands.placeblock

import org.bukkit.Axis
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.block.data.Directional
import org.bukkit.block.data.Orientable

val Block.direction
	get() = blockOwners.filter { it.available }.firstNotNullOfOrNull { it.direction(this) }
		?: when (val data = blockData) {
			is Directional -> BlockDirection.Facing.of(data.facing)
			is Orientable  -> BlockDirection.Axial.of(data.axis)
			else           -> null
		}

sealed interface BlockDirection {
	
	sealed class Axial(val axis: Axis) : BlockDirection {
		
		data object X : Axial(Axis.X)
		data object Y : Axial(Axis.Y)
		data object Z : Axial(Axis.Z)
		
		companion {
			fun of(axis: Axis) = when (axis) {
				Axis.X -> X
				Axis.Y -> Y
				Axis.Z -> Z
			}
		}
	}
	
	sealed class Facing(val face: BlockFace) : BlockDirection {
		
		data object NORTH : Facing(BlockFace.NORTH)
		data object SOUTH : Facing(BlockFace.SOUTH)
		data object EAST : Facing(BlockFace.EAST)
		data object WEST : Facing(BlockFace.WEST)
		data object UP : Facing(BlockFace.UP)
		data object DOWN : Facing(BlockFace.DOWN)
		
		companion {
			fun of(face: BlockFace) = when (face) {
				BlockFace.NORTH -> NORTH
				BlockFace.EAST  -> EAST
				BlockFace.SOUTH -> SOUTH
				BlockFace.WEST  -> WEST
				BlockFace.UP    -> UP
				BlockFace.DOWN  -> DOWN
				else            -> null
			}
		}
	}
}
