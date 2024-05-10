package me.matin.extracommands.managers

import org.bukkit.Material
import org.bukkit.block.Block
import org.bukkit.entity.Player
import org.bukkit.util.BlockIterator
import java.util.*

object Extras {

    private fun lookingBlock(p: Player): Block {
        val iter = BlockIterator(p, 10)
        var lastBlock = iter.next()
        while (iter.hasNext()) {
            lastBlock = iter.next()
            if (lastBlock.type == Material.AIR) {
                continue
            }
            break
        }
        return lastBlock
    }

    @JvmStatic
    fun getLookingBlockTC(type: BlockLocationType, player: Player, location: MutableList<String?>): List<String?> {
        val lastBlock = lookingBlock(player)
        val x = lastBlock.x.toString()
        val y = lastBlock.y.toString()
        val z = lastBlock.z.toString()
        val world = lastBlock.world.name.lowercase(Locale.getDefault())
        when (type) {
            BlockLocationType.X -> {
                location.add(x)
                location.add("$x $y")
                location.add("$x $y $z")
                location.add("$x $y $z $world")
            }

            BlockLocationType.Y -> {
                location.add(y)
                location.add("$y $z")
                location.add("$z $world")
            }

            BlockLocationType.Z -> {
                location.add(z)
                location.add("$z $world")
            }
        }
        return location
    }

    enum class BlockLocationType {
        X, Y, Z
    }
}
