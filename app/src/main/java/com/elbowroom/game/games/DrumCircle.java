package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** One drum line, four drummers. Press on the beat; the tempo has ambitions. */
public class DrumCircle extends MiniGame {
    static final int M = 128;
    final float[] at = new float[M];
    final int[][] res = new int[4][M];
    final int[] next = new int[4], combo = new int[4];
    final float[] hit = new float[4], off = new float[4];
    int count, tick;
    final float[] beats = new float[80];
    int bc;
    static final float LEAD = 1.9f;
    /** Golden notes count triple. */
    final boolean[] gold = new boolean[M];

    protected void init() {
        theme = Scene.STAGE;
        limit = 36;
        float s = 2.2f, step = 0.52f;
        while (s < limit - 1.6f && count < M - 3 && bc < 78) {
            beats[bc++] = s;
            int q = ri(10);
            if (q < 5) at[count++] = s;
            else if (q < 7) { at[count++] = s; at[count++] = s + step / 2; }
            else if (q < 8) at[count++] = s + step / 2;
            s += step;
            step = Math.max(0.35f, step - 0.0028f);
        }
        for (int k = 3; k < count; k++) gold[k] = chance(0.13f);
        for (int i = 0; i < n; i++) off[i] = err(i, 0.07f);
    }

    protected void press(int i) {
        hit[i] = 1;
        int k = next[i];
        if (k < count && Math.abs(at[k] - t) < 0.17f) {
            float e = Math.abs(at[k] - t);
            combo[i]++;
            int fever = combo[i] >= 20 ? 3 : combo[i] >= 10 ? 2 : 1, p = (e < 0.06f ? 3 : 1) * (gold[k] ? 3 : 1) * fever;
            score[i] += p;
            if (gold[k]) {
                fx.stars(hx(), ly(i), GOLD, 7);
                snd(Sfx.BELL);
            }
            res[i][k] = e < 0.06f ? 2 : 1;
            next[i]++;
            snd(Sfx.DRUM);
            if (combo[i] % 10 == 0) {
                fx.say(hx() + 90, ly(i) - 20, Tr.f("COMBO #!", combo[i]), 30, GOLD);
                fx.wave(hx(), ly(i), 120, GOLD);
            }
            else if (e < 0.06f) fx.puff(hx(), ly(i), WHITE);
        } else {
            combo[i] = 0;
            score[i] = Math.max(0, score[i] - 1);
            snd(Sfx.BUZZ);
        }
    }

    protected void bot(int i, float dt) {
        int k = next[i];
        if (k < count && t >= at[k] + off[i]) {
            if (chance(0.55f + sk[i] * 0.45f)) botTap(i);
            else next[i]++;
            off[i] = err(i, 0.085f);
        }
    }

    protected void update(float dt) {
        while (tick < bc && t >= beats[tick]) {
            snd(tick % 4 == 0 ? Sfx.BELL : Sfx.HAT);
            tick++;
        }
        for (int i = 0; i < n; i++) {
            hit[i] = Math.max(0, hit[i] - dt * 6);
            while (next[i] < count && t > at[next[i]] + 0.17f) {
                res[i][next[i]] = -1;
                next[i]++;
                combo[i] = 0;
            }
        }
    }

    float hx() { return ax + 120; }

    float ly(int i) {
        int[] row = {3, 0, 2, 1};
        float h = ah / n;
        return ay + h * ((n == 4 ? row[i] : n == 2 ? 1 - i : i == 0 ? 2 : i - 1) + 0.5f);
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        float h = ah / n;
        for (int i = 0; i < n; i++) {
            float y = ly(i);
            slab(c, ax, y - h * 0.38f, ax + aw, y + h * 0.36f, 24, 9, mix(COL[i], 0xFF2A1550, 0.66f));
            gbox(c, hx() - 58, y - h * 0.33f, hx() + 58, y + h * 0.31f, 20, alpha(light(COL[i], 0.3f), 0.5f), alpha(COL[i], 0.15f));
        }
        // the audience
        for (int k = 0; k < 34; k++) circ(c, k * W / 32, H + 6 + k % 3 * 7, 27, 0xFF150A2C);
    }

    public void draw(Canvas c) {
        float pulse = tick > 0 && tick <= bc ? Math.max(0, 1 - (t - beats[tick - 1]) * 5) : 0, v = (aw - 170) / LEAD, h = ah / n;
        for (int k = 0; k < 34; k += 3) line(c, k * W / 32, H, k * W / 32 + sin(time * 3 + k) * 16, H - 26 - pulse * 14, 9, 0xFF150A2C);
        for (int i = 0; i < n; i++) {
            float y = ly(i), fever = combo[i] >= 20 ? 1 : combo[i] >= 10 ? 0.6f : 0;
            if (fever > 0) glow(c, hx(), y, 190, alpha(GOLD, fever * (0.5f + 0.3f * pulse)));
            for (int b = Math.max(0, tick - 1); b < bc && beats[b] < t + LEAD; b++) {
                float x = hx() + (beats[b] - t) * v;
                if (x > hx() + 40) line(c, x, y - h * 0.28f, x, y + h * 0.26f, b % 4 == 0 ? 6 : 2, 0x44FFFFFF);
            }
            // a real drum to hit
            float q = hit[i], r = Math.min(46, h * 0.36f);
            shadow(c, hx(), y + r, r * 1.2f);
            obox(c, hx() - r, y - r * 0.2f, hx() + r, y + r * 0.8f, 9, COL[i]);
            for (int k = -2; k <= 2; k++) line(c, hx() + k * r * 0.42f, y - r * 0.05f, hx() + (k + 0.5f) * r * 0.42f, y + r * 0.7f, 3, 0xAAFFFFFF);
            oval(c, hx(), y - r * 0.2f + q * 5, r + 3, r * 0.44f + 3, edge(COL[i]));
            oval(c, hx(), y - r * 0.2f + q * 5, r, r * 0.44f, mix(0xFFFFF6E4, GOLD, q));
            ring(c, hx(), y, r + 9 + q * 10, 5, alpha(WHITE, 0.6f + 0.4f * pulse));
            for (int k = Math.max(0, next[i] - 2); k < count; k++) {
                float x = hx() + (at[k] - t) * v;
                if (x > ax + aw - 34) break;
                if (res[i][k] > 0 || x < ax + 20) continue;
                boolean miss = res[i][k] < 0;
                int nc = miss ? 0xFF77688C : gold[k] ? GOLD : COL[i];
                if (gold[k] && !miss) glow(c, x, y, 60, 0xAAFFE27A);
                shadow(c, x, y + 24, 26);
                dot(c, x, y, 25, nc);
                if (gold[k]) star(c, x, y, 13, time * 3, WHITE);
                else circ(c, x, y, 10, miss ? 0xFF5A4B6B : 0xEEFFFFFF);
            }
            critter(c, i, ax + 38, y - pulse * 7, Math.min(31, h * 0.24f), 0.8f, 0, combo[i] >= 5 ? HAPPY : CALM, 1 + pulse * 0.08f, 1 - pulse * 0.08f, q * -10);
            otext(c, scoreText(i), ax + aw - 56, y - 6, 38, LIGHT[i]);
            if (combo[i] > 2) text(c, "x" + combo[i], ax + aw - 56, y + 28, 19, GOLD);
        }
    }
}
