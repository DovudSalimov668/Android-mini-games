package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Moles come up with answers. Hit the right one before it hides. */
public class MoleTable extends Lesson {
    static final int M = 6;
    final Sums[] q = new Sums[4];
    final float[][] up = new float[4][M], stay = new float[4][M], bang = new float[4][M];
    final int[][] num = new int[4][M];
    final float[] next = new float[4];
    final boolean[] stale = new boolean[4];

    protected void init() {
        theme = Scene.MEADOW;
        paper = 0xFFB8E88A;
        desk = 0xFF4F7A3A;
        limit = 75;
        for (int i = 0; i < n; i++) ask(i);
    }

    void ask(int i) {
        String was = q[i] == null ? "" : q[i].text;
        do {
            if (grade[i] == 0) q[i] = Sums.of(rnd, 0, right[i]);
            else if (grade[i] == 3) q[i] = Sums.of(rnd, 3, right[i]);
            else {
                q[i] = new Sums();
                // the table grows with every row of right answers
                int top = grade[i] == 1 ? Math.min(5, 2 + right[i] / 4) : 9;
                q[i].table(grade[i] == 1 ? 2 + ri(top - 1) : 3 + ri(7), 2 + ri(8));
            }
        } while (q[i].text.equals(was));
        stale[i] = false;
        next[i] = 0.2f;
        for (int k = 0; k < M; k++) stay[i][k] = Math.min(stay[i][k], 0);
    }

    float hx(int k) {
        return 196 + k % 3 * 155;
    }

    float hy(int k) {
        return 200 + k / 3 * 100;
    }

    @Override
    protected void tapped(int i, float x, float y) {
        for (int k = M - 1; k >= 0; k--) if (up[i][k] > 0.35f && in(x, y, hx(k), hy(k) - 34, 130, 96)) {
            bang[i][k] = 1;
            stay[i][k] = 0;
            snd(Sfx.PUNCH);
            if (num[i][k] == q[i].value) {
                pop(i, hx(k), hy(k) - 30, GOLD, 12);
                good(i, hx(k), hy(k) - 70);
                ask(i);
            } else {
                bad(i, q[i].text + " = " + q[i].value, Tr.f("The mole with # was wrong.", num[i][k]));
                stale[i] = true;
            }
            return;
        }
        snd(Sfx.LAND);
    }

    @Override
    protected void think(int i, float dt) {
        if (!every(i, dt, 0.9f, 2.6f - sk[i])) return;
        boolean ok = knows(i);
        for (int k = 0; k < M; k++) if (up[i][k] > 0.8f && num[i][k] == q[i].value == ok) {
            if (ok || chance(0.3f)) tapped(i, hx(k), hy(k) - 30);
            return;
        }
    }

    protected void tick(float dt) {
        for (int i = 0; i < n; i++) {
            if (stale[i] && card[i] <= 0) ask(i);
            boolean there = false;
            int busy = 0;
            for (int k = 0; k < M; k++) {
                bang[i][k] = Math.max(0, bang[i][k] - dt * 3.4f);
                if (card[i] <= 0) stay[i][k] -= dt;
                up[i][k] = clamp(up[i][k] + (stay[i][k] > 0 ? dt * 5 : -dt * 5), 0, 1);
                if (stay[i][k] > 0) {
                    busy++;
                    there |= num[i][k] == q[i].value;
                }
            }
            next[i] -= dt;
            if (next[i] > 0 || busy >= 4 || card[i] > 0 || stale[i]) continue;
            next[i] = rr(0.35f, 0.75f);
            int k = ri(M);
            if (up[i][k] > 0) continue;
            int[] c = Sums.choices(rnd, q[i].value, 3);
            int v = c[ri(3)];
            // the right answer never stays away for long
            if (!there && (busy >= 2 || chance(0.4f))) v = q[i].value;
            for (int j = 0; j < M; j++) if (stay[i][j] > 0 && num[i][j] == v) v = -1;
            if (v < 0) continue;
            num[i][k] = v;
            stay[i][k] = (grade[i] == 0 ? 4.4f : 3.6f) + rr(-0.4f, 0.6f);
        }
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFFA8E07A, 0xFF62B050);
        java.util.Random r = new java.util.Random(i + 9);
        for (int k = 0; k < 160; k++) {
            float x = -200 + r.nextFloat() * 1100, y = 90 + r.nextFloat() * 400;
            line(c, x, y, x + r.nextInt(5) - 2, y - 8, 2.4f, k % 2 == 0 ? 0xFF4F9A40 : 0xFFC8F09A);
        }
        for (int k = 0; k < 14; k++) Scene.flower(c, -40 + r.nextFloat() * 700, 110 + r.nextFloat() * 220, 0.4f, Look.PAINT[r.nextInt(8)]);
    }

    protected void board(Canvas c, int i) {
        for (int k = 0; k < M; k++) {
            float x = hx(k), y = hy(k), u = up[i][k];
            oval(c, x, y + 4, 58, 17, 0xFF7A5230);
            oval(c, x, y + 2, 47, 12, 0xFF3A2418);
            if (u > 0.02f) {
                c.save();
                c.clipRect(x - 70, y - 120, x + 70, y + 4);
                float my = y + 62 * (1 - u) - 30;
                obox(c, x - 30, my - 22, x + 30, my + 90, 28, 0xFF8A6A5A);
                for (int e = -1; e <= 1; e += 2) {
                    circ(c, x + e * 11, my - 8, 3.4f, INK);
                    circ(c, x + e * 10, my - 9, 1.2f, WHITE);
                }
                dot(c, x, my - 1, 5, 0xFFFF8FA6);
                // it holds its number up
                obox(c, x - 37, my + 6, x + 37, my + 40, 7, 0xFFFFF8E4);
                String s = String.valueOf(num[i][k]);
                text(c, s, x, my + 23, fit(s, 31, 66), 0xFF3A2A5E);
                for (int e = -1; e <= 1; e += 2) dot(c, x + e * 37, my + 24, 7, 0xFF8A6A5A);
                c.restore();
            }
            if (bang[i][k] > 0) {
                c.save();
                c.translate(x + 40, y - 40);
                c.rotate(-bang[i][k] * 60 + 10);
                line(c, 0, 0, 44, 0, 10, 0xFF9A6A3A);
                obox(c, -22, -19, 10, 19, 7, 0xFFFF5F6D);
                c.restore();
            }
        }
        sign(c, MX, 52, 320, 74);
        String s = q[i].text + " = ?";
        text(c, s, MX, 53, fit(s, 46, 288), 0xFF3A2A5E);
    }
}
