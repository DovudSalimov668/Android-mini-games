package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Hold to puff up. The balloon always pops somewhere, and nobody knows where. */
public class BalloonBluff extends MiniGame {
    final float[] size = new float[4], want = new float[4];
    /** 0 waiting, 1 puffing, 2 banked, 3 popped. */
    final int[] st = new int[4];
    float burst, clock, show;
    int round;

    protected void init() {
        limit = 99;
        fresh();
    }

    void fresh() {
        round++;
        burst = rr(38, 100);
        clock = 0;
        show = 0;
        for (int i = 0; i < n; i++) {
            st[i] = 0;
            size[i] = 8;
            want[i] = rr(24, 58) + rnd.nextFloat() * sk[i] * 28;
            held[i] = false;
        }
    }

    protected void press(int i) {
        if (st[i] == 0 && show == 0) st[i] = 1;
    }

    protected void release(int i) {
        if (st[i] == 1) {
            st[i] = 2;
            snd(Sfx.SQUEAK);
        }
    }

    protected void bot(int i, float dt) {
        if (st[i] == 0 && clock > 0.3f + i * 0.13f) btn(i, true);
        boolean popped = false;
        for (int j = 0; j < n; j++) popped |= st[j] == 3;
        if (st[i] == 1 && size[i] > want[i] || st[i] == 1 && popped && chance(0.1f)) btn(i, false);
    }

    protected void update(float dt) {
        clock += dt;
        if (show > 0) {
            show -= dt;
            if (show <= 0) {
                if (round >= 4) finish();
                else fresh();
            }
            return;
        }
        boolean busy = false;
        for (int i = 0; i < n; i++) {
            if (st[i] == 0 && clock > 3) st[i] = 2;
            if (st[i] == 1) {
                size[i] += (15 + size[i] * 0.16f) * dt;
                if (size[i] >= burst) {
                    st[i] = 3;
                    snd(Sfx.BOOM);
                    fx.burst(bx(i), by(i), COL[i], 34, 620);
                    fx.shake = 16;
                }
            }
            if (st[i] < 2) busy = true;
        }
        if (!busy) {
            show = 2;
            int best = -1;
            for (int i = 0; i < n; i++) if (st[i] == 2 && (best < 0 || size[i] > size[best])) best = i;
            for (int i = 0; i < n; i++) if (st[i] == 2) {
                float p = size[i] < 10 ? 0 : Math.round(size[i] / 10) + (i == best ? 3 : 0);
                if (p > 0) gain(i, p, bx(i), by(i) - 40);
            }
        }
    }

    float bx(int i) {
        int[] col = {0, 3, 2, 1};
        return ax + aw * ((n == 4 ? col[i] : n == 2 ? i : i == 0 ? 0 : i == 1 ? 1 : 2) + 0.5f) / n;
    }

    float by(int i) {
        return cy + 60 - size[i] * 1.5f;
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF7ED3F2);
        for (int k = 0; k < 6; k++) {
            float x = (k * 310 + time * 14) % (W + 300) - 150, y = 90 + k * 97 % 420;
            circ(c, x, y, 38, 0x66FFFFFF);
            circ(c, x + 42, y + 8, 48, 0x66FFFFFF);
            circ(c, x + 88, y + 4, 34, 0x66FFFFFF);
        }
        rect(c, -80, cy + 170, W + 80, H + 80, 0xFF6CC56A);
        for (int i = 0; i < n; i++) {
            float x = bx(i), y = by(i), r = 14 + size[i] * 1.28f;
            boolean shaky = st[i] == 1 && size[i] > 34;
            float s = shaky ? sin(time * 60 + i) * size[i] * 0.03f : 0;
            if (st[i] != 3) {
                line(c, x, y + r, x, cy + 140, 4, INK);
                dot(c, x + s, y, r, COL[i]);
                oval(c, x + s - r * 0.35f, y - r * 0.4f, r * 0.2f, r * 0.28f, 0x99FFFFFF);
                poly(c, DARK[i], x + s, y + r - 2, x + s - 9, y + r + 12, x + s + 9, y + r + 12);
                if (st[i] == 2) otext(c, show > 0 ? String.valueOf(Math.round(size[i])) : "OK", x + s, y, Math.max(24, r * 0.6f), WHITE);
            } else otext(c, "POP!", x, cy, 48, 0xFFFF8080);
            shadow(c, x, cy + 206, 34);
            critter(c, i, x, cy + 172, 36, 0, -1, st[i] == 3 ? DIZZY : st[i] == 2 ? HAPPY : shaky ? SCARED : CALM);
        }
        if (clock < 1.4f && show == 0) banner(c, "BALLOON " + round + " OF 4", ay + 60, 44, CREAM);
    }
}
