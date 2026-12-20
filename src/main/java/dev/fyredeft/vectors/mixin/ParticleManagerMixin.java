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

/** Applies a bounded per-tick particle admission budget without touching particle internals. */
@Mixin(ParticleManager.class)
public abstract class ParticleManagerMixin {
    private static final ParticleBudget VECTORS_BUDGET = new ParticleBudget();

    @Inject(method = "addEffect", at = @At("HEAD"), cancellable = true)
    private void vectors$admitParticle(Particle particle, CallbackInfo ci) {
        if (!ClientRuntime.CONFIG.particles) {
            ci.cancel();
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (particle == null || minecraft.world == null) return;
        long tick = minecraft.world.getGameTime();
        if (!VECTORS_BUDGET.allow(tick, 0.0D,
                ClientRuntime.effectiveParticleBudget(), Integer.MAX_VALUE)) {
            ci.cancel();
        }
    }
}
