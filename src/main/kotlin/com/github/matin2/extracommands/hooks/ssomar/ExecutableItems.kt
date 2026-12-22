package com.github.matin2.extracommands.hooks.ssomar

import com.github.matin2.extracommands.hooks.logHookDisabled
import com.github.matin2.extracommands.hooks.logHookEnabled
import com.github.matin2.extracommands.hooks.logHookNotFound
import com.github.matin2.mcore.services.plugin.Hook
import kotlinx.coroutines.CoroutineScope

class ExecutableItems : Hook("ExecutableItems") {
	
	val itemHandler by bind { ExecutableItemHandler() }
	
	override fun CoroutineScope.onEnabled() = owner.componentLogger.logHookEnabled(name)
	override fun onDisabled() = owner.componentLogger.logHookDisabled(name)
	override fun onMissing() = owner.componentLogger.logHookNotFound(name)
}
