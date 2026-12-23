package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Tiles crack under your feet. Keep moving; lift your finger to jump a hole. */
public class CrumbleFloor extends MiniGame {
    int cols, rows;
    float cell, gx, gy;
    float[] tile;
    final float[] x = new float[4], y = new float[4], air = new float[4], fall = new float[4], fdx = new float[4], fdy = new float[4], stuck = new float[4];
    static final float JUMP = 0.5f, CRACK = 0.62f;

    protected void init() {
        theme = Scene.LAVA;
        goods = new int[]{FAST, SHIELD, FREEZE};
        elim = true;
        limit = 60;
        cell = 66;
        cols = (int) ((aw - 10) / cell);
        rows = (int) ((ah - 10) / cell);
        gx = cx - cols * cell / 2;
        gy = cy - rows * cell / 2;
        tile = new float[cols * rows];
        for (int k = 0; k < tile.length; k++) tile[k] = 1;
        for (int i = 0; i < n; i++) {
            x[i] = spawnX(i, 0.6f);
            y[i] = spawnY(i, 0.55f);
            air[i] = -1;
            fdx[i] = x[i] < cx ? 1 : -1;
        }
    }

    float at(float qx, float qy) {
        int a = (int) Math.floor((qx - gx) / cell), b = (int) Math.floor((qy - gy) / cell);
        return a < 0 || b < 0 || a >= cols || b >= rows ? 0 : tile[a + b * cols];
    }

    protected void release(int i) {
        if (air[i] < 0 && Math.abs(sx[i]) + Math.abs(sy[i]) > 0.2f) {
            air[i] = 0;
            fdx[i] = sx[i];
            fdy[i] = sy[i];
            snd(Sfx.JUMP);
        }
    }

    /** How pleasant it is to stand at a point: solid tiles there and around it. */
    float comfort(float qx, float qy) {
        float v = Math.max(-0.6f, at(qx, qy)) * 1.6f;
        for (int k = 0; k < 4; k++) v += Math.max(-0.2f, at(qx + DX[k] * cell, qy + DY[k] * cell)) * 0.5f;
        return v;
    }

    static final int[] DX = {1, 0, -1, 0}, DY = {0, 1, 0, -1};

    protected void bot(int i, float dt) {
        if (air[i] >= 0) return;
        bt[i] -= dt;
        if (bt[i] > 0) return;
        bt[i] = 0.04f + (1 - sk[i]) * 0.2f;
        float here = at(x[i], y[i]), best = -99, ba = 0, land = JUMP * 285;
        boolean leap = false;
        for (int k = 0; k < 16; k++) {
            float a = k * 0.3927f, dx = cos(a), dy = sin(a);
            float keep = (dx * sx[i] + dy * sy[i]) * 0.35f + (dx * (cx - x[i]) / aw + dy * (cy - y[i]) / ah) * 0.8f;
            if (at(x[i] + dx * cell * 0.55f, y[i] + dy * cell * 0.55f) > 0.2f) {
                float v = comfort(x[i] + dx * cell, y[i] + dy * cell) + comfort(x[i] + dx * cell * 2, y[i] + dy * cell * 2) * 0.6f + keep + err(i, 1.1f);
                if (v > best) { best = v; ba = a; leap = false; }
            }
            float qx = clamp(x[i] + dx * land, gx + 12, gx + cols * cell - 12), qy = clamp(y[i] + dy * land, gy + 12, gy + rows * cell - 12);
            if (at(qx, qy) > 0.6f) {
                float v = comfort(qx, qy) * 1.6f - (here > 0.45f ? 2.4f : 0.6f) + keep + err(i, 1.1f);
                if (v > best) { best = v; ba = a; leap = true; }
            }
        }
        if (!held[i]) btn(i, true);
        stick(i, cos(ba), sin(ba));
        if (leap) btn(i, false);
    }

    protected boolean goodPlace(float[] p) {
        return at(p[0], p[1]) >= 1;
    }

    protected void update(float dt) {
        goods(dt, x, y, 24);
        float speed = 215;
        for (int i = 0; i < n; i++) {
            if (out[i]) {
                fall[i] += dt * 1.8f;
                continue;
            }
            if (air[i] >= 0) {
                air[i] += dt;
                x[i] += fdx[i] * 285 * dt;
                y[i] += fdy[i] * 285 * dt;
                if (air[i] > JUMP) {
                    air[i] = -1;
                    snd(Sfx.LAND);
                    fx.puff(x[i] - 12, y[i] + 20, 0xAAD8C8F0);
                    fx.puff(x[i] + 12, y[i] + 20, 0xAAD8C8F0);
                }
            } else {
                x[i] += sx[i] * speed * pace(i) * dt;
                y[i] += sy[i] * speed * pace(i) * dt;
            }
            x[i] = clamp(x[i], gx + 12, gx + cols * cell - 12);
            y[i] = clamp(y[i], gy + 12, gy + rows * cell - 12);
            if (air[i] >= 0) continue;
            int k = (int) ((x[i] - gx) / cell) + (int) ((y[i] - gy) / cell) * cols;
            if (tile[k] <= 0) {
                if (shield[i] > 0) {
                    // The bubble carries its owner back up onto a fresh tile.
                    shield[i] = 0;
                    tile[k] = 1;
                    fx.wave(x[i], y[i], 90, 0xFF7FE8FF);
                    snd(Sfx.BUBBLE);
                    continue;
                }
                snd(Sfx.SPLASH);
                fx.splash(x[i], y[i] + 20, 0xFFFFB02E, 18);
                kill(i, x[i], y[i]);
            } else if (tile[k] >= 1 && t > 0.8f) tile[k] = 0.999f;
        }
        for (int k = 0; k < tile.length; k++) {
            if (tile[k] >= 1) continue;
            if (tile[k] > 0) {
                tile[k] -= dt / CRACK / 1.6f;
                if (tile[k] <= 0) {
                    fx.puff(gx + (k % cols + 0.5f) * cell, gy + (k / cols + 0.5f) * cell, 0xFF8E6FC2);
                    // Below zero the tile counts down to its return, which takes longer every second.
                    tile[k] = -(3.5f + t * 0.34f);
                }
            } else {
                tile[k] += dt;
                if (tile[k] >= 0) tile[k] = 1;
            }
        }
        // Loose tiles start to drop by themselves so that nobody can camp.
        if (t > 8 && chance(dt * (1 + (t - 8) * 0.28f))) {
            int k = ri(tile.length);
            if (tile[k] >= 1) tile[k] = 0.999f;
        }
    }

    public void draw(Canvas c) {
        for (int k = 0; k < 7; k++) glow(c, (k * 263 + time * 18) % (W + 200) - 100, k * 191 % H, 120 + 20 * sin(time * 2 + k), 0x44FFF08A);
        // tiles are drawn row by row so that each one covers the side of the row behind it
        for (int b = 0; b < rows; b++) for (int a = 0; a < cols; a++) {
            int k = a + b * cols;
            float l0 = gx + a * cell, u0 = gy + b * cell;
            if (tile[k] <= 0) {
                if (tile[k] > -0.9f) {
                    float q = cell * 0.44f * (1 + tile[k] / 0.9f), mx = l0 + cell / 2, my = u0 + cell / 2 + 20 * -tile[k];
                    box(c, mx - q, my - q, mx + q, my + q, 9, 0x99B79CF5);
                }
                continue;
            }
            boolean bad = tile[k] < 1;
            float w = bad ? (1 - tile[k]) * 7 : 0, sh = bad ? sin(time * 60 + k) * 3 : 0, dn = bad ? (1 - tile[k]) * 9 : 0;
            float l = l0 + 2 + w + sh, u = u0 + 2 + w + dn, r = cell - 4 - w * 2;
            int col = bad ? mix(0xFFFF6B5A, 0xFFFFC9A0, tile[k]) : (a + b) % 2 == 0 ? 0xFFC4B4EA : 0xFFAE9CDC;
            box(c, l - 1, u + 10, l + r + 1, u + r + 13, 11, 0xFF3A2558);
            gbox(c, l, u + r - 12, l + r, u + r + 11, 9, shade(col, 0.38f), shade(col, 0.6f));
            gbox(c, l, u, l + r, u + r - 3, 10, light(col, 0.2f), shade(col, 0.06f));
            box(c, l + 9, u + 3, l + r - 9, u + 7, 2, 0x77FFFFFF);
            if (bad) {
                line(c, l + r * 0.2f, u + r * 0.3f, l + r * 0.5f, u + r * 0.5f, 5, 0xFF7A1F2A);
                line(c, l + r * 0.5f, u + r * 0.5f, l + r * 0.4f, u + r * 0.8f, 5, 0xFF7A1F2A);
                line(c, l + r * 0.5f, u + r * 0.5f, l + r * 0.8f, u + r * 0.4f, 5, 0xFF7A1F2A);
            } else if ((a * 7 + b * 5) % 11 == 0) {
                ring(c, l + r / 2, u + r / 2, r * 0.22f, 4, shade(col, 0.16f));
            }
        }
        drawGoods(c);
        for (int i = 0; i < n; i++) {
            if (out[i]) {
                if (fall[i] < 1) critter(c, i, x[i], y[i] + fall[i] * 50, 29 * (1 - fall[i]), 0, 0, SCARED);
                continue;
            }
            float z = air[i] < 0 ? 0 : sin(air[i] / JUMP * 3.14f), run = air[i] < 0 && held[i] ? Math.abs(sin(t * 15 + i)) * 6 : 0;
            shadow(c, x[i], y[i] + 22, 28 - z * 9);
            critter(c, i, x[i], y[i] - 6 - z * 52 - run, 28 + z * 4, sx[i], sy[i], z > 0 ? HAPPY : at(x[i], y[i]) < 0.5f ? SCARED : CALM, 1 - z * 0.1f, 1 + z * 0.1f, (air[i] < 0 ? sx[i] : fdx[i]) * 11);
            aura(c, i, x[i], y[i] - 6 - z * 52, 28);
        }
    }
}
