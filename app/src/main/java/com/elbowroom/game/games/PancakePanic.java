package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Flip at golden brown, twice, then serve. No two pancakes cook at the same speed. */
public class PancakePanic extends MiniGame {
    final float[] cook = new float[4], rate = new float[4], first = new float[4], flip0 = new float[4], plan = new float[4];
    final int[] side = new int[4];
    float lane;

    protected void init() {
        limit = 40;
        lane = aw / n;
        for (int i = 0; i < n; i++) pour(i);
    }

    void pour(int i) {
        side[i] = 0;
        cook[i] = 0;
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
        String s = p == 3 ? "GOLDEN!" : p == 2 ? "TASTY" : p == 1 ? "MEH" : cook[i] < 0.6f ? "RAW" : "BURNT";
        score[i] += p;
        fx.say(lx(i), cy - 96, p > 0 ? s + " +" + p : s, 27, p > 0 ? WHITE : 0xFFFF8080);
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
            if (cook[i] > 1.05f && chance(0.3f)) fx.puff(lx(i) + rr(-40, 40), cy - 10, 0xFF5B5563);
            if (cook[i] > 1.6f) press(i);
        }
    }

    float lx(int i) {
        int[] four = {0, 3, 2, 1}, three = {0, 1, 2};
        return ax + lane * ((n == 4 ? four[i] : three[i]) + 0.5f);
    }

    static int brown(float v) {
        if (v < 0.86f) return mix(0xFFFFF4CF, 0xFFE9A33B, v / 0.86f);
        return mix(0xFFE9A33B, 0xFF33222B, (v - 0.86f) / 0.45f);
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF4F9EC4);
        for (float x = 0; x < W; x += 72) for (float y = 0; y < cy + 80; y += 72) box(c, x + 3, y + 3, x + 69, y + 69, 8, 0xFF5AA9CF);
        rect(c, -80, cy + 84, W + 80, H + 80, 0xFF4A4258);
        rect(c, -80, cy + 84, W + 80, cy + 96, INK);
        for (int i = 0; i < n; i++) {
            float x = lx(i), y = cy + 40, r = Math.min(88, lane * 0.38f);
            for (int k = -2; k <= 2; k++) {
                float h = 24 + sin(time * 13 + k * 2 + i) * 8;
                poly(c, 0xFFFF7A2E, x + k * 24 - 11, y + 66, x + k * 24 + 11, y + 66, x + k * 24, y + 66 - h);
                poly(c, 0xFFFFD23F, x + k * 24 - 5, y + 66, x + k * 24 + 5, y + 66, x + k * 24, y + 66 - h * 0.6f);
            }
            line(c, x + r * 0.9f, y + 14, x + r * 1.28f, y + 48, 15, INK);
            oval(c, x, y + 14, r + 8, r * 0.42f + 8, INK);
            oval(c, x, y + 12, r + 2, r * 0.42f + 2, 0xFF6B6480);
            oval(c, x, y + 8, r - 6, r * 0.42f - 5, 0xFF3B354A);
            float f = flip0[i] > 0 ? 1 - flip0[i] / 0.42f : 0, z = sin(f * 3.14f) * 170, sq = flip0[i] > 0 ? Math.abs(cos(f * 3.14f * 1.5f)) : 1;
            boolean gone = side[i] == 1 && f > 0.5f;
            if (!gone) {
                float pr = r * 0.8f, ph = Math.max(5, pr * 0.42f * sq);
                oval(c, x, y + 4 - z, pr + 3, ph + 3, INK);
                oval(c, x, y + 4 - z, pr, ph, brown(flip0[i] > 0 ? first[i] : cook[i]));
                if (flip0[i] <= 0 && cook[i] > 0.3f) for (int k = 0; k < 5; k++)
                    circ(c, x + cos(k * 1.3f) * pr * 0.55f, y + 4 + sin(k * 1.3f) * ph * 0.5f, 3 + k % 2, 0x33201030);
            }
            critter(c, i, x, ay + 78, 33, 0, 0.9f, cook[i] > 1.05f ? SCARED : flip0[i] > 0 ? HAPPY : CALM);
            wear(c, 5, x, ay + 50, 33);
            otext(c, side[i] == 0 ? "SIDE A" : "SIDE B", x, cy + 150, 26, LIGHT[i]);
            otext(c, scoreText(i), x, cy + 200, 52, COL[i]);
        }
    }
}
