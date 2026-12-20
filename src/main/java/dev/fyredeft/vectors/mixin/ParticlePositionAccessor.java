package dev.fyredeft.vectors.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import net.minecraft.client.particle.Particle;

@Mixin(Particle.class)
public interface ParticlePositionAccessor {
    @Accessor("x") double vectors$getX();
    @Accessor("y") double vectors$getY();
    @Accessor("z") double vectors$getZ();
}
