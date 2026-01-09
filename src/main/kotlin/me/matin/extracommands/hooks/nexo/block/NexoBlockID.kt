package me.matin.extracommands.hooks.nexo.block

import com.nexomc.nexo.mechanics.custom_block.noteblock.directional.DirectionalDropper
import com.nexomc.nexo.mechanics.custom_block.noteblock.directional.DirectionalFurnace
import com.nexomc.nexo.mechanics.custom_block.noteblock.directional.DirectionalLog
import me.matin.extracommands.managers.Direction

internal fun DirectionalLog.logID(direction: Direction?) = when (direction) {
	Direction.X -> zBlock
	Direction.Y -> yBlock
	Direction.Z -> xBlock
	else -> null
}

internal fun DirectionalFurnace.furnaceID(direction: Direction?) = when (direction) {
	Direction.NORTH -> northBlock
	Direction.SOUTH -> southBlock
	Direction.EAST -> eastBlock
	Direction.WEST -> westBlock
	else -> null
}

internal fun DirectionalDropper.dropperID(direction: Direction?) = when (direction) {
	Direction.NORTH -> northBlock
	Direction.SOUTH -> southBlock
	Direction.EAST -> eastBlock
	Direction.WEST -> westBlock
	Direction.UP -> upBlock
	Direction.DOWN -> downBlock
	else -> null
}