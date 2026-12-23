package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Pogo sticks full of paint. They never stop; each press turns you right. Close a loop and everything inside is yours. */
public class PogoPainters extends MiniGame {
    static final int[] DX = {1, 0, -1, 0}, DY = {0, 1, 0, -1};
    int cols, rows;
    float cell, gx, gy;
    int[] own, queue;
    float[] pop;
    boolean[] mark;
    final int[] x = new int[4], y = new int[4], d = new int[4], cnt = new int[4];
    final float[] hop = new float[4];
    int bombX = -1, bombY;
    float bombIn = 4;

    protected void init() {
        theme = Scene.LAB;
        limit = 40;
        cell = 58;
        cols = (int) (aw / cell);
        rows = (int) (ah / cell);
        gx = cx - cols * cell / 2;
        gy = cy - rows * cell / 2;
        own = new int[cols * rows];
        pop = new float[own.length];
        mark = new boolean[own.length];
        queue = new int[own.length];
        for (int i = 0; i < n; i++) {
            x[i] = i == 0 || i == 3 ? 1 : cols - 2;
            y[i] = i == 0 || i == 2 ? rows - 2 : 1;
            boolean along = chance(0.5f);
            d[i] = along ? (i == 0 || i == 3 ? 0 : 2) : (i == 0 || i == 2 ? 3 : 1);
            hop[i] = rr(0, 0.9f);
            paint(i, x[i], y[i]);
        }
    }

    void paint(int i, int px0, int py0) {
        if (px0 < 0 || py0 < 0 || px0 >= cols || py0 >= rows) return;
        int k = px0 + py0 * cols, o = own[k] - 1;
        if (o == i) return;
        if (o >= 0) score[o]--;
        own[k] = i + 1;
        pop[k] = 1;
        score[i]++;
    }

    /** Fills every pocket that is completely surrounded by player i's paint. */
    void loop(int i) {
        java.util.Arrays.fill(mark, false);
        int head = 0, end = 0;
        for (int k = 0; k < own.length; k++) {
            int a = k % cols, b = k / cols;
            if ((a == 0 || b == 0 || a == cols - 1 || b == rows - 1) && own[k] != i + 1) {
                mark[k] = true;
                queue[end++] = k;
            }
        }
        while (head < end) {
            int k = queue[head++], a = k % cols, b = k / cols;
            for (int d0 = 0; d0 < 4; d0++) {
                int a1 = a + DX[d0], b1 = b + DY[d0], q = a1 + b1 * cols;
                if (!in(a1, b1) || mark[q] || own[q] == i + 1) continue;
                mark[q] = true;
                queue[end++] = q;
            }
        }
        int won = 0;
        for (int k = 0; k < own.length; k++) if (!mark[k] && own[k] != i + 1) {
            paint(i, k % cols, k / cols);
            pop[k] = 1;
            won++;
        }
        if (won == 0) return;
        fx.say(px0(x[i]), py0(y[i]) - 50, Tr.f("LOOP! +#", won), 30, GOLD);
        fx.punch = Math.min(1, won * 0.06f);
        snd(won > 5 ? Sfx.POWER : Sfx.SPLASH);
    }

    boolean in(int px0, int py0) {
        return px0 >= 0 && py0 >= 0 && px0 < cols && py0 < rows;
    }

    protected void press(int i) {
        d[i] = (d[i] + 1) % 4;
        snd(Sfx.TAP);
    }

    int worth(int i, int dir) {
        int v = 0;
        for (int k = 1; k <= 4; k++) {
            int qx = x[i] + DX[dir] * k, qy = y[i] + DY[dir] * k;
            if (!in(qx, qy)) return v - (5 - k);
            if (qx == bombX && qy == bombY) v += 9;
            int o = own[qx + qy * cols];
            if (o != i + 1) v += o == 0 ? 2 : 3;
        }
        return v;
    }

    /** Plans of the robots: sides left, steps left on this side, and the size of the rectangle. */
    final int[] legs = new int[4], leg = new int[4], sideA = new int[4], sideB = new int[4];

    protected void bot(int i, float dt) {
        bt[i] -= dt;
        if (bt[i] > 0) return;
        bt[i] = rr(0.12f, 0.5f - sk[i] * 0.35f);
        if (legs[i] > 0) {
            // Walking a rectangle: turn at the end of every side.
            bt[i] = 0;
            if (leg[i] > 0) return;
            press(i);
            legs[i]--;
            leg[i] = legs[i] % 2 == 0 ? sideA[i] : sideB[i];
            bt[i] = 0.05f;
            return;
        }
        if (chance(sk[i] * 0.3f) && worth(i, d[i]) > 1 && worth(i, (d[i] + 1) % 4) > 1) {
            sideA[i] = 4 + ri(2);
            sideB[i] = 3 + ri(2);
            legs[i] = 4;
            leg[i] = sideB[i];
            return;
        }
        int a = worth(i, d[i]), b = worth(i, (d[i] + 1) % 4), e = worth(i, (d[i] + 3) % 4);
        if (a < b || a <= 0 || a + 3 < e) press(i);
    }

    protected void update(float dt) {
        for (int k = 0; k < pop.length; k++) if (pop[k] > 0) pop[k] -= dt * 3.4f;
        for (int i = 0; i < n; i++) {
            hop[i] += dt / 0.2f;
            if (hop[i] < 1) continue;
            hop[i] -= 1;
            leg[i]--;
            int qx = x[i] + DX[d[i]], qy = y[i] + DY[d[i]];
            if (!in(qx, qy)) {
                d[i] = (d[i] + 1) % 4;
                qx = x[i] + DX[d[i]];
                qy = y[i] + DY[d[i]];
                if (!in(qx, qy)) {
                    d[i] = (d[i] + 2) % 4;
                    qx = x[i] + DX[d[i]];
                    qy = y[i] + DY[d[i]];
                }
            }
            x[i] = qx;
            y[i] = qy;
            boolean fresh = own[qx + qy * cols] != i + 1;
            paint(i, qx, qy);
            if (!fresh) loop(i);
            if (qx == bombX && qy == bombY) {
                for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) if (Math.abs(a) + Math.abs(b) < 4) paint(i, qx + a, qy + b);
                fx.burst(px0(qx), py0(qy), COL[i], 34, 520);
                fx.shake = 14;
                snd(Sfx.SPLASH);
                bombX = -1;
                bombIn = rr(3, 6);
            }
        }
        if (bombX < 0) {
            bombIn -= dt;
            if (bombIn < 0) {
                bombX = 1 + ri(cols - 2);
                bombY = 1 + ri(rows - 2);
                snd(Sfx.BELL);
            }
        }
    }

    float px0(int k) { return gx + (k + 0.5f) * cell; }

    float py0(int k) { return gy + (k + 0.5f) * cell; }

    protected void scenery(Canvas c) {
        super.scenery(c);
        slab(c, gx - 10, gy - 10, gx + cols * cell + 10, gy + rows * cell + 2, 14, 13, 0xFFB9ACDA);
        for (int a = 0; a < cols; a++) for (int b = 0; b < rows; b++) tile(c, a, b, (a + b) % 2 == 0 ? 0xFFFFFFFF : 0xFFF1EAFA, 0);
    }

    void tile(Canvas c, int a, int b, int col, float up) {
        float l = gx + a * cell + 2, u = gy + b * cell + 2 - up * 7, s = cell - 4;
        box(c, l, u + 6 + up * 7, l + s, u + s + 1 + up * 5, 10, shade(col, 0.38f));
        box(c, l, u, l + s, u + s - 5, 10, col);
        box(c, l + 6, u + 3, l + s - 6, u + 7, 2, alpha(WHITE, 0.45f));
    }

    public void draw(Canvas c) {
        for (int b = 0; b < rows; b++) for (int a = 0; a < cols; a++) {
            int k = a + b * cols, o = own[k];
            if (o == 0) continue;
            float p = Math.max(0, pop[k]);
            tile(c, a, b, mix((a + b) % 2 == 0 ? COL[o - 1] : light(COL[o - 1], 0.14f), WHITE, p * 0.6f), sin(p * 3.14f));
        }
        if (bombX >= 0) {
            float s = 21 + sin(time * 8) * 3, x0 = px0(bombX), y0 = py0(bombY) - 8;
            shadow(c, x0, y0 + 22, 24);
            glow(c, x0, y0, 60, 0xAAFFFFFF);
            dot(c, x0, y0, s, 0xFF4A3A68);
            for (int k = 0; k < 4; k++) dot(c, x0 + cos(k * 1.57f + time * 3) * 10, y0 + sin(k * 1.57f + time * 3) * 10, 5, COL[k]);
        }
        for (int i = 0; i < n; i++) {
            float h = clamp(hop[i], 0, 1), z = sin(h * 3.14f) * 30, xx = px0(x[i]), yy = py0(y[i]), sq = h < 0.15f || h > 0.85f ? 0.16f : -0.06f;
            int q = (d[i] + 1) % 4;
            shadow(c, xx, yy + 14, 24);
            arrow(c, xx + DX[d[i]] * 42, yy + DY[d[i]] * 42, 14, d[i] * 1.5708f, INK);
            arrow(c, xx + DX[d[i]] * 42, yy + DY[d[i]] * 42, 8, d[i] * 1.5708f, WHITE);
            arrow(c, xx + DX[q] * 34, yy + DY[q] * 34, 8, q * 1.5708f, 0x992B1B3D);
            line(c, xx, yy + 14, xx, yy - z, 9, INK);
            for (float s = yy + 10; s > yy - z; s -= 6) line(c, xx - 4, s, xx + 4, s - 3, 3, 0xFFD5DEEA);
            critter(c, i, xx, yy - 16 - z, 23, DX[d[i]] * 0.8f, DY[d[i]] * 0.8f, HAPPY, 1 + sq, 1 - sq, DX[d[i]] * 9);
        }
    }
}
