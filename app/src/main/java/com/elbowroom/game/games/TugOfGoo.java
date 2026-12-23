package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** One doughnut, four gooey ropes. Mash, but mashing on the glow pulls three times harder. */
public class TugOfGoo extends MiniGame {
    float x, y, vx, vy, reset, round;
    final float[] beat = new float[4], kick = new float[4], mx = new float[4], my = new float[4];
    int won = -1;
    /** Glowing hits in a row. */
    final int[] streak = new int[4];

    protected void init() {
        theme = Scene.CANDY;
        limit = 58;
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
        float d = Math.max(1, dist(x, y, mx[i], my[i])), p = (hot(i) ? 88 + Math.min(4, streak[i]) * 16 : 34) * (1.5f - Math.min(1, d / 700));
        vx += (mx[i] - x) / d * p;
        vy += (my[i] - y) / d * p;
        streak[i] = hot(i) ? streak[i] + 1 : 0;
        if (streak[i] > 0 && streak[i] % 4 == 0) fx.say(mx[i], my[i] - 84, "ON FIRE!", 26, GOLD);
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
            for (int k = 0; k < n; k++) streak[k] = 0;
            gain(i, 1, mx[i], my[i] - 60);
            fx.burst(x, y, 0xFFFF9BD2, 24, 420);
            fx.shake = 12;
            return;
        }
    }

    public void draw(Canvas c) {
        glow(c, cx, cy, 230, 0x77FFFFFF);
        ring(c, cx, cy, 128, 7, 0x88FFFFFF);
        for (int i = 0; i < n; i++) {
            if (won < 0) {
                float w = 22 - 9 * clamp(dist(x, y, mx[i], my[i]) / 700, 0, 1), sag = 22 * (1 - kick[i]) * clamp(dist(x, y, mx[i], my[i]) / 400, 0, 1);
                float qx = (mx[i] + x) / 2, qy = (my[i] + y) / 2 + sag;
                for (int k = 0; k < 3; k++) {
                    int col = k == 0 ? edge(COL[i]) : k == 1 ? COL[i] : light(COL[i], 0.5f);
                    float ww = k == 0 ? w + 7 : k == 1 ? w : w * 0.28f, o = k == 2 ? -w * 0.22f : 0;
                    line(c, mx[i], my[i] + o, qx, qy + o, ww, col);
                    line(c, qx, qy + o, x, y + o, ww, col);
                }
                float k = beat[i] * 1.4f % 1;
                circ(c, k < 0.5f ? x + (qx - x) * k * 2 : qx + (mx[i] - qx) * (k * 2 - 1), k < 0.5f ? y + (qy - y) * k * 2 : qy + (my[i] - qy) * (k * 2 - 1), 8, LIGHT[i]);
            }
            if (hot(i)) glow(c, mx[i], my[i], 120, 0xAAFFFFFF);
            ring(c, mx[i], my[i], 62 + kick[i] * 16, hot(i) ? 14 : 5, hot(i) ? WHITE : alpha(INK, 0.35f));
            if (streak[i] >= 3) for (int k = 0; k < 5; k++) glow(c, mx[i] + (k - 2) * 18, my[i] - 48 - 16 * Math.abs(sin(time * 9 + k)), 34, 0xBBFF9A2E);
            shadow(c, mx[i], my[i] + 44, 46);
            critter(c, i, mx[i], my[i], 44 + kick[i] * 6, clamp((x - mx[i]) / 100, -1, 1), clamp((y - my[i]) / 100, -1, 1), won == i ? HAPPY : won >= 0 ? DIZZY : kick[i] > 0 ? ANGRY : CALM,
                    1 + kick[i] * 0.12f, 1 - kick[i] * 0.12f, (mx[i] < cx ? -1 : 1) * kick[i] * 12);
        }
        if (won < 0) {
            shadow(c, x, y + 44, 52);
            circ(c, x, y, 50, edge(0xFFE2A25B));
            gcirc(c, x, y, 46, 0xFFF0BE7A, 0xFFB9763A);
            for (int k = 0; k < 10; k++) circ(c, x + cos(k * 0.628f) * 33, y + sin(k * 0.628f) * 33, 11, 0xFFFF6FB0);
            ring(c, x, y, 29, 20, 0xFFFF6FB0);
            lit(c, x, y, 46, 46);
            for (int k = 0; k < 11; k++) {
                float a = k * 0.571f + x * 0.01f;
                line(c, x + cos(a) * 30, y + sin(a) * 30, x + cos(a) * 30 + sin(a * 3) * 7, y + sin(a) * 30 + cos(a * 3) * 7, 5, k % 3 == 0 ? WHITE : k % 3 == 1 ? GOLD : 0xFF4FC3F7);
            }
            circ(c, x, y, 17, edge(0xFFE2A25B));
            circ(c, x, y + 2, 13, 0xFFFFA9C8);
        }
    }
}
