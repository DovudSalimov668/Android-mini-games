package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Every right answer is fuel. Who reaches the Moon first? */
public class RocketSums extends Lesson {
    static final int TOP = 14;
    final Sums[] q = new Sums[4];
    final int[][] opt = new int[4][];
    final float[] h = new float[4], fire = new float[4], shown = new float[4];
    final boolean[] stale = new boolean[4];

    protected void init() {
        theme = Scene.SPACE;
        paper = 0xFF1A2456;
        desk = 0xFF141A3E;
        limit = 90;
        for (int i = 0; i < n; i++) ask(i);
    }

    void ask(int i) {
        String was = q[i] == null ? "" : q[i].text;
        do q[i] = Sums.of(rnd, grade[i], right[i]); while (q[i].text.equals(was));
        opt[i] = Sums.choices(rnd, q[i].value, 3);
        shown[i] = 0;
        stale[i] = false;
    }

    float ox(int k) {
        return 262 + k * 126;
    }

    @Override
    protected void tapped(int i, float x, float y) {
        for (int k = 0; k < 3; k++) if (in(x, y, ox(k), 222, 124, 120)) {
            if (opt[i][k] == q[i].value) {
                good(i, ox(k), 150);
                fire[i] = 1;
                snd(Sfx.ROCKET);
                if (right[i] >= TOP) {
                    snd(Sfx.FANFARE);
                    score[i] += 5;
                    finish();
                } else ask(i);
            } else {
                bad(i, q[i].text + " = " + q[i].value, Tr.t("Count again, slowly. The rocket waits."));
                stale[i] = true;
            }
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (!every(i, dt, 2.2f, 5.4f - sk[i] * 2)) return;
        int k = ri(3);
        if (knows(i)) for (int j = 0; j < 3; j++) if (opt[i][j] == q[i].value) k = j;
        tapped(i, ox(k), 222);
    }

    protected void tick(float dt) {
        for (int i = 0; i < n; i++) {
            h[i] += (right[i] / (float) TOP - h[i]) * Math.min(1, dt * 3);
            fire[i] = Math.max(0, fire[i] - dt * 0.9f);
            shown[i] += dt;
            // The next question comes when the card is gone.
            if (stale[i] && card[i] <= 0) ask(i);
        }
    }

    float ry(float k) {
        return 278 - k * 214;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFF0C1030, 0xFF2A3A86);
        java.util.Random r = new java.util.Random(i + 4);
        for (int k = 0; k < 130; k++) circ(c, -300 + r.nextFloat() * 1200, -200 + r.nextFloat() * 760, 0.8f + r.nextFloat() * 1.4f, k % 5 == 0 ? 0xFFFFE9A8 : 0xAAFFFFFF);
        glow(c, 156, 34, 80, 0x66FFF3C0);
        dot(c, 156, 34, 27, 0xFFF4E9C0);
        circ(c, 148, 30, 6, 0x33806A30);
        circ(c, 166, 42, 8, 0x33806A30);
        circ(c, 156, 420, 110, 0xFF2F6FD8);
        circ(c, 130, 340, 16, 0xFF5FBF6A);
        circ(c, 186, 352, 20, 0xFF5FBF6A);
        for (int k = 0; k <= TOP; k++) line(c, 118, ry(k / (float) TOP), k % 5 == 0 ? 130 : 124, ry(k / (float) TOP), 2.5f, 0x88FFFFFF);
    }

    protected void board(Canvas c, int i) {
        for (int j = 0; j < n; j++) if (j != i) {
            circ(c, 126 + j * 3, ry(h[j]), 6, INK);
            circ(c, 126 + j * 3, ry(h[j]), 4.5f, COL[j]);
        }
        float x = 164 + sin(time * 3 + i) * 2, y = ry(h[i]) + sin(time * 2.3f + i) * 2;
        for (int e = -1; e <= 1; e += 2) poly(c, COL[i], x + e * 13, y + 8, x + e * 27, y + 30, x + e * 13, y + 24);
        float f = 12 + fire[i] * 34 + sin(time * 40) * 4;
        poly(c, 0xFFFF8A2E, x - 11, y + 27, x + 11, y + 27, x, y + 27 + f);
        poly(c, 0xFFFFF0A0, x - 5, y + 27, x + 5, y + 27, x, y + 27 + f * 0.6f);
        float[] p = {x, y - 40, x + 17, y - 16, x + 17, y + 28, x - 17, y + 28, x - 17, y - 16};
        opoly(c, 0xFFF0F3FC, 4, p, 5);
        poly(c, COL[i], x, y - 38, x + 15, y - 16, x - 15, y - 16);
        circ(c, x, y + 2, 14, INK);
        critter(c, i, x, y + 5, 9, 0, 0, mood(i));
        float in = Math.min(1, shown[i] * 5), z = 0.8f + 0.2f * in;
        sign(c, 390, 82, 370, 104);
        String s = q[i].text + " = ?";
        text(c, s, 390, 82, fit(s, 56, 330) * z, 0xFF3A2A5E);
        for (int k = 0; k < 3; k++) key(c, ox(k), 222, 112, 104, new int[]{0xFFFF7A8A, 0xFF5FB4FF, 0xFF7ADf8A}[k], String.valueOf(opt[i][k]), 46, false);
        for (int k = 0; k < Math.min(6, row[i]); k++) star(c, 226 + k * 26, 306, 9, time, GOLD);
    }
}
