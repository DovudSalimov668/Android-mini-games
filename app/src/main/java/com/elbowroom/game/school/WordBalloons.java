package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Balloons with words come down: a thing, a sign or an action? */
public class WordBalloons extends Lesson {
    static final String[] NAME3 = {"ПРЕДМЕТ", "ПРИЗНАК", "ДЕЙСТВИЕ"}, ASK = {"кто? что?", "какой?", "что делает?"};
    static final int[] TINT = {0xFF4F9BFF, 0xFFFFA82E, 0xFFFF5F7A};
    final Bag[] bag = new Bag[4];
    final int[] at = new int[4], kind = new int[4], to = {-1, -1, -1, -1};
    final String[] word = new String[4];
    final float[] y = new float[4], fly = new float[4];
    final boolean[] stale = new boolean[4];

    protected void init() {
        theme = Scene.SKY;
        paper = 0xFFC8ECFF;
        desk = 0xFF3F7AB8;
        limit = 75;
        for (int i = 0; i < n; i++) {
            String[][] w = Words.SORT[grade[i]];
            bag[i] = new Bag(w[0].length + w[1].length + w[2].length);
            ask(i);
        }
    }

    void ask(int i) {
        int k = at[i] = bag[i].next();
        kind[i] = 0;
        while (k >= Words.SORT[grade[i]][kind[i]].length) k -= Words.SORT[grade[i]][kind[i]++].length;
        word[i] = Words.SORT[grade[i]][kind[i]][k];
        y[i] = 0;
        fly[i] = 0;
        to[i] = -1;
        stale[i] = false;
    }

    static String why(String w, int kind) {
        return kind == 0 ? "Слово «" + w + "» отвечает на вопрос «кто?» или «что?». Это предмет – имя существительное."
                : kind == 1 ? "Слово «" + w + "» отвечает на вопрос «какой? какая? какое?». Это признак – имя прилагательное."
                : "Слово «" + w + "» отвечает на вопрос «что делает? что делать?». Это действие – глагол.";
    }

    float bx(int k) {
        return 192 + k * 159;
    }

    @Override
    protected void tapped(int i, float x, float py0) {
        if (fly[i] > 0 || py0 < 180) return;
        int k = (int) clamp((x - 112) / 159, 0, 2);
        to[i] = k;
        if (k == kind[i]) {
            good(i, bx(k), 190);
            snd(Sfx.WHOOSH);
            fly[i] = 0.01f;
        } else miss(i);
    }

    private void miss(int i) {
        snd(Sfx.POP);
        pop(i, MX, 70 + y[i] * 110, TINT[2], 14);
        bag[i].again(at[i]);
        bad(i, word[i], why(word[i], kind[i]));
        stale[i] = true;
    }

    @Override
    protected void think(int i, float dt) {
        if (fly[i] > 0 || !every(i, dt, 1.1f, 3.2f - sk[i] * 1.2f)) return;
        tapped(i, bx(knows(i) ? kind[i] : ri(3)), 280);
    }

    protected void tick(float dt) {
        for (int i = 0; i < n; i++) {
            if (stale[i]) {
                if (card[i] <= 0) ask(i);
            } else if (fly[i] > 0) {
                fly[i] += dt * 3;
                if (fly[i] > 1) ask(i);
            } else {
                y[i] += dt / (new float[]{8, 7, 6.5f, 6.5f}[grade[i]] - Math.min(3, row[i] * 0.25f));
                if (y[i] >= 1) miss(i);
            }
        }
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFF9ADCFF, 0xFFE8F8FF);
        Scene.cloud(c, 180, 70, 0.6f, 0xCCFFFFFF);
        Scene.cloud(c, 530, 100, 0.7f, 0xCCFFFFFF);
        gbox(c, -500, 300, 1100, 800, 0, 0xFF8FDC7A, 0xFF5FAF5A);
    }

    protected void board(Canvas c, int i) {
        for (int k = 0; k < 3; k++) {
            float x = bx(k), t0 = 226;
            float[] p = {x - 72, t0, x + 72, t0, x + 60, 322, x - 60, 322};
            opoly(c, TINT[k], 5, p, 4);
            for (int q = 0; q < 4; q++) line(c, x - 52 + q * 35, t0 + 8, x - 46 + q * 31, 316, 3, 0x33FFFFFF);
            obox(c, x - 76, t0 - 10, x + 76, t0 + 10, 8, light(TINT[k], 0.2f));
            otext(c, NAME3[k], x, 260, fit(NAME3[k], 24, 116), WHITE);
            text(c, ASK[k], x, 292, fit(ASK[k], 21, 112), 0xFF2A1F4A);
        }
        if (stale[i]) return;
        float f = fly[i] * fly[i], x = MX + (to[i] >= 0 && fly[i] > 0 ? (bx(to[i]) - MX) * f : sin(time * 1.4f + i) * 14), h = 70 + y[i] * 110, py0 = h + (226 - h) * f, z = 1 - f * 0.55f;
        float w = Math.max(90, width(word[i], 38) + 50) / 2 * z;
        line(c, x, py0 + 38 * z, x + sin(time * 3) * 5, py0 + 70 * z, 3, 0xFF6A5A80);
        oval(c, x, py0, w + 4, 42 * z, INK);
        oval(c, x, py0, w, 38 * z, 0xFFB98CFF);
        oval(c, x - w * 0.4f, py0 - 18 * z, w * 0.3f, 9 * z, 0x66FFFFFF);
        otext(c, word[i], x, py0 + 1, 38 * z, WHITE);
        if (y[i] > 0.7f && fly[i] <= 0) text(c, "!", x + w + 18, py0, 34, 0xFFE8344F);
    }
}
