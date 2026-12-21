package com.github.matin2.extracommands.handlers.block

import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.extracommands.hooks.nexo.Nexo
import com.github.matin2.mcore.services.koinOf
import io.papermc.paper.registry.RegistryAccess
import io.papermc.paper.registry.RegistryKey
import net.kyori.adventure.key.Key
import org.bukkit.Location
import org.bukkit.NamespacedKey
import org.bukkit.block.Block
import org.bukkit.block.data.Directional
import org.bukkit.block.data.Orientable
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

abstract class BlockHandler(val namespace: String) {
	
	abstract fun ids(): List<Key>
	
	abstract fun direction(block: Block): Direction?
	
	abstract fun placeBlock(id: String, location: Location)
	
	companion object : BlockHandler("minecraft"), KoinComponent {
		
		private val nexo by inject<Nexo>()
		
		val handlers: List<BlockHandler>
			get() = buildList {
				add(this@Companion)
				if (nexo.hooked) add(nexo.blockHandler!!)
			}
		
		private val blockRegistry = RegistryAccess.registryAccess()
			.getRegistry(RegistryKey.BLOCK)
		
		override fun ids(): List<NamespacedKey> =
			blockRegistry.keyStream().filter { it.namespace() == namespace }.toList()
		
		override fun direction(block: Block) = when (val data = block.blockData) {
			is Directional -> Facing.of(data.facing)
			is Orientable -> Axial.of(data.axis)
			else          -> null
		}
		
		override fun placeBlock(id: String, location: Location) {
			val direction = location.block.direction
			val data = blockRegistry.get(Key.key(id))?.takeUnless { it.isAir }?.createBlockData() ?: return
			if (direction != null) when (data) {
				is Orientable if direction is Axial && direction.axis in data.axes -> data.axis = direction.axis
				is Directional if direction is Facing && direction.face in data.faces -> data.facing = direction.face
			}
			location.block.blockData = data
		}
		
		override fun getKoin() = koinOf<ExtraCommands>()
	}
}
