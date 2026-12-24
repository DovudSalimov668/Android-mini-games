package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** The crocodile always eats the bigger side. That is how one remembers &lt; and &gt;. */
public class HungryCroc extends Lesson {
    final String[][] txt = new String[4][2];
    final float[][] val = new float[4][2];
    final int[] pile = new int[4];
    /** -1 left, 0 the same, 1 right. */
    final int[] turnTo = {1, 1, 1, 1};
    final float[] bite = new float[4], in = new float[4];
    final boolean[] stale = new boolean[4];

    protected void init() {
        theme = Scene.JUNGLE;
        paper = 0xFFBFE8A0;
        desk = 0xFF2F6A4A;
        limit = 70;
        for (int i = 0; i < n; i++) ask(i);
    }

    private void side(int i, int s, String t, float v) {
        txt[i][s] = t;
        val[i][s] = v;
    }

    private void sum(int i, int s, int most) {
        int a = 1 + ri(most - 1), b = 1 + ri(most - a);
        if (chance(0.5f)) side(i, s, a + " + " + b, a + b);
        else side(i, s, a + b + " − " + b, a);
    }

    private void times(int i, int s) {
        int a = 2 + ri(8), b = 2 + ri(8);
        side(i, s, a + Sums.times() + b, a * b);
    }

    private void measure(int i, int s, int kind) {
        // length, weight, time, fractions: the same thing in two units
        int a = 1 + ri(4), d = ri(5) * 10 - 20;
        if (kind == 0) side(i, s, s == 0 ? Tr.f("# m", a) : Tr.f("# cm", (int) val[i][0] + d), s == 0 ? a * 100 : val[i][0] + d);
        else if (kind == 1) side(i, s, s == 0 ? Tr.f("# kg", a) : Tr.f("# g", (int) val[i][0] + d * 10), s == 0 ? a * 1000 : val[i][0] + d * 10);
        else if (kind == 2) side(i, s, s == 0 ? Tr.f("# h", a) : Tr.f("# min", (int) val[i][0] + d), s == 0 ? a * 60 : val[i][0] + d);
        else if (kind == 3) {
            int p = 1 + ri(3), q = p + 1 + ri(8);
            side(i, s, p + "/" + q, p / (float) q);
        } else {
            int x = 2 + ri(7), y = 2 + ri(7);
            side(i, s, x + Sums.times() + y + " + " + (1 + ri(9)), 0);
            String t = txt[i][s];
            val[i][s] = x * y + Integer.parseInt(t.substring(t.lastIndexOf(' ') + 1));
        }
    }

    void ask(int i) {
        int g = grade[i];
        pile[i] = 0;
        in[i] = 0;
        stale[i] = false;
        if (g == 0) {
            if (right[i] < 5) {
                pile[i] = 1 + ri(3);
                int a = 1 + ri(9), b = chance(0.2f) ? a : Math.max(1, Math.min(10, a + ri(7) - 3));
                side(i, 0, "" + a, a);
                side(i, 1, "" + b, b);
            } else {
                for (int s = 0; s < 2; s++) {
                    int a = 1 + ri(20);
                    side(i, s, "" + a, a);
                }
                if (right[i] > 9) sum(i, ri(2), 10);
            }
        } else if (g == 1) {
            if (chance(0.45f)) {
                // numbers with the same digits the other way round
                int a = 1 + ri(9), b = 1 + ri(9);
                side(i, 0, "" + (a * 10 + b), a * 10 + b);
                side(i, 1, "" + (chance(0.6f) ? b * 10 + a : a * 10 + ri(10)), 0);
                val[i][1] = Integer.parseInt(txt[i][1]);
            } else {
                sum(i, 0, 20);
                if (chance(0.5f)) sum(i, 1, 20);
                else {
                    int a = Math.max(1, (int) val[i][0] + ri(5) - 2);
                    side(i, 1, "" + a, a);
                }
            }
        } else if (g == 2) {
            times(i, 0);
            if (chance(0.6f)) times(i, 1);
            else {
                int a = Math.max(2, (int) val[i][0] + ri(9) - 4);
                side(i, 1, "" + a, a);
            }
        } else {
            int kind = ri(5);
            measure(i, 0, kind);
            measure(i, 1, kind);
        }
        if (g > 0 && chance(0.5f) && g < 3) {
            String t = txt[i][0];
            float v = val[i][0];
            side(i, 0, txt[i][1], val[i][1]);
            side(i, 1, t, v);
        }
    }

    int truth(int i) {
        float d = val[i][1] - val[i][0];
        return Math.abs(d) < 0.0001f ? 0 : d > 0 ? 1 : -1;
    }

    @Override
    protected void tapped(int i, float x, float y) {
        int s = y > 242 && Math.abs(x - MX) < 76 ? 0 : x < MX ? -1 : 1;
        turnTo[i] = s;
        bite[i] = 1;
        String all = txt[i][0] + (truth(i) == 0 ? " = " : truth(i) > 0 ? " < " : " > ") + txt[i][1];
        if (s == truth(i)) {
            snd(s == 0 ? Sfx.BURP : Sfx.CHOMP);
            good(i, s == 0 ? MX : s < 0 ? 200 : 502, 120);
            ask(i);
        } else {
            bad(i, all, Tr.t("The open mouth looks at the bigger side."));
            stale[i] = true;
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (!every(i, dt, 1.6f, 4.2f - sk[i] * 1.6f)) return;
        int s = knows(i) ? truth(i) : ri(3) - 1;
        tapped(i, s == 0 ? MX : s < 0 ? 190 : 510, s == 0 ? 290 : 120);
    }

    protected void tick(float dt) {
        for (int i = 0; i < n; i++) {
            bite[i] = Math.max(0, bite[i] - dt * 2);
            in[i] = Math.min(1, in[i] + dt * 4);
            if (stale[i] && card[i] <= 0) ask(i);
        }
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFFD8F4B0, 0xFF8FCF7A);
        gbox(c, -500, 196, 1100, 800, 0, 0xFF6FC8D8, 0xFF3F94B4);
        for (int k = 0; k < 12; k++) oval(c, -60 + k * 66, 210 + k * 37 % 110, 17, 3, 0x55FFFFFF);
        for (int k = 0; k < 8; k++) Scene.bush(c, -30 + k * 96, 196, 0.42f + k % 3 * 0.1f, 0xFF5FAF5A);
    }

    private void plate(Canvas c, int i, int s) {
        float x = s == 0 ? 200 : 502, y = 118, k = 0.7f + 0.3f * in[i];
        oval(c, x, y + 66, 82, 15, 0x33203010);
        oval(c, x, y + 56, 84, 17, INK);
        oval(c, x, y + 55, 80, 13, 0xFFFFF8EA);
        if (pile[i] > 0) {
            int m = (int) val[i][s];
            for (int q = 0; q < m; q++) Pic.draw(c, pile[i] == 1 ? 22 : pile[i] == 2 ? 23 : 34, x - 50 + q % 4 * 33 + q / 4 % 2 * 12, y + 38 - q / 4 * 32, 0.36f);
            circ(c, x, y + 66, 17, INK);
            circ(c, x, y + 66, 14.5f, 0xFFFFD23F);
            text(c, txt[i][s], x, y + 66, 21, INK);
        } else {
            sign(c, x, y, 158, 78);
            text(c, txt[i][s], x, y + 1, fit(txt[i][s], 46, 134) * k, 0xFF3A2A5E);
        }
    }

    protected void board(Canvas c, int i) {
        plate(c, i, 0);
        plate(c, i, 1);
        // the crocodile: two jaws that open towards one side
        int s = turnTo[i] == 0 ? 1 : turnTo[i];
        float open = turnTo[i] == 0 ? 5 : 30 + sin(time * 4 + i) * 3 - (bite[i] > 0.5f ? 26 : 0), x = MX, y = 172, d = s;
        // its back in the water
        for (int q = 2; q >= 0; q--) {
            float bx0 = x - d * (56 + q * 24), r = 21 - q * 5;
            circ(c, bx0, y + 26, r + 3, INK);
            circ(c, bx0, y + 26, r, 0xFF559A42);
            poly(c, 0xFF2F6E38, bx0 - 6, y + 10 + q * 4, bx0 + 6, y + 10 + q * 4, bx0, y - 1 + q * 4);
        }
        oval(c, x - d * 60, y + 42, 74, 12, 0xFF4FA8C4);
        // the red inside
        float hx0 = x - d * 22;
        poly(c, 0xFFD8445A, hx0, y - 12, x + d * 34, y - open * 0.8f, x + d * 34, y + open * 0.8f, hx0, y + 12);
        for (int e = -1; e <= 1; e += 2) {
            float ey = y + e * open, tip = x + d * 74;
            float[] p = {hx0 - d * 18, y + e * 25, hx0 + d * 8, y + e * (29 + open * 0.2f), tip - d * 16, ey + e * 21, tip, ey + e * 14, tip + d * 2, ey + e * 3, hx0 + d * 12, y + e * 3, hx0 - d * 20, y};
            opoly(c, e < 0 ? 0xFF6BB852 : 0xFF559A42, 5, p, 7);
            for (int q = 0; q < 5; q++) {
                float f = 0.24f + q * 0.17f, tx = hx0 + d * 12 + (tip - hx0 - d * 12) * f, ty = y + e * (3 + open * f);
                poly(c, WHITE, tx - 5.5f, ty, tx + 5.5f, ty, tx, ty - e * 11);
            }
        }
        circ(c, x + d * 62, y - open - 18, 4, 0xFF2F6E38);
        circ(c, hx0 + d * 2, y - 34, 17, INK);
        circ(c, hx0 + d * 2, y - 34, 14, 0xFF6BB852);
        circ(c, hx0 + d * 5, y - 35, 9.5f, 0xFFFFF3B0);
        oval(c, hx0 + d * 7, y - 35, 2.8f, 6.5f, INK);
        oval(c, x - d * 20, y + 44, 40, 5, 0x66BFEFFF);
        key(c, MX, 288, 132, 56, 0xFFFFB02E, "=", 48, false);
        text(c, "tap the bigger side", MX, 30, fit("tap the bigger side", 20, 300), 0xFF3F6A3A);
        text(c, "the same", MX, 248, 17, 0xFFE8F8FF);
    }
}
