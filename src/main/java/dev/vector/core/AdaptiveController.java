package dev.vector.core;

/** Original Vectors adaptive-quality hysteresis, kept independent of renderer APIs. */
public final class AdaptiveController {
    private double quality=1.0; private long last; private int bad,good;
    public double quality(){return quality;}
    public void reset(){quality=1.0;bad=good=0;last=0;}
    public boolean update(long now, FrameStatistics stats, VectorConfig config, boolean stableWindow){
        if(!config.adaptive || config.targetFps==0){boolean changed=quality!=1.0;reset();return changed;}
        if(stableWindow && stats.samples()<120){bad=good=0;last=now;return false;}
        double target=1000.0/config.targetFps;
        if(stats.p95()>target*1.15 && stats.averageMs()>target*1.03){bad++;good=0;}
        else if(stats.p95()<target*.90){good++;bad=0;}
        else {bad=good=0;}
        double before=quality;
        quality=Math.max(config.minQuality/100.0,Math.min(config.maxQuality/100.0,quality));
        if(now-last>=8000000000L){
            if(bad>=3){quality=Math.max(config.minQuality/100.0,quality-.05);last=now;bad=0;}
            else if(good>=8){quality=Math.min(config.maxQuality/100.0,quality+.025);last=now;good=0;}
        }
        return before!=quality;
    }
}
