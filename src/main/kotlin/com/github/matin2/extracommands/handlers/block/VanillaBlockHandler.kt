package com.github.matin2.extracommands.handlers.block

import io.papermc.paper.registry.RegistryAccess
import io.papermc.paper.registry.RegistryKey
import org.bukkit.Location
import org.bukkit.NamespacedKey
import org.bukkit.block.Block
import org.bukkit.block.data.Directional
import org.bukkit.block.data.Orientable

data object VanillaBlockHandler : BlockHandler("minecraft", true) {
	
	override fun ids(): List<NamespacedKey> = RegistryAccess.registryAccess()
		.getRegistry(RegistryKey.BLOCK)
		.keyStream().toList()
	
	override fun direction(block: Block) = when (val data = block.blockData) {
		is Directional -> Facing.of(data.facing)
		is Orientable -> Axial.of(data.axis)
		else -> null
	}
	
	override fun placeBlock(id: String, location: Location) {
		val direction = location.block.direction
		val data = RegistryAccess.registryAccess()
			.getRegistry(RegistryKey.BLOCK)
			.get(NamespacedKey(namespace, id))
			?.takeUnless { it.isAir }
			?.createBlockData() ?: return
		if (direction != null) when (data) {
			is Orientable if direction is Axial && direction.axis in data.axes -> data.axis = direction.axis
			is Directional if direction is Facing && direction.face in data.faces -> data.facing = direction.face
		}
		location.block.blockData = data
	}
}
