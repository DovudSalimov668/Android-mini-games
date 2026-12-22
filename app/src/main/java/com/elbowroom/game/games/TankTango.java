package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Tanks that only know how to waltz: they spin until you press, then fire and roll. */
public class TankTango extends MiniGame {
    final float[] x = new float[4], y = new float[4], a = new float[4], spin = {1, 1, 1, 1}, cool = new float[4], safe = new float[4], want = new float[4];
    static final int M = 36;
    final float[] bx = new float[M], by = new float[M], bvx = new float[M], bvy = new float[M], bl = new float[M];
    final int[] bo = new int[M], bb = new int[M];
    final float[][] wall = new float[5][];

    protected void init() {
        hearts(3);
        limit = 62;
        float u = aw * 0.09f, v = ah * 0.17f;
        wall[0] = new float[]{cx - 34, cy - 34, cx + 34, cy + 34};
        wall[1] = new float[]{cx - u * 2.6f, cy - v * 1.7f, cx - u * 2.6f + 40, cy - v * 0.2f};
        wall[2] = new float[]{cx + u * 2.6f - 40, cy + v * 0.2f, cx + u * 2.6f, cy + v * 1.7f};
        wall[3] = new float[]{cx + u * 0.9f, cy - v * 1.7f - 40, cx + u * 2.4f, cy - v * 1.7f};
        wall[4] = new float[]{cx - u * 2.4f, cy + v * 1.7f, cx - u * 0.9f, cy + v * 1.7f + 40};
        for (int i = 0; i < n; i++) home(i);
    }

    void home(int i) {
        x[i] = spawnX(i, 0.82f);
        y[i] = spawnY(i, 0.78f);
        a[i] = ang(cx - x[i], cy - y[i]);
        safe[i] = 1.6f;
    }

    protected void press(int i) {
        if (cool[i] > 0) return;
        cool[i] = 0.55f;
        for (int k = 0; k < M; k++) if (bl[k] <= 0) {
            bx[k] = x[i] + cos(a[i]) * 36;
            by[k] = y[i] + sin(a[i]) * 36;
            bvx[k] = cos(a[i]) * 460;
            bvy[k] = sin(a[i]) * 460;
            bl[k] = 2.2f;
            bo[k] = i;
            bb[k] = 1;
            break;
        }
        snd(Sfx.POP);
        fx.puff(x[i] + cos(a[i]) * 38, y[i] + sin(a[i]) * 38, WHITE);
    }

    protected void release(int i) {
        spin[i] = -spin[i];
    }

    protected void bot(int i, float dt) {
        if (held[i]) {
            if (heldFor[i] > want[i]) btn(i, false);
            return;
        }
        if (cool[i] > 0) return;
        // Roll out of the way of an incoming shell.
        for (int k = 0; k < M; k++) if (bl[k] > 0 && bo[k] != i) {
            float rx = x[i] - bx[k], ry = y[i] - by[k], v = 460, al = (rx * bvx[k] + ry * bvy[k]) / v, sd = Math.abs(rx * bvy[k] - ry * bvx[k]) / v;
            if (al > 0 && al < 230 && sd < 42 && chance(sk[i] * 0.3f)) {
                btn(i, true);
                want[i] = 0.45f;
                return;
            }
        }
        for (int j = 0; j < n; j++) {
            if (j == i || out[j]) continue;
            float d = dist(x[i], y[i], x[j], y[j]);
            if (Math.abs(adiff(a[i], ang(x[j] - x[i], y[j] - y[i]))) < 22 / d + (1 - sk[i]) * 0.26f && chance(0.04f + sk[i] * 0.3f)) {
                btn(i, true);
                want[i] = d > 220 ? rr(0.1f, 0.7f) : 0.05f;
                return;
            }
        }
        if (every(i, dt, 0.8f, 2.4f)) {
            btn(i, true);
            want[i] = rr(0.2f, 0.7f);
        }
    }

    /** Index of the wall that a circle touches, or -1. */
    int hits(float qx, float qy, float r) {
        for (int k = 0; k < 5; k++) {
            float[] w = wall[k];
            float dx = qx - clamp(qx, w[0], w[2]), dy = qy - clamp(qy, w[1], w[3]);
            if (dx * dx + dy * dy < r * r) return k;
        }
        return -1;
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            cool[i] -= dt;
            safe[i] -= dt;
            if (held[i]) {
                float nx = clamp(x[i] + cos(a[i]) * 165 * dt, ax + 26, ax + aw - 26), ny = clamp(y[i] + sin(a[i]) * 165 * dt, ay + 26, ay + ah - 26);
                if (hits(nx, y[i], 25) < 0) x[i] = nx;
                if (hits(x[i], ny, 25) < 0) y[i] = ny;
            } else a[i] += spin[i] * 2.5f * dt;
        }
        for (int k = 0; k < M; k++) {
            if (bl[k] <= 0) continue;
            bl[k] -= dt;
            float ox = bx[k], oy = by[k];
            bx[k] += bvx[k] * dt;
            by[k] += bvy[k] * dt;
            boolean hx = bx[k] < ax + 6 || bx[k] > ax + aw - 6, hy = by[k] < ay + 6 || by[k] > ay + ah - 6;
            if (!hx && !hy && hits(bx[k], by[k], 7) >= 0) {
                hx = hits(bx[k], oy, 7) >= 0;
                hy = !hx;
            }
            if (hx || hy) {
                if (bb[k]-- <= 0) {
                    bl[k] = 0;
                    fx.puff(ox, oy, 0xFFCCBBAA);
                    continue;
                }
                if (hx) bvx[k] = -bvx[k];
                if (hy) bvy[k] = -bvy[k];
                bx[k] = ox;
                by[k] = oy;
            }
            for (int i = 0; i < n; i++)
                if (!out[i] && safe[i] <= 0 && (bo[k] != i || bb[k] < 1) && dist(bx[k], by[k], x[i], y[i]) < 32) {
                    bl[k] = 0;
                    snd(Sfx.BOOM);
                    fx.burst(x[i], y[i], 0xFFFFB02E, 14, 320);
                    hurt(i, x[i], y[i]);
                    if (!out[i]) home(i);
                    break;
                }
        }
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF7A5C3A);
        obox(c, ax, ay, ax + aw, ay + ah, 16, 0xFFE7C98F);
        for (int k = 0; k < 22; k++) line(c, ax + 40 + k * 229 % (aw - 90), ay + 30 + k * 137 % (ah - 60), ax + 62 + k * 229 % (aw - 90), ay + 30 + k * 137 % (ah - 60), 5, 0xFFDDBB7C);
        for (float[] w : wall) {
            obox(c, w[0], w[1], w[2], w[3], 8, 0xFFB56B4A);
            box(c, w[0] + 6, w[1] + 5, w[2] - 6, w[1] + 13, 4, 0xFFD08A65);
        }
        for (int k = 0; k < M; k++) if (bl[k] > 0) dot(c, bx[k], by[k], 7, COL[bo[k]]);
        for (int i = 0; i < n; i++) {
            if (out[i] || safe[i] > 0 && (int) (safe[i] * 12) % 2 == 0) continue;
            c.save();
            c.rotate(a[i] * 57.2958f, x[i], y[i]);
            obox(c, x[i] - 26, y[i] - 28, x[i] + 26, y[i] - 16, 5, 0xFF5A4B6B);
            obox(c, x[i] - 26, y[i] + 16, x[i] + 26, y[i] + 28, 5, 0xFF5A4B6B);
            obox(c, x[i] - 23, y[i] - 19, x[i] + 23, y[i] + 19, 7, DARK[i]);
            obox(c, x[i] + 10, y[i] - 6, x[i] + 44, y[i] + 6, 4, LIGHT[i]);
            c.restore();
            critter(c, i, x[i], y[i], 17, cos(a[i]), sin(a[i]), held[i] ? ANGRY : CALM);
        }
    }
}
