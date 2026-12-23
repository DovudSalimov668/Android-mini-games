package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Ten friends, one impostor. Spot it before the others do. */
public class OddOneOut extends PadGame {
    Look base = Look.of[0], other = base;
    boolean gold;
    int md, odd, kind, round, order;
    float lkx, lky, rest = 0.6f, age;
    final float[] ice = new float[4];
    final int[] got = new int[4];
    final float[] think = new float[4];

    protected void init() {
        theme = Scene.FAIR;
        limit = 74;
        paper = 0xFFE8F0FF;
        desk = 0xFF3D4F9A;
        round = 0;
    }

    void fresh() {
        round++;
        gold = round == 5 || round == 9;
        base = Look.random(rnd, Look.HATS, Look.EXTRAS);
        if (base.hat == 0) base.hat = 1 + ri(Look.HATS - 1);
        other = base.copy();
        md = ri(5) == 0 ? HAPPY : CALM;
        odd = ri(10);
        kind = ri(8);
        if (kind == 0) other.color = (base.color + 2 + ri(Look.PAINT.length - 4)) % Look.PAINT.length;
        if (kind == 3) other.hat = 1 + (base.hat + ri(Look.HATS - 2)) % (Look.HATS - 1);
        if (kind == 4) other.animal = (base.animal + 1 + ri(Look.ANIMALS - 1)) % Look.ANIMALS;
        if (kind == 5) other.extra = (base.extra + 1 + ri(Look.EXTRAS - 1)) % Look.EXTRAS;
        if (kind == 6) other.wear = (base.wear + 1 + ri(Look.WEARS - 1)) % Look.WEARS;
        // Dark glasses would hide which way everybody looks.
        if (kind == 2 || kind == 1) base.eyes = other.eyes = base.extra = other.extra = 0;
        if (base.hat == 26) base.hat = other.hat = 22;
        float a = rr(0, 6.28f);
        lkx = cos(a);
        lky = sin(a);
        if (kind == 2) md = CALM;
        age = order = 0;
        for (int i = 0; i < n; i++) {
            got[i] = 0;
            ice[i] = 0;
            think[i] = rr(0.9f, 2.2f) + (1 - sk[i]) * rr(0.3f, 3.4f);
        }
        snd(gold ? Sfx.GONG : Sfx.CARD);
    }

    float bx(int k) { return L + 48 + k % 5 * 95; }

    float by(int k) { return 104 + k / 5 * 158; }

    @Override
    protected void down(int i, float x, float y) {
        if (rest > 0 || got[i] != 0 || ice[i] > 0) return;
        for (int k = 0; k < 10; k++) if (Math.abs(x - bx(k)) < 47 && Math.abs(y - by(k)) < 76) {
            if (k == odd) {
                got[i] = 1;
                int p = Math.max(1, 3 - order++) * (gold ? 2 : 1);
                point(i, p, bx(k), by(k) - 30, "+" + p);
                pop(i, bx(k), by(k), COL[i], 14);
            } else {
                ice[i] = 1.6f;
                snd(Sfx.BUZZ);
            }
            return;
        }
    }

    protected void bot(int i, float dt) {
        if (rest > 0 || got[i] != 0 || ice[i] > 0 || age < think[i]) return;
        int k = chance(0.5f + sk[i] * 0.5f) ? odd : ri(10);
        down(i, bx(k), by(k));
        think[i] = age + rr(0.4f, 1.2f);
    }

    protected void update(float dt) {
        if (rest > 0) {
            rest -= dt;
            if (rest <= 0) {
                if (round >= 9) finish();
                else fresh();
            }
            return;
        }
        age += dt;
        boolean all = true;
        for (int i = 0; i < n; i++) {
            ice[i] -= dt;
            all &= got[i] != 0;
        }
        if (all || age > 7) rest = 1.1f;
    }

    @Override
    protected int mood(int i) {
        return ice[i] > 0 ? DIZZY : got[i] != 0 ? HAPPY : CALM;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -90, 1100, 430, 0, 0xFFCFE2FF, 0xFF9FB8F0);
        for (int r = 0; r < 2; r++) {
            float y = 146 + r * 158;
            obox(c, L - 8, y, 1100, y + 20, 5, 0xFFC98F55);
            gbox(c, L - 8, y + 20, 1100, y + 32, 0, 0x55203050, 0x00203050);
        }
        for (int k = 0; k < 10; k++) glow(c, bx(k), by(k), 56, 0x55FFFFFF);
    }

    protected void panel(Canvas c, int i) {
        if (round == 0) {
            otext(c, "FIND THE ODD ONE", MX, MY, fit("FIND THE ODD ONE", 40, 440), WHITE);
            return;
        }
        if (gold) for (int k = 0; k < 6; k++) star(c, L + 40 + k * 78, 166, 9, time * 2 + k, GOLD);
        for (int k = 0; k < 10; k++) {
            boolean o = k == odd, shown = o && (rest > 0 || got[i] != 0);
            float q = o && kind == 2 ? -1 : 1, in = clamp(age * 5 - k * 0.12f, 0, 1), hop = shown ? Math.abs(sin(time * 9)) * 10 : 0, r = 31 * in;
            if (in <= 0) continue;
            if (shown) glow(c, bx(k), by(k), 74, 0xFFFFE27A);
            Look.draw(c, o ? other : base, bx(k), by(k) + 10 - hop, o && kind == 7 ? r * 0.8f : r, lkx * q, lky * q, o && kind == 1 ? md == CALM ? ANGRY : CALM : md);
        }
        if (ice[i] > 0) {
            box(c, L - 8, T, R + 4, B, 18, 0xAABFE4FF);
            for (int k = 0; k < 6; k++) star(c, L + 40 + k * 80, 60 + k % 2 * 210, 22, k, 0xAAFFFFFF);
            otext(c, "FROZEN", MX, MY, 54, WHITE);
        }
    }
}
