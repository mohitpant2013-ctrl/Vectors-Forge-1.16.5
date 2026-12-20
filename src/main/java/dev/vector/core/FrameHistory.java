package dev.vector.core;

/** Fixed-capacity ring for frame times; snapshots are copied only on request. */
public final class FrameHistory {
    private final double[] values; private int next,size; private double latest;
    public FrameHistory(){this(600);}
    public FrameHistory(int capacity){values=new double[Math.max(1,capacity)];}
    public void add(long now,double ms){latest=ms;values[next]=ms;next=(next+1)%values.length;if(size<values.length)size++;}
    public double latest(){return latest;} public void setLatest(double ms){latest=ms;}
    public double[] snapshot(long now,int count){
        int n=Math.min(size,Math.max(0,count));double[] out=new double[n];
        int start=(next-n+values.length)%values.length;
        for(int i=0;i<n;i++)out[i]=values[(start+i)%values.length];
        return out;
    }
    public void clear(){next=size=0;latest=0;}
}
