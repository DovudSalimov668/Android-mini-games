package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Apples with words fall from the tree. Catch those with the same root. */
public class RootApples extends Quest {
    static final int M = 3;
    static final float BY = 288;
    final Bag[] bag = new Bag[4];
    final String[] root = new String[4], miss = new String[4];
    final String[][] kin = new String[4][], alien = new String[4][];
    final float[] x = new float[4], tx = new float[4], next = new float[4];
    final float[][] ax = new float[4][M], ay = new float[4][M];
    final String[][] w = new String[4][M];
    final boolean[][] ok = new boolean[4][M];
    final int[] caught = new int[4], turn = new int[4], at = new int[4];

    protected void init() {
        theme = Scene.MEADOW;
        paper = 0xFFB8E8FF;
        desk = 0xFF4A8A4A;
        for (int i = 0; i < n; i++) {
            bag[i] = new Bag(Words3.ROOTS[lv(i)].length);
            x[i] = tx[i] = MX;
        }
        begin(85);
    }

    void ask(int i) {
        at[i] = bag[i].next();
        String[] e = Words3.ROOTS[lv(i)][at[i]].split(":");
        root[i] = e[0];
        kin[i] = e[1].split(" ");
        alien[i] = e[2].split(" ");
        caught[i] = turn[i] = 0;
        next[i] = 0.3f;
        for (int k = 0; k < M; k++) w[i][k] = null;
    }

    static String why(String root, String w) {
        return "«" + w + "» – не родственник слову «" + root + "»: корень другой или смысл другой.";
    }

    @Override
    void touch(int i, float px0, float py0) {
        tx[i] = clamp(px0, L + 50, R - 50);
    }

    @Override
    protected void move(int i, float px0, float py0) {
        tx[i] = clamp(px0, L + 50, R - 50);
    }

    @Override
    protected void think(int i, float dt) {
        // under the lowest good apple, and out of the way of a bad one
        float low = 0;
        int k0 = -1;
        for (int k = 0; k < M; k++) if (w[i][k] != null && ay[i][k] > low) {
            low = ay[i][k];
            k0 = k;
        }
        if (k0 < 0 || !every(i, dt, 0.2f, 0.5f)) return;
        boolean good0 = ok[i][k0] == chance(0.8f + 0.19f * sk[i]);
        tx[i] = good0 ? ax[i][k0] : ax[i][k0] > MX ? ax[i][k0] - 170 : ax[i][k0] + 170;
    }

    @Override
    void life(float dt) {
        for (int i = 0; i < n; i++) {
            x[i] += (tx[i] - x[i]) * Math.min(1, dt * 12);
            if (!open(i)) continue;
            next[i] -= dt;
            if (next[i] <= 0) for (int k = 0; k < M; k++) if (w[i][k] == null) {
                next[i] = new float[]{2.3f, 2, 1.8f}[lv(i)];
                // two of the family, then a stranger, more or less
                ok[i][k] = chance(0.6f);
                String[] l = ok[i][k] ? kin[i] : alien[i];
                w[i][k] = l[(turn[i]++ + ri(2)) % l.length];
                boolean twin = false;
                for (int q = 0; q < M; q++) twin |= q != k && w[i][k].equals(w[i][q]);
                if (twin) {
                    w[i][k] = null;
                    break;
                }
                float was = ax[i][(k + M - 1) % M];
                do ax[i][k] = rr(L + 70, R - 70); while (Math.abs(ax[i][k] - was) < 90);
                ay[i][k] = 92;
                break;
            }
            for (int k = 0; k < M; k++) if (w[i][k] != null) {
                ay[i][k] += dt * (new float[]{42, 50, 56}[lv(i)] + Math.min(20, row[i] * 1.5f));
                if (ay[i][k] > BY - 22 && ay[i][k] < BY + 10 && Math.abs(ax[i][k] - x[i]) < 58) {
                    String s = w[i][k];
                    w[i][k] = null;
                    if (ok[i][k]) {
                        snd(Sfx.POP);
                        if (++caught[i] == 5) win(i, x[i], BY - 40);
                        else good(i, x[i], BY - 40);
                    } else {
                        snd(Sfx.SPLASH);
                        bag[i].again(at[i]);
                        lose(i, root[i] + " и " + s, why(root[i], s));
                    }
                    break;
                } else if (ay[i][k] > 326) {
                    w[i][k] = null;
                    pop(i, ax[i][k], 318, 0xFFFF6B5A, 5);
                }
            }
        }
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFFBFEAFF, 0xFFF0FFE8);
        gbox(c, -500, 304, 1100, 800, 0, 0xFF8FDC6A, 0xFF5FAF4A);
        for (int k = 0; k < 9; k++) circ(c, 90 + k * 62, 34 + k * 37 % 26, 52, k % 2 == 0 ? 0xFF5FBF5A : 0xFF4FAE4E);
        for (int k = 0; k < 16; k++) circ(c, 100 + k * 33, 20 + k * 29 % 50, 6, 0xFFFF6B5A);
    }

    protected void board(Canvas c, int i) {
        for (int k = 0; k < M; k++) if (w[i][k] != null) {
            float wd = Math.max(56, width(w[i][k], 23) + 26) / 2, y = ay[i][k], px0 = ax[i][k];
            line(c, px0, y - 20, px0 + 5, y - 32, 5, 0xFF6A4A2A);
            oval(c, px0 + 14, y - 30, 10, 5, 0xFF5FBF4A);
            oval(c, px0, y, wd + 3, 25, INK);
            oval(c, px0, y, wd, 22, 0xFFFF6B5A);
            oval(c, px0 - wd * 0.4f, y - 10, wd * 0.25f, 5, 0x66FFFFFF);
            otext(c, w[i][k], px0, y + 1, 23, WHITE);
        }
        float px0 = x[i];
        for (int q = 0; q < caught[i]; q++) circ(c, px0 - 24 + q * 12, BY - 6, 9, 0xFFFF6B5A);
        float[] p = {px0 - 50, BY - 4, px0 + 50, BY - 4, px0 + 38, BY + 28, px0 - 38, BY + 28};
        opoly(c, 0xFFD8A050, 5, p, 4);
        for (int q = 0; q < 3; q++) line(c, px0 - 42 + q * 3, BY + 5 + q * 9, px0 + 42 - q * 3, BY + 5 + q * 9, 3, 0xFFA8742E);
        obox(c, 200, 14, 502, 62, 14, 0xFFFFF6E0);
        String s = "родня слова «" + root[i] + "»";
        text(c, s, MX, 38, fit(s, 27, 276), 0xFF3A2A5E);
    }
}
