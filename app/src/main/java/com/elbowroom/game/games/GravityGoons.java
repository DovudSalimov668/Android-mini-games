package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Everyone runs down one corridor. Press to fall up. Press again to fall down. */
public class GravityGoons extends MiniGame {
    final float[] y = new float[4], v = new float[4], safe = new float[4];
    final int[] g = {1, 1, -1, -1};
    static final int M = 24;
    final float[] ox = new float[M];
    final int[] os = new int[M], ok = new int[M];
    int last = 1;
    float next, top, bot, scroll;

    protected void init() {
        hearts(3);
        limit = 60;
        top = ay + ah * 0.16f;
        bot = ay + ah * 0.84f;
        for (int i = 0; i < n; i++) y[i] = g[i] > 0 ? bot - 26 : top + 26;
        for (int k = 0; k < M; k++) ox[k] = -999;
        next = 1.2f;
    }

    float speed() {
        return 330 + t * 8;
    }

    float px(int i) {
        return cx - aw * 0.36f + i * 74;
    }

    protected void press(int i) {
        if (y[i] > top + 28 && y[i] < bot - 28) return;
        g[i] = -g[i];
        v[i] = 0;
        snd(Sfx.WHOOSH);
    }

    protected void bot(int i, float dt) {
        if (y[i] > top + 28 && y[i] < bot - 28) return;
        for (int k = 0; k < M; k++) {
            float d = ox[k] - px(i);
            if (d > -20 && d < 40 + speed() * (0.13f + bt[i]) && os[k] == g[i]) {
                // Negative numbers react too late: that is how robots lose hearts.
                bt[i] = rr(-0.17f * (1.05f - sk[i]), 0.2f);
                botTap(i);
                return;
            }
        }
    }

    protected void update(float dt) {
        float s = speed() * dt;
        scroll += s;
        next -= dt;
        if (next <= 0) {
            for (int k = 0; k < M; k++) if (ox[k] < -100) {
                ox[k] = ax + aw + 60;
                last = os[k] = chance(0.68f) ? -last : last;
                ok[k] = ri(3);
                break;
            }
            next = Math.max(0.46f, rr(0.75f, 1.2f) - t * 0.011f);
        }
        for (int k = 0; k < M; k++) if (ox[k] > -100) ox[k] -= s;
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            safe[i] -= dt;
            v[i] += g[i] * 6200 * dt;
            y[i] = clamp(y[i] + v[i] * dt, top + 26, bot - 26);
            if (y[i] <= top + 26 && g[i] < 0 || y[i] >= bot - 26 && g[i] > 0) v[i] = 0;
            if (safe[i] > 0) continue;
            for (int k = 0; k < M; k++) {
                float oy = os[k] > 0 ? bot : top;
                if (Math.abs(ox[k] - px(i)) < 40 && Math.abs(y[i] - oy) < 76) {
                    safe[i] = 1.3f;
                    hurt(i, px(i), y[i]);
                    break;
                }
            }
        }
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF6A3FA0);
        rect(c, 0, top, W, bot, 0xFFFFB56B);
        for (int k = -1; k < 12; k++) {
            float x = k * 180 - scroll * 0.4f % 180;
            box(c, x, cy - 70, x + 90, cy + 70, 45, 0xFFFFC98C);
        }
        rect(c, 0, top - 10, W, top, INK);
        rect(c, 0, bot, W, bot + 10, INK);
        for (int k = -1; k < 20; k++) {
            float x = k * 100 - scroll % 100;
            box(c, x, bot + 22, x + 78, bot + 46, 8, 0xFF8658BF);
            box(c, x + 40, top - 46, x + 118, top - 22, 8, 0xFF8658BF);
        }
        for (int k = 0; k < M; k++) {
            if (ox[k] < -100) continue;
            float b = os[k] > 0 ? bot : top, d = os[k];
            int col = ok[k] == 0 ? 0xFF38B28A : ok[k] == 1 ? 0xFFE84A6A : 0xFF4B7BE0;
            float[] p = {ox[k] - 36, b, ox[k] - 28, b - d * 40, ox[k] - 14, b - d * 28, ox[k], b - d * 64, ox[k] + 14, b - d * 28, ox[k] + 28, b - d * 40, ox[k] + 36, b};
            opoly(c, col, 8, p, 7);
            circ(c, ox[k] - 9, b - d * 16, 5, WHITE);
            circ(c, ox[k] + 9, b - d * 16, 5, WHITE);
        }
        for (int i = 0; i < n; i++) {
            if (out[i] || safe[i] > 0 && (int) (safe[i] * 14) % 2 == 0) continue;
            float yy = y[i] + (v[i] == 0 ? -g[i] * Math.abs(sin(time * 16 + i)) * 7 : 0);
            c.save();
            if (g[i] < 0) c.scale(1, -1, px(i), yy);
            critter(c, i, px(i), yy, 27, 0.9f, 0, v[i] != 0 ? HAPPY : CALM);
            c.restore();
        }
    }
}
