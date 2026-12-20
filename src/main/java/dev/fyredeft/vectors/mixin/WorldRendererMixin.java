package dev.fyredeft.vectors.mixin;

import dev.fyredeft.vectors.ClientRuntime;
import dev.fyredeft.vectors.render.LegacyTerrainRenderer;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.culling.ClippingHelper;
import com.mojang.blaze3d.matrix.MatrixStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hooks the existing 1.16.5 terrain loop. The original modern GPU batcher is
 * intentionally not enabled on this legacy path; only layer-list traversal
 * is changed, while vanilla retains all GL state and draw submission.
 */
@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {
    @Shadow @Final private ObjectList<?> renderChunks;

    @Inject(method = "setupRender", at = @At("RETURN"))
    private void vectors$prepareTerrainLayers(ActiveRenderInfo camera,
                                               ClippingHelper frustum,
                                               boolean spectator,
                                               int renderDistance,
                                               boolean renderBlockEntities,
                                               CallbackInfo ci) {
        LegacyTerrainRenderer.prepare(renderChunks);
    }

    @Inject(method = "renderChunkLayer", at = @At("HEAD"))
    private void vectors$beginTerrainLayer(RenderType layer, MatrixStack stack,
                                           double x, double y, double z,
                                           CallbackInfo ci) {
        LegacyTerrainRenderer.beginLayer(layer);
    }

    @Redirect(
        method = "renderChunkLayer",
        at = @At(
            value = "INVOKE",
            target = "Lit/unimi/dsi/fastutil/objects/ObjectList;listIterator(I)Lit/unimi/dsi/fastutil/objects/ObjectListIterator;"
        )
    )
    private ObjectListIterator<?> vectors$filteredTerrainIterator(ObjectList<?> source, int index) {
        return LegacyTerrainRenderer.iterator(source, index);
    }

    @Inject(method = "renderChunkLayer", at = @At("RETURN"))
    private void vectors$endTerrainLayer(RenderType layer, MatrixStack stack,
                                         double x, double y, double z,
                                         CallbackInfo ci) {
        LegacyTerrainRenderer.endLayer();
    }

    @Inject(method = "renderSnowAndRain", at = @At("HEAD"), cancellable = true)
    private void vectors$weatherToggle(net.minecraft.client.renderer.LightTexture lightTexture,
                                      float partialTicks, double x, double y, double z,
                                      CallbackInfo ci) {
        if (!ClientRuntime.CONFIG.weather) ci.cancel();
    }

    @Inject(method = {"setLevel", "allChanged", "close"}, at = @At("HEAD"))
    private void vectors$clearTerrainCache(CallbackInfo ci) {
        LegacyTerrainRenderer.clear();
    }
}
