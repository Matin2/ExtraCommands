package com.github.matin2.extracommands.commands.dropitem

import org.bukkit.block.BlockFace

@Suppress("unused")
enum class RelativeFace(val blockFace: BlockFace) {
	NORTH(BlockFace.NORTH),
	SOUTH(BlockFace.SOUTH),
	EAST(BlockFace.EAST),
	WEST(BlockFace.WEST),
	UP(BlockFace.UP),
	DOWN(BlockFace.DOWN),
	SELF(BlockFace.SELF),
}
