package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** The lizard makes a claim. Press only if it is true. */
public class LiarLizard extends MiniGame {
    static final String[] CN = {"RED", "BLUE", "GREEN", "YELLOW", "PINK"};
    static final int[] CC = {0xFFF0484E, 0xFF2F8BFF, 0xFF35B863, 0xFFF5B51E, 0xFFFF7FC0};
    static final String[] SN = {"CIRCLE", "SQUARE", "STAR", "HEART", "TRIANGLE"};
    static final String[] TRUE_FACT = {"COWS SAY MOO", "ICE IS COLD", "FISH CAN SWIM", "LEMONS ARE SOUR", "FIRE IS HOT", "A WEEK HAS 7 DAYS", "SPIDERS HAVE 8 LEGS"};
    static final String[] LIES = {"COWS SAY QUACK", "ICE IS HOT", "FISH CAN KNIT", "LEMONS ARE BLUE", "THE MOON IS CHEESE", "A WEEK HAS 9 DAYS", "SPIDERS HAVE 3 LEGS"};
    int kind, shape, ink;
    String claim = "";
    boolean truth;
    float age = -1, life = 2, gap = 0.8f, blink;
    int order;
    final boolean[] used = new boolean[4], wrong = new boolean[4];
    final float[] when = new float[4];

    protected void init() {
        limit = 44;
    }

    void ask() {
        age = 0;
        order = 0;
        life = Math.max(1.15f, 2.3f - t * 0.027f);
        truth = chance(0.5f);
        kind = ri(4);
        ink = ri(5);
        shape = ri(5);
        if (kind == 0) claim = CN[truth ? ink : (ink + 1 + ri(4)) % 5];
        else if (kind == 1) claim = SN[truth ? shape : (shape + 1 + ri(4)) % 5];
        else if (kind == 2) {
            int a = 2 + ri(8), b = 2 + ri(8), s = a + b + (truth ? 0 : chance(0.5f) ? 1 : -1);
            claim = a + " + " + b + " = " + s;
        } else claim = truth ? TRUE_FACT[ri(7)] : LIES[ri(7)];
        for (int i = 0; i < n; i++) {
            used[i] = wrong[i] = false;
            boolean go = truth ? chance(0.55f + sk[i] * 0.45f) : chance((1 - sk[i]) * 0.35f);
            when[i] = go ? rr(0.45f, 0.75f) + (1 - sk[i]) * rr(0, 0.9f) : 99;
        }
        snd(Sfx.POP);
    }

    protected void press(int i) {
        if (age < 0 || used[i]) return;
        used[i] = true;
        float x = spawnX(i, 0.76f), y = spawnY(i, 0.55f) - 50;
        if (truth) gain(i, order++ == 0 ? 3 : 1, x, y);
        else {
            wrong[i] = true;
            gain(i, -2, x, y);
        }
    }

    protected void bot(int i, float dt) {
        if (age >= 0 && !used[i] && age > when[i]) botTap(i);
    }

    protected void update(float dt) {
        if (age < 0) {
            gap -= dt;
            if (gap <= 0) ask();
            return;
        }
        age += dt;
        boolean all = true;
        for (int i = 0; i < n; i++) all &= used[i];
        if (age > life || all) {
            age = -1;
            gap = 0.42f;
        }
    }

    /** Draws the claim around the origin, in a box of about 430 x 260. */
    void sign(Canvas c) {
        if (age < 0) {
            text(c, "...", 0, 0, 90, 0xFFD9C6A0);
            return;
        }
        float s = Math.min(1, age * 9);
        if (kind == 0) text(c, claim, 0, 0, fit(claim, 96, 420) * s + 1, CC[ink]);
        else if (kind == 1) {
            int col = CC[ink];
            float y = -38;
            if (shape == 0) dot(c, 0, y, 62 * s, col);
            else if (shape == 1) obox(c, -56 * s, y - 56 * s, 56 * s, y + 56 * s, 4, col);
            else if (shape == 2) star(c, 0, y, 72 * s, 0, col);
            else if (shape == 3) heart(c, 0, y, 62 * s, col);
            else {
                float[] p = {0, y - 64 * s, 72 * s, y + 56 * s, -72 * s, y + 56 * s};
                opoly(c, col, 8, p, 3);
            }
            text(c, claim, 0, 76, 58, INK);
        } else para(c, claim, 0, kind == 2 ? 0 : -26, kind == 2 ? 84 * s + 1 : 54 * s + 1, 430, INK);
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFFF29E4C);
        dots(c, W, H, 70, 10, 0xFFEE9440);
        // the lizard, wrapped round the sign
        float ly = cy + 128;
        for (int k = 0; k < 9; k++) circ(c, cx - 210 - k * 17, ly + 52 + sin(time * 3 + k * 0.6f) * k * 2.4f, 25 - k * 2.2f, INK);
        for (int k = 0; k < 9; k++) circ(c, cx - 210 - k * 17, ly + 52 + sin(time * 3 + k * 0.6f) * k * 2.4f, 21 - k * 2.2f, 0xFF58B368);
        obox(c, cx - 230, ly + 20, cx + 190, ly + 84, 32, 0xFF58B368);
        for (int k = 0; k < 6; k++) circ(c, cx - 180 + k * 62, ly + 40, 11, 0xFF3F9550);
        obox(c, cx - 235, cy - 190, cx + 235, cy + 116, 26, CREAM);
        if (age >= 0 && !truth && age > life * 0.75f) line(c, cx + 280, ly + 40, cx + 344, ly + 24, 11, 0xFFFF4F79);
        dot(c, cx + 232, ly + 18, 56, 0xFF58B368);
        dot(c, cx + 214, ly - 26, 20, WHITE);
        dot(c, cx + 256, ly - 26, 20, WHITE);
        circ(c, cx + 214 + sin(time * 2) * 6, ly - 26, 10, INK);
        circ(c, cx + 256 + sin(time * 2) * 6, ly - 26, 10, INK);
        arc(c, cx + 236, ly + 18, 28, 20, 130, 6, INK);
        boolean two = twoSided();
        for (int side = 0; side < (two ? 2 : 1); side++) {
            c.save();
            c.translate(cx, cy - 42);
            if (side == 1) c.rotate(180);
            if (two) {
                c.translate(0, 70);
                c.scale(0.58f, 0.58f);
            }
            sign(c);
            c.restore();
        }
        if (two) line(c, cx - 190, cy - 42, cx + 190, cy - 42, 4, 0xFFE8D5AC);
        if (age >= 0) box(c, cx - 200, cy + 98, cx - 200 + 400 * (1 - age / life), cy + 107, 5, 0xFFF29E4C);
        for (int i = 0; i < n; i++) {
            float x = spawnX(i, 0.76f), y = spawnY(i, 0.55f);
            shadow(c, x, y + 42, 40);
            critter(c, i, x, y, 40, clamp((cx - x) / 100, -1, 1), 0, age >= 0 && wrong[i] ? DIZZY : age >= 0 && used[i] ? HAPPY : CALM);
        }
    }
}
