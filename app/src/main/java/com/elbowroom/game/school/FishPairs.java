package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Two fish that make the wanted number together. */
public class FishPairs extends Lesson {
    static final int M = 7;
    static final int[] TINT = {0xFFFF8A4A, 0xFFFFC93F, 0xFF5FC8FF, 0xFFFF7FB4, 0xFF7FE09A, 0xFFB98CFF, 0xFFFF6B6B};
    final float[][] x = new float[4][M], y = new float[4][M], v = new float[4][M], gone = new float[4][M];
    final int[][] num = new int[4][M];
    final int[] want = new int[4], pick = {-1, -1, -1, -1}, was = new int[4];

    protected void init() {
        theme = Scene.DEEP;
        paper = 0xFF2F8FD0;
        desk = 0xFF1A4A80;
        limit = 75;
        for (int i = 0; i < n; i++) {
            target(i);
            for (int k = 0; k < M; k++) {
                y[i][k] = 104 + k * 34;
                x[i][k] = rr(L + 30, R - 30);
                v[i][k] = rr(16, 34) * (chance(0.5f) ? 1 : -1);
                number(i, k);
            }
            help(i);
        }
    }

    boolean product(int i) {
        return grade[i] == 3;
    }

    void target(int i) {
        int g = grade[i], old = want[i];
        do {
            if (g == 0) want[i] = right[i] < 4 ? 10 : 6 + ri(7);
            else if (g == 1) want[i] = right[i] < 4 ? 20 : chance(0.5f) ? 100 : 11 + ri(9);
            else if (g == 2) want[i] = chance(0.5f) ? 100 : 30 + ri(60);
            else want[i] = new int[]{12, 18, 20, 24, 28, 30, 32, 36, 40, 42, 48, 54, 56, 63, 72}[ri(15)];
        } while (want[i] == old && (g > 1 || right[i] >= 4));
    }

    /** A number that could be part of a pair. */
    void number(int i, int k) {
        int w = want[i];
        if (product(i)) {
            int d;
            do d = 2 + ri(11); while (chance(0.7f) && (w % d != 0 || w / d > 12));
            num[i][k] = d;
        } else if (w == 100 && grade[i] == 1) num[i][k] = 10 * (1 + ri(9));
        else if (w == 100) num[i][k] = 5 * (2 + ri(17));
        else num[i][k] = 1 + ri(w - 1);
    }

    int other(int i, int a) {
        return product(i) ? want[i] % a == 0 ? want[i] / a : -1 : want[i] - a;
    }

    /** There is always a pair in the water. */
    void help(int i) {
        for (int a = 0; a < M; a++) for (int b = 0; b < a; b++) if (gone[i][a] <= 0 && gone[i][b] <= 0 && num[i][b] == other(i, num[i][a])) return;
        int a = ri(M), b = (a + 1 + ri(M - 1)) % M;
        if (product(i)) {
            do num[i][a] = 2 + ri(8); while (want[i] % num[i][a] != 0 || want[i] / num[i][a] > 12);
        }
        num[i][b] = other(i, num[i][a]);
        if (num[i][b] <= 0) {
            num[i][a] = Math.max(1, want[i] / 2);
            num[i][b] = other(i, num[i][a]);
        }
    }

    String sum(int i, int a, int b) {
        return a + (product(i) ? Sums.times() : " + ") + b;
    }

    @Override
    protected void tapped(int i, float px0, float py0) {
        int f = -1;
        float best = 52;
        for (int k = 0; k < M; k++) if (gone[i][k] <= 0) {
            float d = dist(px0, py0, x[i][k], y[i][k]);
            if (d < best) {
                best = d;
                f = k;
            }
        }
        if (f < 0) return;
        if (pick[i] < 0 || pick[i] == f) {
            pick[i] = pick[i] == f ? -1 : f;
            snd(Sfx.BUBBLE);
            return;
        }
        int a = num[i][pick[i]], b = num[i][f];
        if (b == other(i, a)) {
            good(i, x[i][f], y[i][f]);
            snd(Sfx.SPLASH);
            pop(i, x[i][f], y[i][f], 0xFFBFF0FF, 12);
            gone[i][f] = gone[i][pick[i]] = 0.7f;
            was[i]++;
            if (was[i] % 2 == 0 || right[i] >= 4) target(i);
        } else {
            int r = product(i) ? a * b : a + b;
            bad(i, sum(i, a, b) + " = " + r, other(i, a) > 0 ? Tr.f("We need #. The friend of # is #.", want[i], a, other(i, a)) : Tr.f("We need #.", want[i]));
        }
        pick[i] = -1;
    }

    @Override
    protected void think(int i, float dt) {
        if (!every(i, dt, 1.1f, 3 - sk[i])) return;
        if (pick[i] >= 0) {
            int k = ri(M);
            if (knows(i)) for (int j = 0; j < M; j++) if (j != pick[i] && gone[i][j] <= 0 && num[i][j] == other(i, num[i][pick[i]])) k = j;
            if (k != pick[i] && gone[i][k] <= 0) tapped(i, x[i][k], y[i][k]);
            return;
        }
        for (int a = 0; a < M; a++) for (int b = 0; b < a; b++) if (gone[i][a] <= 0 && gone[i][b] <= 0 && num[i][b] == other(i, num[i][a])) {
            tapped(i, x[i][a], y[i][a]);
            return;
        }
    }

    protected void tick(float dt) {
        for (int i = 0; i < n; i++) {
            boolean fresh = false;
            for (int k = 0; k < M; k++) {
                if (gone[i][k] > 0) {
                    gone[i][k] -= dt;
                    if (gone[i][k] <= 0) {
                        v[i][k] = rr(16, 34) * (chance(0.5f) ? 1 : -1);
                        x[i][k] = v[i][k] > 0 ? L - 20 : R + 20;
                        number(i, k);
                        fresh = true;
                    }
                    continue;
                }
                x[i][k] += v[i][k] * dt;
                if (x[i][k] > R + 24) x[i][k] = L - 22;
                if (x[i][k] < L - 24) x[i][k] = R + 22;
            }
            if (fresh) help(i);
        }
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFF6FD0F0, 0xFF155A98);
        for (int k = 0; k < 9; k++) line(c, -100 + k * 110, 360, -100 + k * 110 + sin(k * 2.1f) * 16, 316 - k * 17 % 40, 9, 0xFF2F9A6A);
        gbox(c, -500, 326, 1100, 800, 0, 0xFFE8D08A, 0xFFC8A860);
        for (int k = 0; k < 16; k++) circ(c, -60 + k * 47, 70 + k * 83 % 220, 3 + k % 4 * 2, 0x33FFFFFF);
    }

    protected void board(Canvas c, int i) {
        // nobody swims over the face
        c.save();
        c.clipRect(L - 2, -400, 1100, 800);
        for (int k = 0; k < M; k++) if (gone[i][k] <= 0) {
            float fx0 = x[i][k], fy = y[i][k] + sin(time * 2 + k) * 4, d = v[i][k] > 0 ? 1 : -1, wag = sin(time * 9 + k) * 5;
            boolean on = pick[i] == k;
            if (on) circ(c, fx0, fy, 42, 0x66FFFFFF);
            poly(c, INK, fx0 - d * 22, fy, fx0 - d * 44, fy - 19 + wag, fx0 - d * 44, fy + 19 + wag);
            poly(c, shade(TINT[k], 0.12f), fx0 - d * 24, fy, fx0 - d * 40, fy - 13 + wag, fx0 - d * 40, fy + 13 + wag);
            oval(c, fx0, fy, 34, 23, on ? GOLD : INK);
            oval(c, fx0, fy, 30.5f, 19.5f, TINT[k]);
            oval(c, fx0 - 4, fy - 9, 15, 5, 0x55FFFFFF);
            circ(c, fx0 + d * 22, fy - 5, 4.5f, WHITE);
            circ(c, fx0 + d * 23, fy - 5, 2.4f, INK);
            otext(c, String.valueOf(num[i][k]), fx0 - d * 4, fy + 1, 24, WHITE);
        }
        c.restore();
        sign(c, MX, 44, 300, 62);
        String a = pick[i] < 0 ? "?" : String.valueOf(num[i][pick[i]]);
        text(c, a + (product(i) ? Sums.times() : " + ") + "? = " + want[i], MX, 45, 38, 0xFF3A2A5E);
    }
}
