package com.github.matin2.extracommands.hooks.mythic

import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.extracommands.hooks.logHookDisabled
import com.github.matin2.extracommands.hooks.logHookEnabled
import com.github.matin2.extracommands.hooks.logHookNotFound
import com.github.matin2.mcore.services.plugin.Hook

class Mythic(private val extraCommands: ExtraCommands) : Hook("MythicMobs") {
	
	val itemHandler by bind { MythicItemHandler() }
	
	override fun onEnabled() = extraCommands.componentLogger.logHookEnabled(name)
	override fun onDisabled() = extraCommands.componentLogger.logHookDisabled(name)
	override fun onNotFound() = extraCommands.componentLogger.logHookNotFound(name)
}
