package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Drop slices on your sandwich. Whatever hangs over the edge is eaten by the dog. */
public class SnackStack extends MiniGame {
    static final int[] FOOD = {0xFFE8B36A, 0xFFFFD84D, 0xFF7CCB5A, 0xFFF0585A, 0xFFF5E6C8, 0xFFE58AA8};
    static final int M = 90;
    final float[][] bx = new float[4][M], bw = new float[4][M];
    final int[] k = new int[4], streak = new int[4];
    final float[] jolt = new float[4];
    final float[] ph = new float[4], cam = new float[4], aim = new float[4];
    float lane;

    protected void init() {
        theme = Scene.KITCHEN;
        rushes = true;
        limit = 40;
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
            streak[i] = 0;
            if (q > 1) k[i]--;
            bw[i][k[i] - 1] = Math.max(bw[i][k[i] - 1], lane * 0.24f);
        } else if (Math.abs(d) < 7) {
            bx[i][q] = bx[i][q - 1];
            streak[i]++;
            // Precision pays: each perfect slice in a row makes the sandwich wider and is worth more.
            bw[i][q] = Math.min(lane * 0.56f, w + 5 + streak[i] * 3);
            k[i]++;
            jolt[i] = 1;
            score[i] += Math.min(3, streak[i]) * bonus(i);
            snd(streak[i] > 3 ? Sfx.N3 : Sfx.N0 + streak[i] - 1);
            fx.say(sx, sy - 24, streak[i] > 1 ? Tr.f("PERFECT x#", streak[i]) : "PERFECT", 22 + Math.min(12, streak[i] * 2), GOLD);
            fx.stars(sx, sy, GOLD, 3);
        } else {
            bw[i][q] = w - Math.abs(d);
            bx[i][q] = bx[i][q - 1] + d / 2;
            k[i]++;
            streak[i] = 0;
            jolt[i] = 0.6f;
            score[i] += bonus(i);
            snd(Sfx.POP);
            fx.burst(lx(i) + bx[i][q] + (d > 0 ? 1 : -1) * w / 2, sy, FOOD[q % 6], 5, 160);
        }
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
            ph[i] += (2.1f + k[i] * 0.05f) * dt;
            jolt[i] = Math.max(0, jolt[i] - dt * 5);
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

    protected void scenery(Canvas c) {
        super.scenery(c);
        obox(c, -40, H - 78, W + 40, H + 40, 8, 0xFFD9A36A);
        for (int i = 0; i < n; i++) {
            float x = lx(i);
            gbox(c, x - lane / 2 + 6, ay - 4, x + lane / 2 - 6, H - 60, 22, 0x66FFFFFF, 0x22FFFFFF);
            frame(c, x - lane / 2 + 8, ay - 2, x + lane / 2 - 8, H - 62, 20, 4, alpha(COL[i], 0.9f));
        }
    }

    public void draw(Canvas c) {
        for (int i = 0; i < n; i++) {
            float x = lx(i);
            c.save();
            c.clipRect(x - lane / 2 + 8, ay - 2, x + lane / 2 - 8, ay + ah + 10);
            shadow(c, x, top(i, 0) + 48, lane * 0.44f);
            oval(c, x, top(i, 0) + 40, lane * 0.42f, 17, 0xFF8FA4C4);
            oval(c, x, top(i, 0) + 35, lane * 0.41f, 14, WHITE);
            oval(c, x, top(i, 0) + 34, lane * 0.3f, 9, 0xFFE3EAF6);
            float sway = sin(time * 2 + i) * Math.min(5, k[i] * 0.22f);
            for (int q = Math.max(0, k[i] - 17); q < k[i]; q++) {
                boolean last = q == k[i] - 1;
                slab(c, x + bx[i][q] + sway * (q - k[i] + 17) / 17, top(i, q) + (last ? -jolt[i] * 7 : 0), bw[i][q] * (last ? 1 + jolt[i] * 0.07f : 1), q);
            }
            if (overT < 0) {
                float px0 = x + pos(i), py0 = top(i, k[i]) - 26;
                line(c, px0, ay - 10, px0, py0, 3, 0x552B1B3D);
                slab(c, px0, py0, bw[i][k[i] - 1], k[i]);
            }
            c.restore();
            critter(c, i, x - lane / 2 + 42, ay + 44, 23, 0.6f, 0.6f, streak[i] > 1 ? HAPPY : CALM);
            otext(c, scoreText(i), x + 14, ay + 42, 48, rush ? GOLD : COL[i]);
        }
    }

    void slab(Canvas c, float x, float y, float w, int q) {
        int f = q % 6;
        obox(c, x - w / 2, y, x + w / 2, y + 28, f == 0 ? 13 : 6, FOOD[f]);
        if (f == 0) for (float g = -w / 2 + 16; g < w / 2 - 10; g += 24) oval(c, x + g, y + 8 + ((int) g & 3), 4, 2.4f, 0xFFFFF3DA);
        else if (f == 2) for (float g = -w / 2 + 8; g < w / 2 - 4; g += 18) circ(c, x + g, y + 27, 7, FOOD[2]);
        else if (f == 1) for (float g = -w / 2 + 14; g < w / 2 - 8; g += 30) circ(c, x + g, y + 13, 4, 0xFFE5B52C);
        else if (f == 3) for (float g = -w / 2 + 12; g < w / 2 - 8; g += 26) circ(c, x + g, y + 13, 3, 0xFFFFC2B0);
        else if (f == 5) line(c, x - w / 2 + 9, y + 15, x + w / 2 - 9, y + 13, 3, 0xFFFFC2D4);
    }
}
