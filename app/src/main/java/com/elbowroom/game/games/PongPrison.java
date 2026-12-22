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
    float s, l0, t0, pw = 0.24f;

    protected void init() {
        hearts(3);
        limit = 75;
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
        int want = 1 + (int) (t / 13);
        while (balls < Math.min(want, 1 + n)) {
            serve(balls++);
            snd(Sfx.BELL);
        }
        for (int i = 0; i < n; i++) {
            ouch[i] -= dt;
            p[i] += dir[i] * 0.62f * dt;
            float h = pw / 2;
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
        if (!wall && Math.abs(at - p[i]) > pw / 2 + 0.025f) {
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
        if (!wall) last[k] = i;
        snd(wall ? Sfx.TAP : Sfx.POP);
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF0F5C5A);
        stripes(c, W, H, 50, time * 12, 0xFF126664);
        obox(c, l0, t0, l0 + s, t0 + s, 18, 0xFF1B8A7E);
        ring(c, cx, cy, 90, 7, 0xFF25A394);
        line(c, l0 + 30, cy, l0 + s - 30, cy, 5, 0xFF25A394);
        line(c, cx, t0 + 30, cx, t0 + s - 30, 5, 0xFF25A394);
        for (int i = 0; i < 4; i++) {
            float in = 16;
            if (i >= n || out[i]) {
                int col = 0xFF0A4442;
                if (i == 0) box(c, l0, t0 + s - 14, l0 + s, t0 + s, 6, col);
                if (i == 1) box(c, l0, t0, l0 + s, t0 + 14, 6, col);
                if (i == 2) box(c, l0 + s - 14, t0, l0 + s, t0 + s, 6, col);
                if (i == 3) box(c, l0, t0, l0 + 14, t0 + s, 6, col);
                continue;
            }
            float m = p[i] * s, h = pw * s / 2, px0, py0;
            int col = ouch[i] > 0 && (int) (ouch[i] * 16) % 2 == 0 ? WHITE : COL[i];
            if (i < 2) {
                px0 = l0 + m;
                py0 = i == 0 ? t0 + s - in : t0 + in;
                obox(c, px0 - h, py0 - 11, px0 + h, py0 + 11, 11, col);
                arrow(c, px0 + dir[i] * (h - 14), py0, 9, dir[i] > 0 ? 0 : 3.14f, WHITE);
            } else {
                py0 = t0 + m;
                px0 = i == 2 ? l0 + s - in : l0 + in;
                obox(c, px0 - 11, py0 - h, px0 + 11, py0 + h, 11, col);
                arrow(c, px0, py0 + dir[i] * (h - 14), 9, dir[i] > 0 ? 1.57f : -1.57f, WHITE);
            }
            critter(c, i, px0, py0, 20, 0, 0, ouch[i] > 0 ? DIZZY : CALM);
        }
        for (int k = 0; k < balls; k++)
            dot(c, l0 + x[k] * s, t0 + y[k] * s, wait[k] > 0 ? 12 * (1 - wait[k]) : 12, last[k] < 0 ? WHITE : LIGHT[last[k]]);
    }
}
