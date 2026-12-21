package com.github.matin2.extracommands.hooks.craftengine

import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.extracommands.hooks.logHookDisabled
import com.github.matin2.extracommands.hooks.logHookEnabled
import com.github.matin2.extracommands.hooks.logHookNotFound
import com.github.matin2.mcore.services.plugin.Hook

class CraftEngine(private val extraCommands: ExtraCommands) : Hook("CraftEngine") {
	
	val itemHandler by bind { CraftEngineItemHandler() }
	
	override fun onEnabled() = extraCommands.componentLogger.logHookEnabled(name)
	override fun onDisabled() = extraCommands.componentLogger.logHookDisabled(name)
	override fun onNotFound() = extraCommands.componentLogger.logHookNotFound(name)
}
