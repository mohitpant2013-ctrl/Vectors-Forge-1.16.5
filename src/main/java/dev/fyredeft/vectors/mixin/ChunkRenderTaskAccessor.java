package dev.fyredeft.vectors.mixin;

import java.util.concurrent.atomic.AtomicBoolean;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.client.renderer.chunk.ChunkRenderDispatcher$ChunkRender$ChunkRenderTask")
public interface ChunkRenderTaskAccessor {
    @Accessor("distAtCreation") double vectors$getDistanceAtCreation();
    @Accessor("isCancelled") AtomicBoolean vectors$getCancelled();
}
