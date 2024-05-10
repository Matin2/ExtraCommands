package me.matin.extracommands.managers.block

import io.th0rgal.oraxen.api.OraxenBlocks
import me.matin.core.managers.DependencyManager
import org.bukkit.Location
import org.bukkit.Material

object BlockManager {

    @JvmStatic
    fun changeVanilla(material: String, location: Location) {
        val mat = Material.getMaterial(material) ?: return
        if (!mat.isBlock || mat == Material.AIR) return
        val block = location.block
        block.type = mat
        location.world?.setBlockData(location, DirectionalBlockUtils.getBlockData(block.blockData, location)) ?: return
    }

    @JvmStatic
    fun changeOraxen(id: String, location: Location) {
        if (!DependencyManager.isPluginInstalled("Oraxen") || !OraxenBlocks.isCustomBlock(id)) return
        if (OraxenBlocks.isOraxenStringBlock(id)) OraxenBlocks.place(id, location)
        else if (OraxenBlocks.isOraxenNoteBlock(id)) {
            if (!OraxenBlocks.getNoteBlockMechanic(id)!!.isDirectional) OraxenBlocks.place(id, location)
            else OraxenBlocks.place(DirectionalBlockUtils.getID(id, location), location)
        }
    }
}