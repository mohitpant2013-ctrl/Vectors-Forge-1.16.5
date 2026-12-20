package dev.vector.core;

import java.util.Map;

/** Platform boundary shared by the portable Vectors core. */
public interface VectorPlatform {
    Map<String, String> installedMods();
    String environment();
    void notifyUser(String message);
}
