package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Build the burger on the ticket from the bottom up. Wrong layer, wrong bin. */
public class BurgerRush extends PadGame {
    /** 0 bun, 1 meat, 2 cheese, 3 lettuce, 4 tomato. */
    static final int[] FC = {0xFFE8A950, 0xFF8A4B32, 0xFFFFD23F, 0xFF6CC552, 0xFFF0585A};
    final int[][] want = new int[4][7];
    final int[] len = new int[4], pos = new int[4], made = new int[4];
    final float[] splat = new float[4], yay = new float[4];

    protected void init() {
        limit = 40;
        paper = 0xFFFFF6DC;
        desk = 0xFFC8502E;
        for (int i = 0; i < n; i++) order(i);
    }

    void order(int i) {
        len[i] = Math.min(7, 4 + made[i] / 2);
        want[i][0] = 0;
        for (int k = 1; k < len[i] - 1; k++) do want[i][k] = 1 + ri(4); while (want[i][k] == want[i][k - 1]);
        want[i][len[i] - 1] = 0;
        pos[i] = 0;
    }

    float bx(int k) { return L + 47 + k * 95; }

    @Override
    protected void down(int i, float x, float y) {
        if (splat[i] > 0 || y < 226) return;
        int k = (int) clamp((x - L) / 95, 0, 4);
        if (want[i][pos[i]] == k) {
            snd(Sfx.POP);
            if (++pos[i] == len[i]) {
                made[i]++;
                yay[i] = 0.4f;
                point(i, len[i] - 2, 230, 90, "+" + (len[i] - 2));
                pop(i, 230, 130, GOLD, 14);
                order(i);
            }
        } else {
            splat[i] = 0.75f;
            pos[i] = 0;
            snd(Sfx.SPLASH);
            pop(i, 230, 150, FC[k], 14);
        }
    }

    protected void bot(int i, float dt) {
        if (splat[i] > 0 || !every(i, dt, 0.26f, 0.85f - sk[i] * 0.4f)) return;
        int k = chance((1 - sk[i]) * 0.12f) ? ri(5) : want[i][pos[i]];
        down(i, bx(k), 280);
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) {
            splat[i] -= dt;
            yay[i] -= dt;
        }
    }

    @Override
    protected int mood(int i) {
        return splat[i] > 0 ? DIZZY : yay[i] > 0 ? HAPPY : CALM;
    }

    static void layer(Canvas c, float x, float y, float w, float h, int k, boolean lid) {
        if (k == 0) {
            obox(c, x - w, y - (lid ? h * 0.7f : 0), x + w, y + h, h * 0.6f, FC[0]);
            if (lid) for (int q = -1; q <= 1; q++) circ(c, x + q * w * 0.45f, y - h * 0.1f, 2.5f, CREAM);
        } else if (k == 3) {
            obox(c, x - w * 1.06f, y + 2, x + w * 1.06f, y + h - 2, 5, FC[3]);
            for (int q = -2; q <= 2; q++) circ(c, x + q * w * 0.45f, y + h - 1, h * 0.32f, FC[3]);
        } else obox(c, x - w, y + 1, x + w, y + h - 1, k == 1 ? 7 : 2, FC[k]);
    }

    protected void panel(Canvas c, int i) {
        obox(c, 400, 14, 580, 214, 8, WHITE);
        text(c, "ORDER", 490, 32, 20, 0xFFC8502E);
        float h = Math.min(26, 142f / len[i]);
        for (int k = 0; k < len[i]; k++) {
            float y = 200 - (k + 1) * h;
            if (k == pos[i]) box(c, 408, y - 1, 572, y + h - 1, 5, 0xFFFFE28A);
            layer(c, 490, y + 2, 56, h - 5, want[i][k], k == len[i] - 1);
        }
        oval(c, 246, 208, 122, 14, INK);
        oval(c, 246, 205, 118, 11, 0xFFD5DEE8);
        if (splat[i] > 0) otext(c, "WRONG!", 246, 120, 42, 0xFFFF8080);
        else for (int k = 0; k < pos[i]; k++) layer(c, 246, 196 - (k + 1) * 26, 76, 22, want[i][k], false);
        for (int k = 0; k < 5; k++) {
            boolean nxt = false;
            obox(c, bx(k) - 41, 232, bx(k) + 41, 324, 14, nxt ? GOLD : 0xFFFFE2B0);
            layer(c, bx(k), 266, 28, 24, k, k == 0);
        }
    }
}
