package com.github.matin2.extracommands.handlers.block

import org.bukkit.Location
import org.bukkit.NamespacedKey
import org.bukkit.block.Block

abstract class BlockHandler(val namespace: String, enabledByDefault: Boolean = false) {
	@Volatile
	var enabled = enabledByDefault
	
	abstract fun ids(): List<NamespacedKey>
	
	abstract fun direction(block: Block): Direction?
	
	abstract fun placeBlock(id: String, location: Location, direction: Direction?)
	
	companion {
		val handlers = [VanillaBlockHandler, NexoBlockHandler]
	}
}
