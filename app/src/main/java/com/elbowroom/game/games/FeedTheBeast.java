package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Lob dinner at a wandering monster. The gauge sweeps while you hold; it chews with its mouth shut. */
public class FeedTheBeast extends MiniGame {
    float x, y, gxx, gyy, shut, gulp;
    static final int M = 24;
    final float[] fx0 = new float[M], fy0 = new float[M], tx = new float[M], ty = new float[M], ft = new float[M];
    final int[] fo = new int[M], fk = new int[M];
    final float[] mx = new float[4], my = new float[4], cool = new float[4], goal = new float[4];
    float full, craveIn;
    /** What the beast would like right now, and what each player is holding. */
    int crave;
    final int[] hand = {0, 1, 2, 0};
    final float[] happy = new float[1];

    protected void init() {
        theme = Scene.JUNGLE;
        rushes = true;
        limit = 42;
        x = cx;
        y = cy;
        full = dist(0, 0, aw, ah) * 0.9f;
        for (int i = 0; i < n; i++) {
            mx[i] = spawnX(i, 0.9f);
            my[i] = spawnY(i, 0.86f);
            goal[i] = -1;
        }
        roam();
    }

    void roam() {
        gxx = cx + rr(-0.3f, 0.3f) * aw;
        gyy = cy + rr(-0.3f, 0.3f) * ah;
    }

    float gauge(int i) {
        float q = heldFor[i] * 0.95f % 2;
        return q < 1 ? q : 2 - q;
    }

    protected void release(int i) {
        if (cool[i] > 0) return;
        for (int k = 0; k < M; k++) if (ft[k] <= 0) {
            float d = 90 + gauge(i) * (full - 90), a = ang(x - mx[i], y - my[i]);
            fx0[k] = mx[i];
            fy0[k] = my[i];
            tx[k] = mx[i] + cos(a) * d;
            ty[k] = my[i] + sin(a) * d;
            ft[k] = 1;
            fo[k] = i;
            fk[k] = hand[i];
            hand[i] = (hand[i] + 1) % 3;
            break;
        }
        cool[i] = 0.35f;
        snd(Sfx.WHOOSH);
    }

    protected void bot(int i, float dt) {
        if (!held[i]) {
            if (cool[i] <= 0 && every(i, dt, 0.1f, 0.8f - sk[i] * 0.4f)) {
                btn(i, true);
                goal[i] = err(i, 0.13f);
            }
            return;
        }
        float lead = 0.55f, nx = x + clamp(gxx - x, -80, 80) * lead, ny = y + clamp(gyy - y, -80, 80) * lead;
        float need = (dist(nx, ny, mx[i], my[i]) - 90) / (full - 90) + goal[i];
        if (Math.abs(gauge(i) - need) < 0.03f && (shut < 0.4f || chance(0.2f)) || heldFor[i] > 3) btn(i, false);
    }

    protected void update(float dt) {
        shut -= dt;
        gulp -= dt;
        happy[0] -= dt;
        craveIn -= dt;
        if (craveIn < 0) {
            craveIn = rr(4, 6);
            crave = (crave + 1 + ri(2)) % 3;
            snd(Sfx.BUBBLE);
        }
        float d = dist(x, y, gxx, gyy), v = (85 + t * 2.4f) * dt;
        if (d < 12) roam();
        else {
            x += (gxx - x) / d * v;
            y += (gyy - y) / d * v;
        }
        if (shut < -3 && chance(dt * 0.35f)) {
            shut = rr(1, 1.8f);
            snd(Sfx.CHOMP);
        }
        for (int i = 0; i < n; i++) cool[i] -= dt;
        for (int k = 0; k < M; k++) {
            if (ft[k] <= 0) continue;
            ft[k] -= dt / 0.55f;
            if (ft[k] > 0) continue;
            float m = dist(tx[k], ty[k], x, y);
            if (m < 72 && shut <= 0) {
                boolean bull = m < 30;
                boolean nice = fk[k] == crave;
                gain(fo[k], (bull ? 3 : 1) * (nice ? 2 : 1), tx[k], ty[k] - 50);
                if (nice) {
                    happy[0] = 0.9f;
                    fx.stars(x, y - 40, 0xFFFF7F92, 6);
                }
                if (bull || nice) fx.say(x, y - 120, nice ? "DELICIOUS!" : "YUM!", 40, nice ? GOLD : WHITE);
                fx.shake = bull ? 8 : 3;
                gulp = 0.25f;
                snd(bull && nice ? Sfx.BURP : Sfx.CHOMP);
            } else {
                fx.burst(tx[k], ty[k], 0xFFFFC98C, 9, 200);
                snd(Sfx.SPLASH);
            }
        }
    }

    void food(Canvas c, float fx1, float fy1, float s, int k) {
        if (k == 0) {
            dot(c, fx1, fy1, 14 * s, 0xFFFF5F5A);
            line(c, fx1, fy1 - 13 * s, fx1 + 4 * s, fy1 - 21 * s, 4 * s, 0xFF7A5230);
            oval(c, fx1 + 10 * s, fy1 - 20 * s, 7 * s, 4 * s, 0xFF5FC46A);
        } else if (k == 1) {
            dot(c, fx1, fy1, 16 * s, 0xFFE8B06A);
            ring(c, fx1, fy1 - 1, 10 * s, 9 * s, 0xFFFF8FC8);
            circ(c, fx1, fy1, 5 * s, 0xFF7A4A28);
            for (int q = 0; q < 6; q++) circ(c, fx1 + cos(q * 1.05f) * 10 * s, fy1 - 1 + sin(q * 1.05f) * 10 * s, 1.8f * s, q % 2 == 0 ? WHITE : 0xFF5FD4FF);
        } else {
            float[] p = {fx1 - 17 * s, fy1 - 11 * s, fx1, fy1 - 15 * s, fx1 + 17 * s, fy1 - 11 * s, fx1, fy1 + 19 * s};
            opoly(c, 0xFFFFD04A, 6 * s, p, 4);
            gpoly(c, 0xFFFFE58A, 0xFFF0A52E, p, 4);
            line(c, fx1 - 15 * s, fy1 - 11 * s, fx1 + 15 * s, fy1 - 11 * s, 6 * s, 0xFFC98F55);
            circ(c, fx1 - 4 * s, fy1 - 3 * s, 4 * s, 0xFFE84A4A);
            circ(c, fx1 + 5 * s, fy1 + 1 * s, 3.4f * s, 0xFFE84A4A);
        }
    }

    public void draw(Canvas c) {
        shadow(c, x, y + 98, 130);
        for (int k = 0; k < 8; k++) {
            float a = k * 0.785f + 0.2f, w = sin(time * 4 + k) * 12;
            for (int q = 0; q < 5; q++) dot(c, x + cos(a) * (76 + q * 13) + w * q * 0.25f, y + sin(a) * (76 + q * 13), 19 - q * 2.4f, q % 2 == 0 ? 0xFF6A48C4 : 0xFF7A56D0);
        }
        float bo = sin(time * 3) * 2;
        dot(c, x, y, 100 + bo, 0xFF8A62E8);
        Scene.hide(c, x, y, 98 + bo, 98 + bo, false, 0xFF8A62E8);
        for (int k = 0; k < 7; k++) circ(c, x + cos(k * 0.9f + 2) * 74, y + sin(k * 0.9f + 2) * 74, 9 - k % 3 * 2, 0x55FFFFFF);
        for (int s = -1; s <= 1; s++) {
            dot(c, x + s * 48, y - 90 + Math.abs(s) * 16, 22, WHITE);
            float a = ang(cx - x + s * 9, cy - y + 1);
            circ(c, x + s * 48 + cos(a) * 7, y - 90 + Math.abs(s) * 16 + sin(a) * 7, 11, INK);
            circ(c, x + s * 48 + cos(a) * 7 - 4, y - 94 + Math.abs(s) * 16 + sin(a) * 7, 4, WHITE);
            if (happy[0] > 0) pie(c, x + s * 48, y - 90 + Math.abs(s) * 16, 23, 180, 180, 0xFF7A56D0);
        }
        if (shut > 0) {
            float w = sin(time * 26) * 7;
            line(c, x - 60, y + w, x + 60, y - w, 17, INK);
            for (int k = -2; k <= 2; k++) poly(c, WHITE, x + k * 22 - 7, y - w * k * 0.5f, x + k * 22 + 7, y - w * k * 0.5f, x + k * 22, y + 13 - w * k * 0.5f);
        } else {
            float r = 74 - (gulp > 0 ? 26 : 0);
            circ(c, x, y, r + 3, INK);
            gcirc(c, x, y, r - 5, 0xFF4A0F2E, 0xFFA82858);
            oval(c, x, y + r * 0.42f, r * 0.55f, r * 0.34f, 0xFFFF7FA8);
            oval(c, x - r * 0.12f, y + r * 0.34f, r * 0.26f, r * 0.1f, 0x77FFFFFF);
            for (int k = -2; k <= 2; k++) {
                float ty0 = y - r + 9 + Math.abs(k) * 6;
                poly(c, 0xFFFFFBEF, x + k * 23 - 11, ty0, x + k * 23 + 11, ty0, x + k * 23, ty0 + 25);
                poly(c, 0xFFFFFBEF, x + k * 23 - 9, 2 * y - ty0, x + k * 23 + 9, 2 * y - ty0, x + k * 23, 2 * y - ty0 - 17);
            }
        }
        // thought bubble with today's wish
        float bx = x + 122, by = y - 132;
        for (int k = 0; k < 3; k++) circ(c, x + 78 + k * 13, y - 92 - k * 10, 5 + k * 2.4f, 0xEEFFFFFF);
        glow(c, bx, by, 70, 0x88FFFFFF);
        circ(c, bx, by, 34, 0xFFFFFFFF);
        food(c, bx, by + 2, 1.15f + sin(time * 5) * 0.06f, crave);
        for (int i = 0; i < n; i++) {
            float a = ang(x - mx[i], y - my[i]);
            if (held[i]) {
                float g = 90 + gauge(i) * (full - 90);
                for (float q = 90; q < g; q += 34) dot(c, mx[i] + cos(a) * q, my[i] + sin(a) * q, 6, LIGHT[i]);
                ring(c, mx[i] + cos(a) * g, my[i] + sin(a) * g, 23, 10, INK);
                ring(c, mx[i] + cos(a) * g, my[i] + sin(a) * g, 23, 5, COL[i]);
            }
            float q = held[i] ? 0.12f : 0;
            shadow(c, mx[i], my[i] + 38, 40);
            critter(c, i, mx[i], my[i], 38, cos(a), sin(a), held[i] ? ANGRY : CALM, 1 + q, 1 - q, 0);
            if (held[i] || cool[i] <= 0) {
                if (hand[i] == crave) glow(c, mx[i] + cos(a) * 44, my[i] + sin(a) * 44, 40, 0xCCFFE27A);
                food(c, mx[i] + cos(a) * 44, my[i] + sin(a) * 44, 1, hand[i]);
            }
        }
        for (int k = 0; k < M; k++) if (ft[k] > 0) {
            float q = 1 - ft[k], z = sin(q * 3.14f), xx = fx0[k] + (tx[k] - fx0[k]) * q, yy = fy0[k] + (ty[k] - fy0[k]) * q;
            shadow(c, xx, yy, 17);
            c.save();
            c.rotate(q * 400, xx, yy - z * 100);
            food(c, xx, yy - z * 100, 1.1f + z * 0.6f, fk[k]);
            c.restore();
        }
    }
}
