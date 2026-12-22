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
    final float[][] fort = new float[6][];

    protected void init() {
        hearts(4);
        limit = 60;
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
            bl[k] = 1.1f;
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

    protected void update(float dt) {
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            cool[i] -= dt;
            safe[i] -= dt;
            float k = Math.min(1, dt * 8);
            vx[i] += (sx[i] * 235 - vx[i]) * k;
            vy[i] += (sy[i] * 235 - vy[i]) * k;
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
            for (float[] f : fort) if (f[3] > 0 && dist(bx[k], by[k], f[0], f[1]) < f[2] + 9) {
                f[3]--;
                f[2] = 20 + f[3] * 3.5f;
                bl[k] = 0;
                fx.burst(bx[k], by[k], WHITE, 8, 220);
                snd(Sfx.TAP);
                break;
            }
            for (int i = 0; i < n && bl[k] > 0; i++) if (!out[i] && i != bo[k] && safe[i] <= 0 && dist(bx[k], by[k], x[i], y[i]) < 36) {
                bl[k] = 0;
                safe[i] = 1.4f;
                vx[i] += bvx[k] * 0.9f;
                vy[i] += bvy[k] * 0.9f;
                fx.burst(x[i], y[i], WHITE, 14, 320);
                hurt(i, x[i], y[i]);
            }
            if (bl[k] <= 0) fx.puff(bx[k], by[k], WHITE);
        }
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF7FA8D6);
        obox(c, ax, ay, ax + aw, ay + ah, 26, 0xFFEFF8FF);
        for (int k = 0; k < 20; k++) arc(c, ax + 40 + k * 217 % (aw - 80), ay + 40 + k * 149 % (ah - 70), 20, 200, 130, 5, 0xFFD5E7F7);
        for (float[] f : fort) {
            if (f[3] <= 0) {
                oval(c, f[0], f[1], 22, 12, 0xFFD5E7F7);
                continue;
            }
            shadow(c, f[0], f[1] + f[2], f[2] * 1.1f);
            dot(c, f[0], f[1], f[2], 0xFFFFFFFF);
            circ(c, f[0] + f[2] * 0.25f, f[1] + f[2] * 0.25f, f[2] * 0.6f, 0xFFDDEDF9);
        }
        for (int k = 0; k < M; k++) if (bl[k] > 0) {
            shadow(c, bx[k], by[k] + 16, 9);
            dot(c, bx[k], by[k], 9, mix(WHITE, COL[bo[k]], 0.35f));
        }
        for (int i = 0; i < n; i++) {
            if (out[i]) {
                dot(c, x[i], y[i] + 6, 24, WHITE);
                critter(c, i, x[i], y[i] - 16, 17, 0, 0, DIZZY);
                continue;
            }
            shadow(c, x[i], y[i] + 27, 28);
            if (safe[i] > 0 && (int) (safe[i] * 14) % 2 == 0) continue;
            arrow(c, x[i] + fxx[i] * 48, y[i] + fyy[i] * 48, 12, ang(fxx[i], fyy[i]), cool[i] <= 0 ? COL[i] : 0x55201030);
            critter(c, i, x[i], y[i], 28, fxx[i], fyy[i], safe[i] > 0 ? DIZZY : CALM);
            if (cool[i] <= 0) dot(c, x[i] + fxx[i] * 22 - fyy[i] * 22, y[i] + fyy[i] * 22 + fxx[i] * 22, 8, WHITE);
            for (int k = 0; k < lives[i]; k++) circ(c, x[i] - 18 + k * 12, y[i] + 41, 4.5f, COL[i]);
        }
    }
}
