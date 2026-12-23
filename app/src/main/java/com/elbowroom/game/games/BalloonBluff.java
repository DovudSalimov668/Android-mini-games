package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Hold to puff up. The balloon pops somewhere, nobody knows where, and a needle-nosed bird is on patrol. */
public class BalloonBluff extends MiniGame {
    final float[] size = new float[4], want = new float[4];
    /** 0 waiting, 1 puffing, 2 banked, 3 popped. */
    final int[] st = new int[4];
    float burst, clock, show, birdX, birdY, birdV;
    int round;

    protected void init() {
        theme = Scene.FAIR;
        limit = 99;
        fresh();
    }

    void fresh() {
        round++;
        burst = rr(42, 100);
        clock = show = 0;
        birdV = 0;
        birdX = -400;
        for (int i = 0; i < n; i++) {
            st[i] = 0;
            size[i] = 8;
            want[i] = rr(24, 60) + rnd.nextFloat() * sk[i] * 26;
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
            fx.wave(bx(i), by(i), 70, LIGHT[i]);
        }
    }

    protected void bot(int i, float dt) {
        if (st[i] == 0 && clock > 0.3f + i * 0.13f) btn(i, true);
        boolean popped = false;
        for (int j = 0; j < n; j++) popped |= st[j] == 3;
        // A bird coming for this balloon is a good reason to stop early.
        boolean bird = birdV != 0 && top(i) < birdY + 46 && (bx(i) - birdX) * birdV > 0 && Math.abs(bx(i) - birdX) < 420 * sk[i];
        if (st[i] == 1 && (size[i] > want[i] || popped && chance(0.1f) || bird && chance(0.12f))) btn(i, false);
    }

    void pop(int i) {
        st[i] = 3;
        snd(Sfx.BOOM);
        fx.burst(bx(i), by(i), COL[i], 36, 640);
        fx.shake = 16;
        fx.punch = 0.7f;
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
        if (birdV == 0 && round > 1 && clock > 1.1f) {
            boolean left = chance(0.5f);
            birdV = (left ? 1 : -1) * rr(330, 420);
            birdX = left ? ax - 260 : ax + aw + 260;
            birdY = cy + 60 - rr(92, 170);
            snd(Sfx.CAW);
        }
        birdX += birdV * dt;
        boolean busy = false;
        for (int i = 0; i < n; i++) {
            if (st[i] == 0 && clock > 3) st[i] = 2;
            if (st[i] == 1) {
                size[i] += (15 + size[i] * 0.16f) * dt;
                if (size[i] >= burst) pop(i);
            }
            // The beak catches any balloon that is still growing and reaches its height.
            float beak = birdX + Math.signum(birdV) * 58;
            if (st[i] == 1 && birdV != 0 && dist(beak, birdY, bx(i), by(i)) < rad(i) + 4) {
                fx.say(bx(i), by(i) - 60, "PRICK!", 34, WHITE);
                pop(i);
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
            if (best >= 0) snd(Sfx.APPLAUSE);
        }
    }

    float bx(int i) {
        int[] col = {0, 3, 2, 1};
        return ax + aw * ((n == 4 ? col[i] : n == 2 ? i : i == 0 ? 0 : i == 1 ? 1 : 2) + 0.5f) / n;
    }

    float by(int i) { return cy + 60 - size[i] * 1.5f; }

    float rad(int i) { return 14 + size[i] * 1.28f; }

    float top(int i) { return by(i) - rad(i); }

    protected void scenery(Canvas c) {
        super.scenery(c);
        gbox(c, -20, cy + 176, W + 20, H + 20, 0, 0xFF8FDB78, 0xFF4F9F4A);
        java.util.Random r = new java.util.Random(3);
        for (int k = 0; k < 40; k++) Scene.flower(c, r.nextFloat() * W, cy + 196 + r.nextFloat() * (H - cy - 196), 1, k % 2 == 0 ? WHITE : 0xFFFFD23F);
        for (int i = 0; i < n; i++) {
            obox(c, bx(i) - 62, cy + 200, bx(i) + 62, cy + 226, 10, DARK[i]);
            obox(c, bx(i) - 54, cy + 190, bx(i) + 54, cy + 208, 9, LIGHT[i]);
        }
    }

    public void draw(Canvas c) {
        for (int i = 0; i < n; i++) {
            float x = bx(i), y = by(i), r = rad(i);
            boolean shaky = st[i] == 1 && size[i] > 34;
            float s = shaky ? sin(time * 60 + i) * size[i] * 0.03f : 0;
            if (st[i] != 3) {
                line(c, x, y + r, x + sin(time * 3 + i) * 7, (y + r + cy + 140) / 2, 4, INK);
                line(c, x + sin(time * 3 + i) * 7, (y + r + cy + 140) / 2, x, cy + 140, 4, INK);
                if (shaky) glow(c, x + s, y, r * 1.7f, alpha(0xFFFF4040, 0.3f + 0.25f * sin(time * 20)));
                poly(c, DARK[i], x + s, y + r - 4, x + s - 11, y + r + 13, x + s + 11, y + r + 13);
                dot(c, x + s, y, r, mix(COL[i], WHITE, clamp(size[i] / 260, 0, 0.35f)));
                oval(c, x + s - r * 0.38f, y - r * 0.44f, r * 0.17f, r * 0.26f, 0x99FFFFFF);
                if (st[i] == 2) otext(c, show > 0 ? String.valueOf(Math.round(size[i])) : "OK", x + s, y, Math.max(24, r * 0.6f), WHITE);
            } else otext(c, "POP!", x, cy, 52, 0xFFFF8080);
            shadow(c, x, cy + 198, 40);
            float pf = st[i] == 1 ? sin(time * 14) * 0.06f : 0;
            critter(c, i, x, cy + 162, 38, 0, -1, st[i] == 3 ? DIZZY : st[i] == 2 ? HAPPY : shaky ? SCARED : CALM, 1 + pf, 1 - pf, 0);
        }
        if (birdV != 0) {
            float d = Math.signum(birdV), x = birdX, y = birdY + sin(time * 7) * 5, w = sin(time * 20) * 26;
            poly(c, 0xFFFFC93C, x + d * 20, y - 6, x + d * 62, y, x + d * 20, y + 6);
            dot(c, x, y, 24, 0xFF6A5AA8);
            float[] wing = {x - d * 16, y, x - d * 2, y - 12 - w, x + d * 10, y};
            opoly(c, 0xFF4B3D86, 6, wing, 3);
            circ(c, x + d * 10, y - 7, 6.5f, WHITE);
            circ(c, x + d * 12, y - 7, 3.4f, INK);
            line(c, x + d * 3, y - 17, x + d * 17, y - 12, 4, INK);
        }
        if (clock < 1.4f && show == 0) banner(c, Tr.f("BALLOON # OF 4", round), ay + 60, 46, CREAM);
    }
}
