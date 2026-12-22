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

    protected void init() {
        limit = 34;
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
        for (int i = 0; i < n; i++) off[i] = err(i, 0.07f);
    }

    protected void press(int i) {
        hit[i] = 1;
        int k = next[i];
        if (k < count && Math.abs(at[k] - t) < 0.17f) {
            float e = Math.abs(at[k] - t);
            combo[i]++;
            int p = (e < 0.06f ? 3 : 1) + (combo[i] % 10 == 0 ? 5 : 0);
            score[i] += p;
            res[i][k] = e < 0.06f ? 2 : 1;
            next[i]++;
            snd(Sfx.DRUM);
            if (combo[i] % 10 == 0) fx.say(hx() + 60, ly(i) - 20, "COMBO " + combo[i] + "!", 28, LIGHT[i]);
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

    public void draw(Canvas c) {
        float pulse = tick > 0 && tick <= bc ? Math.max(0, 1 - (t - beats[tick - 1]) * 5) : 0;
        bg(c, W, H, mix(0xFF3A1D5C, 0xFF52297F, pulse));
        rays(c, hx(), cy, W * 1.2f, time * 8, 0x14FFFFFF);
        float v = (aw - 170) / LEAD, h = ah / n;
        for (int i = 0; i < n; i++) {
            float y = ly(i);
            obox(c, ax, y - h * 0.38f, ax + aw, y + h * 0.38f, 22, mix(COL[i], 0xFF3A1D5C, 0.62f));
            for (int b = Math.max(0, tick - 1); b < bc && beats[b] < t + LEAD; b++) {
                float x = hx() + (beats[b] - t) * v;
                if (x > hx()) line(c, x, y - h * 0.3f, x, y + h * 0.3f, b % 4 == 0 ? 6 : 2, 0x33FFFFFF);
            }
            ring(c, hx(), y, 40 + hit[i] * 8, 9, mix(WHITE, COL[i], hit[i]));
            for (int k = Math.max(0, next[i] - 2); k < count; k++) {
                float x = hx() + (at[k] - t) * v;
                if (x > ax + aw - 30) break;
                if (res[i][k] > 0) continue;
                if (x < ax + 20) continue;
                dot(c, x, y, 24, res[i][k] < 0 ? 0xFF77688C : COL[i]);
                circ(c, x, y, 10, res[i][k] < 0 ? 0xFF5A4B6B : WHITE);
            }
            critter(c, i, ax + 40, y, 28, 0.8f, 0, combo[i] >= 5 ? HAPPY : CALM);
            otext(c, scoreText(i), ax + aw - 50, y, 38, LIGHT[i]);
        }
    }
}
