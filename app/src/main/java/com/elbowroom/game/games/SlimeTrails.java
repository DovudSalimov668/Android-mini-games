package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Snails that leave deadly slime. Each press turns the other way from the last one. */
public class SlimeTrails extends MiniGame {
    static final int CELL = 6;
    final float[] x = new float[4], y = new float[4], a = new float[4], side = new float[4], gap = new float[4];
    final float[][] pts = new float[4][8000];
    final int[] cnt = new int[4];
    byte[] grid;
    float[] when;
    int gw, gh;
    final boolean[] pen = new boolean[4];
    final float[] lx = new float[4], ly = new float[4];

    protected void init() {
        theme = Scene.MEADOW;
        ground = Scene.GRASS;
        goods = new int[]{SPECIAL, SHIELD};
        heats = 3;
        limit = 45;
        gw = (int) (W / CELL) + 2;
        gh = (int) (H / CELL) + 2;
        grid = new byte[gw * gh];
        when = new float[gw * gh];
        startHeat();
    }

    protected void startHeat() {
        salt();
        for (int i = 0; i < n; i++) {
            ghost[i] = 0;
            x[i] = lx[i] = spawnX(i, rr(0.5f, 0.75f));
            y[i] = ly[i] = spawnY(i, rr(0.4f, 0.7f));
            a[i] = ang(cx - x[i], cy - y[i]) + rr(-0.9f, 0.9f);
            side[i] = chance(0.5f) ? 1 : -1;
            gap[i] = rr(1.8f, 3.2f);
        }
    }

    final float[] ghost = new float[4];
    float melt;

    /** Dissolves every trail on the lawn. */
    void salt() {
        java.util.Arrays.fill(grid, (byte) 0);
        for (int i = 0; i < n; i++) cnt[i] = 0;
    }

    protected void picked(int i, int kind) {
        if (kind != SPECIAL) return;
        for (int k = 0; k < n; k++) for (int q = 0; q < cnt[k]; q += 88) fx.puff(pts[k][q], pts[k][q + 1], WHITE);
        salt();
        melt = 1;
        fx.say(cx, cy - 40, "SALT!", 60, WHITE);
        snd(Sfx.SPLASH);
    }

    protected void goodIcon(Canvas c, int kind, float x0, float y0, float s) {
        if (kind != SPECIAL) {
            super.goodIcon(c, kind, x0, y0, s);
            return;
        }
        obox(c, x0 - s * 0.55f, y0 - s * 0.5f, x0 + s * 0.55f, y0 + s, 4, WHITE);
        obox(c, x0 - s * 0.45f, y0 - s, x0 + s * 0.45f, y0 - s * 0.45f, 3, 0xFFB9C3D6);
        for (int k = -1; k <= 1; k++) circ(c, x0 + k * s * 0.24f, y0 - s * 0.72f + Math.abs(k) * s * 0.08f, s * 0.08f, INK);
        box(c, x0 - s * 0.4f, y0 + s * 0.02f, x0 + s * 0.4f, y0 + s * 0.6f, 3, 0xFF5FB4FF);
    }

    float speed() {
        return 135 + t * 1.6f;
    }

    protected void release(int i) {
        side[i] = -side[i];
    }

    boolean bad(int i, float qx, float qy) {
        if (qx < ax + 6 || qx > ax + aw - 6 || qy < ay + 6 || qy > ay + ah - 6) return true;
        int k = (int) (qx / CELL) + (int) (qy / CELL) * gw;
        return ghost[i] <= 0 && grid[k] != 0 && !(grid[k] == i + 1 && t - when[k] < 0.35f);
    }

    /** How far snail i can slide if it turns for `bend` steps and then goes straight. */
    int clear(int i, float turn, int bend) {
        float qx = x[i], qy = y[i], q = a[i], step = 7, rate = 2.75f * step / speed();
        int far = 30 + (int) (sk[i] * 26);
        for (int k = 1; k < far; k++) {
            if (k <= bend) q += turn * rate;
            qx += cos(q) * step;
            qy += sin(q) * step;
            if (bad(i, qx, qy) || bad(i, qx + sin(q) * 10, qy - cos(q) * 10) || bad(i, qx - sin(q) * 10, qy + cos(q) * 10)) return k;
        }
        return far;
    }

    final float[] until = new float[4];

    protected void bot(int i, float dt) {
        if (held[i]) {
            if (heldFor[i] >= until[i] || heldFor[i] > 0.1f && clear(i, side[i], 9) < 4 && clear(i, 0, 0) > 5) btn(i, false);
            return;
        }
        bt[i] -= dt;
        if (bt[i] > 0) return;
        bt[i] = 0.03f + (1 - sk[i]) * 0.14f;
        int ahead = clear(i, 0, 0), need = 9 + (int) (sk[i] * 13);
        if (ahead > need && !chance(0.02f)) return;
        float best = ahead * 1.05f, bs = 0;
        int bb = 0;
        for (int s = -1; s <= 1; s += 2) for (int b = 5; b <= 29; b += 6) {
            float v = clear(i, s, b) - (s == side[i] ? 0 : 1) + err(i, 7);
            if (v > best) {
                best = v;
                bs = s;
                bb = b;
            }
        }
        if (bs == 0) return;
        if (bs != side[i]) botTap(i);
        until[i] = bb * 7 / speed();
        btn(i, true);
    }

    protected void update(float dt) {
        goods(dt, x, y, 18);
        melt = Math.max(0, melt - dt * 2);
        for (int i = 0; i < n; i++) ghost[i] -= dt;
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            if (held[i]) a[i] += side[i] * 2.75f * dt;
            x[i] += cos(a[i]) * speed() * dt;
            y[i] += sin(a[i]) * speed() * dt;
            gap[i] -= dt;
            if (gap[i] < -0.24f) gap[i] = rr(1.8f, 3.2f);
            boolean draw = gap[i] > 0 && t > 0.7f;
            if (!draw) {
                lx[i] = x[i];
                ly[i] = y[i];
            } else if (dist(x[i], y[i], lx[i], ly[i]) > 6 && cnt[i] < 7990) {
                float[] p = pts[i];
                p[cnt[i]++] = lx[i]; p[cnt[i]++] = ly[i]; p[cnt[i]++] = x[i]; p[cnt[i]++] = y[i];
                lx[i] = x[i];
                ly[i] = y[i];
                for (int ox = -1; ox <= 1; ox++) for (int oy = -1; oy <= 1; oy++) {
                    int k = (int) clamp(x[i] / CELL + ox, 0, gw - 1) + (int) clamp(y[i] / CELL + oy, 0, gh - 1) * gw;
                    if (grid[k] == 0) {
                        grid[k] = (byte) (i + 1);
                        when[k] = t;
                    }
                }
            }
            pen[i] = draw;
        }
        for (int i = 0; i < n; i++)
            if (!out[i] && bad(i, x[i] + cos(a[i]) * 11, y[i] + sin(a[i]) * 11)) {
                boolean wall = x[i] < ax + 18 || x[i] > ax + aw - 18 || y[i] < ay + 18 || y[i] > ay + ah - 18;
                if (shield[i] > 0 && !wall) {
                    shield[i] = 0;
                    ghost[i] = 0.7f;
                    fx.wave(x[i], y[i], 80, 0xFF7FE8FF);
                    snd(Sfx.BUBBLE);
                    continue;
                }
                snd(Sfx.SPLASH);
                fx.splash(x[i], y[i], COL[i], 12);
                kill(i, x[i], y[i]);
            }
    }

    public void draw(Canvas c) {
        for (int i = 0; i < n; i++) {
            lines(c, pts[i], 0, cnt[i], 19, edge(COL[i]));
            lines(c, pts[i], 0, cnt[i], 13, COL[i]);
            c.save();
            c.translate(-2, -3);
            lines(c, pts[i], 0, cnt[i], 4, light(COL[i], 0.55f));
            c.restore();
        }
        if (melt > 0) rect(c, ax, ay, ax + aw, ay + ah, alpha(WHITE, melt * 0.7f));
        drawGoods(c);
        for (int i = 0; i < n; i++) {
            float q = a[i] + side[i] * 0.9f, sx0 = x[i] - cos(a[i]) * 13, sy0 = y[i] - sin(a[i]) * 13;
            if (!out[i]) {
                arc(c, x[i], y[i], 42, a[i] * 57.3f + (side[i] > 0 ? 12 : -62), 50, 7, held[i] ? WHITE : 0x99FFFFFF);
                arrow(c, x[i] + cos(q + side[i] * 0.2f) * 42, y[i] + sin(q + side[i] * 0.2f) * 42, 12, q + side[i] * 1.6f, WHITE);
            }
            shadow(c, sx0, sy0 + 13, 24);
            dot(c, sx0, sy0 - 3, 18, DARK[i]);
            arc(c, sx0, sy0 - 3, 11, a[i] * 57, 270, 4, LIGHT[i]);
            arc(c, sx0, sy0 - 3, 5, a[i] * 57 + 90, 230, 3.5f, LIGHT[i]);
            critter(c, i, x[i] + cos(a[i]) * 6, y[i] + sin(a[i]) * 6, 16, cos(a[i]), sin(a[i]), out[i] ? DIZZY : ghost[i] > 0 ? HAPPY : CALM);
            if (!out[i]) aura(c, i, x[i], y[i], 20);
        }
    }
}
