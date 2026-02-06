package me.matin.extracommands.managers

import com.nexomc.nexo.api.NexoItems
import com.ssomar.score.api.executableitems.ExecutableItemsAPI
import com.ssomar.score.api.executableitems.config.ExecutableItemsManagerInterface
import dev.jorel.commandapi.arguments.EntitySelectorArgument
import dev.jorel.commandapi.arguments.IntegerArgument
import dev.jorel.commandapi.kotlindsl.getValue
import io.lumine.mythic.bukkit.MythicBukkit
import io.lumine.mythic.core.items.ItemExecutor
import me.matin.extracommands.extraCommands
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.*

interface ItemHandler {
	
	val priority: Int
	
	fun allIDs(): Sequence<String>
	
	fun getItem(id: String, amount: Int): ItemStack
	
	fun enabled(): Boolean
	
	fun dropCommandConfig() = CommandConfig { _, args ->
		val id = args["id"] as String
		val amount = args["amount"] as Int
		getItem(id, amount)
	}
	
	companion object {
		val handlers = mutableMapOf("minecraft" to vanillaItemHandler)
	}
}

internal val vanillaItemHandler
	get() = object : ItemHandler {
		override val priority: Int get() = 0
		
		override fun allIDs() =
			Material.entries.asSequence().filter { it.isItem && !it.isLegacy }.map { it.name.lowercase() }
		
		override fun getItem(id: String, amount: Int) =
			Material.getMaterial(id.uppercase())?.let { ItemStack.of(it) } ?: ItemStack.empty()
		
		override fun enabled() = true
	}
internal val nexoItemHandler
	get() = object : ItemHandler {
		override val priority: Int get() = 1
		
		override fun allIDs() = NexoItems.unexcludedItemNames().asSequence().map { it.lowercase() }
		
		override fun getItem(id: String, amount: Int) =
			if (NexoItems.exists(id)) NexoItems.itemFromId(id)!!.setAmount(amount).build()
			else ItemStack.empty()
		
		override fun enabled(): Boolean = extraCommands.getOrNull()?.hooks?.nexo ?: false
	}
internal val executableItemHandler
	get() = object : ItemHandler {
		private val manager: ExecutableItemsManagerInterface = ExecutableItemsAPI.getExecutableItemsManager()
		override val priority: Int get() = 2
		
		override fun allIDs() = manager.executableItemIdsList
			.asSequence()
			.filterNotNull()
			.map { it.lowercase() }
		
		override fun getItem(id: String, amount: Int) = ItemStack.empty()
		
		override fun enabled(): Boolean = extraCommands.getOrNull()?.hooks?.executableItems ?: false
		
		@Suppress("UNCHECKED_CAST")
		override fun dropCommandConfig() = CommandConfig(
			IntegerArgument("usage", -1).setOptional(true),
			EntitySelectorArgument.OnePlayer("owner").setOptional(true)
		) { _, args ->
			val id: String by args
			val amount: Int by args
			val owner = args.getOptional("owner") as Optional<Player>
			val usage = args.getOptional("usage").filter { it != -1 } as Optional<Int>
			if (manager.isValidID(id)) manager.getExecutableItem(id).get().buildItem(amount, usage, owner)!!
			else ItemStack.empty()
		}
	}
internal val mythicItemHandler
	get() = object : ItemHandler {
		private val itemManager: ItemExecutor = MythicBukkit.inst().itemManager
		override val priority: Int get() = 3
		
		override fun allIDs() =
			itemManager.itemNames.asSequence().filterNotNull().map { it.lowercase() }
		
		override fun getItem(id: String, amount: Int) =
			if (itemManager.itemNames.contains(id)) itemManager.getItemStack(id, amount)!!
			else ItemStack.empty()
		
		override fun enabled(): Boolean = extraCommands.getOrNull()?.hooks?.mythic ?: false
	}