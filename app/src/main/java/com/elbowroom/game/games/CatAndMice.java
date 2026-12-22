package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Everyone gets a turn as the cat. Mice hold to nibble; the cat has one paw and no patience. */
public class CatAndMice extends MiniGame {
    int cat = -1;
    float left, paw, slam = -1, pdir = 1, intro;
    final float[] nib = new float[4], stun = new float[4], up = new float[4], bold = new float[4];
    static final float TURN = 9;

    protected void init() {
        limit = 99;
        next();
    }

    void next() {
        cat++;
        if (cat >= n) {
            finish();
            return;
        }
        left = TURN;
        intro = 1.2f;
        slam = -1;
        paw = 0.5f;
        for (int i = 0; i < n; i++) {
            stun[i] = 0;
            held[i] = false;
        }
        snd(Sfx.BELL);
    }

    /** Horizontal place of mouse i, 0..1. */
    float hole(int i) {
        int k = (i - cat - 1 + n * 2) % n;
        return n == 2 ? 0.5f : (k + 0.5f) / (n - 1);
    }

    protected void press(int i) {
        if (intro > 0) return;
        if (i == cat && slam < 0) {
            slam = 0;
            snd(Sfx.WHOOSH);
        }
    }

    protected void bot(int i, float dt) {
        if (intro > 0) return;
        if (i == cat) {
            if (slam >= 0 || !every(i, dt, 0.05f, 0.16f)) return;
            for (int j = 0; j < n; j++)
                if (j != cat && stun[j] <= 0 && up[j] > 0.5f && Math.abs(hole(j) - paw - pdir * 0.12f * (1 - sk[i])) < 0.085f && chance(0.2f + sk[i] * 0.6f)) {
                    botTap(i);
                    return;
                }
            return;
        }
        if (stun[i] > 0) {
            btn(i, false);
            return;
        }
        float d = (hole(i) - paw) * pdir;
        boolean near = slam < 0 && d > -0.1f && d < bold[i];
        if (near) btn(i, false);
        else if (!held[i] && every(i, dt, 0.05f, 0.5f)) {
            btn(i, true);
            bold[i] = 0.21f + rr(-0.24f, 0.2f) * (1.05f - sk[i]);
        }
    }

    protected void update(float dt) {
        if (intro > 0) {
            intro -= dt;
            return;
        }
        left -= dt;
        if (slam >= 0) {
            float b = slam;
            slam += dt;
            if (b < 0.13f && slam >= 0.13f) {
                fx.shake = 12;
                snd(Sfx.HIT);
                boolean hit = false;
                for (int i = 0; i < n; i++) if (i != cat && up[i] > 0.4f && stun[i] <= 0 && Math.abs(hole(i) - paw) < 0.105f) {
                    stun[i] = 2;
                    held[i] = false;
                    gain(cat, 4, xx(hole(i)), cy - 60);
                    fx.burst(xx(hole(i)), cy + 90, WHITE, 16, 320);
                    hit = true;
                }
                if (!hit) fx.say(xx(paw), cy - 20, "MISS", 30, WHITE);
            }
            if (slam > 0.62f) slam = -1;
        } else {
            paw += pdir * (0.52f + (TURN - left) * 0.03f) * dt;
            if (paw > 0.97f) pdir = -1;
            if (paw < 0.03f) pdir = 1;
        }
        for (int i = 0; i < n; i++) {
            if (i == cat) continue;
            stun[i] -= dt;
            boolean u = held[i] && stun[i] <= 0;
            up[i] = clamp(up[i] + (u ? 9 : -13) * dt, 0, 1);
            if (up[i] > 0.9f) {
                nib[i] += dt;
                if (nib[i] > 0.62f) {
                    nib[i] = 0;
                    gain(i, 1, xx(hole(i)) + rr(-20, 20), cy + 20);
                }
            }
        }
        if (left <= 0) next();
    }

    float xx(float k) {
        return ax + 70 + k * (aw - 140);
    }

    public void draw(Canvas c) {
        int k = Math.min(cat, n - 1);
        bg(c, W, H, 0xFFF3B27A);
        for (int q = 0; q < 14; q++) rect(c, q * W / 13 - 20, -80, q * W / 13 + 24, cy + 70, 0xFFF7BF8C);
        rect(c, -80, cy + 70, W + 80, H + 80, 0xFFA8623C);
        rect(c, -80, cy + 70, W + 80, cy + 84, INK);
        for (int i = 0; i < n; i++) {
            if (i == k) continue;
            float x = xx(hole(i)), y = cy + 150;
            float[] ch = {x + 40, y + 26, x + 116, y + 26, x + 116, y - 22};
            opoly(c, GOLD, 7, ch, 3);
            circ(c, x + 98, y + 6, 7, 0xFFD9A017);
            circ(c, x + 72, y + 16, 5, 0xFFD9A017);
            oval(c, x, y + 26, 62, 24, INK);
            c.save();
            c.clipRect(x - 80, 0, x + 80, y + 28);
            float yy = y + 60 - up[i] * 72;
            for (int s = -1; s <= 1; s += 2) dot(c, x + s * 34, yy - 34, 19, LIGHT[i]);
            critter(c, i, x, yy, 38, clamp((xx(paw) - x) / 200, -1, 1), -0.6f, stun[i] > 0 ? DIZZY : up[i] > 0.9f ? HAPPY : SCARED);
            c.restore();
            if (stun[i] > 0) for (int s = 0; s < 3; s++) Art.star(c, x + cos(time * 5 + s * 2.1f) * 40, y - 14 + sin(time * 5 + s * 2.1f) * 12, 11, 0, GOLD);
        }
        if (cat >= n) return;
        float px0 = xx(paw), drop = slam < 0 ? 0 : slam < 0.13f ? slam / 0.13f : slam < 0.35f ? 1 : Math.max(0, 1 - (slam - 0.35f) / 0.27f);
        float py0 = ay + 120 + drop * (cy + 116 - ay - 120);
        shadow(c, px0, cy + 176, 66);
        line(c, px0, -40, px0, py0, 74, INK);
        line(c, px0, -40, px0, py0, 64, COL[k]);
        for (float s = ay + 10; s < py0 - 60; s += 54) line(c, px0 - 25, s, px0 + 25, s, 13, DARK[k]);
        dot(c, px0, py0, 56, LIGHT[k]);
        circ(c, px0, py0 + 10, 22, 0xFFFF9BB5);
        for (int s = -1; s <= 1; s++) circ(c, px0 + s * 26, py0 - 24 + Math.abs(s) * 7, 11, 0xFFFF9BB5);
        if (intro > 0) banner(c, NAME[k] + " IS THE CAT!", cy - 60, 66, COL[k]);
        else {
            box(c, cx - 150, ay + ah - 20, cx + 150, ay + ah - 8, 6, 0x55000000);
            box(c, cx - 150, ay + ah - 20, cx - 150 + 300 * left / TURN, ay + ah - 8, 6, WHITE);
        }
    }
}
