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
        float a = ang(gx, gy) + err(i, 0.4f), l = Math.min(1, (Math.abs(gx) + Math.abs(gy)) * 3);
        stick(i, cos(a) * l, sin(a) * l);
    }

    protected void update(float dt) {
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
            float sp = it == i ? 292 : 252;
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
            safe[it] = 1.1f;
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
            fx.burst(x[v], y[v], 0xFFB7E04A, 40, 560);
            kill(v, x[v], y[v]);
        }
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF3E7C4F);
        obox(c, ax, ay, ax + aw, ay + ah, 24, 0xFF83CC74);
        for (int k = 0; k < 24; k++) {
            float gx = ax + 30 + k * 241 % (aw - 60), gy = ay + 40 + k * 157 % (ah - 60);
            line(c, gx, gy, gx - 5, gy - 13, 4, 0xFF6DB85F);
            line(c, gx, gy, gx + 6, gy - 11, 4, 0xFF6DB85F);
        }
        for (float[] b : bush) {
            dot(c, b[0], b[1], b[2], 0xFF3FA35C);
            circ(c, b[0] - 12, b[1] - 12, 15, 0xFF55BD72);
            for (int q = 0; q < 4; q++) circ(c, b[0] + cos(q * 1.6f) * 24, b[1] + sin(q * 1.6f) * 24, 5, 0xFFFF6B8A);
        }
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            shadow(c, x[i], y[i] + 27, 28);
            float hop = Math.abs(vx[i]) + Math.abs(vy[i]) > 60 ? Math.abs(sin(t * 14 + i)) * 7 : 0;
            if (it == i) {
                for (int q = 0; q < 6; q++) circ(c, x[i] + cos(q + time * 2) * 32, y[i] + sin(q + time * 2) * 26, 17, 0x88B7E04A);
                arc(c, x[i], y[i], 48, -90, 360 * fuse / 9, 7, fuse < 3 ? 0xFFFF5D5D : WHITE);
            }
            critter(c, i, x[i], y[i] - hop, 29, sx[i], sy[i], it == i ? ANGRY : safe[i] > 0 ? HAPPY : it >= 0 && dist(x[i], y[i], x[it], y[it]) < 170 ? SCARED : CALM);
        }
    }
}
