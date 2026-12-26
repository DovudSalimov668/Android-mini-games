package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Run round tiny planets and leap for the stars. Bump a flyer and one of their stars is yours. */
public class OrbitHoppers extends MiniGame {
    static final int P = 8, S = 5;
    final float[] qx = new float[P], qy = new float[P], qr = new float[P], qd = new float[P];
    final float[] sx0 = new float[S], sy0 = new float[S];
    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4], a = new float[4], lost = new float[4], bump = new float[4];
    final int[] on = new int[4], left = new int[4];
    int np;
    /** A comet crosses the sky now and then; it is worth five stars. */
    float comX = -999, comY, comVX, comVY, comIn = 8;
    static final int[] PC = {0xFFFF8FA3, 0xFF8FD3FF, 0xFFB9F27C, 0xFFFFD27A, 0xFFD3A4FF, 0xFF7FF0D0, 0xFFFFB07A, 0xFFE6E6FA};

    protected boolean sameScenery() {
        return false;
    }

    protected void init() {
        theme = Scene.SPACE;
        rushes = true;
        limit = 46;
        for (int tries = 0; tries < 900 && np < P; tries++) {
            float r = rr(34, 62), px0 = rr(ax + r + 40, ax + aw - r - 40), py0 = rr(ay + r + 40, ay + ah - r - 40);
            boolean ok = true;
            for (int k = 0; k < np; k++) ok &= dist(px0, py0, qx[k], qy[k]) > r + qr[k] + 76;
            if (!ok) continue;
            qx[np] = px0; qy[np] = py0; qr[np] = r; qd[np] = np % 2 == 0 ? 1 : -1;
            np++;
        }
        for (int k = 0; k < S; k++) star(k);
        for (int i = 0; i < n; i++) {
            on[i] = i % np;
            a[i] = i * 1.7f;
            left[i] = -1;
        }
    }

    void star(int k) {
        for (int tries = 0; tries < 60; tries++) {
            sx0[k] = rr(ax + 40, ax + aw - 40);
            sy0[k] = rr(ay + 40, ay + ah - 40);
            boolean ok = true;
            for (int j = 0; j < np; j++) {
                float g = dist(sx0[k], sy0[k], qx[j], qy[j]) - qr[j];
                ok &= g > 46;
            }
            if (ok) return;
        }
    }

    protected void press(int i) {
        if (on[i] < 0 || lost[i] > 0) return;
        vx[i] = cos(a[i]) * 430;
        vy[i] = sin(a[i]) * 430;
        left[i] = on[i];
        on[i] = -1;
        snd(Sfx.JUMP);
        fx.burst(x[i], y[i], PC[left[i]], 6, 200);
    }

    protected void bot(int i, float dt) {
        if (on[i] < 0 || lost[i] > 0) return;
        bt[i] -= dt;
        if (bt[i] > 0) return;
        float dx = cos(a[i]), dy = sin(a[i]), x0 = qx[on[i]], y0 = qy[on[i]];
        boolean good = false;
        float hit = 1e9f;
        for (int k = 0; k < np; k++) if (k != on[i]) {
            float al = (qx[k] - x0) * dx + (qy[k] - y0) * dy, sd = Math.abs((qx[k] - x0) * dy - (qy[k] - y0) * dx);
            if (al > 0 && sd < qr[k] + 8) hit = Math.min(hit, al);
        }
        for (int k = 0; k < S; k++) {
            float al = (sx0[k] - x0) * dx + (sy0[k] - y0) * dy, sd = Math.abs((sx0[k] - x0) * dy - (sy0[k] - y0) * dx);
            if (al > 0 && al < hit && sd < 20 + (1 - sk[i]) * 40) good = true;
        }
        if (good && chance(0.15f + sk[i] * 0.6f) || hit < 1e8f && chance(0.008f)) {
            botTap(i);
            bt[i] = rr(0.2f, 1.2f - sk[i] * 0.7f);
        }
    }

    protected void update(float dt) {
        comIn -= dt;
        if (comIn < 0) {
            comIn = rr(9, 13);
            boolean l = chance(0.5f);
            comX = l ? -60 : W + 60;
            comY = ay + rr(0.1f, 0.5f) * ah;
            comVX = (l ? 1 : -1) * rr(230, 300);
            comVY = rr(30, 90);
            snd(Sfx.WHOOSH);
        }
        comX += comVX * dt;
        comY += comVY * dt;
        if (comX > -80 && comX < W + 80) {
            fx.puff(comX, comY, 0xCC9FE8FF);
            for (int i = 0; i < n; i++) if (lost[i] <= 0 && dist(x[i], y[i], comX, comY) < 56) {
                gain(i, 5, comX, comY - 30);
                fx.burst(comX, comY, 0xFF9FE8FF, 24, 420);
                fx.punch = 0.6f;
                snd(Sfx.POWER);
                comX = -999;
                comVX = comVY = 0;
                break;
            }
        }
        for (int i = 0; i < n; i++) {
            bump[i] -= dt;
            if (lost[i] > 0) {
                lost[i] -= dt;
                if (lost[i] <= 0) on[i] = ri(np);
                continue;
            }
            if (on[i] >= 0) {
                int k = on[i];
                a[i] += qd[k] * 185 / qr[k] * dt;
                x[i] = qx[k] + cos(a[i]) * (qr[k] + 20);
                y[i] = qy[k] + sin(a[i]) * (qr[k] + 20);
            } else {
                x[i] += vx[i] * dt;
                y[i] += vy[i] * dt;
                if (chance(0.4f)) fx.puff(x[i], y[i], LIGHT[i]);
                for (int k = 0; k < np; k++) if (k != left[i] && dist(x[i], y[i], qx[k], qy[k]) < qr[k] + 22) {
                    on[i] = k;
                    a[i] = ang(x[i] - qx[k], y[i] - qy[k]);
                    snd(Sfx.LAND);
                    for (int z = 0; z < 4; z++) fx.puff(x[i], y[i], light(PC[k], 0.4f));
                    break;
                }
                if (x[i] < -40 || x[i] > W + 40 || y[i] < -40 || y[i] > H + 40) {
                    lost[i] = 1.1f;
                    snd(Sfx.LOSE);
                }
                for (int j = 0; j < n; j++) if (j != i && lost[j] <= 0 && bump[i] <= 0 && dist(x[i], y[i], x[j], y[j]) < 44) {
                    bump[i] = bump[j] = 0.8f;
                    fx.burst((x[i] + x[j]) / 2, (y[i] + y[j]) / 2, WHITE, 10, 300);
                    if (score[j] > 0) {
                        score[j]--;
                        score[i]++;
                        fx.say(x[i], y[i] - 36, "STOLEN!", 26, LIGHT[i]);
                        snd(Sfx.COIN);
                    } else snd(Sfx.HIT);
                }
            }
            for (int k = 0; k < S; k++) if (dist(x[i], y[i], sx0[k], sy0[k]) < 40) {
                gain(i, 1, sx0[k], sy0[k] - 20);
                fx.burst(sx0[k], sy0[k], GOLD, 12, 280);
                star(k);
            }
        }
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        java.util.Random r = new java.util.Random(np);
        for (int k = 0; k < np; k++) {
            float x0 = qx[k], y0 = qy[k], q = qr[k];
            glow(c, x0, y0, q * 2.1f, alpha(PC[k], 0.4f));
            ring(c, x0, y0, q + 20, 2, 0x44FFFFFF);
            circ(c, x0, y0, q + 3.5f, edge(PC[k]));
            circ(c, x0, y0, q, PC[k]);
            for (int s = 0; s < 6; s++) {
                float a0 = r.nextFloat() * 6.28f, d = r.nextFloat() * q * 0.66f, z = q * (0.1f + r.nextFloat() * 0.16f);
                circ(c, x0 + cos(a0) * d, y0 + sin(a0) * d, z, shade(PC[k], 0.22f));
                circ(c, x0 + cos(a0) * d + z * 0.2f, y0 + sin(a0) * d + z * 0.2f, z * 0.74f, shade(PC[k], 0.1f));
            }
            lit(c, x0, y0, q, q);
            if (k % 3 == 1) {
                c.save();
                c.rotate(-20, x0, y0);
                arc2(c, x0, y0, q * 1.55f, q * 0.24f);
                c.restore();
            }
        }
    }

    /** The near half of a planet's ring. */
    void arc2(Canvas c, float x0, float y0, float rx, float ry) {
        for (int s = 0; s <= 24; s++) {
            float a0 = s * 0.1309f;
            circ(c, x0 + cos(a0) * rx, y0 + sin(a0) * ry, 5.5f, 0xFFB9986A);
        }
        for (int s = 0; s <= 24; s++) {
            float a0 = s * 0.1309f;
            circ(c, x0 + cos(a0) * rx, y0 + sin(a0) * ry - 1, 4, CREAM);
        }
    }

    public void draw(Canvas c) {
        for (int k = 0; k < S; k++) {
            glow(c, sx0[k], sy0[k], 44, 0x99FFE27A);
            Art.star(c, sx0[k], sy0[k], 22 + sin(time * 5 + k) * 3, sin(time * 2 + k) * 0.3f, GOLD);
        }
        if (comX > -80 && comX < W + 80) {
            glow(c, comX, comY, 90, 0xDD9FE8FF);
            dot(c, comX, comY, 18, 0xFFE8FBFF);
            text(c, "5", comX, comY, 22, 0xFF2F6BA8);
        }
        for (int i = 0; i < n; i++) {
            if (lost[i] > 0) continue;
            boolean fly = on[i] < 0;
            c.save();
            c.rotate((fly ? ang(vx[i], vy[i]) : a[i]) * 57.3f + 90, x[i], y[i]);
            float run = fly ? 0 : Math.abs(sin(time * 13 + i)) * 4;
            critter(c, i, x[i], y[i] - run, 24, fly ? 0 : qd[on[i]] * 0.8f, fly ? -1 : 0, bump[i] > 0 ? DIZZY : fly ? HAPPY : CALM, fly ? 0.86f : 1, fly ? 1.16f : 1, 0);
            c.restore();
        }
    }
}
