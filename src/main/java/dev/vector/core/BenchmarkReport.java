package dev.vector.core;

/** Immutable result from a timed Vectors benchmark. */
public final class BenchmarkReport {
    private final String timestamp;
    private final String environment;
    private final int seconds;
    private final VectorConfig config;
    private final FrameStatistics statistics;
    private final boolean settingsChanged;
    private final boolean truncated;

    public BenchmarkReport(String timestamp, int seconds, String environment, VectorConfig config,
                           FrameStatistics statistics, boolean settingsChanged, boolean truncated) {
        this.timestamp = timestamp;
        this.seconds = seconds;
        this.environment = environment;
        this.config = ConfigManager.copy(config);
        this.statistics = statistics;
        this.settingsChanged = settingsChanged;
        this.truncated = truncated;
    }
    public String timestamp() { return timestamp; }
    public int seconds() { return seconds; }
    public String environment() { return environment; }
    public VectorConfig config() { return ConfigManager.copy(config); }
    public FrameStatistics statistics() { return statistics; }
    public boolean settingsChanged() { return settingsChanged; }
    public boolean truncated() { return truncated; }
}
