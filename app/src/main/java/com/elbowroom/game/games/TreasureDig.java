package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Treasure lies hidden under the sand. Your radar glows when you are warm; lift your thumb to dig. */
public class TreasureDig extends MiniGame {
    static final int T0 = 7, HOLES = 34;
    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4], dig = new float[4], found = new float[4], wantX = new float[4], wantY = new float[4], beep = new float[4];
    final float[] tx = new float[T0], ty = new float[T0];
    /** 0 coins, 1 gem, 2 chest, 3 old boot. */
    final int[] tk = new int[T0], got = new int[4], goal = {-1, -1, -1, -1};
    final float[] hx = new float[HOLES], hy = new float[HOLES], hl = new float[HOLES];
    int hn;
    static final int[] PTS = {2, 4, 8, 0};
    static final float DIG = 0.55f;

    protected void init() {
        theme = Scene.DESERT;
        ground = Scene.SAND;
        goods = new int[]{FAST, TWICE};
        rushes = true;
        limit = 48;
        for (int i = 0; i < n; i++) {
            x[i] = spawnX(i, 0.7f);
            y[i] = spawnY(i, 0.6f);
        }
        for (int k = 0; k < T0; k++) hide(k);
    }

    void hide(int k) {
        for (int tries = 0; tries < 30; tries++) {
            tx[k] = ax + rr(0.07f, 0.93f) * aw;
            ty[k] = ay + rr(0.1f, 0.88f) * ah;
            boolean ok = true;
            for (int i = 0; i < n; i++) ok &= dist(tx[k], ty[k], x[i], y[i]) > 170;
            for (int q = 0; q < T0; q++) ok &= q == k || dist(tx[k], ty[k], tx[q], ty[q]) > 120;
            if (ok) break;
        }
        tk[k] = k == 0 ? 2 : k == 1 ? 3 : k < 4 ? 1 : 0;
    }

    /** Distance to the closest thing worth digging for. */
    float near(int i) {
        float b = 1e9f;
        for (int k = 0; k < T0; k++) b = Math.min(b, dist(x[i], y[i], tx[k], ty[k]));
        return b;
    }

    float heat(int i) { return clamp(1 - (near(i) - 24) / 210, 0, 1); }

    protected void release(int i) {
        if (dig[i] > 0) return;
        dig[i] = DIG;
        snd(Sfx.CHOP);
    }

    protected void bot(int i, float dt) {
        if (dig[i] > 0) return;
        if (!held[i]) btn(i, true);
        if (goal[i] < 0 || bt[i] < 0) {
            // A robot has a hunch about one of the nearer treasures, sharper when it is clever.
            int b = -1;
            float bd = 1e9f;
            for (int k = 0; k < T0; k++) {
                float d = dist(x[i], y[i], tx[k], ty[k]) * rr(0.6f, 1.5f);
                if (d < bd) {
                    bd = d;
                    b = k;
                }
            }
            goal[i] = b;
            float blur = 34 + (1 - sk[i]) * 150;
            wantX[i] = clamp(tx[b] + rr(-blur, blur), ax + 40, ax + aw - 40);
            wantY[i] = clamp(ty[b] + rr(-blur, blur), ay + 40, ay + ah - 50);
            bt[i] = 5;
        }
        bt[i] -= dt;
        float d = dist(x[i], y[i], wantX[i], wantY[i]), a = ang(wantX[i] - x[i], wantY[i] - y[i]), m = Math.min(1, d / 40 + 0.15f);
        stick(i, cos(a) * m, sin(a) * m);
        if (near(i) < 36 && chance(0.12f + sk[i] * 0.2f)) {
            btn(i, false);
            goal[i] = -1;
        } else if (d < 14) {
            // Follow the radar: pick a new spot closer to where it glows.
            int k = goal[i];
            float blur = Math.max(12, near(i) * (0.95f - sk[i] * 0.5f));
            wantX[i] = clamp(tx[k] + rr(-blur, blur), ax + 40, ax + aw - 40);
            wantY[i] = clamp(ty[k] + rr(-blur, blur), ay + 40, ay + ah - 50);
        }
    }

    protected void update(float dt) {
        goods(dt, x, y, 24);
        for (int k = 0; k < HOLES; k++) hl[k] -= dt;
        for (int i = 0; i < n; i++) {
            found[i] -= dt;
            if (dig[i] > 0) {
                dig[i] -= dt;
                if (chance(0.5f)) fx.burst(x[i], y[i] + 20, 0xFFE8C88A, 1, 220);
                vx[i] = vy[i] = 0;
                if (dig[i] <= 0) open(i);
                continue;
            }
            float k = Math.min(1, dt * 9);
            vx[i] += (sx[i] * 228 * pace(i) - vx[i]) * k;
            vy[i] += (sy[i] * 228 * pace(i) - vy[i]) * k;
            x[i] = clamp(x[i] + vx[i] * dt, ax + 28, ax + aw - 28);
            y[i] = clamp(y[i] + vy[i] * dt, ay + 34, ay + ah - 40);
            // The radar ticks faster the warmer it gets.
            beep[i] -= dt;
            float h = heat(i);
            if (h > 0.05f && beep[i] <= 0) {
                beep[i] = 0.9f - h * 0.76f;
                fx.wave(x[i], y[i], 34 + h * 46, mix(0xFF5FD4FF, 0xFFFF4F3D, h));
                if (human[i] && !mute) {
                    Sfx.play(Sfx.TICK, 0.5f + h * 0.5f, 0.8f + h * 0.7f);
                    if (h > 0.86f) Sfx.vibrate(12);
                }
            }
        }
    }

    void open(int i) {
        hn = (hn + 1) % HOLES;
        hx[hn] = x[i];
        hy[hn] = y[i] + 20;
        hl[hn] = 9;
        int b = -1;
        float bd = 44;
        for (int k = 0; k < T0; k++) {
            float d = dist(x[i], y[i], tx[k], ty[k]);
            if (d < bd) {
                bd = d;
                b = k;
            }
        }
        if (b < 0) {
            fx.say(x[i], y[i] - 44, "NOTHING", 22, 0xFFE8D8B0);
            snd(Sfx.LAND);
            return;
        }
        got[i] = tk[b];
        found[i] = 1.1f;
        if (tk[b] == 3) {
            fx.say(x[i], y[i] - 80, "OLD BOOT!", 26, 0xFFFFB8A0);
            snd(Sfx.BURP);
        } else {
            gain(i, PTS[tk[b]], x[i], y[i] - 80);
            snd(tk[b] == 2 ? Sfx.TILL : Sfx.BELL);
            if (tk[b] == 2) {
                fx.party(x[i], y[i], 20);
                fx.punch = 0.6f;
            }
        }
        for (int j = 0; j < n; j++) if (goal[j] == b) goal[j] = -1;
        hide(b);
    }

    void loot(Canvas c, int k, float x0, float y0) {
        glow(c, x0, y0, 54, 0xAAFFE27A);
        if (k == 0) for (int q = 0; q < 3; q++) dot(c, x0 - 12 + q * 12, y0 + (q == 1 ? -7 : 4), 11, GOLD);
        else if (k == 1) {
            float[] p = {x0 - 18, y0 - 5, x0 - 9, y0 - 16, x0 + 9, y0 - 16, x0 + 18, y0 - 5, x0, y0 + 18};
            opoly(c, 0xFFFF5FA8, 7, p, 5);
            gpoly(c, 0xFFFFC0DE, 0xFFD8307A, p, 5);
        } else if (k == 2) {
            obox(c, x0 - 25, y0 - 8, x0 + 25, y0 + 18, 4, 0xFF9A5F30);
            obox(c, x0 - 27, y0 - 23, x0 + 27, y0 - 6, 9, 0xFFB5723A);
            for (int q = -1; q <= 1; q++) circ(c, x0 + q * 13, y0 - 7, 6, GOLD);
        } else {
            obox(c, x0 - 13, y0 - 20, x0 + 5, y0 + 10, 5, 0xFF8B6B52);
            obox(c, x0 - 14, y0, x0 + 21, y0 + 14, 6, 0xFF8B6B52);
        }
    }

    public void draw(Canvas c) {
        for (int k = 0; k < HOLES; k++) if (hl[k] > 0) {
            float q = Math.min(1, hl[k]);
            oval(c, hx[k], hy[k], 30 * q, 15 * q, 0xFFF0D8A0);
            oval(c, hx[k], hy[k] + 1, 24 * q, 11 * q, 0xFF8A5F34);
            oval(c, hx[k], hy[k] + 3, 19 * q, 7 * q, 0xFF5A3A1E);
        }
        drawGoods(c);
        for (int i = 0; i < n; i++) {
            float h = heat(i), run = dist(0, 0, vx[i], vy[i]) > 60 ? Math.abs(sin(t * 14 + i)) * 6 : 0, dg = dig[i] > 0 ? sin((DIG - dig[i]) * 22) : 0;
            int col = mix(0xFF5FB4FF, 0xFFFF3A2E, h);
            if (h > 0) glow(c, x[i], y[i] + 10, 40 + h * 80, alpha(col, 0.2f + h * 0.7f));
            shadow(c, x[i], y[i] + 26, 28);
            critter(c, i, x[i], y[i] - run + Math.abs(dg) * 5, 28, sx[i], sy[i], found[i] > 0 ? got[i] == 3 ? DIZZY : HAPPY : dig[i] > 0 ? ANGRY : CALM, 1, 1, dg * 9);
            // spade
            float a = dig[i] > 0 ? 0.7f + dg * 0.9f : 2.5f, sx0 = x[i] + 26, sy0 = y[i] + 6 - run;
            c.save();
            c.rotate(a * 30 - 40, sx0, sy0);
            line(c, sx0, sy0 - 28, sx0, sy0 + 12, 8, INK);
            line(c, sx0, sy0 - 28, sx0, sy0 + 12, 4, 0xFFE2A25B);
            obox(c, sx0 - 9, sy0 + 10, sx0 + 9, sy0 + 30, 5, 0xFFC7D2E0);
            c.restore();
            // thermometer over the head
            obox(c, x[i] - 26, y[i] - 66, x[i] + 26, y[i] - 55, 5, 0xFF3A2558);
            if (h > 0.03f) gbox(c, x[i] - 24, y[i] - 64, x[i] - 24 + 48 * h, y[i] - 57, 3, light(col, 0.3f), col);
            if (found[i] > 0) loot(c, got[i], x[i], y[i] - 92 - (1.1f - found[i]) * 26);
            aura(c, i, x[i], y[i], 28);
        }
    }
}
