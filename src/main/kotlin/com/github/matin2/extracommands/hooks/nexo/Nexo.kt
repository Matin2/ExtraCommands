package com.github.matin2.extracommands.hooks.nexo

import com.github.matin2.extracommands.hooks.logHookDisabled
import com.github.matin2.extracommands.hooks.logHookEnabled
import com.github.matin2.extracommands.hooks.logHookNotFound
import com.github.matin2.mcore.services.plugin.Hook
import kotlinx.coroutines.CoroutineScope

class Nexo : Hook("Nexo") {
	
	val blockHandler by bind { NexoBlockHandler() }
	val itemHandler by bind { NexoItemHandler() }
	
	override fun CoroutineScope.onEnabled() = owner.componentLogger.logHookEnabled(name)
	override fun onDisabled() = owner.componentLogger.logHookDisabled(name)
	override fun onMissing() = owner.componentLogger.logHookNotFound(name)
}
