package dev.rolypolyvole.slimesmp.mechanics

import it.unimi.dsi.fastutil.HashCommon
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.BlockTags
import net.minecraft.world.level.Level
import net.minecraft.world.level.LightLayer
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.levelgen.structure.BoundingBox

object NetherrackErosion {
    private const val STAGES = 10
    private const val MIN_GRACE_TICKS = 300
    private const val MAX_GRACE_TICKS = 600
    private const val MIN_EROSION_TICKS = 400
    private const val MAX_EROSION_TICKS = 1200
    private const val COVERED_CHECK_TICKS = 200

    private val stages = mutableMapOf<BlockPos, Int>()

    @JvmStatic
    fun start(level: ServerLevel, pos: BlockPos) {
        if (level.dimension() != Level.OVERWORLD) return

        resetStage(level, pos)
        level.blockTicks.clearArea(BoundingBox(pos))
        schedule(level, pos, level.random.nextIntBetweenInclusive(MIN_GRACE_TICKS, MAX_GRACE_TICKS))
    }

    @JvmStatic
    fun tick(level: ServerLevel, pos: BlockPos) {
        if (level.dimension() != Level.OVERWORLD) return

        if (!isExposed(level, pos)) {
            resetStage(level, pos)
            schedule(level, pos, COVERED_CHECK_TICKS)
            return
        }

        val stage = (stages[pos] ?: 0) + 1

        if (stage >= STAGES) {
            resetStage(level, pos)
            level.destroyBlock(pos, false)
            return
        }

        stages[pos.immutable()] = stage
        level.destroyBlockProgress(crackId(pos), pos, stage - 1)
        schedule(level, pos, stageTicks(pos))
    }

    @JvmStatic
    fun resetStage(level: ServerLevel, pos: BlockPos) {
        if (stages.remove(pos) != null) {
            level.destroyBlockProgress(crackId(pos), pos, -1)
        }
    }

    private fun crackId(pos: BlockPos): Int = HashCommon.mix(pos.asLong()).toInt() or Int.MIN_VALUE

    private fun schedule(level: ServerLevel, pos: BlockPos, delay: Int) {
        level.scheduleTick(pos, Blocks.NETHERRACK, delay)
    }

    private fun stageTicks(pos: BlockPos): Int {
        val range = MAX_EROSION_TICKS - MIN_EROSION_TICKS + 1
        val erosionTicks = MIN_EROSION_TICKS + Math.floorMod(HashCommon.mix(pos.asLong()), range)

        return erosionTicks / (STAGES - 1)
    }

    private fun isExposed(level: ServerLevel, pos: BlockPos): Boolean {
        if (level.getBlockState(pos.above()).`is`(BlockTags.FIRE)) return false

        return Direction.entries.any {
            val neighbor = pos.relative(it)
            level.isLoaded(neighbor) && level.getBrightness(LightLayer.SKY, neighbor) > 0
        }
    }
}
