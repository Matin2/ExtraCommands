package com.github.matin2.extracommands.hooks

import com.github.matin2.extracommands.hooks.craftengine.CraftEngine
import com.github.matin2.extracommands.hooks.mythic.Mythic
import com.github.matin2.extracommands.hooks.nexo.Nexo
import com.github.matin2.extracommands.hooks.ssomar.ExecutableItems
import com.github.matin2.mcore.services.hook
import com.github.matin2.mcore.services.plugin.Hook
import org.koin.dsl.module

val hooksModule = module {
	hook { PacketEvents() }
	hook { Nexo() }
	hook { Mythic() }
	hook { CraftEngine() }
	hook { ExecutableItems() }
}

class PacketEvents : Hook("packetevents")
