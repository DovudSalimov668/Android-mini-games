package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Four walls, four paddles that never stop sliding. Press to change direction. */
public class PongPrison extends MiniGame {
    final float[] p = {0.5f, 0.5f, 0.5f, 0.5f}, dir = {1, -1, 1, -1}, ouch = new float[4];
    static final int M = 5;
    final float[] x = new float[M], y = new float[M], vx = new float[M], vy = new float[M], wait = new float[M];
    final int[] last = new int[M];
    int balls = 1;
    float s, l0, t0;
    /** Seconds of extra-wide paddle; the gift in the middle hands out these, shields and spare balls. */
    final float[] wide = new float[4];
    float gift = 6, spin0;
    int giftKind = -1;
    final float[][] trail = new float[M][12];

    float pw(int i) {
        return wide[i] > 0 ? 0.36f : 0.24f;
    }

    protected void init() {
        hearts(3);
        limit = 75;
        for (int i = 0; i < 4; i++) wide[i] = 0;
        s = ah - 8;
        l0 = cx - s / 2;
        t0 = cy - s / 2;
        serve(0);
    }

    void serve(int k) {
        x[k] = 0.5f;
        y[k] = 0.5f;
        float a = rr(0, 6.28f);
        float v = 0.42f + t * 0.004f;
        vx[k] = cos(a) * v;
        vy[k] = sin(a) * v;
        if (Math.abs(vx[k]) < 0.12f) vx[k] = 0.2f;
        if (Math.abs(vy[k]) < 0.12f) vy[k] = 0.2f;
        wait[k] = 0.7f;
        last[k] = -1;
    }

    protected void press(int i) {
        dir[i] = -dir[i];
        snd(Sfx.TAP);
    }

    /** Side of the square that seat i guards: 0 bottom, 1 top, 2 right, 3 left. */
    protected void bot(int i, float dt) {
        bt[i] -= dt;
        if (bt[i] > 0) return;
        bt[i] = 0.07f + (1 - sk[i]) * 0.16f;
        float best = 9, goal = 0.5f;
        for (int k = 0; k < balls; k++) {
            float v = i == 0 ? vy[k] : i == 1 ? -vy[k] : i == 2 ? vx[k] : -vx[k];
            float g = i == 0 ? 1 - y[k] : i == 1 ? y[k] : i == 2 ? 1 - x[k] : x[k];
            if (v <= 0) continue;
            float tm = g / v;
            if (tm < best) {
                best = tm;
                goal = i < 2 ? x[k] + vx[k] * tm : y[k] + vy[k] * tm;
                if (goal < 0) goal = -goal;
                if (goal > 1) goal = 2 - goal;
            }
        }
        goal += err(i, 0.07f);
        float d = goal - p[i];
        if (Math.abs(d) > 0.05f && d * dir[i] < 0) press(i);
    }

    protected void update(float dt) {
        spin0 += dt;
        for (int i = 0; i < n; i++) wide[i] -= dt;
        gift -= dt;
        if (gift < 0 && giftKind < 0) giftKind = ri(3);
        for (int k = 0; k < balls && giftKind >= 0; k++) if (wait[k] <= 0 && last[k] >= 0 && dist(x[k], y[k], 0.5f, 0.5f) < 0.075f) {
            int i = last[k];
            float bx = l0 + s / 2, by = t0 + s / 2;
            fx.burst(bx, by, GOLD, 18, 320);
            if (giftKind == 0) {
                wide[i] = 9;
                fx.say(bx, by - 40, "WIDE PADDLE!", 28, LIGHT[i]);
                snd(Sfx.POWER);
            } else if (giftKind == 1) take(i, SHIELD, bx, by);
            else if (balls < M) {
                fx.say(bx, by - 40, "EXTRA BALL!", 28, WHITE);
                snd(Sfx.BELL);
                serve(balls++);
                last[balls - 1] = i;
            }
            giftKind = -1;
            gift = rr(6, 10);
        }
        for (int k = 0; k < balls; k++) {
            System.arraycopy(trail[k], 0, trail[k], 2, 10);
            trail[k][0] = x[k];
            trail[k][1] = y[k];
        }
        int want = 1 + (int) (t / 15);
        while (balls < Math.min(want, 1 + n)) {
            serve(balls++);
            snd(Sfx.BELL);
        }
        for (int i = 0; i < n; i++) {
            ouch[i] -= dt;
            p[i] += dir[i] * 0.62f * dt;
            float h = pw(i) / 2;
            if (p[i] < h) { p[i] = h; dir[i] = 1; }
            if (p[i] > 1 - h) { p[i] = 1 - h; dir[i] = -1; }
        }
        for (int k = 0; k < balls; k++) {
            if (wait[k] > 0) {
                wait[k] -= dt;
                continue;
            }
            x[k] += vx[k] * dt;
            y[k] += vy[k] * dt;
            if (y[k] > 0.955f && vy[k] > 0) side(k, 0);
            else if (y[k] < 0.045f && vy[k] < 0) side(k, 1);
            else if (x[k] > 0.955f && vx[k] > 0) side(k, 2);
            else if (x[k] < 0.045f && vx[k] < 0) side(k, 3);
        }
    }

    void side(int k, int i) {
        boolean flat = i < 2;
        float at = flat ? x[k] : y[k];
        boolean wall = i >= n || out[i];
        if (!wall && Math.abs(at - p[i]) > pw(i) / 2 + 0.025f) {
            float bx = l0 + clamp(x[k], 0, 1) * s, by = t0 + clamp(y[k], 0, 1) * s;
            ouch[i] = 0.6f;
            fx.burst(bx, by, WHITE, 12, 320);
            serve(k);
            hurt(i, bx, by);
            return;
        }
        float bend = wall ? rr(-0.05f, 0.05f) : (at - p[i]) * 2.2f, up = wall ? 1 : 1.035f;
        if (flat) {
            vy[k] = -vy[k] * up;
            vx[k] = clamp(vx[k] + bend, -0.7f, 0.7f);
        } else {
            vx[k] = -vx[k] * up;
            vy[k] = clamp(vy[k] + bend, -0.7f, 0.7f);
        }
        if (!wall) {
            last[k] = i;
            fx.wave(l0 + x[k] * s, t0 + y[k] * s, 40, COL[i]);
        }
        snd(wall ? Sfx.TAP : Sfx.POP);
    }

    protected void scenery(Canvas c) {
        Scene.paint(c, Scene.STAGE, W, H, 2);
        float s0 = ah - 8, l = cx - s0 / 2, u = cy - s0 / 2;
        Scene.floor(c, Scene.NEON, l, u, l + s0, u + s0, 20, 10, 5);
        for (int k = 0; k < 3; k++) ring(c, cx, cy, 92, 12 - k * 4, alpha(0xFF5FD4FF, 0.2f + k * 0.25f));
        line(c, l + 34, cy, l + s0 - 34, cy, 3, 0x665FD4FF);
        line(c, cx, u + 34, cx, u + s0 - 34, 3, 0x665FD4FF);
    }

    public void draw(Canvas c) {
        for (int i = 0; i < 4; i++) {
            float in = 17;
            if (i >= n || out[i]) {
                float a = i == 2 ? l0 + s - 18 : l0 + 3, b = i == 0 ? t0 + s - 18 : t0 + 3, e = i == 3 ? l0 + 18 : l0 + s - 3, f = i == 1 ? t0 + 18 : t0 + s - 3;
                obox(c, a, b, e, f, 6, 0xFF6A5A9A);
                continue;
            }
            float m = p[i] * s, h = pw(i) * s / 2, px0, py0;
            int col = ouch[i] > 0 && (int) (ouch[i] * 16) % 2 == 0 ? WHITE : COL[i];
            boolean flat = i < 2;
            px0 = flat ? l0 + m : i == 2 ? l0 + s - in : l0 + in;
            py0 = flat ? i == 0 ? t0 + s - in : t0 + in : t0 + m;
            float hx = flat ? h : 12, hy = flat ? 12 : h;
            glow(c, px0, py0, h * 1.25f, alpha(col, 0.55f));
            if (shield[i] > 0) frame(c, px0 - hx - 8, py0 - hy - 8, px0 + hx + 8, py0 + hy + 8, 18, 4, 0xCC9FF0FF);
            obox(c, px0 - hx, py0 - hy, px0 + hx, py0 + hy, 12, col);
            float q = dir[i] * (h - 15);
            arrow(c, px0 + (flat ? q : 0), py0 + (flat ? 0 : q), 10, flat ? dir[i] > 0 ? 0 : 3.14f : dir[i] > 0 ? 1.57f : -1.57f, WHITE);
            critter(c, i, px0, py0, 22, 0, 0, ouch[i] > 0 ? DIZZY : CALM);
        }
        if (giftKind >= 0) {
            float q = 26 + sin(time * 5) * 3;
            glow(c, cx, cy, 90, 0xAAFFE27A);
            c.save();
            c.rotate(sin(time * 3) * 10, cx, cy);
            obox(c, cx - q, cy - q * 0.8f, cx + q, cy + q, 6, 0xFFFF7FBF);
            gbox(c, cx - 5, cy - q * 0.8f, cx + 5, cy + q, 0, 0xFFFFF3B0, GOLD);
            obox(c, cx - q - 4, cy - q - 2, cx + q + 4, cy - q * 0.5f, 5, 0xFFFF9BD2);
            c.restore();
        }
        for (int k = 0; k < balls; k++) {
            int col = last[k] < 0 ? WHITE : COL[last[k]];
            float bx = l0 + x[k] * s, by = t0 + y[k] * s, r = wait[k] > 0 ? 13 * (1 - wait[k]) : 13;
            if (wait[k] <= 0) for (int q = 10; q >= 2; q -= 2) circ(c, l0 + trail[k][q] * s, t0 + trail[k][q + 1] * s, 12 - q * 0.9f, alpha(col, 0.34f - q * 0.028f));
            glow(c, bx, by, 44, alpha(col, 0.7f));
            dot(c, bx, by, r, light(col, 0.4f));
        }
    }
}
