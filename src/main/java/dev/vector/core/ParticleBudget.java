package dev.vector.core;

/** Per-tick particle admission budget. No GL calls and no allocations on admission. */
public final class ParticleBudget {
    private long tick=Long.MIN_VALUE; private int admitted;
    public boolean allow(long currentTick,double distanceSquared,int limit,int maxDistance){
        if(currentTick!=tick){tick=currentTick;admitted=0;}
        if(limit<=0 || admitted>=limit || distanceSquared>(double)maxDistance*maxDistance)return false;
        admitted++; return true;
    }
    public void reset(){tick=Long.MIN_VALUE;admitted=0;}
}
