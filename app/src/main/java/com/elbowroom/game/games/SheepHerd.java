package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** You are a sheepdog. Sheep run from you, so push from the far side. Lift your thumb to bark. */
public class SheepHerd extends MiniGame {
    static final int M = 12;
    /** Half the size of a pen. */
    static final float PX = 118, PY = 98;
    final float[] sxx = new float[M], syy = new float[M], svx = new float[M], svy = new float[M], in = new float[M], graze = new float[M];
    final boolean[] ram = new boolean[M];
    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4];

    protected void init() {
        theme = Scene.MEADOW;
        ground = Scene.GRASS;
        rushes = true;
        limit = 50;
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

    final float[] bark = new float[4], cool = new float[4];

    /** A bark: every sheep in earshot bolts. */
    protected void release(int i) {
        if (cool[i] > 0) return;
        cool[i] = 2.2f;
        bark[i] = 0.3f;
        fx.wave(x[i], y[i], 210, LIGHT[i]);
        fx.say(x[i], y[i] - 44, "WOOF!", 28, LIGHT[i]);
        snd(Sfx.BARK);
    }

    protected void bot(int i, float dt) {
        if (!held[i]) btn(i, true);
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
        if (cool[i] <= 0 && l < 330 && dist(gx, gy, x[i], y[i]) < 34 && chance(sk[i] * 0.5f)) {
            btn(i, false);
            btn(i, true);
        }
        float a = ang(gx - x[i], gy - y[i]) + err(i, 0.3f), m = Math.min(1, dist(gx, gy, x[i], y[i]) / 26);
        stick(i, cos(a) * m, sin(a) * m);
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) {
            bark[i] -= dt;
            cool[i] -= dt;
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
                if (bark[i] > 0 && d < 210 && d > 1) {
                    fxx += (sxx[k] - x[i]) / d * 2600;
                    fyy += (syy[k] - y[i]) / d * 2600;
                }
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
                snd(Sfx.BAA);
                spawn(k);
                break;
            }
        }
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        for (int i = 0; i < n; i++) {
            float l = clamp(pxx(i) - PX, ax + 6, W), r = clamp(pxx(i) + PX, 0, ax + aw - 6), u = clamp(pyy(i) - PY, ay + 6, H), b = clamp(pyy(i) + PY, 0, ay + ah - 12);
            gbox(c, l, u, r, b, 14, alpha(light(COL[i], 0.2f), 0.85f), alpha(COL[i], 0.75f));
            for (int k = 0; k < 40; k++) line(c, l + 12 + k * 37 % (r - l - 24), u + 12 + k * 53 % (b - u - 24), l + 26 + k * 37 % (r - l - 24), u + 8 + k * 53 % (b - u - 24), 3, 0x55FFE27A);
            for (int s = 0; s < 2; s++) {
                float y = s == 0 ? u + 4 : b - 4;
                box(c, l, y - 11, r, y - 5, 2, 0xFF8A5B3A);
                box(c, l, y - 12, r, y - 7, 2, 0xFFE8C08A);
                for (float q = l + 8; q <= r - 4; q += 28) {
                    box(c, q - 5, y - 21, q + 5, y + 5, 3, 0xFF8A5B3A);
                    box(c, q - 4, y - 22, q + 3, y + 2, 3, 0xFFF1CF9C);
                }
            }
        }
    }

    public void draw(Canvas c) {
        for (int i = 0; i < n; i++) {
            float l = clamp(pxx(i) - PX, ax, W), r = clamp(pxx(i) + PX, 0, ax + aw), u = clamp(pyy(i) - PY, ay, H), b = clamp(pyy(i) + PY, 0, ay + ah);
            otext(c, scoreText(i), (l + r) / 2, (u + b) / 2, 54, rush ? GOLD : WHITE);
        }
        for (int k = 0; k < M; k++) {
            float r = 22 * in[k], a = ang(svx[k], svy[k]), sp = dist(0, 0, svx[k], svy[k]), hop = Math.min(1, sp / 90) * Math.abs(sin(time * 14 + k)) * 7;
            float hx = sxx[k] + cos(a) * r * 0.95f, hy = syy[k] + sin(a) * r * 0.55f - 5 - hop, y0 = syy[k] - hop;
            int wool = ram[k] ? 0xFF7A68A0 : 0xFFFFFFFF;
            shadow(c, sxx[k], syy[k] + r, r * 1.2f);
            for (int s = -1; s <= 1; s += 2) for (int q = -1; q <= 1; q += 2) line(c, sxx[k] + s * r * 0.45f + q * 3, y0 + r * 0.5f, sxx[k] + s * r * 0.45f + q * 4 + hop * s * 0.6f, syy[k] + r * 0.98f, 5, 0xFF3F3350);
            for (int q = 0; q < 7; q++) circ(c, sxx[k] + cos(q * 0.9f) * r * 0.6f, y0 + sin(q * 0.9f) * r * 0.46f, r * 0.55f + 3, edge(wool));
            for (int q = 0; q < 7; q++) circ(c, sxx[k] + cos(q * 0.9f) * r * 0.6f, y0 + sin(q * 0.9f) * r * 0.46f, r * 0.55f, shade(wool, 0.13f));
            for (int q = 0; q < 7; q++) circ(c, sxx[k] + cos(q * 0.9f) * r * 0.55f - 2, y0 + sin(q * 0.9f) * r * 0.4f - 4, r * 0.43f, wool);
            dot(c, hx, hy, r * 0.42f, ram[k] ? GOLD : 0xFF5A4A66);
            for (int s = -1; s <= 1; s += 2) {
                oval(c, hx + s * r * 0.42f, hy - 2, r * 0.2f, r * 0.12f, ram[k] ? 0xFFB98A2A : 0xFF3F3350);
                circ(c, hx + s * 3.6f, hy - 2, 3, WHITE);
                circ(c, hx + s * 3.6f + cos(a), hy - 2 + sin(a), 1.5f, INK);
            }
            if (ram[k]) for (int s = -1; s <= 1; s += 2) arc(c, hx + s * r * 0.4f, hy - r * 0.34f, r * 0.24f, s > 0 ? 160 : -90, 250, 5, CREAM);
        }
        for (int i = 0; i < n; i++) {
            ring(c, x[i], y[i] + 6, 62 + sin(time * 5) * 3, 3, cool[i] <= 0 ? alpha(LIGHT[i], 0.7f) : 0x33FFFFFF);
            boolean run = Math.abs(vx[i]) + Math.abs(vy[i]) > 60;
            float hop = run ? Math.abs(sin(t * 15 + i)) * 8 : 0, q = bark[i] > 0 ? 0.16f : 0;
            shadow(c, x[i], y[i] + 26, 29);
            for (int s = -1; s <= 1; s += 2) {
                line(c, x[i] + s * 23, y[i] - 17 - hop, x[i] + s * (31 + hop * 0.6f), y[i] + 7 - hop * 1.6f, 21, edge(COL[i]));
                line(c, x[i] + s * 23, y[i] - 17 - hop, x[i] + s * (31 + hop * 0.6f), y[i] + 7 - hop * 1.6f, 15, DARK[i]);
            }
            critter(c, i, x[i], y[i] - hop, 28, sx[i], sy[i], bark[i] > 0 ? HAPPY : CALM, 1 + q, 1 + q, clamp(vx[i] * 0.05f, -12, 12));
        }
    }
}
