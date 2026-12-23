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
        theme = Scene.DESERT;
        ground = Scene.SAND;
        goods = new int[]{SPECIAL, SHIELD, FAST, SPECIAL};
        hearts(3);
        limit = 62;
        float u = aw * 0.09f, v = ah * 0.17f;
        wall[0] = new float[]{cx - 34, cy - 34, cx + 34, cy + 34};
        wall[1] = new float[]{cx - u * 2.6f, cy - v * 1.7f, cx - u * 2.6f + 40, cy - v * 0.2f};
        wall[2] = new float[]{cx + u * 2.6f - 40, cy + v * 0.2f, cx + u * 2.6f, cy + v * 1.7f};
        wall[3] = new float[]{cx + u * 0.9f, cy - v * 1.7f - 40, cx + u * 2.4f, cy - v * 1.7f};
        wall[4] = new float[]{cx - u * 2.4f, cy + v * 1.7f, cx - u * 0.9f, cy + v * 1.7f + 40};
        for (int k = 0; k < C; k++) {
            kx[k] = cx + (k % 2 == 0 ? -1 : 1) * u * (k < 2 ? 1.5f : 3.6f);
            ky[k] = cy + (k == 0 || k == 3 ? -1 : 1) * v * (k < 2 ? 0.6f : 1.3f);
            crate[k] = 2;
        }
        for (int i = 0; i < n; i++) home(i);
    }

    static final int C = 4;
    final float[] kx = new float[C], ky = new float[C];
    /** Hits a crate can take; broken crates come back later. */
    final float[] crate = new float[C];
    /** Triple shots left. */
    final int[] triple = new int[4];

    protected boolean goodPlace(float[] p) {
        return hits(p[0], p[1], 40) < 0;
    }

    protected void picked(int i, int kind) {
        if (kind != SPECIAL) return;
        triple[i] = 4;
        fx.say(x[i], y[i] - 44, "TRIPLE SHOT!", 26, 0xFFB98CFF);
    }

    protected void goodIcon(Canvas c, int kind, float x0, float y0, float s) {
        if (kind == SPECIAL) for (int k = -1; k <= 1; k++) arrow(c, x0 + k * s * 0.7f, y0 + Math.abs(k) * s * 0.3f, s * 0.55f, -1.571f, WHITE);
        else super.goodIcon(c, kind, x0, y0, s);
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
        for (int s = triple[i] > 0 ? -1 : 0; s <= (triple[i] > 0 ? 1 : 0); s++) shell(i, a[i] + s * 0.26f);
        triple[i]--;
        kick[i] = 1;
        snd(Sfx.HIT);
        for (int k = 0; k < 3; k++) fx.puff(x[i] + cos(a[i]) * 46, y[i] + sin(a[i]) * 46, 0xCCFFF3DA);
    }

    final float[] kick = new float[4];

    void shell(int i, float q) {
        for (int k = 0; k < M; k++) if (bl[k] <= 0) {
            bx[k] = x[i] + cos(q) * 36;
            by[k] = y[i] + sin(q) * 36;
            bvx[k] = cos(q) * 460;
            bvy[k] = sin(q) * 460;
            bl[k] = 2.2f;
            bo[k] = i;
            bb[k] = 1;
            return;
        }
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

    final float[] crateBack = new float[C];

    /** Index of the wall (or 5 + crate) that a circle touches, or -1. */
    int hits(float qx, float qy, float r) {
        for (int k = 0; k < 5; k++) {
            float[] w = wall[k];
            float dx = qx - clamp(qx, w[0], w[2]), dy = qy - clamp(qy, w[1], w[3]);
            if (dx * dx + dy * dy < r * r) return k;
        }
        for (int k = 0; k < C; k++) if (crate[k] > 0 && Math.abs(qx - kx[k]) < 27 + r && Math.abs(qy - ky[k]) < 27 + r) return 5 + k;
        return -1;
    }

    protected void update(float dt) {
        goods(dt, x, y, 30);
        for (int k = 0; k < C; k++) if (crate[k] <= 0) {
            crate[k] += dt * 0.0001f;
            crateBack[k] -= dt;
            boolean free = crateBack[k] < 0;
            for (int i = 0; i < n; i++) free &= dist(x[i], y[i], kx[k], ky[k]) > 90;
            if (free) crate[k] = 2;
        }
        for (int i = 0; i < n; i++) kick[i] = Math.max(0, kick[i] - dt * 6);
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            cool[i] -= dt;
            safe[i] -= dt;
            if (held[i]) {
                float nx = clamp(x[i] + cos(a[i]) * 165 * pace(i) * dt, ax + 26, ax + aw - 26), ny = clamp(y[i] + sin(a[i]) * 165 * pace(i) * dt, ay + 26, ay + ah - 26);
                if (hits(nx, y[i], 25) < 0) x[i] = nx;
                if (hits(x[i], ny, 25) < 0) y[i] = ny;
                if (chance(0.3f)) fx.puff(x[i] - cos(a[i]) * 26, y[i] - sin(a[i]) * 26, 0x88E8D0A0);
            } else a[i] += spin[i] * 2.5f * pace(i) * dt;
        }
        for (int k = 0; k < M; k++) {
            if (bl[k] <= 0) continue;
            bl[k] -= dt;
            float ox = bx[k], oy = by[k];
            bx[k] += bvx[k] * dt;
            by[k] += bvy[k] * dt;
            boolean hx = bx[k] < ax + 6 || bx[k] > ax + aw - 6, hy = by[k] < ay + 6 || by[k] > ay + ah - 6;
            int wk = hx || hy ? -1 : hits(bx[k], by[k], 7);
            if (wk >= 5) {
                crate[wk - 5]--;
                bl[k] = 0;
                fx.burst(bx[k], by[k], 0xFFC98F55, crate[wk - 5] <= 0 ? 18 : 6, 280);
                snd(Sfx.CHOP);
                if (crate[wk - 5] <= 0) crateBack[wk - 5] = 12;
                continue;
            }
            if (wk >= 0) {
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
                    if (!out[i] && safe[i] <= 0 && shield[i] <= 0) home(i);
                    safe[i] = Math.max(safe[i], 1.2f);
                    break;
                }
        }
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        for (float[] w : wall) {
            glow(c, (w[0] + w[2]) / 2, w[3] + 14, Math.max(w[2] - w[0], 80), 0x55000000);
            box(c, w[0] - 4, w[1] - 4, w[2] + 4, w[3] + 18, 8, edge(0xFFB56B4A));
            gbox(c, w[0], w[3] - 6, w[2], w[3] + 14, 4, 0xFF8F4F34, 0xFF6A3826);
            gbox(c, w[0], w[1], w[2], w[3], 5, 0xFFE09A70, 0xFFBF7450);
            for (float yy = w[1] + 4, r = 0; yy < w[3] - 8; yy += 17, r++) for (float xx = w[0] + 3 + (r % 2) * 10; xx < w[2] - 14; xx += 30)
                box(c, xx, yy, Math.min(xx + 26, w[2] - 3), yy + 13, 3, 0x33FFE9C8);
        }
    }

    public void draw(Canvas c) {
        for (int k = 0; k < C; k++) if (crate[k] > 0) {
            Scene.crate(c, kx[k], ky[k], 27);
            if (crate[k] < 2) line(c, kx[k] - 12, ky[k] - 14, kx[k] + 6, ky[k] + 10, 5, INK);
        }
        drawGoods(c);
        for (int k = 0; k < M; k++) if (bl[k] > 0) {
            shadow(c, bx[k], by[k] + 13, 10);
            line(c, bx[k], by[k], bx[k] - bvx[k] * 0.05f, by[k] - bvy[k] * 0.05f, 8, alpha(COL[bo[k]], 0.4f));
            dot(c, bx[k], by[k], 8, COL[bo[k]]);
        }
        for (int i = 0; i < n; i++) {
            if (out[i] || safe[i] > 0 && (int) (safe[i] * 12) % 2 == 0) continue;
            shadow(c, x[i], y[i] + 20, 44);
            float bk = kick[i] * 9;
            c.save();
            c.rotate(a[i] * 57.2958f, x[i], y[i]);
            for (int s = -1; s <= 1; s += 2) {
                obox(c, x[i] - 29, y[i] + s * 23 - 7, x[i] + 29, y[i] + s * 23 + 7, 6, 0xFF5A4B6B);
                for (int q = 0; q < 6; q++) {
                    float tx0 = x[i] - 25 + (q * 10 + (held[i] ? heldFor[i] * 90 : 0)) % 52;
                    line(c, tx0, y[i] + s * 23 - 4, tx0, y[i] + s * 23 + 4, 3, 0xFF8A7AA0);
                }
            }
            obox(c, x[i] - 24, y[i] - 18, x[i] + 24, y[i] + 18, 8, DARK[i]);
            obox(c, x[i] + 8 - bk, y[i] - 7, x[i] + 47 - bk, y[i] + 7, 5, LIGHT[i]);
            obox(c, x[i] + 40 - bk, y[i] - 9, x[i] + 50 - bk, y[i] + 9, 4, triple[i] > 0 ? 0xFFB98CFF : LIGHT[i]);
            c.restore();
            critter(c, i, x[i], y[i] - 4, 19, cos(a[i]), sin(a[i]), held[i] ? ANGRY : CALM);
            aura(c, i, x[i], y[i], 28);
        }
    }
}
