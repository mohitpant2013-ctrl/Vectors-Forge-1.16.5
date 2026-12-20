package dev.vector.core;

import java.time.Instant;
import java.util.Arrays;

/** Bounded benchmark sampler; stores at most ten minutes of frame-time samples. */
public final class Benchmark {
    private final double[] samples = new double[600000];
    private int count;
    private long started;
    private int seconds;
    private String environment;
    private VectorConfig config;
    private boolean changed;
    private boolean truncated;

    public void start(long now, int durationSeconds, String environment, VectorConfig config) {
        this.started = now;
        this.seconds = VectorConfig.clamp(durationSeconds, 15, 600);
        this.environment = environment == null ? "unknown" : environment;
        this.config = ConfigManager.copy(config);
        this.count = 0;
        this.changed = false;
        this.truncated = false;
    }
    public boolean running() { return started != 0; }
    public int remaining(long now) {
        if (!running()) return 0;
        return Math.max(0, (int)Math.ceil(seconds + 5.0 - (now - started) / 1.0E9));
    }
    public void checkEnvironment(String currentEnvironment, VectorConfig currentConfig) {
        if (running() && (!environment.equals(currentEnvironment)
                || !ConfigManager.JSON.toJson(config).equals(ConfigManager.JSON.toJson(currentConfig)))) {
            changed = true;
        }
    }
    public BenchmarkReport sample(long now, double frameMs) {
        if (!running()) return null;
        if (now - started >= 5_000_000_000L) {
            if (count < samples.length) samples[count++] = frameMs;
            else truncated = true;
        }
        if (now - started < (seconds + 5L) * 1_000_000_000L) return null;
        started = 0;
        return new BenchmarkReport(Instant.now().toString(), seconds, environment, config,
                FrameStatistics.calculate(Arrays.copyOf(samples, count)), changed, truncated);
    }
    public void cancel() { started = 0; }
}
