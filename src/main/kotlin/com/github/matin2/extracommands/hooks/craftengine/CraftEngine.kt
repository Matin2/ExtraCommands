package com.github.matin2.extracommands.hooks.craftengine

import com.github.matin2.mcore.services.plugin.Hook

class CraftEngine : Hook("CraftEngine") {
	
	val itemHandler by bind { CraftEngineItemHandler() }
}
