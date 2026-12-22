package com.github.matin2.extracommands.hooks.nexo

import com.github.matin2.extracommands.commands.dropitem.DropCommandArgs
import com.github.matin2.extracommands.commands.dropitem.ItemOwner
import com.github.matin2.extracommands.commands.placeblock.BlockDirection
import com.github.matin2.extracommands.commands.placeblock.BlockOwner
import com.github.matin2.extracommands.hooks.logHookDisabled
import com.github.matin2.extracommands.hooks.logHookEnabled
import com.github.matin2.extracommands.hooks.logHookNotFound
import com.github.matin2.mcore.services.command.nested.CommandNest
import com.github.matin2.mcore.services.command.nested.argument.invoke
import com.github.matin2.mcore.services.plugin.Hook
import com.mojang.brigadier.arguments.StringArgumentType
import com.nexomc.nexo.api.NexoBlocks
import com.nexomc.nexo.api.NexoItems
import kotlinx.coroutines.CoroutineScope
import org.bukkit.Location
import org.bukkit.block.Block

object Nexo : Hook("Nexo"), ItemOwner, BlockOwner {
	
	override val namespace = "nexo"
	override val available get() = hooked
	
	private lateinit var itemIds: List<String>
	
	private val blockHandler = NexoBlockHandler()
	override lateinit var blockIds: List<String>
	
	override fun CommandNest.dropItemCommand() {
		val id = argument("id", StringArgumentType.word()).suggests { suggestAll(itemIds) }
		val args = DropCommandArgs()
		executes {
			val id = id()
			val item = NexoItems.itemFromId(id)?.setAmount(args.amount())?.build()
				?: fail("Could not find a Nexo item with id: $id")
			args.location().run { world.dropItemNaturally(this, item) }
		}
	}
	
	override fun direction(block: Block) = blockHandler.direction(block)
	
	override fun placeBlock(id: String, location: Location, direction: BlockDirection?) {
		if (!NexoBlocks.isCustomBlock(id)) return
		NexoBlocks.place(blockHandler.properId(id, direction ?: return NexoBlocks.place(id, location)), location)
	}
	
	override fun CoroutineScope.onEnabled() {
		itemIds = NexoItems.unexcludedItemNames().toList()
		blockIds = NexoBlocks.blockIDs().toList()
		owner.componentLogger.logHookEnabled(name)
	}
	
	override fun onDisabled() {
		itemIds = []
		blockIds = []
		owner.componentLogger.logHookDisabled(name)
	}
	
	override fun onMissing() = owner.componentLogger.logHookNotFound(name)
}
