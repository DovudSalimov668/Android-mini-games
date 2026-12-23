package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Build the burger on the ticket from the bottom up. Wrong layer, wrong bin. Quick cooks earn tips. */
public class BurgerRush extends PadGame {
    /** 0 bun, 1 meat, 2 cheese, 3 lettuce, 4 tomato. */
    static final int[] FC = {0xFFE8A950, 0xFF8A4B32, 0xFFFFD23F, 0xFF6CC552, 0xFFF0585A};
    final int[][] want = new int[4][7];
    final int[] len = new int[4], pos = new int[4], made = new int[4];
    final float[] splat = new float[4], yay = new float[4], wait = new float[4], drop = new float[4], gone = new float[4];
    final int[] combo = new int[4];

    protected void init() {
        theme = Scene.KITCHEN;
        rushes = true;
        limit = 42;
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
        wait[i] = 0;
    }

    final int[][] was = new int[4][7];
    final int[] wasLen = new int[4];

    float bx(int k) { return L + 47 + k * 95; }

    @Override
    protected void down(int i, float x, float y) {
        if (splat[i] > 0 || y < 226) return;
        int k = (int) clamp((x - L) / 95, 0, 4);
        if (want[i][pos[i]] == k) {
            snd(k == 1 ? Sfx.LAND : Sfx.POP);
            drop[i] = 1;
            if (++pos[i] == len[i]) {
                made[i]++;
                combo[i]++;
                yay[i] = 0.5f;
                gone[i] = 1;
                System.arraycopy(want[i], 0, was[i], 0, 7);
                wasLen[i] = len[i];
                // Two points for speed, and one more for every burger in a row without a mistake.
                boolean fast0 = wait[i] < len[i] * 0.62f;
                int p = len[i] - 2 + (fast0 ? 2 : 0) + Math.min(3, combo[i] - 1);
                if (fast0) fx.say(worldX(i, 230), worldY(i, 50), "TIP!", 32, GOLD);
                snd(Sfx.TILL);
                point(i, p, 230, 90, "+" + p);
                pop(i, 230, 130, GOLD, 14);
                order(i);
            }
        } else {
            splat[i] = 0.75f;
            combo[i] = 0;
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
            wait[i] += dt;
            drop[i] = Math.max(0, drop[i] - dt * 7);
            gone[i] = Math.max(0, gone[i] - dt * 2.4f);
        }
    }

    @Override
    protected int mood(int i) {
        return splat[i] > 0 ? DIZZY : yay[i] > 0 ? HAPPY : CALM;
    }

    static void layer(Canvas c, float x, float y, float w, float h, int k, boolean lid) {
        if (k == 0) {
            obox(c, x - w, y - (lid ? h * 0.7f : 0), x + w, y + h, h * 0.6f, FC[0]);
            if (lid) for (int q = -2; q <= 2; q++) oval(c, x + q * w * 0.32f, y - h * 0.16f + Math.abs(q) * 2, 3.2f, 2, CREAM);
        } else if (k == 3) {
            for (int q = -2; q <= 2; q++) circ(c, x + q * w * 0.47f, y + h * 0.62f, h * 0.44f + 3, edge(FC[3]));
            obox(c, x - w * 1.06f, y + 2, x + w * 1.06f, y + h * 0.7f, 5, FC[3]);
            for (int q = -2; q <= 2; q++) circ(c, x + q * w * 0.47f, y + h * 0.62f, h * 0.44f, FC[3]);
            for (int q = -2; q <= 1; q++) line(c, x + (q + 0.3f) * w * 0.47f, y + h * 0.3f, x + (q + 0.7f) * w * 0.47f, y + h * 0.7f, 2.4f, 0xFFA8E88A);
        } else {
            obox(c, x - w, y + 1, x + w, y + h - 1, k == 1 ? h * 0.4f : k == 4 ? h * 0.45f : 3, FC[k]);
            if (k == 1) for (int q = -2; q <= 2; q++) circ(c, x + q * w * 0.36f, y + h * (0.4f + (q & 1) * 0.2f), 2.6f, 0xFF5F2F1E);
            if (k == 2) poly(c, FC[2], x + w * 0.2f, y + h - 3, x + w * 0.7f, y + h - 3, x + w * 0.45f, y + h * 1.4f);
            if (k == 4) for (int q = -1; q <= 1; q++) oval(c, x + q * w * 0.5f, y + h * 0.5f, w * 0.13f, h * 0.18f, 0xFFFFB0A0);
        }
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        for (int r = -3; r < 6; r++) for (float y = r * 40, x = -480 - (r & 1) * 40; x < 1100; x += 80) gbox(c, x + 2, y + 2, x + 78, y + 38, 5, 0xFFFFF1D0, 0xFFF6DDA8);
        gbox(c, -500, 204, 1100, 430, 0, 0xFFD98A5A, 0xFFA85A38);
        gbox(c, -500, 200, 1100, 214, 0, 0xFFF0B488, 0xFFD98A5A);
        for (int k = 0; k < 5; k++) {
            obox(c, bx(k) - 43, 232, bx(k) + 43, 326, 14, 0xFF8FA0BC);
            gbox(c, bx(k) - 36, 240, bx(k) + 36, 318, 9, 0xFF55637F, 0xFF7F8FAC);
            for (int q = 2; q >= 0; q--) layer(c, bx(k), 268 + q * 13, 27, 21, k, k == 0 && q == 0);
        }
    }

    protected void panel(Canvas c, int i) {
        c.save();
        c.rotate(2, 490, 14);
        obox(c, 402, 12, 580, 202, 6, WHITE);
        text(c, "ORDER", 490, 30, 21, 0xFFC8502E);
        dot(c, 490, 12, 7, 0xFFFF5F5A);
        float h = Math.min(25, 136f / len[i]);
        for (int k = 0; k < len[i]; k++) {
            float y = 192 - (k + 1) * h;
            if (k == pos[i]) box(c, 408, y - 1, 574, y + h - 1, 5, 0xFFFFE28A);
            layer(c, 490, y + 2, 56, h - 5, want[i][k], k == len[i] - 1);
            if (k < pos[i]) arc(c, 424, y + h / 2 - 2, 5, -60, 220, 4, 0xFF3CC46A);
        }
        c.restore();
        oval(c, 246, 214, 128, 17, 0x55401808);
        oval(c, 246, 206, 124, 15, edge(0xFFD5DEE8));
        oval(c, 246, 204, 120, 12, 0xFFF4F7FC);
        if (gone[i] > 0 && splat[i] <= 0) {
            // the finished burger slides off to the guest
            float q = 1 - gone[i];
            for (int k = 0; k < wasLen[i]; k++) layer(c, 246 - q * q * 400, 196 - (k + 1) * 24 - sin(q * 3.14f) * 16, 76, 22, was[i][k], k == wasLen[i] - 1);
        }
        if (splat[i] > 0) {
            for (int k = 0; k < 7; k++) circ(c, 246 + cos(k * 0.9f) * 60, 176 + sin(k * 0.9f) * 24, 14 - k % 3 * 3, k % 2 == 0 ? 0xFFF0585A : 0xFFFFD23F);
            otext(c, "WRONG!", 246, 120, 44, 0xFFFF8080);
        } else for (int k = 0; k < pos[i]; k++) layer(c, 246, 196 - (k + 1) * 24 - (k == pos[i] - 1 ? drop[i] * 44 : 0), 76, 22, want[i][k], false);
        if (combo[i] > 1) otext(c, "x" + combo[i], 146, 60, 34, GOLD);
    }
}
