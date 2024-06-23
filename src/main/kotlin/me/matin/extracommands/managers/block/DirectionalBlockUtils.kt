package me.matin.extracommands.managers.block

import io.th0rgal.oraxen.api.OraxenBlocks
import io.th0rgal.oraxen.mechanics.provided.gameplay.custom_block.noteblock.NoteBlockMechanic
import io.th0rgal.oraxen.mechanics.provided.gameplay.custom_block.noteblock.directional.DirectionalBlock
import me.matin.extracommands.managers.DependencyManager
import org.bukkit.Axis
import org.bukkit.Location
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.block.data.BlockData
import org.bukkit.block.data.Directional
import org.bukkit.block.data.Orientable

object DirectionalBlockUtils {

    enum class Direction(val blockFace: BlockFace?, val axis: Axis?) {
        X(null, Axis.X),
        Y(null, Axis.Y),
        Z(null, Axis.Z),
        NORTH(BlockFace.NORTH, null),
        SOUTH(BlockFace.SOUTH, null),
        EAST(BlockFace.EAST, null),
        WEST(BlockFace.WEST, null),
        UP(BlockFace.UP, null),
        DOWN(BlockFace.DOWN, null);

        infix fun isLog(boolean: Boolean): Boolean = when (this) {
            X, Y, Z -> boolean
            else -> false
        }

        infix fun isFurnace(boolean: Boolean): Boolean = when (this) {
            NORTH, SOUTH, EAST, WEST -> boolean
            else -> false
        }

        infix fun isDropper(boolean: Boolean): Boolean = when (this) {
            UP, DOWN -> boolean
            else -> false
        }
    }

    private fun getDirection(block: Block, blockData: BlockData): Direction? {
        if (!DependencyManager.oraxen || !OraxenBlocks.isOraxenNoteBlock(block)) return getVanillaDirection(blockData)
        val noteBlock = OraxenBlocks.getNoteBlockMechanic(block)!!
        if (!noteBlock.isDirectional) return null
        return getOraxenDirection(noteBlock)
    }

    private fun getOraxenDirection(block: NoteBlockMechanic): Direction? {
        val parentBlock = if (!block.directional()!!.isParentBlock) OraxenBlocks.getNoteBlockMechanic(block.directional()!!.parentBlock)!!.directional()!! else block.directional()!!
        val direction = when (block.itemID) {
            parentBlock.xBlock -> Direction.X
            parentBlock.yBlock -> Direction.Y
            parentBlock.zBlock -> Direction.Z
            parentBlock.northBlock -> Direction.NORTH
            parentBlock.southBlock -> Direction.SOUTH
            parentBlock.eastBlock -> Direction.EAST
            parentBlock.westBlock -> Direction.WEST
            parentBlock.upBlock -> Direction.UP
            parentBlock.downBlock -> Direction.DOWN
            else -> return null
        }
        if (direction isLog parentBlock.isLog || direction isFurnace parentBlock.isFurnace || direction isDropper parentBlock.isDropper) return direction
        return null
    }

    private fun getVanillaDirection(blockData: BlockData): Direction? = when (blockData) {
        is Directional -> {
            when (blockData.facing) {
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
            when (blockData.axis) {
                Axis.X -> Direction.X
                Axis.Y -> Direction.Y
                Axis.Z -> Direction.Z
            }
        }
        else -> null
    }

    enum class DirectionType {
        ORIENTABLE,
        DIRECTIONAL,
    }

    private infix fun Block.isDirectional(type: DirectionType): Boolean {
        with (getDirection(this, this.blockData)) {
            this ?: return false
            return when {
                isLog(true) -> type == DirectionType.ORIENTABLE
                isFurnace(true) || isDropper(true) -> type == DirectionType.DIRECTIONAL
                else -> false
            }
        }
    }

    @JvmStatic
    fun getBlockData(blockData: BlockData, block: Block): BlockData {
        val data = block.blockData
        return if (block isDirectional DirectionType.DIRECTIONAL && data is Directional) getBlockDataDirectional(blockData, block, data)
        else if (block isDirectional DirectionType.ORIENTABLE && data is Orientable) getBlockDataOrientable(blockData, block, data)
        else data
    }

    private fun getBlockDataDirectional(oldData: BlockData, block: Block, newData: Directional): BlockData {
        newData.facing = getDirection(block, oldData)?.blockFace ?: BlockFace.NORTH
        return newData
    }

    private fun getBlockDataOrientable(oldData: BlockData, block: Block, newData: Orientable): BlockData {
        newData.axis = getDirection(block, oldData)?.axis ?: Axis.Y
        return newData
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

    private fun getIDDirectional(block: Block, oxnBlock: DirectionalBlock, id: String): String = when (getDirection(block, block.blockData)) {
        Direction.NORTH -> oxnBlock.northBlock
        Direction.SOUTH -> oxnBlock.southBlock
        Direction.EAST -> oxnBlock.eastBlock
        Direction.WEST -> oxnBlock.westBlock
        Direction.UP -> if (oxnBlock.isDropper) oxnBlock.upBlock else id
        Direction.DOWN -> if (oxnBlock.isDropper) oxnBlock.downBlock else id
        else -> id
    }

    private fun getIDOrientable(block: Block, oxnBlock: DirectionalBlock, id: String): String = when (getDirection(block, block.blockData)) {
        Direction.X -> oxnBlock.xBlock
        Direction.Y -> oxnBlock.yBlock
        Direction.Z -> oxnBlock.zBlock
        else -> id
    }
}