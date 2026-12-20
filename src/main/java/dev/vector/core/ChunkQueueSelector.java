package dev.vector.core;

import java.util.List;

/** Stable nearest-first queue pruning/selection used by the legacy chunk scheduler. */
public final class ChunkQueueSelector {
    public interface Task { boolean vectorCancelled(); double vectorDistance(double x,double y,double z); boolean vectorRecompile(); }
    public static final class Selection { public int index=-1,quota=2,removed,scanned; }
    public static <T extends Task> void select(List<T> tasks,double x,double y,double z,int recompileQuota,Selection out){
        int n=tasks.size(), kept=0, normal=-1, urgent=-1; double normalD=Double.MAX_VALUE,urgentD=Double.MAX_VALUE;
        for(int i=0;i<n;i++){
            T task=tasks.get(i); if(task.vectorCancelled())continue;
            if(kept!=i)tasks.set(kept,task);
            double d=task.vectorDistance(x,y,z);
            if(task.vectorRecompile()){if(d<urgentD){urgentD=d;urgent=kept;}}
            else if(d<normalD){normalD=d;normal=kept;}
            kept++;
        }
        if(kept<n)tasks.subList(kept,n).clear();
        boolean prioritize=urgent>=0 && normal>=0 && recompileQuota>0 && urgentD<normalD;
        out.index=prioritize?urgent:normal; out.quota=prioritize?recompileQuota-1:2;
        out.removed=n-kept;out.scanned=n;
    }
    private ChunkQueueSelector(){}
}
