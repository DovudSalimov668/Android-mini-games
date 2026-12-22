package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Lights out. You are as invisible as everyone else, so follow your own footprints to the gems. */
public class NinjaHeist extends MiniGame {
    final float[] x = new float[4], y = new float[4], step = new float[4], seen = new float[4], jail = new float[4];
    static final int G = 7, F = 90, L = 3;
    final float[] gx = new float[G], gy = new float[G];
    final int[] gv = new int[G];
    final float[] px0 = new float[F], py0 = new float[F], pl = new float[F], pa = new float[F];
    final int[] po = new int[F];
    int pn;
    final float[] lx = new float[L], ly = new float[L], lp = new float[L];

    protected void init() {
        limit = 45;
        for (int i = 0; i < n; i++) home(i);
        for (int k = 0; k < G; k++) gem(k);
        for (int k = 0; k < L; k++) lp[k] = rr(0, 60);
        lights();
    }

    void home(int i) {
        x[i] = spawnX(i, 0.92f);
        y[i] = spawnY(i, 0.88f);
        seen[i] = -1.3f;
    }

    void gem(int k) {
        gx[k] = cx + rr(-0.42f, 0.42f) * aw;
        gy[k] = cy + rr(-0.42f, 0.42f) * ah;
        gv[k] = chance(0.2f) ? 3 : 1;
    }

    int lamps() {
        return t < 14 ? 2 : 3;
    }

    void lights() {
        for (int k = 0; k < L; k++) {
            float q = lp[k];
            lx[k] = cx + sin(q * (0.7f + k * 0.13f) + k * 2) * aw * 0.4f;
            ly[k] = cy + sin(q * (1.06f - k * 0.17f) + k) * ah * 0.38f;
        }
    }

    protected void bot(int i, float dt) {
        if (jail[i] > 0) return;
        bt[i] -= dt;
        if (bt[i] > 0) return;
        bt[i] = 0.08f + (1 - sk[i]) * 0.25f;
        float best = 1e9f, ddx = 0, ddy = 0;
        for (int k = 0; k < G; k++) {
            float d = dist(x[i], y[i], gx[k], gy[k]) - gv[k] * 60;
            for (int q = 0; q < lamps(); q++) if (dist(gx[k], gy[k], lx[q], ly[q]) < 150) d += 260;
            if (d < best) {
                best = d;
                ddx = gx[k] - x[i];
                ddy = gy[k] - y[i];
            }
        }
        float l = Math.max(1, dist(0, 0, ddx, ddy));
        ddx /= l;
        ddy /= l;
        for (int q = 0; q < lamps(); q++) {
            float d = dist(x[i], y[i], lx[q], ly[q]);
            if (d < 110 + sk[i] * 70) {
                ddx += (x[i] - lx[q]) / d * 2.4f * sk[i];
                ddy += (y[i] - ly[q]) / d * 2.4f * sk[i];
            }
        }
        stick(i, ddx, ddy);
    }

    protected void update(float dt) {
        for (int k = 0; k < L; k++) lp[k] += dt * (0.75f + t * 0.012f);
        lights();
        for (int k = 0; k < F; k++) pl[k] -= dt;
        for (int i = 0; i < n; i++) {
            if (jail[i] > 0) {
                jail[i] -= dt;
                if (jail[i] <= 0) home(i);
                continue;
            }
            x[i] = clamp(x[i] + sx[i] * 215 * dt, ax + 20, ax + aw - 20);
            y[i] = clamp(y[i] + sy[i] * 215 * dt, ay + 20, ay + ah - 20);
            step[i] += (Math.abs(sx[i]) + Math.abs(sy[i])) * dt;
            if (step[i] > 0.15f) {
                step[i] = 0;
                pn = (pn + 1) % F;
                float a = ang(sx[i], sy[i]), s = pn % 2 == 0 ? 8 : -8;
                px0[pn] = x[i] - sin(a) * s;
                py0[pn] = y[i] + cos(a) * s;
                pa[pn] = a;
                pl[pn] = 0.95f;
                po[pn] = i;
            }
            boolean lit = false;
            for (int k = 0; k < lamps(); k++) lit |= dist(x[i], y[i], lx[k], ly[k]) < 92;
            seen[i] = lit || seen[i] < 0 ? seen[i] + dt : Math.max(0, seen[i] - dt * 2);
            if (seen[i] > 0.42f) {
                jail[i] = 1.6f;
                snd(Sfx.BUZZ);
                fx.burst(x[i], y[i], COL[i], 14, 320);
                if (score[i] > 0) gain(i, -1, x[i], y[i] - 40);
                else fx.say(x[i], y[i] - 40, "CAUGHT", 28, 0xFFFF8080);
            }
            for (int k = 0; k < G; k++) if (dist(x[i], y[i], gx[k], gy[k]) < 34) {
                gain(i, gv[k], gx[k], gy[k] - 20);
                gem(k);
            }
        }
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF100D24);
        obox(c, ax, ay, ax + aw, ay + ah, 14, 0xFF1B1738);
        for (float gx0 = ax + 60; gx0 < ax + aw; gx0 += 90) line(c, gx0, ay + 6, gx0, ay + ah - 6, 2, 0xFF252049);
        for (float gy0 = ay + 60; gy0 < ay + ah; gy0 += 90) line(c, ax + 6, gy0, ax + aw - 6, gy0, 2, 0xFF252049);
        c.save();
        c.clipRect(ax, ay, ax + aw, ay + ah);
        for (int k = 0; k < lamps(); k++) {
            circ(c, lx[k], ly[k], 118, 0x33FFE98A);
            circ(c, lx[k], ly[k], 92, 0xFFFFE9A0);
            circ(c, lx[k], ly[k], 76, 0xFFFFF3C4);
        }
        c.restore();
        for (int k = 0; k < G; k++) {
            float tw = 0.5f + 0.5f * sin(time * 4 + k * 1.7f), r = gv[k] == 3 ? 17 : 12;
            float[] p = {gx[k] - r, gy[k] - r * 0.3f, gx[k] - r * 0.5f, gy[k] - r * 0.9f, gx[k] + r * 0.5f, gy[k] - r * 0.9f, gx[k] + r, gy[k] - r * 0.3f, gx[k], gy[k] + r};
            opoly(c, mix(gv[k] == 3 ? 0xFFC43E8A : 0xFF2B7F96, gv[k] == 3 ? 0xFFFFA8DC : 0xFF9FF5FF, tw), 5, p, 5);
        }
        for (int k = 0; k < F; k++) if (pl[k] > 0) {
            c.save();
            c.rotate(pa[k] * 57.3f, px0[k], py0[k]);
            oval(c, px0[k], py0[k], 9, 5, alpha(COL[po[k]], pl[k]));
            c.restore();
        }
        for (int i = 0; i < n; i++) {
            if (jail[i] > 0) {
                critter(c, i, x[i], y[i], 26, 0, 0, DIZZY);
                for (int q = -2; q <= 2; q++) line(c, x[i] + q * 15, y[i] - 38, x[i] + q * 15, y[i] + 38, 5, 0xFF9A93B8);
            } else if (seen[i] > 0) critter(c, i, x[i], y[i], 26, sx[i], sy[i], SCARED);
            else if (t < 1.6f && (int) (t * 8) % 2 == 0) critter(c, i, x[i], y[i], 26, sx[i], sy[i], CALM);
        }
    }
}
