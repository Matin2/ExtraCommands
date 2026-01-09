package me.matin.extracommands.hooks.nexo.block

import com.nexomc.nexo.mechanics.custom_block.noteblock.directional.DirectionalDropper
import com.nexomc.nexo.mechanics.custom_block.noteblock.directional.DirectionalFurnace
import com.nexomc.nexo.mechanics.custom_block.noteblock.directional.DirectionalLog
import me.matin.extracommands.managers.Direction

internal fun DirectionalLog.logDirection(blockID: String) = when (blockID) {
	xBlock -> Direction.Z
	yBlock -> Direction.Y
	zBlock -> Direction.X
	else -> null
}

internal fun DirectionalFurnace.furnaceDirection(blockID: String) = when (blockID) {
	northBlock -> Direction.NORTH
	southBlock -> Direction.SOUTH
	eastBlock -> Direction.EAST
	westBlock -> Direction.WEST
	else -> null
}

internal fun DirectionalDropper.dropperDirection(blockID: String) = when (blockID) {
	northBlock -> Direction.NORTH
	southBlock -> Direction.SOUTH
	eastBlock -> Direction.EAST
	westBlock -> Direction.WEST
	upBlock -> Direction.UP
	downBlock -> Direction.DOWN
	else -> null
}