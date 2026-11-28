package net.sonunte.hexkinetics.common.casting.actions.spells

import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.casting.*
import at.petrak.hexcasting.api.casting.castables.*
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import net.minecraft.commands.arguments.EntityAnchorArgument
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3

object OpRotateSpell : SpellAction {

	override val argc = 2

	override fun execute(args: List<Iota>, ctx: CastingEnvironment): SpellAction.Result {
		val target = args.getEntity(ctx.world, 0, argc)
		val rotation = args.getVec3(1, argc)
		val position = target.position()
		ctx.assertEntityInRange(target)
		val dvec = target.lookAngle.scale(1.0)

		return SpellAction.Result(
			Spell(target, rotation),
			if (target is Player && target !== ctx.castingEntity)
			{
				MediaConstants.SHARD_UNIT
			}else
			{
				(MediaConstants.DUST_UNIT * 0.125).toLong()
			},
			listOf(ParticleSpray.burst(position.add(dvec), 1.9, 100))
		)
	}

	private data class Spell(val target: Entity, val rotation: Vec3) : RenderedSpell {

		val targetLookAt = target.position().add(rotation.normalize())
		val anchor = EntityAnchorArgument.Anchor.FEET
		override fun cast(ctx: CastingEnvironment) {
			target.lookAt(anchor, targetLookAt)

		}
	}
}