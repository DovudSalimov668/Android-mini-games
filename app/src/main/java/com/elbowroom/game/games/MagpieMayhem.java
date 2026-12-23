package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Carry shiny things home, two at a time. Nobody is guarding the other nests. */
public class MagpieMayhem extends MiniGame {
    static final int M = 18;
    final float[] ix = new float[M], iy = new float[M];
    /** Owner nest of each item (-1 none), and carrier (-1 none). */
    final int[] nest = new int[M], by = new int[M], look = new int[M];
    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4], stun = new float[4], face = {1, -1, -1, 1};

    protected void init() {
        theme = Scene.MEADOW;
        ground = Scene.GRASS;
        goods = new int[]{FAST, SHIELD, FREEZE};
        limit = 46;
        for (int i = 0; i < n; i++) {
            x[i] = nx(i);
            y[i] = ny(i);
        }
        for (int k = 0; k < M; k++) {
            ix[k] = cx + rr(-0.26f, 0.26f) * aw;
            iy[k] = cy + rr(-0.32f, 0.32f) * ah;
            nest[k] = by[k] = -1;
            look[k] = ri(4);
        }
        // One item is the royal crown: heavy, and worth four.
        look[0] = 9;
        ix[0] = cx;
        iy[0] = cy;
    }

    float nx(int i) { return spawnX(i, 0.84f); }

    float ny(int i) { return spawnY(i, 0.74f); }

    int load(int i) {
        int q = 0;
        for (int k = 0; k < M; k++) if (by[k] == i) q += look[k] == 9 ? 2 : 1;
        return q;
    }

    /** The heavier magpie comes off worse in a collision. */
    void drop(int i) {
        if (shield[i] > 0) {
            shield[i] = 0;
            fx.wave(x[i], y[i], 90, 0xFF7FE8FF);
            snd(Sfx.METAL);
            return;
        }
        stun[i] = 0.7f;
        for (int q = 0; q < M; q++) if (by[q] == i) {
            by[q] = -1;
            ix[q] = clamp(x[i] + rr(-70, 70), ax + 20, ax + aw - 20);
            iy[q] = clamp(y[i] + rr(-70, 70), ay + 20, ay + ah - 20);
        }
    }

    protected void bot(int i, float dt) {
        bt[i] -= dt;
        if (bt[i] > 0) return;
        bt[i] = 0.1f + (1 - sk[i]) * 0.25f;
        int have = load(i);
        float gx = nx(i), gy = ny(i), best = 1e9f;
        if (have < 2) {
            for (int k = 0; k < M; k++) {
                if (by[k] >= 0 || nest[k] == i) continue;
                float d = dist(x[i], y[i], ix[k], iy[k]) - (look[k] == 9 ? 260 : 0) + (nest[k] >= 0 ? 90 - score[nest[k]] * 14 : 0) + (have > 0 ? 160 : 0);
                if (d < best) {
                    best = d;
                    gx = ix[k];
                    gy = iy[k];
                }
            }
            if (have > 0 && best > 320) {
                gx = nx(i);
                gy = ny(i);
            }
        }
        float a = ang(gx - x[i], gy - y[i]) + err(i, 0.3f);
        stick(i, cos(a), sin(a));
    }

    int turn;

    protected void update(float dt) {
        goods(dt, x, y, 22);
        for (int i = 0; i < n; i++) {
            stun[i] -= dt;
            float sp = stun[i] > 0 ? 0 : (300 - load(i) * 42) * pace(i), k = Math.min(1, dt * 7);
            vx[i] += (sx[i] * sp - vx[i]) * k;
            vy[i] += (sy[i] * sp - vy[i]) * k;
            x[i] = clamp(x[i] + vx[i] * dt, ax + 24, ax + aw - 24);
            y[i] = clamp(y[i] + vy[i] * dt, ay + 24, ay + ah - 24);
            if (Math.abs(vx[i]) > 20) face[i] = vx[i] > 0 ? 1 : -1;
        }
        for (int i = 0; i < n; i++) for (int j = 0; j < i; j++) if (stun[i] <= 0 && stun[j] <= 0 && dist(x[i], y[i], x[j], y[j]) < 48) {
            int li = load(i), lj = load(j);
            if (li + lj == 0) continue;
            if (li >= lj) drop(i);
            if (lj >= li) drop(j);
            fx.burst((x[i] + x[j]) / 2, (y[i] + y[j]) / 2, WHITE, 12, 320);
            snd(Sfx.HIT);
        }
        turn++;
        for (int z = 0; z < n; z++) {
            int i = (z + turn) % n;
            boolean home = dist(x[i], y[i], nx(i), ny(i)) < 66;
            for (int q = 0; q < M; q++) {
                if (by[q] == i && home) {
                    by[q] = -1;
                    nest[q] = i;
                    int c = 0;
                    for (int w = 0; w < M; w++) if (nest[w] == i) c++;
                    ix[q] = nx(i) + cos(c * 2.4f) * (10 + c * 2.6f);
                    iy[q] = ny(i) + sin(c * 2.4f) * (8 + c * 1.6f);
                    snd(look[q] == 9 ? Sfx.TILL : Sfx.COIN);
                    fx.stars(ix[q], iy[q], GOLD, look[q] == 9 ? 9 : 3);
                } else if (by[q] < 0 && nest[q] != i && stun[i] <= 0 && load(i) < 2 && dist(x[i], y[i], ix[q], iy[q]) < 34) {
                    if (nest[q] >= 0) {
                        fx.say(x[i], y[i] - 40, "THIEF!", 26, LIGHT[i]);
                        snd(Sfx.CAW);
                    }
                    nest[q] = -1;
                    by[q] = i;
                    snd(Sfx.POP);
                }
            }
        }
        for (int i = 0; i < n; i++) {
            score[i] = 0;
            for (int q = 0; q < M; q++) if (nest[q] == i) score[i] += look[q] == 9 ? 4 : 1;
        }
        for (int q = 0; q < M; q++) if (by[q] >= 0) {
            int slot = 0;
            for (int z = 0; z < q; z++) if (by[z] == by[q]) slot++;
            ix[q] = x[by[q]] + (slot == 0 ? -13 : 13);
            iy[q] = y[by[q]] + 30;
        }
    }

    void shiny(Canvas c, float px0, float py0, int k) {
        float tw = Math.max(0, sin(time * 3 + px0 * 0.05f));
        if (tw > 0.93f) star(c, px0 + 8, py0 - 10, 7, 0, WHITE);
        if (k == 9) {
            glow(c, px0, py0, 52, 0xAAFFE27A);
            wear(c, 1, px0, py0 + 12, 27);
        } else if (k == 0) {
            ring(c, px0, py0, 9, 9, INK);
            ring(c, px0, py0, 9, 4, GOLD);
            dot(c, px0, py0 - 10, 4, 0xFF7FF0FF);
        } else if (k == 1) {
            float[] p = {px0 - 12, py0 - 4, px0 - 6, py0 - 11, px0 + 6, py0 - 11, px0 + 12, py0 - 4, px0, py0 + 12};
            opoly(c, 0xFF7FE8FF, 6, p, 5);
        } else if (k == 2) {
            dot(c, px0, py0, 10, GOLD);
            text(c, "c", px0, py0 - 1, 15, 0xFFB57A10);
        } else star(c, px0, py0, 13, 0, 0xFFFF9BD2);
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        for (int k = 0; k < 3; k++) oval(c, cx, cy, aw * (0.32f - k * 0.07f), ah * (0.38f - k * 0.08f), k % 2 == 0 ? 0x18306010 : 0x22FFFFD0);
        for (int i = 0; i < n; i++) {
            float x0 = nx(i), y0 = ny(i) + 8;
            glow(c, x0, y0 + 26, 120, 0x66103010);
            oval(c, x0, y0 + 10, 76, 56, 0xFF4A2A14);
            oval(c, x0, y0 + 6, 72, 52, 0xFF8F5F34);
            java.util.Random r = new java.util.Random(i);
            for (int k = 0; k < 54; k++) {
                float a = k * 0.1164f, d = 0.78f + r.nextFloat() * 0.22f, b = a + 0.3f + r.nextFloat() * 0.3f;
                line(c, x0 + cos(a) * 72 * d, y0 + 5 + sin(a) * 52 * d, x0 + cos(b) * 72 * d, y0 + 3 + sin(b) * 52 * d, 4, new int[]{0xFFB98354, 0xFF7A4F2A, 0xFFD0A070}[k % 3]);
            }
            oval(c, x0, y0 + 2, 53, 36, 0xFF4A2A14);
            oval(c, x0, y0 + 4, 51, 33, DARK[i]);
            oval(c, x0, y0 + 8, 43, 26, COL[i]);
        }
    }

    public void draw(Canvas c) {
        for (int k = 0; k < M; k++) if (by[k] < 0) {
            if (nest[k] < 0) shadow(c, ix[k], iy[k] + 13, 14);
            shiny(c, ix[k], iy[k], look[k]);
        }
        drawGoods(c);
        for (int i = 0; i < n; i++) {
            float z = 20 + sin(time * 8 + i) * 5, fl = sin(time * 22 + i) * 21;
            shadow(c, x[i], y[i] + 32, 27);
            for (int s = -1; s <= 1; s += 2) {
                float[] w = {x[i] + s * 16, y[i] - z - 9, x[i] + s * 40, y[i] - z - 18 - fl, x[i] + s * 62, y[i] - z - 8 - fl * 0.8f, x[i] + s * 46, y[i] - z + 4 - fl * 0.3f, x[i] + s * 20, y[i] - z + 14};
                opoly(c, DARK[i], 7, w, 5);
                gpoly(c, light(COL[i], 0.2f), DARK[i], w, 5);
            }
            critter(c, i, x[i], y[i] - z, 27, sx[i], sy[i], stun[i] > 0 ? DIZZY : load(i) > 0 ? HAPPY : CALM, 1, 1, clamp(vx[i] * 0.05f, -16, 16));
            aura(c, i, x[i], y[i] - z, 27);
        }
        for (int k = 0; k < M; k++) if (by[k] >= 0) shiny(c, ix[k], iy[k] - 10, look[k]);
        for (int i = 0; i < n; i++) otext(c, scoreText(i), nx(i), ny(i) - 66, 38, COL[i]);
    }
}
