package com.github.matin2.extracommands.hooks.ssomar

import com.github.matin2.mcore.services.plugin.Hook

class ExecutableItems : Hook("ExecutableItems") {
	
	val itemHandler by bind { ExecutableItemHandler() }
}
