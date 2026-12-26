package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Four castles, four cannons. Press to stop the barrel, hold for powder, let go to fire. */
public class CannonKings extends MiniGame {
    static final int M = 12;
    static final float G = 560;
    final float[] a = new float[4], dir = {1, -1, -1, 1}, hit0 = new float[4], kick = new float[4], goal = new float[4], power = new float[4], land0 = new float[4];
    final float[] bx = new float[M], by = new float[M], vx = new float[M], vy = new float[M], age = new float[M];
    final boolean[] on = new boolean[M];
    final int[] who = new int[M];
    float wind, windGoal, windIn = 6;
    float[] ground;

    protected boolean sameScenery() {
        return false;
    }

    protected void init() {
        hearts(4);
        limit = 72;
        ground = new float[(int) (W / 20) + 3];
        float p1 = rr(0, 6), p2 = rr(0, 6);
        for (int k = 0; k < ground.length; k++) ground[k] = ay + ah * 0.78f + sin(k * 0.16f + p1) * 34 + sin(k * 0.37f + p2) * 14;
        for (int i = 0; i < n; i++) {
            // level ground under each castle
            int m = (int) (hx(i) / 20);
            float h = land(hx(i)) + (i == 1 || i == 2 ? rr(-70, 0) : 0);
            for (int k = m - 3; k <= m + 4; k++) if (k >= 0 && k < ground.length) ground[k] = h;
            land0[i] = h;
            a[i] = -1.571f + rr(-0.5f, 0.5f);
            goal[i] = 9;
        }
    }

    float hx(int i) {
        int[] four = {0, 3, 2, 1}, three = {0, 2, 1};
        int k = n == 4 ? four[i] : n == 3 ? three[i] : i;
        return ax + 40 + (aw - 80) * (k + 0.5f) / n;
    }

    float land(float x) {
        float q = clamp(x / 20, 0, ground.length - 2);
        int k = (int) q;
        return ground[k] + (ground[k + 1] - ground[k]) * (q - k);
    }

    float hy(int i) { return land0[i] - 96 - (lives[i] - 1) * 7; }

    static float speed(float held) { return 260 + 540 * Math.min(1, held / 1.1f); }

    protected void release(int i) {
        float v = speed(heldFor[i]);
        for (int k = 0; k < M; k++) if (!on[k]) {
            on[k] = true;
            who[k] = i;
            age[k] = 0;
            bx[k] = hx(i) + cos(a[i]) * 54;
            by[k] = hy(i) + sin(a[i]) * 54;
            vx[k] = cos(a[i]) * v;
            vy[k] = sin(a[i]) * v;
            break;
        }
        kick[i] = 1;
        goal[i] = 9;
        snd(Sfx.BOOM);
        fx.shake = Math.max(fx.shake, 4);
        for (int k = 0; k < 6; k++) fx.smoke(hx(i) + cos(a[i]) * 60 + rr(-14, 14), hy(i) + sin(a[i]) * 60 + rr(-14, 14), 30, 0xCCFFF3DA);
    }

    protected void bot(int i, float dt) {
        if (held[i]) {
            if (heldFor[i] >= power[i]) btn(i, false);
            return;
        }
        bt[i] -= dt;
        if (bt[i] > 0) return;
        if (goal[i] > 5) {
            int j = ri(n);
            for (int q = 0; q < 6 && (j == i || out[j]); q++) j = ri(n);
            if (j == i || out[j]) return;
            // Try a few barrel angles and take one whose flight ends near the target.
            float dx = hx(j) - hx(i), dy = land0[j] - 60 - hy(i);
            for (int q = 0; q < 12; q++) {
                float up = rr(0.55f, 1.25f), ang0 = dx > 0 ? -up : -3.1416f + up, c = Math.abs(cos(ang0)), sN = -sin(ang0), d = Math.abs(dx);
                // y = d tan - g d^2 / (2 v^2 cos^2), without wind
                float need = d * sN / c + dy, v2 = need <= 0 ? 1e9f : G * d * d / (2 * c * c * need), v = (float) Math.sqrt(v2);
                v -= wind * Math.signum(dx) * d / v * 0.5f;
                if (v < 265 || v > 780) continue;
                goal[i] = ang0 + err(i, 0.13f);
                power[i] = clamp((v * (1 + err(i, 0.2f)) - 260) / 540 * 1.1f, 0.02f, 1.1f);
                break;
            }
            return;
        }
        if (Math.abs(a[i] - goal[i]) < 0.06f) {
            btn(i, true);
            bt[i] = rr(0.5f, 1.8f - sk[i]);
        }
    }

    protected void update(float dt) {
        windIn -= dt;
        if (windIn < 0) {
            windIn = rr(6, 10);
            windGoal = rr(-90, 90);
        }
        wind += (windGoal - wind) * dt;
        for (int i = 0; i < n; i++) {
            hit0[i] -= dt;
            kick[i] = Math.max(0, kick[i] - dt * 5);
            if (out[i] || held[i]) continue;
            a[i] += dir[i] * 1.25f * dt;
            if (a[i] > -0.25f) dir[i] = -1;
            if (a[i] < -2.89f) dir[i] = 1;
        }
        for (int k = 0; k < M; k++) if (on[k]) {
            age[k] += dt;
            vy[k] += G * dt;
            vx[k] += wind * dt;
            bx[k] += vx[k] * dt;
            by[k] += vy[k] * dt;
            if (chance(0.5f)) fx.puff(bx[k], by[k], 0x99FFFFFF);
            boolean boom = by[k] > land(bx[k]);
            for (int i = 0; i < n; i++) if (!out[i] && (i != who[k] || age[k] > 0.6f) && Math.abs(bx[k] - hx(i)) < 58 && by[k] > land0[i] - 84 - lives[i] * 7) boom = true;
            if (boom) {
                on[k] = false;
                snd(Sfx.HIT);
                fx.shake = Math.max(fx.shake, 9);
                fx.burst(bx[k], by[k], 0xFFFFA23F, 18, 380);
                for (int q = 0; q < 6; q++) fx.smoke(bx[k] + rr(-24, 24), by[k] + rr(-20, 10), 42, 0xCC5A4A68);
                for (int i = 0; i < n; i++) if (!out[i] && hit0[i] <= 0 && Math.abs(bx[k] - hx(i)) < 84 && by[k] > land0[i] - 160) {
                    hit0[i] = 1;
                    if (i != who[k]) score[who[k]]++;
                    fx.burst(hx(i), land0[i] - 60, 0xFFC9C2E0, 14, 320);
                    snd(Sfx.CRASH);
                    hurt(i, hx(i), land0[i] - 80);
                }
            } else if (bx[k] < -60 || bx[k] > W + 60) on[k] = false;
        }
    }

    protected void scenery(Canvas c) {
        bg(c, W, H, 0xFF4FA8F0, 0xFFFFE9C0);
        glow(c, W * 0.5f, 210, 300, 0x99FFF3B0);
        circ(c, W * 0.5f, 210, 46, 0xFFFFF3B0);
        for (int k = 0; k < 6; k++) Scene.cloud(c, W * (0.06f + k * 0.18f), 110 + k * 61 % 120, 0.8f + k % 3 * 0.2f, 0xFFF6FCFF);
        Scene.peaks(c, W, ay + ah * 0.8f, 230, 0xFF9FB4E0, true, 3);
        Scene.hills(c, W, ay + ah * 0.7f, 80, 0xFF8FC98A, 5);
        for (int k = 0; k + 1 < ground.length; k++) {
            float x = k * 20 - 10, y = ground[k], z = ground[k + 1];
            poly(c, 0xFF7A5236, x, y, x + 21, z, x + 21, H + 30, x, H + 30);
        }
        java.util.Random g = new java.util.Random(8);
        for (int k = 0; k < 900; k++) {
            // layers of earth, stones and roots
            float x = g.nextFloat() * W, y = land(x) + 26 + g.nextFloat() * 260;
            if (k % 9 == 0) line(c, x, y, x + 14 + g.nextFloat() * 30, y + g.nextFloat() * 5, 2.4f, 0x44301408);
            else circ(c, x, y, 1.2f + g.nextFloat() * 3, k % 3 == 0 ? 0x66D8A878 : 0x55401C08);
        }
        for (int k = 0; k + 1 < ground.length; k++) {
            float x = k * 20 - 10;
            line(c, x, ground[k] + 12, x + 20, ground[k + 1] + 12, 26, 0xFF4F9F4A);
            line(c, x, ground[k] + 6, x + 20, ground[k + 1] + 6, 15, 0xFF7CCB5F);
        }
        for (int k = 0; k < 420; k++) {
            float x = g.nextFloat() * W, y = land(x) + 3 + g.nextFloat() * 12;
            line(c, x, y, x + g.nextFloat() * 6 - 3, y - 6 - g.nextFloat() * 7, 2, k % 2 == 0 ? 0xFF9ADF78 : 0xFF5FB04F);
        }
        java.util.Random r = new java.util.Random(2);
        for (int k = 0; k < 40; k++) {
            float x = r.nextFloat() * W, y = land(x) + 50 + r.nextFloat() * 120;
            oval(c, x, y, 12 + r.nextFloat() * 14, 8, 0x44402010);
        }
    }

    public void draw(Canvas c) {
        // wind sock
        float w = clamp(wind / 90, -1, 1);
        for (int k = 0; k < 4; k++) {
            float x = (k * W / 4 + time * wind * 2.4f) % (W + 100);
            if (x < 0) x += W + 100;
            line(c, x - 50, 92 + k * 33 % 80, x - 50 + w * 70, 92 + k * 33 % 80, 4, alpha(WHITE, 0.25f + 0.5f * Math.abs(w)));
        }
        for (int i = 0; i < n; i++) castle(c, i);
        for (int k = 0; k < M; k++) if (on[k]) {
            dot(c, bx[k], by[k], 12, 0xFF4A3F68);
            ring(c, bx[k], by[k], 17, 3, alpha(COL[who[k]], 0.8f));
        }
    }

    void castle(Canvas c, int i) {
        float x = hx(i), y = land0[i] + 6;
        if (out[i]) {
            for (int k = 0; k < 7; k++) obox(c, x - 60 + k * 17, y - 14 - k * 7 % 12, x - 40 + k * 17, y + 6, 4, 0xFF9A92B8);
            critter(c, i, x, y - 34, 24, 0, 0, DIZZY);
            return;
        }
        int st = hit0[i] > 0 && (int) (hit0[i] * 14) % 2 == 0 ? WHITE : 0xFFC9C2E0;
        float top = hy(i) + 26;
        glow(c, x, y, 110, 0x55000000);
        for (int e = -1; e <= 1; e += 2) {
            float h = 40 + lives[i] * 11;
            obox(c, x + e * 47 - 17, y - h, x + e * 47 + 17, y + 6, 3, shade(st, 0.12f));
            for (int k = -1; k <= 1; k++) obox(c, x + e * 47 + k * 13 - 5, y - h - 11, x + e * 47 + k * 13 + 5, y - h + 1, 1, shade(st, 0.12f));
            box(c, x + e * 47 - 5, y - h + 18, x + e * 47 + 5, y - h + 34, 5, INK);
        }
        obox(c, x - 38, top, x + 38, y + 6, 3, st);
        for (int k = 0; k < 3; k++) for (int q = 0; q < 2; q++) box(c, x - 32 + q * 34 + k % 2 * 10, top + 14 + k * 20, x - 10 + q * 34 + k % 2 * 10, top + 26 + k * 20, 3, shade(st, 0.12f));
        pie(c, x, y - 12, 16, 180, 180, 0xFF6A4524);
        box(c, x - 16, y - 13, x + 16, y + 6, 0, 0xFF6A4524);
        obox(c, x - 28, top + 5, x + 28, top + 17, 3, COL[i]);
        // the cannon on the roof
        float cx0 = hx(i), cy0 = hy(i), bk = kick[i] * 12, pw = held[i] ? Math.min(1, heldFor[i] / 1.1f) : 0;
        if (held[i]) for (int k = 1; k <= 7; k++) if (k / 7f <= pw + 0.15f)
            dot(c, cx0 + cos(a[i]) * (66 + k * 17), cy0 + sin(a[i]) * (66 + k * 17), 5 + k * 0.7f, mix(0xFFFFF0A0, 0xFFFF4F3D, k / 7f));
        else arc(c, cx0, cy0, 74, -166, 152, 3, 0x33FFFFFF);
        line(c, cx0 - cos(a[i]) * 12, cy0 - sin(a[i]) * 12, cx0 + cos(a[i]) * (50 - bk), cy0 + sin(a[i]) * (50 - bk), 32 + pw * 6, INK);
        line(c, cx0 - cos(a[i]) * 12, cy0 - sin(a[i]) * 12, cx0 + cos(a[i]) * (50 - bk), cy0 + sin(a[i]) * (50 - bk), 24 + pw * 6, 0xFF5A5478);
        line(c, cx0 + cos(a[i]) * (46 - bk), cy0 + sin(a[i]) * (46 - bk), cx0 + cos(a[i]) * (50 - bk), cy0 + sin(a[i]) * (50 - bk), 31, 0xFF7A74A0);
        critter(c, i, cx0, cy0 + 2, 25, cos(a[i]), sin(a[i]), hit0[i] > 0 ? DIZZY : held[i] ? ANGRY : CALM);
    }
}
