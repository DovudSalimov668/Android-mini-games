package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Everyone is in one bed that floats in the sky. Swing your pillow until the others fall out. */
public class PillowFight extends MiniGame {
    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4], dmg = new float[4], swing = new float[4], stun = new float[4], safe = new float[4], face = {1, -1, -1, 1};
    final int[] jumps = new int[4];
    final boolean[] ground0 = new boolean[4], upWas = new boolean[4];
    /** left, right, top */
    float[][] deck;

    protected void init() {
        theme = Scene.SKY;
        goods = new int[]{BIG, FAST, SHIELD};
        hearts(3);
        limit = 66;
        float w = aw * 0.33f;
        deck = new float[][]{{cx - w, cx + w, cy + 150}, {cx - w * 0.86f, cx - w * 0.28f, cy + 8}, {cx + w * 0.28f, cx + w * 0.86f, cy + 8}, {cx - w * 0.3f, cx + w * 0.3f, cy - 128}};
        for (int i = 0; i < n; i++) spawn(i, false);
    }

    void spawn(int i, boolean again) {
        x[i] = cx + (i == 0 ? -0.75f : i == 1 ? 0.75f : i == 2 ? 0.3f : -0.3f) * aw * 0.3f;
        y[i] = again ? ay - 60 : cy + 110;
        vx[i] = vy[i] = dmg[i] = stun[i] = 0;
        safe[i] = again ? 2 : 0.5f;
    }

    protected boolean goodPlace(float[] p) {
        float[] d = deck[ri(4)];
        p[0] = rr(d[0] + 30, d[1] - 30);
        p[1] = d[2] - 26;
        return true;
    }

    protected void release(int i) {
        if (swing[i] > 0.04f || stun[i] > 0) return;
        swing[i] = 0.42f;
        snd(Sfx.WHOOSH);
        for (int j = 0; j < n; j++) if (j != i && !out[j] && safe[j] <= 0) {
            float dx = x[j] - x[i], dy = y[j] - y[i], reach = 92 * girth(i);
            if (Math.abs(dy) > 74 * girth(i) || dx * face[i] < -26 || Math.abs(dx) > reach) continue;
            if (shield[j] > 0) {
                shield[j] = 0;
                fx.wave(x[j], y[j], 90, 0xFF7FE8FF);
                snd(Sfx.METAL);
                continue;
            }
            dmg[j] += big[i] > 0 ? 24 : 15;
            float k = 280 + dmg[j] * 6.4f;
            vx[j] = face[i] * k;
            vy[j] = -k * 0.72f;
            stun[j] = 0.22f + dmg[j] * 0.003f;
            swing[j] = 0;
            snd(Sfx.LAND);
            snd(Sfx.VOICE + j);
            fx.punch = Math.max(fx.punch, Math.min(1, dmg[j] / 90));
            for (int q = 0; q < 9; q++) fx.puff(x[j] + rr(-30, 30), y[j] + rr(-30, 30), WHITE);
            fx.stars(x[j], y[j], LIGHT[i], 4);
            if (human[j] && !mute) Sfx.vibrate(25);
        }
    }

    protected void bot(int i, float dt) {
        bt[i] -= dt;
        if (stun[i] > 0) return;
        boolean off = x[i] < deck[0][0] + 16 || x[i] > deck[0][1] - 16;
        if (off) {
            if (!held[i]) btn(i, true);
            float up = vy[i] > 60 && jumps[i] > 0 && chance(0.12f + sk[i] * 0.3f) ? -1 : 0;
            stick(i, x[i] < cx ? 1 : -1, up);
            return;
        }
        if (bt[i] > 0) return;
        bt[i] = 0.05f + (1 - sk[i]) * 0.16f;
        int b = -1;
        float bd = 1e9f;
        for (int j = 0; j < n; j++) if (j != i && !out[j]) {
            float d = Math.abs(x[j] - x[i]) + Math.abs(y[j] - y[i]) * 1.4f + (safe[j] > 0 ? 400 : 0);
            if (d < bd) {
                bd = d;
                b = j;
            }
        }
        if (b < 0) return;
        float gx = x[b], gy = y[b];
        float[] g = nearGood(x[i], y[i], 200);
        if (g != null && bd > 150) {
            gx = g[0];
            gy = g[1];
        }
        float dx = gx - x[i], dy = gy - y[i];
        if (!held[i]) btn(i, true);
        stick(i, clamp(dx / 40, -1, 1) * (Math.abs(dx) < 24 ? 0.3f : 1), dy < -70 && ground0[i] && chance(0.3f) || x[i] < deck[0][0] + 50 && dx < 0 ? -1 : 0);
        if (g == null && Math.abs(dx) < 80 && Math.abs(dy) < 60 && dx * face[i] > -10 && safe[b] <= 0 && chance(0.2f + sk[i] * 0.5f)) {
            float a0 = sx[i], b0 = sy[i];
            btn(i, false);
            btn(i, true);
            stick(i, a0, b0);
        }
    }

    protected void update(float dt) {
        goods(dt, x, y, 24);
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            swing[i] -= dt;
            stun[i] -= dt;
            safe[i] -= dt;
            float want = sx[i] * 285 * pace(i), k = stun[i] > 0 ? 0.5f : ground0[i] ? 12 : 5;
            vx[i] += ((stun[i] > 0 ? 0 : want) - vx[i]) * Math.min(1, dt * k);
            if (Math.abs(sx[i]) > 0.25f && stun[i] <= 0) face[i] = Math.signum(sx[i]);
            boolean up = sy[i] < -0.5f && held[i];
            if (up && !upWas[i] && stun[i] <= 0 && jumps[i] > 0) {
                jumps[i]--;
                vy[i] = -590;
                snd(Sfx.JUMP);
                fx.puff(x[i] - 10, y[i] + 26, 0xCCFFFFFF);
                fx.puff(x[i] + 10, y[i] + 26, 0xCCFFFFFF);
            }
            upWas[i] = up;
            float y0 = y[i];
            vy[i] = Math.min(720, vy[i] + 1380 * dt);
            x[i] += vx[i] * dt;
            y[i] += vy[i] * dt;
            ground0[i] = false;
            for (int q = 0; q < deck.length; q++) {
                float[] d = deck[q];
                // Shelves can be jumped through from below and left by pulling down.
                if (vy[i] < 0 || x[i] < d[0] - 8 || x[i] > d[1] + 8 || y0 + 28 > d[2] + 4 || y[i] + 28 < d[2] || q > 0 && sy[i] > 0.7f && stun[i] <= 0) continue;
                if (vy[i] > 420) snd(Sfx.LAND);
                y[i] = d[2] - 28;
                vy[i] = stun[i] > 0 && vy[i] > 260 ? -vy[i] * 0.4f : 0;
                ground0[i] = vy[i] == 0;
                jumps[i] = 2;
            }
            if (y[i] > H + 70 || x[i] < -90 || x[i] > W + 90 || y[i] < -330) {
                float ex = clamp(x[i], 60, W - 60), ey = clamp(y[i], 60, H - 40);
                shield[i] = 0;
                snd(Sfx.WHISTLE);
                fx.say(ex, ey - 50, "OUT OF BED!", 32, LIGHT[i]);
                hurt(i, ex, ey);
                if (!out[i]) spawn(i, true);
            }
        }
        for (int i = 0; i < n; i++) for (int j = 0; j < i; j++) if (!out[i] && !out[j] && Math.abs(x[i] - x[j]) < 40 && Math.abs(y[i] - y[j]) < 44) {
            float q = x[i] >= x[j] ? 1 : -1;
            x[i] += q * 60 * dt;
            x[j] -= q * 60 * dt;
        }
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        float[] d = deck[0];
        for (int k = 0; k < 6; k++) Scene.cloud(c, d[0] + (d[1] - d[0]) * (k + 0.5f) / 6, d[2] + 118 + k % 2 * 16, 1.25f, 0xFFEAF4FF);
        // the bed
        glow(c, cx, d[2] + 70, d[1] - cx + 60, 0x44204080);
        for (int e = -1; e <= 1; e += 2) {
            float px0 = e < 0 ? d[0] : d[1];
            obox(c, px0 - 13, d[2] - 66, px0 + 13, d[2] + 96, 7, 0xFFB5723A);
            dot(c, px0, d[2] - 74, 15, GOLD);
        }
        obox(c, d[0] - 4, d[2] + 40, d[1] + 4, d[2] + 74, 8, 0xFFB5723A);
        obox(c, d[0] + 6, d[2] + 2, d[1] - 6, d[2] + 44, 16, WHITE);
        gbox(c, d[0] + 90, d[2] - 1, d[1] - 6, d[2] + 60, 16, 0xFFFF8FB8, 0xFFD8588C);
        for (float q = d[0] + 120; q < d[1] - 30; q += 62) star(c, q, d[2] + 30, 13, q, 0x99FFFFFF);
        for (int k = 1; k < 4; k++) {
            float l = deck[k][0], r = deck[k][1], y0 = deck[k][2];
            glow(c, (l + r) / 2, y0 + 30, (r - l) * 0.6f, 0x33204080);
            for (float q = l + 14; q <= r - 10; q += 30) circ(c, q, y0 + 15, 23, 0xFF8FA8D0);
            for (float q = l + 14; q <= r - 10; q += 30) circ(c, q, y0 + 15, 19.5f, 0xFFDFEBFA);
            obox(c, l, y0, r, y0 + 17, 9, WHITE);
        }
    }

    void pillow(Canvas c, float x0, float y0, float a, float s, int col) {
        c.save();
        c.rotate(a, x0, y0);
        obox(c, x0 - 21 * s, y0 - 15 * s, x0 + 21 * s, y0 + 15 * s, 10 * s, light(col, 0.72f));
        for (int e = -1; e <= 1; e += 2) for (int f = -1; f <= 1; f += 2) circ(c, x0 + e * 20 * s, y0 + f * 14 * s, 4 * s, col);
        line(c, x0 - 9 * s, y0 - 4 * s, x0 + 9 * s, y0 - 4 * s, 3 * s, 0x66FFFFFF);
        c.restore();
    }

    public void draw(Canvas c) {
        drawGoods(c);
        for (int i = 0; i < n; i++) {
            if (out[i] || safe[i] > 0 && (int) (safe[i] * 12) % 2 == 0) continue;
            float g = girth(i), q = swing[i] > 0 ? 1 - swing[i] / 0.42f : -1, bob = ground0[i] && Math.abs(vx[i]) > 40 ? Math.abs(sin(t * 15 + i)) * 7 : 0;
            if (ground0[i]) shadow(c, x[i], y[i] + 29, 30 * g);
            float yy = y[i] - bob - (g - 1) * 26, pa = q < 0 ? -40 * face[i] : (-120 + 210 * Math.min(1, q * 1.7f)) * face[i];
            float hx = x[i] + face[i] * (q < 0 ? 26 : 30 + 26 * sin(Math.min(1, q * 1.7f) * 3.14f)) * g, hy = yy + (q < 0 ? 4 : -34 + 54 * Math.min(1, q * 1.7f)) * g;
            if (q >= 0 && q < 0.6f) arc(c, x[i], yy, 74 * g, face[i] > 0 ? -80 : 180, 80, 10, 0x55FFFFFF);
            critter(c, i, x[i], yy, 29 * g, face[i] * 0.8f, 0, stun[i] > 0 ? DIZZY : q >= 0 ? ANGRY : CALM, ground0[i] ? 1 : 0.94f, ground0[i] ? 1 : 1.07f, stun[i] > 0 ? vx[i] * 0.06f : face[i] * (q >= 0 ? 14 : 4));
            pillow(c, hx, hy, pa, g, COL[i]);
            aura(c, i, x[i], yy, 29 * g);
            otext(c, Math.round(dmg[i]) + "%", x[i], yy - 62 * g, 19, mix(WHITE, 0xFFFF4040, clamp(dmg[i] / 110, 0, 1)));
            if (y[i] < 20) arrow(c, x[i], 74, 16, -1.571f, COL[i]);
        }
    }
}
