package dev.fyredeft.vectors;

import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;

/** Forge 1.16.5 entry point. Client classes are loaded only on the physical client. */
@Mod(Vectors.MOD_ID)
public final class Vectors {
    public static final String MOD_ID = "vectors";
    public Vectors() {
        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> ClientRuntime::init);
    }
}
