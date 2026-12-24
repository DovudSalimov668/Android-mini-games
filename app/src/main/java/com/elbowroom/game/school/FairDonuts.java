package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Share the donuts fairly. What is left over? */
public class FairDonuts extends Quest {
    final int[] all = new int[4], by = new int[4];
    /** The two dials: for everybody, and left over. */
    final int[][] dial = new int[4][2];

    protected void init() {
        theme = Scene.CANDY;
        paper = 0xFFFFE0EC;
        desk = 0xFFA84A7A;
        span = 1.6f;
        begin(85);
    }

    void ask(int i) {
        int l = lv(i), was = all[i] * 100 + by[i], q, r;
        do {
            by[i] = 2 + ri(l == 0 ? 3 : l == 1 ? 7 : 8);
            q = l == 0 ? 1 + ri(4) : l == 1 ? 2 + ri(6) : 3 + ri(10);
            r = l == 0 && right[i] < 5 ? 0 : ri(by[i]);
            all[i] = q * by[i] + r;
        } while (all[i] * 100 + by[i] == was || all[i] < 4 || all[i] > (l == 2 ? 99 : 48));
        dial[i][0] = dial[i][1] = 0;
    }

    static float dx(int k) {
        return 330 + k * 118;
    }

    @Override
    void touch(int i, float x, float y) {
        if (y < 196) return;
        if (x > 500) {
            check(i);
            return;
        }
        for (int k = 0; k < 2; k++) if (Math.abs(x - dx(k)) < 58) {
            dial[i][k] = (int) clamp(dial[i][k] + (y < 272 ? 1 : -1), 0, 99);
            snd(Sfx.TICK);
        }
    }

    private void check(int i) {
        int q = all[i] / by[i], r = all[i] % by[i];
        if (dial[i][0] == q && dial[i][1] == r) {
            snd(Sfx.CHOMP);
            win(i, 350, 120);
        } else lose(i, all[i] + Sums.over() + by[i] + " = " + q + (r > 0 ? " " + Tr.f("(rest #)", r) : ""),
                r > 0 ? Tr.f("# goes into # # times: that is #. # are left. The rest is always smaller than the divisor.", by[i], all[i], q, by[i] * q, r) : Tr.f("#: nothing is left.", by[i] + Sums.times() + q + " = " + all[i]));
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 0.25f, 0.8f - sk[i] * 0.3f)) return;
        int[] want = {all[i] / by[i], all[i] % by[i]};
        for (int k = 0; k < 2; k++) if (dial[i][k] != want[k]) {
            touch(i, dx(k), dial[i][k] < want[k] ? 230 : 300);
            return;
        }
        if (!knows(i)) dial[i][1]++;
        check(i);
    }

    @Override
    protected int goal() {
        return 7;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        for (int k = -6; k < 14; k++) rect(c, k * 60, -400, k * 60 + 30, 800, 0x55FFFFFF);
        gbox(c, -500, 190, 1100, 800, 0, 0xFFE0A070, 0xFFA8683E);
        gbox(c, -500, 184, 1100, 198, 0, 0xFFF4C498, 0xFFE0A070);
    }

    private static void donut(Canvas c, float x, float y, float r, int k) {
        circ(c, x, y, r, INK);
        circ(c, x, y, r * 0.86f, new int[]{0xFFFF7FB4, 0xFF8A5434, 0xFFFFE08A}[k % 3]);
        circ(c, x, y, r * 0.3f, 0xFFFFF0E0);
    }

    protected void board(Canvas c, int i) {
        int q = all[i] / by[i];
        String s = all[i] + Sums.over() + by[i] + " = " + dial[i][0] + "  " + Tr.f("(rest #)", dial[i][1]);
        sign(c, MX, 36, 440, 54);
        text(c, s, MX, 37, fit(s, 34, 410), 0xFF3A2A5E);
        // plates in a row, donuts above them; after a right answer they fly to the plates
        float pw = Math.min(78, 456f / by[i]), f = clamp(joy[i] * 2.2f, 0, 1);
        for (int k = 0; k < by[i]; k++) {
            float x = MX + (k - (by[i] - 1) / 2f) * pw;
            oval(c, x, 176, pw * 0.44f, 9, INK);
            oval(c, x, 175, pw * 0.44f - 2, 6.5f, WHITE);
        }
        int most = Math.min(all[i], 48), row = 16;
        float r = most > 32 ? 9 : 10.5f;
        for (int k = 0; k < most; k++) {
            float x = MX + (k % row - (Math.min(row, most) - 1) / 2f) * 28, y = 82 + k / row * 24;
            if (f > 0 && k < q * by[i]) {
                int p = k % by[i], up = k / by[i];
                float tx = MX + (p - (by[i] - 1) / 2f) * pw + (up % 2 == 0 ? -5 : 5), ty = 168 - up * Math.min(9, 60f / q);
                x += (tx - x) * f;
                y += (ty - y) * f;
            }
            donut(c, x, y, r, k);
        }
        String[] name = {"FOR EVERYBODY", "LEFT OVER"};
        for (int k = 0; k < 2; k++) {
            float x = dx(k);
            obox(c, x - 50, 218, x + 50, 326, 14, k == 0 ? 0xFF6F8FE8 : 0xFFE87F9A);
            text(c, name[k], x, 206, fit(name[k], 15, 112), 0xFF5A2A1A);
            poly(c, WHITE, x - 13, 238, x + 13, 238, x, 226);
            poly(c, WHITE, x - 13, 306, x + 13, 306, x, 318);
            box(c, x - 36, 244, x + 36, 300, 9, 0xFFFFFBF0);
            text(c, String.valueOf(dial[i][k]), x, 272, 42, 0xFF3A2A5E);
        }
        text(c, Tr.f("# donuts", all[i]), 194, 244, fit(Tr.f("# donuts", all[i]), 25, 134), WHITE);
        text(c, Tr.f("# plates", by[i]), 194, 280, fit(Tr.f("# plates", by[i]), 25, 134), WHITE);
        okay(c, 546, 270, 80, 90);
    }
}
