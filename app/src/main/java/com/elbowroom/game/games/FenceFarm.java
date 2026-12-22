package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Draw fences in turn. Close a field to farm it and go again. The golden pumpkin counts triple. */
public class FenceFarm extends MiniGame {
    int cols = 5, rows = 3, cur, last = -1, gold;
    float cell, gx, gy, think = 1, idle;
    /** Fences: horizontal ones first, then vertical ones. Value is the owner + 1. */
    int[] f, box0;
    final float[] age = new float[60];
    int hs;

    protected void init() {
        limit = 180;
        if (n == 2) cols = 4;
        cell = Math.min((aw - 50) / cols, (ah - 60) / rows);
        gx = cx - cols * cell / 2;
        gy = cy - rows * cell / 2 + 10;
        hs = cols * (rows + 1);
        f = new int[hs + (cols + 1) * rows];
        box0 = new int[cols * rows];
        gold = ri(box0.length);
        cur = ri(n);
    }

    float ex(int e) { return e < hs ? gx + (e % cols + 0.5f) * cell : gx + (e - hs) % (cols + 1) * cell; }

    float ey(int e) { return e < hs ? gy + e / cols * cell : gy + ((e - hs) / (cols + 1) + 0.5f) * cell; }

    int edge(int b, int s) {
        int a = b % cols, r = b / cols;
        return s == 0 ? a + r * cols : s == 1 ? a + (r + 1) * cols : hs + a + r * (cols + 1) + (s == 2 ? 0 : 1);
    }

    int sides(int b) {
        int q = 0;
        for (int s = 0; s < 4; s++) if (f[edge(b, s)] > 0) q++;
        return q;
    }

    void build(int e) {
        if (f[e] > 0) return;
        f[e] = cur + 1;
        last = e;
        age[e] = t;
        boolean again = false;
        int left = 0;
        for (int b = 0; b < box0.length; b++) {
            if (box0[b] == 0 && sides(b) == 4) {
                box0[b] = cur + 1;
                float x = gx + (b % cols + 0.5f) * cell, y = gy + (b / cols + 0.5f) * cell;
                gain(cur, b == gold ? 3 : 1, x, y - 30);
                fx.burst(x, y, COL[cur], 18, 320);
                again = true;
            }
            if (box0[b] == 0) left++;
        }
        snd(again ? Sfx.BELL : Sfx.TAP);
        if (!again) cur = (cur + 1) % n;
        think = rr(0.4f, 0.85f);
        idle = 0;
        if (left == 0) finish();
    }

    int choose(float skill) {
        int e = -1, m = 0;
        for (int b = 0; b < box0.length; b++) if (sides(b) == 3 && rnd.nextFloat() < 0.5f + skill * 0.6f)
            for (int s = 0; s < 4; s++) if (f[edge(b, s)] == 0) return edge(b, s);
        for (int pass = 0; pass < 2 && e < 0; pass++) for (int k = 0; k < f.length; k++) {
            if (f[k] > 0) continue;
            boolean gives = false;
            for (int b = 0; b < box0.length; b++) for (int s = 0; s < 4; s++) gives |= edge(b, s) == k && sides(b) == 2;
            if (gives && pass == 0 && rnd.nextFloat() < skill * 1.15f) continue;
            if (ri(++m) == 0) e = k;
        }
        return e;
    }

    @Override
    protected void tap(float x, float y) {
        if (!human[cur]) return;
        int b = -1;
        float bd = cell * 0.44f;
        for (int e = 0; e < f.length; e++) if (f[e] == 0) {
            float dx = Math.abs(x - ex(e)), dy = Math.abs(y - ey(e)), d = e < hs ? Math.max(dx * 0.6f, dy) : Math.max(dx, dy * 0.6f);
            if (d < bd) {
                bd = d;
                b = e;
            }
        }
        if (b >= 0) build(b);
    }

    protected void bot(int i, float dt) {
        if (i != cur) return;
        think -= dt;
        if (think <= 0) build(choose(sk[i]));
    }

    protected void update(float dt) {
        idle += dt;
        if (idle > 7) build(choose(0.5f));
    }

    public void draw(Canvas c) {
        bg(c, W, H, mix(COL[cur], 0xFF3A5A2A, 0.6f));
        obox(c, gx - 26, gy - 26, gx + cols * cell + 26, gy + rows * cell + 26, 26, 0xFF9ACB62);
        for (int b = 0; b < box0.length; b++) {
            float x = gx + (b % cols + 0.5f) * cell, y = gy + (b / cols + 0.5f) * cell, h = cell / 2 - 6;
            box(c, x - h, y - h, x + h, y + h, 14, box0[b] > 0 ? COL[box0[b] - 1] : 0xFFB6DB82);
            if (box0[b] > 0) {
                for (int k = 0; k < 4; k++) line(c, x - h + 14, y - h + 22 + k * (h * 2 - 40) / 3, x + h - 14, y - h + 22 + k * (h * 2 - 40) / 3, 7, DARK[box0[b] - 1]);
                critter(c, box0[b] - 1, x, y + 4, Math.min(34, cell * 0.24f), 0, 0, HAPPY);
            }
            if (b == gold) {
                float r = box0[b] > 0 ? 14 : 24, yy = box0[b] > 0 ? y - h + 20 : y;
                float xx = box0[b] > 0 ? x + h - 22 : x;
                oval(c, xx, yy, r * 1.25f + 4, r + 4, INK);
                oval(c, xx, yy, r * 1.25f, r, 0xFFFF9A2E);
                oval(c, xx, yy, r * 0.5f, r, 0xFFFFB84F);
                line(c, xx, yy - r, xx + 4, yy - r - 9, 6, 0xFF3F8F43);
            }
        }
        for (int e = 0; e < f.length; e++) {
            boolean hz = e < hs;
            float x = ex(e), y = ey(e), l = cell / 2 - 13;
            if (f[e] == 0) {
                for (int k = -1; k <= 1; k++) circ(c, x + (hz ? k * l * 0.5f : 0), y + (hz ? 0 : k * l * 0.5f), 5, human[cur] ? 0xAAFFFFFF : 0x55FFFFFF);
                continue;
            }
            float w = e == last && t - age[e] < 0.3f ? 20 : 13;
            line(c, x - (hz ? l : 0), y - (hz ? 0 : l), x + (hz ? l : 0), y + (hz ? 0 : l), w + 7, INK);
            line(c, x - (hz ? l : 0), y - (hz ? 0 : l), x + (hz ? l : 0), y + (hz ? 0 : l), w, COL[f[e] - 1]);
        }
        for (int a = 0; a <= cols; a++) for (int b = 0; b <= rows; b++) dot(c, gx + a * cell, gy + b * cell, 10, 0xFFE8C48A);
        if (idle > 3) box(c, gx, gy - 44, gx + cols * cell * (1 - idle / 7), gy - 36, 4, COL[cur]);
        float x = cornerX(cur) == 0 ? 62 : W - 62, y = cornerY(cur) == 0 ? 214 : H - 214;
        otext(c, "GO!", x, y, 44, COL[cur]);
    }
}
