package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.school.English.en;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Three green balls: which card is it? */
public class ColourHunt extends Choice {
    static final int[] TINT = {0xFFF0453F, 0xFF3F7FF0, 0xFF3FB85A, 0xFFFFD02E, 0xFF2A2638, 0xFFFFFFFF, 0xFFFF9A2E, 0xFFFF8FC0, 0xFF9A6238, 0xFF8A4FD0};
    /** What lies on a card: number, colour, shape, size (0 none, 1 big, 2 small) for one or two groups. */
    private final int[][][] pile = new int[4][4][];
    private final int[][] place = new int[4][4];

    protected void init() {
        theme = Scene.FAIR;
        paper = 0xFFE8E0FF;
        desk = 0xFF6A4FA8;
        begin(75);
    }

    private int[] roll(int g) {
        int[] v = new int[g < 2 ? 4 : 8];
        for (int q = 0; q < v.length; q += 4) {
            v[q] = g == 0 ? 1 : g == 1 ? 2 + ri(5) : g == 2 ? 1 : 1 + ri(3);
            v[q + 1] = ri(g == 0 ? 6 : 10);
            v[q + 2] = ri(4);
            v[q + 3] = g < 2 ? 0 : 1 + ri(2);
        }
        // two groups never look alike
        if (v.length == 8 && v[6] == v[2]) v[6] = (v[2] + 1) % 4;
        return v;
    }

    static String phrase(int[] v) {
        String s = "";
        for (int q = 0; q < v.length; q += 4) {
            boolean an = v[q] == 1 && v[q + 3] == 0 && v[q + 1] == 6;
            s += (q > 0 ? " and " : "") + (an ? "an" : English.NUMBER[v[q] - 1]) + (v[q + 3] == 0 ? "" : v[q + 3] == 1 ? " big" : " small") + " " + English.COLOUR[v[q + 1]] + " " + (v[q] == 1 ? English.SHAPE : English.SHAPES)[v[q + 2]];
        }
        return s;
    }

    void ask(int i) {
        bag[i] = new Bag(1);
        int g = grade[i];
        int[][] all = new int[4][];
        all[0] = roll(g);
        for (int k = 1; k < 4; k++) {
            boolean twin;
            do {
                // the same card with one or two things changed
                all[k] = all[0].clone();
                int[] other = roll(g);
                for (int z = 0; z <= ri(2); z++) {
                    int q = ri(all[k].length);
                    all[k][q] = other[q];
                }
                twin = all[k].length == 8 && all[k][6] == all[k][2];
                for (int q = 0; q < k; q++) twin |= java.util.Arrays.equals(all[k], all[q]);
            } while (twin);
        }
        String[] name = new String[4];
        for (int k = 0; k < 4; k++) name[k] = phrase(all[k]);
        aloud[i] = name[0];
        options(i, name[0], name[1], name[2], name[3]);
        for (int k = 0; k < 4; k++) for (int q = 0; q < 4; q++) if (opt[i][k].equals(phrase(all[q]))) pile[i][k] = all[q];
        answer[i] = en(aloud[i]);
        why[i] = "Сначала число, потом размер и цвет, а в конце – сам предмет.";
    }

    @Override
    float bx(int i, int k) {
        return 172 + k * 119;
    }

    @Override
    float by(int i, int k) {
        return 216;
    }

    @Override
    float bw(int i) {
        return 106;
    }

    @Override
    float bh(int i) {
        return 180;
    }

    @Override
    void touch(int i, float x, float y) {
        if (y < 110) say(i, aloud[i]);
        else super.touch(i, x, y);
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        for (int r = -4; r < 9; r++) for (int k = -8; k < 18; k++) if ((r + k) % 2 == 0) rect(c, k * 60, r * 60, k * 60 + 60, r * 60 + 60, 0x33FFFFFF);
    }

    private static void thing(Canvas c, int shape, int col, float x, float y, float r) {
        if (shape == 0) {
            star(c, x, y, r * 1.2f, 0, INK);
            star(c, x, y, r * 0.95f, 0, col);
        } else if (shape == 1) {
            heart(c, x, y, r, INK);
            heart(c, x, y, r * 0.8f, col);
        } else if (shape == 2) {
            circ(c, x, y, r, INK);
            circ(c, x, y, r * 0.84f, col);
            circ(c, x - r * 0.3f, y - r * 0.3f, r * 0.2f, 0x88FFFFFF);
        } else {
            box(c, x - r * 0.95f, y - r * 0.95f, x + r * 0.95f, y + r * 0.95f, r * 0.2f, INK);
            box(c, x - r * 0.78f, y - r * 0.78f, x + r * 0.78f, y + r * 0.78f, r * 0.14f, col);
            line(c, x - r * 0.78f, y - r * 0.2f, x + r * 0.78f, y - r * 0.2f, r * 0.12f, INK);
        }
    }

    protected void board(Canvas c, int i) {
        String s = en(aloud[i]);
        sign(c, MX, 62, 452, 80);
        if (width(s, 27) > 410) para(c, s, MX, 48, 24, 400, 0xFF3A2A5E);
        else text(c, s, MX, 62, fit(s, 36, 410), 0xFF3A2A5E);
        for (int k = 0; k < 4; k++) {
            boolean ok = joy[i] > 0 && k == yes[i];
            float x = bx(i, k), y = by(i, k) - (ok ? Math.abs(sin(joy[i] * 9)) * 10 : 0);
            slab(c, x - 53, y - 88, x + 53, y + 88, 14, 7, ok ? 0xFF9CF2B0 : 0xFFD8DCEC);
            int[] v = pile[i][k];
            for (int q = 0; q < v.length; q += 4) {
                float mid = v.length == 4 ? y : y - 42 + q / 4 * 84, r = v[q + 3] == 1 ? v[q] == 1 ? 32 : 21 : v[q + 3] == 2 ? 10 : v[q] == 1 ? 34 : 17;
                int m = v[q], cols = m == 1 ? 1 : 2, rows = (m + cols - 1) / cols;
                for (int z = 0; z < m; z++) {
                    int row = z / cols, len = Math.min(cols, m - row * cols);
                    thing(c, v[q + 2], TINT[v[q + 1]], x + (z % cols - (len - 1) / 2f) * r * 2.25f, mid + (row - (rows - 1) / 2f) * (v.length == 8 ? Math.min(r * 2.2f, 36) : 44), v.length == 8 && m > 2 ? Math.min(r, 17) : r);
                }
            }
        }
    }
}
