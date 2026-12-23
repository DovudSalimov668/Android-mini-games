package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Somebody stinks. Touch a friend to share it before the cloud goes off. */
public class StinkTag extends MiniGame {
    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4], safe = new float[4];
    int it = -1;
    float fuse, rest = 1.4f;
    final float[][] bush = new float[5][];

    protected void init() {
        theme = Scene.MEADOW;
        ground = Scene.GRASS;
        goods = new int[]{FAST, SHIELD, FREEZE};
        elim = true;
        limit = 60;
        for (int k = 0; k < 5; k++) bush[k] = new float[]{cx + (k == 0 ? 0 : (k % 2 == 0 ? 1 : -1) * aw * 0.24f), cy + (k == 0 ? 0 : (k < 3 ? -1 : 1) * ah * 0.24f), 40};
        for (int i = 0; i < n; i++) {
            x[i] = spawnX(i, 0.7f);
            y[i] = spawnY(i, 0.7f);
        }
    }

    protected void bot(int i, float dt) {
        bt[i] -= dt;
        if (bt[i] > 0) return;
        bt[i] = 0.06f + (1 - sk[i]) * 0.2f;
        float gx, gy;
        if (it == i) {
            int b = -1;
            float bd = 1e9f;
            for (int j = 0; j < n; j++) if (j != i && !out[j]) {
                float d = dist(x[i], y[i], x[j], y[j]) + (safe[j] > 0 ? 300 : 0);
                if (d < bd) { bd = d; b = j; }
            }
            if (b < 0) return;
            gx = x[b] + vx[b] * 0.25f - x[i];
            gy = y[b] + vy[b] * 0.25f - y[i];
        } else {
            gx = gy = 0;
            if (it >= 0) {
                float d = Math.max(30, dist(x[i], y[i], x[it], y[it])), k = 26000 / (d * d);
                gx += (x[i] - x[it]) / d * k;
                gy += (y[i] - y[it]) / d * k;
            }
            gx += (cx - x[i]) / aw * 1.1f + cos(t * 0.7f + i * 2) * 0.25f;
            gy += (cy - y[i]) / ah * 1.1f + sin(t * 0.7f + i * 2) * 0.25f;
        }
        float[] g = it == i ? null : nearGood(x[i], y[i], 190);
        if (g != null && (it < 0 || dist(x[i], y[i], x[it], y[it]) > 230)) {
            gx = (g[0] - x[i]) / 60;
            gy = (g[1] - y[i]) / 60;
        }
        float a = ang(gx, gy) + err(i, 0.4f), l = Math.min(1, (Math.abs(gx) + Math.abs(gy)) * 3);
        stick(i, cos(a) * l, sin(a) * l);
    }

    /** The stink hangs in the air and slows down anyone who runs through it. */
    static final int S = 26;
    final float[] cxx = new float[S], cyy = new float[S], cl = new float[S];
    int sn;
    float drip;

    protected boolean goodPlace(float[] p) {
        for (float[] b : bush) if (dist(p[0], p[1], b[0], b[1]) < b[2] + 40) return false;
        return true;
    }

    protected void update(float dt) {
        goods(dt, x, y, 26);
        for (int k = 0; k < S; k++) cl[k] -= dt;
        drip -= dt;
        if (it >= 0 && rest <= 0 && drip < 0) {
            drip = 0.16f;
            sn = (sn + 1) % S;
            cxx[sn] = x[it];
            cyy[sn] = y[it];
            cl[sn] = 2.6f;
        }
        if (rest > 0) {
            rest -= dt;
            if (rest <= 0) {
                do it = ri(n); while (out[it]);
                fuse = 9;
                snd(Sfx.BELL);
                fx.say(x[it], y[it] - 50, "STINKY!", 30, 0xFFC8F25A);
            }
        }
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            safe[i] -= dt;
            boolean smelly = false;
            for (int q = 0; q < S && it != i; q++) smelly |= cl[q] > 0 && dist(x[i], y[i], cxx[q], cyy[q]) < 42;
            float sp = (it == i ? 292 : smelly ? 186 : 252) * pace(i);
            float k = Math.min(1, dt * 9);
            vx[i] += (sx[i] * sp - vx[i]) * k;
            vy[i] += (sy[i] * sp - vy[i]) * k;
            x[i] = clamp(x[i] + vx[i] * dt, ax + 28, ax + aw - 28);
            y[i] = clamp(y[i] + vy[i] * dt, ay + 28, ay + ah - 28);
            for (float[] b : bush) {
                float d = dist(x[i], y[i], b[0], b[1]), r = b[2] + 24;
                if (d < r && d > 0) {
                    x[i] = b[0] + (x[i] - b[0]) / d * r;
                    y[i] = b[1] + (y[i] - b[1]) / d * r;
                }
            }
        }
        if (it < 0 || rest > 0) return;
        if (chance(0.5f)) fx.puff(x[it] + rr(-20, 20), y[it] - 10, 0xAAB7E04A);
        for (int j = 0; j < n; j++) if (j != it && !out[j] && safe[j] <= 0 && dist(x[j], y[j], x[it], y[it]) < 58) {
            if (shield[j] > 0) {
                shield[j] = 0;
                safe[j] = 1.2f;
                fx.wave(x[j], y[j], 90, 0xFF7FE8FF);
                snd(Sfx.METAL);
                break;
            }
            safe[it] = 1.1f;
            fx.punch = Math.max(fx.punch, 0.4f);
            vx[j] *= 0.2f;
            vy[j] *= 0.2f;
            it = j;
            snd(Sfx.SQUEAK);
            fx.burst(x[j], y[j], 0xFFB7E04A, 14, 300);
            break;
        }
        float b = fuse;
        fuse -= dt;
        float step = fuse < 3 ? 0.25f : 1;
        if ((int) (b / step) != (int) (fuse / step)) snd(Sfx.TICK);
        if (fuse <= 0) {
            int v = it;
            it = -1;
            rest = 1.3f;
            snd(Sfx.BOOM);
            snd(Sfx.BURP);
            fx.burst(x[v], y[v], 0xFFB7E04A, 40, 560);
            for (int z = 0; z < 14; z++) fx.smoke(x[v] + rr(-60, 60), y[v] + rr(-50, 50), 54, 0xCC9CCB3A);
            kill(v, x[v], y[v]);
        }
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        for (float[] b : bush) {
            glow(c, b[0], b[1] + 22, b[2] * 2, 0x66103010);
            for (int k = 0; k < 7; k++) circ(c, b[0] + cos(k * 0.9f) * b[2] * 0.55f, b[1] + sin(k * 0.9f) * b[2] * 0.5f, b[2] * 0.56f + 3.5f, 0xFF1F5F3A);
            for (int k = 0; k < 7; k++) circ(c, b[0] + cos(k * 0.9f) * b[2] * 0.55f, b[1] + sin(k * 0.9f) * b[2] * 0.5f, b[2] * 0.56f, 0xFF3FA35C);
            for (int k = 0; k < 7; k++) circ(c, b[0] + cos(k * 0.9f) * b[2] * 0.5f - 6, b[1] + sin(k * 0.9f) * b[2] * 0.45f - 8, b[2] * 0.36f, 0xFF5FC47A);
            for (int k = 0; k < 5; k++) dot(c, b[0] + cos(k * 1.3f) * 24, b[1] + sin(k * 1.3f) * 21 - 4, 5.5f, 0xFFFF5F7E);
        }
    }

    public void draw(Canvas c) {
        for (int k = 0; k < S; k++) if (cl[k] > 0) glow(c, cxx[k], cyy[k] + 6, 44 + (2.6f - cl[k]) * 12, alpha(0xFF9CCB3A, Math.min(0.5f, cl[k] * 0.3f)));
        drawGoods(c);
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            boolean run = Math.abs(vx[i]) + Math.abs(vy[i]) > 60;
            float hop = run ? Math.abs(sin(t * 14 + i)) * 8 : 0;
            if (it == i) {
                glow(c, x[i], y[i], 100, fuse < 3 && (int) (fuse * 8) % 2 == 0 ? 0xCCFF5D3D : 0xBBB7E04A);
                ring(c, x[i], y[i], 50, 9, 0x662B1B3D);
                arc(c, x[i], y[i], 50, -90, 360 * fuse / 9, 9, fuse < 3 ? 0xFFFF5D5D : 0xFFD8F27A);
            }
            shadow(c, x[i], y[i] + 28, 30);
            critter(c, i, x[i], y[i] - hop, 30, sx[i], sy[i], it == i ? ANGRY : safe[i] > 0 ? HAPPY : it >= 0 && dist(x[i], y[i], x[it], y[it]) < 170 ? SCARED : CALM, 1 - hop * 0.008f, 1 + hop * 0.01f, clamp(vx[i] * 0.05f, -13, 13));
            if (it == i) for (int q = 0; q < 3; q++) arc(c, x[i] - 22 + q * 22, y[i] - 52 - 6 * sin(time * 5 + q), 9, 90 + 180 * (q % 2), 180, 4, 0xFFB7E04A);
            aura(c, i, x[i], y[i], 28);
        }
    }
}
