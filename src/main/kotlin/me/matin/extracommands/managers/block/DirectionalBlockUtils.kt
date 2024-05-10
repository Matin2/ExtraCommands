package me.matin.extracommands.managers.block

import io.th0rgal.oraxen.api.OraxenBlocks
import io.th0rgal.oraxen.mechanics.provided.gameplay.custom_block.noteblock.NoteBlockMechanic
import io.th0rgal.oraxen.mechanics.provided.gameplay.custom_block.noteblock.directional.DirectionalBlock
import org.bukkit.Axis
import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.block.data.BlockData
import org.bukkit.block.data.Directional
import org.bukkit.block.data.Orientable

object DirectionalBlockUtils {

    private enum class Direction {
        X,
        Y,
        Z,
        NORTH,
        SOUTH,
        EAST,
        WEST,
        UP,
        DOWN
    }

    @JvmStatic
    private val Block.direction: Direction? get() {
        if (OraxenBlocks.isOraxenNoteBlock(this)) {
            val block = OraxenBlocks.getNoteBlockMechanic(this)!!
            if (!block.isDirectional) return null
            return getOraxenDirection(block)
        } else return getVanillaDirection(this)
    }

    private fun getOraxenDirection(block: NoteBlockMechanic): Direction? {
        val dBlock = if (!block.directional()!!.isParentBlock) OraxenBlocks.getNoteBlockMechanic(block.directional()!!.parentBlock)!!.directional()!! else block.directional()!!
        return if (dBlock.isLog) {
            when (block.itemID) {
                dBlock.xBlock -> Direction.X
                dBlock.yBlock -> Direction.Y
                dBlock.zBlock -> Direction.Z
                else -> null
            }
        } else if (dBlock.isFurnace || dBlock.isDropper) {
            when (block.itemID) {
                dBlock.northBlock -> Direction.NORTH
                dBlock.southBlock -> Direction.SOUTH
                dBlock.eastBlock -> Direction.EAST
                dBlock.westBlock -> Direction.WEST
                dBlock.upBlock -> if (dBlock.isDropper) Direction.UP else null
                dBlock.downBlock -> if (dBlock.isDropper) Direction.DOWN else null
                else -> null
            }
        } else null
    }

    private fun getVanillaDirection(block: Block): Direction? {
        return when (val data = block.blockData) {
            is Directional -> {
                when (data.facing) {
                    BlockFace.NORTH -> Direction.NORTH
                    BlockFace.SOUTH -> Direction.SOUTH
                    BlockFace.EAST -> Direction.EAST
                    BlockFace.WEST -> Direction.WEST
                    BlockFace.UP -> Direction.UP
                    BlockFace.DOWN -> Direction.DOWN
                    else -> null
                }
            }
            is Orientable -> {
                when (data.axis) {
                    Axis.X -> Direction.X
                    Axis.Y -> Direction.Y
                    Axis.Z -> Direction.Z
                }
            }
            else -> null
        }
    }

    private enum class DirectionType {
        ORIENTABLE,
        DIRECTIONAL,
    }

    private infix fun Block.isDirectional(type: DirectionType): Boolean {
        return when (this.direction) {
            Direction.X -> type == DirectionType.ORIENTABLE
            Direction.Y -> type == DirectionType.ORIENTABLE
            Direction.Z -> type == DirectionType.ORIENTABLE
            Direction.NORTH -> type == DirectionType.DIRECTIONAL
            Direction.SOUTH -> type == DirectionType.DIRECTIONAL
            Direction.EAST -> type == DirectionType.DIRECTIONAL
            Direction.WEST -> type == DirectionType.DIRECTIONAL
            Direction.UP -> type == DirectionType.DIRECTIONAL
            Direction.DOWN -> type == DirectionType.DIRECTIONAL
            null -> false
        }
    }

    @JvmStatic
    fun getBlockData(block: BlockData, location: Location): BlockData {
        return if (location.block isDirectional DirectionType.DIRECTIONAL && block is Directional) getBlockDataDirectional(block, location)
        else if (location.block isDirectional DirectionType.ORIENTABLE && block is Orientable) getBlockDataOrientable(block, location)
        else block
    }

    private fun getBlockDataDirectional(block: Directional, location: Location): BlockData {
        when (location.block.direction) {
            Direction.NORTH -> block.facing = BlockFace.NORTH
            Direction.SOUTH -> block.facing = BlockFace.SOUTH
            Direction.EAST -> block.facing = BlockFace.EAST
            Direction.WEST -> block.facing = BlockFace.WEST
            Direction.UP -> block.facing = BlockFace.UP
            Direction.DOWN -> block.facing = BlockFace.DOWN
            else -> block.facing = BlockFace.NORTH
        }
        return block
    }

    private fun getBlockDataOrientable(block: Orientable, location: Location): BlockData {
        when (location.block.direction) {
            Direction.X -> block.axis = Axis.X
            Direction.Y -> block.axis = Axis.Y
            Direction.Z -> block.axis = Axis.Z
            else -> block.axis = Axis.Y
        }
        return block
    }

    @JvmStatic
    fun getID(id: String, location: Location): String {
        val block = location.block
        val dBlock = OraxenBlocks.getNoteBlockMechanic(id)!!.directional()!!
        val oxnBlock = if (dBlock.isParentBlock) dBlock else OraxenBlocks.getNoteBlockMechanic(dBlock.parentBlock)!!.directional()!!
        return if (block isDirectional DirectionType.DIRECTIONAL && (oxnBlock.isDropper || oxnBlock.isFurnace)) getIDDirectional(block, oxnBlock, id)
        else if (block isDirectional DirectionType.ORIENTABLE && oxnBlock.isLog) getIDOrientable(block, oxnBlock, id)
        else return id
    }

    private fun getIDDirectional(block: Block, oxnBlock: DirectionalBlock, id: String): String = when (block.direction) {
        Direction.NORTH -> oxnBlock.northBlock
        Direction.SOUTH -> oxnBlock.southBlock
        Direction.EAST -> oxnBlock.eastBlock
        Direction.WEST -> oxnBlock.westBlock
        Direction.UP -> if (oxnBlock.isDropper) oxnBlock.upBlock else id
        Direction.DOWN -> if (oxnBlock.isDropper) oxnBlock.downBlock else id
        else -> id
    }

    private fun getIDOrientable(block: Block, oxnBlock: DirectionalBlock, id: String): String = when (block.direction) {
        Direction.X -> oxnBlock.xBlock
        Direction.Y -> oxnBlock.yBlock
        Direction.Z -> oxnBlock.zBlock
        else -> id
    }
}