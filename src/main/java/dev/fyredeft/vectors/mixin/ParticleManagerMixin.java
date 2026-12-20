package dev.fyredeft.vectors.mixin;

import dev.fyredeft.vectors.ClientRuntime;
import dev.vector.core.ParticleBudget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies the portable per-tick admission budget before a particle enters render queues. */
@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    private static final ParticleBudget VECTORS_BUDGET = new ParticleBudget();

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void vectors$admitParticle(Particle particle, CallbackInfo ci) {
        if (!ClientRuntime.CONFIG.particles) {
            ci.cancel();
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (particle == null || minecraft.player == null) return;
        long tick = minecraft.world == null ? 0L : minecraft.world.getGameTime();
        ParticlePositionAccessor position = (ParticlePositionAccessor) particle;
        double dx = position.vectors$getX() - minecraft.player.getPosX();
        double dy = position.vectors$getY() - minecraft.player.getPosY();
        double dz = position.vectors$getZ() - minecraft.player.getPosZ();
        double distanceSquared = dx * dx + dy * dy + dz * dz;
        if (!VECTORS_BUDGET.allow(tick, distanceSquared,
                ClientRuntime.effectiveParticleBudget(), ClientRuntime.CONFIG.particleDistance)) {
            ci.cancel();
        }
    }
}
