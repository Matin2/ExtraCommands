package com.github.matin2.extracommands.commands.placeblock

import org.bukkit.Location
import org.bukkit.block.Block

interface BlockOwner {
	
	val namespace: String
	
	val blockIds: List<String>
	
	val available: Boolean
	
	fun direction(block: Block): BlockDirection?
	
	fun placeBlock(id: String, location: Location, direction: BlockDirection?)
}
