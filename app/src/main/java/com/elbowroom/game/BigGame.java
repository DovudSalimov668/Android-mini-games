package com.elbowroom.game;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

/**
 * Base class of the full-size games. Every player has a stick and two buttons in their own part of
 * the glass. A game either shows one shared picture or splits the screen, so that everybody has a
 * view of their own, turned to face them.
 */
public abstract class BigGame extends MiniGame {
    /** Buttons held down, and for how long. */
    public final boolean[] a = new boolean[4], b = new boolean[4];
    protected final float[] aFor = new float[4], bFor = new float[4];
    /** Every human has a picture of their own. Set before {@link #init} by the constructor. */
    public boolean split;
    /** Everybody plays together against the game. */
    public boolean coop;
    /** The two choices of the menu: see {@link Games#LEVEL} and {@link Games#STAGE}. */
    public int level, stage;
    /** Players sit around the table; otherwise all on one side. */
    public boolean table;
    /** Labels under the two buttons. */
    public String labelA = "FIRE", labelB = "DASH";
    /** Areas of the glass: left, top, width, height per view, and the seat it belongs to. */
    public int views;
    public final float[] vl = new float[4], vt = new float[4], vw = new float[4], vh = new float[4];
    public final int[] seat = new int[4];
    public final boolean[] turned = new boolean[4];
    /** Player i holds a game controller: no controls on the glass. */
    public final boolean[] pad = new boolean[4];
    /** Best result so far, handed in by the shell. */
    public int record;

    @Override
    protected void layout() {
        limit = 1e9f;
        ax = ay = 0;
        aw = W;
        ah = H;
        cx = W / 2;
        cy = H / 2;
        int h = 0;
        for (int i = 0; i < n; i++) if (human[i]) h++;
        views = Math.max(1, h);
        for (int v = 0; v < views; v++) {
            seat[v] = v;
            boolean two = h == 2, solo = h <= 1, right = v == 1 || v == 2, low = v == 0 || v == 2;
            vl[v] = solo || two && table ? 0 : right ? W / 2 : 0;
            vt[v] = solo || two && !table ? 0 : low ? H / 2 : 0;
            vw[v] = solo || two && table ? W : W / 2;
            vh[v] = solo || two && !table ? H : H / 2;
            turned[v] = table && h > 1 && (v == 1 || v == 3);
        }
    }

    // ---------------------------------------------------------------- input, called by the shell

    /** View under the point, or -1. */
    public final int viewAt(float x, float y) {
        for (int v = 0; v < views; v++) if (human[seat[v]] && x >= vl[v] && x < vl[v] + vw[v] && y >= vt[v] && y < vt[v] + vh[v]) return v;
        return -1;
    }

    public final float localX(int v, float x) {
        return turned[v] ? vl[v] + vw[v] - x : x - vl[v];
    }

    public final float localY(int v, float y) {
        return turned[v] ? vt[v] + vh[v] - y : y - vt[v];
    }

    /** Size of the controls: smaller when four people share the glass. */
    public final float grip(int v) {
        return Math.min(1.1f, Math.min(vw[v] / 720, vh[v] / 380));
    }

    public final float stickX(int v) {
        return 118 * grip(v);
    }

    public final float stickY(int v) {
        return vh[v] - 112 * grip(v);
    }

    public final float buttonX(int v, int k) {
        return vw[v] - (k == 0 ? 92 : 216) * grip(v);
    }

    public final float buttonY(int v, int k) {
        return vh[v] - (k == 0 ? 112 : 74) * grip(v);
    }

    public final void button(int i, int k, boolean down) {
        boolean[] q = k == 0 ? a : b;
        if (q[i] == down || down && overT >= 0) return;
        q[i] = down;
        if (down) taps[i]++;
        (k == 0 ? aFor : bFor)[i] = 0;
        if (k == 0) pressA(i, down);
        else pressB(i, down);
    }

    protected void pressA(int i, boolean down) {}

    protected void pressB(int i, boolean down) {}

    /** The thumb on the first button slides sideways: d in units of a full-size control. */
    public void swipe(int i, float d) {}

    /** Call first in update. */
    protected final void clocks(float dt) {
        for (int i = 0; i < 4; i++) {
            if (a[i]) aFor[i] += dt;
            if (b[i]) bFor[i] += dt;
        }
    }

    // ---------------------------------------------------------------- pace

    /** Size of a computed pixel is multiplied by this: slower phones get coarser pictures instead of a jerky game. */
    protected static float coarse = 1;

    /** The same for the present graphics: light ones start with bigger pixels. */
    protected static float coarse() {
        return Art.lite ? Math.max(coarse, 1.4f) : coarse;
    }
    private static long spent;
    private static int frames;

    /** Reports how long the software renderer needed for one view. */
    protected final void took(long nanos, int v) {
        spent += nanos;
        if (v < views - 1 || ++frames < 40) return;
        long each = spent / frames;
        spent = frames = 0;
        if (each > 8500000L && coarse < 1.9f) coarse *= 1.25f;
    }

    // ---------------------------------------------------------------- picture

    /** Goes into the local picture of a view: origin at its upper left corner, upright for its owner. */
    protected final void enter(Canvas c, int v) {
        c.clipRect(vl[v], vt[v], vl[v] + vw[v], vt[v] + vh[v]);
        c.translate(vl[v] + (turned[v] ? vw[v] : 0), vt[v] + (turned[v] ? vh[v] : 0));
        if (turned[v]) c.rotate(180);
    }

    @Override
    public final void draw(Canvas c) {
        if (split) {
            for (int v = 0; v < views; v++) {
                c.save();
                enter(c, v);
                view(c, v, vw[v], vh[v]);
                c.restore();
            }
            if (views > 1) {
                rect(c, 0, H / 2 - 3, W, H / 2 + 3, INK);
                if (views > 2 || !table) rect(c, W / 2 - 3, 0, W / 2 + 3, H, INK);
            }
        } else world(c);
    }

    /** Split games: what the owner of view v sees, w x h units. */
    protected void view(Canvas c, int v, float w, float h) {}

    /** Shared games: the whole picture. */
    protected void world(Canvas c) {}

    /** Signs for one player on top of everything, in local coordinates. */
    protected void hud(Canvas c, int v, float w, float h) {}

    /** Controls and signs, drawn above the effects. */
    public final void overlay(Canvas c, boolean hints) {
        for (int v = 0; v < views; v++) {
            int i = seat[v];
            c.save();
            enter(c, v);
            hud(c, v, vw[v], vh[v]);
            if (human[i] && overT < 0 && !pad[i]) controls(c, v, hints);
            c.restore();
        }
    }

    /** Finger on the stick of a view: start and current point, local; NaN when nobody touches it. */
    public final float[] thumbX = {Float.NaN, Float.NaN, Float.NaN, Float.NaN}, thumbY = new float[4], baseX = new float[4], baseY = new float[4];

    private void controls(Canvas c, int v, boolean hints) {
        int i = seat[v];
        float g = grip(v), sx0 = stickX(v), sy0 = stickY(v);
        boolean on = !Float.isNaN(thumbX[v]);
        float bx = on ? baseX[v] : sx0, by = on ? baseY[v] : sy0;
        circ(c, bx, by, 66 * g, on ? 0x2EFFFFFF : 0x18FFFFFF);
        ring(c, bx, by, 66 * g, 4, alpha(light(COL[i], 0.4f), on ? 0.75f : 0.4f));
        circ(c, on ? thumbX[v] : bx, on ? thumbY[v] : by, 29 * g, alpha(light(COL[i], 0.3f), on ? 0.8f : 0.4f));
        for (int k = 0; k < 2; k++) {
            float x = buttonX(v, k), y = buttonY(v, k), r = (k == 0 ? 58 : 44) * g;
            boolean dn = k == 0 ? a[i] : b[i];
            float full = ready(i, k);
            circ(c, x, y, r, dn ? alpha(COL[i], 0.75f) : 0x40150A28);
            ring(c, x, y, r, 5, alpha(k == 0 ? light(COL[i], 0.3f) : WHITE, dn ? 1 : 0.6f));
            if (full < 1) arc(c, x, y, r - 8, -90, 360 * full, 5, 0xCCFFFFFF);
            icon(c, i, k, x, y, r * 0.5f, full < 1 ? 0x88FFFFFF : WHITE);
            if (hints) otext(c, k == 0 ? labelA : labelB, x, y - r - 16 * g, 22 * g, WHITE);
        }
        if (hints) otext(c, "MOVE", sx0, sy0 - 84 * g, 22 * g, WHITE);
    }

    /** How far button k has recharged, 0..1. */
    protected float ready(int i, int k) {
        return 1;
    }

    /** Symbol on button k. */
    protected void icon(Canvas c, int i, int k, float x, float y, float s, int col) {
        if (k == 0) {
            ring(c, x, y, s * 0.8f, s * 0.2f, col);
            for (int q = 0; q < 4; q++) line(c, x + cos(q * 1.571f) * s * 0.5f, y + sin(q * 1.571f) * s * 0.5f, x + cos(q * 1.571f) * s * 1.15f, y + sin(q * 1.571f) * s * 1.15f, s * 0.2f, col);
        } else for (int q = 0; q < 2; q++) {
            line(c, x - s * 0.7f + q * s * 0.75f, y - s * 0.6f, x - s * 0.1f + q * s * 0.75f, y, s * 0.26f, col);
            line(c, x - s * 0.7f + q * s * 0.75f, y + s * 0.6f, x - s * 0.1f + q * s * 0.75f, y, s * 0.26f, col);
        }
    }

    // ---------------------------------------------------------------- results

    /** Deeds of the people at the table, for coins and trophies: see {@link Progress}. */
    public final int[] deeds = new int[Progress.STATS];

    /** Player i did something worth counting. Robots do not collect trophies. */
    protected final void deed(int i, int what, int count) {
        if (i >= 0 && i < n && human[i]) deeds[what] += count;
    }

    /** Number that is worth remembering: waves, kills, a time. Higher is better. */
    public int result() {
        int b0 = 0;
        for (int i = 0; i < n; i++) b0 = Math.max(b0, Math.round(score[i]));
        return b0;
    }

    /** Seconds after which robots have made a good picture for the menu. */
    public int poster() {
        return 25;
    }

    /** Is this a good moment for the picture? Asked from then on. */
    public boolean posing() {
        return true;
    }

    /** One line about the round for the result screen. */
    public String summary() {
        return "";
    }

    // ---------------------------------------------------------------- helpers

    /** Turns angle `from` towards `to` by at most `step`. */
    protected static float turn(float from, float to, float step) {
        return from + clamp(adiff(to, from), -step, step);
    }
}
