package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Drop balls down the pegboard. The buckets shuffle, and rival balls are fair game for a nudge. */
public class PlinkoPals extends MiniGame {
    static final int M = 40, B = 9;
    final float[] x = new float[M], y = new float[M], vx = new float[M], vy = new float[M];
    final int[] o = new int[M];
    final boolean[] on = new boolean[M];
    final int[] left = {9, 9, 9, 9};
    final float[] ph = new float[4], cool = new float[4], spot = new float[4];
    final int[] val = {2, 0, 5, 1, 10, 1, 5, 0, 2};
    float[] pgx, pgy;
    float top, floor, shift = 9, quiet, wob;

    protected void init() {
        limit = 42;
        top = ay + 118;
        floor = ay + ah - 78;
        int rows = 6, cols = (int) (aw / 84);
        pgx = new float[rows * (cols + 1)];
        pgy = new float[rows * (cols + 1)];
        for (int r = 0; r < rows; r++) for (int k = 0; k <= cols; k++) {
            pgx[r * (cols + 1) + k] = r % 2 == 0 && k == cols ? -999 : ax + (k + (r % 2 == 0 ? 0.5f : 0)) * aw / cols;
            pgy[r * (cols + 1) + k] = top + 30 + r * (floor - top - 60) / (rows - 1);
        }
        for (int i = 0; i < n; i++) {
            ph[i] = i * 1.5f;
            spot[i] = rr(0, aw);
        }
    }

    float dx(int i) {
        float q = ph[i] % 2;
        if (q < 0) q += 2;
        return ax + 30 + (q < 1 ? q : 2 - q) * (aw - 60);
    }

    protected void press(int i) {
        if (left[i] <= 0 || cool[i] > 0) return;
        for (int k = 0; k < M; k++) if (!on[k]) {
            on[k] = true;
            o[k] = i;
            x[k] = dx(i);
            y[k] = ay + 76;
            vx[k] = rr(-14, 14);
            vy[k] = 20;
            left[i]--;
            cool[i] = 0.35f;
            snd(Sfx.POP);
            return;
        }
    }

    protected void bot(int i, float dt) {
        bt[i] -= dt;
        if (bt[i] > 0) return;
        if (Math.abs(dx(i) - ax - spot[i]) < 14) {
            botTap(i);
            int b = 0;
            for (int k = 0; k < B; k++) if (val[k] > val[b]) b = k;
            spot[i] = clamp((b + 0.5f) / B * aw + err(i, 260), 40, aw - 40);
            bt[i] = rr(0.3f, 1.6f);
        }
    }

    protected void update(float dt) {
        wob = Math.max(0, wob - dt);
        shift -= dt;
        if (shift <= 0) {
            shift = 7;
            wob = 0.5f;
            for (int k = B - 1; k > 0; k--) {
                int j = ri(k + 1), v = val[k];
                val[k] = val[j];
                val[j] = v;
            }
            snd(Sfx.BELL);
        }
        boolean live = false;
        for (int i = 0; i < n; i++) {
            ph[i] += dt * (0.42f + i * 0.02f);
            cool[i] -= dt;
            live |= left[i] > 0;
        }
        for (int k = 0; k < M; k++) {
            if (!on[k]) continue;
            live = true;
            for (int s = 0; s < 2; s++) {
                float h = dt / 2;
                vy[k] += 760 * h;
                x[k] += vx[k] * h;
                y[k] += vy[k] * h;
                if (x[k] < ax + 13) { x[k] = ax + 13; vx[k] = Math.abs(vx[k]) * 0.6f; }
                if (x[k] > ax + aw - 13) { x[k] = ax + aw - 13; vx[k] = -Math.abs(vx[k]) * 0.6f; }
                for (int p = 0; p < pgx.length; p++) knock(k, pgx[p], pgy[p], 22, 0);
            }
            for (int j = 0; j < k; j++) if (on[j] && dist(x[k], y[k], x[j], y[j]) < 25) {
                float a = ang(x[k] - x[j], y[k] - y[j]);
                vx[k] += cos(a) * 70; vy[k] += sin(a) * 40; vx[j] -= cos(a) * 70; vy[j] -= sin(a) * 40;
                x[k] += cos(a) * 3;
                x[j] -= cos(a) * 3;
            }
            if (y[k] > floor + 24) {
                on[k] = false;
                int b = (int) clamp((x[k] - ax) / aw * B, 0, B - 1);
                if (val[b] > 0) {
                    gain(o[k], val[b], x[k], floor - 6);
                    if (val[b] == 10) fx.burst(x[k], floor, GOLD, 20, 380);
                } else snd(Sfx.BUZZ);
            }
        }
        quiet = live ? 0 : quiet + dt;
        if (quiet > 0.6f) finish();
    }

    void knock(int k, float qx, float qy, float r, float push) {
        float d = dist(x[k], y[k], qx, qy);
        if (d >= r || d < 0.01f) return;
        float nx = (x[k] - qx) / d, ny = (y[k] - qy) / d, v = vx[k] * nx + vy[k] * ny;
        x[k] = qx + nx * r;
        y[k] = qy + ny * r;
        if (v < 0) {
            vx[k] -= nx * v * 1.5f;
            vy[k] -= ny * v * 1.5f;
            vx[k] += rr(-26, 26);
            if (v < -150) snd(Sfx.TICK);
        }
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF7A3E9D);
        obox(c, ax, ay + 56, ax + aw, ay + ah, 20, 0xFF9557BB);
        for (int p = 0; p < pgx.length; p++) {
            circ(c, pgx[p], pgy[p] + 3, 10, 0x44201030);
            circ(c, pgx[p], pgy[p], 9, CREAM);
        }
        float bw = aw / B;
        for (int b = 0; b < B; b++) {
            float jump = wob > 0 ? sin(wob * 30 + b) * 6 : 0;
            int col = val[b] == 10 ? GOLD : val[b] == 5 ? 0xFF6CE5A0 : val[b] == 0 ? 0xFF5A4B6B : 0xFF8FD3FF;
            obox(c, ax + b * bw + 6, floor + 24 + jump, ax + (b + 1) * bw - 6, ay + ah - 8 + jump, 10, col);
            text(c, String.valueOf(val[b]), ax + (b + 0.5f) * bw, floor + 48 + jump, 36, INK);
        }
        for (int k = 0; k < M; k++) if (on[k]) dot(c, x[k], y[k], 12, COL[o[k]]);
        for (int i = 0; i < n; i++) {
            float xx = dx(i);
            if (left[i] > 0) dot(c, xx, ay + 78, 12, COL[i]);
            critter(c, i, xx, ay + 44, 24, 0, 1, left[i] > 0 ? CALM : SLEEPY);
            if (left[i] > 0) otext(c, "x" + left[i], xx + 38, ay + 44, 22, LIGHT[i]);
        }
    }
}
