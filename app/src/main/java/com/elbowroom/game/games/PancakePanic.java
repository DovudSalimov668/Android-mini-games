package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Flip at golden brown, twice, then serve. No two pancakes cook at the same speed. */
public class PancakePanic extends MiniGame {
    final float[] cook = new float[4], rate = new float[4], first = new float[4], flip0 = new float[4], plan = new float[4];
    final int[] side = new int[4], stack = new int[4], streak = new int[4];
    final boolean[] gold = new boolean[4];
    float lane;

    protected void init() {
        theme = Scene.KITCHEN;
        rushes = true;
        limit = 42;
        lane = aw / n;
        for (int i = 0; i < n; i++) pour(i);
    }

    void pour(int i) {
        side[i] = 0;
        cook[i] = 0;
        gold[i] = chance(0.18f);
        rate[i] = rr(0.34f, 0.75f);
        flip0[i] = 0;
        plan[i] = 0.86f + err(i, 0.16f);
    }

    float quality(float v) {
        return v < 0.45f ? 0 : v > 1.25f ? 0 : clamp(1.12f - Math.abs(v - 0.86f) * 2.7f, 0, 1);
    }

    protected void press(int i) {
        if (flip0[i] > 0 || cook[i] < 0.06f) return;
        float q = quality(cook[i]);
        int p = q > 0.9f ? 3 : q > 0.6f ? 2 : q > 0.2f ? 1 : 0;
        String s = Tr.t(p == 3 ? "GOLDEN!" : p == 2 ? "TASTY" : p == 1 ? "MEH" : cook[i] < 0.6f ? "RAW" : "BURNT");
        streak[i] = p == 3 ? streak[i] + 1 : 0;
        p = (p + (p == 3 ? Math.min(3, streak[i] - 1) : 0)) * (gold[i] ? 2 : 1) * bonus(i);
        score[i] += p;
        if (side[i] == 1 && p > 0) stack[i]++;
        fx.say(lx(i), cy - 100, p > 0 ? s + " +" + p : s, 27 + Math.min(10, streak[i] * 2), p == 0 ? 0xFFFF8080 : streak[i] > 1 ? GOLD : WHITE);
        if (streak[i] > 0) fx.stars(lx(i), cy + 20, GOLD, 4);
        snd(p == 3 ? Sfx.BELL : p > 0 ? Sfx.WHOOSH : Sfx.BUZZ);
        first[i] = cook[i];
        flip0[i] = 0.42f;
    }

    protected void bot(int i, float dt) {
        if (flip0[i] <= 0 && cook[i] >= plan[i]) botTap(i);
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) {
            if (flip0[i] > 0) {
                flip0[i] -= dt;
                if (flip0[i] <= 0) {
                    if (side[i] == 1) pour(i);
                    else {
                        side[i] = 1;
                        cook[i] = 0;
                        rate[i] = rr(0.34f, 0.8f);
                        plan[i] = 0.86f + err(i, 0.16f);
                    }
                }
                continue;
            }
            cook[i] += rate[i] * dt * (1 + t * 0.008f);
            if (cook[i] > 1.02f && chance(0.4f)) fx.smoke(lx(i) + rr(-40, 40), cy + 10, 28, 0xCC4A4256);
            else if (cook[i] > 0.4f && chance(0.05f)) fx.smoke(lx(i) + rr(-40, 40), cy + 10, 18, 0x88FFFFFF);
            if (cook[i] > 1.6f) press(i);
        }
    }

    float lx(int i) {
        int[] four = {0, 3, 2, 1}, three = {0, 1, 2};
        return ax + lane * ((n == 4 ? four[i] : three[i]) + 0.5f);
    }

    static int brown(float v) {
        if (v < 0.86f) return mix(0xFFFFF4CF, 0xFFEFA83E, v / 0.86f);
        return mix(0xFFEFA83E, 0xFF33222B, (v - 0.86f) / 0.45f);
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        for (int k = 0; k < 6; k++) {
            float x = W * (k + 0.5f) / 6;
            obox(c, x - 60, 6, x + 60, 26, 6, 0xFFB57A46);
            for (int q = 0; q < 3; q++) dot(c, x - 38 + q * 38, -8, 15, new int[]{0xFFFF7F92, 0xFFFFD23F, 0xFF7FE08A}[(k + q) % 3]);
        }
        gbox(c, -20, cy + 90, W + 20, H + 30, 0, 0xFF6A6488, 0xFF2F2A48);
        gbox(c, -20, cy + 82, W + 20, cy + 102, 0, 0xFFD5DAEC, 0xFF8F95B8);
        for (int i = 0; i < n; i++) {
            float x = lx(i);
            obox(c, x - lane * 0.42f, cy + 118, x + lane * 0.42f, H - 26, 14, 0xFF4A4468);
            for (int q = -1; q <= 1; q++) dot(c, x + q * 34, cy + 136, 7, COL[i]);
        }
    }

    public void draw(Canvas c) {
        for (int i = 0; i < n; i++) {
            float x = lx(i), y = cy + 40, r = Math.min(92, lane * 0.4f);
            for (int k = -3; k <= 3; k++) {
                float h = 30 + sin(time * 13 + k * 2 + i) * 9;
                poly(c, 0xFF3FA0FF, x + k * 22 - 12, y + 62, x + k * 22 + 12, y + 62, x + k * 22, y + 62 - h);
                poly(c, 0xFFFF9A3E, x + k * 22 - 8, y + 62, x + k * 22 + 8, y + 62, x + k * 22, y + 62 - h * 0.75f);
                poly(c, 0xFFFFF0A0, x + k * 22 - 4, y + 62, x + k * 22 + 4, y + 62, x + k * 22, y + 62 - h * 0.45f);
            }
            line(c, x + r * 0.9f, y + 16, x + r * 1.24f, y + 56, 20, INK);
            line(c, x + r * 0.9f, y + 14, x + r * 1.24f, y + 54, 12, 0xFFB5723A);
            oval(c, x, y + 20, r + 9, r * 0.44f + 9, INK);
            oval(c, x, y + 17, r + 4, r * 0.44f + 4, 0xFF8A84A8);
            oval(c, x, y + 10, r + 2, r * 0.42f + 1, 0xFFB9B4D0);
            oval(c, x, y + 11, r - 6, r * 0.42f - 6, 0xFF3B354F);
            oval(c, x - r * 0.3f, y - 2, r * 0.4f, r * 0.08f, 0x33FFFFFF);
            float f = flip0[i] > 0 ? 1 - flip0[i] / 0.42f : 0, z = sin(f * 3.14f) * 190, sq = flip0[i] > 0 ? Math.abs(cos(f * 3.14f * 1.5f)) : 1;
            boolean gone = side[i] == 1 && f > 0.5f;
            if (!gone) {
                float pr = r * 0.8f, ph = Math.max(6, pr * 0.42f * sq), py0 = y + 6 - z;
                int bc = brown(flip0[i] > 0 ? first[i] : cook[i]);
                if (z > 4) shadow(c, x, y + 10, pr * (1 - z / 400));
                if (gold[i]) glow(c, x, py0, r * 1.7f, 0xAAFFE27A);
                oval(c, x, py0 + 6, pr + 3, ph + 3, edge(bc));
                oval(c, x, py0 + 5, pr, ph, shade(bc, 0.25f));
                oval(c, x, py0, pr, ph, light(bc, 0.16f));
                oval(c, x, py0 + 1, pr * 0.84f, ph * 0.82f, bc);
                if (flip0[i] <= 0 && cook[i] > 0.3f) for (int k = 0; k < 7; k++)
                    circ(c, x + cos(k * 0.9f) * pr * 0.55f, py0 + sin(k * 0.9f) * ph * 0.5f, 3 + k % 2 + (cook[i] > 0.7f ? sin(time * 12 + k) : 0), shade(bc, 0.22f));
                if (gold[i]) star(c, x, py0, 14, time, WHITE);
            }
            // served pancakes pile up beside the stove
            int m = Math.min(9, stack[i]);
            for (int k = 0; k < m; k++) {
                oval(c, x, H - 46 - k * 8, 40, 10, edge(0xFFEFA83E));
                oval(c, x, H - 48 - k * 8, 37, 8, 0xFFEFA83E);
            }
            if (m > 0) obox(c, x - 8, H - 60 - m * 8, x + 8, H - 48 - m * 8, 3, 0xFFFFF0A0);
            shadow(c, x, ay + 128, 40);
            critter(c, i, x, ay + 92, 37, 0, 0.9f, cook[i] > 1.02f ? SCARED : flip0[i] > 0 ? HAPPY : CALM, 1, 1, flip0[i] > 0 ? sin(f * 6) * 8 : 0);
            otext(c, side[i] == 0 ? "SIDE A" : "SIDE B", x - lane * 0.2f, cy + 160, 21, LIGHT[i]);
            otext(c, scoreText(i), x + lane * 0.2f, cy + 160, 44, rush ? GOLD : COL[i]);
        }
    }
}
