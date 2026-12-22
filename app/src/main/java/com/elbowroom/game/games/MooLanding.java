package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Cows with jetpacks. Hold to thrust. Land gently, land often. */
public class MooLanding extends MiniGame {
    final float[] y = new float[4], v = new float[4], fuel = new float[4], rest = new float[4], noise = new float[4];
    final int[] mood = new int[4];
    float lane, ground, topY;

    protected void init() {
        limit = 38;
        lane = aw / n;
        ground = ay + ah - 58;
        topY = ay + 46;
        for (int i = 0; i < n; i++) launch(i);
    }

    void launch(int i) {
        y[i] = topY;
        v[i] = 0;
        fuel[i] = 1;
        rest[i] = 0;
        mood[i] = CALM;
        noise[i] = 1 + err(i, 0.45f);
    }

    protected void bot(int i, float dt) {
        if (rest[i] > 0) return;
        bt[i] -= dt;
        if (bt[i] > 0) return;
        bt[i] = 0.03f + (1 - sk[i]) * 0.07f;
        float h = ground - 34 - y[i];
        btn(i, v[i] > (34 + h * 1.35f) * noise[i]);
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) {
            if (rest[i] > 0) {
                rest[i] -= dt;
                if (rest[i] <= 0) launch(i);
                continue;
            }
            v[i] += 620 * dt;
            if (held[i] && fuel[i] > 0) {
                v[i] -= 1420 * dt;
                fuel[i] -= dt * 0.55f;
                if (chance(0.5f)) fx.puff(lx(i) + rr(-14, 14), y[i] + 42, chance(0.5f) ? 0xFFFFB02E : 0xFFFF6B3D);
            }
            y[i] += v[i] * dt;
            if (y[i] < topY - 20) {
                y[i] = topY - 20;
                v[i] = Math.max(0, v[i]);
            }
            if (y[i] >= ground - 34) {
                y[i] = ground - 34;
                float hit = v[i];
                v[i] = 0;
                rest[i] = 0.75f;
                score[i] += Math.max(0, 265 - hit) * 0.0003f;
                if (hit < 85) land(i, 3, "FEATHER! +3", HAPPY);
                else if (hit < 165) land(i, 2, "SOFT +2", HAPPY);
                else if (hit < 265) land(i, 1, "BUMPY +1", CALM);
                else {
                    mood[i] = DIZZY;
                    rest[i] = 1.4f;
                    fx.say(lx(i), y[i] - 60, "SPLAT", 30, 0xFFFF8080);
                    fx.burst(lx(i), ground, 0xFF8D6B3F, 18, 340);
                    fx.shake = 8;
                    snd(Sfx.HIT);
                }
            }
        }
    }

    void land(int i, int p, String s, int m) {
        score[i] += p;
        mood[i] = m;
        fx.say(lx(i), y[i] - 60, s, 28, LIGHT[i]);
        snd(p == 3 ? Sfx.MOO : Sfx.COIN);
    }

    float lx(int i) {
        int[] four = {0, 3, 2, 1}, three = {0, 1, 2};
        return ax + lane * ((n == 4 ? four[i] : three[i]) + 0.5f);
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF2D2A5E);
        for (int k = 0; k < 50; k++) circ(c, k * 311 % W, k * 173 % (int) ground, 1.5f + k % 3, 0x88FFFFFF);
        dot(c, W * 0.5f, ay + 90, 44, 0xFFFFE9A8);
        circ(c, W * 0.5f - 14, ay + 80, 9, 0xFFEAD08A);
        circ(c, W * 0.5f + 16, ay + 102, 12, 0xFFEAD08A);
        rect(c, -80, ground + 8, W + 80, H + 80, 0xFF4E9B57);
        for (int i = 0; i < n; i++) {
            float x = lx(i);
            if (i > 0) line(c, ax + lane * i, ay + 10, ax + lane * i, ground, 3, 0x22FFFFFF);
            obox(c, x - 70, ground, x + 70, ground + 18, 8, COL[i]);
            for (int q = -1; q <= 1; q++) circ(c, x + q * 44, ground + 9, 5, WHITE);
            float gx = x + lane / 2 - 26;
            obox(c, gx, cy - 90, gx + 12, cy + 90, 6, 0xFF1D1A40);
            box(c, gx, cy + 90 - 180 * Math.max(0, fuel[i]), gx + 12, cy + 90, 6, fuel[i] < 0.25f ? 0xFFFF5D5D : 0xFF6CE5A0);
            dot(c, x - 34, y[i] + 6, 13, COL[i]);
            dot(c, x + 34, y[i] + 6, 13, COL[i]);
            cow(c, x, y[i], 36, rest[i] > 0 ? mood[i] : v[i] > 280 ? SCARED : CALM);
            wear(c, hat[i], x, y[i] - 30, 32);
        }
    }
}
