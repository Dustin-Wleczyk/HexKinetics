@file:Suppress("unused")

package net.sonunte.hexkinetics.common.casting

import net.neoforged.neoforge.registries.DeferredRegister
import at.petrak.hexcasting.common.lib.hex.HexActions
import at.petrak.hexcasting.api.casting.ActionRegistryEntry
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.iota.PatternIota
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import net.minecraft.resources.Identifier
import net.sonunte.hexkinetics.api.HexKineticsAPI.modLoc
import net.sonunte.hexkinetics.common.casting.actions.*
import net.sonunte.hexkinetics.common.casting.actions.great_spells.OpAcceleration
import net.sonunte.hexkinetics.common.casting.actions.great_spells.OpMoveBlock
import net.sonunte.hexkinetics.common.casting.actions.great_spells.OpZeroG
import net.sonunte.hexkinetics.common.casting.actions.math.*
import net.sonunte.hexkinetics.common.casting.actions.spells.*

object Patterns {

	@JvmField
	var PATTERNS: MutableList<Triple<HexPattern, Identifier, Action>> = ArrayList()
	@JvmField
	var PER_WORLD_PATTERNS: MutableList<Triple<HexPattern, Identifier, Action>> = ArrayList()

 val REGISTRY = DeferredRegister.create(at.petrak.hexcasting.api.HexRegistries.ACTION, "hexkinetics")
 fun registerPatterns(bus: net.neoforged.bus.api.IEventBus) { for ((p,id,a) in PATTERNS + PER_WORLD_PATTERNS) REGISTRY.register(id.path, java.util.function.Supplier { ActionRegistryEntry(p,a) }); REGISTRY.register(bus) }

	@JvmField
	val DIRECTION_LOOK = make(HexPattern.fromAngleString("waa", HexDir.EAST), modLoc("direction/const"), OpRoundedEntityLook)
	@JvmField
	val IS_VISIBLE = make(HexPattern.fromAngleString("aqadwawaw", HexDir.NORTH_WEST), modLoc("visibility/const"), OpVisibilityDistillation)
	@JvmField
	val IS_GRAVITY = make(HexPattern.fromAngleString("daad", HexDir.EAST), modLoc("is_gravity/const"), OpGravityPurification)
	@JvmField
	val VECTORS_MULTI = make(HexPattern.fromAngleString("awaqawa", HexDir.WEST), modLoc("hadamard/const"), OpVectorComponentMultiplication)
	@JvmField
	val PIXEL_RAY = make(HexPattern.fromAngleString("weqaqded", HexDir.EAST), modLoc("pixel/raycast"), OpPixelRaycast)
	@JvmField
	val SECRET = make(HexPattern.fromAngleString("qqdeewee", HexDir.SOUTH_EAST), modLoc("get_vehicle/const"), OpSecret)
	@JvmField
	val SECRET_TWO = make(HexPattern.fromAngleString("qqdeeaedeaee", HexDir.SOUTH_EAST), modLoc("get_rider/const"), OpSecretTwo)
	@JvmField
	val SECRET_THREE = make(HexPattern.fromAngleString("aadedade", HexDir.EAST), modLoc("get_shooter/const"), OpSecretThree)
	@JvmField
	val ROUND_NUM = make(HexPattern.fromAngleString("aadeeaa", HexDir.SOUTH_EAST), modLoc("round/const"), OpRoundNumber)
	@JvmField
	val VECTOR_REFLECTION = make(HexPattern.fromAngleString("qqqqqdqqqqq", HexDir.SOUTH_EAST), modLoc("reflection/const"), OpVectorReflection)
	@JvmField
	val GET_VECTORS_BY = make(HexPattern.fromAngleString("qqqqqeddedq", HexDir.SOUTH_EAST), modLoc("get_vec/const"), OpGetVectorsBy)
	@JvmField
	val GET_VECTORS_FROM = make(HexPattern.fromAngleString("qaqeeqaq", HexDir.WEST), modLoc("get_vec_from/const"), OpGetVectorsFrom)
	@JvmField
	val ROTATE_SPELL = make(HexPattern.fromAngleString("qqqadeeed", HexDir.EAST), modLoc("rotate/spell"), OpRotateSpell)
	@JvmField
	val ROTATE_TWO_SPELL = make(HexPattern.fromAngleString("eeedaqqqa", HexDir.WEST), modLoc("rotate_two/spell"), OpRotateTwoSpell)
	@JvmField
	val ROTATE_BLOCK_SPELL = make(HexPattern.fromAngleString("qqqqqaqqqwadeeed", HexDir.SOUTH_EAST), modLoc("rotate_block/spell"), OpRotateBlockSpell)
	@JvmField
	val MOTION_SWAP = make(HexPattern.fromAngleString("adaadaqedaddad", HexDir.SOUTH_WEST), modLoc("swap/spell"), OpMomentumSwap)
	@JvmField
	val LESSER_TELEPORT = make(HexPattern.fromAngleString("edqdewqaeaq", HexDir.NORTH_EAST), modLoc("lesser_teleport/spell"), OpLesserTeleport)
	@JvmField
	val PLACE_PROJECTILE = make(HexPattern.fromAngleString("weeeweede", HexDir.SOUTH_EAST), modLoc("projectile/spell"), OpPlaceProjectile)
	@JvmField
	val ZERO_G = make(HexPattern.fromAngleString("wwqqqwadaadawqqqww", HexDir.SOUTH_WEST), modLoc("zero_g/spell"), OpZeroG, true)
	@JvmField
	val ACCELERATION = make(HexPattern.fromAngleString("wqeqaaeeeweeeaaqeqqaaq", HexDir.SOUTH_WEST), modLoc("fast/spell"), OpAcceleration, true)
	@JvmField
	val MOVE_BLOCK = make(HexPattern.fromAngleString("eeqeeqeeeqeeqdeeqeqqwqqqeeqeqqwqq", HexDir.SOUTH_EAST), modLoc("move_block/spell"), OpMoveBlock, true)

	private fun make (pattern: HexPattern, location: Identifier, operator: Action, isPerWorld: Boolean = false): PatternIota {
		val triple = Triple(pattern, location, operator)
		if (isPerWorld)
			PER_WORLD_PATTERNS.add(triple)
		else
			PATTERNS.add(triple)
		return PatternIota(pattern)
	}
}