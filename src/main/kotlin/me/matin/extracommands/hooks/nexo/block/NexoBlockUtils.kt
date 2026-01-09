package me.matin.extracommands.hooks.nexo.block

import com.nexomc.nexo.mechanics.custom_block.noteblock.directional.DirectionalBlock
import com.nexomc.nexo.mechanics.custom_block.noteblock.directional.DirectionalDropper
import com.nexomc.nexo.mechanics.custom_block.noteblock.directional.DirectionalFurnace
import com.nexomc.nexo.mechanics.custom_block.noteblock.directional.DirectionalLog
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

@OptIn(ExperimentalContracts::class)
internal fun DirectionalBlock.isLog(): Boolean {
	contract {
		returns(true) implies (this@isLog is DirectionalLog)
	}
	return directionalType == DirectionalBlock.DirectionalType.LOG
}

@OptIn(ExperimentalContracts::class)
internal fun DirectionalBlock.isFurnace(): Boolean {
	contract {
		returns(true) implies (this@isFurnace is DirectionalFurnace)
	}
	return directionalType != DirectionalBlock.DirectionalType.LOG
}

@OptIn(ExperimentalContracts::class)
internal fun DirectionalBlock.isDropper(): Boolean {
	contract {
		returns(true) implies (this@isDropper is DirectionalDropper)
	}
	return directionalType == DirectionalBlock.DirectionalType.DROPPER
}