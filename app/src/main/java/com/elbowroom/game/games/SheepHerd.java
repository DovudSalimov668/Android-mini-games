package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** You are a sheepdog. Sheep run from you, so stand on the far side and push. */
public class SheepHerd extends MiniGame {
    static final int M = 12;
    /** Half the size of a pen. */
    static final float PX = 118, PY = 98;
    final float[] sxx = new float[M], syy = new float[M], svx = new float[M], svy = new float[M], in = new float[M], graze = new float[M];
    final boolean[] ram = new boolean[M];
    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4];

    protected void init() {
        limit = 48;
        for (int i = 0; i < n; i++) {
            x[i] = spawnX(i, 0.5f);
            y[i] = spawnY(i, 0.5f);
        }
        for (int k = 0; k < M; k++) spawn(k);
    }

    void spawn(int k) {
        sxx[k] = cx + rr(-0.17f, 0.17f) * aw;
        syy[k] = cy + rr(-0.25f, 0.25f) * ah;
        svx[k] = svy[k] = 0;
        in[k] = 0.01f;
        ram[k] = chance(0.14f);
    }

    float pxx(int i) { return spawnX(i, 0.9f); }

    float pyy(int i) { return spawnY(i, 0.86f); }

    protected void bot(int i, float dt) {
        bt[i] -= dt;
        if (bt[i] > 0) return;
        bt[i] = 0.07f + (1 - sk[i]) * 0.22f;
        int b = -1;
        float best = 1e9f;
        for (int k = 0; k < M; k++) {
            float mine = dist(sxx[k], syy[k], x[i], y[i]);
            float d = dist(sxx[k], syy[k], pxx(i), pyy(i)) + mine * 0.7f - (ram[k] ? 170 : 0) + rr(0, 40);
            for (int j = 0; j < n; j++) if (j != i && dist(sxx[k], syy[k], x[j], y[j]) < Math.min(mine, 170)) d += 420;
            if (d < best) { best = d; b = k; }
        }
        float dx = sxx[b] - pxx(i), dy = syy[b] - pyy(i), l = Math.max(1, dist(0, 0, dx, dy));
        float gx = sxx[b] + dx / l * 62, gy = syy[b] + dy / l * 62;
        // Walk round the sheep instead of through it.
        float side = (x[i] - pxx(i)) * dx / l + (y[i] - pyy(i)) * dy / l - l;
        if (side < 0 && dist(x[i], y[i], sxx[b], syy[b]) < 120) {
            float s = (x[i] - sxx[b]) * -dy + (y[i] - syy[b]) * dx > 0 ? 1 : -1;
            gx = sxx[b] - dy / l * 105 * s;
            gy = syy[b] + dx / l * 105 * s;
        }
        float a = ang(gx - x[i], gy - y[i]) + err(i, 0.3f), m = Math.min(1, dist(gx, gy, x[i], y[i]) / 26);
        stick(i, cos(a) * m, sin(a) * m);
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) {
            float k = Math.min(1, dt * 8);
            vx[i] += (sx[i] * 272 - vx[i]) * k;
            vy[i] += (sy[i] * 272 - vy[i]) * k;
            x[i] = clamp(x[i] + vx[i] * dt, ax + 24, ax + aw - 24);
            y[i] = clamp(y[i] + vy[i] * dt, ay + 24, ay + ah - 24);
        }
        for (int k = 0; k < M; k++) {
            in[k] = Math.min(1, in[k] + dt * 3);
            float fxx = 0, fyy = 0, scare = ram[k] ? 98 : 132;
            for (int i = 0; i < n; i++) {
                float d = dist(sxx[k], syy[k], x[i], y[i]);
                if (d < scare && d > 1) {
                    float f = (scare - d) / scare * (ram[k] ? 1500 : 1900);
                    fxx += (sxx[k] - x[i]) / d * f;
                    fyy += (syy[k] - y[i]) / d * f;
                }
            }
            for (int j = 0; j < M; j++) if (j != k) {
                float d = dist(sxx[k], syy[k], sxx[j], syy[j]);
                if (d < 40 && d > 0.5f) {
                    fxx += (sxx[k] - sxx[j]) / d * 500;
                    fyy += (syy[k] - syy[j]) / d * 500;
                }
            }
            graze[k] -= dt;
            if (graze[k] < 0) {
                graze[k] = rr(1, 3);
                svx[k] += rr(-60, 60);
                svy[k] += rr(-60, 60);
            }
            // A sheep squeezed against the fence slips out sideways.
            if (sxx[k] < ax + 50 || sxx[k] > ax + aw - 50) {
                fxx += sxx[k] < cx ? 500 : -500;
                fyy *= 1.5f;
            }
            if (syy[k] < ay + 50 || syy[k] > ay + ah - 50) {
                fyy += syy[k] < cy ? 500 : -500;
                fxx *= 1.5f;
            }
            float f = (float) Math.exp(-3.4f * dt);
            svx[k] = (svx[k] + fxx * dt) * f;
            svy[k] = (svy[k] + fyy * dt) * f;
            sxx[k] = clamp(sxx[k] + svx[k] * dt, ax + 18, ax + aw - 18);
            syy[k] = clamp(syy[k] + svy[k] * dt, ay + 18, ay + ah - 18);
            for (int i = 0; i < n; i++) if (Math.abs(sxx[k] - pxx(i)) < PX && Math.abs(syy[k] - pyy(i)) < PY) {
                gain(i, ram[k] ? 3 : 1, pxx(i), pyy(i) - 30);
                fx.burst(sxx[k], syy[k], WHITE, 12, 260);
                spawn(k);
                break;
            }
        }
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF4F8F4C);
        obox(c, ax, ay, ax + aw, ay + ah, 24, 0xFF9BD770);
        for (int k = 0; k < 26; k++) circ(c, ax + 30 + k * 173 % (aw - 60), ay + 30 + k * 127 % (ah - 60), 5, k % 3 == 0 ? 0xFFFFF3B0 : 0xFF88C75E);
        for (int i = 0; i < n; i++) {
            float l = clamp(pxx(i) - PX, ax, W), r = clamp(pxx(i) + PX, 0, ax + aw), u = clamp(pyy(i) - PY, ay, H), b = clamp(pyy(i) + PY, 0, ay + ah);
            box(c, l, u, r, b, 16, alpha(COL[i], 0.55f));
            for (float q = l + 10; q <= r - 6; q += 26) {
                line(c, q, u + 2, q, u + 20, 9, INK);
                line(c, q, u + 2, q, u + 20, 5, WHITE);
                line(c, q, b - 20, q, b - 2, 9, INK);
                line(c, q, b - 20, q, b - 2, 5, WHITE);
            }
            otext(c, scoreText(i), (l + r) / 2, (u + b) / 2, 44, WHITE);
        }
        for (int k = 0; k < M; k++) {
            float r = 20 * in[k], a = ang(svx[k], svy[k]), hx = sxx[k] + cos(a) * r * 0.9f, hy = syy[k] + sin(a) * r * 0.6f - 4;
            shadow(c, sxx[k], syy[k] + r, r);
            for (int q = 0; q < 6; q++) circ(c, sxx[k] + cos(q * 1.05f) * r * 0.62f, syy[k] + sin(q * 1.05f) * r * 0.5f, r * 0.56f + 3, INK);
            for (int q = 0; q < 6; q++) circ(c, sxx[k] + cos(q * 1.05f) * r * 0.62f, syy[k] + sin(q * 1.05f) * r * 0.5f, r * 0.56f, ram[k] ? 0xFF6B5B8A : WHITE);
            dot(c, hx, hy, r * 0.42f, ram[k] ? GOLD : 0xFF4A3A55);
            circ(c, hx - 3, hy - 2, 2.4f, WHITE);
            circ(c, hx + 3, hy - 2, 2.4f, WHITE);
        }
        for (int i = 0; i < n; i++) {
            ring(c, x[i], y[i], 60 + sin(time * 5) * 3, 3, 0x44FFFFFF);
            shadow(c, x[i], y[i] + 25, 26);
            float hop = Math.abs(vx[i]) + Math.abs(vy[i]) > 60 ? Math.abs(sin(t * 15 + i)) * 6 : 0;
            for (int s = -1; s <= 1; s += 2) {
                line(c, x[i] + s * 21, y[i] - 16 - hop, x[i] + s * 28, y[i] + 6 - hop, 17, INK);
                line(c, x[i] + s * 21, y[i] - 16 - hop, x[i] + s * 28, y[i] + 6 - hop, 11, DARK[i]);
            }
            critter(c, i, x[i], y[i] - hop, 26, sx[i], sy[i], CALM);
        }
    }
}
