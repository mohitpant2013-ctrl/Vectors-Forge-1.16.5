package dev.fyredeft.vectors;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;

/** Forge 1.16.5 entry point for the Vectors legacy core port. */
@Mod(Vectors.MOD_ID)
public final class Vectors {
    public static final String MOD_ID = "vectors";
    public Vectors() {
        MinecraftForge.EVENT_BUS.register(new ClientRuntime());
    }
}
