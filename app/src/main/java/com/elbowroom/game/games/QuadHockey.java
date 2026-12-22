package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Air hockey with a goal in every corner. Your finger is the mallet. */
public class QuadHockey extends MiniGame {
    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4], flash = new float[4];
    static final int M = 3;
    final float[] qx = new float[M], qy = new float[M], qvx = new float[M], qvy = new float[M], wait = new float[M];
    final int[] last = {-1, -1, -1};
    int pucks = 1;
    final float[] slow = new float[M];
    float goal = 124;

    protected void init() {
        limit = 55;
        for (int i = 0; i < n; i++) {
            x[i] = spawnX(i, 0.6f);
            y[i] = spawnY(i, 0.5f);
            point(i, x[i], y[i]);
            score[i] = 5;
        }
        serve(0);
    }

    void serve(int k) {
        qx[k] = cx;
        qy[k] = cy;
        float a = rr(0, 6.28f);
        qvx[k] = cos(a) * 130;
        qvy[k] = sin(a) * 130;
        wait[k] = 0.8f;
        last[k] = -1;
    }

    float gxx(int i) { return i == 0 || i == 3 ? ax : ax + aw; }

    float gyy(int i) { return i == 0 || i == 2 ? ay + ah : ay; }

    protected void bot(int i, float dt) {
        bt[i] -= dt;
        if (bt[i] > 0) return;
        bt[i] = 0.05f + (1 - sk[i]) * 0.17f;
        int b = 0;
        for (int k = 1; k < pucks; k++) if (dist(qx[k], qy[k], gxx(i), gyy(i)) < dist(qx[b], qy[b], gxx(i), gyy(i))) b = k;
        float d = dist(qx[b], qy[b], gxx(i), gyy(i)), tx, ty;
        if (d < aw * (0.3f + sk[i] * 0.2f)) {
            // Strike through the puck toward the middle of the table.
            float s = dist(x[i], y[i], qx[b], qy[b]) < 95 ? 1 : 0, a = ang(cx + aw * 0.3f * sin(t + i) - qx[b], cy - qy[b]);
            tx = qx[b] + qvx[b] * 0.06f + cos(a) * (s * 130 - 50);
            ty = qy[b] + qvy[b] * 0.06f + sin(a) * (s * 130 - 50);
        } else {
            float a = ang(qx[b] - gxx(i), qy[b] - gyy(i));
            tx = gxx(i) + cos(a) * 185;
            ty = gyy(i) + sin(a) * 185;
        }
        float k = 0.25f + sk[i] * 0.3f;
        point(i, px[i] + (tx + err(i, 40) - px[i]) * k, py[i] + (ty + err(i, 40) - py[i]) * k);
        held[i] = true;
    }

    protected void update(float dt) {
        if (pucks < M && t > pucks * 15) {
            serve(pucks++);
            snd(Sfx.BELL);
        }
        for (int i = 0; i < n; i++) {
            flash[i] -= dt;
            float hx = cx - 6, lx = ax + 34, rx = ax + aw - 34, uy = ay + 34, dy = ay + ah - 34;
            boolean left = i == 0 || i == 3, low = i == 0 || i == 2;
            float gx = clamp(held[i] ? px[i] : x[i], left ? lx : cx + 34, left ? hx - 28 : rx);
            float gy = held[i] ? py[i] : y[i];
            gy = n == 2 ? clamp(gy, uy, dy) : clamp(gy, low ? cy + 34 : uy, low ? dy : cy - 34);
            float d = dist(gx, gy, x[i], y[i]), m = 1500 * dt, k = d > m ? m / d : 1;
            float nx = x[i] + (gx - x[i]) * k, ny = y[i] + (gy - y[i]) * k;
            vx[i] = (nx - x[i]) / dt;
            vy[i] = (ny - y[i]) / dt;
            x[i] = nx;
            y[i] = ny;
        }
        for (int k = 0; k < pucks; k++) {
            if (wait[k] > 0) {
                wait[k] -= dt;
                continue;
            }
            float f = (float) Math.exp(-0.16f * dt);
            qvx[k] *= f;
            qvy[k] *= f;
            for (int s = 0; s < 3; s++) {
                qx[k] += qvx[k] * dt / 3;
                qy[k] += qvy[k] * dt / 3;
                if (qx[k] < ax + 20 && qvx[k] < 0 || qx[k] > ax + aw - 20 && qvx[k] > 0) { qvx[k] = -qvx[k] * 0.92f; snd(Sfx.TAP); }
                if (qy[k] < ay + 20 && qvy[k] < 0 || qy[k] > ay + ah - 20 && qvy[k] > 0) { qvy[k] = -qvy[k] * 0.92f; snd(Sfx.TAP); }
                qx[k] = clamp(qx[k], ax + 18, ax + aw - 18);
                qy[k] = clamp(qy[k], ay + 18, ay + ah - 18);
                for (int i = 0; i < n; i++) {
                    float d = dist(qx[k], qy[k], x[i], y[i]);
                    if (d >= 54 || d < 0.1f) continue;
                    float nx = (qx[k] - x[i]) / d, ny = (qy[k] - y[i]) / d;
                    qx[k] = x[i] + nx * 54;
                    qy[k] = y[i] + ny * 54;
                    float rel = (qvx[k] - vx[i]) * nx + (qvy[k] - vy[i]) * ny;
                    if (rel < 0) {
                        qvx[k] -= nx * rel * 1.75f;
                        qvy[k] -= ny * rel * 1.75f;
                        last[k] = i;
                        if (rel < -150) snd(Sfx.POP);
                    }
                }
            }
            float v = dist(0, 0, qvx[k], qvy[k]);
            // With three players one quarter has no mallet, so a resting puck gets a push.
            slow[k] = v < 70 ? slow[k] + dt : 0;
            if (slow[k] > 1.4f) {
                float a = ang(cx - qx[k], cy - qy[k]) + rr(-0.7f, 0.7f);
                qvx[k] = cos(a) * 260;
                qvy[k] = sin(a) * 260;
                slow[k] = 0;
            }
            if (v > 1050) {
                qvx[k] *= 1050 / v;
                qvy[k] *= 1050 / v;
            }
            for (int i = 0; i < n; i++) if (dist(qx[k], qy[k], gxx(i), gyy(i)) < goal) {
                snd(Sfx.WIN);
                flash[i] = 0.7f;
                fx.burst(qx[k], qy[k], COL[i], 24, 480);
                fx.shake = 12;
                if (score[i] > 0) gain(i, -1, spawnX(i, 0.72f), spawnY(i, 0.6f));
                if (last[k] >= 0 && last[k] != i) gain(last[k], 1, x[last[k]], y[last[k]] - 40);
                serve(k);
                break;
            }
        }
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF274B8F);
        obox(c, ax, ay, ax + aw, ay + ah, 10, 0xFFEAF6FF);
        line(c, cx, ay + 8, cx, ay + ah - 8, 8, 0xFFFFB3B8);
        if (n > 2) line(c, ax + 8, cy, ax + aw - 8, cy, 8, 0xFFFFB3B8);
        ring(c, cx, cy, 92, 8, 0xFFA9D2F7);
        c.save();
        c.clipRect(ax, ay, ax + aw, ay + ah);
        for (int i = 0; i < n; i++) {
            circ(c, gxx(i), gyy(i), goal + 10, INK);
            circ(c, gxx(i), gyy(i), goal, flash[i] > 0 ? WHITE : COL[i]);
            circ(c, gxx(i), gyy(i), goal - 22, DARK[i]);
        }
        c.restore();
        for (int k = 0; k < pucks; k++) {
            float r = wait[k] > 0 ? 20 * (1 - wait[k] / 0.8f) : 20;
            shadow(c, qx[k] + 3, qy[k] + 9, r + 2);
            dot(c, qx[k], qy[k], r, last[k] < 0 ? 0xFF4A3A63 : COL[last[k]]);
            circ(c, qx[k], qy[k], r * 0.45f, 0x55FFFFFF);
        }
        for (int i = 0; i < n; i++) {
            shadow(c, x[i] + 3, y[i] + 20, 38);
            dot(c, x[i], y[i], 34, DARK[i]);
            critter(c, i, x[i], y[i] - 5, 24, clamp((qx[0] - x[i]) / 90, -1, 1), clamp((qy[0] - y[i]) / 90, -1, 1), flash[i] > 0 ? DIZZY : CALM);
        }
    }
}
