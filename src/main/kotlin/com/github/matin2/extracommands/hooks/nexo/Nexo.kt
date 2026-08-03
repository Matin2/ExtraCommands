package com.github.matin2.extracommands.hooks.nexo

import com.github.matin2.mcore.services.plugin.Hook

class Nexo : Hook("Nexo") {
	
	val blockHandler by bind { NexoBlockHandler() }
	val itemHandler by bind { NexoItemHandler() }
}
