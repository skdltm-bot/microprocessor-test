package com.example.famous_camera;
import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.os.SystemClock;
public class MonsterView extends View {
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final Bitmap[] monsters=new Bitmap[3];
    private final RectF hit=new RectF();
    enum CapturePhase { SEARCHING, READY, THROWING, MISSED, CAUGHT }

    interface CaptureListener {
        void onCapturePhase(CapturePhase phase, String speciesId);
        void onThrowResult(boolean caught);
    }

    private static final long HIT_ANIMATION_MS = 1050;
    private static final long RESULT_MS = 1400;
    private boolean running;
    private int bottomOverlayHeight;
    private int pressedId = -1;
    private float downX, downY;
    private long downAt;
    private int caughtId = -1, captureId, captureSpecies;
    private long captureStart, resultUntil;
    private float launchX, launchY, ballRadius;
    private float aimX, aimY, aimRadiusX, aimRadiusY;
    private final RectF captureRect = new RectF();
    private CaptureThrow shot;
    private boolean shotHit, lastShotHit;
    private SceneTracker tracker;
    private String captureKey;
    private CaptureListener captureListener;
    private CapturePhase feedbackPhase;
    private String feedbackSpecies;

    public void setBottomOverlayHeight(int height) {
        bottomOverlayHeight = Math.max(0, height);
        invalidate();
    }

    void setCaptureListener(CaptureListener listener) {
        captureListener = listener;
        feedbackPhase = null;
        invalidate();
    }

    private static final int MINT = 0xFF91F7D2, TEXT = 0xFFF5FFF9, PANEL = 0xE5112338;
    private static final Typeface LABEL = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private static final Typeface TITLE = Typeface.create("sans-serif-condensed", Typeface.BOLD);
    private final RectF hud = new RectF();
    private final Path core = new Path();
    private Shader topShade, bottomShade;
    private String cameraProblem;
    public void setTracker(SceneTracker value){tracker=value;caughtId=-1;}
    public void setRunning(boolean value) {
        running = value;
        if (!value) {
            shot = null;
            pressedId = -1;
            resultUntil = 0;
            hit.setEmpty();
        } else {
            lastDraw = 0;
        }
        invalidate();
    }
    private static final String[] SPECIES_IDS={MonsterCatalog.WATER, MonsterCatalog.FIRE, MonsterCatalog.FOREST};
    private int region = -1;
    private final RectF roiRect = new RectF();
    private static final String[] REGIONS = {"수변", "화산", "숲"};
    private static final int[] REGION_COLORS = {0xFF8BE2FF, 0xFFFFBE8F, 0xFFAAED99};
    public void setRegion(int value, float blue, float red, float green) {
        region = value;
        invalidate();
    }
    void setCameraProblem(String message) {
        cameraProblem = message;
        invalidate();
    }
    private int species,id=-1; private boolean found,initialized;
    private float x,y,w,h,tx,ty,tw,th,opacity,turn;
    private long lastDraw,lastSeen;
    private final RectF rect=new RectF();
    public void setIdentity(int nextId,int value){if(id!=nextId || species!=value){id=nextId;species=value;initialized=false;opacity=0;turn=0;} }
    public void setDebug(String value) {}
    public MonsterView(Context context,AttributeSet attrs){super(context,attrs);
        for(int i=0;i<3;i++){
            int res=new int[]{R.drawable.oshawott_v2,R.drawable.charmander_v2,R.drawable.bulbasaur_v2}[i];
            monsters[i]=BitmapFactory.decodeResource(getResources(),res);
        }
        setClickable(true);
        setContentDescription("카메라 탐색. 몬스터가 나타나면 아래 캡슐을 조준점 방향으로 스와이프하세요.");
    }
    public void updateMarker(boolean visible,float nx,float ny,float nw,float nh){
        if(visible && id!=caughtId){tx=nx;ty=ny;tw=nw;th=nh;
            if(!initialized || !found){x=tx;y=ty;w=tw;h=th;initialized=true;}
            lastSeen=SystemClock.uptimeMillis();found=true;
        }else {found=false;initialized=false;}
        invalidate();
    }
    @Override protected void onDraw(Canvas c){super.onDraw(c);
        long now=SystemClock.uptimeMillis();
        finishThrow(now);
        float dt=lastDraw==0?16:Math.min(50,now-lastDraw);lastDraw=now;
        float a=1f-(float)Math.exp(-dt/20f);
        x+=(tx-x)*a;y+=(ty-y)*a;
        float sizeA=1f-(float)Math.exp(-dt/12f);
        w+=(tw-w)*sizeA;h+=(th-h)*sizeA;
        boolean recent=initialized && found && now-lastSeen<500;
        opacity=recent?1:0;
        hit.setEmpty();
        if(initialized && opacity>.01f && (shot == null || !shotHit || id != captureId)){
            float px=x*getWidth(),py=y*getHeight();float size=Math.min(Math.min(getWidth(),getHeight())*1.35f,(float)Math.sqrt(Math.max(0,w*getWidth()*h*getHeight()))*2.4f);
            float bob=(float)Math.sin(now%2300/2300.0*2*Math.PI)*size*.018f;
            paint.setColor(Color.BLACK);paint.setAlpha((int)(75*opacity));rect.set(px-size*.25f,py-size*.045f,px+size*.25f,py+size*.045f);c.drawOval(rect,paint);

            // Stable full-opacity front sprite; no overlapping silhouettes.
            // All views have identical projection bounds, keeping feet anchored.
            rect.set(px-size*.65f,py-size*1.15f+bob,px+size*.65f,py+size*.15f+bob);
            paint.setColor(Color.WHITE);paint.setAlpha(255);c.drawBitmap(monsters[species],null,rect,paint);hit.set(rect);
        }
        float d = getResources().getDisplayMetrics().density;
        float hudBottom = getHeight() - bottomOverlayHeight;
        if (shot == null) {
            ballRadius = Math.min(30 * d, Math.min(getWidth(), hudBottom) * .088f);
            launchX = getWidth() * .5f;
            launchY = hudBottom - ballRadius - 46 * d;
        }
        boolean ready = running && shot == null && canAim();
        drawHudShades(c);
        if (!ready && shot == null && running && !recent) drawScanner(c, d);
        if (ready) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.5f * d);
            paint.setColor(0x6635FFD0);
            rect.set(aimX - aimRadiusX, aimY - aimRadiusY, aimX + aimRadiusX, aimY + aimRadiusY);
            c.drawOval(rect, paint);
            paint.setColor(MINT);
            c.drawArc(rect, 16, 68, false, paint);
            c.drawArc(rect, 196, 68, false, paint);
            paint.setStyle(Paint.Style.FILL);
            c.drawCircle(aimX, aimY, 2.5f * d, paint);
            drawCapsule(c, launchX, launchY, ballRadius);
        }

        CapturePhase phase;
        String speciesId = "";
        String title;
        String hint;
        int highlight = MINT;
        if (shot != null) {
            phase = CapturePhase.THROWING;
            speciesId = SPECIES_IDS[captureSpecies];
            title = MonsterCatalog.name(SPECIES_IDS[captureSpecies]);
            hint = "캡슐 비행 중";
            drawThrow(c, now);
        } else if (now < resultUntil) {
            phase = lastShotHit ? CapturePhase.CAUGHT : CapturePhase.MISSED;
            speciesId = SPECIES_IDS[captureSpecies];
            title = lastShotHit ? "포획 성공" : "빗나갔어요";
            hint = lastShotHit ? MonsterCatalog.name(SPECIES_IDS[captureSpecies]) + " · 도감에 기록됨"
                    : "조준점 쪽으로 다시 던져 보세요";
            highlight = lastShotHit ? MINT : 0xFFFFC17D;
        } else if (ready) {
            phase = CapturePhase.READY;
            speciesId = SPECIES_IDS[species];
            title = MonsterCatalog.name(SPECIES_IDS[species]);
            hint = "캡슐을 조준점 쪽으로 밀어 올리세요";
        } else {
            phase = CapturePhase.SEARCHING;
            title = cameraProblem == null ? "야생 탐색" : "카메라 연결 확인";
            hint = cameraProblem != null ? cameraProblem
                    : recent ? "몬스터가 화면 가운데 오도록 움직이세요" : "색과 무늬가 있는 곳을 천천히 비춰 보세요";
        }
        drawHeader(c, title, highlight, d);
        drawHint(c, hint, hudBottom - 21 * d, d);
        if (running && captureListener != null
                && (phase != feedbackPhase || !speciesId.equals(feedbackSpecies))) {
            feedbackPhase = phase;
            feedbackSpecies = speciesId;
            captureListener.onCapturePhase(phase, speciesId);
        }
        if (running && (recent || shot != null || now < resultUntil)) postInvalidateOnAnimation();
    }

    @Override protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        if (height <= 0) return;
        topShade = new LinearGradient(0, 0, 0, height * .42f, 0xE40B1625, 0x000B1625, Shader.TileMode.CLAMP);
        bottomShade = new LinearGradient(0, height * .49f, 0, height, 0x000B1625, 0xEF0B1625, Shader.TileMode.CLAMP);
    }

    private void drawHudShades(Canvas c) {
        paint.setColor(Color.WHITE);
        if (topShade == null || bottomShade == null) return;
        paint.setShader(topShade);
        c.drawRect(0, 0, getWidth(), getHeight() * .42f, paint);
        paint.setShader(bottomShade);
        c.drawRect(0, getHeight() * .49f, getWidth(), getHeight(), paint);
        paint.setShader(null);
    }

    private void drawHeader(Canvas c, String title, int highlight, float d) {
        float left = 18 * d;
        paint.setTypeface(LABEL);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTextSize(12 * d);
        paint.setColor(highlight);
        c.drawText("현장 탐사", left, 28 * d, paint);
        paint.setTypeface(TITLE);
        paint.setTextSize(30 * d);
        paint.setColor(TEXT);
        c.drawText(title, left, 62 * d, paint);
        String biome = region >= 0 && region < REGIONS.length ? REGIONS[region] : "지역 탐색 중";
        int color = region >= 0 && region < REGION_COLORS.length ? REGION_COLORS[region] : 0xFFC7DBE4;
        paint.setTypeface(LABEL);
        paint.setTextSize(12 * d);
        float right = getWidth() - left;
        hud.set(right - paint.measureText(biome) - 32 * d, 16 * d, right, 44 * d);
        paint.setColor(PANEL);
        c.drawRoundRect(hud, 12 * d, 12 * d, paint);
        paint.setColor(color);
        c.drawCircle(hud.left + 10 * d, hud.centerY(), 2.6f * d, paint);
        c.drawText(biome, hud.left + 18 * d, hud.centerY() + 4 * d, paint);
    }

    private void drawHint(Canvas c, String hint, float baseline, float d) {
        paint.setTypeface(LABEL);
        paint.setTextSize(13 * d);
        float width = paint.measureText(hint);
        float maxWidth = Math.max(1, getWidth() - 44 * d);
        if (width > maxWidth) {
            paint.setTextSize(paint.getTextSize() * maxWidth / width);
            width = paint.measureText(hint);
        }
        float center = getWidth() * .5f;
        hud.set(center - width * .5f - 15 * d, baseline - 19 * d, center + width * .5f + 15 * d, baseline + 9 * d);
        paint.setColor(PANEL);
        c.drawRoundRect(hud, 13 * d, 13 * d, paint);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setColor(TEXT);
        c.drawText(hint, center, baseline, paint);
    }

    private void drawScanner(Canvas c, float d) {
        float inset = (1f - RegionClassifier.ROI) / 2f;
        roiRect.set(getWidth() * inset, getHeight() * inset, getWidth() * (1 - inset), getHeight() * (1 - inset));
        float corner = 15 * d;
        paint.setColor(0xC391F7D2);
        paint.setStrokeWidth(2 * d);
        for (int side = 0; side < 4; side++) {
            boolean right = (side & 1) != 0, bottom = (side & 2) != 0;
            float x = right ? roiRect.right : roiRect.left, y = bottom ? roiRect.bottom : roiRect.top;
            c.drawLine(x, y, x + (right ? -corner : corner), y, paint);
            c.drawLine(x, y, x, y + (bottom ? -corner : corner), paint);
        }
    }
    private boolean canAim() {
        if (!found || hit.isEmpty() || tracker == null || launchY <= ballRadius * 3) return false;
        aimX = hit.centerX();
        aimY = hit.top + hit.height() * .63f;
        aimRadiusX = Math.max(ballRadius, Math.min(hit.width() * .23f, getWidth() * .12f));
        aimRadiusY = Math.max(ballRadius, Math.min(hit.height() * .23f, launchY * .17f));
        return aimX > 0 && aimX < getWidth() && aimY > 0 && aimY < launchY - ballRadius * 2;
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                pressedId = -1;
                if (!running || shot != null || !canAim()
                        || Math.hypot(event.getX() - launchX, event.getY() - launchY) > ballRadius * 1.7f) {
                    return false;
                }
                pressedId = id;
                downX = event.getX();
                downY = event.getY();
                downAt = event.getEventTime();
                return true;
            case MotionEvent.ACTION_UP:
                if (pressedId >= 0 && pressedId == id && running && shot == null
                        && SystemClock.uptimeMillis() - lastSeen < 500 && canAim()) {
                    launchThrow(event);
                }
                pressedId = -1;
                return true;
            case MotionEvent.ACTION_POINTER_DOWN:
            case MotionEvent.ACTION_CANCEL:
                pressedId = -1;
                return true;
            default:
                return true;
        }
    }

    private void launchThrow(MotionEvent event) {
        CaptureThrow next = CaptureThrow.project(launchX, launchY, event.getX() - downX,
                downY - event.getY(), event.getEventTime() - downAt);
        if (next == null) return;
        captureId = id;
        captureSpecies = species;
        captureKey = tracker.encounterKey(id);
        captureRect.set(hit);
        shotHit = next.hits(aimX, aimY, aimRadiusX, aimRadiusY);
        captureStart = SystemClock.uptimeMillis();
        resultUntil = 0;
        shot = next;
        invalidate();
    }

    private void finishThrow(long now) {
        if (shot == null || now - captureStart < (shotHit ? HIT_ANIMATION_MS : CaptureThrow.FLIGHT_MS)) return;
        if (shotHit) {
            MonsterRepository.recordCapture(getContext(), captureKey, SPECIES_IDS[captureSpecies]);
            caughtId = captureId;
            tracker.markCaptured(captureId);
            if (id == captureId) {
                found = false;
                initialized = false;
            }
        }
        lastShotHit = shotHit;
        shot = null;
        resultUntil = now + RESULT_MS;
        if (captureListener != null) captureListener.onThrowResult(lastShotHit);
    }

    private void drawThrow(Canvas canvas, long now) {
        long time = now - captureStart;
        float flight = Math.min(1f, time / (float) CaptureThrow.FLIGHT_MS);
        float x = launchX + (shot.endX - launchX) * flight;
        float y = launchY + (shot.endY - launchY) * flight
                - (float) Math.sin(Math.PI * flight) * launchY * .12f;
        if (shotHit) {
            float shrink = Math.max(0, Math.min(1f, 1f - (time - CaptureThrow.FLIGHT_MS) / 260f));
            if (shrink > 0) {
                float anchorX = captureRect.centerX();
                float anchorY = captureRect.centerY();
                rect.set(anchorX + (captureRect.left - anchorX) * shrink,
                        anchorY + (captureRect.top - anchorY) * shrink,
                        anchorX + (captureRect.right - anchorX) * shrink,
                        anchorY + (captureRect.bottom - anchorY) * shrink);
                paint.setColor(Color.WHITE);
                canvas.drawBitmap(monsters[captureSpecies], null, rect, paint);
            } else {
                x += (float) Math.sin(time / 55.0) * ballRadius * .13f;
            }
        }
        drawCapsule(canvas, x, y, ballRadius * (1f - flight * .32f));
    }

    private void drawCapsule(Canvas c, float x, float y, float radius) {
        paint.setColor(0x663DF2C1);
        c.drawCircle(x, y, radius * 1.23f, paint);
        paint.setColor(0xFF101E2F);
        c.drawCircle(x, y, radius, paint);
        paint.setColor(MINT);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(radius * .075f);
        c.drawCircle(x, y, radius * .87f, paint);
        rect.set(x - radius * .69f, y - radius * .69f, x + radius * .69f, y + radius * .69f);
        c.drawArc(rect, 22, 135, false, paint);
        c.drawArc(rect, 202, 135, false, paint);
        paint.setStyle(Paint.Style.FILL);
        core.reset();
        core.moveTo(x, y - radius * .42f);
        core.lineTo(x + radius * .42f, y);
        core.lineTo(x, y + radius * .42f);
        core.lineTo(x - radius * .42f, y);
        core.close();
        c.drawPath(core, paint);
        paint.setColor(TEXT);
        c.drawCircle(x, y, radius * .13f, paint);
    }
}
