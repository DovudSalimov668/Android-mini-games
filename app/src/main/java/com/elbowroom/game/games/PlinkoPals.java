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
    /** Two bumpers slide across the board and kick balls back up. */
    float bump(int k) { return cx + sin(time0 * (0.7f + k * 0.23f) + k * 3) * aw * 0.36f; }

    float time0;
    final float[] kick = new float[2];

    protected void init() {
        theme = Scene.FAIR;
        limit = 44;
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
        time0 += dt;
        for (int k = 0; k < 2; k++) kick[k] = Math.max(0, kick[k] - dt * 4);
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
                for (int q = 0; q < 2; q++) {
                    float by = top + (floor - top) * (0.36f + q * 0.36f), d = dist(x[k], y[k], bump(q), by);
                    if (d < 40 && d > 0.1f) {
                        float nx = (x[k] - bump(q)) / d, ny = (y[k] - by) / d;
                        x[k] = bump(q) + nx * 40;
                        y[k] = by + ny * 40;
                        vx[k] = nx * 420;
                        vy[k] = Math.min(ny * 420, 120) - 160;
                        kick[q] = 1;
                        fx.wave(bump(q), by, 60, GOLD);
                        snd(Sfx.BOING);
                    }
                }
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
                    if (val[b] == 10) {
                        fx.burst(x[k], floor, GOLD, 24, 420);
                        fx.party(x[k], floor, 18);
                        snd(Sfx.TILL);
                    }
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
            if (v < -150) snd(Sfx.N0 + (int) clamp((qx - ax) / aw * 4, 0, 3));
        }
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        slab(c, ax - 8, ay + 50, ax + aw + 8, ay + ah - 2, 24, 12, 0xFF8A4FC0);
        gbox(c, ax + 4, ay + 62, ax + aw - 4, ay + ah - 10, 16, 0xFF5A2F92, 0xFF3A1D66);
        for (int k = 0; k < 40; k++) circ(c, ax + 20 + k * 373 % (aw - 40), ay + 80 + k * 191 % (ah - 180), 1.8f, 0x55FFFFFF);
        for (int p = 0; p < pgx.length; p++) if (pgx[p] > 0) {
            glow(c, pgx[p] + 2, pgy[p] + 7, 16, 0x88000820);
            dot(c, pgx[p], pgy[p], 9, 0xFFFFE9C0);
        }
    }

    public void draw(Canvas c) {
        for (int q = 0; q < 2; q++) {
            float by = top + (floor - top) * (0.36f + q * 0.36f), bx = bump(q), r = 27 + kick[q] * 8;
            glow(c, bx, by, 80, alpha(0xFFFF7FBF, 0.6f + kick[q] * 0.4f));
            dot(c, bx, by, r, 0xFFFF5F9A);
            ring(c, bx, by, r * 0.62f, 5, WHITE);
            star(c, bx, by, 11, time, GOLD);
        }
        float bw = aw / B;
        for (int b = 0; b < B; b++) {
            float jump = wob > 0 ? sin(wob * 30 + b) * 8 : 0, l = ax + b * bw + 6, r = ax + (b + 1) * bw - 6;
            int col = val[b] == 10 ? GOLD : val[b] == 5 ? 0xFF4FD98F : val[b] == 0 ? 0xFF6A5A86 : 0xFF6FC4FF;
            if (val[b] == 10) glow(c, (l + r) / 2, floor + 50, 110, alpha(GOLD, 0.6f + 0.3f * sin(time * 6)));
            obox(c, l, floor + 26 + jump, r, ay + ah - 12 + jump, 11, col);
            text(c, String.valueOf(val[b]), (l + r) / 2, floor + 48 + jump, 38, INK);
        }
        for (int k = 0; k < M; k++) if (on[k]) dot(c, x[k], y[k], 13, COL[o[k]]);
        for (int i = 0; i < n; i++) {
            float xx = dx(i);
            line(c, xx, ay - 10, xx, ay + 14, 4, INK);
            if (left[i] > 0) dot(c, xx, ay + 80, 13, COL[i]);
            critter(c, i, xx, ay + 40, 27, 0, 1, left[i] > 0 ? CALM : SLEEPY, 1, 1, sin(time * 4 + i) * 6);
            if (left[i] > 0) otext(c, "x" + left[i], xx + 44, ay + 40, 23, LIGHT[i]);
        }
    }
}
