package dev.vector.core;

/** Java 8 settings model. GPU-only options from the modern build are deliberately excluded. */
public final class VectorConfig {
    public static final int SCHEMA = 1;
    public int schemaVersion = SCHEMA;
    public String profile = "balanced";
    public String theme = "dark";
    public String accent = "gray";
    public String language = "auto";

    public boolean hiddenChests = true;
    public boolean chunkScheduling = true;
    public boolean diagnostics = false;
    public boolean entities = true;
    public boolean blockEntities = true;
    public boolean particles = true;
    public boolean weather = true;
    public boolean reduceExpensive = false;
    public boolean adaptive = false;
    public boolean autoRenderDistance = false;

    // Retained as compatibility metadata; the 1.16.5 renderer does not enable modern GPU paths.
    public boolean terrainBatches = false;
    public boolean nvidiaSynchronousSubmission = false;
    public boolean persistentBuffers = false;
    public boolean ditherMobs = false;
    public boolean rgssSkipZeroContribution = false;
    public boolean sodiumSpriteCache = false;

    public int chunkWorkers = Math.max(1, Runtime.getRuntime().availableProcessors() - 2);
    public int passiveDistance = 96;
    public int hostileDistance = 128;
    public int itemDistance = 48;
    public int decorativeDistance = 64;
    public int chestDistance = 96;
    public int signDistance = 64;
    public int bannerDistance = 64;
    public int particleBudget = 240;
    public int particleDistance = 64;
    public int weatherDensity = 85;
    public int weatherDistance = 10;
    public int weatherParticleDensity = 85;
    public int targetFps = 60;
    public int minQuality = 50;
    public int maxQuality = 100;
    public int minRenderDistance = 6;
    public int historySeconds = 30;
    public int benchmarkSeconds = 30;

    public boolean graphAverage = true;
    public boolean graphPercentile = true;
    public boolean animations = true;
    public boolean debug = false;
    public boolean overlay = false;
    public boolean overlayBackground = true;
    public boolean overlayHideScreens = true;
    public boolean overlayFps = true;
    public boolean overlayFrameTime = true;
    public boolean overlayAverage = false;
    public boolean overlayLow = false;
    public boolean overlayMemory = false;
    public boolean overlayProfile = true;
    public int overlayPosition = 0;
    public int overlayOpacity = 75;
    public int overlayScale = 100;

    public void validate() {
        if (schemaVersion > SCHEMA) throw new IllegalArgumentException("Configuration is from a newer Vectors version");
        schemaVersion = SCHEMA;
        profile = choice(profile, "balanced", "performance", "quality", "precision", "custom");
        theme = choice(theme, "dark", "light");
        accent = choice(accent, "gray", "silver");
        language = choice(language, "auto", "en_us", "tr_tr");
        chunkWorkers = clamp(chunkWorkers, 0, Math.max(2, Runtime.getRuntime().availableProcessors()));
        passiveDistance = clamp(passiveDistance, 16, 256);
        hostileDistance = clamp(hostileDistance, 32, 256);
        itemDistance = clamp(itemDistance, 16, 256);
        decorativeDistance = clamp(decorativeDistance, 16, 256);
        chestDistance = clamp(chestDistance, 16, 256);
        signDistance = clamp(signDistance, 16, 256);
        bannerDistance = clamp(bannerDistance, 16, 256);
        particleBudget = clamp(particleBudget, 0, 2000);
        particleDistance = clamp(particleDistance, 16, 256);
        weatherDensity = clamp(weatherDensity, 0, 100);
        weatherDistance = clamp(weatherDistance, 2, 16);
        weatherParticleDensity = clamp(weatherParticleDensity, 0, 100);
        targetFps = targetFps == 0 ? 0 : clamp(targetFps, 30, 360);
        minQuality = clamp(minQuality, 25, 100);
        maxQuality = clamp(maxQuality, minQuality, 100);
        minRenderDistance = clamp(minRenderDistance, 2, 32);
        historySeconds = clamp(historySeconds, 5, 120);
        benchmarkSeconds = clamp(benchmarkSeconds, 15, 600);
        overlayPosition = clamp(overlayPosition, 0, 3);
        overlayOpacity = clamp(overlayOpacity, 0, 100);
        overlayScale = clamp(overlayScale, 50, 200);

        // These features require modern graphics APIs or a different renderer.
        terrainBatches = false;
        nvidiaSynchronousSubmission = false;
        persistentBuffers = false;
        ditherMobs = false;
        rgssSkipZeroContribution = false;
        sodiumSpriteCache = false;
    }

    public static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static String choice(String value, String... choices) {
        if (value != null) for (String choice : choices) if (choice.equals(value)) return value;
        return choices[0];
    }

    public void applyProfile(String requested) {
        profile = choice(requested, "balanced", "performance", "quality", "precision", "custom");
        if ("custom".equals(profile)) return;
        hiddenChests = true;
        adaptive = false;
        autoRenderDistance = false;
        entities = blockEntities = particles = weather = true;
        terrainBatches = false;

        if ("precision".equals(profile)) {
            entities = blockEntities = particles = weather = false;
            reduceExpensive = false;
            chunkWorkers = 0;
            validate();
            return;
        }

        int tier = "performance".equals(profile) ? 0 : ("quality".equals(profile) ? 2 : 1);
        int processors = Runtime.getRuntime().availableProcessors();
        chunkWorkers = tier == 0 ? Math.max(2, processors - 2) : Math.max(2, processors / 2);
        passiveDistance = new int[]{64, 96, 192}[tier];
        hostileDistance = new int[]{96, 128, 192}[tier];
        itemDistance = new int[]{32, 48, 128}[tier];
        decorativeDistance = new int[]{48, 64, 128}[tier];
        chestDistance = new int[]{64, 96, 192}[tier];
        signDistance = bannerDistance = new int[]{48, 64, 128}[tier];
        particleBudget = new int[]{100, 240, 1000}[tier];
        particleDistance = new int[]{48, 64, 128}[tier];
        weatherDensity = weatherParticleDensity = new int[]{50, 85, 100}[tier];
        weatherDistance = new int[]{6, 10, 16}[tier];
        reduceExpensive = tier == 0;
        validate();
    }

    public int enabledModules() {
        int count = 0;
        if (entities) count++;
        if (blockEntities || hiddenChests) count++;
        if (particles) count++;
        if (weather) count++;
        if (chunkScheduling) count++;
        return count;
    }
}
