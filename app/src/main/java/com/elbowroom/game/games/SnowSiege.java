package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Drag to run, lift your finger to throw the way you were heading. */
public class SnowSiege extends MiniGame {
    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4], fxx = new float[4], fyy = new float[4], cool = new float[4], safe = new float[4];
    static final int M = 24;
    final float[] bx = new float[M], by = new float[M], bvx = new float[M], bvy = new float[M], bl = new float[M];
    final int[] bo = new int[M];
    /** Size of each ball, 1 to 2.4. Running rolls the ball in your hands bigger. */
    final float[] bz = new float[M], roll = {1, 1, 1, 1};
    final float[][] fort = new float[6][];

    protected void init() {
        theme = Scene.SNOW;
        ground = Scene.SNOWY;
        goods = new int[]{FAST, SHIELD, BIG, HEART};
        hearts(4);
        limit = 62;
        for (int k = 0; k < 6; k++) {
            float a = k * 1.0472f + 0.5f;
            fort[k] = new float[]{cx + cos(a) * aw * 0.24f, cy + sin(a) * ah * 0.27f, 34, 4};
        }
        for (int i = 0; i < n; i++) {
            x[i] = spawnX(i, 0.8f);
            y[i] = spawnY(i, 0.75f);
            fxx[i] = x[i] < cx ? 1 : -1;
        }
    }

    protected void release(int i) {
        if (cool[i] > 0) return;
        float l = dist(0, 0, sx[i], sy[i]);
        if (l > 0.2f) {
            fxx[i] = sx[i] / l;
            fyy[i] = sy[i] / l;
        }
        for (int k = 0; k < M; k++) if (bl[k] <= 0) {
            bx[k] = x[i] + fxx[i] * 34;
            by[k] = y[i] + fyy[i] * 34;
            bvx[k] = fxx[i] * 640;
            bvy[k] = fyy[i] * 640;
            bz[k] = roll[i] * (big[i] > 0 ? 1.35f : 1);
            bl[k] = 1.1f + bz[k] * 0.2f;
            bvx[k] *= 1.12f - bz[k] * 0.14f;
            bvy[k] *= 1.12f - bz[k] * 0.14f;
            roll[i] = 1;
            bo[k] = i;
            break;
        }
        cool[i] = 0.65f;
        snd(Sfx.WHOOSH);
    }

    protected void bot(int i, float dt) {
        bt[i] -= dt;
        if (bt[i] > 0) return;
        bt[i] = 0.08f + (1 - sk[i]) * 0.2f;
        for (int k = 0; k < M; k++) if (bl[k] > 0 && bo[k] != i && chance(sk[i])) {
            float rx = x[i] - bx[k], ry = y[i] - by[k], al = (rx * bvx[k] + ry * bvy[k]) / 640, sd = (rx * bvy[k] - ry * bvx[k]) / 640;
            if (al > 0 && al < 260 && Math.abs(sd) < 46) {
                float s = sd > 0 ? 1 : -1;
                btn(i, true);
                stick(i, bvy[k] / 640 * s, -bvx[k] / 640 * s);
                return;
            }
        }
        int b = -1;
        float bd = 1e9f;
        for (int j = 0; j < n; j++) if (j != i && !out[j]) {
            float d = dist(x[i], y[i], x[j], y[j]);
            if (d < bd) { bd = d; b = j; }
        }
        if (b < 0) return;
        float a = ang(x[b] + vx[b] * bd / 700 - x[i], y[b] + vy[b] * bd / 700 - y[i]) + err(i, 0.36f);
        btn(i, true);
        if (bd < 430 && cool[i] <= 0) {
            stick(i, cos(a), sin(a));
            btn(i, false);
        } else {
            float w = bd < 210 ? 2.4f : bd < 380 ? 1.4f : 0.3f;
            a += (i + (int) (t / 2.5f)) % 2 == 0 ? w : -w;
            stick(i, cos(a), sin(a));
        }
    }

    protected boolean goodPlace(float[] p) {
        for (float[] f : fort) if (dist(p[0], p[1], f[0], f[1]) < f[2] + 40) return false;
        return true;
    }

    protected void update(float dt) {
        goods(dt, x, y, 26);
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            cool[i] -= dt;
            safe[i] -= dt;
            float k = Math.min(1, dt * 8);
            float sp = 238 * pace(i) * (1.05f - (roll[i] - 1) * 0.16f);
            vx[i] += (sx[i] * sp - vx[i]) * k;
            vy[i] += (sy[i] * sp - vy[i]) * k;
            if (cool[i] <= 0 && held[i]) roll[i] = Math.min(2.4f, roll[i] + dt * 0.62f * dist(0, 0, sx[i], sy[i]));
            if (Math.abs(sx[i]) + Math.abs(sy[i]) > 0.3f) {
                float l = dist(0, 0, sx[i], sy[i]);
                fxx[i] = sx[i] / l;
                fyy[i] = sy[i] / l;
            }
            x[i] = clamp(x[i] + vx[i] * dt, ax + 28, ax + aw - 28);
            y[i] = clamp(y[i] + vy[i] * dt, ay + 28, ay + ah - 28);
            for (float[] f : fort) {
                if (f[3] <= 0) continue;
                float d = dist(x[i], y[i], f[0], f[1]), r = f[2] + 23;
                if (d < r && d > 0) {
                    x[i] = f[0] + (x[i] - f[0]) / d * r;
                    y[i] = f[1] + (y[i] - f[1]) / d * r;
                }
            }
        }
        for (int k = 0; k < M; k++) {
            if (bl[k] <= 0) continue;
            bl[k] -= dt;
            bx[k] += bvx[k] * dt;
            by[k] += bvy[k] * dt;
            if (bx[k] < ax || bx[k] > ax + aw || by[k] < ay || by[k] > ay + ah) bl[k] = 0;
            for (float[] f : fort) if (f[3] > 0 && dist(bx[k], by[k], f[0], f[1]) < f[2] + 9 * bz[k]) {
                f[3] -= bz[k] > 1.8f ? 3 : 1;
                f[2] = 20 + f[3] * 3.5f;
                bl[k] = 0;
                fx.burst(bx[k], by[k], WHITE, 8, 220);
                snd(Sfx.TAP);
                break;
            }
            for (int i = 0; i < n && bl[k] > 0; i++) if (!out[i] && i != bo[k] && safe[i] <= 0 && dist(bx[k], by[k], x[i], y[i]) < 27 + 9 * bz[k]) {
                bl[k] = 0;
                safe[i] = 1.4f;
                vx[i] += bvx[k] * 0.8f * bz[k];
                vy[i] += bvy[k] * 0.8f * bz[k];
                fx.burst(x[i], y[i], WHITE, 10 + (int) (bz[k] * 6), 260 + bz[k] * 80);
                if (bz[k] > 1.8f && lives[i] > 1 && shield[i] <= 0) {
                    // A really big one takes two hearts.
                    lives[i]--;
                    fx.say(x[i], y[i] - 60, "BIG ONE!", 30, WHITE);
                }
                hurt(i, x[i], y[i]);
            }
            if (bl[k] <= 0) for (int z = 0; z < 4; z++) fx.puff(bx[k] + rr(-9, 9), by[k] + rr(-9, 9), WHITE);
        }
    }

    public void draw(Canvas c) {
        for (float[] f : fort) {
            if (f[3] <= 0) {
                oval(c, f[0], f[1] + 4, 30, 15, 0xFFC4DCF2);
                oval(c, f[0], f[1], 28, 12, WHITE);
                continue;
            }
            float s = f[2];
            shadow(c, f[0], f[1] + s * 0.9f, s * 1.25f);
            circ(c, f[0], f[1], s + 3.5f, 0xFF6F93BC);
            gcirc(c, f[0], f[1], s, WHITE, 0xFFC2DAF2);
            circ(c, f[0], f[1] - s * 0.7f, s * 0.62f + 3.5f, 0xFF6F93BC);
            gcirc(c, f[0], f[1] - s * 0.7f, s * 0.62f, WHITE, 0xFFCFE3F6);
            for (int q = -1; q <= 1; q += 2) circ(c, f[0] + q * s * 0.2f, f[1] - s * 0.8f, 3, INK);
            poly(c, 0xFFFF9440, f[0] - 2, f[1] - s * 0.72f, f[0] - 2, f[1] - s * 0.58f, f[0] + s * 0.42f, f[1] - s * 0.6f);
            for (int q = 0; q < 2; q++) circ(c, f[0], f[1] - s * 0.1f + q * s * 0.36f, 3, INK);
        }
        drawGoods(c);
        for (int k = 0; k < M; k++) if (bl[k] > 0) {
            float r = 9.5f * bz[k];
            shadow(c, bx[k], by[k] + r + 9, r * 1.1f);
            line(c, bx[k], by[k], bx[k] - bvx[k] * 0.06f, by[k] - bvy[k] * 0.06f, r * 1.1f, 0x66FFFFFF);
            circ(c, bx[k], by[k], r + 3, 0xFF6F93BC);
            circ(c, bx[k], by[k], r, mix(WHITE, COL[bo[k]], 0.25f));
            lit(c, bx[k], by[k], r, r);
        }
        for (int i = 0; i < n; i++) {
            if (out[i]) {
                circ(c, x[i], y[i] + 8, 29, 0xFF6F93BC);
                gcirc(c, x[i], y[i] + 8, 26, WHITE, 0xFFC2DAF2);
                critter(c, i, x[i], y[i] - 18, 19, 0, 0, DIZZY);
                continue;
            }
            if (safe[i] > 0 && (int) (safe[i] * 14) % 2 == 0) continue;
            float g = girth(i), hop = held[i] ? Math.abs(sin(t * 14 + i)) * 7 : 0, r = 9.5f * roll[i] * g;
            shadow(c, x[i], y[i] + 28 * g, 30 * g);
            arrow(c, x[i] + fxx[i] * 58 * g, y[i] + fyy[i] * 58 * g, 14, ang(fxx[i], fyy[i]), INK);
            arrow(c, x[i] + fxx[i] * 58 * g, y[i] + fyy[i] * 58 * g, 9, ang(fxx[i], fyy[i]), cool[i] <= 0 ? COL[i] : 0xFF9AA8BC);
            critter(c, i, x[i], y[i] - hop, 29 * g, fxx[i], fyy[i], safe[i] > 0 ? DIZZY : roll[i] > 2 ? ANGRY : CALM, 1, 1, clamp(vx[i] * 0.05f, -12, 12));
            if (cool[i] <= 0) {
                float hx = x[i] + fxx[i] * 24 - fyy[i] * 26, hy = y[i] + fyy[i] * 24 + fxx[i] * 26 - hop;
                if (roll[i] > 1.8f) glow(c, hx, hy, r * 2.4f, 0xCCFFFFFF);
                circ(c, hx, hy, r + 3, 0xFF6F93BC);
                circ(c, hx, hy, r, WHITE);
                lit(c, hx, hy, r, r);
            }
            aura(c, i, x[i], y[i], 28 * g);
            for (int k = 0; k < lives[i]; k++) heart(c, x[i] - (lives[i] - 1) * 8 + k * 16, y[i] + 46 * g, 6, 0xFFFF4F6D);
        }
    }
}
