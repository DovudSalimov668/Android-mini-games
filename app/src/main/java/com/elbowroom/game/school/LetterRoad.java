package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Drive over the right letter: жи-ши, ча-ща, чу-щу, ци-цы, о-ё after ш and ж. */
public class LetterRoad extends Lesson {
    final Bag[] bag = new Bag[4];
    final int[] at = new int[4], lane = new int[4], good = new int[4];
    final String[] word = new String[4], full = new String[4];
    final char[] yes = new char[4], no = new char[4];
    final float[] far = new float[4], car = new float[4], road = new float[4], bump = new float[4], pause = new float[4];

    protected void init() {
        theme = Scene.MEADOW;
        paper = 0xFF9ADB7A;
        desk = 0xFF3F6A8A;
        limit = 80;
        for (int i = 0; i < n; i++) {
            bag[i] = new Bag(Words.ROAD[grade[i]].length);
            ask(i);
        }
    }

    static char twin(char c) {
        return "ЫИЯАЮУОЁ".charAt("ИЫАЯУЮЁО".indexOf(c));
    }

    void ask(int i) {
        at[i] = bag[i].next();
        String w = Words.ROAD[grade[i]][at[i]];
        int k = 0;
        while (!Character.isUpperCase(w.charAt(k))) k++;
        yes[i] = Character.toLowerCase(w.charAt(k));
        no[i] = Character.toLowerCase(twin(w.charAt(k)));
        word[i] = w.substring(0, k) + "_" + w.substring(k + 1);
        full[i] = w.toLowerCase();
        good[i] = ri(2);
        far[i] = 1;
        pause[i] = 0;
    }

    /** The rule for a word of the list. */
    static String rule(String w) {
        int k = 0;
        while (!Character.isUpperCase(w.charAt(k))) k++;
        char v = w.charAt(k), p = k == 0 ? ' ' : w.charAt(k - 1);
        if (p == 'ж' || p == 'ш') {
            if (v == 'И') return "ЖИ и ШИ всегда пиши с буквой И!";
            return v == 'Ё' ? "В корне под ударением слышим О, а пишем Ё: жёны – жена, шёлк – шелка." : "Слово-исключение с буквой О. Его надо запомнить.";
        }
        if (p == 'ч' || p == 'щ') {
            if (v == 'А') return "ЧА и ЩА пиши с буквой А!";
            if (v == 'У') return "ЧУ и ЩУ пиши с буквой У!";
            return v == 'Ё' ? "В корне под ударением слышим О, а пишем Ё: чёрный – чернеть." : "Слово-исключение с буквой О. Его надо запомнить.";
        }
        if (p == 'ц') {
            if (v == 'И') return "В корне слова и в словах на -ция пиши ЦИ: цирк, акация.";
            return k == w.length() - 1 ? "В окончаниях пиши ЦЫ: огурцы, птицы." : "Слово-исключение: цыплёнок, на цыпочках, цыц!";
        }
        if (v == 'Ы') return "Согласный твёрдый – пишем Ы.";
        if (v == 'И') return "Согласный мягкий – пишем И.";
        return v == 'Я' ? "Согласный мягкий, поэтому Я." : v == 'Ю' ? "Согласный мягкий, поэтому Ю." : "Согласный твёрдый.";
    }

    @Override
    protected void tapped(int i, float x, float y) {
        int l = x < MX ? 0 : 1;
        if (l != lane[i]) snd(Sfx.DRIFT);
        lane[i] = l;
        // a tap far up the road: step on it
        if (y < 180 && far[i] < 0.8f) far[i] = Math.min(far[i], 0.3f);
    }

    @Override
    protected void think(int i, float dt) {
        if (far[i] > 0.6f || pause[i] > 0 || !every(i, dt, 0.8f, 2)) return;
        int l = knows(i) ? good[i] : 1 - good[i];
        lane[i] = l;
    }

    protected void tick(float dt) {
        for (int i = 0; i < n; i++) {
            car[i] += ((lane[i] == 0 ? -1 : 1) - car[i]) * Math.min(1, dt * 11);
            bump[i] = Math.max(0, bump[i] - dt * 2);
            if (card[i] > 0) continue;
            if (pause[i] > 0) {
                pause[i] -= dt;
                road[i] += dt * 1.3f;
                if (pause[i] <= 0) ask(i);
                continue;
            }
            float sec = new float[]{6.6f, 5.4f, 4.7f, 4.3f}[grade[i]] - Math.min(1.6f, row[i] * 0.16f);
            far[i] -= dt / sec;
            road[i] += dt * 0.7f;
            if (far[i] > 0) continue;
            float x = car[i] < 0 ? 278 : 424;
            if (lane[i] == good[i]) {
                good(i, x, 200);
                snd(Sfx.ENGINE);
                pause[i] = 0.55f;
            } else {
                bump[i] = 1;
                bag[i].again(at[i]);
                bad(i, full[i], rule(Words.ROAD[grade[i]][at[i]]));
                pause[i] = 0.05f;
            }
        }
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFFA8E48A, 0xFF6FC060);
        for (int k = 0; k < 9; k++) {
            Scene.tree(c, k % 2 == 0 ? 128 : 576, 120 + k * 46, 0.5f + k % 3 * 0.1f, 0xFF4FA84A);
        }
    }

    protected void board(Canvas c, int i) {
        // the road runs towards the player
        float t0 = 92, b0 = 344;
        poly(c, 0xFF4A4668, 296, t0, 406, t0, 552, b0, 150, b0);
        poly(c, 0xFF5E5A80, 300, t0, 402, t0, 536, b0, 166, b0);
        for (int k = 0; k < 6; k++) {
            float a = (k / 6f + road[i]) % 1, b = Math.min(1, a + 0.08f), ya = t0 + a * a * (b0 - t0), yb = t0 + b * b * (b0 - t0);
            line(c, MX, ya, MX, yb, 3 + a * 6, 0xFFFFE9A8);
        }
        if (pause[i] <= 0) for (int l = 0; l < 2; l++) {
            float a = 1 - far[i], q = a * a, y = t0 + q * 168, x = MX + (l == 0 ? -1 : 1) * (26 + q * 56), s = 0.3f + q * 0.7f;
            oval(c, x, y + 4, 56 * s, 25 * s, 0x55100820);
            oval(c, x, y, 54 * s, 24 * s, INK);
            oval(c, x, y, 50 * s, 21 * s, l == 0 ? 0xFFFF9A5A : 0xFF5FC0FF);
            otext(c, String.valueOf(l == good[i] ? yes[i] : no[i]), x, y - 3 * s, 48 * s, WHITE);
        }
        float x = MX + car[i] * 82, y = 288 - Math.abs(sin(bump[i] * 9)) * 16 * bump[i];
        oval(c, x, 318, 50, 9, 0x55100820);
        for (int e = -1; e <= 1; e += 2) obox(c, x + e * 38 - 9, y + 4, x + e * 38 + 9, y + 30, 4, 0xFF2A2740);
        obox(c, x - 40, y - 10, x + 40, y + 24, 12, COL[i]);
        obox(c, x - 29, y - 34, x + 29, y - 2, 11, shade(COL[i], 0.1f));
        box(c, x - 22, y - 28, x + 22, y - 9, 6, 0xFFBFEFFF);
        for (int e = -1; e <= 1; e += 2) box(c, x + e * 28 - 7, y + 4, x + e * 28 + 7, y + 12, 3, 0xFFFF3F4F);
        sign(c, MX, 50, 400, 76);
        spell(c, word[i], MX, 50, 54, 350, 0xFF3A2A5E, 0xFFE8344F, -1, pause[i] > 0 && card[i] <= 0 ? String.valueOf(yes[i]) : null);
    }
}
