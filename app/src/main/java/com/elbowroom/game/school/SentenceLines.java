package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** The two main words of a sentence: who does it, and what is done. */
public class SentenceLines extends Quest {
    final Bag[] bag = new Bag[4];
    final int[] at = new int[4], who = new int[4], does = new int[4], lines = new int[4];
    final String[][] w = new String[4][];
    final float[][] x = new float[4][], y = new float[4][], d = new float[4][];
    /** 0 the subject is asked for, 1 the verb. */
    final int[] want = new int[4], got = new int[4];

    protected void init() {
        theme = Scene.SNOW;
        paper = 0xFFFFFFF6;
        desk = 0xFF4A7A9A;
        for (int i = 0; i < n; i++) bag[i] = new Bag(Words3.LINES[lv(i)].length);
        begin(80);
    }

    void ask(int i) {
        at[i] = bag[i].next();
        w[i] = Words3.LINES[lv(i)][at[i]].split(" ");
        for (int k = 0; k < w[i].length; k++) {
            if (w[i][k].startsWith("*")) who[i] = k;
            if (w[i][k].startsWith("#")) does[i] = k;
            w[i][k] = w[i][k].replaceAll("[*#]", "");
        }
        x[i] = new float[w[i].length];
        y[i] = new float[w[i].length];
        d[i] = new float[w[i].length];
        lines[i] = flow(w[i], 34, 15, 456, 0, 62, x[i], y[i], d[i]);
        want[i] = ri(2);
        got[i] = 0;
    }

    float wy(int i, int k) {
        return 190 + y[i][k] - (lines[i] - 1) * 31;
    }

    static String bare(String s) {
        return s.replaceAll("[.!?,]", "").toLowerCase();
    }

    static String why(String who, String does, int want) {
        return want == 0 ? "Подлежащее отвечает на вопрос «кто? что?»: " + who + ". Подчеркни одной чертой." : "Сказуемое отвечает на вопрос «что делает? что сделал?»: " + does + ". Подчеркни двумя чертами.";
    }

    @Override
    void touch(int i, float px0, float py0) {
        int f = -1;
        for (int k = 0; k < w[i].length; k++) if (Math.abs(px0 - x[i][k]) < d[i][k] / 2 + 8 && Math.abs(py0 - wy(i, k)) < 31) f = k;
        if (f < 0) return;
        int right0 = want[i] == 0 ? who[i] : does[i];
        if (f == right0) {
            snd(Sfx.SLIDE);
            got[i] |= 1 << want[i];
            if (got[i] == 3) win(i, x[i][f], wy(i, f) - 30);
            else {
                good(i, x[i][f], wy(i, f) - 30);
                want[i] = 1 - want[i];
            }
        } else {
            String a = bare(w[i][who[i]]), b = bare(w[i][does[i]]);
            bag[i].again(at[i]);
            lose(i, want[i] == 0 ? a : b, why(a, b, want[i]));
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 1.4f, 3.6f - sk[i] * 1.2f)) return;
        int k = knows(i) ? want[i] == 0 ? who[i] : does[i] : ri(w[i].length);
        touch(i, x[i][k], wy(i, k));
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        for (int k = -12; k < 26; k++) line(c, -500, 16 + k * 31, 1100, 16 + k * 31, 1.5f, 0x885F9FD8);
        line(c, 122, -400, 122, 800, 2.5f, 0x99FF5F5F);
        gbox(c, -500, -400, 1100, 82, 0, 0xFFCFE8F8, 0xFFCFE8F8);
    }

    protected void board(Canvas c, int i) {
        boolean one = want[i] == 0;
        text(c, one ? "ПОДЛЕЖАЩЕЕ" : "СКАЗУЕМОЕ", 256, 34, 31, one ? 0xFF2F7FD8 : 0xFFD8453F);
        text(c, one ? "кто? что?" : "что делает?", 474, 34, 26, 0xFF5A6A8A);
        for (int k = 0; k < (one ? 1 : 2); k++) line(c, 150, 58 + k * 8, 362, 58 + k * 8, 4, one ? 0xFF2F7FD8 : 0xFFD8453F);
        for (int k = 0; k < w[i].length; k++) {
            float yy = wy(i, k) - (joy[i] > 0 && (k == who[i] || k == does[i]) ? Math.abs(sin(joy[i] * 7)) * 6 : 0);
            text(c, w[i][k], x[i][k], yy, 34, 0xFF2A2A5A);
            if (k == who[i] && (got[i] & 1) == 1) line(c, x[i][k] - d[i][k] / 2, yy + 22, x[i][k] + d[i][k] / 2, yy + 22, 4, 0xFF2F7FD8);
            if (k == does[i] && (got[i] & 2) == 2) for (int q = 0; q < 2; q++) line(c, x[i][k] - d[i][k] / 2, yy + 21 + q * 7, x[i][k] + d[i][k] / 2, yy + 21 + q * 7, 3.5f, 0xFFD8453F);
        }
        text(c, "tap the word", MX, 312, fit("tap the word", 20, 420), 0xFF7A8AAA);
    }
}
