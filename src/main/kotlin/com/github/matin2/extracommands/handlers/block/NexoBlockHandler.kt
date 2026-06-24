package com.github.matin2.extracommands.handlers.block

import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.extracommands.NEXO
import com.github.matin2.mcore.managers.hook.HooksHandler
import com.github.matin2.mcore.managers.plugin.KotlinPlugin
import com.nexomc.nexo.api.NexoBlocks
import com.nexomc.nexo.mechanics.custom_block.noteblock.directional.DirectionalBlock
import com.nexomc.nexo.mechanics.custom_block.noteblock.directional.DirectionalBlock.DirectionalType.DROPPER
import com.nexomc.nexo.mechanics.custom_block.noteblock.directional.DirectionalBlock.DirectionalType.LOG
import com.nexomc.nexo.mechanics.custom_block.noteblock.directional.DirectionalDropper
import com.nexomc.nexo.mechanics.custom_block.noteblock.directional.DirectionalFurnace
import com.nexomc.nexo.mechanics.custom_block.noteblock.directional.DirectionalLog
import org.bukkit.Location
import org.bukkit.NamespacedKey
import org.bukkit.block.Block
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

data object NexoBlockHandler : BlockHandler("nexo"), KoinComponent {
	
	private val hooksHandler: HooksHandler by inject()
	override val enabled by hooksHandler.bind(NEXO)
	
	override fun getKoin() = KotlinPlugin.getKoin<ExtraCommands>()
	
	override fun ids() = NexoBlocks.blockIDs().map { NamespacedKey(namespace, it.lowercase()) }
	
	override fun direction(block: Block): Direction? {
		if (!NexoBlocks.isNexoNoteBlock(block)) return null
		val id: String
		val parentBlock = NexoBlocks.noteBlockMechanic(block)!!.also {
			if (!it.isDirectional) return null
			id = it.itemID
		}.directional!!.let { if (it.isParentBlock()) it else it.parentMechanic!!.directional!! }
		return when {
			parentBlock.isLog -> when (id) {
				parentBlock.xBlock -> Axial.Z
				parentBlock.yBlock -> Axial.Y
				parentBlock.zBlock -> Axial.X
				else -> null
			}
			
			parentBlock.isFurnace -> when (id) {
				parentBlock.northBlock -> Facing.NORTH
				parentBlock.southBlock -> Facing.SOUTH
				parentBlock.eastBlock -> Facing.EAST
				parentBlock.westBlock -> Facing.WEST
				else if parentBlock.isDropper -> when (id) {
					parentBlock.upBlock -> Facing.UP
					parentBlock.downBlock -> Facing.DOWN
					else -> null
				}
				
				else -> null
			}
			
			else -> null
		}
	}
	
	override fun placeBlock(id: String, location: Location) {
		val direction = location.block.direction ?: return NexoBlocks.place(id, location)
		if (!NexoBlocks.isCustomBlock(id)) return
		NexoBlocks.place(properId(id, direction), location)
	}
	
	private fun properId(id: String, direction: Direction): String {
		val block = NexoBlocks.noteBlockMechanic(id)?.directional ?: return id
		if (!block.isParentBlock()) return id
		return when {
			block.isLog && direction is Axial -> when (direction) {
				X -> block.zBlock
				Y -> block.yBlock
				Z -> block.xBlock
			}
			
			block.isFurnace && direction is Facing -> when (direction) {
				NORTH -> block.northBlock
				SOUTH -> block.southBlock
				EAST -> block.eastBlock
				WEST -> block.westBlock
				DOWN if block.isDropper -> block.upBlock
				UP if block.isDropper -> block.downBlock
				else -> id
			}
			
			else -> id
		} ?: id
	}
	
	private inline val DirectionalBlock.isLog: Boolean
		@OptIn(ExperimentalContracts::class) get() {
			contract {
				returns(true) implies (this@isLog is DirectionalLog)
			}
			return directionalType == LOG
		}
	
	private inline val DirectionalBlock.isFurnace: Boolean
		@OptIn(ExperimentalContracts::class) get() {
			contract {
				returns(true) implies (this@isFurnace is DirectionalFurnace)
			}
			return directionalType != LOG
		}
	
	
	private inline val DirectionalBlock.isDropper: Boolean
		@OptIn(ExperimentalContracts::class) get() {
			contract {
				returns(true) implies (this@isDropper is DirectionalDropper)
			}
			return directionalType == DROPPER
		}
}
