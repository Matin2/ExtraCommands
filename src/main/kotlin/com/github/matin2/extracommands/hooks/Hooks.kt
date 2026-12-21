package com.github.matin2.extracommands.hooks

import com.github.matin2.extracommands.hooks.craftengine.CraftEngine
import com.github.matin2.extracommands.hooks.mythic.Mythic
import com.github.matin2.extracommands.hooks.nexo.Nexo
import com.github.matin2.extracommands.hooks.ssomar.ExecutableItems
import com.github.matin2.mcore.services.hook
import com.github.matin2.mcore.services.plugin.Hook
import com.github.matin2.mcore.utils.component.component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.Style
import net.kyori.adventure.text.logger.slf4j.ComponentLogger
import org.koin.dsl.module

val hooksModule = module {
	hook { PacketEvents() }
	hook { Nexo(get()) }
	hook { Mythic(get()) }
	hook { CraftEngine(get()) }
	hook { ExecutableItems(get()) }
}

class PacketEvents : Hook("packetevents")

private val greenColor = Style.style(NamedTextColor.GREEN)
private val redColor = Style.style(NamedTextColor.RED)

fun ComponentLogger.logHookEnabled(name: String) = info(component("Hooked into $name", greenColor))
fun ComponentLogger.logHookDisabled(name: String) = info(component("UnHooked from $name", redColor))
fun ComponentLogger.logHookNotFound(name: String) = info(component("Didn't find $name to hook", redColor))
