package dev.fyredeft.vectors.render;

import dev.fyredeft.vectors.mixin.RenderSectionAccessor;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;

/**
 * Legacy terrain-layer prefilter for Minecraft 1.16.5.
 *
 * The vanilla renderer traverses every frustum-visible section for each chunk
 * render layer, even when a section has no geometry in that layer. We build
 * the per-layer lists once after setupRender() and let renderChunkLayer()
 * iterate only sections whose compiled mesh actually contains that layer.
 *
 * This deliberately keeps Minecraft's VertexBuffer/RenderType draw path:
 * no GL 3.x/4.x calls, compute shaders, SSBOs, indirect draws or Vulkan.
 */
public final class LegacyTerrainRenderer {
    private static final ObjectArrayList<Object> EMPTY = new ObjectArrayList<Object>();
    private static final ObjectArrayList<Object> SCRATCH = new ObjectArrayList<Object>();
    private static final java.util.IdentityHashMap<RenderType, ObjectArrayList<Object>> LAYERS =
            new java.util.IdentityHashMap<RenderType, ObjectArrayList<Object>>();

    private static ObjectList<?> preparedSource;
    private static final ThreadLocal<RenderType> CURRENT_LAYER = new ThreadLocal<RenderType>();

    private LegacyTerrainRenderer() {
    }

    /** Called once after vanilla has rebuilt the frustum-visible section list. */
    public static void prepare(ObjectList<?> visibleSections) {
        clearLists();
        preparedSource = visibleSections;
        if (visibleSections == null || visibleSections.isEmpty()) {
            return;
        }

        for (RenderType layer : RenderType.chunkBufferLayers()) {
            LAYERS.put(layer, new ObjectArrayList<Object>());
        }

        for (int i = 0, size = visibleSections.size(); i < size; i++) {
            Object info = visibleSections.get(i);
            if (!(info instanceof RenderSectionAccessor)) {
                // Fail open if another renderer replaces vanilla's container.
                clear();
                return;
            }

            ChunkRenderDispatcher.ChunkRender section =
                    ((RenderSectionAccessor) info).vectors$getChunk();
            if (section == null) {
                continue;
            }

            ChunkRenderDispatcher.CompiledChunk compiled = section.getCompiledChunk();
            if (compiled == null) {
                continue;
            }

            for (RenderType layer : RenderType.chunkBufferLayers()) {
                ObjectArrayList<Object> list = LAYERS.get(layer);
                if (list != null && !compiled.isEmpty(layer)) {
                    list.add(info);
                }
            }
        }
    }

    public static void beginLayer(RenderType layer) {
        CURRENT_LAYER.set(layer);
    }

    public static void endLayer() {
        CURRENT_LAYER.remove();
    }

    /**
     * Replacement for renderChunks.listIterator(index). The returned list
     * contains the same visible-section objects, in vanilla order, but only
     * sections with compiled geometry for the active layer.
     */
    public static ObjectListIterator<?> iterator(ObjectList<?> source, int index) {
        RenderType layer = CURRENT_LAYER.get();
        if (layer == null || source == null || source != preparedSource) {
            return source == null ? EMPTY.listIterator() : source.listIterator(index);
        }

        ObjectArrayList<Object> filtered = LAYERS.get(layer);
        if (filtered == null) {
            return source.listIterator(index);
        }

        int safeIndex = Math.max(0, Math.min(index, filtered.size()));
        return filtered.listIterator(safeIndex);
    }

    public static void clear() {
        preparedSource = null;
        CURRENT_LAYER.remove();
        clearLists();
    }

    private static void clearLists() {
        for (ObjectArrayList<Object> list : LAYERS.values()) {
            list.clear();
        }
        LAYERS.clear();
    }
}
