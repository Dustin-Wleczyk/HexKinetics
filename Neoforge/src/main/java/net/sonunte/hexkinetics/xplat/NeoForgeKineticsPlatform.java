package net.sonunte.hexkinetics.xplat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

public final class NeoForgeKineticsPlatform implements IXplatAbstractions {
    @Override
    public boolean isBreakingAllowed(Level level, BlockPos position, BlockState state, Entity caster) {
        return caster instanceof Player player &&
            !NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, position, state, player)).isCanceled();
    }
}
