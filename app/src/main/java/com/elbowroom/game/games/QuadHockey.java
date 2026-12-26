package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Air hockey with a goal in every corner. Your finger is the mallet. The golden puck counts three times. */
public class QuadHockey extends MiniGame {
    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4], flash = new float[4];
    static final int M = 3;
    final float[] qx = new float[M], qy = new float[M], qvx = new float[M], qvy = new float[M], wait = new float[M];
    final int[] last = {-1, -1, -1};
    int pucks = 1;
    final float[] slow = new float[M];
    float goal = 124;
    final float[][] trail = new float[M][12];

    boolean gold(int k) {
        return k == 1;
    }

    protected boolean goodPlace(float[] p) {
        return dist(p[0], p[1], cx, cy) > 110;
    }

    protected void init() {
        theme = Scene.STAGE;
        goods = new int[]{BIG, FREEZE, FAST};
        limit = 56;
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
        goods(dt, x, y, 34);
        for (int k = 0; k < pucks; k++) {
            System.arraycopy(trail[k], 0, trail[k], 2, 10);
            trail[k][0] = qx[k];
            trail[k][1] = qy[k];
        }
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
            float d = dist(gx, gy, x[i], y[i]), m = 1500 * pace(i) * dt, k = d > m ? m / d : 1;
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
                    float d = dist(qx[k], qy[k], x[i], y[i]), reach = 20 + 34 * girth(i);
                    if (d >= reach || d < 0.1f) continue;
                    float nx = (qx[k] - x[i]) / d, ny = (qy[k] - y[i]) / d;
                    qx[k] = x[i] + nx * reach;
                    qy[k] = y[i] + ny * reach;
                    float rel = (qvx[k] - vx[i]) * nx + (qvy[k] - vy[i]) * ny;
                    if (rel < 0) {
                        qvx[k] -= nx * rel * 1.75f;
                        qvy[k] -= ny * rel * 1.75f;
                        last[k] = i;
                        if (rel < -150) snd(Sfx.CHOP);
                        if (rel < -700) {
                            fx.wave(qx[k], qy[k], 70, WHITE);
                            fx.punch = Math.max(fx.punch, 0.3f);
                        }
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
                snd(Sfx.WHISTLE);
                fx.punch = 1;
                fx.say(gxx(i) + (gxx(i) < cx ? 150 : -150), gyy(i) + (gyy(i) < cy ? 110 : -110), "GOAL!", 46, gold(k) ? GOLD : WHITE);
                int worth = gold(k) ? 3 : 1;
                flash[i] = 0.7f;
                fx.burst(qx[k], qy[k], COL[i], 24, 480);
                fx.shake = 12;
                if (score[i] > 0) gain(i, -Math.min(worth, score[i]), spawnX(i, 0.72f), spawnY(i, 0.6f));
                if (last[k] >= 0 && last[k] != i) gain(last[k], worth, x[last[k]], y[last[k]] - 40);
                serve(k);
                break;
            }
        }
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        slab(c, ax - 14, ay - 12, ax + aw + 14, ay + ah - 2, 30, 16, 0xFF4F5FC0);
        gbox(c, ax - 2, ay - 2, ax + aw + 2, ay + ah - 12, 18, 0xFFF4FBFF, 0xFFCBE6FA);
        c.save();
        c.clipRect(ax, ay, ax + aw, ay + ah - 14);
        for (int k = 0; k < 14; k++) line(c, ax + k * 130 - 300, ay + ah, ax + k * 130 + 60, ay, k % 3 == 0 ? 26 : 8, 0x30FFFFFF);
        Scene.skin(c, Scene.ICE, ax, ay, ax + aw, ay + ah, 0);
        line(c, cx, ay + 8, cx, ay + ah - 16, 8, 0xFFFF9AA4);
        if (n > 2) line(c, ax + 8, cy, ax + aw - 8, cy, 8, 0xFFFF9AA4);
        ring(c, cx, cy, 92, 8, 0xFF7DBDF2);
        circ(c, cx, cy, 14, 0xFF7DBDF2);
        for (int i = 0; i < n; i++) {
            glow(c, gxx(i), gyy(i), goal * 1.7f, alpha(COL[i], 0.5f));
            circ(c, gxx(i), gyy(i), goal + 10, edge(COL[i]));
            circ(c, gxx(i), gyy(i), goal + 4, COL[i]);
            ring(c, gxx(i), gyy(i), goal - 4, 5, light(COL[i], 0.5f));
            gcirc(c, gxx(i), gyy(i), goal - 16, shade(COL[i], 0.75f), shade(COL[i], 0.5f));
        }
        c.restore();
        for (int k = 0; k < 9; k++) for (int j = 0; j < 5; j++) circ(c, ax + aw * (k + 0.5f) / 9, ay + ah * (j + 0.5f) / 5, 2, 0x55507FB0);
    }

    public void draw(Canvas c) {
        c.save();
        c.clipRect(ax, ay, ax + aw, ay + ah - 14);
        for (int i = 0; i < n; i++) if (flash[i] > 0) circ(c, gxx(i), gyy(i), goal + 10, alpha(WHITE, Math.min(1, flash[i] * 2)));
        c.restore();
        drawGoods(c);
        for (int k = 0; k < pucks; k++) {
            float r = wait[k] > 0 ? 20 * (1 - wait[k] / 0.8f) : 20;
            int col = gold(k) ? GOLD : last[k] < 0 ? 0xFF4A3A63 : COL[last[k]];
            if (wait[k] <= 0) for (int q = 10; q >= 2; q -= 2) circ(c, trail[k][q], trail[k][q + 1], 18 - q * 1.3f, alpha(col, 0.3f - q * 0.024f));
            if (gold(k)) glow(c, qx[k], qy[k], 52, 0xAAFFE27A);
            shadow(c, qx[k] + 3, qy[k] + 11, r + 3);
            circ(c, qx[k], qy[k] + 6, r + 3, edge(col));
            circ(c, qx[k], qy[k], r + 3, edge(col));
            circ(c, qx[k], qy[k] + 4, r, shade(col, 0.35f));
            circ(c, qx[k], qy[k], r, col);
            ring(c, qx[k], qy[k], r * 0.55f, 4, light(col, 0.4f));
            if (gold(k)) star(c, qx[k], qy[k], 9, time * 2, WHITE);
            else if (last[k] >= 0) ring(c, qx[k], qy[k], r + 5, 3, alpha(COL[last[k]], 0.5f));
        }
        for (int i = 0; i < n; i++) {
            float g = girth(i);
            shadow(c, x[i] + 3, y[i] + 22 * g, 40 * g);
            circ(c, x[i], y[i] + 8, 37 * g, edge(COL[i]));
            circ(c, x[i], y[i], 37 * g, edge(COL[i]));
            circ(c, x[i], y[i] + 6, 33.5f * g, DARK[i]);
            gcirc(c, x[i], y[i], 33.5f * g, light(COL[i], 0.3f), DARK[i]);
            ring(c, x[i], y[i], 28 * g, 3, 0x66FFFFFF);
            critter(c, i, x[i], y[i] - 8, 23 * g, clamp((qx[0] - x[i]) / 90, -1, 1), clamp((qy[0] - y[i]) / 90, -1, 1), flash[i] > 0 ? DIZZY : CALM, 1, 1, clamp(vx[i] * 0.02f, -14, 14));
            aura(c, i, x[i], y[i], 32 * g);
        }
    }
}
