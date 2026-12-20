package dev.fyredeft.vectors.mixin;

import dev.fyredeft.vectors.ClientRuntime;
import dev.vector.core.ChunkQueueSelector;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ChunkRenderDispatcher.class)
public abstract class ChunkDispatcherMixin {
    @Shadow @Final private PriorityQueue<?> toBatch;
    private static int vectors$rebuildQuota = 2;

    private static final class TaskView implements ChunkQueueSelector.Task {
        final Object task;
        final ChunkRenderTaskAccessor access;
        TaskView(Object task) {
            this.task = task;
            this.access = (ChunkRenderTaskAccessor) task;
        }
        @Override public boolean vectorCancelled() {
            AtomicBoolean cancelled = access.vectors$getCancelled();
            return cancelled != null && cancelled.get();
        }
        @Override public double vectorDistance(double x, double y, double z) {
            return Math.max(0.0D, access.vectors$getDistanceAtCreation());
        }
        @Override public boolean vectorRecompile() {
            return task.getClass().getName().endsWith("$RebuildTask");
        }
    }

    @Redirect(method = "runTask",
        at = @At(value = "INVOKE", target = "Ljava/util/PriorityQueue;poll()Ljava/lang/Object;"))
    private Object vectors$selectNextChunkTask(PriorityQueue<?> queue) {
        if (!ClientRuntime.CONFIG.chunkScheduling || queue != toBatch || queue.isEmpty()) return queue.poll();
        List<TaskView> candidates = new ArrayList<TaskView>(queue.size());
        Iterator<?> iterator = queue.iterator();
        while (iterator.hasNext()) {
            Object task = iterator.next();
            TaskView view = new TaskView(task);
            if (view.vectorCancelled()) iterator.remove();
            else candidates.add(view);
        }
        if (candidates.isEmpty()) return queue.poll();
        ChunkQueueSelector.Selection selection = new ChunkQueueSelector.Selection();
        ChunkQueueSelector.select(candidates, 0.0D, 0.0D, 0.0D, vectors$rebuildQuota, selection);
        vectors$rebuildQuota = selection.quota;
        if (selection.index < 0 || selection.index >= candidates.size()) return queue.poll();
        Object selected = candidates.get(selection.index).task;
        return queue.remove(selected) ? selected : queue.poll();
    }
}
