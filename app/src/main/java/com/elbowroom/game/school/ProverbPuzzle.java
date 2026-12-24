package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** A proverb has fallen to pieces. Put the words in order. */
public class ProverbPuzzle extends Quest {
    final Bag[] bag = new Bag[4];
    final int[] at = new int[4], done = new int[4], slips = new int[4];
    /** Words in the right order, and the shuffled tiles. */
    final String[][] w = new String[4][], tile = new String[4][];
    final String[] means = new String[4];
    final boolean[][] used = new boolean[4][16];
    final float[][] bad0 = new float[4][16], x = new float[4][16], y = new float[4][16], d = new float[4][16];
    final int[] lines = new int[4];

    protected void init() {
        theme = Scene.FAIR;
        paper = 0xFFF4E4C0;
        desk = 0xFF7A4A3A;
        span = 2.6f;
        for (int i = 0; i < n; i++) bag[i] = new Bag(Words3.PROVERBS[lv(i)].length);
        begin(100);
    }

    void ask(int i) {
        at[i] = bag[i].next();
        String[] e = Words3.PROVERBS[lv(i)][at[i]].split("[|]");
        // a dash belongs to the word before it
        deal(i, e[0].replace(" –", "\u00a0–").split(" "), e[1]);
    }

    final void deal(int i, String[] words, String meaning) {
        means[i] = meaning;
        w[i] = words;
        tile[i] = w[i].clone();
        int m = tile[i].length;
        for (int k = m - 1; k > 0; k--) {
            int j = ri(k + 1);
            String s = tile[i][k];
            tile[i][k] = tile[i][j];
            tile[i][j] = s;
        }
        for (int k = 0; k < 16; k++) {
            used[i][k] = false;
            bad0[i][k] = 0;
        }
        lines[i] = flow(tile[i], size(m), 30, 430, 0, 52, x[i], y[i], d[i]);
        done[i] = slips[i] = 0;
    }

    static float size(int m) {
        return m > 7 ? 25 : 29;
    }

    float ty(int i, int k) {
        return 236 + y[i][k] - (lines[i] - 1) * 26;
    }

    /** The sentence is complete, or has been shown. */
    void spoken(int i) {}

    String whole(int i, int m) {
        String s = "";
        for (int k = 0; k < m; k++) s += (k > 0 ? " " : "") + w[i][k];
        return s;
    }

    @Override
    void touch(int i, float px0, float py0) {
        for (int k = 0; k < tile[i].length; k++) if (!used[i][k] && Math.abs(px0 - x[i][k]) < d[i][k] / 2 + 10 && Math.abs(py0 - ty(i, k)) < 26) {
            if (tile[i][k].equals(w[i][done[i]])) {
                used[i][k] = true;
                snd(Sfx.CARD);
                if (++done[i] == w[i].length) {
                    if (slips[i] == 0) score[i]++;
                    win(i, MX, 130);
                    spoken(i);
                }
            } else {
                bad0[i][k] = 1;
                snd(Sfx.BUZZ);
                if (++slips[i] == 3) {
                    bag[i].again(at[i]);
                    lose(i, whole(i, w[i].length), "Это значит: " + means[i]);
                    spoken(i);
                }
            }
            return;
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 0.8f, 2 - sk[i] * 0.7f)) return;
        boolean ok = chance(0.88f + 0.11f * sk[i]);
        for (int k = 0; k < tile[i].length; k++) if (!used[i][k] && tile[i][k].equals(w[i][done[i]]) == ok) {
            touch(i, x[i][k], ty(i, k));
            return;
        }
    }

    @Override
    void life(float dt) {
        for (int i = 0; i < n; i++) for (int k = 0; k < 16; k++) bad0[i][k] = Math.max(0, bad0[i][k] - dt * 2.5f);
    }

    @Override
    protected int goal() {
        return 4;
    }

    @Override
    protected boolean pretty(int i) {
        return open(i) && done[i] == 2;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        obox(c, 118, 16, 584, 150, 10, 0xFFFFF8E4);
        for (int e = 0; e < 2; e++) obox(c, e == 0 ? 110 : 576, 10, e == 0 ? 128 : 594, 156, 9, 0xFFD8A060);
        for (int k = 0; k < 3; k++) line(c, 144, 62 + k * 34, 558, 62 + k * 34, 2, 0x44A08050);
    }

    protected void board(Canvas c, int i) {
        if (done[i] == 0) text(c, "put the proverb together", MX, 82, fit("put the proverb together", 24, 400), 0xFFB09A70);
        else {
            String s = whole(i, done[i]);
            para(c, s, MX, joy[i] > 0 ? 44 : 50, s.length() > 44 ? 25 : 29, 410, 0xFF5A2A3A);
        }
        if (joy[i] > 0) {
            // what it means
            obox(c, 126, 178, 576, 292, 16, 0xFF7CDF9A);
            text(c, "ЭТО ЗНАЧИТ", MX, 202, 18, 0xFF1F6A3F);
            para(c, means[i], MX, 236, 26, 420, 0xFF1A3A2A);
            return;
        }
        for (int k = 0; k < tile[i].length; k++) if (!used[i][k]) {
            float px0 = x[i][k] + sin(bad0[i][k] * 30) * 5, y0 = ty(i, k);
            obox(c, px0 - d[i][k] / 2 - 9, y0 - 21, px0 + d[i][k] / 2 + 9, y0 + 21, 9, bad0[i][k] > 0 ? 0xFFFF9A9A : 0xFFFFFFFF);
            text(c, tile[i][k], px0, y0, size(tile[i].length), 0xFF3A2A5E);
        }
    }
}
