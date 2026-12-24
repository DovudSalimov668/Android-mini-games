package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Turn the hands of a real clock to the time that is asked for. */
public class ClockHands extends Lesson {
    static final float X = 236, Y = 172, R0 = 122;
    final int[] hour = new int[4], min = new int[4], wantH = new int[4], wantM = new int[4], grab = {-1, -1, -1, -1};
    final String[] ask1 = new String[4], ask2 = new String[4];
    final float[] wait = new float[4], tries = new float[4];
    final boolean[] told = new boolean[4];

    protected void init() {
        theme = Scene.ROOM;
        paper = 0xFFFFE9C8;
        desk = 0xFF7A4A6A;
        limit = 80;
        for (int i = 0; i < n; i++) {
            hour[i] = 12;
            ask(i);
        }
    }

    int snap(int i) {
        return grade[i] == 0 ? 60 : grade[i] == 1 ? 15 : grade[i] == 2 ? 5 : 5;
    }

    static String clock(int h, int m) {
        return h + ":" + (m < 10 ? "0" : "") + m;
    }

    void ask(int i) {
        int old = wantH[i] * 60 + wantM[i];
        do {
            wantH[i] = 1 + ri(12);
            wantM[i] = grade[i] == 0 ? 0 : grade[i] == 1 ? 15 * ri(right[i] < 4 ? 2 : 4) * (right[i] < 4 ? 2 : 1) : 5 * ri(12);
        } while (wantH[i] * 60 + wantM[i] == old || wantH[i] == hour[i] && wantM[i] == min[i]);
        ask1[i] = Tr.t("SET THE CLOCK TO");
        ask2[i] = clock(wantH[i], wantM[i]);
        if (grade[i] == 3) {
            // a little sum: what time will it be?
            int d = 5 * (3 + ri(16)), was = (wantH[i] % 12 * 60 + wantM[i] - d + 720) % 720, h = was / 60 == 0 ? 12 : was / 60;
            boolean later = chance(0.6f);
            if (!later) {
                was = (wantH[i] % 12 * 60 + wantM[i] + d) % 720;
                h = was / 60 == 0 ? 12 : was / 60;
            }
            ask1[i] = Tr.f(later ? "IT IS #. IN # MINUTES?" : "IT IS #. # MINUTES AGO?", clock(h, was % 60), d);
            ask2[i] = "?";
        }
        wait[i] = 0;
        tries[i] = 0;
        told[i] = false;
    }

    private float minuteAngle(int i) {
        return min[i] * 6;
    }

    private float hourAngle(int i) {
        return hour[i] % 12 * 30 + min[i] * 0.5f;
    }

    @Override
    protected void tapped(int i, float x, float y) {
        float d = dist(x, y, X, Y);
        if (d > R0 + 40) return;
        // The short red hand near the middle, the long blue one near the rim.
        grab[i] = grade[i] == 0 || d < R0 * 0.62f ? 0 : 1;
        turnHand(i, x, y);
    }

    private void turnHand(int i, float x, float y) {
        float a = (ang(x - X, y - Y) * 57.29578f + 90 + 360) % 360;
        int h = hour[i], m = min[i];
        if (grab[i] == 0) {
            int k = Math.round((a - (grade[i] == 0 ? 0 : min[i] * 0.5f)) / 30);
            hour[i] = (k % 12 + 12) % 12;
            if (hour[i] == 0) hour[i] = 12;
        } else {
            int s = snap(i);
            min[i] = Math.round(a / 6 / s) * s % 60;
        }
        if (h != hour[i] || m != min[i]) snd(Sfx.TICK);
        wait[i] = 0;
    }

    @Override
    protected void move(int i, float x, float y) {
        if (grab[i] >= 0 && card[i] <= 0) turnHand(i, x, y);
    }

    @Override
    protected void up(int i, float x, float y) {
        grab[i] = -1;
    }

    @Override
    protected void think(int i, float dt) {
        if (!every(i, dt, 0.9f, 2.4f - sk[i])) return;
        // robots turn one hand after the other
        int kind = hour[i] != wantH[i] ? 0 : 1;
        float a = ((kind == 0 ? wantH[i] * 30 + (grade[i] == 0 ? 0 : min[i] * 0.5f) : wantM[i] * 6) - 90 + (knows(i) ? 0 : 30)) / 57.29578f, r = kind == 0 ? 50 : 105;
        tapped(i, X + cos(a) * r, Y + sin(a) * r);
        grab[i] = -1;
    }

    protected void tick(float dt) {
        for (int i = 0; i < n; i++) {
            tries[i] += card[i] > 0 ? 0 : dt;
            boolean ok = hour[i] == wantH[i] && min[i] == wantM[i];
            if (grab[i] < 0 && card[i] <= 0) wait[i] += dt;
            if (ok && wait[i] > 0.25f && card[i] <= 0) {
                snd(Sfx.BELL);
                if (told[i]) row[i] = 0;
                good(i, X, 60);
                ask(i);
            } else if (grade[i] == 3 && tries[i] > 24 && !told[i] && !ok) {
                told[i] = true;
                bad(i, clock(wantH[i], wantM[i]), Tr.t("An hour has 60 minutes. Go to the full hour first, then on."));
            }
        }
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        for (int k = -8; k < 18; k++) rect(c, k * 48, -400, k * 48 + 24, 800, 0x33FFFFFF);
        gbox(c, -500, 306, 1100, 800, 0, 0xFFB9804A, 0xFF8A5A34);
        circ(c, X, Y + 6, R0 + 20, 0x33301008);
        circ(c, X, Y, R0 + 18, INK);
        gcirc(c, X, Y, R0 + 14, 0xFFFFC93F, 0xFFD98A1E);
        circ(c, X, Y, R0 + 2, 0xFFFFFBF0);
        for (int k = 0; k < 60; k++) {
            float a = k * 0.10472f;
            boolean big = k % 5 == 0;
            line(c, X + cos(a) * (R0 - (big ? 12 : 6)), Y + sin(a) * (R0 - (big ? 12 : 6)), X + cos(a) * (R0 - 1), Y + sin(a) * (R0 - 1), big ? 4 : 2, big ? 0xFF3A2A5E : 0xFFB0A8C8);
        }
        for (int k = 1; k <= 12; k++) text(c, String.valueOf(k), X + sin(k * 0.5236f) * (R0 - 27), Y - cos(k * 0.5236f) * (R0 - 27), 25, 0xFF3A2A5E);
        if (grade[i] == 1 || grade[i] == 2) for (int k = 0; k < 12; k++) text(c, String.valueOf(k * 5), X + sin(k * 0.5236f) * (R0 + 8), Y - cos(k * 0.5236f) * (R0 + 8), 11, 0xFF2F6FD8);
    }

    private void hand(Canvas c, float a, float len, float w, int col) {
        float r = (a - 90) / 57.29578f;
        line(c, X, Y, X + cos(r) * len, Y + sin(r) * len, w + 5, INK);
        line(c, X, Y, X + cos(r) * len, Y + sin(r) * len, w, col);
        circ(c, X + cos(r) * len, Y + sin(r) * len, w * 0.85f + 2.5f, INK);
        circ(c, X + cos(r) * len, Y + sin(r) * len, w * 0.85f, light(col, 0.3f));
    }

    protected void board(Canvas c, int i) {
        hand(c, minuteAngle(i), 102, 8, grade[i] == 0 ? 0xFFB8B0CC : 0xFF3F8BFF);
        hand(c, hourAngle(i), 60, 11, 0xFFFF4F5F);
        circ(c, X, Y, 10, INK);
        circ(c, X, Y, 7, GOLD);
        sign(c, 486, 108, 196, 156);
        para(c, ask1[i], 486, 56, grade[i] == 3 ? 19 : 18, 172, 0xFF8A6AA8);
        if (grade[i] == 3) text(c, "?", 486, 150, 52, 0xFF3A2A5E);
        else {
            // hours in red, minutes in blue, like the hands
            String a = String.valueOf(wantH[i]), b = clock(0, wantM[i]).substring(2);
            float wa = width(a, 54), wb = width(b, 54), wc = width(":", 54), l = 486 - (wa + wb + wc) / 2;
            text(c, a, l + wa / 2, 136, 54, 0xFFFF4F5F);
            text(c, ":", l + wa + wc / 2, 132, 54, 0xFF3A2A5E);
            text(c, b, l + wa + wc + wb / 2, 136, 54, 0xFF3F8BFF);
        }
        // what the clock says now
        obox(c, 412, 212, 560, 292, 14, 0xFF2A2448);
        text(c, "NOW", 486, 230, 15, 0xFF9A8AC8);
        text(c, clock(hour[i], min[i]), 486, 262, 38, 0xFF9BFFB4);
    }
}
