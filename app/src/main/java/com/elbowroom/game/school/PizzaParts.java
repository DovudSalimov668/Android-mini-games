package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Take the right part of the pizza: halves, thirds, quarters and more. */
public class PizzaParts extends Quest {
    static final float X = 246, Y = 178, R0 = 132;
    final int[] cuts = new int[4], top = new int[4], low = new int[4];
    final boolean[][] took = new boolean[4][12];

    protected void init() {
        theme = Scene.KITCHEN;
        paper = 0xFFFFF0D0;
        desk = 0xFFB0502E;
        begin(80);
    }

    void ask(int i) {
        int l = lv(i), was = cuts[i] * 1000 + low[i] * 10 + top[i];
        do {
            low[i] = l == 0 ? 2 + ri(right[i] < 4 ? 1 : 3) : 2 + ri(5);
            top[i] = l < 2 ? 1 : 1 + ri(low[i] - 1);
            cuts[i] = low[i] * (1 + ri(12 / low[i]));
        } while (cuts[i] * 1000 + low[i] * 10 + top[i] == was || cuts[i] < 3 && was != 0 || cuts[i] == 7 || cuts[i] == 11 || l == 2 && top[i] == 1 && chance(0.7f));
        for (int k = 0; k < 12; k++) took[i][k] = false;
    }

    int count(int i) {
        int m = 0;
        for (int k = 0; k < cuts[i]; k++) if (took[i][k]) m++;
        return m;
    }

    @Override
    void touch(int i, float x, float y) {
        if (x > 408 && y > 200) {
            check(i);
            return;
        }
        if (dist(x, y, X, Y) > R0 + 14) return;
        float a = (ang(x - X, y - Y) * 57.29578f + 450) % 360;
        int k = (int) (a / 360 * cuts[i]) % cuts[i];
        took[i][k] = !took[i][k];
        snd(took[i][k] ? Sfx.POP : Sfx.CARD);
    }

    private void check(int i) {
        int one = cuts[i] / low[i], want = one * top[i];
        if (count(i) == want) {
            snd(Sfx.CHOMP);
            win(i, X, 90);
        } else lose(i, top[i] + "/" + low[i] + " → " + want, (top[i] == 1 ? Tr.f("Slices: #. Divide by #: that makes #.", cuts[i], low[i], want)
                : Tr.f("One part: # divided by # is #. Take # such parts: #.", cuts[i], low[i], one, top[i], want)));
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 0.4f, 1.1f - sk[i] * 0.4f)) return;
        int want = cuts[i] / low[i] * top[i];
        if (count(i) < want) {
            for (int k = 0; k < cuts[i]; k++) if (!took[i][k]) {
                took[i][k] = true;
                return;
            }
        }
        if (!knows(i)) took[i][0] = false;
        check(i);
    }

    @Override
    protected int goal() {
        return 8;
    }

    @Override
    protected boolean pretty(int i) {
        return open(i) && count(i) > 1;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        for (int r = -8; r < 14; r++) for (int k = -9; k < 20; k++) if ((r + k) % 2 == 0) rect(c, k * 44, r * 44, k * 44 + 44, r * 44 + 44, 0x44E8604A);
        circ(c, X, Y + 6, R0 + 20, 0x33301008);
        circ(c, X, Y, R0 + 16, INK);
        gcirc(c, X, Y, R0 + 12, 0xFFF4F6FF, 0xFFC9D0E8);
    }

    protected void board(Canvas c, int i) {
        float d = 360f / cuts[i];
        for (int k = 0; k < cuts[i]; k++) {
            float m = ((k + 0.5f) * d - 90) / 57.29578f, off = took[i][k] ? 12 : 0, x = X + cos(m) * off, y = Y + sin(m) * off;
            pie(c, x, y, R0, k * d - 90, d, took[i][k] ? 0xFFFFE9A0 : 0xFFE0A050);
            pie(c, x, y, R0 - 11, k * d - 90, d, took[i][k] ? 0xFFFF9A5A : 0xFFFFC94F);
            float a = (k * d - 90) / 57.29578f, b = ((k + 1) * d - 90) / 57.29578f;
            line(c, x, y, x + cos(a) * R0, y + sin(a) * R0, 3, 0xFF8A4A20);
            line(c, x, y, x + cos(b) * R0, y + sin(b) * R0, 3, 0xFF8A4A20);
            circ(c, x + cos(m) * R0 * 0.62f, y + sin(m) * R0 * 0.62f, cuts[i] > 8 ? 9 : 13, 0xFFD8404A);
            if (cuts[i] <= 8) circ(c, x + cos(m) * R0 * 0.3f, y + sin(m) * R0 * 0.3f, 5, 0xFF4F9A3A);
        }
        sign(c, 498, 104, 170, 168);
        text(c, "TAKE", 498, 44, 22, 0xFF8A6AA8);
        text(c, String.valueOf(top[i]), 498, 82, 48, 0xFFE8344F);
        line(c, 470, 110, 526, 110, 6, 0xFF3A2A5E);
        text(c, String.valueOf(low[i]), 498, 138, 48, 0xFF3A2A5E);
        text(c, Tr.f("slices: #", cuts[i]), 498, 173, fit(Tr.f("slices: #", cuts[i]), 21, 118), 0xFF6A4A88);
        text(c, String.valueOf(count(i)), 440, 256, 44, 0xFFB0402E);
        okay(c, 532, 262, 100, 84);
    }
}
