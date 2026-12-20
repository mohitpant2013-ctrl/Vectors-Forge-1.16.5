package dev.vector.core;

import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;
import java.util.stream.Stream;

/** Copies legacy Vectors settings and benchmark reports without overwriting newer files. */
public final class LegacyConfigMigration {
    private LegacyConfigMigration() { }
    public static void copy(Path gameDirectory) throws IOException {
        copyIfAbsent(gameDirectory.resolve("vector.json"), gameDirectory.resolve("vectors.json"));
        for (String name : new String[]{"profile.json", "previous-settings.json"}) {
            copyIfAbsent(gameDirectory.resolve("vector").resolve(name), gameDirectory.resolve("vectors").resolve(name));
        }
        Path oldReports = gameDirectory.resolve("vector/benchmarks");
        if (!Files.isDirectory(oldReports, LinkOption.NOFOLLOW_LINKS)) return;
        try (Stream<Path> files = Files.list(oldReports)) {
            for (Path file : (Iterable<Path>)files.filter(p -> p.getFileName().toString().endsWith(".json"))
                    .sorted(Comparator.reverseOrder()).limit(20)::iterator) {
                copyIfAbsent(file, gameDirectory.resolve("vectors/benchmarks").resolve(file.getFileName()));
            }
        }
    }
    private static void copyIfAbsent(Path source, Path destination) throws IOException {
        if (!Files.isRegularFile(source, LinkOption.NOFOLLOW_LINKS) || Files.exists(destination, LinkOption.NOFOLLOW_LINKS)) return;
        if (Files.size(source) > 1_048_576L) return;
        Files.createDirectories(destination.getParent());
        try { Files.copy(source, destination); } catch (FileAlreadyExistsException ignored) { }
    }
}
