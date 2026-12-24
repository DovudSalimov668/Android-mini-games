package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** A house with six floors, one for every case. Send the word up in the lift. */
public class CaseLift extends Quest {
    static final String KEYS = "ИРДВТП";
    static final String[] NAME6 = {"именительный", "родительный", "дательный", "винительный", "творительный", "предложный"},
            ASK = {"кто? что?", "кого? чего?", "кому? чему?", "кого? что?", "кем? чем?", "о ком? о чём?"}, HELP = {"есть", "нет", "дать", "видеть", "доволен", "думать"};
    static final int[] TINT = {0xFFFF7A7A, 0xFFFFA84A, 0xFFFFD84A, 0xFF7CD87A, 0xFF5FB8FF, 0xFFB08AFF};
    final Bag[] bag = new Bag[4];
    final int[] at = new int[4], yes = new int[4], went = new int[4];
    final String[] phrase = new String[4], word = new String[4];

    protected void init() {
        theme = Scene.CITY;
        paper = 0xFFC8DCF4;
        desk = 0xFF3A4A7A;
        span = 1.2f;
        for (int i = 0; i < n; i++) bag[i] = new Bag(Words3.CASES[lv(i)].length);
        begin(85);
    }

    void ask(int i) {
        at[i] = bag[i].next();
        String[] e = Words3.CASES[lv(i)][at[i]].split("/");
        phrase[i] = e[0];
        word[i] = e[0].substring(e[0].indexOf('*') + 1, e[0].lastIndexOf('*'));
        yes[i] = KEYS.indexOf(e[1]);
    }

    /** The first floor is at the bottom. */
    static float fy(int k) {
        return 296 - k * 51;
    }

    static String why(String word, int k) {
        return "Спроси: " + ASK[k] + " – " + word.toLowerCase() + ". Это " + NAME6[k] + " падеж. Слово-помощник: «" + HELP[k] + "».";
    }

    @Override
    void touch(int i, float x, float y) {
        if (x < 372) return;
        int k = (int) clamp((321 - y) / 51, 0, 5);
        went[i] = k;
        if (k == yes[i]) {
            snd(Sfx.BELL);
            win(i, 280, 150);
        } else {
            bag[i].again(at[i]);
            lose(i, word[i].toLowerCase() + " – " + KEYS.charAt(yes[i]) + ". п.", why(word[i], yes[i]));
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 1.8f, 4.6f - sk[i] * 1.7f)) return;
        touch(i, 480, fy(knows(i) ? yes[i] : ri(6)));
    }

    @Override
    protected int goal() {
        return 9;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFFB8D8FF, 0xFFE8F2FF);
        Scene.cloud(c, 190, 150, 0.5f, 0xDDFFFFFF);
        Scene.cloud(c, 310, 206, 0.6f, 0xDDFFFFFF);
        gbox(c, -500, 318, 1100, 800, 0, 0xFF7FBF6A, 0xFF4F8F4A);
        obox(c, 366, 10, 590, 324, 8, 0xFF8A93B8);
        rect(c, 374, 18, 418, 320, 0xFF2A3050);
        for (int k = 0; k < 6; k++) {
            gbox(c, 426, fy(k) - 23, 582, fy(k) + 23, 6, light(TINT[k], 0.3f), TINT[k]);
            circ(c, 446, fy(k), 16, WHITE);
            text(c, String.valueOf(KEYS.charAt(k)), 446, fy(k), 24, 0xFF3A2A5E);
            text(c, ASK[k], 522, fy(k), fit(ASK[k], 20, 112), 0xFF2A2048);
        }
    }

    protected void board(Canvas c, int i) {
        float f = clamp(joy[i] * 1.7f, 0, 1), y = fy(0) + (fy(joy[i] > 0 ? went[i] : 0) - fy(0)) * f * (2 - f);
        line(c, 396, 18, 396, y - 22, 3, 0xFF9AA4C8);
        obox(c, 377, y - 23, 415, y + 23, 5, 0xFFFFE9A8);
        critter(c, i, 396, y + 3, 13, 0, 0, mood(i));
        // the phrase, with the word in question in red
        obox(c, 118, 20, 354, 126, 14, 0xFFFFFBF0);
        String[] w = phrase[i].replaceAll("[*]", "").split(" ");
        String[] s = phrase[i].split(" ");
        float[] x = new float[w.length], yy = new float[w.length], d = new float[w.length];
        float z = 30;
        int m = flow(w, z, 12, 214, 0, 34, x, yy, d);
        if (m > 2) m = flow(w, z = 25, 11, 214, 0, 29, x, yy, d);
        for (int k = 0; k < w.length; k++) {
            boolean me = s[k].startsWith("*");
            text(c, w[k], x[k] - MX + 236, 73 + yy[k] - (m - 1) * (z == 30 ? 17 : 14.5f), Math.min(z, fit(w[k], z, 214)), me ? 0xFFE8344F : 0xFF3A2A5E);
        }
        text(c, "which case?", 236, 152, fit("which case?", 22, 220), 0xFF3A4A7A);
        if (lv(i) == 0) text(c, ASK[yes[i]], 236, 182, 24, 0xFF6A7AB0);
    }
}
