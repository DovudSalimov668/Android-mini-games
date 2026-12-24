package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** The wagons follow a rule. Which number is missing? */
public class NumberTrain extends Lesson {
    static final int W5 = 5;
    final int[][] num = new int[4][W5], opt = new int[4][];
    final int[] gap = new int[4];
    final String[] rule = new String[4];
    final float[] roll = new float[4], away = new float[4];
    final boolean[] stale = new boolean[4], full = new boolean[4];

    protected void init() {
        theme = Scene.DESERT;
        paper = 0xFFFFE8B8;
        desk = 0xFF9A5A3A;
        limit = 75;
        for (int i = 0; i < n; i++) ask(i);
    }

    private void steps(int i, int first, int d) {
        for (int k = 0; k < W5; k++) num[i][k] = first + d * k;
        rule[i] = Tr.f(d > 0 ? "Every wagon is # more." : "Every wagon is # less.", Math.abs(d));
    }

    void ask(int i) {
        int g = grade[i], k = ri(100), d;
        if (g == 0) {
            d = right[i] < 4 ? 1 : 1 + ri(2);
            if (chance(0.35f)) steps(i, 5 + 4 * d + ri(6), -d);
            else steps(i, ri(9), d);
        } else if (g == 1) {
            d = new int[]{2, 3, 4, 5, 10}[ri(5)];
            if (chance(0.4f)) steps(i, 4 * d + ri(20), -d);
            else steps(i, ri(d == 10 ? 50 : 24), d);
        } else if (g == 2) {
            d = 3 + ri(7);
            if (k < 50) {
                steps(i, d * (1 + ri(5)), d);
                rule[i] = Tr.f("These are steps of #, as in the times table.", d);
            } else if (k < 75) steps(i, 40 + ri(50) + 4 * d, -d);
            else steps(i, 11 + ri(40), d + 6);
        } else if (k < 30) {
            int a = 1 + ri(5), m = chance(0.6f) ? 2 : 3;
            for (int q = 0; q < W5; q++) num[i][q] = (int) (a * Math.pow(m, q) + 0.5);
            rule[i] = Tr.f("Every wagon is # times as big.", m);
        } else if (k < 60) {
            int a = ri(12);
            num[i][0] = a;
            for (int q = 1; q < W5; q++) num[i][q] = num[i][q - 1] + q * (k < 45 ? 1 : 2);
            rule[i] = Tr.t("The steps grow: every one is bigger than the one before.");
        } else if (k < 80) {
            int a = 1 + ri(6);
            for (int q = 0; q < W5; q++) num[i][q] = (a + q) * (a + q);
            rule[i] = Tr.t("A number times itself: 1, 4, 9, 16, 25, 36...");
        } else {
            int a = 1 + ri(6), b = 1 + ri(6);
            num[i][0] = a;
            num[i][1] = a + b;
            for (int q = 2; q < W5; q++) num[i][q] = num[i][q - 1] + num[i][q - 2];
            rule[i] = Tr.t("Every wagon is the sum of the two before it.");
        }
        gap[i] = right[i] < 3 ? 2 + ri(3) : ri(W5);
        opt[i] = Sums.choices(rnd, num[i][gap[i]], 3);
        roll[i] = 1;
        away[i] = 0;
        stale[i] = full[i] = false;
    }

    float ox(int k) {
        return 226 + k * 125;
    }

    @Override
    protected void tapped(int i, float x, float y) {
        if (away[i] > 0 || y < 226) return;
        for (int k = 0; k < 3; k++) if (Math.abs(x - ox(k)) < 60) {
            int v = num[i][gap[i]];
            if (opt[i][k] == v) {
                good(i, 238 + gap[i] * 80, 110);
                snd(Sfx.WHISTLE);
                full[i] = true;
                away[i] = 0.01f;
            } else {
                String all = "";
                for (int q = 0; q < W5; q++) all += (q > 0 ? "  " : "") + num[i][q];
                bad(i, all, rule[i]);
                stale[i] = true;
            }
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (away[i] > 0 || !every(i, dt, 1.8f, 4.8f - sk[i] * 1.8f)) return;
        int k = ri(3);
        if (knows(i)) for (int j = 0; j < 3; j++) if (opt[i][j] == num[i][gap[i]]) k = j;
        tapped(i, ox(k), 280);
    }

    protected void tick(float dt) {
        for (int i = 0; i < n; i++) {
            roll[i] = Math.max(0, roll[i] - dt * 1.7f);
            if (away[i] > 0) {
                away[i] += dt * 1.5f;
                if (away[i] > 1) ask(i);
            }
            if (stale[i] && card[i] <= 0) ask(i);
        }
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFF8FD8F0, 0xFFFFF0C8);
        for (int k = 0; k < 7; k++) {
            float x = -40 + k * 120, h = 40 + k * 37 % 46;
            poly(c, 0xFFF0C080, x - h * 1.4f, 170, x, 170 - h, x + h * 1.4f, 170);
        }
        gbox(c, -500, 168, 1100, 800, 0, 0xFFF0CC88, 0xFFD8A058);
        for (int k = -20; k < 40; k++) box(c, k * 34, 192, k * 34 + 18, 204, 2, 0xFF8A5A34);
        rect(c, -500, 190, 1100, 194, 0xFF8A93A8);
        Scene.cactus(c, 150, 178, 0.55f);
        Scene.cactus(c, 560, 180, 0.7f);
    }

    protected void board(Canvas c, int i) {
        float off = roll[i] * roll[i] * 560 - away[i] * away[i] * 620, spin = time * 4 + off * 0.08f;
        c.save();
        c.clipRect(L - 2, -400, 1100, 800);
        c.translate(off, roll[i] > 0 || away[i] > 0 ? sin(time * 30) * 1.2f : 0);
        // the engine pulls to the left
        obox(c, 122, 122, 176, 172, 9, COL[i]);
        obox(c, 154, 96, 188, 172, 7, shade(COL[i], 0.15f));
        box(c, 160, 104, 182, 128, 4, 0xFFBFEFFF);
        obox(c, 130, 96, 144, 124, 3, 0xFF3A3658);
        for (int k = 0; k < 3; k++) circ(c, 137 + k * 10 + time * 30 % 10, 86 - k * 13 - time * 26 % 13, 6 + k * 3, alpha(WHITE, 0.6f - k * 0.17f));
        for (int k = 0; k < 2; k++) wheel(c, 136 + k * 32, 178, 11, spin);
        for (int k = 0; k < W5; k++) {
            float x = 238 + k * 80;
            line(c, x - 46, 166, x - 34, 166, 6, INK);
            boolean gapHere = k == gap[i] && !full[i];
            obox(c, x - 36, 112, x + 36, 170, 9, gapHere ? 0xFFFFF4D0 : Look.PAINT[(k * 2 + 1) % 8]);
            String s = gapHere ? "?" : String.valueOf(num[i][k]);
            if (gapHere) {
                frame(c, x - 36, 112, x + 36, 170, 9, 4, 0xFFE8344F);
                text(c, s, x, 141 + sin(time * 5) * 2, 40, 0xFFE8344F);
            } else otext(c, s, x, 141, fit(s, 32, 62), WHITE);
            wheel(c, x - 20, 178, 9, spin);
            wheel(c, x + 20, 178, 9, spin);
        }
        c.restore();
        text(c, "which number is missing?", MX, 40, fit("which number is missing?", 25, 440), 0xFF8A4A2A);
        for (int k = 0; k < 3; k++) key(c, ox(k), 276, 110, 72, new int[]{0xFFFF7A8A, 0xFF5FB4FF, 0xFF7ADF8A}[k], String.valueOf(opt[i][k]), 42, away[i] > 0);
    }

    private static void wheel(Canvas c, float x, float y, float r, float a) {
        circ(c, x, y, r + 2, INK);
        circ(c, x, y, r - 1, 0xFFB9C3D6);
        line(c, x - cos(a) * r * 0.7f, y - sin(a) * r * 0.7f, x + cos(a) * r * 0.7f, y + sin(a) * r * 0.7f, 2.4f, 0xFF5A6078);
        circ(c, x, y, r * 0.3f, INK);
    }
}
