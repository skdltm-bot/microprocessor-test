package com.example.famous_camera;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageView;

import java.util.EnumMap;
import java.util.EnumSet;

// The host supplies the map actions when creating this view in code.
@SuppressLint("ViewConstructor")
final class ExplorationMapView extends FrameLayout {
    interface Listener {
        void explore();
        void openParty(ExpeditionRegion region);
    }

    private final Listener listener;
    private final Bitmap artwork;
    private final Paint mapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final ColorMatrixColorFilter grayscale;
    private final RectF mapBounds = new RectF();
    private final EnumMap<ExpeditionRegion, Path> regionPaths = new EnumMap<>(ExpeditionRegion.class);
    private final EnumMap<ExpeditionRegion, LinearLayout> pins = new EnumMap<>(ExpeditionRegion.class);
    private final EnumSet<ExpeditionRegion> unlocked = EnumSet.noneOf(ExpeditionRegion.class);
    private final GestureDetector taps;
    private ExpeditionRegion tappedRegion;

    ExplorationMapView(Context context, Listener listener) {
        super(context);
        this.listener = listener;
        setWillNotDraw(false);
        setClickable(true);
        setFocusable(true);
        setContentDescription(context.getString(R.string.expedition_map_description));
        artwork = BitmapFactory.decodeResource(getResources(), R.drawable.world_map);
        ColorMatrix colors = new ColorMatrix();
        colors.setSaturation(0f);
        grayscale = new ColorMatrixColorFilter(colors);

        for (ExpeditionRegion region : ExpeditionRegion.values()) {
            regionPaths.put(region, new Path());
            LinearLayout pin = new LinearLayout(context);
            pin.setOrientation(LinearLayout.VERTICAL);
            pin.setGravity(Gravity.CENTER_HORIZONTAL);
            TextView name = new TextView(context);
            name.setTextSize(14);
            name.setTextColor(0xFFF3FFF9);
            name.setGravity(Gravity.CENTER);
            GradientDrawable label = new GradientDrawable();
            label.setColor(0xF812233A);
            label.setCornerRadius(dp(10));
            name.setPadding(dp(8), dp(2), dp(8), dp(2));
            name.setBackground(label);
            pin.addView(name, new LinearLayout.LayoutParams(-2, -2));

            ImageView portrait = new ImageView(context);
            portrait.setScaleType(ImageView.ScaleType.FIT_CENTER);
            portrait.setPadding(dp(7), dp(7), dp(7), dp(7));
            portrait.setBackground(pinBackground(region.accent));
            pin.addView(portrait, new LinearLayout.LayoutParams(dp(64), dp(64)));
            pin.setOnClickListener(view -> listener.openParty(region));
            pin.setFocusable(true);
            pin.setVisibility(GONE);
            addView(pin, new LayoutParams(dp(102), -2));
            pins.put(region, pin);
        }

        taps = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onDown(MotionEvent event) {
                return mapBounds.contains(event.getX(), event.getY());
            }

            @Override public boolean onSingleTapUp(MotionEvent event) {
                if (!mapBounds.contains(event.getX(), event.getY())) return false;
                float x = (event.getX() - mapBounds.left) / mapBounds.width();
                float y = (event.getY() - mapBounds.top) / mapBounds.height();
                tappedRegion = ExpeditionRegion.unlockedAt(x, y, unlocked);
                return true;
            }
        });
    }

    void setUnlocked(EnumMap<ExpeditionRegion, MonsterCatalog.Species> regions) {
        unlocked.clear();
        unlocked.addAll(regions.keySet());
        for (ExpeditionRegion region : ExpeditionRegion.values()) {
            LinearLayout pin = pins.get(region);
            MonsterCatalog.Species species = regions.get(region);
            pin.setVisibility(species == null ? GONE : VISIBLE);
            if (species == null) continue;
            ((TextView) pin.getChildAt(0)).setText(species.name);
            ((ImageView) pin.getChildAt(1)).setImageResource(species.sprite);
            pin.setContentDescription(species.name + " · " + species.type + " 속성 보유 목록");
        }
        invalidate();
    }

    @Override protected void onSizeChanged(int w, int h, int oldWidth, int oldHeight) {
        super.onSizeChanged(w, h, oldWidth, oldHeight);
        float scale = Math.min(w / (float) artwork.getWidth(), h / (float) artwork.getHeight());
        float mapWidth = artwork.getWidth() * scale;
        float mapHeight = artwork.getHeight() * scale;
        float left = (w - mapWidth) / 2f;
        float top = (h - mapHeight) / 2f;
        mapBounds.set(left, top, left + mapWidth, top + mapHeight);

        for (ExpeditionRegion region : ExpeditionRegion.values()) {
            Path outline = regionPaths.get(region);
            float[] points = region.outline;
            outline.rewind();
            outline.moveTo(left + points[0] * mapWidth, top + points[1] * mapHeight);
            for (int i = 2; i < points.length; i += 2) {
                outline.lineTo(left + points[i] * mapWidth, top + points[i + 1] * mapHeight);
            }
            outline.close();
        }
    }

    @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        for (ExpeditionRegion region : unlocked) {
            LinearLayout pin = pins.get(region);
            int width = pin.getMeasuredWidth();
            int height = pin.getMeasuredHeight();
            int x = Math.round(mapBounds.left + mapBounds.width() * region.pinX) - width / 2;
            int y = Math.round(mapBounds.top + mapBounds.height() * region.pinY) - height + dp(32);
            pin.layout(x, y, x + width, y + height);
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        mapPaint.setColorFilter(grayscale);
        canvas.drawBitmap(artwork, null, mapBounds, mapPaint);
        mapPaint.setColorFilter(null);
        for (ExpeditionRegion region : unlocked) {
            int saved = canvas.save();
            canvas.clipPath(regionPaths.get(region));
            canvas.drawBitmap(artwork, null, mapBounds, mapPaint);
            canvas.restoreToCount(saved);
        }
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        boolean handled = taps.onTouchEvent(event);
        if (handled && event.getActionMasked() == MotionEvent.ACTION_UP) return performClick();
        return handled;
    }

    @Override public boolean performClick() {
        super.performClick();
        ExpeditionRegion region = tappedRegion;
        tappedRegion = null;
        if (region == null) listener.explore();
        else pins.get(region).performClick();
        return true;
    }

    private StateListDrawable pinBackground(int accent) {
        StateListDrawable drawable = new StateListDrawable();
        drawable.addState(new int[]{android.R.attr.state_pressed}, pinCircle(0xFF223854, accent, 3));
        drawable.addState(new int[]{android.R.attr.state_focused}, pinCircle(0xFF223854, accent, 3));
        drawable.addState(new int[0], pinCircle(0xF812233A, accent, 2));
        return drawable;
    }

    private GradientDrawable pinCircle(int fill, int stroke, int width) {
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(fill);
        circle.setStroke(dp(width), stroke);
        return circle;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

}
