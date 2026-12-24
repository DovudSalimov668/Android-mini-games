package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Memory with sums: the task on one card, the answer on the other. Roman numbers, too. */
public class MemoryPairs extends Quest {
    static final int M = 12;
    final String[][] face = new String[4][M];
    final int[][] mate = new int[4][M];
    final boolean[][] gone = new boolean[4][M];
    final float[][] turn = new float[4][M];
    final int[] one = {-1, -1, -1, -1}, two = {-1, -1, -1, -1};
    final float[] wait = new float[4];
    final boolean[][] seen = new boolean[4][M];

    protected void init() {
        theme = Scene.DUSK;
        paper = 0xFFC8D8F8;
        desk = 0xFF3A4A8A;
        span = 0.8f;
        begin(90);
    }

    static String roman(int v) {
        int[] n = {100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] s = {"C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
        StringBuilder b = new StringBuilder();
        for (int k = 0; k < n.length; k++) while (v >= n[k]) {
            b.append(s[k]);
            v -= n[k];
        }
        return b.toString();
    }

    void ask(int i) {
        int g = grade[i];
        java.util.HashSet<String> used = new java.util.HashSet<String>();
        int[] seat = new int[M];
        for (int k = 0; k < M; k++) seat[k] = k;
        for (int k = M - 1; k > 0; k--) {
            int j = ri(k + 1), v = seat[k];
            seat[k] = seat[j];
            seat[j] = v;
        }
        boolean old = g >= 2 && chance(0.35f);
        for (int k = 0; k < M / 2; k++) {
            String a;
            int v;
            do {
                if (old) {
                    v = 1 + ri(g == 2 ? 30 : 100);
                    a = roman(v);
                } else if (g < 2) {
                    Sums s = Sums.of(rnd, g, right[i]);
                    a = s.text;
                    v = s.value;
                } else {
                    int p = 3 + ri(7), q = 3 + ri(g == 2 ? 7 : 12);
                    if (chance(0.7f)) {
                        a = p + Sums.times() + q;
                        v = p * q;
                    } else {
                        a = p * q + Sums.over() + p;
                        v = q;
                    }
                }
            } while (!used.add(String.valueOf(v)));
            int x = seat[k * 2], y = seat[k * 2 + 1];
            face[i][x] = a;
            face[i][y] = String.valueOf(v);
            mate[i][x] = y;
            mate[i][y] = x;
        }
        for (int k = 0; k < M; k++) {
            gone[i][k] = seen[i][k] = false;
            turn[i][k] = 0;
        }
        one[i] = two[i] = -1;
        wait[i] = 0;
    }

    static float cx0(int k) {
        return 172 + k % 4 * 119;
    }

    static float cy0(int k) {
        return 70 + k / 4 * 100;
    }

    @Override
    void touch(int i, float x, float y) {
        if (two[i] >= 0) {
            // a tap turns the two wrong cards back at once
            if (wait[i] < 0.9f) wait[i] = 0;
            return;
        }
        for (int k = 0; k < M; k++) if (!gone[i][k] && k != one[i] && in(x, y, cx0(k), cy0(k), 116, 96)) {
            snd(Sfx.CARD);
            seen[i][k] = true;
            if (one[i] < 0) {
                one[i] = k;
                return;
            }
            two[i] = k;
            wait[i] = mate[i][one[i]] == k ? 0.45f : 1.3f;
            return;
        }
    }

    @Override
    void life(float dt) {
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < M; k++) turn[i][k] = clamp(turn[i][k] + (k == one[i] || k == two[i] || gone[i][k] ? dt * 6 : -dt * 6), 0, 1);
            if (two[i] < 0 || (wait[i] -= dt) > 0) continue;
            int a = one[i], b = two[i];
            one[i] = two[i] = -1;
            if (mate[i][a] != b) continue;
            gone[i][a] = gone[i][b] = true;
            good(i, cx0(b), cy0(b));
            boolean all = true;
            for (int k = 0; k < M; k++) all &= gone[i][k];
            if (all) {
                snd(Sfx.CHEST);
                joy[i] = 0.01f;
            }
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || two[i] >= 0 || !every(i, dt, 0.6f, 1.6f - sk[i] * 0.5f)) return;
        int k = -1;
        if (one[i] >= 0 && seen[i][mate[i][one[i]]] && knows(i)) k = mate[i][one[i]];
        for (int tries = 0; k < 0 && tries < 60; tries++) {
            int q = ri(M);
            if (!gone[i][q] && q != one[i]) k = q;
        }
        if (k >= 0) touch(i, cx0(k), cy0(k));
    }

    @Override
    protected boolean pretty(int i) {
        return two[i] >= 0 && turn[i][two[i]] > 0.95f;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFF8FB4F0, 0xFF5A74C8);
        for (int k = 0; k < 14; k++) star(c, -40 + k * 53, 20 + k * 67 % 310, 7, k, 0x44FFFFFF);
    }

    protected void board(Canvas c, int i) {
        for (int k = 0; k < M; k++) {
            float x = cx0(k), y = cy0(k), t0 = turn[i][k], w = Math.abs(cos(t0 * 3.1416f)) * 54;
            if (gone[i][k] && (joy[i] <= 0)) {
                box(c, x - 54, y - 43, x + 54, y + 43, 12, 0x33FFFFFF);
                text(c, face[i][k], x, y, fit(face[i][k], 26, 96), 0x99FFFFFF);
                continue;
            }
            obox(c, x - w, y - 43, x + w, y + 43, Math.min(12, w), t0 > 0.5f ? 0xFFFFFBF0 : 0xFF6A5ACF);
            if (w < 24) continue;
            if (t0 > 0.5f) text(c, face[i][k], x, y, fit(face[i][k], 34, 96), 0xFF3A2A5E);
            else {
                frame(c, x - w + 6, y - 36, x + w - 6, y + 36, 8, 2.5f, 0x88FFFFFF);
                text(c, "?", x, y, 38, 0xFFD8CCFF);
            }
        }
    }
}
