package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** One doughnut, four gooey ropes. Mash, but mashing on the glow pulls three times harder. */
public class TugOfGoo extends MiniGame {
    float x, y, vx, vy, reset, round;
    final float[] beat = new float[4], kick = new float[4], mx = new float[4], my = new float[4];
    int won = -1;

    protected void init() {
        limit = 50;
        creep();
        for (int i = 0; i < n; i++) beat[i] = rr(0, 0.8f);
        x = cx;
        y = cy;
    }

    /** The ropes get shorter as the round drags on. */
    void creep() {
        float k = 1 - 0.62f * clamp((round - 2) / 11, 0, 1);
        for (int i = 0; i < n; i++) {
            mx[i] = spawnX(i, 0.84f * k);
            my[i] = spawnY(i, 0.72f * k);
        }
    }

    boolean hot(int i) {
        return beat[i] % 0.8f < 0.2f;
    }

    protected void press(int i) {
        if (reset > 0) return;
        float d = Math.max(1, dist(x, y, mx[i], my[i])), p = (hot(i) ? 105 : 34) * (1.5f - Math.min(1, d / 700));
        vx += (mx[i] - x) / d * p;
        vy += (my[i] - y) / d * p;
        kick[i] = hot(i) ? 1 : 0.5f;
        snd(hot(i) ? Sfx.BOING : Sfx.TAP);
        if (hot(i)) fx.puff(mx[i], my[i], LIGHT[i]);
    }

    protected void bot(int i, float dt) {
        bt[i] -= dt;
        if (bt[i] > 0) return;
        bt[i] = rr(0.13f, 0.3f - sk[i] * 0.08f);
        if (hot(i) || chance(0.72f)) botTap(i);
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) {
            beat[i] += dt;
            kick[i] = Math.max(0, kick[i] - dt * 5);
        }
        if (reset > 0) {
            reset -= dt;
            if (reset <= 0) {
                x = cx;
                y = cy;
                vx = vy = 0;
                won = -1;
                round = 0;
                creep();
                for (int i = 0; i < n; i++) if (score[i] >= 2) finish();
            }
            return;
        }
        round += dt;
        creep();
        float f = (float) Math.exp(-1.3f * dt);
        vx *= f;
        vy *= f;
        x = clamp(x + vx * dt, ax + 20, ax + aw - 20);
        y = clamp(y + vy * dt, ay + 20, ay + ah - 20);
        for (int i = 0; i < n; i++) if (dist(x, y, mx[i], my[i]) < 74) {
            won = i;
            reset = 1.3f;
            snd(Sfx.CHOMP);
            gain(i, 1, mx[i], my[i] - 60);
            fx.burst(x, y, 0xFFFF9BD2, 24, 420);
            fx.shake = 12;
            return;
        }
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFFFFB3C7);
        stripes(c, W, H, 60, 0, 0xFFFFA3BA);
        circ(c, cx, cy, 150, 0x33FFFFFF);
        for (int i = 0; i < n; i++) {
            if (won < 0) {
                float w = 20 - 9 * clamp(dist(x, y, mx[i], my[i]) / 700, 0, 1);
                line(c, mx[i], my[i], x, y, w + 8, INK);
                line(c, mx[i], my[i], x, y, w, COL[i]);
                float k = beat[i] * 1.4f % 1;
                circ(c, x + (mx[i] - x) * k, y + (my[i] - y) * k, 7, LIGHT[i]);
            }
            ring(c, mx[i], my[i], 58 + kick[i] * 16, hot(i) ? 14 : 5, hot(i) ? WHITE : alpha(INK, 0.35f));
            critter(c, i, mx[i], my[i], 44 + kick[i] * 8, clamp((x - mx[i]) / 100, -1, 1), clamp((y - my[i]) / 100, -1, 1), won == i ? HAPPY : won >= 0 ? DIZZY : kick[i] > 0 ? ANGRY : CALM);
        }
        if (won < 0) {
            circ(c, x, y, 47, INK);
            circ(c, x, y, 43, 0xFFE2A25B);
            circ(c, x, y, 37, 0xFFFF6FB0);
            for (int k = 0; k < 9; k++) {
                float a = k * 0.7f + x * 0.01f;
                line(c, x + cos(a) * 26, y + sin(a) * 26, x + cos(a) * 26 + sin(a * 3) * 6, y + sin(a) * 26 + cos(a * 3) * 6, 5, k % 3 == 0 ? WHITE : k % 3 == 1 ? GOLD : 0xFF4FC3F7);
            }
            circ(c, x, y, 17, INK);
            circ(c, x, y, 13, 0xFFFFB3C7);
        }
    }
}
