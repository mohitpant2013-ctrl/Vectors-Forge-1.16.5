package dev.fyredeft.vectors.mixin;

import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Accesses the section reference held by WorldRenderer's private render-info node. */
@Mixin(targets = "net.minecraft.client.renderer.WorldRenderer$LocalRenderInformationContainer")
public interface RenderSectionAccessor {
    @Accessor("chunk")
    ChunkRenderDispatcher.ChunkRender vectors$getChunk();
}
