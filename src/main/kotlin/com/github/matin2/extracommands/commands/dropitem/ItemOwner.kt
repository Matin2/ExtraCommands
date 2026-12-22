package com.github.matin2.extracommands.commands.dropitem

import com.github.matin2.mcore.services.command.nested.CommandNest

interface ItemOwner {
	val namespace: String
	val available: Boolean
	
	fun CommandNest.dropItemCommand()
}
