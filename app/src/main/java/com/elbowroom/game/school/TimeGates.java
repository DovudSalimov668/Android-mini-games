package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Three gates: yesterday, now, tomorrow. Verbs travel through time. */
public class TimeGates extends Quest {
    static final String[] NAME3 = {"ПРОШЛОЕ", "НАСТОЯЩЕЕ", "БУДУЩЕЕ"}, ASK = {"что делал?", "что делает?", "что сделает?"}, WHEN = {"вчера", "сейчас", "завтра"};
    static final int[] TINT = {0xFFB07A4A, 0xFF4FB86A, 0xFF6A7AFF};
    final Bag[] bag = new Bag[4];
    final int[] at = new int[4], kind = new int[4], to = new int[4];
    final String[] word = new String[4];

    protected void init() {
        theme = Scene.SPACE;
        paper = 0xFF3A3A7A;
        desk = 0xFF1A1A44;
        for (int i = 0; i < n; i++) {
            String[][] w = Words3.TENSE[lv(i)];
            bag[i] = new Bag(w[0].length + w[1].length + w[2].length);
        }
        begin(75);
    }

    void ask(int i) {
        String[][] w = Words3.TENSE[lv(i)];
        int k = at[i] = bag[i].next();
        kind[i] = 0;
        while (k >= w[kind[i]].length) k -= w[kind[i]++].length;
        word[i] = w[kind[i]][k];
    }

    static String why(String w, int kind) {
        return "Подставь слово «" + WHEN[kind] + "»: " + WHEN[kind] + " " + w + ". Это " + NAME3[kind].toLowerCase() + " время.";
    }

    static float gx(int k) {
        return 192 + k * 159;
    }

    @Override
    void touch(int i, float x, float y) {
        if (y < 140) return;
        int k = (int) clamp((x - 112) / 159, 0, 2);
        to[i] = k;
        if (k == kind[i]) {
            snd(Sfx.MAGIC);
            win(i, gx(k), 150);
        } else {
            bag[i].again(at[i]);
            lose(i, word[i], why(word[i], kind[i]));
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 1.1f, 3 - sk[i] * 1.1f)) return;
        touch(i, gx(knows(i) ? kind[i] : ri(3)), 230);
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFF1A1A4A, 0xFF4A3A8A);
        java.util.Random r = new java.util.Random(12);
        for (int k = 0; k < 70; k++) circ(c, -100 + r.nextFloat() * 900, -100 + r.nextFloat() * 560, 1.4f, 0xAAFFFFFF);
        for (int k = 0; k < 3; k++) {
            glow(c, gx(k), 212, 100, alpha(TINT[k], 0.7f));
            circ(c, gx(k), 212, 66, INK);
            gcirc(c, gx(k), 212, 62, light(TINT[k], 0.4f), shade(TINT[k], 0.2f));
        }
    }

    protected void board(Canvas c, int i) {
        for (int k = 0; k < 3; k++) {
            float x = gx(k);
            circ(c, x, 212, 48, 0xFF14143A);
            for (int q = 0; q < 3; q++) arc(c, x, 212, 40 - q * 12, time * (60 + q * 40) * (k == 0 ? -1 : 1) + q * 90, 200, 6, light(TINT[k], 0.2f + q * 0.2f));
            text(c, NAME3[k], x, 294, fit(NAME3[k], 23, 148), WHITE);
            text(c, ASK[k], x, 318, fit(ASK[k], 18, 140), 0xFFC8C4F0);
        }
        float f = clamp(joy[i] * 1.8f, 0, 1), x = MX + (gx(to[i]) - MX) * f, y = 74 + (joy[i] > 0 ? 138 * f : sin(time * 2 + i) * 4), z = 1 - f * 0.85f, wd = Math.max(110, width(word[i], 42) + 54) / 2 * z;
        if (joy[i] > 0 && f >= 1) return;
        c.save();
        c.rotate(f * 380, x, y);
        obox(c, x - wd, y - 32 * z, x + wd, y + 32 * z, 30 * z, 0xFFFFF4D0);
        for (int e = -1; e <= 1; e += 2) obox(c, x + e * wd - 10 * z, y - 36 * z, x + e * wd + 10 * z, y + 36 * z, 6, 0xFFFF8A5A);
        text(c, word[i], x, y, 42 * z, 0xFF3A2A5E);
        c.restore();
    }
}
