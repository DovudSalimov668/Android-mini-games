package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Pogo sticks full of paint. They never stop; each press turns you right. */
public class PogoPainters extends MiniGame {
    static final int[] DX = {1, 0, -1, 0}, DY = {0, 1, 0, -1};
    int cols, rows;
    float cell, gx, gy;
    int[] own;
    final int[] x = new int[4], y = new int[4], d = new int[4], cnt = new int[4];
    final float[] hop = new float[4];
    int bombX = -1, bombY;
    float bombIn = 4;

    protected void init() {
        limit = 36;
        cell = 58;
        cols = (int) (aw / cell);
        rows = (int) (ah / cell);
        gx = cx - cols * cell / 2;
        gy = cy - rows * cell / 2;
        own = new int[cols * rows];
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
        score[i]++;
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

    protected void bot(int i, float dt) {
        bt[i] -= dt;
        if (bt[i] > 0) return;
        bt[i] = rr(0.12f, 0.5f - sk[i] * 0.35f);
        int a = worth(i, d[i]), b = worth(i, (d[i] + 1) % 4), e = worth(i, (d[i] + 3) % 4);
        if (a < b || a <= 0 || a + 3 < e) press(i);
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) {
            hop[i] += dt / 0.2f;
            if (hop[i] < 1) continue;
            hop[i] -= 1;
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
            paint(i, qx, qy);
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

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF4B3B7A);
        obox(c, gx - 6, gy - 6, gx + cols * cell + 6, gy + rows * cell + 6, 14, 0xFFEFE6F7);
        for (int a = 0; a < cols; a++) for (int b = 0; b < rows; b++) {
            int o = own[a + b * cols];
            float l = gx + a * cell + 2, tt = gy + b * cell + 2;
            box(c, l, tt, l + cell - 4, tt + cell - 4, 9, o == 0 ? ((a + b) % 2 == 0 ? 0xFFFFFFFF : 0xFFF6F0FB) : (a + b) % 2 == 0 ? COL[o - 1] : mix(COL[o - 1], WHITE, 0.14f));
        }
        if (bombX >= 0) {
            float s = 19 + sin(time * 8) * 3;
            dot(c, px0(bombX), py0(bombY), s, 0xFF3A2D52);
            for (int k = 0; k < 4; k++) circ(c, px0(bombX) + cos(k * 1.57f + time * 3) * 9, py0(bombY) + sin(k * 1.57f + time * 3) * 9, 5, COL[k]);
        }
        for (int i = 0; i < n; i++) {
            float h = clamp(hop[i], 0, 1), z = sin(h * 3.14f) * 26;
            float xx = px0(x[i]) , yy = py0(y[i]);
            int q = (d[i] + 1) % 4;
            shadow(c, xx, yy + 16, 20);
            arrow(c, xx + DX[d[i]] * 40, yy + DY[d[i]] * 40, 13, d[i] * 1.5708f, INK);
            arrow(c, xx + DX[q] * 32, yy + DY[q] * 32, 7, q * 1.5708f, 0x992B1B3D);
            line(c, xx, yy + 16, xx, yy - z, 6, INK);
            critter(c, i, xx, yy - 14 - z, 22, DX[d[i]] * 0.8f, DY[d[i]] * 0.8f, HAPPY);
        }
    }
}
