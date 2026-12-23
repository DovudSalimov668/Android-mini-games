package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Everyone runs down one corridor. Press to fall up, press again to fall down. Five coins make a shield. */
public class GravityGoons extends MiniGame {
    final float[] y = new float[4], v = new float[4], safe = new float[4];
    final int[] g = {1, 1, -1, -1}, purse = new int[4];
    static final int M = 24, C = 30;
    final float[] ox = new float[M], kx = new float[C], ky = new float[C];
    final int[] os = new int[M], ok = new int[M], kt = new int[C];
    int last = 1;
    float next, top, bot, scroll, coinIn = 2;

    protected void init() {
        hearts(3);
        limit = 60;
        top = ay + ah * 0.16f;
        bot = ay + ah * 0.84f;
        for (int i = 0; i < n; i++) y[i] = g[i] > 0 ? bot - 26 : top + 26;
        for (int k = 0; k < M; k++) ox[k] = -999;
        for (int k = 0; k < C; k++) kx[k] = -999;
        next = 1.2f;
    }

    float speed() { return 330 + t * 8; }

    float px(int i) { return cx - aw * 0.36f + i * 74; }

    protected void press(int i) {
        if (y[i] > top + 28 && y[i] < bot - 28) return;
        g[i] = -g[i];
        v[i] = 0;
        fx.puff(px(i), y[i] + g[i] * -20, 0xAAFFFFFF);
        snd(Sfx.JUMP);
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
                ox[k] = W + 60;
                last = os[k] = chance(0.68f) ? -last : last;
                ok[k] = ri(3);
                break;
            }
            next = Math.max(0.46f, rr(0.75f, 1.2f) - t * 0.011f);
        }
        coinIn -= dt;
        if (coinIn <= 0) {
            coinIn = rr(1.6f, 3);
            // A row of coins along the wall opposite the next spike.
            int m = 3 + ri(3), q = 0;
            for (int k = 0; k < C && q < m; k++) if (kx[k] < -100) {
                kx[k] = W + 50 + q * 44;
                kt[k] = 0;
                ky[k] = last > 0 ? top + 30 : bot - 30;
                q++;
            }
        }
        for (int k = 0; k < M; k++) if (ox[k] > -100) ox[k] -= s;
        for (int k = 0; k < C; k++) if (kx[k] > -100) kx[k] -= s;
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            safe[i] -= dt;
            v[i] += g[i] * 6200 * dt;
            boolean flying = v[i] != 0 && y[i] > top + 27 && y[i] < bot - 27;
            y[i] = clamp(y[i] + v[i] * dt, top + 26, bot - 26);
            if (y[i] <= top + 26 && g[i] < 0 || y[i] >= bot - 26 && g[i] > 0) {
                if (flying) fx.puff(px(i), y[i] + g[i] * 22, 0x99FFFFFF);
                v[i] = 0;
            }
            for (int k = 0; k < C; k++) if ((kt[k] & 1 << i) == 0 && Math.abs(kx[k] - px(i)) < 34 && Math.abs(ky[k] - y[i]) < 40) {
                // Everybody may take every coin once, so the one in front has no advantage.
                kt[k] |= 1 << i;
                purse[i]++;
                snd(Sfx.COIN);
                fx.stars(px(i), y[i], GOLD, 2);
                if (purse[i] >= 5) {
                    purse[i] = 0;
                    take(i, SHIELD, px(i), y[i]);
                }
            }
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

    protected void scenery(Canvas c) {
        Scene.paint(c, Scene.CITY, W, H, 9);
    }

    void wall(Canvas c, float y0, float y1, boolean floor) {
        gbox(c, -30, y0, W + 30, y1, 0, floor ? 0xFF7B62B8 : 0xFF3A2A6A, floor ? 0xFF3A2A6A : 0xFF7B62B8);
        float e = floor ? y0 : y1;
        rect(c, -30, e - 6, W + 30, e + 6, INK);
        rect(c, -30, floor ? e - 1 : e - 4, W + 30, floor ? e + 5 : e + 1, 0xFFB9A3F0);
        for (int k = -1; k < 24; k++) {
            float x = k * 84 - scroll % 84;
            gbox(c, x + 3, floor ? e + 14 : e - 42, x + 78, floor ? e + 42 : e - 14, 7, 0xFF8F78CC, 0xFF664FA0);
            gbox(c, x + 45, floor ? e + 48 : e - 76, x + 120, floor ? e + 76 : e - 48, 7, 0xFF7A63B8, 0xFF54408C);
        }
    }

    public void draw(Canvas c) {
        for (int k = -1; k < 10; k++) {
            float x = k * 210 - scroll * 0.35f % 210;
            gbox(c, x, top, x + 34, bot, 0, 0xFF4B3A86, 0xFF6A56AC);
            glow(c, x + 17, cy - 60, 90, 0x55FFE08A);
            dot(c, x + 17, cy - 60, 11, 0xFFFFE9A0);
        }
        wall(c, -30, top, false);
        wall(c, bot, H + 30, true);
        int living = 0;
        for (int i = 0; i < n; i++) if (!out[i]) living |= 1 << i;
        for (int k = 0; k < C; k++) if (kx[k] > -100 && (kt[k] & living) != living) {
            float w = Math.abs(cos(time * 5 + k));
            oval(c, kx[k], ky[k], 14 * w + 3, 17, 0xFF9A6A10);
            oval(c, kx[k], ky[k], 12 * w + 1, 14, GOLD);
            oval(c, kx[k] - 3 * w, ky[k] - 4, 4 * w, 5, 0xAAFFFFFF);
        }
        for (int k = 0; k < M; k++) {
            if (ox[k] < -100) continue;
            float b = os[k] > 0 ? bot : top, d = os[k];
            int col = ok[k] == 0 ? 0xFF2FC79A : ok[k] == 1 ? 0xFFFF5A78 : 0xFF4F8BFF;
            glow(c, ox[k], b - d * 20, 80, alpha(col, 0.5f));
            float[] p = {ox[k] - 38, b, ox[k] - 30, b - d * 42, ox[k] - 14, b - d * 30, ox[k], b - d * 68, ox[k] + 14, b - d * 30, ox[k] + 30, b - d * 42, ox[k] + 38, b};
            opoly(c, col, 9, p, 7);
            gpoly(c, d > 0 ? light(col, 0.4f) : shade(col, 0.25f), d > 0 ? shade(col, 0.25f) : light(col, 0.4f), p, 7);
            for (int s = -1; s <= 1; s += 2) {
                circ(c, ox[k] + s * 10, b - d * 17, 6.5f, WHITE);
                circ(c, ox[k] + s * 10 - 2, b - d * 16, 3.4f, INK);
            }
        }
        for (int i = 0; i < n; i++) {
            if (out[i] || safe[i] > 0 && (int) (safe[i] * 14) % 2 == 0) continue;
            boolean run = v[i] == 0;
            float yy = y[i] + (run ? -g[i] * Math.abs(sin(time * 16 + i)) * 8 : 0), st = run ? 0 : Math.min(0.25f, Math.abs(v[i]) / 5000);
            shadow(c, px(i), g[i] > 0 ? bot - 2 : top + 4, 26);
            c.save();
            if (g[i] < 0) c.scale(1, -1, px(i), yy);
            critter(c, i, px(i), yy, 28, 0.9f, 0, run ? CALM : HAPPY, 1 - st, 1 + st, 8);
            c.restore();
            aura(c, i, px(i), yy, 28);
            for (int k = 0; k < purse[i]; k++) circ(c, px(i) - 20 + k * 10, yy - g[i] * 50, 4, GOLD);
        }
    }
}
