package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Written sums, one digit after the other from the right, with something to carry. */
public class ColumnSum extends Quest {
    final int[] a = new int[4], b = new int[4], out = new int[4], done = new int[4];
    /** 0 plus, 1 minus, 2 times. */
    final int[] kind = new int[4];
    final float[] put = new float[4];

    protected void init() {
        theme = Scene.ROOM;
        paper = 0xFFFFFFF4;
        desk = 0xFF4A6A9A;
        begin(90);
    }

    void ask(int i) {
        int g = grade[i], wasA = a[i], wasB = b[i];
        do {
            kind[i] = g == 3 && chance(0.4f) ? 2 : ri(2);
            int most = g == 0 ? 90 : g == 1 ? 99 : g == 2 ? 999 : 9999, least = g < 2 ? 11 : g == 2 ? 105 : 1050;
            if (kind[i] == 2) {
                a[i] = 112 + ri(700);
                b[i] = 3 + ri(7);
                out[i] = a[i] * b[i];
            } else {
                int x = least + ri(most - least), y = (g < 2 ? 5 : least / 3) + ri(most / 2);
                a[i] = kind[i] == 0 ? Math.min(x, y) : Math.max(x, y);
                b[i] = kind[i] == 0 ? Math.max(x, y) - (Math.max(x, y) > most / 2 ? most / 2 : 0) : Math.min(x, y);
                if (kind[i] == 0 && a[i] < b[i]) {
                    int q = a[i];
                    a[i] = b[i];
                    b[i] = q;
                }
                out[i] = kind[i] == 0 ? a[i] + b[i] : a[i] - b[i];
            }
        } while (a[i] == wasA && b[i] == wasB || b[i] < 2 || out[i] < 10 || kind[i] != 2 && out[i] > (g == 0 ? 99 : g == 1 ? 100 : g == 2 ? 999 : 9999) || g == 0 && carries(i));
        done[i] = 0;
    }

    static int digit(int v, int k) {
        for (int q = 0; q < k; q++) v /= 10;
        return v % 10;
    }

    /** What is carried into column k (plus, times) or has been borrowed from it (minus). */
    int carry(int i, int k) {
        int c = 0;
        for (int q = 0; q < k; q++) {
            if (kind[i] == 0) c = (digit(a[i], q) + digit(b[i], q) + c) / 10;
            else if (kind[i] == 1) c = digit(a[i], q) - digit(b[i], q) - c < 0 ? 1 : 0;
            else c = (digit(a[i], q) * b[i] + c) / 10;
        }
        return c;
    }

    private boolean carries(int i) {
        for (int k = 1; k < 4; k++) if (carry(i, k) > 0) return true;
        return false;
    }

    static int length(int v) {
        return String.valueOf(v).length();
    }

    private String why(int i, int k) {
        int x = digit(a[i], k), y = digit(b[i], k), c = carry(i, k);
        if (kind[i] == 2) {
            int v = x * b[i] + c;
            return x + Sums.times() + b[i] + (c > 0 ? " + " + c : "") + " = " + v + ". " + (v > 9 ? Tr.f("Write #, carry #.", v % 10, v / 10) : Tr.f("Write #.", v));
        }
        if (kind[i] == 0) {
            int v = x + y + c;
            return x + " + " + y + (c > 0 ? " + " + c : "") + " = " + v + ". " + (v > 9 ? Tr.f("Write #, carry #.", v % 10, v / 10) : Tr.f("Write #.", v));
        }
        int v = x - c;
        if (v < 0) return Tr.f("There was a 0 here. Borrow further left, then 9 stays: 9 − # = #.", y, 9 - y);
        return (c > 0 ? Tr.f("One was borrowed here: # is left.", v) + " " : "") + (v < y ? Tr.f("Borrow ten: # − # = #.", v + 10, y, v + 10 - y) : v + " − " + y + " = " + (v - y) + ".");
    }

    @Override
    void touch(int i, float x, float y) {
        int d = key(x, y);
        if (d < 0 || d > 9) return;
        int k = done[i];
        if (digit(out[i], k) == d) {
            done[i]++;
            put[i] = 1;
            snd(Sfx.TAP);
            if (done[i] == length(out[i])) win(i, MX, 120);
        } else lose(i, a[i] + (kind[i] == 0 ? " + " : kind[i] == 1 ? " − " : Sums.times()) + b[i] + " = " + out[i], why(i, k));
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 0.8f, 2.4f - sk[i])) return;
        int d = digit(out[i], done[i]);
        if (!chance(0.86f + 0.13f * sk[i])) d = ri(10);
        touch(i, keyX(d), keyY(d));
    }

    @Override
    void life(float dt) {
        for (int i = 0; i < n; i++) put[i] = Math.max(0, put[i] - dt * 4);
    }

    @Override
    protected int goal() {
        return 6;
    }

    static final float S = 38;

    @Override
    protected boolean pretty(int i) {
        return open(i) && done[i] == 2;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        // a page of squared paper
        for (int k = -14; k < 32; k++) line(c, k * S, -400, k * S, 800, 1.5f, 0x885F9FD8);
        for (int k = -12; k < 22; k++) line(c, -500, k * S, 1100, k * S, 1.5f, 0x885F9FD8);
        line(c, 540, -400, 540, 800, 2.5f, 0x99FF5F5F);
    }

    private void row(Canvas c, int v, float y, int from) {
        for (int k = 0; k < length(v); k++) if (k < from) text(c, String.valueOf(digit(v, k)), 437 - k * S, y, 38, 0xFF2A2A6A);
    }

    protected void board(Canvas c, int i) {
        float y1 = 57, y2 = 95, y3 = 152;
        row(c, a[i], y1, 9);
        row(c, b[i], y2, 9);
        int m = Math.max(length(a[i]), length(out[i]));
        text(c, kind[i] == 0 ? "+" : kind[i] == 1 ? "−" : "×", 437 - m * S, 76, 36, 0xFF2A2A6A);
        line(c, 437 - m * S + 6, 118, 458, 118, 4, 0xFF2A2A6A);
        for (int k = 0; k < length(out[i]); k++) {
            float x = 437 - k * S;
            if (k < done[i]) text(c, String.valueOf(digit(out[i], k)), x, y3 - 14 - (k == done[i] - 1 ? put[i] * 8 : 0), 38, joy[i] > 0 ? 0xFF2FA85A : 0xFF3A3AC8);
            else if (k == done[i]) {
                box(c, x - 17, 121, x + 17, 157, 6, 0x33E8344F);
                frame(c, x - 17, 121, x + 17, 157, 6, 3, 0xFFE8344F);
            }
        }
        // small helpers above the column that is being worked on
        int cr = done[i] > 0 && done[i] < 5 ? carry(i, done[i]) : 0;
        if (cr > 0 && open(i) && done[i] <= length(a[i])) {
            if (kind[i] == 1) circ(c, 437 - done[i] * S, 34, 4, 0xFFE8344F);
            else text(c, String.valueOf(cr), 437 - done[i] * S + 10, 34, 20, 0xFFE8344F);
        }
        // left of the sign, which moves away with every digit
        float free = 437 - m * S - 16, hx = (free + 116) / 2;
        text(c, "from right to left", hx, 57, fit("from right to left", 21, free - 122), 0xFF4A5A9A);
        arrow(c, hx, 92, 24, 3.1416f, 0xFF7F9FE0);
        keys(c, false);
    }
}
