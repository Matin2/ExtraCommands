package me.matin.extracommands.managers

import com.ssomar.score.api.executableitems.ExecutableItemsAPI
import io.lumine.mythic.bukkit.MythicBukkit
import io.th0rgal.oraxen.api.OraxenItems
import me.matin.core.managers.DependencyManager
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.*


object ItemSearchManager {

    @JvmStatic
    fun getVanillaItem(material: String, amount: Int = 1): ItemStack {
        val mat = Material.getMaterial(material.uppercase()) ?: Material.AIR
        return ItemStack(mat, amount)
    }

    @JvmStatic
    fun getOraxenItem(id: String, amount: Int = 1): ItemStack {
        if (!DependencyManager.isPluginInstalled("Oraxen") || !OraxenItems.exists(id)) return ItemStack(Material.AIR)
        val item = OraxenItems.getItemById(id)?.build() ?: ItemStack(Material.AIR)
        item.amount = amount
        return item
    }

    @JvmStatic
    fun getExecutableItem(id: String, amount: Int = 1, player: Optional<Player> = Optional.empty(), usage: Optional<Int> = Optional.empty()): ItemStack {
        if (!DependencyManager.isPluginInstalled("ExecutableItems") || !ExecutableItemsAPI.getExecutableItemsManager().isValidID(id)) return ItemStack(Material.AIR)
        val executableItem = ExecutableItemsAPI.getExecutableItemsManager().getExecutableItem(id)
        if (!executableItem.isPresent) return ItemStack(Material.AIR)
        return executableItem.get().buildItem(amount, usage, player)
    }

    @JvmStatic
    fun getMythicItem(id: String, amount: Int = 1): ItemStack {
        if (DependencyManager.isPluginInstalled("MythicMobs")) return ItemStack(Material.AIR)
        val item: ItemStack
        MythicBukkit.inst().use { inst ->
            if (!inst.itemManager.itemNames.contains(id)) return ItemStack(Material.AIR)
            item = inst.itemManager.getItemStack(id, amount)
        }
        return item
    }
}
