package net.sonunte.hexkinetics.common.casting.actions.great_spells

import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.casting.*
import at.petrak.hexcasting.api.casting.castables.*
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player

object OpZeroG : SpellAction {

	override fun hasCastingSound(env:CastingEnvironment)=env.isEnlightened
 override fun awardsCastingStat(env:CastingEnvironment)=env.isEnlightened
 override val argc = 2
	private val entityTicks = HashMap<Entity, Int>()
	private var ticks = 0
	

	override fun execute(args: List<Iota>, ctx: CastingEnvironment): SpellAction.Result {
		val target = args.getEntity(ctx.world, 0, argc)
		val time = args.getDouble(1, argc)

		ctx.assertEntityInRange(target)


		return SpellAction.Result(
			Spell(target, time),
			if (time in 0.0..1.0){
				time.toLong() * MediaConstants.DUST_UNIT
			}else{
				(time * 2).toLong() * MediaConstants.DUST_UNIT
			},
			listOf(ParticleSpray.burst(target.position().add(0.0, target.eyeHeight / 2.0, 0.0),1.0)),
		)
	}

	private data class Spell(val target: Entity, val time: Double) : RenderedSpell {
		override fun cast(ctx: CastingEnvironment) {
            if (!ctx.isEnlightened) {
                val player = ctx.castingEntity as? net.minecraft.server.level.ServerPlayer
                if (player != null) {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("hexcasting.message.cant_great_spell"))
                    at.petrak.hexcasting.api.HexAPI.instance().failedGreatSpell(player)
                }
                return
            }

			if (!target.isNoGravity || entityTicks.containsKey(target)) {
				ticks = time.toInt() * 20
				entityTicks[target] = ticks
				target.isNoGravity = true
				target.syncVelocity = true
			}
		}
	}

	@JvmStatic
	fun tickZeroGEntities() {
		val it: MutableIterator<MutableMap.MutableEntry<Entity, Int>> = entityTicks.iterator()
		while (it.hasNext()) {
			val next = it.next()
			val entity = next.key
			val ticks = next.value

			if (!entity.isRemoved && ticks > 0) {
				if(entity is Player && entity.isFallFlying)
				{
					entity.resetFallDistance()
					entityTicks[entity] = ticks - 1
				}else
				{
					entity.resetFallDistance()
					entity.push(
						entity.deltaMovement.x * 0.1,
						entity.deltaMovement.y * 0.01,
						entity.deltaMovement.z * 0.1
					)
					entity.syncVelocity = true
					entityTicks[entity] = ticks - 1
				}
			} else {
				it.remove()
				entityTicks.remove(entity)
				entity.isNoGravity = false
			}
		}
	}

	@JvmStatic
	fun unloadZeroGEntity(entity: Entity) {
		if (entityTicks.remove(entity) != null) {
			entity.isNoGravity = false
		}
	}
}