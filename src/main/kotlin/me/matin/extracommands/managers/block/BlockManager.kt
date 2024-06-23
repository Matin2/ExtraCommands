package me.matin.extracommands.managers.block

import io.th0rgal.oraxen.api.OraxenBlocks
import me.matin.extracommands.managers.DependencyManager
import org.bukkit.Location
import org.bukkit.Material

object BlockManager {

    @JvmStatic
    fun changeVanilla(material: String, location: Location) {
        val data = location.block.blockData
        val mat = Material.getMaterial(material.uppercase())?.takeIf { it.isBlock && it != Material.AIR } ?: return
        val block = location.block.apply { type = mat }
        location.world?.setBlockData(location, DirectionalBlockUtils.getBlockData(data, block)) ?: return
    }

    @JvmStatic
    fun changeOraxen(id: String, location: Location) {
        if (!DependencyManager.oraxen || !OraxenBlocks.isCustomBlock(id)) return
        if (!OraxenBlocks.isOraxenNoteBlock(id)) OraxenBlocks.place(id, location).also { return }
        if (!OraxenBlocks.getNoteBlockMechanic(id)!!.isDirectional) OraxenBlocks.place(id, location).also { return }
        OraxenBlocks.place(DirectionalBlockUtils.getID(id, location), location)
    }
}