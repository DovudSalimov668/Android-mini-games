package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Lights out. You are as invisible as everyone else, so follow your own footprints. Lift your thumb for a smoke bomb. */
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
        rushes = true;
        limit = 46;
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

    final float[] smoke = new float[4], cool = new float[4];

    /** Lifting the thumb drops a smoke bomb: nobody can catch you for a second. */
    protected void release(int i) {
        if (jail[i] > 0 || cool[i] > 0) return;
        smoke[i] = 1.3f;
        cool[i] = 5;
        for (int k = 0; k < 9; k++) fx.smoke(x[i] + rr(-26, 26), y[i] + rr(-20, 20), 40, alpha(light(COL[i], 0.5f), 0.7f));
        snd(Sfx.WHOOSH);
    }

    protected void bot(int i, float dt) {
        if (jail[i] > 0) return;
        if (!held[i]) btn(i, true);
        if (seen[i] > 0.1f && cool[i] <= 0 && chance(sk[i] * 0.2f)) {
            float a0 = sx[i], b0 = sy[i];
            btn(i, false);
            btn(i, true);
            stick(i, a0, b0);
        }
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
            smoke[i] -= dt;
            cool[i] -= dt;
            boolean lit = false;
            for (int k = 0; k < lamps(); k++) lit |= smoke[i] <= 0 && dist(x[i], y[i], lx[k], ly[k]) < 92;
            seen[i] = lit || seen[i] < 0 ? seen[i] + dt : Math.max(0, seen[i] - dt * 2);
            if (seen[i] > 0.42f) {
                jail[i] = 1.6f;
                snd(Sfx.WHISTLE);
                fx.burst(x[i], y[i], COL[i], 14, 320);
                fx.punch = Math.max(fx.punch, 0.4f);
                if (score[i] > 0) gain(i, -1, x[i], y[i] - 40);
                else fx.say(x[i], y[i] - 40, "CAUGHT", 28, 0xFFFF8080);
            }
            for (int k = 0; k < G; k++) if (dist(x[i], y[i], gx[k], gy[k]) < 34) {
                gain(i, gv[k], gx[k], gy[k] - 20);
                gem(k);
            }
        }
    }

    protected void scenery(Canvas c) {
        bg(c, W, H, 0xFF1C1740, 0xFF0C091C);
        Scene.floor(c, Scene.TILE, ax, ay, ax + aw, ay + ah - 4, 18, 12, 4);
        gbox(c, ax + 2, ay + 2, ax + aw - 2, ay + ah - 6, 16, 0xE0141033, 0xEA0C0920);
        java.util.Random r = new java.util.Random(9);
        // exhibits along the walls
        for (int s = 0; s < 2; s++) for (int k = 0; k < 4; k++) {
            float x = s == 0 ? 62 : W - 62, y = 170 + k * 140;
            obox(c, x - 34, y - 6, x + 34, y + 44, 5, 0xFF3F3870);
            glow(c, x, y - 26, 50, 0x447F8FFF);
            if (k % 4 == 0) Scene.crate(c, x, y - 28, 18);
            else if (k % 4 == 1) star(c, x, y - 30, 22, 0, 0xFFB99A3A);
            else if (k % 4 == 2) wear(c, 1, x, y - 10, 34);
            else cow(c, x, y - 28, 22, SLEEPY);
        }
        for (int k = 0; k < 5; k++) {
            float x = ax + aw * (k + 0.5f) / 5;
            obox(c, x - 46, 2, x + 46, 40, 4, 0xFF7A5F2A);
            gbox(c, x - 38, 9, x + 38, 31, 2, new int[]{0xFF7FC4E8, 0xFFE8A07F, 0xFF9FE0A0, 0xFFD8A0E8, 0xFFE8D88A}[k], 0xFF3A3560);
        }
    }

    public void draw(Canvas c) {
        c.save();
        c.clipRect(ax, ay, ax + aw, ay + ah - 4);
        for (int k = 0; k < lamps(); k++) {
            float sx0 = lx[k] < cx ? ax - 40 : ax + aw + 40;
            for (int q = 0; q < 3; q++) line(c, sx0, -30, lx[k], ly[k], 90 - q * 26, 0x10FFF3B0);
            glow(c, lx[k], ly[k], 170, 0xBBFFE9A0);
            circ(c, lx[k], ly[k], 94, 0xFFFFEDB4);
            circ(c, lx[k], ly[k], 80, 0xFFFFF6D8);
        }
        c.restore();
        for (int k = 0; k < G; k++) {
            float tw = 0.5f + 0.5f * sin(time * 4 + k * 1.7f), r = gv[k] == 3 ? 19 : 14;
            int col = gv[k] == 3 ? 0xFFFF6FC0 : 0xFF4FDCF0;
            glow(c, gx[k], gy[k], r * 3, alpha(col, 0.35f + tw * 0.4f));
            float[] p = {gx[k] - r, gy[k] - r * 0.3f, gx[k] - r * 0.5f, gy[k] - r * 0.9f, gx[k] + r * 0.5f, gy[k] - r * 0.9f, gx[k] + r, gy[k] - r * 0.3f, gx[k], gy[k] + r};
            opoly(c, col, 6, p, 5);
            gpoly(c, light(col, 0.6f), shade(col, 0.2f), p, 5);
            poly(c, 0x88FFFFFF, gx[k] - r * 0.5f, gy[k] - r * 0.3f, gx[k], gy[k] - r * 0.8f, gx[k] + r * 0.1f, gy[k] - r * 0.3f);
            if (tw > 0.9f) star(c, gx[k] + r * 0.6f, gy[k] - r * 0.8f, 7, time, WHITE);
        }
        for (int k = 0; k < F; k++) if (pl[k] > 0) {
            c.save();
            c.rotate(pa[k] * 57.3f, px0[k], py0[k]);
            glow(c, px0[k], py0[k], 18, alpha(COL[po[k]], pl[k] * 0.7f));
            oval(c, px0[k], py0[k], 10, 5.5f, alpha(light(COL[po[k]], 0.3f), pl[k]));
            c.restore();
        }
        for (int i = 0; i < n; i++) {
            if (jail[i] > 0) {
                critter(c, i, x[i], y[i], 28, 0, 0, DIZZY);
                for (int q = -2; q <= 2; q++) {
                    line(c, x[i] + q * 16, y[i] - 44, x[i] + q * 16, y[i] + 42, 8, INK);
                    line(c, x[i] + q * 16, y[i] - 44, x[i] + q * 16, y[i] + 42, 4, 0xFFC9C2E0);
                }
                line(c, x[i] - 38, y[i] - 44, x[i] + 38, y[i] - 44, 9, 0xFFC9C2E0);
            } else if (seen[i] > 0 && smoke[i] <= 0) {
                shadow(c, x[i], y[i] + 26, 28);
                critter(c, i, x[i], y[i], 28, sx[i], sy[i], SCARED);
                otext(c, "!", x[i], y[i] - 52, 44, 0xFFFF5D5D);
            } else if (t < 1.6f && (int) (t * 8) % 2 == 0) critter(c, i, x[i], y[i], 28, sx[i], sy[i], CALM);
        }
    }
}
