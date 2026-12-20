package dev.fyredeft.vectors.mixin;

import com.mojang.blaze3d.matrix.MatrixStack;
import dev.fyredeft.vectors.ClientRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.BannerTileEntity;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Optional distance culling for tile-entity renderers; normal block models remain untouched. */
@Mixin(TileEntityRendererDispatcher.class)
public abstract class TileEntityRendererDispatcherMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void vectors$cullBlockEntities(TileEntity tileEntity, float partialTicks,
                                           MatrixStack matrices, IRenderTypeBuffer buffers,
                                           int combinedLight, CallbackInfo ci) {
        if (!ClientRuntime.CONFIG.blockEntities) {
            ci.cancel();
            return;
        }
        Entity camera = Minecraft.getInstance().getRenderViewEntity();
        if (camera == null || tileEntity == null) return;
        int limit = ClientRuntime.CONFIG.decorativeDistance;
        if (tileEntity instanceof ChestTileEntity) limit = ClientRuntime.CONFIG.chestDistance;
        else if (tileEntity instanceof SignTileEntity) limit = ClientRuntime.CONFIG.signDistance;
        else if (tileEntity instanceof BannerTileEntity) limit = ClientRuntime.CONFIG.bannerDistance;
        double dx = tileEntity.getPos().getX() + 0.5D - camera.getPosX();
        double dy = tileEntity.getPos().getY() + 0.5D - camera.getPosY();
        double dz = tileEntity.getPos().getZ() + 0.5D - camera.getPosZ();
        if (dx * dx + dy * dy + dz * dz > (double) limit * limit) ci.cancel();
    }
}
