package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** All letters are small. Which words want a capital? */
public class CapitalHunt extends Quest {
    final Bag[] bag = new Bag[4];
    final int[] at = new int[4], slips = new int[4], lines = new int[4];
    final String[][] w = new String[4][];
    final boolean[][] big0 = new boolean[4][16], got = new boolean[4][16];
    final float[][] bad0 = new float[4][16], grow = new float[4][16], x = new float[4][16], y = new float[4][16], d = new float[4][16];

    protected void init() {
        theme = Scene.JUNGLE;
        paper = 0xFFE4F4D0;
        desk = 0xFF3F6A4A;
        span = 1.1f;
        for (int i = 0; i < n; i++) bag[i] = new Bag(Words3.CAPITAL[lv(i)].length);
        begin(85);
    }

    void ask(int i) {
        at[i] = bag[i].next();
        w[i] = Words3.CAPITAL[lv(i)][at[i]].split(" ");
        for (int k = 0; k < w[i].length; k++) {
            big0[i][k] = w[i][k].startsWith("*");
            got[i][k] = false;
            bad0[i][k] = grow[i][k] = 0;
            w[i][k] = w[i][k].replace("*", "");
        }
        lines[i] = flow(w[i], 33, 14, 440, 0, 60, x[i], y[i], d[i]);
        slips[i] = 0;
    }

    float wy(int i, int k) {
        return 186 + y[i][k] - (lines[i] - 1) * 30;
    }

    static String up(String s) {
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    int left(int i) {
        int m = 0;
        for (int k = 0; k < w[i].length; k++) if (big0[i][k] && !got[i][k]) m++;
        return m;
    }

    static final String WHY = "С большой буквы: начало предложения, имена, отчества, фамилии, клички, города, реки, страны.";

    @Override
    void touch(int i, float px0, float py0) {
        for (int k = 0; k < w[i].length; k++) if (!got[i][k] && Math.abs(px0 - x[i][k]) < d[i][k] / 2 + 8 && Math.abs(py0 - wy(i, k)) < 30) {
            if (big0[i][k]) {
                got[i][k] = true;
                grow[i][k] = 1;
                snd(Sfx.JUMP);
                if (left(i) == 0) win(i, x[i][k], wy(i, k) - 40);
                else good(i, x[i][k], wy(i, k) - 40);
            } else if (w[i][k].matches(".*[а-яё].*")) {
                bad0[i][k] = 1;
                snd(Sfx.BUZZ);
                if (++slips[i] == 2) {
                    String s = "";
                    for (int q = 0; q < w[i].length; q++) if (big0[i][q]) s += (s.length() > 0 ? ", " : "") + up(w[i][q]).replaceAll("[.,]", "");
                    bag[i].again(at[i]);
                    lose(i, s, WHY);
                }
            }
            return;
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 0.9f, 2.2f - sk[i] * 0.7f)) return;
        boolean ok = chance(0.86f + 0.13f * sk[i]);
        for (int k = 0; k < w[i].length; k++) if (!got[i][k] && big0[i][k] == ok) {
            touch(i, x[i][k], wy(i, k));
            return;
        }
    }

    @Override
    void life(float dt) {
        for (int i = 0; i < n; i++) for (int k = 0; k < 16; k++) {
            bad0[i][k] = Math.max(0, bad0[i][k] - dt * 2.5f);
            grow[i][k] = Math.max(0, grow[i][k] - dt * 3);
        }
    }

    @Override
    protected int goal() {
        return 14;
    }

    @Override
    protected boolean pretty(int i) {
        return open(i) && left(i) == 1;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        obox(c, 116, 74, 586, 304, 18, 0xFFFFFFF6);
        for (int k = 0; k < 7; k++) line(c, 128, 106 + k * 30, 574, 106 + k * 30, 1.5f, 0x555F9FD8);
    }

    protected void board(Canvas c, int i) {
        text(c, "which words need a capital?", MX, 40, fit("which words need a capital?", 24, 440), 0xFF3F6A4A);
        for (int k = 0; k < w[i].length; k++) {
            String s = got[i][k] ? up(w[i][k]) : w[i][k];
            float px0 = x[i][k] + sin(bad0[i][k] * 30) * 5, y0 = wy(i, k) - (joy[i] > 0 && big0[i][k] ? Math.abs(sin(joy[i] * 8 + k)) * 7 : 0);
            text(c, s, px0, y0, fit(s, 33 + grow[i][k] * 9, d[i][k] + 11 + grow[i][k] * 14), bad0[i][k] > 0 ? 0xFFE8344F : got[i][k] ? 0xFF2FA85A : 0xFF3A2A5E);
        }
        for (int k = 0; k < left(i); k++) star(c, 558 - k * 20, 290, 8, time, 0xFFFFC23F);
    }
}
