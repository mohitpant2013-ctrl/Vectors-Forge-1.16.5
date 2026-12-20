package dev.vector.core;

/** Java 8 configuration model; advanced GPU-only switches are intentionally absent on legacy GL. */
public final class VectorConfig {
    public int schemaVersion=1;
    public String profile="balanced";
    public boolean chunkScheduling=true, diagnostics=false, entities=true, blockEntities=true,
            particles=true, weather=true, reduceExpensive=true, adaptive=false, overlay=false;
    public int chunkWorkers=Math.max(1,Runtime.getRuntime().availableProcessors()-2);
    public int passiveDistance=64, hostileDistance=64, itemDistance=48, decorativeDistance=48,
            chestDistance=64, signDistance=48, bannerDistance=48;
    public int particleBudget=120, particleDistance=64, weatherDensity=100, weatherDistance=64,
            weatherParticleDensity=100, targetFps=0, minQuality=50, maxQuality=100,
            minRenderDistance=4, historySeconds=10;
    public void validate(){
        schemaVersion=1;
        chunkWorkers=clamp(chunkWorkers,1,4);
        passiveDistance=clamp(passiveDistance,8,256); hostileDistance=clamp(hostileDistance,8,256);
        itemDistance=clamp(itemDistance,8,256); decorativeDistance=clamp(decorativeDistance,8,256);
        chestDistance=clamp(chestDistance,8,256); signDistance=clamp(signDistance,8,256);
        bannerDistance=clamp(bannerDistance,8,256); particleBudget=clamp(particleBudget,0,2000);
        particleDistance=clamp(particleDistance,8,256); weatherDensity=clamp(weatherDensity,0,100);
        weatherDistance=clamp(weatherDistance,8,256); weatherParticleDensity=clamp(weatherParticleDensity,0,100);
        targetFps=clamp(targetFps,0,360); minQuality=clamp(minQuality,10,100);
        maxQuality=clamp(maxQuality,minQuality,100); minRenderDistance=clamp(minRenderDistance,2,16);
        historySeconds=clamp(historySeconds,2,60);
    }
    public static int clamp(int v,int min,int max){return Math.max(min,Math.min(max,v));}
    public void applyProfile(String name){
        profile=name==null?"balanced":name.toLowerCase(java.util.Locale.ROOT);
        if("potato".equals(profile)){particleBudget=60;chunkWorkers=1;reduceExpensive=true;}
        else if("performance".equals(profile)){particleBudget=100;chunkWorkers=2;reduceExpensive=true;}
        else {profile="balanced";particleBudget=120;chunkWorkers=Math.max(1,Runtime.getRuntime().availableProcessors()-2);}
        validate();
    }
}
