package net.sonunte.hexkinetics.common.casting.actions.spells

import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getVec3
import at.petrak.hexcasting.api.casting.iota.Iota
import net.minecraft.world.entity.projectile.*
import net.minecraft.world.entity.projectile.arrow.*
import net.minecraft.world.entity.projectile.throwableitemprojectile.*
import net.minecraft.world.entity.projectile.hurtingprojectile.*
import net.minecraft.world.item.*
import net.minecraft.world.phys.Vec3
import java.util.function.Predicate

object OpPlaceProjectile : SpellAction {

	override val argc = 1
	private const val COST = MediaConstants.SHARD_UNIT

	override fun execute(args: List<Iota>, ctx: CastingEnvironment): SpellAction.Result {
		val vec = args.getVec3(0, argc)
		ctx.assertVecInRange(vec)

		return SpellAction.Result(
			Spell(vec),
			COST.toLong(),
			listOf(ParticleSpray.burst(vec, 0.7))
		)
	}

    private data class Spell(val vec: Vec3) : RenderedSpell {
        override fun cast(ctx: CastingEnvironment) {
            val source = ctx.getHeldItemToOperateOn {
                it.item is ArrowItem || it.item is EnderpearlItem || it.item is SpectralArrowItem
                    || it.item is TippedArrowItem || it.item is SnowballItem || it.item is EggItem
                    || it.item is TridentItem || it.item is EnderEyeItem || it.item is FireChargeItem
            }?.stack() ?: return
            val ammunition = source.copyWithCount(1)
            val matches = Predicate<ItemStack> { ItemStack.isSameItemSameComponents(it, ammunition) }
            if (!ctx.withdrawItem(matches, 1, false)) return
            val caster = ctx.castingEntity
            val world = ctx.world
            val projectile = when (ammunition.item) {
                Items.ARROW, Items.TIPPED_ARROW -> Arrow(world, caster ?: return, ammunition, null)
                Items.ENDER_PEARL -> ThrownEnderpearl(world, caster ?: return, ammunition)
                Items.SPECTRAL_ARROW -> SpectralArrow(world, caster ?: return, ammunition, null)
                Items.SNOWBALL -> Snowball(world, vec.x, vec.y, vec.z, ammunition)
                Items.EGG -> ThrownEgg(world, vec.x, vec.y, vec.z, ammunition)
                Items.TRIDENT -> ThrownTrident(world, caster ?: return, ammunition)
                Items.ENDER_EYE -> EyeOfEnder(world, vec.x, vec.y, vec.z)
                Items.FIRE_CHARGE -> SmallFireball(world, vec.x, vec.y, vec.z, Vec3.ZERO)
                else -> return
            }
            if (projectile is Projectile) projectile.owner = caster
            projectile.setPos(vec)
            if (world.addFreshEntity(projectile) && !ctx.withdrawItem(matches, 1, true)) projectile.discard()
        }
    }
}
