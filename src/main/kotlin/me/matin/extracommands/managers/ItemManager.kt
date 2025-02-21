package me.matin.extracommands.managers

import com.nexomc.nexo.api.NexoItems
import com.ssomar.score.api.executableitems.ExecutableItemsAPI
import io.lumine.mythic.bukkit.MythicBukkit
import me.matin.extracommands.Dependencies
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.*

interface ExtraItem {
	
	fun requirements(): Boolean
	
	fun allIDs(): List<String>
}

object VanillaItem: ExtraItem {
	
	override fun requirements(): Boolean = true
	
	override fun allIDs(): List<String> =
		Material.entries.filter { it.isItem && !it.isLegacy }.map { it.name.lowercase() }
	
	fun getItem(material: String, amount: Int = 1): ItemStack {
		val mat = Material.getMaterial(material.uppercase()) ?: Material.AIR
		return ItemStack(mat, amount)
	}
}

object NexoItem: ExtraItem {
	
	override fun requirements(): Boolean = Dependencies.nexo
	
	override fun allIDs(): List<String> =
		NexoItems.unexcludedItemNames().map { it.lowercase() }
	
	fun getItem(id: String, amount: Int = 1): ItemStack {
		if (!NexoItems.exists(id)) return ItemStack(Material.AIR)
		return NexoItems.itemFromId(id)!!.setAmount(amount).build()
	}
}

object ExecutableItem: ExtraItem {
	
	override fun requirements(): Boolean = Dependencies.executableItems
	
	override fun allIDs(): List<String> =
		ExecutableItemsAPI.getExecutableItemsManager().executableItemIdsList.filterNotNull()
			.map { it.lowercase() }
	
	fun getItem(
		id: String,
		amount: Int = 1,
		player: Optional<Player> = Optional.empty(),
		usage: Optional<Int> = Optional.empty(),
	): ItemStack {
		if (ExecutableItemsAPI.getExecutableItemsManager().isValidID(id) != true) return ItemStack(Material.AIR)
		return ExecutableItemsAPI.getExecutableItemsManager().getExecutableItem(id).get()
			.buildItem(amount, usage, player)
	}
}

object MythicItem: ExtraItem {
	
	override fun requirements(): Boolean = Dependencies.mythicMobs
	
	override fun allIDs(): List<String> =
		MythicBukkit.inst().itemManager.itemNames.filterNotNull().map { it.lowercase() }
	
	fun getItem(id: String, amount: Int = 1): ItemStack = MythicBukkit.inst().itemManager.run {
		if (itemNames.contains(id)) getItemStack(id, amount) else ItemStack(Material.AIR)
	}
}
