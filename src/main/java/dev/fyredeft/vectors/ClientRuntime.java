package dev.fyredeft.vectors;

import dev.vector.core.AdaptiveController;
import dev.vector.core.FrameHistory;
import dev.vector.core.FrameStatistics;
import dev.vector.core.VectorConfig;
import net.minecraftforge.client.event.RenderTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Lightweight client frame sampler. Deliberately avoids GL state and driver-specific calls. */
public final class ClientRuntime {
    public static final VectorConfig CONFIG=new VectorConfig();
    public static final FrameHistory HISTORY=new FrameHistory(600);
    public static final AdaptiveController ADAPTIVE=new AdaptiveController();
    private long frameStart;
    private int frames;
    private long lastWindow;
    private FrameStatistics latest=FrameStatistics.calculate(new double[0]);

    @SubscribeEvent
    public void onRenderTick(RenderTickEvent event){
        if(event.phase==RenderTickEvent.Phase.START){frameStart=System.nanoTime();return;}
        if(frameStart==0)return;
        double ms=(System.nanoTime()-frameStart)/1000000.0;
        HISTORY.add(System.nanoTime(),ms); frames++;
        long now=System.nanoTime();
        if(now-lastWindow>=1000000000L){
            latest=FrameStatistics.calculate(HISTORY.snapshot(now,Math.min(frames,600)));
            ADAPTIVE.update(now,latest,CONFIG,true);
            lastWindow=now;frames=0;
        }
    }
    public static FrameStatistics statistics(){return latest;}
}
