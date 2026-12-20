package dev.vector.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Small synchronous JSON config store with atomic replacement and safe defaults. */
public final class ConfigManager implements AutoCloseable {
    public static final Gson JSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private final Path path;
    private volatile VectorConfig current;
    public volatile String error;

    public ConfigManager(Path path) {
        this.path = path;
        this.current = new VectorConfig();
        try {
            if (Files.isRegularFile(path)) {
                VectorConfig loaded = parse(read(path));
                if (loaded != null) current = loaded;
            } else {
                save();
            }
        } catch (Exception ex) {
            error = ex.getClass().getSimpleName() + ": " + ex.getMessage();
            current = new VectorConfig();
        }
    }

    public synchronized VectorConfig get() { return copy(current); }

    public synchronized void set(VectorConfig config) {
        if (config == null) throw new IllegalArgumentException("config");
        VectorConfig next = copy(config);
        next.validate();
        current = next;
        save();
    }

    public synchronized void save() {
        try {
            write(path, JSON.toJson(current));
            error = null;
        } catch (IOException ex) {
            error = ex.getMessage();
        }
    }

    public static VectorConfig copy(VectorConfig source) {
        if (source == null) return new VectorConfig();
        VectorConfig copy = JSON.fromJson(JSON.toJson(source), VectorConfig.class);
        if (copy == null) copy = new VectorConfig();
        copy.validate();
        return copy;
    }

    public static VectorConfig parse(String json) {
        VectorConfig config = JSON.fromJson(json, VectorConfig.class);
        if (config == null) config = new VectorConfig();
        config.validate();
        return config;
    }

    public static void write(Path path, String content) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        Path temp = path.resolveSibling(path.getFileName().toString() + ".tmp");
        Files.write(temp, content.getBytes(StandardCharsets.UTF_8));
        try {
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ignored) {
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static String read(Path path) throws IOException {
        return new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
    }

    @Override public void close() { save(); }
}
