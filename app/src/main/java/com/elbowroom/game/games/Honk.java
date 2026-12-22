package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** A duel of ears and nerves: only a true HONK counts. */
public class Honk extends MiniGame {
    static final String[] FAKE = {"HONG!", "HOCK!", "BONK!", "HORK!", "CONK!", "HUNK!", "HONEY!", "QUACK!", "HOOK!"};
    final boolean[] jumped = new boolean[4];
    final float[] react = new float[4];
    int round, given;
    String word;
    boolean real;
    float wait, shown, rest;
    int fakes;

    protected void init() {
        limit = 99;
        fresh();
    }

    void fresh() {
        round++;
        given = 0;
        fakes = ri(4);
        wait = rr(1.0f, 2.6f);
        word = null;
        real = false;
        rest = 0;
        for (int i = 0; i < n; i++) {
            jumped[i] = false;
            react[i] = 0;
        }
    }

    protected void press(int i) {
        if (rest > 0 || jumped[i] || react[i] > 0) return;
        float x = spawnX(i, 0.72f), y = spawnY(i, 0.5f);
        if (real) {
            react[i] = Math.max(0.01f, shown);
            int p = given == 0 ? 3 : given == 1 ? 1 : 0;
            given++;
            if (p > 0) gain(i, p, x, y);
        } else {
            jumped[i] = true;
            gain(i, -1, x, y);
        }
    }

    protected void bot(int i, float dt) {
        if (word == null || jumped[i] || react[i] > 0 || rest > 0) return;
        if (bt[i] > 5) bt[i] = rr(0.24f, 0.36f) + (1 - sk[i]) * rr(0.05f, 0.5f);
        if (real) {
            if (shown > bt[i]) {
                botTap(i);
                bt[i] = 9;
            }
        } else if (chance((1 - sk[i]) * 0.006f)) botTap(i);
    }

    protected void update(float dt) {
        if (rest > 0) {
            rest -= dt;
            if (rest <= 0) {
                if (round >= 7) finish();
                else fresh();
            }
            return;
        }
        if (word == null) {
            wait -= dt;
            if (wait <= 0) {
                shown = 0;
                for (int i = 0; i < n; i++) bt[i] = 9;
                real = fakes-- <= 0;
                word = real ? "HONK!" : FAKE[ri(FAKE.length)];
                snd(real ? Sfx.HONK : chance(0.5f) ? Sfx.MOO : Sfx.SQUEAK);
                fx.shake = real ? 14 : 6;
            }
        } else {
            shown += dt;
            boolean all = true;
            for (int i = 0; i < n; i++) all &= jumped[i] || react[i] > 0;
            if (real && (all || shown > 1.6f)) rest = 1.1f;
            else if (!real && shown > 0.85f) {
                word = null;
                wait = rr(0.4f, 1.9f);
                if (all) rest = 0.8f;
            }
        }
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFFF7D488);
        rays(c, cx, cy, W * 0.75f, time * 6, 0xFFF3C96F);
        rect(c, -80, cy + 120, W + 80, H + 80, 0xFFD89A55);
        goose(c, cx - 20, cy + 40, word != null ? 118 : 104, 1, word != null);
        if (word != null) {
            float s = 74 + 20 * Math.max(0, 1 - shown * 8);
            otext(c, word, cx, ay + 62, s, real ? 0xFFFF5D5D : WHITE);
        } else if (rest <= 0) text(c, "... " + round + " / 7 ...", cx, ay + 62, 34, 0xFF9A6A30);
        for (int i = 0; i < n; i++) {
            float x = spawnX(i, 0.72f), y = spawnY(i, 0.5f);
            shadow(c, x, y + 44, 42);
            critter(c, i, x, y, 42, clamp((cx - x) / 200, -1, 1), clamp((cy - y) / 200, -1, 1), jumped[i] ? DIZZY : react[i] > 0 ? HAPPY : ANGRY);
            if (react[i] > 0) otext(c, Math.round(react[i] * 1000) + " ms", x, y + 70, 24, WHITE);
            if (jumped[i]) otext(c, "TOO SOON", x, y + 70, 24, 0xFFFF8080);
        }
    }
}
