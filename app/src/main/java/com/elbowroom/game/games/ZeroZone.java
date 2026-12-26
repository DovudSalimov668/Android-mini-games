package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Battle royale: sixteen animals, one island, a shrinking ring. The last one standing wins. */
public class ZeroZone extends BigGame {
    static final int F = 16;
    static final float WS = 3300;
    final float[] x = new float[F], y = new float[F], vx = new float[F], vy = new float[F], aim = new float[F], hp = new float[F], sh = new float[F], cool = new float[F], dash = new float[F], dashCool = new float[F], flash = new float[F], hurt = new float[F], seen = new float[F], think = new float[F],
            gx = new float[F], gy = new float[F], stuck = new float[F], bush = new float[F], react = new float[F];
    final int[] gun = new int[F], ammo = new int[F], kills = new int[F], place = new int[F], killer = new int[F], foe = new int[F], meds = new int[F];
    final boolean[] dead = new boolean[F], shoot = new boolean[F];
    final float[] mx = new float[F], my = new float[F];
    final Look[] look = new Look[F];
    int left = F;
    float over = -1;
    boolean won;

    /** Walls: left, top, right, bottom. */
    static final int WL = 90;
    final float[][] wall = new float[WL][];
    int walls;
    final float[][] roof = new float[12][];
    int roofs;
    static final int[] ROOF = {0xFFD8604A, 0xFF4F8FD8, 0xFFE0A03C, 0xFF7A68C8, 0xFF4FA872};
    /** Round things: 0 tree, 1 rock, 2 bush, 3 crate. */
    static final int O = 150;
    final float[] ox = new float[O], oy = new float[O], or = new float[O];
    final int[] ok = new int[O];
    int os;

    static final int P = 70;
    final float[] px = new float[P], py = new float[P];
    /** 1..7 gun, 8 medicine, 9 shield, 10 ammunition; 0 nothing. */
    final int[] pk = new int[P];

    static final int B = 170;
    final float[] bx = new float[B], by = new float[B], bvx = new float[B], bvy = new float[B], bl = new float[B];
    final int[] bo = new int[B], bk = new int[B];
    /** Effects in the world: puffs and rings, seen by every view. */
    static final int X = 70;
    final float[] ex = new float[X], ey = new float[X], et = new float[X], el = new float[X], er = new float[X], evx = new float[X], evy = new float[X];
    final int[] ec = new int[X], ek = new int[X];
    int en;

    float zx, zy, zr = 2300, tx, ty, tr, phaseT = 22, fromR, fromX, fromY, drop = 34;
    int phase;
    boolean closing;
    static final float[] SIZE = {1150, 720, 420, 220, 90, 0};
    final String[] feed = new String[4];
    final int[] feedCol = new int[4];
    float feedT;

    public ZeroZone() {
        split = true;
        labelA = "FIRE";
        labelB = "DASH";
    }

    protected void init() {
        for (int i = 0; i < F; i++) {
            look[i] = i < n ? Look.of[i] : Look.random(rnd, Look.HATS, Look.EXTRAS);
            if (i >= n) look[i].color = stage == 1 ? new int[]{2, 0, 1, 3}[squad(i)] : (i * 3 + 2) % Look.PAINT.length;
            foe[i] = killer[i] = -1;
            hp[i] = 100;
        }
        // houses on a loose grid
        for (int k = 0; k < 9; k++) {
            float w = rr(300, 420), h = rr(250, 330), l = 380 + k % 3 * 1050 + rr(-110, 110), t0 = 380 + k / 3 * 1050 + rr(-110, 110);
            house(l, t0, l + w, t0 + h, k);
        }
        for (int tries = 0; os < O && tries < 4000; tries++) {
            int k = os < 62 ? 0 : os < 88 ? 1 : os < 128 ? 2 : 3;
            float r0 = k == 0 ? 24 : k == 1 ? rr(30, 48) : k == 2 ? rr(46, 62) : 30, x0 = rr(90, WS - 90), y0 = rr(90, WS - 90);
            if (Math.abs(x0 - WS / 2) < 70 + r0 || Math.abs(y0 - WS / 2) < 70 + r0) continue;
            boolean free = true;
            for (int q = 0; q < roofs && free; q++) free = x0 < roof[q][0] - r0 - 70 || x0 > roof[q][2] + r0 + 70 || y0 < roof[q][1] - r0 - 70 || y0 > roof[q][3] + r0 + 70;
            for (int q = 0; q < os && free; q++) free = dist(x0, y0, ox[q], oy[q]) > r0 + or[q] + (k == 2 ? 20 : 66);
            if (!free) continue;
            ox[os] = x0;
            oy[os] = y0;
            or[os] = r0;
            ok[os++] = k;
        }
        float a0 = rr(0, 6.28f);
        for (int i = 0; i < F; i++) {
            float g = a0 + (stage == 1 ? squad(i) * 1.5708f + i % 4 * 0.07f : i * 6.283f / F);
            x[i] = WS / 2 + cos(g) * 1330;
            y[i] = WS / 2 + sin(g) * 1330;
            aim[i] = g + 3.14f;
            gx[i] = WS / 2;
            gy[i] = WS / 2;
            for (int k = 0; k < 6; k++) out(i);
        }
        raster();
        for (int q = 0; q < roofs; q++) for (int k = 0; k < 3; k++) loot(roof[q][0] + 60 + k * (roof[q][2] - roof[q][0] - 120) / 2, (roof[q][1] + roof[q][3]) / 2 + rr(-40, 40), k == 1 ? 7 + 1 + ri(3) : gunFor(0.35f));
        for (int k = 0; k < 24; k++) loot(rr(200, WS - 200), rr(200, WS - 200), k % 3 == 0 ? 8 + ri(3) : gunFor(0.1f));
        zx = zy = tx = ty = WS / 2;
        for (int k = 0; k < 4; k++) eyeX[k] = Float.NaN;
        paintIsland();
    }

    int gunFor(float luck) {
        float q = rnd.nextFloat() - luck;
        return q < 0 ? 4 + ri(4) : q < 0.45f ? 1 : q < 0.72f ? 2 : 3;
    }

    void house(float l, float t0, float r, float b0, int k) {
        roof[roofs++] = new float[]{l, t0, r, b0, k % ROOF.length};
        float w = 16, mid = (l + r) / 2, my0 = (t0 + b0) / 2;
        boolean flip = k % 2 == 0;
        // two doors on opposite sides
        side(l, t0, r, t0 + w, flip, mid);
        side(l, b0 - w, r, b0, flip, mid);
        side(l, t0, l + w, b0, !flip, my0);
        side(r - w, t0, r, b0, !flip, my0);
    }

    void side(float l, float t0, float r, float b0, boolean door, float mid) {
        if (!door) wall[walls++] = new float[]{l, t0, r, b0};
        else if (r - l > b0 - t0) {
            wall[walls++] = new float[]{l, t0, mid - 48, b0};
            wall[walls++] = new float[]{mid + 48, t0, r, b0};
        } else {
            wall[walls++] = new float[]{l, t0, r, mid - 48};
            wall[walls++] = new float[]{l, mid + 48, r, b0};
        }
    }

    boolean loot(float x0, float y0, int k) {
        for (int q = 0; q < P; q++) if (pk[q] == 0) {
            pk[q] = k;
            px[q] = clamp(x0, 60, WS - 60);
            py[q] = clamp(y0, 60, WS - 60);
            return true;
        }
        return false;
    }

    // ---------------------------------------------------------------- geometry

    /** Pushes a body out of walls, trees and rocks. */
    void out(int i) {
        float r = 23;
        for (int k = 0; k < walls; k++) {
            float[] w = wall[k];
            if (x[i] < w[0] - r || x[i] > w[2] + r || y[i] < w[1] - r || y[i] > w[3] + r) continue;
            float cx0 = clamp(x[i], w[0], w[2]), cy0 = clamp(y[i], w[1], w[3]), d = dist(x[i], y[i], cx0, cy0);
            if (d >= r) continue;
            if (d > 0.01f) {
                x[i] = cx0 + (x[i] - cx0) / d * r;
                y[i] = cy0 + (y[i] - cy0) / d * r;
            } else if (w[2] - w[0] > w[3] - w[1]) y[i] = y[i] < (w[1] + w[3]) / 2 ? w[1] - r : w[3] + r;
            else x[i] = x[i] < (w[0] + w[2]) / 2 ? w[0] - r : w[2] + r;
        }
        for (int k = 0; k < os; k++) {
            if (ok[k] == 2 || or[k] <= 0) continue;
            float d = dist(x[i], y[i], ox[k], oy[k]), m = or[k] + r;
            if (d < m && d > 0.01f) {
                x[i] = ox[k] + (x[i] - ox[k]) / d * m;
                y[i] = oy[k] + (y[i] - oy[k]) / d * m;
            }
        }
        x[i] = clamp(x[i], 40, WS - 40);
        y[i] = clamp(y[i], 40, WS - 40);
    }

    private static final int GR = 300;
    private static final float CELL = WS / GR;
    /** What stands where: 0 nothing, else 1 + the index block() returns. */
    private final short[] grid = new short[GR * GR];

    private void raster() {
        for (int k = 0; k < walls; k++) {
            float[] w = wall[k];
            for (int j = (int) (w[1] / CELL); j <= (int) (w[3] / CELL); j++) for (int i = (int) (w[0] / CELL); i <= (int) (w[2] / CELL); i++) grid[i + j * GR] = (short) (1001 + k);
        }
        for (int k = 0; k < os; k++) if (ok[k] != 2) {
            float r = or[k] * 0.9f;
            for (int j = (int) ((oy[k] - r) / CELL); j <= (int) ((oy[k] + r) / CELL); j++) for (int i = (int) ((ox[k] - r) / CELL); i <= (int) ((ox[k] + r) / CELL); i++) if (dist((i + 0.5f) * CELL, (j + 0.5f) * CELL, ox[k], oy[k]) < r) grid[i + j * GR] = (short) (k + 1);
        }
    }

    /** Index of what blocks a small thing at the point: 1000 + wall, obstacle, or -1. */
    int block(float x0, float y0) {
        int i = (int) (x0 / CELL), j = (int) (y0 / CELL);
        return x0 < 0 || y0 < 0 || i >= GR || j >= GR ? -1 : grid[i + j * GR] - 1;
    }

    /** The next point of the way from robot i to its goal: through doors and round houses. */
    void way(int i) {
        wx0 = gx[i];
        wy0 = gy[i];
        int in = indoors(x[i], y[i]), to = indoors(wx0, wy0);
        if (in != to) {
            int k = in >= 0 ? in : to;
            float[] q = roof[k];
            float mxx = (q[0] + q[2]) / 2, myy = (q[1] + q[3]) / 2, best = 1e9f;
            boolean flip = k % 2 == 0;
            for (int e = -1; e <= 1; e += 2) {
                // out in the open, 60 in front of the door
                float hx = (q[2] - q[0]) / 2 + 60, hy = (q[3] - q[1]) / 2 + 60, dx = mxx + (flip ? 0 : e * hx), dy = myy + (flip ? e * hy : 0), d = dist(x[i], y[i], dx, dy) + dist(dx, dy, gx[i], gy[i]);
                if (d >= best) continue;
                best = d;
                if (in >= 0) {
                    boolean lined = Math.abs(flip ? x[i] - mxx : y[i] - myy) < 24;
                    wx0 = lined ? dx : flip ? mxx : x[i];
                    wy0 = lined ? dy : flip ? y[i] : myy;
                } else {
                    boolean lined = Math.abs(flip ? x[i] - mxx : y[i] - myy) < 24 && dist(x[i], y[i], dx, dy) < 90;
                    wx0 = lined ? mxx : dx;
                    wy0 = lined ? myy : dy;
                }
            }
            if (in >= 0 || dist(wx0, wy0, x[i], y[i]) < 90) return;
        } else if (in >= 0) return;
        for (int k = 0; k < roofs; k++) {
            float[] q = roof[k];
            if (!crosses(x[i], y[i], wx0, wy0, q, 30)) continue;
            float best = 1e9f, bx0 = wx0, by1 = wy0;
            for (int e = 0; e < 4; e++) {
                float cx0 = e % 2 == 0 ? q[0] - 52 : q[2] + 52, cy0 = e < 2 ? q[1] - 52 : q[3] + 52, d = dist(x[i], y[i], cx0, cy0) + dist(cx0, cy0, wx0, wy0);
                if (d < best && dist(x[i], y[i], cx0, cy0) > 26 && !crosses(x[i], y[i], cx0, cy0, q, 20)) {
                    best = d;
                    bx0 = cx0;
                    by1 = cy0;
                }
            }
            wx0 = bx0;
            wy0 = by1;
            return;
        }
    }

    private float wx0, wy0;

    static boolean crosses(float x0, float y0, float x1, float y1, float[] q, float m) {
        float a0 = 0, b0 = 1, dx = x1 - x0, dy = y1 - y0;
        for (int k = 0; k < 4; k++) {
            float p = k == 0 ? -dx : k == 1 ? dx : k == 2 ? -dy : dy, g = k == 0 ? x0 - q[0] + m : k == 1 ? q[2] + m - x0 : k == 2 ? y0 - q[1] + m : q[3] + m - y0;
            if (p == 0) {
                if (g < 0) return false;
            } else if (p < 0) a0 = Math.max(a0, g / p);
            else b0 = Math.min(b0, g / p);
        }
        return a0 < b0;
    }

    boolean sees(float x0, float y0, float x1, float y1) {
        float d = dist(x0, y0, x1, y1);
        int m = (int) (d / 24);
        for (int k = 1; k < m; k++) if (block(x0 + (x1 - x0) * k / m, y0 + (y1 - y0) * k / m) >= 0) return false;
        return true;
    }

    int indoors(float x0, float y0) {
        for (int k = 0; k < roofs; k++) if (x0 > roof[k][0] && x0 < roof[k][2] && y0 > roof[k][1] && y0 < roof[k][3]) return k;
        return -1;
    }

    /** Can i see j? Bushes hide whoever stays quiet. */
    boolean mates(int i, int j) {
        return stage == 1 && squad(i) == squad(j);
    }

    /** Squads of four: people and the robots at the table are the first one. */
    static int squad(int i) {
        return i / 4;
    }

    static final int[] FLAG = {0xFF7CF29A, 0xFFFF6B5A, 0xFF5FB4FF, 0xFFFFD23F};

    int squadsLeft() {
        int q = 0;
        for (int k = 0; k < 4; k++) for (int i = k * 4; i < k * 4 + 4; i++) if (!dead[i]) {
            q++;
            break;
        }
        return q;
    }

    boolean visible(int i, int j) {
        return mates(i, j) || bush[j] <= 0 || seen[j] > 0 || dist(x[i], y[i], x[j], y[j]) < 125;
    }

    // ---------------------------------------------------------------- fight

    protected void pressB(int i, boolean dn) {
        if (dn) leap(i, sx[i], sy[i]);
    }

    void leap(int i, float dx, float dy) {
        if (dashCool[i] > 0 || dead[i]) return;
        float l = dist(0, 0, dx, dy);
        if (l < 0.2f) {
            dx = cos(aim[i]);
            dy = sin(aim[i]);
            l = 1;
        }
        vx[i] = dx / l * 860;
        vy[i] = dy / l * 860;
        dash[i] = 0.2f;
        dashCool[i] = 2.2f;
        hear(Sfx.WHOOSH, x[i], y[i], 1);
    }

    protected float ready(int i, int k) {
        return k == 1 ? 1 - clamp(dashCool[i] / 2.2f, 0, 1) : gun[i] == 0 ? 1 : clamp(ammo[i] / (float) Guns.AMMO[gun[i]], 0.02f, 1);
    }

    /** Volume by the distance to the nearest person. */
    float near(float x0, float y0) {
        float d = 1e9f;
        for (int i = 0; i < n; i++) if (human[i] || !human[0]) d = Math.min(d, dist(x0, y0, x[i], y[i]));
        return clamp(1.15f - d / 1000, 0, 1);
    }

    void hear(int id, float x0, float y0, float pitch) {
        float v = near(x0, y0);
        if (v > 0.04f && !mute) Sfx.play(id, v, pitch);
    }

    void fire(int i) {
        int g = gun[i];
        cool[i] = Guns.RATE[g] * (i >= n || !human[i] ? 1.25f : 1);
        flash[i] = 0.07f;
        seen[i] = 1.2f;
        float v = near(x[i], y[i]);
        if (v > 0.04f && !mute) Guns.sound(g, v * (i < n && human[i] ? 0.85f : 0.5f));
        for (int q = 0; q < Guns.PELLETS[g]; q++) for (int k = 0; k < B; k++) if (bl[k] <= 0) {
            float h = aim[i] + rr(-1, 1) * Guns.SPREAD[g], s = Guns.SPEED[g];
            bx[k] = x[i] + cos(aim[i]) * 30;
            by[k] = y[i] - 6 + sin(aim[i]) * 30;
            bvx[k] = cos(h) * s;
            bvy[k] = sin(h) * s;
            bl[k] = Guns.RANGE[g] / s;
            bo[k] = i;
            bk[k] = g;
            break;
        }
        vx[i] -= cos(aim[i]) * 40;
        vy[i] -= sin(aim[i]) * 40;
        if (g > 0 && --ammo[i] <= 0) {
            gun[i] = 0;
            if (i < n && human[i]) snd(Sfx.RELOAD);
        }
    }

    void puff(int kind, float x0, float y0, float v0, float v1, float r, float life, int col) {
        en = (en + 1) % X;
        ek[en] = kind;
        ex[en] = x0;
        ey[en] = y0;
        evx[en] = v0;
        evy[en] = v1;
        er[en] = r;
        et[en] = el[en] = life;
        ec[en] = col;
    }

    void blood(float x0, float y0, int m, int col) {
        for (int k = 0; k < m; k++) puff(0, x0, y0, rr(-190, 190), rr(-190, 190), rr(4, 8), 0.35f, col);
    }

    void boom(float x0, float y0, int who, float dmg, float r) {
        hear(Sfx.BOOM, x0, y0, 1);
        puff(1, x0, y0, 0, 0, r, 0.35f, 0xFFFFB04F);
        for (int k = 0; k < 7; k++) puff(0, x0 + rr(-30, 30), y0 + rr(-30, 30), rr(-150, 150), rr(-150, 150), rr(14, 28), 0.5f, k % 2 == 0 ? 0xFFFF8A2E : 0xFF6A5A6A);
        for (int j = 0; j < F; j++) if (!dead[j] && dist(x0, y0, x[j], y[j]) < r) harm(j, who, dmg * (1 - dist(x0, y0, x[j], y[j]) / r * 0.6f));
        for (int k = 0; k < os; k++) if (ok[k] == 3 && or[k] > 0 && dist(x0, y0, ox[k], oy[k]) < r) smash(k);
    }

    void smash(int k) {
        if (or[k] <= 0) return;
        int i0 = (int) (ox[k] / CELL), j0 = (int) (oy[k] / CELL);
        for (int j = j0 - 3; j <= j0 + 3; j++) for (int i = i0 - 3; i <= i0 + 3; i++) if (grid[i + j * GR] == k + 1) grid[i + j * GR] = 0;
        or[k] = 0;
        hear(Sfx.CRASH, ox[k], oy[k], 1.2f);
        blood(ox[k], oy[k], 7, 0xFFB07A44);
        loot(ox[k], oy[k], chance(0.45f) ? gunFor(0.3f) : 8 + ri(3));
    }

    void harm(int j, int who, float dmg) {
        if (dead[j] || dash[j] > 0.05f && who >= 0 || overT >= 0 || who >= 0 && who != j && mates(who, j)) return;
        boolean person = j < n && human[j];
        // The first seconds are friendly, robots are gentler with people.
        if (person && who >= n) dmg *= new float[]{0.42f, 0.62f, 0.85f}[level];
        else if (who >= 0 && j >= n && who < n && human[who]) dmg *= new float[]{1.25f, 1, 0.9f}[level];
        else if (j >= n && who >= n) dmg *= 0.36f;
        else if (!human[0]) dmg *= 0.55f;
        float soak = Math.min(sh[j], dmg);
        sh[j] -= soak;
        hp[j] -= dmg - soak;
        hurt[j] = 0.16f;
        if (who >= 0 && foe[j] < 0) foe[j] = who;
        blood(x[j], y[j], 3, soak > 0 ? 0xFF7FD0FF : 0xFFFF5F6A);
        if (person) {
            snd(Sfx.HIT);
            if (!mute) Sfx.vibrate(20);
        } else if (who >= 0 && who < n && human[who]) snd(Sfx.TICK);
        if (hp[j] > 0) return;
        dead[j] = true;
        killer[j] = who;
        place[j] = --left;
        if (who >= 0 && who != j) kills[who]++;
        blood(x[j], y[j], 14, Look.PAINT[look[j].color]);
        puff(1, x[j], y[j], 0, 0, 90, 0.4f, WHITE);
        hear(Sfx.POP, x[j], y[j], 0.8f);
        if (person) snd(Sfx.LOSE);
        if (gun[j] > 0) loot(x[j] - 24, y[j], gun[j]);
        loot(x[j] + 24, y[j] + 10, 8 + ri(2));
        for (int k = 3; k > 0; k--) {
            feed[k] = feed[k - 1];
            feedCol[k] = feedCol[k - 1];
        }
        feed[0] = who < 0 || who == j ? Tr.f("THE ZONE TOOK #", name(j)) : name(who) + "  \u2694  " + name(j);
        feedCol[0] = who >= 0 && who < n ? COL[who] : 0xFFD8D0FF;
        feedT = 5;
    }

    String name(int i) {
        return i < n ? Tr.t(NAME[i]) : Tr.t(Look.ANIMAL_NAME[look[i].animal]);
    }

    // ---------------------------------------------------------------- robots

    protected void bot(int i, float dt) {
        if (!human[i]) return;
        // a test plays this seat
        brain(i, dt);
        stick(i, mx[i], my[i]);
        button(i, 0, shoot[i]);
    }

    void brain(int i, float dt) {
        if (dead[i]) return;
        think[i] -= dt;
        react[i] -= dt;
        float reach = Guns.RANGE[gun[i]];
        if (think[i] <= 0) {
            think[i] = rr(0.25f, 0.45f);
            int old = foe[i];
            foe[i] = -1;
            float best = Math.min(620, reach + 160);
            for (int j = 0; j < F; j++) if (j != i && !dead[j] && !mates(i, j) && visible(i, j)) {
                float d = dist(x[i], y[i], x[j], y[j]);
                if (d < best && sees(x[i], y[i], x[j], y[j])) {
                    best = d;
                    foe[i] = j;
                }
            }
            if (foe[i] >= 0 && foe[i] != old) react[i] = 0.5f - level * 0.14f;
            // what is worth walking to?
            float value = 0;
            for (int k = 0; k < P; k++) if (pk[k] > 0) {
                float w = pk[k] < 8 ? gun[i] == 0 ? 3 : Guns.RARE[pk[k]] > Guns.RARE[gun[i]] ? 1.4f : 0 : pk[k] == 8 ? (100 - hp[i]) / 30 : pk[k] == 9 ? (100 - sh[i]) / 70 : gun[i] > 0 && ammo[i] < Guns.AMMO[gun[i]] / 2 ? 1 : 0, d = dist(x[i], y[i], px[k], py[k]);
                if (d > 1000 || dist(px[k], py[k], zx, zy) > zr - 60) continue;
                w /= 200 + d;
                if (w > value) {
                    value = w;
                    gx[i] = px[k];
                    gy[i] = py[k];
                }
            }
            if (value < 0.0012f && (dist(x[i], y[i], gx[i], gy[i]) < 90 || chance(0.05f)) || stuck[i] > 0.8f) {
                float g = rr(0, 6.283f), d = rr(0, 0.75f) * Math.max(60, tr > 0 ? tr : zr);
                gx[i] = clamp(tx + cos(g) * d, 80, WS - 80);
                gy[i] = clamp(ty + sin(g) * d, 80, WS - 80);
                stuck[i] = 0;
            }
            // Squads stay together.
            if (stage == 1 && value < 0.004f) {
                int lead = -1;
                for (int j = squad(i) * 4; j < i; j++) if (!dead[j] && lead < 0) lead = j;
                if (lead >= 0 && dist(x[i], y[i], x[lead], y[lead]) > 260) {
                    gx[i] = clamp(x[lead] + cos(i * 1.9f) * 110, 80, WS - 80);
                    gy[i] = clamp(y[lead] + sin(i * 1.9f) * 110, 80, WS - 80);
                }
            }
            if (dist(x[i], y[i], zx, zy) > zr - 110) {
                gx[i] = tx;
                gy[i] = ty;
            }
        }
        way(i);
        float wx = wx0 - x[i], wy = wy0 - y[i], l = Math.max(1, dist(0, 0, wx, wy));
        wx /= l;
        wy /= l;
        shoot[i] = false;
        if (foe[i] >= 0 && !dead[foe[i]]) {
            int j = foe[i];
            float dx = x[j] - x[i], dy = y[j] - y[i], d = Math.max(1, dist(0, 0, dx, dy)), keep = reach * 0.55f, st = sin(t * 0.8f + i * 1.7f) > 0 ? 1 : -1, in = d > keep ? 0.8f : -0.7f;
            if (dist(x[i], y[i], zx, zy) < zr - 60) {
                wx = dx / d * in - dy / d * st * 0.8f;
                wy = dy / d * in + dx / d * st * 0.8f;
            }
            shoot[i] = react[i] <= 0 && d < reach && (t + i * 0.31f) % 1.6f < 1.05f;
            if (hurt[i] > 0.1f && chance(0.05f)) leap(i, -dy * st, dx * st);
        }
        // feel around for a free way
        float g0 = ang(wx, wy);
        for (int k = 0; k < 7; k++) {
            float g = g0 + (k % 2 == 0 ? 1 : -1) * ((k + 1) / 2) * 0.52f;
            if (block(x[i] + cos(g) * 52, y[i] + sin(g) * 52) < 0 && block(x[i] + cos(g) * 30, y[i] + sin(g) * 30) < 0) {
                g0 = g;
                break;
            }
        }
        float k = Math.min(1, dt * 8);
        mx[i] += (cos(g0) - mx[i]) * k;
        my[i] += (sin(g0) - my[i]) * k;
        if (dist(0, 0, vx[i], vy[i]) < 60) stuck[i] += dt;
        else stuck[i] = Math.max(0, stuck[i] - dt);
    }

    protected void update(float dt) {
        clocks(dt);
        feedT -= dt;
        zone(dt);
        for (int i = 0; i < F; i++) {
            if (dead[i]) continue;
            boolean me = i < n && human[i];
            if (me) {
                mx[i] = sx[i];
                my[i] = sy[i];
                shoot[i] = a[i];
            } else brain(i, dt);
            cool[i] -= dt;
            dash[i] -= dt;
            dashCool[i] -= dt;
            flash[i] -= dt;
            hurt[i] -= dt;
            seen[i] -= dt;
            float sp = 218 * (shoot[i] ? 0.78f : 1), k = Math.min(1, dt * (dash[i] > 0 ? 2 : 11));
            vx[i] += (mx[i] * sp - vx[i]) * k;
            vy[i] += (my[i] * sp - vy[i]) * k;
            x[i] += vx[i] * dt;
            y[i] += vy[i] * dt;
            out(i);
            bush[i] = 0;
            for (int q = 0; q < os; q++) if (ok[q] == 2 && Math.abs(ox[q] - x[i]) < or[q] && dist(ox[q], oy[q], x[i], y[i]) < or[q] * 0.9f) bush[i] = 1;
            // aim: at the nearest enemy near the direction of the stick
            float m = dist(0, 0, mx[i], my[i]), want = m > 0.25f ? ang(mx[i], my[i]) : aim[i];
            int goal = -1;
            if (shoot[i]) {
                float best = Guns.RANGE[gun[i]] + 70;
                for (int j = 0; j < F; j++) if (j != i && !dead[j] && !mates(i, j)) {
                    float d = dist(x[i], y[i], x[j], y[j]);
                    if (d > best || !visible(i, j)) continue;
                    d *= 1 + (me ? 0.5f * Math.abs(adiff(ang(x[j] - x[i], y[j] - y[i]), want)) : j == foe[i] ? 0 : 0.5f);
                    if (d > best || !sees(x[i], y[i], x[j], y[j])) continue;
                    best = d;
                    goal = j;
                }
                if (goal >= 0) {
                    float d = dist(x[i], y[i], x[goal], y[goal]) / Guns.SPEED[gun[i]] * (me ? 0.7f : 0.3f);
                    want = ang(x[goal] + vx[goal] * d - x[i], y[goal] + vy[goal] * d - y[i]) + (me ? 0 : sin(t * 3 + i * 2) * (0.2f - level * 0.05f));
                }
            }
            aim[i] = turn(aim[i], want, dt * (goal >= 0 ? 14 : 9));
            if (shoot[i] && cool[i] <= 0 && (goal < 0 && me || goal >= 0 && Math.abs(adiff(aim[i], want)) < 0.4f)) fire(i);
            if (dist(x[i], y[i], zx, zy) > zr) {
                hp[i] -= dt * (2.5f + phase * 2.5f);
                if (me && (int) (t * 2) != (int) ((t - dt) * 2)) snd(Sfx.TICK);
                if (hp[i] <= 0) {
                    hp[i] = 0.01f;
                    sh[i] = 0;
                    harm(i, -1, 5);
                    if (dead[i]) continue;
                }
            }
            for (int q = 0; q < P; q++) if (pk[q] > 0 && Math.abs(px[q] - x[i]) < 40 && dist(px[q], py[q], x[i], y[i]) < 40) take(i, q);
            for (int q = 0; q < os; q++) if (ok[q] == 3 && or[q] > 0 && dash[i] > 0 && dist(ox[q], oy[q], x[i], y[i]) < or[q] + 34) smash(q);
        }
        for (int i = 0; i < F; i++) for (int j = 0; j < i; j++) if (!dead[i] && !dead[j] && Math.abs(x[i] - x[j]) < 44) {
            float d = dist(x[i], y[i], x[j], y[j]);
            if (d > 44 || d < 0.1f) continue;
            float o = (44 - d) / 2 / d, dx = (x[i] - x[j]) * o, dy = (y[i] - y[j]) * o;
            x[i] += dx;
            y[i] += dy;
            x[j] -= dx;
            y[j] -= dy;
        }
        for (int k = 0; k < B; k++) if (bl[k] > 0) {
            bl[k] -= dt;
            int steps = Guns.SPEED[bk[k]] > 1200 ? 3 : 1;
            for (int s = 0; s < steps && bl[k] > 0; s++) {
                bx[k] += bvx[k] * dt / steps;
                by[k] += bvy[k] * dt / steps;
                int q = block(bx[k], by[k]);
                boolean stop = q >= 0;
                if (q >= 0 && q < 1000 && ok[q] == 3) smash(q);
                for (int j = 0; j < F && !stop; j++) if (j != bo[k] && !dead[j] && !mates(bo[k], j) && Math.abs(bx[k] - x[j]) < 27 && dist(bx[k], by[k], x[j], y[j] - 4) < (bk[k] == Guns.FLAMER ? 36 : 27)) {
                    if (bk[k] != Guns.ROCKET) harm(j, bo[k], Guns.DMG[bk[k]] * (bk[k] == Guns.FLAMER ? 0.8f : 1));
                    stop = true;
                }
                if (stop) {
                    if (bk[k] == Guns.ROCKET) boom(bx[k], by[k], bo[k], 80, 130);
                    else puff(0, bx[k], by[k], 0, 0, 6, 0.15f, WHITE);
                    bl[k] = 0;
                }
            }
        }
        for (int k = 0; k < X; k++) if (et[k] > 0) {
            et[k] -= dt;
            ex[k] += evx[k] * dt;
            ey[k] += evy[k] * dt;
        }
        for (int i = 0; i < n; i++) score[i] = dead[i] ? F - 1 - place[i] + kills[i] * 0.01f : F + kills[i];
        boolean last = stage == 1 ? squadsLeft() <= 1 : left <= 1;
        boolean people = false;
        for (int i = 0; i < n; i++) people |= !dead[i] && (human[i] || !human[0]);
        // A squad fights on while one of the four stands.
        if (stage == 1) for (int j = 0; j < 4; j++) people |= !dead[j];
        if (over < 0 && (last || !people)) {
            over = 0;
            if (last && people) {
                snd(Sfx.APPLAUSE);
                for (int i = 0; i < n; i++) if (stage == 1 || !dead[i]) deed(i, Progress.ROYALES, 1);
                if (stage == 1) for (int i = 0; i < n; i++) if (dead[i]) {
                    // everybody in the squad has won
                    place[i] = 0;
                    won = true;
                    score[i] = F;
                }
            }
        }
        if (over >= 0) {
            over += dt;
            if (over > 2.6f) finish();
        }
    }

    void take(int i, int q) {
        int k = pk[q];
        boolean me = i < n && human[i];
        if (k < 8) {
            // Better guns are swapped at once; the same or a worse one only gives ammunition.
            if (gun[i] == k) {
                if (ammo[i] >= Guns.AMMO[k] * 2) return;
                ammo[i] += Guns.AMMO[k];
            } else if (gun[i] == 0 || Guns.RARE[k] > Guns.RARE[gun[i]] || Guns.RARE[k] == Guns.RARE[gun[i]] && ammo[i] < Guns.AMMO[gun[i]] / 3) {
                gun[i] = k;
                ammo[i] = Guns.AMMO[k];
            } else return;
            if (me) snd(Sfx.RELOAD);
        } else if (k == 8) {
            if (hp[i] >= 99) return;
            hp[i] = Math.min(100, hp[i] + 45);
            if (me) snd(Sfx.HEAL);
        } else if (k == 9) {
            if (sh[i] >= 99) return;
            sh[i] = Math.min(100, sh[i] + 50);
            if (me) snd(Sfx.BUBBLE);
        } else {
            if (gun[i] == 0 || ammo[i] >= Guns.AMMO[gun[i]] * 2) return;
            ammo[i] += Guns.AMMO[gun[i]];
            if (me) snd(Sfx.RELOAD);
        }
        pk[q] = 0;
        for (int e = 0; e < 5; e++) puff(0, px[q], py[q], rr(-120, 120), rr(-120, 120), 5, 0.3f, GOLD);
    }

    void zone(float dt) {
        phaseT -= dt;
        if (!closing) {
            if (phaseT <= 0 && phase < SIZE.length) {
                closing = true;
                fromR = zr;
                fromX = zx;
                fromY = zy;
                phaseT = phase == 0 ? 20 : 15;
                snd(Sfx.HURRY);
            }
        } else {
            float k = clamp(1 - phaseT / (phase == 0 ? 20 : 15), 0, 1);
            zr = fromR + (tr - fromR) * k;
            zx = fromX + (tx - fromX) * k;
            zy = fromY + (ty - fromY) * k;
            if (phaseT <= 0) {
                closing = false;
                phase++;
                phaseT = 13 - phase * 1.5f;
                next();
            }
        }
        if (tr == 0 && phase == 0) next();
        drop -= dt;
        if (drop < 0) {
            drop = rr(22, 32);
            float g = rr(0, 6.28f), d = rr(0, 0.7f) * tr, x0 = clamp(tx + cos(g) * d, 90, WS - 90), y0 = clamp(ty + sin(g) * d, 90, WS - 90);
            if (loot(x0, y0, 4 + ri(4))) {
                loot(x0 + 50, y0, 9);
                puff(1, x0, y0, 0, 0, 240, 1.2f, GOLD);
                airX = x0;
                airY = y0;
                airT = 9;
                snd(Sfx.BELL);
            }
        }
        airT -= dt;
    }

    float airX, airY, airT;

    void next() {
        if (phase >= SIZE.length) return;
        tr = SIZE[phase];
        float room = Math.max(0, Math.min(zr, 1500) - tr) * 0.8f, g = rr(0, 6.28f), d = rr(0, 1) * room;
        tx = clamp(zx + cos(g) * d, 300, WS - 300);
        ty = clamp(zy + sin(g) * d, 300, WS - 300);
    }

    // ---------------------------------------------------------------- picture

    private static Bitmap island;
    private static final Bitmap[] PROP = new Bitmap[8];
    private static final int IS = 1024;
    private final float[] eyeX = new float[4], eyeY = new float[4], zoom = new float[4];
    private final float[] seg = new float[400];

    private void paintIsland() {
        int size = fine ? IS * 2 : IS;
        if (island == null || island.getWidth() != size) island = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565);
        Canvas c = new Canvas(island);
        float keep = res, s = size / WS;
        res = s;
        c.scale(s, s);
        java.util.Random r = new java.util.Random(8);
        rect(c, 0, 0, WS, WS, 0xFF6FBF5C);
        // four landscapes that run into each other
        int[] land = {0xFF6FBF5C, 0xFFE8CB84, 0xFFE4EEF6, 0xFFC98A4A};
        for (int k = 0; k < 260; k++) {
            float x0 = r.nextFloat() * WS, y0 = r.nextFloat() * WS;
            int q = (x0 > WS / 2 ? 1 : 0) + (y0 > WS / 2 ? 2 : 0);
            glow(c, x0, y0, 360, alpha(land[q], 0.9f));
        }
        for (int k = 0; k < 900; k++) glow(c, r.nextFloat() * WS, r.nextFloat() * WS, 20 + r.nextFloat() * 60, k % 2 == 0 ? 0x22FFFFFF : 0x22102018);
        // each land has a ground of its own
        float m = WS / 2;
        Scene.skin(c, Scene.GRASS, 0, 0, m, m, 0, 2);
        Scene.skin(c, Scene.SAND, m, 0, WS, m, 0, 2);
        Scene.skin(c, Scene.SNOWY, 0, m, m, WS, 0, 2.4f);
        Scene.skin(c, Scene.DIRT, m, m, WS, WS, 0, 2);
        Scene.grass(c, 0, 20, m, m, 500, 0xFF6FBF5C, r);
        // roads
        for (int e = 0; e < 2; e++) {
            int col = e == 0 ? 0xFFB59A72 : 0xFFCFB68C;
            line(c, 0, WS / 2, WS, WS / 2, e == 0 ? 116 : 96, col);
            line(c, WS / 2, 0, WS / 2, WS, e == 0 ? 116 : 96, col);
            ring(c, WS / 2, WS / 2, 210, e == 0 ? 90 : 72, col);
        }
        for (int k = 0; k < 900; k++) {
            // wheel marks and gravel on the roads
            float a = r.nextFloat() * WS, o = m + r.nextFloat() * 90 - 45;
            circ(c, k % 2 == 0 ? a : o, k % 2 == 0 ? o : a, 1.5f + r.nextFloat() * 3, k % 3 == 0 ? 0x55FFF0CC : 0x44604020);
        }
        for (int e = -1; e <= 1; e += 2) {
            line(c, 0, m + e * 20, WS, m + e * 20, 9, 0x22503010);
            line(c, m + e * 20, 0, m + e * 20, WS, 9, 0x22503010);
        }
        for (int k = 0; k < roofs; k++) {
            float[] q = roof[k];
            rect(c, q[0] - 26, q[1] - 26, q[2] + 26, q[3] + 26, 0x33201810);
            rect(c, q[0], q[1], q[2], q[3], 0xFFB98A5A);
            for (float y0 = q[1]; y0 < q[3]; y0 += 26) line(c, q[0], y0, q[2], y0, 4, 0xFF9A6E44);
        }
        rect(c, 0, 0, WS, 26, 0xFF2F7FB8);
        rect(c, 0, WS - 26, WS, WS, 0xFF2F7FB8);
        rect(c, 0, 0, 26, WS, 0xFF2F7FB8);
        rect(c, WS - 26, 0, WS, WS, 0xFF2F7FB8);
        res = keep;
    }

    private static final android.graphics.Paint THIN = new android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG);
    private static final android.graphics.RectF BOX4 = new android.graphics.RectF();

    private void prop(Canvas c, int k, float x0, float y0, float r, boolean thin) {
        // one picture per landscape for trees and bushes
        int land = (x0 > WS / 2 ? 1 : 0) + (y0 > WS / 2 ? 2 : 0), id = k == 0 ? land : k == 1 ? 4 : k == 2 ? 5 : 6;
        if (PROP[id] == null) {
            PROP[id] = Bitmap.createBitmap(200, 240, Bitmap.Config.ARGB_8888);
            Canvas m = new Canvas(PROP[id]);
            m.translate(100, 190);
            float keep = res;
            res = 1;
            if (id == 0) Scene.tree(m, 0, 10, 1.25f, 0xFF3F9A4A);
            else if (id == 1) Scene.palm(m, 0, 10, 1.1f);
            else if (id == 2) Scene.pine(m, 0, 10, 1.4f, 0xFF3A8F6A, true);
            else if (id == 3) Scene.tree(m, 0, 10, 1.25f, 0xFFD8702E);
            else if (id == 4) Scene.rock(m, 0, 10, 1.4f, 0xFF98A0B8);
            else if (id == 5) Scene.bush(m, 0, -6, 1.9f, 0xFF45A450);
            else Scene.crate(m, 0, -18, 34);
            res = keep;
        }
        float s = k == 1 ? r / 38 : k == 2 ? r / 62 : 1, dy = k == 2 ? 40 * s : 0;
        if (thin) {
            THIN.setAlpha(120);
            BOX4.set(x0 - 100 * s, y0 - 190 * s + dy, x0 + 100 * s, y0 + 50 * s + dy);
            c.drawBitmap(PROP[id], null, BOX4, THIN);
        } else image(c, PROP[id], x0 - 100 * s, y0 - 190 * s + dy, x0 + 100 * s, y0 + 50 * s + dy);
    }

    @Override
    protected void view(Canvas c, int v, float w, float h) {
        int me = seat[v], i = me;
        // the fallen follow the one who beat them
        for (int k = 0; k < F && dead[i]; k++) i = killer[i] >= 0 && killer[i] != i ? killer[i] : anybody();
        if (Float.isNaN(eyeX[v])) {
            eyeX[v] = x[i];
            eyeY[v] = y[i];
        }
        float want = h > 500 && w > 1000 ? 1.02f : 0.7f, hx, hy;
        zoom[v] = want;
        eyeX[v] += (x[i] + cos(aim[i]) * 70 - eyeX[v]) * 0.09f;
        eyeY[v] += (y[i] + sin(aim[i]) * 50 - eyeY[v]) * 0.09f;
        hx = w / 2 / want;
        hy = h / 2 / want;
        float cx0 = clamp(eyeX[v], hx - 60, WS - hx + 60), cy0 = clamp(eyeY[v], hy - 60, WS - hy + 60);
        rect(c, 0, 0, w, h, 0xFF2F7FB8);
        c.save();
        c.translate(w / 2, h / 2);
        c.scale(want, want);
        c.translate(-cx0, -cy0);
        image(c, island, 0, 0, WS, WS);
        float l = cx0 - hx - 110, r = cx0 + hx + 110, t0 = cy0 - hy - 90, b0 = cy0 + hy + 190;
        for (int k = 0; k < P; k++) if (pk[k] > 0 && px[k] > l && px[k] < r && py[k] > t0 && py[k] < b0) item(c, k);
        int inside = indoors(x[i], y[i]);
        for (int k = 0; k < walls; k++) {
            float[] q = wall[k];
            if (q[2] < l || q[0] > r || q[3] < t0 || q[1] > b0) continue;
            rect(c, q[0] - 3, q[1] - 19, q[2] + 3, q[3] + 3, INK);
            rect(c, q[0], q[1] - 16, q[2], q[3] - 16, 0xFFF0E4D0);
            rect(c, q[0], q[3] - 16, q[2], q[3], 0xFFB9A88E);
        }
        float step = 52;
        for (float y0 = t0; y0 < b0; y0 += step) {
            for (int j = 0; j < F; j++) if (!dead[j] && y[j] >= y0 && y[j] < y0 + step && x[j] > l && x[j] < r) {
                boolean hidden = j != i && !visible(i, j), roofed = indoors(x[j], y[j]) != inside && indoors(x[j], y[j]) >= 0;
                if (!hidden && !roofed) body(c, j, j == i);
            }
            for (int k = 0; k < os; k++) if (or[k] > 0 && oy[k] >= y0 && oy[k] < y0 + step && ox[k] > l && ox[k] < r) {
                boolean over0 = ok[k] == 2 && dist(ox[k], oy[k], x[i], y[i]) < or[k] + 14 || ok[k] == 0 && Math.abs(ox[k] - x[i]) < 60 && y[i] < oy[k] && y[i] > oy[k] - 130;
                prop(c, ok[k], ox[k], oy[k], or[k], over0);
            }
        }
        for (int k = 0; k < roofs; k++) if (k != inside) {
            float[] q = roof[k];
            if (q[2] < l || q[0] > r || q[3] < t0 || q[1] > b0) continue;
            int col = ROOF[(int) q[4]];
            float top = q[1] - 34, mid = (q[1] + q[3]) / 2 - 34;
            rect(c, q[0] - 14, top - 14, q[2] + 14, q[3] - 14, INK);
            gbox(c, q[0] - 10, top - 10, q[2] + 10, mid, 0, light(col, 0.2f), col);
            gbox(c, q[0] - 10, mid, q[2] + 10, q[3] - 18, 0, shade(col, 0.12f), shade(col, 0.3f));
            int m = 0;
            for (float x0 = q[0] + 20; x0 < q[2]; x0 += 34) {
                seg[m++] = x0;
                seg[m++] = top - 8;
                seg[m++] = x0;
                seg[m++] = q[3] - 20;
            }
            lines(c, seg, 0, m, 3, 0x33201020);
            line(c, q[0] - 10, mid, q[2] + 10, mid, 7, light(col, 0.4f));
        }
        for (int k = 0; k < B; k++) if (bl[k] > 0 && bx[k] > l && bx[k] < r && by[k] > t0 && by[k] < b0) shot(c, k);
        for (int k = 0; k < X; k++) if (et[k] > 0 && ex[k] > l && ex[k] < r && ey[k] > t0 && ey[k] < b0) {
            float q = et[k] / el[k];
            if (ek[k] == 0) circ(c, ex[k], ey[k], er[k] * (0.4f + 0.6f * q), alpha(ec[k], q));
            else ring(c, ex[k], ey[k], er[k] * (1 - q * 0.8f), 7 * q + 1, alpha(ec[k], q));
        }
        ringOfDoom(c, l, r, t0, b0);
        c.restore();
        if (!dead[me] && dist(x[me], y[me], zx, zy) > zr) rect(c, 0, 0, w, h, alpha(0xFFB02AE0, 0.14f + 0.08f * sin(t * 8)));
        if (hurt[me] > 0) rect(c, 0, 0, w, h, alpha(0xFFFF2A3A, hurt[me] * 1.4f));
    }

    int anybody() {
        for (int i = 0; i < F; i++) if (!dead[i]) return i;
        return 0;
    }

    /** Colours everything outside the ring, row by row. */
    private void ringOfDoom(Canvas c, float l, float r, float t0, float b0) {
        float far = 0;
        for (int k = 0; k < 4; k++) far = Math.max(far, dist(k % 2 == 0 ? l : r, k < 2 ? t0 : b0, zx, zy));
        if (far < zr) return;
        int m = 0;
        float s = 24;
        for (float y0 = (float) Math.floor(t0 / s) * s; y0 < b0 && m < 392; y0 += s) {
            float dy = y0 + s / 2 - zy, half = zr * zr - dy * dy;
            if (half <= 0) {
                m = span(m, l, r, y0 + s / 2);
                continue;
            }
            half = (float) Math.sqrt(half);
            if (zx - half > l) m = span(m, l, Math.min(r, zx - half), y0 + s / 2);
            if (zx + half < r) m = span(m, Math.max(l, zx + half), r, y0 + s / 2);
        }
        if (m > 0) lines(c, seg, 0, m, s, 0x558A2AE0);
        m = 0;
        float da = Math.min(0.3f, 46 / Math.max(60, zr));
        for (float g = 0; g < 6.283f; g += da) {
            float x0 = zx + cos(g) * zr, y0 = zy + sin(g) * zr;
            if (x0 < l || x0 > r || y0 < t0 || y0 > b0 || m > 390) continue;
            seg[m++] = x0;
            seg[m++] = y0;
            seg[m++] = zx + cos(g + da) * zr;
            seg[m++] = zy + sin(g + da) * zr;
        }
        if (m > 0) {
            lines(c, seg, 0, m, 13, 0x88FF7BF0);
            lines(c, seg, 0, m, 5, WHITE);
        }
    }

    private int span(int m, float a0, float b0, float y0) {
        if (b0 <= a0) return m;
        seg[m] = a0;
        seg[m + 1] = y0;
        seg[m + 2] = b0;
        seg[m + 3] = y0;
        return m + 4;
    }

    private void item(Canvas c, int k) {
        if (pk[k] < 8) {
            Guns.drop(c, pk[k], px[k], py[k], 28);
            return;
        }
        float x0 = px[k], y0 = py[k] + sin(t * 4 + k) * 3;
        shadow(c, x0, py[k] + 19, 19);
        if (pk[k] == 8) {
            obox(c, x0 - 19, y0 - 16, x0 + 19, y0 + 14, 5, WHITE);
            line(c, x0 - 8, y0 - 1, x0 + 8, y0 - 1, 6, 0xFFE8344F);
            line(c, x0, y0 - 9, x0, y0 + 7, 6, 0xFFE8344F);
        } else if (pk[k] == 9) {
            obox(c, x0 - 11, y0 - 12, x0 + 11, y0 + 17, 7, 0xFF3FA0FF);
            obox(c, x0 - 6, y0 - 20, x0 + 6, y0 - 11, 2, 0xFFD8E4F4);
            box(c, x0 - 7, y0 - 7, x0 - 3, y0 + 10, 2, 0x99FFFFFF);
        } else {
            obox(c, x0 - 19, y0 - 12, x0 + 19, y0 + 14, 4, 0xFF7A8A4A);
            for (int q = -1; q <= 1; q++) box(c, x0 + q * 9 - 3, y0 - 7, x0 + q * 9 + 3, y0 + 9, 3, GOLD);
        }
    }

    private void body(Canvas c, int j, boolean me) {
        boolean ghost = bush[j] > 0 && me;
        float run = dist(0, 0, vx[j], vy[j]) > 60 ? Math.abs(sin(t * 15 + j)) * 6 : 0, gx0 = x[j] + cos(aim[j]) * (24 - (flash[j] > 0 ? 6 : 0)), gy0 = y[j] + 6 + sin(aim[j]) * 17 - run;
        shadow(c, x[j], y[j] + 26, 27);
        if (dash[j] > 0) for (int q = 1; q < 4; q++) circ(c, x[j] - vx[j] * 0.022f * q, y[j] - vy[j] * 0.022f * q, 24 - q * 5, alpha(Look.PAINT[look[j].color], 0.3f));
        boolean behind = sin(aim[j]) < -0.25f;
        if (behind) Guns.draw(c, gun[j], gx0, gy0, aim[j], 21);
        Look.draw(c, look[j], x[j], y[j] - run, 26, cos(aim[j]), sin(aim[j]), hurt[j] > 0 ? SCARED : shoot[j] ? ANGRY : CALM);
        if (!behind) Guns.draw(c, gun[j], gx0, gy0, aim[j], 21);
        if (flash[j] > 0) star(c, x[j] + cos(aim[j]) * 50, y[j] + 4 + sin(aim[j]) * 44, 17, t * 20, 0xFFFFF0A0);
        if (sh[j] > 0) ring(c, x[j], y[j] - 2, 34, 3, alpha(0xFF7FD0FF, 0.35f + sh[j] / 160));
        float w = 25;
        box(c, x[j] - w - 2, y[j] - 58, x[j] + w + 2, y[j] - 49, 3, 0xAA140A20);
        box(c, x[j] - w, y[j] - 56, x[j] - w + w * 2 * clamp(hp[j] / 100, 0.03f, 1), y[j] - 51, 2, me ? 0xFF7CF29A : j < n ? COL[j] : 0xFFFF6B6B);
        if (stage == 1) poly(c, FLAG[squad(j)], x[j] - 9, y[j] - 84, x[j] + 9, y[j] - 84, x[j], y[j] - 72);
        else if (j < n && !me) otext(c, NAME[j], x[j], y[j] - 72, 17, COL[j]);
        if (ghost) text(c, "HIDDEN", x[j], y[j] + 44, 15, WHITE);
    }

    private void shot(Canvas c, int k) {
        int g = bk[k];
        float l = Guns.SPEED[g], len = g == Guns.LASER ? 100 : g == Guns.RIFLE ? 60 : 24, dx = bvx[k] / l, dy = bvy[k] / l;
        if (g == Guns.FLAMER) {
            float q = 1 - bl[k] * l / Guns.RANGE[g];
            circ(c, bx[k], by[k], 9 + q * 18, alpha(q < 0.4f ? 0xFFFFF0A0 : q < 0.7f ? 0xFFFFA22E : 0xFFFF4A1E, 0.75f - q * 0.5f));
            return;
        }
        int col = g == Guns.PISTOL ? 0xFFFFE27A : Guns.TINT[g];
        line(c, bx[k] - dx * len, by[k] - dy * len, bx[k], by[k], g == Guns.ROCKET ? 13 : 7, alpha(shade(col, 0.2f), 0.7f));
        line(c, bx[k] - dx * len * 0.6f, by[k] - dy * len * 0.6f, bx[k], by[k], g == Guns.ROCKET ? 7 : 3.4f, WHITE);
        if (g == Guns.ROCKET) glow(c, bx[k] - dx * 20, by[k] - dy * 20, 40, 0xCCFF9A2E);
    }

    @Override
    protected void hud(Canvas c, int v, float w, float h) {
        int i = seat[v];
        float g = grip(v), x0 = 14 * g, y0 = 24 * g;
        if (!dead[i]) {
            box(c, x0 - 4, y0 - 17 * g, x0 + 214 * g, y0 + 44 * g, 10 * g, 0x77100A1C);
            gbox(c, x0 + 2, y0 - 9 * g, x0 + 2 + 204 * g * clamp(hp[i] / 100, 0.02f, 1), y0 + 6 * g, 5 * g, 0xFF9CF0A8, 0xFF3FBF62);
            if (sh[i] > 0) box(c, x0 + 2, y0 + 8 * g, x0 + 2 + 204 * g * sh[i] / 100, y0 + 14 * g, 2 * g, 0xFF5FB4FF);
            text(c, String.valueOf(Math.max(1, Math.round(hp[i]))), x0 + 103 * g, y0 - 1.5f * g, 15 * g, WHITE);
            Guns.draw(c, gun[i], x0 + 26 * g, y0 + 30 * g, 0, 18 * g);
            String s = Tr.t(Guns.NAME[gun[i]]) + (gun[i] == 0 ? "" : "  " + ammo[i]);
            text(c, s, x0 + 128 * g, y0 + 30 * g, fit(s, 15 * g, 146 * g), Guns.TINT[gun[i]]);
        }
        // little map with the ring
        float ms = (h > 500 ? 128 : 104) * g, mx0 = w - ms - 12 * g, my0 = 10 * g, k = ms / WS;
        box(c, mx0 - 4, my0 - 4, mx0 + ms + 4, my0 + ms + 4, 6, 0xCC140A24);
        image(c, island, mx0, my0, mx0 + ms, my0 + ms);
        c.save();
        c.clipRect(mx0, my0, mx0 + ms, my0 + ms);
        ring(c, mx0 + zx * k, my0 + zy * k, zr * k, 3, 0xFFFF5FE0);
        if (tr > 0) ring(c, mx0 + tx * k, my0 + ty * k, tr * k, 2, WHITE);
        if (airT > 0) star(c, mx0 + airX * k, my0 + airY * k, 9 * g, t * 3, GOLD);
        c.restore();
        for (int j = 0; j < F; j++) if (!dead[j] && (j == i || mates(i, j))) {
            circ(c, mx0 + x[j] * k, my0 + y[j] * k, 5.5f * g, INK);
            circ(c, mx0 + x[j] * k, my0 + y[j] * k, 4 * g, j < n ? COL[j] : FLAG[0]);
        }
        text(c, stage == 1 ? Tr.f("SQUADS: #", squadsLeft()) : Tr.f("ALIVE: #", left), mx0 + ms / 2, my0 + ms + 18 * g, 17 * g, WHITE);
        text(c, "\u2694 " + kills[i], mx0 + ms / 2, my0 + ms + 38 * g, 17 * g, GOLD);
        String zs = phase >= SIZE.length ? "" : closing ? Tr.t("THE ZONE IS CLOSING!") : Tr.f("ZONE CLOSES IN #", (int) Math.ceil(phaseT));
        text(c, zs, w / 2, (h > 500 ? 62 : 16) * (h > 500 ? 1 : g), 16 * Math.max(g, 0.8f), closing ? 0xFFFF8AE8 : 0xFFE8DEFF);
        if (feedT > 0) for (int q = 0; q < (h > 500 ? 3 : 2); q++) if (feed[q] != null) text(c, feed[q], w / 2, (h > 500 ? 86 : 34) + q * 18 * g, 14 * g, alpha(feedCol[q], Math.min(1, feedT) * (1 - q * 0.25f)));
        if (won || !dead[i] && stage == 1 && squadsLeft() <= 1) otext(c, "VICTORY ROYALE!", w / 2, h * 0.34f, fit("VICTORY ROYALE!", 74 * g, w - 60), GOLD);
        else if (dead[i]) {
            otext(c, Tr.f("PLACE #", place[i] + 1), w / 2, h * 0.36f, 46 * g, WHITE);
            text(c, killer[i] < 0 ? Tr.t("THE ZONE GOT YOU") : Tr.f("BEATEN BY #", name(killer[i])), w / 2, h * 0.36f + 40 * g, 20 * g, 0xFFFFB0B0);
        } else if (left <= 1) otext(c, "VICTORY ROYALE!", w / 2, h * 0.34f, fit("VICTORY ROYALE!", 74 * g, w - 60), GOLD);
    }

    @Override
    public int result() {
        // Places turned round: 16 is a win.
        int b0 = 0;
        for (int i = 0; i < n; i++) if (human[i] || !human[0]) b0 = Math.max(b0, dead[i] && !won ? F - 1 - place[i] + (place[i] == 0 ? 1 : 0) : F);
        return b0;
    }

    @Override
    public String summary() {
        int b0 = 0;
        for (int i = 1; i < n; i++) if (score[i] > score[b0]) b0 = i;
        if (won || stage == 1 && squadsLeft() <= 1 && !dead[b0]) return Tr.t("YOUR SQUAD WINS THE ISLAND");
        return !dead[b0] && left <= 1 ? Tr.f("# WINS THE ISLAND", name(b0)) : Tr.f("BEST PLACE: #", dead[b0] ? place[b0] + 1 : 1);
    }

    @Override
    public String scoreText(int i) {
        return Tr.f("PLACE #", dead[i] && !won ? place[i] + 1 : 1);
    }

    @Override
    public int poster() {
        return 30;
    }

    @Override
    public boolean posing() {
        int m = 0;
        for (int j = 1; j < F; j++) if (!dead[j] && Math.abs(x[j] - x[0]) < 480 && Math.abs(y[j] - y[0]) < 250 && visible(0, j) && indoors(x[j], y[j]) < 0) m++;
        return m > 2 && !dead[0] && shoot[0] && indoors(x[0], y[0]) < 0;
    }
}
