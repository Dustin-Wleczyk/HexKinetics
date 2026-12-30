package net.sonunte.hexkinetics.common.casting.actions.spells

import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getVec3
import at.petrak.hexcasting.api.casting.iota.Iota
import net.sonunte.hexkinetics.xplat.IXplatAbstractions
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.RailBlock.SHAPE
import net.minecraft.world.level.block.state.properties.BlockStateProperties.*
import net.minecraft.world.level.block.state.properties.RailShape
import net.minecraft.world.phys.Vec3
import kotlin.math.abs


object OpRotateBlockSpell : SpellAction {

	override val argc = 2
	private const val COST = (MediaConstants.DUST_UNIT * 0.125).toLong()

	override fun execute(args: List<Iota>, ctx: CastingEnvironment): SpellAction.Result {
		val target = args.getVec3(0, argc)
		val rotation = args.getVec3(1, argc)
		ctx.assertVecInRange(target)

		return SpellAction.Result(
			Spell(target, rotation),
			COST.toLong(),
			listOf(ParticleSpray.burst(target, 2.0, 100))
		)
	}

	private data class Spell(val target: Vec3, val rotation: Vec3) : RenderedSpell {

		override fun cast(ctx: CastingEnvironment) {
			val blockPos = BlockPos.containing(target)
			val blockDirection = getDirectionFromVector(rotation.normalize())
			val blockState = ctx.world.getBlockState(blockPos)

			if (!ctx.canEditBlockAt(blockPos) || !IXplatAbstractions.INSTANCE.isBreakingAllowed(ctx.world, blockPos, blockState, ctx.castingEntity))
				return

			setBlockDirection(ctx.world, blockPos, blockDirection)
		}
	}

	private fun setBlockDirection(world: ServerLevel, blockPos: BlockPos, newDirection: Direction) {
		val blockState = world.getBlockState(blockPos)
		val block = blockState.block

		if (block.explosionResistance >= 600)
			return

		if (!blockState.properties.contains(FACING) && !blockState.properties.contains(SHAPE) && !blockState.properties.contains(FACING_HOPPER) && !blockState.properties.contains(HORIZONTAL_FACING) && !blockState.properties.contains(VERTICAL_DIRECTION))
			return

		if (blockState.properties.contains(SHAPE)) {
			val modifiedState = blockState.setValue(SHAPE, getRailShapeFromDirection(newDirection))
			world.setBlockAndUpdate(blockPos, modifiedState)
			world.updateNeighborsAt(blockPos, block)
		}
		if (blockState.properties.contains(FACING)) {
			val modifiedState = blockState.setValue(FACING, newDirection)
			world.setBlockAndUpdate(blockPos, modifiedState)
			world.updateNeighborsAt(blockPos, block)
		}
		if (blockState.properties.contains(FACING_HOPPER)) {
			val modifiedState = blockState.setValue(FACING_HOPPER, if (newDirection == Direction.UP) Direction.DOWN else newDirection)
			world.setBlockAndUpdate(blockPos, modifiedState)
			world.updateNeighborsAt(blockPos, block)
		}
		if (blockState.properties.contains(HORIZONTAL_FACING)) {
			val modifiedState = blockState.setValue(HORIZONTAL_FACING, if (newDirection == Direction.UP || newDirection == Direction.DOWN) changeDirectionToHorizontal(newDirection) else newDirection)
			world.setBlockAndUpdate(blockPos, modifiedState)
			world.updateNeighborsAt(blockPos, block)
		}
		if (blockState.properties.contains(VERTICAL_DIRECTION)) {
			if (newDirection == Direction.EAST || newDirection == Direction.WEST || newDirection == Direction.NORTH || newDirection == Direction.SOUTH)
				return

			val modifiedState = blockState.setValue(VERTICAL_DIRECTION, newDirection)
			world.setBlockAndUpdate(blockPos, modifiedState)
			world.updateNeighborsAt(blockPos, block)
		}
	}

	private fun getDirectionFromVector(vector: Vec3): Direction {
		val xD = abs(vector.x)
		val yD = abs(vector.y)
		val zD = abs(vector.z)

		return when {
			xD > zD && xD >= yD -> {
				if (vector.x > 0) Direction.EAST else Direction.WEST
			}
			yD > xD && yD > zD -> {
				if (vector.y > 0) Direction.UP else Direction.DOWN
			}
			else -> {
				if (vector.z > 0) Direction.SOUTH else Direction.NORTH
			}
		}
	}

	private fun changeDirectionToHorizontal(dir: Direction): Direction {
		return when (dir) {
			Direction.WEST -> Direction.WEST
			Direction.EAST -> Direction.EAST
			Direction.NORTH -> Direction.NORTH
			Direction.SOUTH -> Direction.SOUTH
			else -> Direction.NORTH //Default to NORTH if direction is not recognized
		}
	}

	private fun getRailShapeFromDirection(direction: Direction): RailShape {
		return when (direction) {
			Direction.NORTH -> RailShape.NORTH_SOUTH
			Direction.EAST -> RailShape.EAST_WEST
			Direction.SOUTH -> RailShape.NORTH_SOUTH
			Direction.WEST -> RailShape.EAST_WEST
			else -> RailShape.NORTH_SOUTH // Default to NORTH_SOUTH if direction is not recognized
		}
	}


}