package dev.fyredeft.vectors;

import dev.vector.core.AdaptiveController;
import dev.vector.core.ConfigManager;
import dev.vector.core.FrameHistory;
import dev.vector.core.FrameStatistics;
import dev.vector.core.LegacyConfigMigration;
import dev.vector.core.VectorConfig;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderTickEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.loading.FMLPaths;
import org.lwjgl.glfw.GLFW;

/** Client-only runtime: persistent settings, frame telemetry, overlay and conservative entity distance culling. */
public final class ClientRuntime {
    public static VectorConfig CONFIG = new VectorConfig();
    public static final FrameHistory HISTORY = new FrameHistory(600);
    public static final AdaptiveController ADAPTIVE = new AdaptiveController();
    private static ConfigManager STORE;
    private static KeyBinding settingsKey;
    private long frameStart;
    private long lastWindow;
    private FrameStatistics latest = FrameStatistics.calculate(new double[0]);

    private ClientRuntime() { }

    public static void init() {
        try {
            Path gameDir = FMLPaths.GAMEDIR.get();
            Path configDir = FMLPaths.CONFIGDIR.get();
            LegacyConfigMigration.copy(gameDir);
            Files.createDirectories(configDir);
            Path configPath = configDir.resolve("vectors.json");
            Path legacy = gameDir.resolve("vectors.json");
            if (!Files.exists(configPath) && Files.isRegularFile(legacy)) {
                Files.copy(legacy, configPath);
            }
            STORE = new ConfigManager(configPath);
            CONFIG = STORE.get();
        } catch (Exception ignored) {
            CONFIG = new VectorConfig();
        }
        settingsKey = new KeyBinding("key.vectors.settings", GLFW.GLFW_KEY_O, "key.categories.misc");
        ClientRegistry.registerKeyBinding(settingsKey);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new ClientRuntime());
    }

    public static void saveConfig() {
        if (STORE != null) STORE.set(CONFIG);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || settingsKey == null) return;
        while (settingsKey.isPressed()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.currentScreen == null) mc.displayGuiScreen(new VectorConfigScreen(null));
        }
    }

    @SubscribeEvent
    public void onRenderTick(RenderTickEvent event) {
        if (event.phase == RenderTickEvent.Phase.START) {
            frameStart = System.nanoTime();
            return;
        }
        if (frameStart == 0L) return;
        long now = System.nanoTime();
        HISTORY.add(now, (now - frameStart) / 1_000_000.0);
        if (lastWindow == 0L) lastWindow = now;
        if (now - lastWindow >= 1_000_000_000L) {
            int count = Math.min(600, Math.max(1, CONFIG.historySeconds * 60));
            latest = FrameStatistics.calculate(HISTORY.snapshot(now, count));
            ADAPTIVE.update(now, latest, CONFIG, false);
            lastWindow = now;
        }
    }

    @SubscribeEvent
    public void onLivingRender(RenderLivingEvent.Pre<?, ?> event) {
        if (!CONFIG.entities) return;
        Minecraft mc = Minecraft.getInstance();
        ClientPlayerEntity camera = mc.player;
        if (camera == null) return;
        if (event.getEntity() instanceof PlayerEntity || event.getEntity().isGlowing()) return;
        double maxDistance = Math.max(CONFIG.passiveDistance, CONFIG.hostileDistance);
        if (event.getEntity().getDistanceSq(camera) > maxDistance * maxDistance) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (!CONFIG.overlay || event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || (CONFIG.overlayHideScreens && mc.currentScreen != null)) return;
        int width = mc.getMainWindow().getScaledWidth();
        int height = mc.getMainWindow().getScaledHeight();
        int x = CONFIG.overlayPosition == 1 || CONFIG.overlayPosition == 3 ? width - 112 : 6;
        int y = CONFIG.overlayPosition == 2 || CONFIG.overlayPosition == 3 ? height - 34 : 6;
        int line = 0;
        if (CONFIG.overlayFps) {
            mc.fontRenderer.drawStringWithShadow(event.getMatrixStack(), "FPS " + mc.debugFPS, x, y + line, 0xFFFFFFFF);
            line += 10;
        }
        if (CONFIG.overlayFrameTime) {
            mc.fontRenderer.drawStringWithShadow(event.getMatrixStack(),
                    String.format(java.util.Locale.ROOT, "%.1f ms", HISTORY.latest()), x, y + line, 0xFFFFFFFF);
            line += 10;
        }
        if (CONFIG.overlayAverage) {
            mc.fontRenderer.drawStringWithShadow(event.getMatrixStack(),
                    String.format(java.util.Locale.ROOT, "AVG %.0f FPS", latest.averageFps()), x, y + line, 0xFFFFFFFF);
            line += 10;
        }
        if (CONFIG.overlayLow) {
            mc.fontRenderer.drawStringWithShadow(event.getMatrixStack(),
                    String.format(java.util.Locale.ROOT, "1%% low %.0f FPS", latest.low1()), x, y + line, 0xFFFFFFFF);
            line += 10;
        }
        if (CONFIG.overlayProfile) {
            mc.fontRenderer.drawStringWithShadow(event.getMatrixStack(), CONFIG.profile, x, y + line, 0xFFAAAAAA);
        }
    }

    public static FrameStatistics statistics() {
        return latestStatic();
    }

    private static FrameStatistics latestStatic() {
        return LAST;
    }
    private static FrameStatistics LAST = FrameStatistics.calculate(new double[0]);
}
