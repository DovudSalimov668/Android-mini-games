package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Bitmap;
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
    float[] grown;

    protected void init() {
        theme = Scene.MEADOW;
        limit = 180;
        if (n == 2) cols = 4;
        cell = Math.min((aw - 50) / cols, (ah - 60) / rows);
        gx = cx - cols * cell / 2;
        gy = cy - rows * cell / 2 + 10;
        hs = cols * (rows + 1);
        f = new int[hs + (cols + 1) * rows];
        box0 = new int[cols * rows];
        grown = new float[cols * rows];
        gold = ri(box0.length);
        cur = ri(n);
    }

    @Override
    public int turn() {
        return cur;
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
                grown[b] = 1;
                if (b == gold) fx.party(x, y, 24);
                again = true;
            }
            if (box0[b] == 0) left++;
        }
        snd(again ? Sfx.BELL : Sfx.CHOP);
        if (again) snd(Sfx.VOICE + cur);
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
        for (int b = 0; b < grown.length; b++) if (grown[b] > 0) grown[b] -= dt * 2.5f;
        if (idle > 7) build(choose(0.5f));
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        Scene.floor(c, Scene.DIRT, gx - 34, gy - 34, gx + cols * cell + 34, gy + rows * cell + 30, 30, 15, 6);
        for (int b = 0; b < box0.length; b++) {
            float x = gx + (b % cols + 0.5f) * cell, y = gy + (b / cols + 0.5f) * cell, h = cell / 2 - 9;
            gbox(c, x - h, y - h, x + h, y + h, 16, 0xFFA8DC7C, 0xFF86C462);
            java.util.Random r = new java.util.Random(b);
            Scene.skin(c, Scene.GRASS, x - h, y - h, x + h, y + h, 16);
            Scene.grass(c, x - h + 10, y - h + 14, x + h - 10, y + h - 6, 6, 0xFF97D06F, r);
            for (int k = 0; k < 7; k++) {
                float qx = x - h + 14 + r.nextFloat() * (h * 2 - 28), qy = y - h + 18 + r.nextFloat() * (h * 2 - 30);
                if (k == 0) Scene.flower(c, qx, qy, 0.9f, r.nextBoolean() ? WHITE : 0xFFFF9BD2);
                else for (int s = -1; s <= 1; s++) line(c, qx, qy, qx + s * 4, qy - 9, 2.6f, 0xFF6FB052);
            }
        }
    }

    void pumpkin(Canvas c, float x, float y, float r) {
        shadow(c, x, y + r, r * 1.4f);
        glow(c, x, y, r * 2.4f, 0xAAFFE27A);
        for (int s = -1; s <= 1; s += 2) oval(c, x + s * r * 0.6f, y, r * 0.75f + 3, r + 3, Art.edge(0xFFFF9A2E));
        oval(c, x, y, r * 0.7f + 3, r * 1.06f + 3, Art.edge(0xFFFF9A2E));
        for (int s = -1; s <= 1; s += 2) oval(c, x + s * r * 0.6f, y, r * 0.75f, r, 0xFFF08A1E);
        oval(c, x, y, r * 0.62f, r * 1.04f, 0xFFFFB04A);
        lit(c, x, y, r * 1.3f, r);
        line(c, x, y - r, x + 5, y - r - 11, 8, Art.edge(0xFF3F8F43));
        line(c, x, y - r, x + 5, y - r - 11, 4, 0xFF5FB85F);
        star(c, x + r * 0.7f, y - r * 0.6f, r * 0.3f, time * 2, WHITE);
    }

    /** Finished fields, painted once per owner. */
    private final Bitmap[] crop = new Bitmap[4];

    /** A field with rows of cabbages in the owner's colour; q runs from 1 to 0 while they grow. */
    private void field(Canvas c, int o, float x, float y, float h, float q) {
        gbox(c, x - h, y - h, x + h, y + h, 16, light(COL[o], 0.2f + q * 0.6f), DARK[o]);
        // rows of cabbages in the owner's colour
        for (int r = 0; r < 3; r++) {
            float yy = y - h + 24 + r * (h * 2 - 44) / 2;
            line(c, x - h + 14, yy + 7, x + h - 14, yy + 7, 9, shade(COL[o], 0.42f));
            for (int k = 0; k < 5; k++) {
                float xx = x - h + 20 + k * (h * 2 - 40) / 4, s = 8 * (1 - q);
                circ(c, xx, yy, s + 2.5f, Art.edge(LIGHT[o]));
                circ(c, xx, yy, s, light(COL[o], 0.5f));
                circ(c, xx - 2, yy - 2, s * 0.4f, WHITE);
            }
        }
    }

    public void draw(Canvas c) {
        glow(c, spawnX(cur, 0.95f), spawnY(cur, 0.7f), 300, alpha(COL[cur], 0.55f));
        for (int b = 0; b < box0.length; b++) {
            float x = gx + (b % cols + 0.5f) * cell, y = gy + (b / cols + 0.5f) * cell, h = cell / 2 - 9;
            int o = box0[b] - 1;
            if (o >= 0) {
                float q = Math.max(0, grown[b]);
                if (q > 0) field(c, o, x, y, h, q);
                else {
                    int px0 = Math.round(h * 2 * res);
                    if (crop[o] == null) {
                        crop[o] = Bitmap.createBitmap(px0, px0, Bitmap.Config.ARGB_8888);
                        Canvas m = new Canvas(crop[o]);
                        m.scale(px0 / (h * 2), px0 / (h * 2));
                        field(m, o, h, h, h, 0);
                    }
                    image(c, crop[o], x - h, y - h, x + h, y + h);
                }
                critter(c, o, x, y + 4 - q * 30, Math.min(36, cell * 0.26f), 0, 0, HAPPY, 1 + q * 0.2f, 1 - q * 0.2f, sin(time * 3 + b) * 4);
            }
            if (b == gold) pumpkin(c, o >= 0 ? x + h - 22 : x, o >= 0 ? y - h + 22 : y, o >= 0 ? 13 : 24 + sin(time * 4) * 1.5f);
        }
        for (int e = 0; e < f.length; e++) {
            boolean hz = e < hs;
            float x = ex(e), y = ey(e), l = cell / 2 - 14;
            if (f[e] == 0) {
                for (int k = -1; k <= 1; k++) circ(c, x + (hz ? k * l * 0.5f : 0), y + (hz ? 0 : k * l * 0.5f), 5.5f, human[cur] ? alpha(WHITE, 0.7f + 0.3f * sin(time * 5)) : 0x55FFFFFF);
                continue;
            }
            float in = clamp((t - age[e]) * 6, 0, 1), up = (1 - in) * 26;
            int col = COL[f[e] - 1];
            if (hz) for (int k = 0; k < 2; k++) obox(c, x - l, y - 12 + k * 12 - up, x + l, y - 5 + k * 12 - up, 3, col);
            else {
                obox(c, x - 6, y - l - 8 - up, x + 6, y + l - 6 - up, 5, col);
                for (float q = y - l + 6; q < y + l - 10; q += 20) line(c, x - 5, q - up, x + 5, q - up, 3, shade(col, 0.35f));
            }
        }
        for (int b = 0; b <= rows; b++) for (int a = 0; a <= cols; a++) {
            float x = gx + a * cell, y = gy + b * cell;
            shadow(c, x, y + 9, 14);
            obox(c, x - 7, y - 20, x + 7, y + 8, 5, 0xFFE8C48A);
            oval(c, x, y - 18, 6, 3.5f, 0xFFFFE9C0);
        }
        float bx = spawnX(cur, 0.98f), by = spawnY(cur, 0.62f);
        shadow(c, bx, by + 36, 40);
        critter(c, cur, bx, by, 36 + sin(time * 6) * 2, clamp((cx - bx) / 100, -1, 1), 0, CALM);
        if (idle > 3) gbox(c, gx, gy - 52, gx + Math.max(12, cols * cell * (1 - idle / 7)), gy - 41, 5, LIGHT[cur], COL[cur]);
    }
}
