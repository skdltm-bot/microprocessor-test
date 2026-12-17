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
import android.widget.ImageButton;
import android.widget.ImageView;

import java.util.EnumMap;
import java.util.EnumSet;

// The host supplies the map actions when creating this view in code.
@SuppressLint("ViewConstructor")
final class ExplorationMapView extends FrameLayout {
    interface Listener {
        void explore();
        void openMission(ExpeditionRegion region);
    }

    private final Listener listener;
    private final Bitmap artwork;
    private final Paint mapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final ColorMatrixColorFilter grayscale;
    private final RectF mapBounds = new RectF();
    private final EnumMap<ExpeditionRegion, Path> regionPaths = new EnumMap<>(ExpeditionRegion.class);
    private final EnumMap<ExpeditionRegion, ImageButton> pins = new EnumMap<>(ExpeditionRegion.class);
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
            ImageButton pin = new ImageButton(context);
            pin.setImageResource(sprite(region));
            pin.setScaleType(ImageView.ScaleType.FIT_CENTER);
            pin.setPadding(dp(7), dp(7), dp(7), dp(7));
            pin.setBackground(pinBackground(region.accent));
            pin.setContentDescription(context.getString(R.string.expedition_pin_description,
                    MonsterCatalog.name(region.speciesId),
                    MissionDefinition.fromId(region.missionId).title));
            pin.setOnClickListener(view -> listener.openMission(region));
            pin.setVisibility(GONE);
            int size = dp(64);
            addView(pin, new LayoutParams(size, size));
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

    void setUnlocked(EnumSet<ExpeditionRegion> regions) {
        if (unlocked.equals(regions)) return;
        unlocked.clear();
        unlocked.addAll(regions);
        for (ExpeditionRegion region : ExpeditionRegion.values()) {
            pins.get(region).setVisibility(unlocked.contains(region) ? VISIBLE : GONE);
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
            ImageButton pin = pins.get(region);
            int width = pin.getMeasuredWidth();
            int height = pin.getMeasuredHeight();
            int x = Math.round(mapBounds.left + mapBounds.width() * region.pinX) - width / 2;
            int y = Math.round(mapBounds.top + mapBounds.height() * region.pinY) - height / 2;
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

    private static int sprite(ExpeditionRegion region) {
        switch (region) {
            case WATER: return R.drawable.oshawott_v2;
            case FIRE: return R.drawable.charmander_v2;
            case FOREST: return R.drawable.bulbasaur_v2;
            default: throw new IllegalArgumentException("Unknown region: " + region);
        }
    }
}
