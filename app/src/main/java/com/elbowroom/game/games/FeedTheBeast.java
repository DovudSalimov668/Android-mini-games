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
    float full;

    protected void init() {
        limit = 40;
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
            fk[k] = ri(3);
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
                gain(fo[k], bull ? 3 : 1, tx[k], ty[k] - 50);
                if (bull) fx.say(x, y - 110, "YUM!", 40, WHITE);
                gulp = 0.25f;
                snd(Sfx.CHOMP);
            } else {
                fx.burst(tx[k], ty[k], 0xFFFFC98C, 9, 200);
                snd(Sfx.SPLASH);
            }
        }
    }

    void food(Canvas c, float fx1, float fy1, float s, int k) {
        if (k == 0) {
            dot(c, fx1, fy1, 13 * s, 0xFFF0585A);
            line(c, fx1, fy1 - 12 * s, fx1 + 5 * s, fy1 - 20 * s, 4, 0xFF4E9B57);
        } else if (k == 1) {
            dot(c, fx1, fy1, 14 * s, 0xFFFF9BD2);
            circ(c, fx1, fy1, 5 * s, INK);
        } else {
            float[] p = {fx1 - 15 * s, fy1 - 10 * s, fx1 + 15 * s, fy1 - 10 * s, fx1, fy1 + 17 * s};
            opoly(c, 0xFFFFC93C, 6, p, 3);
            circ(c, fx1 - 3 * s, fy1 - 3 * s, 4 * s, 0xFFF0585A);
        }
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFFB9A3E8);
        dots(c, W, H, 100, 22, 0xFFAF97E2);
        for (int k = 0; k < 7; k++) {
            float a = k * 0.9f + 0.2f, w = sin(time * 4 + k) * 10;
            line(c, x + cos(a) * 80, y + sin(a) * 80, x + cos(a) * 122 + w, y + sin(a) * 122, 30, INK);
            line(c, x + cos(a) * 80, y + sin(a) * 80, x + cos(a) * 122 + w, y + sin(a) * 122, 21, 0xFF5B3FA8);
        }
        dot(c, x, y, 98, 0xFF7A56D0);
        for (int s = -1; s <= 1; s++) {
            dot(c, x + s * 46, y - 88 + Math.abs(s) * 14, 20, WHITE);
            float a = ang(cx - x + s * 9, cy - y + 1);
            circ(c, x + s * 46 + cos(a) * 6, y - 88 + Math.abs(s) * 14 + sin(a) * 6, 10, INK);
        }
        if (shut > 0) {
            float w = sin(time * 26) * 7;
            line(c, x - 58, y + w, x + 58, y - w, 13, INK);
        } else {
            float r = 72 - (gulp > 0 ? 26 : 0);
            circ(c, x, y, r, INK);
            circ(c, x, y, r - 7, 0xFF8E1F4F);
            circ(c, x, y + 12, Math.max(4, r - 36), 0xFFFF7FA8);
            for (int k = -2; k <= 2; k++) poly(c, WHITE, x + k * 22 - 9, y - r + 10 + Math.abs(k) * 5, x + k * 22 + 9, y - r + 10 + Math.abs(k) * 5, x + k * 22, y - r + 28 + Math.abs(k) * 5);
        }
        for (int i = 0; i < n; i++) {
            float a = ang(x - mx[i], y - my[i]);
            if (held[i]) {
                float g = 90 + gauge(i) * (full - 90);
                for (float q = 90; q < g; q += 34) circ(c, mx[i] + cos(a) * q, my[i] + sin(a) * q, 6, WHITE);
                ring(c, mx[i] + cos(a) * g, my[i] + sin(a) * g, 21, 8, INK);
                ring(c, mx[i] + cos(a) * g, my[i] + sin(a) * g, 21, 4, COL[i]);
            }
            critter(c, i, mx[i], my[i], 36, cos(a), sin(a), held[i] ? ANGRY : CALM);
            if (held[i] || cool[i] <= 0) food(c, mx[i] + cos(a) * 40, my[i] + sin(a) * 40, 0.8f, i % 3);
        }
        for (int k = 0; k < M; k++) if (ft[k] > 0) {
            float q = 1 - ft[k], z = sin(q * 3.14f);
            float xx = fx0[k] + (tx[k] - fx0[k]) * q, yy = fy0[k] + (ty[k] - fy0[k]) * q;
            shadow(c, xx, yy, 14);
            food(c, xx, yy - z * 90, 1 + z * 0.6f, fk[k]);
        }
    }
}
