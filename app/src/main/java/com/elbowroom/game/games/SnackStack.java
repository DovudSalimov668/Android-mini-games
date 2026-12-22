package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Drop slices on your sandwich. Whatever hangs over the edge is eaten by the dog. */
public class SnackStack extends MiniGame {
    static final int[] FOOD = {0xFFE8B36A, 0xFFFFD84D, 0xFF7CCB5A, 0xFFF0585A, 0xFFF5E6C8, 0xFFE58AA8};
    static final int M = 90;
    final float[][] bx = new float[4][M], bw = new float[4][M];
    final int[] k = new int[4];
    final float[] ph = new float[4], cam = new float[4], aim = new float[4];
    float lane;

    protected void init() {
        limit = 38;
        lane = aw / n;
        for (int i = 0; i < n; i++) {
            bx[i][0] = 0;
            bw[i][0] = lane * 0.56f;
            k[i] = 1;
            ph[i] = i;
            aim[i] = 99;
        }
    }

    float pos(int i) {
        return sin(ph[i]) * lane * 0.42f;
    }

    protected void press(int i) {
        int q = k[i];
        if (q >= M) return;
        float x = pos(i), w = bw[i][q - 1], d = x - bx[i][q - 1];
        float sx = lx(i) + x, sy = top(i, q);
        if (Math.abs(d) >= w) {
            snd(Sfx.LOSE);
            fx.burst(sx, sy, FOOD[q % 6], 16, 300);
            // A miss costs a slice and time, never the whole game.
            if (q > 1) k[i]--;
            bw[i][k[i] - 1] = Math.max(bw[i][k[i] - 1], lane * 0.24f);
        } else if (Math.abs(d) < 7) {
            bx[i][q] = bx[i][q - 1];
            bw[i][q] = Math.min(lane * 0.56f, w + 6);
            k[i]++;
            snd(Sfx.COIN);
            fx.say(sx, sy - 20, "PERFECT", 22, WHITE);
        } else {
            bw[i][q] = w - Math.abs(d);
            bx[i][q] = bx[i][q - 1] + d / 2;
            k[i]++;
            snd(Sfx.POP);
            fx.burst(lx(i) + bx[i][q] + (d > 0 ? 1 : -1) * w / 2, sy, FOOD[q % 6], 5, 160);
        }
        score[i] = k[i] - 1;
        aim[i] = 99;
        ph[i] = chance(0.5f) ? 1.57f : 4.71f;
    }

    protected void bot(int i, float dt) {
        if (aim[i] == 99) {
            aim[i] = err(i, 30);
            bt[i] = rr(0.1f, 0.7f);
        }
        bt[i] -= dt;
        if (bt[i] < 0 && Math.abs(pos(i) - bx[i][k[i] - 1] - aim[i]) < 9) botTap(i);
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) {
            ph[i] += (2.1f + k[i] * 0.055f) * dt;
            float want = Math.max(0, k[i] - 9) * 34;
            cam[i] += (want - cam[i]) * Math.min(1, dt * 6);
        }
    }

    float lx(int i) {
        int[] four = {0, 3, 2, 1}, three = {0, 1, 2};
        return ax + lane * ((n == 4 ? four[i] : three[i]) + 0.5f);
    }

    float top(int i, int q) {
        return ay + ah - 60 - q * 34 + cam[i];
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF49B6A8);
        dots(c, W, H, 80, 9, 0xFF43A99C);
        for (int i = 0; i < n; i++) {
            float x = lx(i);
            box(c, x - lane / 2 + 6, ay, x + lane / 2 - 6, ay + ah, 18, 0x33FFFFFF);
            c.save();
            c.clipRect(x - lane / 2 + 6, ay, x + lane / 2 - 6, ay + ah);
            oval(c, x, top(i, 0) + 40, lane * 0.4f, 16, INK);
            oval(c, x, top(i, 0) + 36, lane * 0.38f, 12, WHITE);
            for (int q = Math.max(0, k[i] - 17); q < k[i]; q++) slab(c, x + bx[i][q], top(i, q), bw[i][q], q);
            if (overT < 0) slab(c, x + pos(i), top(i, k[i]) - 26, bw[i][k[i] - 1], k[i]);
            c.restore();
            otext(c, String.valueOf(k[i] - 1), x, ay + 40, 46, COL[i]);
        }
    }

    void slab(Canvas c, float x, float y, float w, int q) {
        obox(c, x - w / 2, y, x + w / 2, y + 27, q % 6 == 0 ? 12 : 5, FOOD[q % 6]);
        if (q % 6 == 2) for (float g = -w / 2 + 8; g < w / 2 - 4; g += 18) circ(c, x + g, y + 27, 6, FOOD[2]);
    }
}
