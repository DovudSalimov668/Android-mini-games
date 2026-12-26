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
    /** Mouse whose cheese is golden for the moment, or -1. */
    int gold = -1;
    float goldIn = 2;
    final float[] sq = new float[4];

    protected void init() {
        theme = Scene.ROOM;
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
        snd(Sfx.MEOW);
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
        goldIn -= dt;
        if (goldIn < 0) {
            goldIn = gold < 0 ? rr(1.6f, 2.4f) : rr(1.2f, 2);
            do gold = gold < 0 ? ri(n) : -1; while (gold == cat);
            if (gold >= 0) snd(Sfx.BELL);
        }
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
                    snd(Sfx.SQUEAK);
                    fx.punch = 0.7f;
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
                    gain(i, i == gold ? 3 : 1, xx(hole(i)) + rr(-20, 20), cy + 20);
                    snd(Sfx.CHOMP);
                    fx.burst(xx(hole(i)) + 60, cy + 150, GOLD, 4, 150);
                }
            }
        }
        if (left <= 0) next();
    }

    float xx(float k) {
        return ax + 70 + k * (aw - 140);
    }

    protected void scenery(Canvas c) {
        for (int q = 0; q < 26; q++) gbox(c, q * W / 24 - 20, -20, q * W / 24 + W / 48 - 20, cy + 84, 0, 0xFFFFD9A8, 0xFFF0B27C);
        for (int q = 0; q < 26; q++) gbox(c, q * W / 24 - 20 + W / 48, -20, q * W / 24 + W / 24 - 20, cy + 84, 0, 0xFFFFE6C0, 0xFFF6C492);
        // wallpaper: small flowers between the stripes
        for (int q = 0; q < 25; q++) for (int k = 0; k < 7; k++) Scene.flower(c, q * W / 24 - 5, 44 + k * 62 + q % 2 * 31, 0.62f, q % 2 == 0 ? 0xFFFFA8B8 : 0xFFFFFFFF);
        for (int s = -1; s <= 1; s += 2) {
            float x = cx + s * W * 0.27f;
            obox(c, x - 74, 96, x + 74, 214, 6, 0xFFB5723A);
            gbox(c, x - 62, 108, x + 62, 202, 3, 0xFF9ADBFF, 0xFFDDF3FF);
            if (s < 0) Scene.tree(c, x, 200, 0.7f, 0xFF4FA850);
            else goose(c, x, 170, 34, -1, false);
        }
        gbox(c, -20, cy + 70, W + 20, cy + 104, 0, 0xFFFFFFFF, 0xFFCFC2B8);
        c.save();
        c.clipRect(-20, cy + 100, W + 20, H + 20);
        c.translate(0, cy + 100);
        Scene.paint(c, Scene.ROOM, W, H - cy - 60, 6);
        c.restore();
        gbox(c, -20, cy + 100, W + 20, cy + 132, 0, 0x66201000, 0x00201000);
    }

    public void draw(Canvas c) {
        int k = Math.min(cat, n - 1);
        for (int i = 0; i < n; i++) {
            if (i == k) continue;
            float x = xx(hole(i)), y = cy + 160;
            boolean au = i == gold;
            if (au) glow(c, x + 80, y, 110, 0xCCFFE27A);
            shadow(c, x + 82, y + 28, 52);
            float[] ch = {x + 40, y + 28, x + 122, y + 28, x + 122, y - 26};
            int cc = au ? 0xFFFFE27A : 0xFFFFC23A;
            opoly(c, cc, 8, ch, 3);
            gpoly(c, light(cc, 0.4f), shade(cc, 0.12f), ch, 3);
            circ(c, x + 102, y + 6, 8, shade(cc, 0.28f));
            circ(c, x + 74, y + 17, 5.5f, shade(cc, 0.28f));
            if (au) star(c, x + 108, y - 30, 13, time * 2, WHITE);
            oval(c, x, y + 28, 70, 28, 0xFF6A3A1C);
            oval(c, x, y + 26, 63, 23, 0xFF1E0E08);
            c.save();
            c.clipRect(x - 90, 0, x + 90, y + 32);
            float yy = y + 66 - up[i] * 78;
            for (int s = -1; s <= 1; s += 2) {
                dot(c, x + s * 36, yy - 36, 21, COL[i]);
                circ(c, x + s * 36, yy - 35, 13, 0xFFFFB3C2);
            }
            float ch0 = up[i] > 0.9f ? sin(time * 22) * 0.05f : 0;
            critter(c, i, x, yy, 40, clamp((xx(paw) - x) / 200, -1, 1), -0.6f, stun[i] > 0 ? DIZZY : up[i] > 0.9f ? HAPPY : SCARED, 1 + ch0, 1 - ch0, 0);
            c.restore();
            arc(c, x, y + 26, 63, 20, 140, 6, 0xFFA8683C);
            if (stun[i] > 0) for (int s = 0; s < 3; s++) star(c, x + cos(time * 5 + s * 2.1f) * 46, y - 22 + sin(time * 5 + s * 2.1f) * 12, 12, 0, GOLD);
        }
        if (cat >= n) return;
        float px0 = xx(paw), drop = slam < 0 ? 0 : slam < 0.13f ? slam / 0.13f : slam < 0.35f ? 1 : Math.max(0, 1 - (slam - 0.35f) / 0.27f);
        float py0 = ay + 120 + drop * (cy + 122 - ay - 120) + (slam < 0 ? sin(time * 4) * 6 : 0), sw = slam < 0 ? pdir * 10 : 0;
        shadow(c, px0, cy + 186, 60 + drop * 26);
        line(c, px0 - sw, -40, px0, py0, 82, edge(COL[k]));
        line(c, px0 - sw, -40, px0, py0, 72, COL[k]);
        line(c, px0 - sw - 18, -40, px0 - 18, py0, 12, light(COL[k], 0.35f));
        for (float s = ay + 10; s < py0 - 60; s += 54) line(c, px0 - 28, s, px0 + 28, s, 14, DARK[k]);
        c.save();
        c.scale(1 + (slam > 0.13f && slam < 0.35f ? 0.16f : 0), 1 - (slam > 0.13f && slam < 0.35f ? 0.14f : 0), px0, py0 + 50);
        dot(c, px0, py0, 62, LIGHT[k]);
        dot(c, px0, py0 + 13, 24, 0xFFFF9BB5);
        for (int s = -1; s <= 1; s++) dot(c, px0 + s * 29, py0 - 25 + Math.abs(s) * 8, 13, 0xFFFF9BB5);
        if (slam >= 0) for (int s = -1; s <= 1; s++) poly(c, WHITE, px0 + s * 29 - 6, py0 - 38 + Math.abs(s) * 8, px0 + s * 29 + 6, py0 - 38 + Math.abs(s) * 8, px0 + s * 29, py0 - 58 + Math.abs(s) * 8);
        c.restore();
        if (intro > 0) banner(c, Tr.f("# IS THE CAT!", NAME[k]), cy - 60, 70, COL[k]);
        else {
            obox(c, cx - 156, ay + ah - 24, cx + 156, ay + ah - 6, 9, 0xFF4A2A18);
            gbox(c, cx - 152, ay + ah - 21, cx - 152 + 304 * left / TURN, ay + ah - 9, 6, WHITE, COL[k]);
        }
    }
}
