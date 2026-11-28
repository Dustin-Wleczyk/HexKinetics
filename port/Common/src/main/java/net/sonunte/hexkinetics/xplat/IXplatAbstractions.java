package net.sonunte.hexkinetics.xplat;

import java.util.ServiceLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface IXplatAbstractions {
    boolean isBreakingAllowed(Level level, BlockPos position, BlockState state, Entity caster);

    IXplatAbstractions INSTANCE = ServiceLoader.load(IXplatAbstractions.class, IXplatAbstractions.class.getClassLoader())
        .findFirst().orElseThrow(() -> new IllegalStateException("No HexKinetics permission provider"));
}
