package com.elbowroom.game;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.os.Build;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.util.Collections;
import java.util.List;

/** Hosts the {@link Shell}: scales the world to the screen, feeds it fingers and frame times. */
public final class GameView extends View {
    private static final float MIN_W = 960, MAX_W = 1700;
    public final Shell shell;
    private float scale = 1, left, top;
    private long last;
    private boolean running, light;

    public GameView(Context context, Shell s) {
        super(context);
        shell = s;
        setKeepScreenOn(true);
        setBackgroundColor(Art.INK);
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        if (w == 0 || h == 0) return;
        scale = Math.min(h / shell.H, w / MIN_W);
        float world = Math.min(MAX_W, w / scale);
        // A running minigame was laid out for the old width: leave it alone.
        if (shell.game == null || shell.screen != Shell.PLAY) shell.W = world;
        else scale = Math.min(h / shell.H, w / shell.W);
        left = (w - shell.W * scale) / 2;
        top = (h - shell.H * scale) / 2;
        Art.res = scale;
        if (Build.VERSION.SDK_INT >= 29) keepEdges(w, h);
    }

    /** Light graphics are drawn with fewer pixels: a smaller view in a layer of its own, which the graphics chip enlarges. */
    static final float LIGHT = 0.67f;

    private void fit() {
        ViewGroup.LayoutParams p = getLayoutParams();
        if (!(getParent() instanceof View) || !(p instanceof FrameLayout.LayoutParams)) return;
        View all = (View) getParent();
        int full = ViewGroup.LayoutParams.MATCH_PARENT, w = Art.lite ? Math.round(all.getWidth() * LIGHT) : full, h = Art.lite ? Math.round(all.getHeight() * LIGHT) : full;
        if (all.getWidth() == 0 || p.width == w && p.height == h) return;
        p.width = w;
        p.height = h;
        ((FrameLayout.LayoutParams) p).gravity = Gravity.LEFT | Gravity.TOP;
        setPivotX(0);
        setPivotY(0);
        setScaleX(Art.lite ? all.getWidth() / (float) w : 1);
        setScaleY(Art.lite ? all.getHeight() / (float) h : 1);
        setLayerType(Art.lite ? LAYER_TYPE_HARDWARE : LAYER_TYPE_NONE, null);
        setLayoutParams(p);
    }

    /** Asks Android 10+ not to treat corner presses as back swipes. Called by name: built for API 23. */
    private void keepEdges(int w, int h) {
        try {
            List<Rect> r = Collections.singletonList(new Rect(0, 0, w, h));
            View.class.getMethod("setSystemGestureExclusionRects", List.class).invoke(this, r);
        } catch (Exception e) {
            // Only a convenience.
        }
    }

    public void setRunning(boolean on) {
        running = on;
        last = 0;
        if (on) postInvalidateOnAnimation();
        else shell.cancel();
    }

    @Override
    protected void onDraw(Canvas c) {
        long now = SystemClock.elapsedRealtimeNanos();
        float dt = last == 0 ? 0.016f : (now - last) / 1e9f;
        shell.measure(dt);
        shell.frame(dt);
        last = now;
        c.save();
        c.translate(left, top);
        c.scale(scale, scale);
        c.clipRect(0, 0, shell.W, shell.H);
        shell.draw(c);
        c.restore();
        if (running) postInvalidateOnAnimation();
        // not while drawing: the size may only change between two pictures
        boolean moved = light && getParent() instanceof View && getWidth() != Math.round(((View) getParent()).getWidth() * LIGHT);
        if (Art.lite != light || moved) {
            light = Art.lite;
            post(new Runnable() {
                @Override
                public void run() {
                    fit();
                }
            });
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int k = e.getActionIndex();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                shell.down(e.getPointerId(k), wx(e.getX(k)), wy(e.getY(k)));
                break;
            case MotionEvent.ACTION_MOVE:
                for (int i = 0; i < e.getPointerCount(); i++) shell.move(e.getPointerId(i), wx(e.getX(i)), wy(e.getY(i)));
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
                shell.up(e.getPointerId(k), wx(e.getX(k)), wy(e.getY(k)));
                break;
            case MotionEvent.ACTION_CANCEL:
                shell.cancel();
                break;
            default:
        }
        return true;
    }

    private float wx(float x) {
        return (x - left) / scale;
    }

    private float wy(float y) {
        return (y - top) / scale;
    }
}
