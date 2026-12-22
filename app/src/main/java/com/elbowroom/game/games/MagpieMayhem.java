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
        limit = 45;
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
    }

    float nx(int i) { return spawnX(i, 0.84f); }

    float ny(int i) { return spawnY(i, 0.74f); }

    int load(int i) {
        int q = 0;
        for (int k = 0; k < M; k++) if (by[k] == i) q++;
        return q;
    }

    /** The heavier magpie comes off worse in a collision. */
    void drop(int i) {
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
                float d = dist(x[i], y[i], ix[k], iy[k]) + (nest[k] >= 0 ? 90 - score[nest[k]] * 14 : 0) + (have > 0 ? 160 : 0);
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
        for (int i = 0; i < n; i++) {
            stun[i] -= dt;
            float sp = stun[i] > 0 ? 0 : 300 - load(i) * 42, k = Math.min(1, dt * 7);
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
                    snd(Sfx.COIN);
                } else if (by[q] < 0 && nest[q] != i && stun[i] <= 0 && load(i) < 2 && dist(x[i], y[i], ix[q], iy[q]) < 34) {
                    if (nest[q] >= 0) fx.say(x[i], y[i] - 40, "THIEF!", 24, LIGHT[i]);
                    nest[q] = -1;
                    by[q] = i;
                    snd(Sfx.POP);
                }
            }
        }
        for (int i = 0; i < n; i++) {
            score[i] = 0;
            for (int q = 0; q < M; q++) if (nest[q] == i) score[i]++;
        }
        for (int q = 0; q < M; q++) if (by[q] >= 0) {
            int slot = 0;
            for (int z = 0; z < q; z++) if (by[z] == by[q]) slot++;
            ix[q] = x[by[q]] + (slot == 0 ? -13 : 13);
            iy[q] = y[by[q]] + 30;
        }
    }

    void shiny(Canvas c, float px0, float py0, int k) {
        if (k == 0) {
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

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF4A7FA8);
        obox(c, ax, ay, ax + aw, ay + ah, 24, 0xFFBFD98B);
        oval(c, cx, cy, aw * 0.3f, ah * 0.37f, 0xFFB0CC7A);
        for (int i = 0; i < n; i++) {
            oval(c, nx(i), ny(i) + 6, 68, 50, INK);
            oval(c, nx(i), ny(i) + 4, 63, 45, 0xFF9B6B3E);
            oval(c, nx(i), ny(i) + 4, 50, 33, COL[i]);
            for (int k = 0; k < 10; k++) line(c, nx(i) + cos(k * 0.63f) * 56, ny(i) + 4 + sin(k * 0.63f) * 38, nx(i) + cos(k * 0.63f + 0.5f) * 62, ny(i) + 4 + sin(k * 0.63f + 0.5f) * 44, 4, 0xFF7A5230);
        }
        for (int k = 0; k < M; k++) if (by[k] < 0) shiny(c, ix[k], iy[k], look[k]);
        for (int i = 0; i < n; i++) {
            float z = 16 + sin(time * 8 + i) * 5, fl = sin(time * 22 + i) * 17;
            shadow(c, x[i], y[i] + 32, 24);
            for (int s = -1; s <= 1; s += 2) {
                float[] w = {x[i] + s * 16, y[i] - z - 6, x[i] + s * 50, y[i] - z - 10 - fl, x[i] + s * 22, y[i] - z + 14};
                opoly(c, DARK[i], 6, w, 3);
            }
            critter(c, i, x[i], y[i] - z, 25, sx[i], sy[i], stun[i] > 0 ? DIZZY : load(i) > 0 ? HAPPY : CALM);
        }
        for (int k = 0; k < M; k++) if (by[k] >= 0) shiny(c, ix[k], iy[k] - 8, look[k]);
        for (int i = 0; i < n; i++) otext(c, scoreText(i), nx(i), ny(i) - 66, 34, COL[i]);
    }
}
