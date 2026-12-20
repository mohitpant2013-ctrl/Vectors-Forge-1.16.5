package dev.vector.core;

import java.util.Arrays;

/** Allocation-light frame-time summary ported from the Vectors 1.6.9 core. */
public final class FrameStatistics {
    private final int samples, spikes;
    private final double averageMs, p50, p95, p99, p999, low1, low01, maxMs, stability;

    public FrameStatistics(int samples, double averageMs, double p50, double p95, double p99,
            double p999, double low1, double low01, double maxMs, double stability, int spikes) {
        this.samples=samples; this.averageMs=averageMs; this.p50=p50; this.p95=p95;
        this.p99=p99; this.p999=p999; this.low1=low1; this.low01=low01;
        this.maxMs=maxMs; this.stability=stability; this.spikes=spikes;
    }
    public int samples(){return samples;} public int spikes(){return spikes;}
    public double averageMs(){return averageMs;} public double p50(){return p50;}
    public double p95(){return p95;} public double p99(){return p99;}
    public double p999(){return p999;} public double low1(){return low1;}
    public double low01(){return low01;} public double maxMs(){return maxMs;}
    public double stability(){return stability;}
    public double averageFps(){return averageMs <= 0 ? 0 : 1000.0/averageMs;}

    public static FrameStatistics calculate(double[] input) {
        if (input == null || input.length == 0)
            return new FrameStatistics(0,0,0,0,0,0,0,0,0,1,0);
        double[] a=input.clone(); Arrays.sort(a);
        double sum=0, max=0; int spikes=0;
        for(double v:a){ double x=Math.max(0,v); sum+=x; max=Math.max(max,x); if(x>50)spikes++; }
        double avg=sum/a.length;
        return new FrameStatistics(a.length,avg,p(a,.50),p(a,.95),p(a,.99),p(a,.999),
                fpsLow(a,.01),fpsLow(a,.001),max,avg<=0?1:Math.max(0,1.0-(p(a,.95)-p(a,.50))/Math.max(1,avg)),spikes);
    }
    private static double p(double[] a,double q){return a[Math.min(a.length-1,(int)Math.ceil(q*a.length)-1)];}
    private static double fpsLow(double[] a,double q){return p(a,1.0-q)<=0?0:1000.0/p(a,1.0-q);}
}
