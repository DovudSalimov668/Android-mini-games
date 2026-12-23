package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** The lizard makes a claim. Press only if it is true. */
public class LiarLizard extends MiniGame {
    static final String[] CN = {"RED", "BLUE", "GREEN", "YELLOW", "PINK"};
    static final int[] CC = {0xFFF0484E, 0xFF2F8BFF, 0xFF35B863, 0xFFF5B51E, 0xFFFF7FC0};
    static final String[] SN = {"CIRCLE", "SQUARE", "STAR", "HEART", "TRIANGLE"};
    static final String[] TRUE_FACT = {"COWS SAY MOO", "ICE IS COLD", "FISH CAN SWIM", "LEMONS ARE SOUR", "FIRE IS HOT", "A WEEK HAS 7 DAYS", "SPIDERS HAVE 8 LEGS", "SNOW IS WHITE", "WINTER IS COLD", "MICE ARE SMALLER THAN ELEPHANTS"};
    static final String[] LIES = {"COWS SAY QUACK", "ICE IS HOT", "FISH CAN KNIT", "LEMONS ARE BLUE", "THE MOON IS CHEESE", "A WEEK HAS 9 DAYS", "SPIDERS HAVE 3 LEGS", "COAL IS WHITE", "WE SKI IN SUMMER", "ELEPHANTS ARE SMALLER THAN MICE"};
    static final String[] TRUE_RU = {"КОРОВЫ МЫЧАТ", "ЛЁД ХОЛОДНЫЙ", "РЫБЫ ПЛАВАЮТ", "ЛИМОН КИСЛЫЙ", "ОГОНЬ ГОРЯЧИЙ", "В НЕДЕЛЕ 7 ДНЕЙ", "У ПАУКА 8 ЛАП", "СНЕГ БЕЛЫЙ", "ЗИМОЙ ХОЛОДНО", "МЫШИ МЕНЬШЕ СЛОНОВ"};
    static final String[] LIES_RU = {"КОРОВЫ КРЯКАЮТ", "ЛЁД ГОРЯЧИЙ", "РЫБЫ ВЯЖУТ", "ЛИМОНЫ СИНИЕ", "ЛУНА ИЗ СЫРА", "В НЕДЕЛЕ 9 ДНЕЙ", "У ПАУКА 3 ЛАПЫ", "УГОЛЬ БЕЛЫЙ", "ЛЕТОМ КАТАЮТСЯ НА ЛЫЖАХ", "СЛОНЫ МЕНЬШЕ МЫШЕЙ"};
    int kind, shape, ink, many;
    String claim = "";
    boolean truth;
    float age = -1, life = 2, gap = 0.8f, blink;
    int order;
    final boolean[] used = new boolean[4], wrong = new boolean[4];
    final float[] when = new float[4];

    protected void init() {
        theme = Scene.JUNGLE;
        rushes = true;
        limit = 46;
    }

    void ask() {
        age = 0;
        order = 0;
        life = Math.max(1.15f, 2.3f - t * 0.027f);
        truth = chance(0.5f);
        kind = ri(5);
        ink = ri(5);
        shape = ri(5);
        if (kind == 0) claim = CN[truth ? ink : (ink + 1 + ri(4)) % 5];
        else if (kind == 1) claim = SN[truth ? shape : (shape + 1 + ri(4)) % 5];
        else if (kind == 2) {
            int a = 2 + ri(8), b = 2 + ri(8), s = a + b + (truth ? 0 : chance(0.5f) ? 1 : -1);
            claim = a + " + " + b + " = " + s;
        } else if (kind == 4) {
            many = 3 + ri(7);
            claim = Tr.f("# STARS", many + (truth ? 0 : chance(0.5f) ? 1 : -1));
        } else {
            boolean ru = Tr.ru;
            claim = truth ? (ru ? TRUE_RU : TRUE_FACT)[ri(TRUE_FACT.length)] : (ru ? LIES_RU : LIES)[ri(LIES.length)];
        }
        for (int i = 0; i < n; i++) {
            used[i] = wrong[i] = false;
            boolean go = truth ? chance(0.55f + sk[i] * 0.45f) : chance((1 - sk[i]) * 0.35f);
            when[i] = go ? rr(0.45f, 0.75f) + (1 - sk[i]) * rr(0, 0.9f) : 99;
        }
        snd(Sfx.CARD);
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
            text(c, claim, 0, 76, fit(claim, 58, 420), INK);
        } else if (kind == 4) {
            for (int k = 0; k < many; k++) star(c, (k % 5 - 2) * 62 + (k / 5) * 20 - 10, -62 + k / 5 * 58, 25 * s + 1, k, GOLD);
            text(c, claim, 0, 84, 54, INK);
        } else para(c, claim, 0, kind == 2 ? 0 : -26, kind == 2 ? 84 * s + 1 : 54 * s + 1, 430, INK);
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        glow(c, cx, cy + 60, 420, 0x55000820);
        obox(c, cx - 380, cy + 170, cx + 330, cy + 218, 24, 0xFF8F5F38);
        for (int k = 0; k < 9; k++) line(c, cx - 360 + k * 76, cy + 184, cx - 310 + k * 76, cy + 190 + k % 3 * 6, 4, 0xFF6F4526);
        obox(c, cx - 255, cy - 208, cx + 255, cy + 128, 22, 0xFFB57A46);
        gbox(c, cx - 235, cy - 188, cx + 235, cy + 112, 14, 0xFFFFFBEE, 0xFFF3E2BE);
        for (int s = -1; s <= 1; s += 2) for (int q = -1; q <= 1; q += 2) dot(c, cx + s * 244, cy - 40 + q * 158, 7, GOLD);
        for (int i = 0; i < n; i++) oval(c, spawnX(i, 0.76f), spawnY(i, 0.55f) + 44, 72, 24, alpha(COL[i], 0.7f));
    }

    public void draw(Canvas c) {
        float ly = cy + 138;
        for (int k = 13; k >= 0; k--) dot(c, cx - 214 - k * 13, ly + 40 + sin(time * 3 + k * 0.5f) * k * 1.7f, 27 - k * 1.7f, k % 2 == 0 ? 0xFF5FC46F : 0xFF52B263);
        obox(c, cx - 240, ly + 8, cx + 190, ly + 74, 32, 0xFF5FC46F);
        for (int k = 0; k < 7; k++) circ(c, cx - 200 + k * 58, ly + 28 + k % 2 * 14, 11, 0xFF3F9A52);
        for (int s = 0; s < 2; s++) for (int k = 0; k < 3; k++) circ(c, cx - 150 + s * 260 + k * 10, ly + 78 + Math.abs(k - 1) * -4, 8, 0xFF3F9A52);
        boolean lie = age >= 0 && !truth && age > life * 0.75f;
        if (lie) {
            float q = 60 + sin(time * 30) * 6;
            line(c, cx + 286, ly + 30, cx + 286 + q, ly + 16, 13, 0xFFD8344F);
            for (int s = -1; s <= 1; s += 2) line(c, cx + 286 + q, ly + 16, cx + 300 + q, ly + 16 + s * 10, 7, 0xFFD8344F);
        }
        dot(c, cx + 234, ly + 10, 60, 0xFF6FD47F);
        for (int s = 0; s < 2; s++) {
            dot(c, cx + 212 + s * 46, ly - 38, 23, 0xFFFFFBE0);
            oval(c, cx + 212 + s * 46 + sin(time * 2) * 7, ly - 38, 6, 14, INK);
        }
        arc(c, cx + 240, ly + 8, 32, 15, 140, 6, INK);
        circ(c, cx + 270, ly - 2, 3, INK);
        boolean two = twoSided();
        for (int side = 0; side < (two ? 2 : 1); side++) {
            c.save();
            c.translate(cx, cy - 42);
            if (side == 1) c.rotate(180);
            if (two) {
                c.translate(0, 72);
                c.scale(0.58f, 0.58f);
            }
            sign(c);
            c.restore();
        }
        if (two) line(c, cx - 190, cy - 42, cx + 190, cy - 42, 4, 0xFFE8D5AC);
        if (age >= 0) {
            box(c, cx - 204, cy + 90, cx + 204, cy + 104, 7, 0x44502A10);
            gbox(c, cx - 204, cy + 90, cx - 204 + 408 * Math.max(0.03f, 1 - age / life), cy + 104, 7, 0xFFFFC98A, 0xFFF0852E);
        }
        for (int i = 0; i < n; i++) {
            float x = spawnX(i, 0.76f), y = spawnY(i, 0.55f), q = age >= 0 && used[i] ? 0.08f : 0;
            shadow(c, x, y + 42, 44);
            critter(c, i, x, y, 42, clamp((cx - x) / 100, -1, 1), 0, age >= 0 && wrong[i] ? DIZZY : age >= 0 && used[i] ? HAPPY : CALM, 1 + q, 1 - q, 0);
        }
    }
}
