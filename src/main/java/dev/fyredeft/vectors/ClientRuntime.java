package dev.fyredeft.vectors;

import com.mojang.blaze3d.matrix.MatrixStack;
import dev.vector.core.AdaptiveController;
import dev.vector.core.Benchmark;
import dev.vector.core.BenchmarkReport;
import dev.vector.core.ConfigManager;
import dev.vector.core.FrameHistory;
import dev.vector.core.FrameStatistics;
import dev.vector.core.LegacyConfigMigration;
import dev.vector.core.VectorConfig;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.TickEvent.RenderTickEvent;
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
    public static final Benchmark BENCHMARK = new Benchmark();
    private static net.minecraft.client.settings.KeyBinding benchmarkKey;
    private static volatile String benchmarkStatus = "Idle";
    private static ConfigManager STORE;
    private static net.minecraft.client.settings.KeyBinding settingsKey;
    private static volatile FrameStatistics latest = FrameStatistics.calculate(new double[0]);
    private long frameStart;
    private long lastWindow;

    private ClientRuntime() { }

    public static void init() {
        try {
            Path gameDir = FMLPaths.GAMEDIR.get();
            Path configDir = FMLPaths.CONFIGDIR.get();
            LegacyConfigMigration.copy(gameDir);
            Files.createDirectories(configDir);
            Path configPath = configDir.resolve("vectors.json");
            Path legacy = gameDir.resolve("vectors.json");
            if (!Files.exists(configPath) && Files.isRegularFile(legacy)) Files.copy(legacy, configPath);
            STORE = new ConfigManager(configPath);
            CONFIG = STORE.get();
        } catch (Exception ignored) {
            CONFIG = new VectorConfig();
        }
        settingsKey = new net.minecraft.client.settings.KeyBinding(
                "key.vectors.settings", net.minecraft.client.util.InputMappings.Type.KEYSYM,
                GLFW.GLFW_KEY_O, "key.categories.misc");
        ClientRegistry.registerKeyBinding(settingsKey);
        benchmarkKey = new net.minecraft.client.settings.KeyBinding(
                "key.vectors.benchmark", net.minecraft.client.util.InputMappings.Type.KEYSYM,
                GLFW.GLFW_KEY_P, "key.categories.misc");
        ClientRegistry.registerKeyBinding(benchmarkKey);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new ClientRuntime());
    }

    public static void saveConfig() {
        if (STORE != null) STORE.set(CONFIG);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || settingsKey == null) return;
        while (benchmarkKey != null && benchmarkKey.isPressed()) {
            if (!BENCHMARK.running()) {
                BENCHMARK.start(System.nanoTime(), CONFIG.benchmarkSeconds, environment(), CONFIG);
                benchmarkStatus = "Benchmark running (5s warm-up)";
            }
        }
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
        BenchmarkReport report = BENCHMARK.sample(now, HISTORY.latest());
        if (report != null) saveBenchmark(report);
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
        double maxDistance = event.getEntity() instanceof MonsterEntity
                ? CONFIG.hostileDistance : CONFIG.passiveDistance;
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
            mc.fontRenderer.drawStringWithShadow(event.getMatrixStack(), "FPS " + String.format(java.util.Locale.ROOT, "%.0f", latest.averageFps()), x, y + line, 0xFFFFFFFF);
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
        if (BENCHMARK.running()) {
            mc.fontRenderer.drawStringWithShadow(event.getMatrixStack(),
                    "BENCH " + BENCHMARK.remaining(System.nanoTime()) + "s", x, y + line, 0xFFFFCC55);
            line += 10;
        }
        if (CONFIG.overlayProfile) {
            mc.fontRenderer.drawStringWithShadow(event.getMatrixStack(), CONFIG.profile, x, y + line, 0xFFAAAAAA);
        }
    }

    public static FrameStatistics statistics() { return latest; }

    public static int effectiveParticleBudget() {
        double quality = CONFIG.adaptive ? ADAPTIVE.quality() : 1.0D;
        return Math.max(0, (int) Math.floor(CONFIG.particleBudget * quality));
    }

    private static String environment() {
        return System.getProperty("os.name") + " / " + System.getProperty("os.arch")
                + " / Java " + System.getProperty("java.version")
                + " / Minecraft 1.16.5 / Forge 36.2.42";
    }

    private static void saveBenchmark(BenchmarkReport report) {
        try {
            Path directory = FMLPaths.CONFIGDIR.get().resolve("vectors/benchmarks");
            Files.createDirectories(directory);
            String stamp = report.timestamp().replace(':', '-');
            Path file = directory.resolve("benchmark-" + stamp + ".json");
            ConfigManager.write(file, ConfigManager.JSON.toJson(report));
            benchmarkStatus = "Saved " + file.getFileName();
        } catch (Exception ex) {
            benchmarkStatus = "Save failed: " + ex.getClass().getSimpleName();
        }
    }

    public static String benchmarkStatus() { return benchmarkStatus; }
}
