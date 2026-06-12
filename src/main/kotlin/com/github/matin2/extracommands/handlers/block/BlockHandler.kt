package com.github.matin2.extracommands.handlers.block

import org.bukkit.Location
import org.bukkit.NamespacedKey
import org.bukkit.block.Block

val blockHandlers: MutableSet<BlockHandler> = [VanillaBlockHandler()]

abstract class BlockHandler(val namespace: String) {
	
	abstract fun ids(): List<NamespacedKey>
	
	abstract fun direction(block: Block): Direction?
	
	abstract fun placeBlock(id: String, location: Location, direction: Direction?)
}
