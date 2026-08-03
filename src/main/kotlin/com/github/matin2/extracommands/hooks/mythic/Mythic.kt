package com.github.matin2.extracommands.hooks.mythic

import com.github.matin2.mcore.services.plugin.Hook

class Mythic : Hook("MythicMobs") {
	
	val itemHandler by bind { MythicItemHandler() }
}
