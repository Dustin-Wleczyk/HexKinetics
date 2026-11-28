package net.sonunte.hexkinetics.common.casting.actions.spells

import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.mod.HexTags
import at.petrak.hexcasting.api.casting.*
import at.petrak.hexcasting.api.casting.castables.*
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapImmuneEntity
import at.petrak.hexcasting.common.casting.actions.spells.great.OpTeleport
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import kotlin.math.absoluteValue
import kotlin.math.floor

object OpLesserTeleport : SpellAction {

	override val argc = 2
	private const val COST = (MediaConstants.DUST_UNIT * 0.2).toInt()

	override fun execute(args: List<Iota>, ctx: CastingEnvironment): SpellAction.Result {
		val entity = args.getEntity(ctx.world, 0, argc)
		val number = args.getNumOrVec(1, argc)
		val position = entity.position()
		val fractionx = Mth.clamp(number.map({ num -> num.absoluteValue }, { vec -> vec.x.absoluteValue }), 0.0001, 99.99999999)
		val fractiony = Mth.clamp(number.map({ num -> num.absoluteValue }, { vec -> vec.y.absoluteValue }), 0.0001, 99.99999999)
		val fractionz = Mth.clamp(number.map({ num -> num.absoluteValue }, { vec -> vec.z.absoluteValue }), 0.0001, 99.99999999)
		ctx.assertEntityInRange(entity)

		if (entity.type.builtInRegistryHolder().`is`(HexTags.Entities.CANNOT_TELEPORT))
			throw MishapImmuneEntity(entity)

		return SpellAction.Result(
			Spell(entity, fractionx, fractiony, fractionz),
			COST.toLong(),
			listOf(ParticleSpray.burst(position, 1.0))
		)
	}

	private data class Spell(val entity: Entity, val fractionx: Double, val fractiony: Double, val fractionz: Double) : RenderedSpell {
		override fun cast(ctx: CastingEnvironment) {
			val pos = entity.position()

			OpTeleport.teleportRespectSticky(entity, Vec3(floor(pos.x) - pos.x, 0.0, floor(pos.z) - pos.z), ctx.world)

			OpTeleport.teleportRespectSticky(entity, Vec3(calculateTeleportAxis(pos.x, fractionx), 0.0, 0.0), ctx.world)
			OpTeleport.teleportRespectSticky(entity, Vec3(0.0, calculateTeleportAxis(pos.y, fractiony), 0.0), ctx.world)
			OpTeleport.teleportRespectSticky(entity, Vec3(0.0, 0.0, calculateTeleportAxis(pos.z, fractionz)), ctx.world)


		}
	}

	fun calculateTeleportAxis(pos: Double, fraction: Double): Double {
		return if (pos < 0) {
			(floor(pos) + (1.0 - fraction / 100)) - floor(pos)
		} else {
			(floor(pos) + fraction / 100) - floor(pos)
		}
	}
}