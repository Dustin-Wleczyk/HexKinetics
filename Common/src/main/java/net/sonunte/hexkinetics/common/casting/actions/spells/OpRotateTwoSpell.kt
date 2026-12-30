package net.sonunte.hexkinetics.common.casting.actions.spells

import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.casting.*
import at.petrak.hexcasting.api.casting.castables.*
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.phys.Vec3
import kotlin.math.atan2

object OpRotateTwoSpell : SpellAction {

	// Together with Momentum Swap it is basically Absolute Dominion.  https://discord.com/channels/936370934292549712/1073666769551642624/1073981253340123196

	override val argc = 2
	private const val COST = (MediaConstants.DUST_UNIT * 0.75).toLong()

	override fun execute(args: List<Iota>, ctx: CastingEnvironment): SpellAction.Result {
		val target = args.getEntity(ctx.world, 0, argc)
		val rotation = args.getVec3(1, argc)
		val position = target.position()
		ctx.assertEntityInRange(target)
		val dvec = target.lookAngle.scale(1.0)

		return SpellAction.Result(
			Spell(target, rotation),
			COST.toLong(),
			listOf(ParticleSpray.burst(position.add(dvec), 1.9, 100))
		)
	}

	private data class Spell(val target: Entity, val rotation: Vec3) : RenderedSpell {
        override fun cast(ctx: CastingEnvironment) {
            rotateEntityMotion(target, rotation.normalize(), ctx)
        }
	}

    private fun rotateEntityMotion(entity: Entity, rotation: Vec3, ctx: CastingEnvironment) {
        // Get the current force of motion of the entity
        val motion = entity.deltaMovement.length() - 0.01

        // Rotate the motion
        val rotatedMotionX = motion * rotation.x
        val rotatedMotionY = motion * rotation.y
        val rotatedMotionZ = motion * rotation.z

        // Set the new rotated motion to the entity
		entity.lerpMotion(Vec3(rotatedMotionX, rotatedMotionY, rotatedMotionZ))
		entity.syncVelocity = true
    }

}