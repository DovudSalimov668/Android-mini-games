package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** A duel of ears and nerves: only a true HONK counts. */
public class Honk extends MiniGame {
    static final String[] FAKE = {"HONG!", "HOCK!", "BONK!", "HORK!", "CONK!", "HUNK!", "HONEY!", "QUACK!", "HOOK!", "MOO!", "BAA!", "WOOF!"};
    static final int[] CRY = {Sfx.SQUEAK, Sfx.SQUEAK, Sfx.BOING, Sfx.BURP, Sfx.BOING, Sfx.SQUEAK, Sfx.BUBBLE, Sfx.QUACK, Sfx.SQUEAK, Sfx.MOO, Sfx.BAA, Sfx.BARK};
    /** A golden goose now and then: this round pays double. */
    boolean gold;
    final boolean[] jumped = new boolean[4];
    final float[] react = new float[4];
    int round, given;
    String word;
    boolean real;
    float wait, shown, rest;
    int fakes;

    protected void init() {
        theme = Scene.DUSK;
        limit = 99;
        fresh();
    }

    void fresh() {
        round++;
        given = 0;
        fakes = ri(4);
        gold = round > 2 && chance(0.34f);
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
            int p = (given == 0 ? 3 : given == 1 ? 1 : 0) * (gold ? 2 : 1);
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
                int q = ri(FAKE.length);
                word = real ? "HONK!" : FAKE[q];
                snd(real ? Sfx.HONK : CRY[q]);
                if (real) fx.punch = 0.8f;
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

    protected void scenery(Canvas c) {
        super.scenery(c);
        // a farmyard with a barn and a round clearing
        glow(c, cx, 70, 320, 0x66FFD08A);
        float bx = cx, by = 190;
        obox(c, bx - 120, by - 96, bx + 120, by + 20, 4, 0xFFC94A4A);
        for (int k = 1; k < 16; k++) line(c, bx - 120 + k * 15, by - 92, bx - 120 + k * 15, by + 16, 2, 0x44401018);
        Scene.skin(c, Scene.WOOD, bx - 116, by - 92, bx + 116, by + 16, 2);
        float[] roof = {bx - 142, by - 92, bx - 90, by - 158, bx + 90, by - 158, bx + 142, by - 92};
        opoly(c, 0xFF6A4A52, 7, roof, 4);
        gpoly(c, 0xFF8F6A70, 0xFF553A44, roof, 4);
        for (int k = 0; k < 5; k++) for (int q = 0; q < 20 - k * 2; q++) arc(c, bx - 118 + k * 12 + q * 12.4f, by - 98 - k * 13, 6, 0, 180, 2, 0x66301820);
        obox(c, bx - 40, by - 62, bx + 40, by + 20, 3, 0xFFF1E3D0);
        line(c, bx - 36, by - 58, bx + 36, by + 14, 8, 0xFFC94A4A);
        line(c, bx + 36, by - 58, bx - 36, by + 14, 8, 0xFFC94A4A);
        for (float x = 150; x < W - 140; x += 62) if (Math.abs(x - cx) > 150) {
            obox(c, x - 6, by - 26, x + 6, by + 26, 3, 0xFFD9A36A);
            obox(c, x, by - 14, x + 62, by - 4, 2, 0xFFD9A36A);
            obox(c, x, by + 6, x + 62, by + 16, 2, 0xFFD9A36A);
        }
        oval(c, cx, cy + 118, 330, 118, 0x55402010);
        oval(c, cx, cy + 110, 320, 110, 0xFFD8A868);
        oval(c, cx - 20, cy + 98, 270, 84, 0xFFE6BC80);
        java.util.Random r = new java.util.Random(12);
        for (int k = 0; k < 320; k++) {
            // straw and grit on the trodden earth
            float a = r.nextFloat() * 6.283f, d = (float) Math.sqrt(r.nextFloat()) * 0.97f, x = cx + cos(a) * 316 * d, y = cy + 110 + sin(a) * 106 * d, t0 = r.nextFloat() * 3.1f;
            if (k % 3 == 0) line(c, x, y, x + cos(t0) * 9, y + sin(t0) * 5, 1.8f, k % 2 == 0 ? 0xAAFFF0B0 : 0x88B07A30);
            else circ(c, x, y, 1 + r.nextFloat() * 2, k % 2 == 0 ? 0x66905820 : 0x66FFE9C0);
        }
        for (int i = 0; i < n; i++) oval(c, spawnX(i, 0.72f), spawnY(i, 0.5f) + 46, 74, 26, alpha(COL[i], 0.55f));
    }

    public void draw(Canvas c) {
        boolean open = word != null;
        float sq = open ? Math.max(0, 1 - shown * 4) * 0.2f : sin(time * 3) * 0.02f;
        if (gold) glow(c, cx, cy + 20, 260, 0xAAFFE27A);
        shadow(c, cx - 30, cy + 128, 130);
        c.save();
        c.scale(1 - sq, 1 + sq, cx, cy + 130);
        goose(c, cx - 20, cy + 40, 110, 1, open);
        if (gold) {
            wear(c, 1, cx + 42, cy - 98, 46);
        }
        c.restore();
        if (open && shown < 0.4f) for (int k = 0; k < 3; k++) arc(c, cx + 110, cy - 64, 40 + k * 30 + shown * 160, -38, 76, 9 - k * 2, alpha(WHITE, 1 - shown * 2.5f));
        if (word != null) banner(c, word, ay + 62, 84 + 26 * Math.max(0, 1 - shown * 8), real ? 0xFFFF5D5D : WHITE);
        else if (rest <= 0) banner(c, round + " / 7", ay + 62, 34, gold ? GOLD : 0xFFFFE9C0);
        for (int i = 0; i < n; i++) {
            float x = spawnX(i, 0.72f), y = spawnY(i, 0.5f), q = react[i] > 0 && rest <= 0 ? 0.12f : 0;
            shadow(c, x, y + 44, 46);
            critter(c, i, x, y, 44, clamp((cx - x) / 200, -1, 1), clamp((cy - y) / 200, -1, 1), jumped[i] ? DIZZY : react[i] > 0 ? HAPPY : ANGRY, 1 + q, 1 - q, 0);
            if (react[i] > 0) otext(c, Tr.f("# ms", Math.round(react[i] * 1000)), x, y + 74, 24, WHITE);
            if (jumped[i]) otext(c, "TOO SOON", x, y + 74, 24, 0xFFFF8080);
        }
    }
}
