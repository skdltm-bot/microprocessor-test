package com.example.famous_camera;

/** Central 30% of the NV21 camera image, HSV classification. No image allocation. */
public final class RegionClassifier {
    public static final int UNKNOWN=-1, WATER=0, FIRE=1, FOREST=2;
    public static final float ROI=.30f;
    public final float[] ratios=new float[3];
    private int stable=UNKNOWN, candidate=UNKNOWN, votes=0;
    public int update(byte[] nv21,int w,int h){
        int[] counts=new int[3]; int total=0;
        int step=Math.max(2,Math.min(w,h)/48); step=(step+1)&~1;
        int x0=(int)(w*(1-ROI)/2),x1=w-x0,y0=(int)(h*(1-ROI)/2),y1=h-y0;
        for(int y=y0;y<y1;y+=step) for(int x=x0;x<x1;x+=step){
            int uv=w*h+(y/2)*w+(x&~1);
            if(uv+1>=nv21.length)continue;
            int l=Math.max(0,(nv21[y*w+x]&255)-16), v=(nv21[uv]&255)-128,u=(nv21[uv+1]&255)-128;
            int r=clamp((298*l+409*v+128)>>8),g=clamp((298*l-100*u-208*v+128)>>8),b=clamp((298*l+516*u+128)>>8);
            int type=classifyRgb(r,g,b); if(type>=0)counts[type]++;total++;
        }
        int best=0; for(int k=0;k<3;k++){ratios[k]=counts[k]/(float)Math.max(1,total);if(counts[k]>counts[best])best=k;}
        float second=0; for(int k=0;k<3;k++)if(k!=best)second=Math.max(second,ratios[k]);
        int raw=ratios[best]>=(best==stable?.13f:.20f) && ratios[best]-second>=(best==stable?.055f:.09f)?best:UNKNOWN;
        // Hide on leaving a region, confirm a new region over three frames.
        if(raw==UNKNOWN){stable=UNKNOWN;candidate=UNKNOWN;votes=0;return UNKNOWN;}
        if(raw==stable){candidate=raw;votes=3;return stable;}
        stable=UNKNOWN;
        if(raw==candidate)votes++;else{candidate=raw;votes=1;}
        if(votes>=3)stable=raw;
        return stable;
    }
    private static int clamp(int x){return Math.max(0,Math.min(255,x));}
    public static int classifyRgb(int r,int g,int b){
        int max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b)),d=max-min;
        if(max<70 || d<30 || d/(float)max<.29f)return UNKNOWN;
        float hue;
        if(max==r)hue=60f*(g-b)/d;else if(max==g)hue=120f+60f*(b-r)/d;else hue=240f+60f*(r-g)/d;
        if(hue<0)hue+=360;
        if(hue>=185 && hue<=255)return WATER;
        if(hue<=21 || hue>=343)return FIRE;
        if(hue>=72 && hue<=165)return FOREST;
        return UNKNOWN;
    }
}
