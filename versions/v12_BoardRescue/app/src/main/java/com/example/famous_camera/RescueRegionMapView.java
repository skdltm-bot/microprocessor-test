package com.example.famous_camera;

import android.content.Context;
import android.graphics.*;
import android.view.MotionEvent;
import android.view.View;

/** The visible map and its hit areas use the same fitted-image coordinates. */
public final class RescueRegionMapView extends View {
    public interface Listener { void onRegion(String region); }
    private final Bitmap map;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final RectF bounds=new RectF();
    private final Listener listener;
    public RescueRegionMapView(Context c,Listener l){
        super(c);listener=l;map=BitmapFactory.decodeResource(getResources(),R.drawable.world_map);
        setContentDescription("구조 지도. 왼쪽 강은 물 지역, 오른쪽 위 화산은 불 지역, 오른쪽 아래 숲은 숲 지역입니다.");
    }
    private void fit(){
        float scale=Math.min(getWidth()/(float)map.getWidth(),getHeight()/(float)map.getHeight());
        float w=map.getWidth()*scale,h=map.getHeight()*scale;
        bounds.set((getWidth()-w)/2,(getHeight()-h)/2,(getWidth()+w)/2,(getHeight()+h)/2);
    }
    @Override protected void onDraw(Canvas canvas){
        fit();canvas.drawColor(0xFFFAF5E9);canvas.drawBitmap(map,null,bounds,paint);
        label(canvas,.19f,.48f,"물 지역",0xFF256B96);
        label(canvas,.76f,.31f,"불 지역",0xFFB44730);
        label(canvas,.76f,.70f,"숲 지역",0xFF3B7549);
    }
    private void label(Canvas c,float nx,float ny,String title,int color){
        float x=bounds.left+bounds.width()*nx,y=bounds.top+bounds.height()*ny;
        float size=Math.max(16,bounds.width()*.026f);
        paint.setTextSize(size);paint.setTypeface(Typeface.DEFAULT_BOLD);paint.setTextAlign(Paint.Align.CENTER);
        float half=paint.measureText(title)/2+size*.8f;
        paint.setColor(color);c.drawRoundRect(new RectF(x-half,y-size*1.1f,x+half,y+size*.6f),12,12,paint);
        paint.setColor(Color.WHITE);c.drawText(title,x,y,paint);
    }
    @Override public boolean onTouchEvent(MotionEvent event){
        if(event.getAction()==MotionEvent.ACTION_UP){
            fit();
            if(bounds.contains(event.getX(),event.getY())){
                String region=RescueRegionHitTest.region((event.getX()-bounds.left)/bounds.width(),
                        (event.getY()-bounds.top)/bounds.height());
                if(region!=null)listener.onRegion(region);
            }
            performClick();
        }
        return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
}
