package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Run through the hedges and drop cabbages with a fuse. Lift your thumb to leave one, then hide. */
public class BoomGarden extends MiniGame {
    int co = 13, ro = 7;
    float q, gx, gy;
    /** 0 free, 1 stone, 2 crate. */
    int[] cell;
    /** Presents under broken crates: 0 none, 1 longer blast, 2 one more bomb, 3 shoes. */
    int[] gift;
    /** Fuse, owner and reach of the bomb on each cell, and the fire that is left there. */
    float[] fuse, fire;
    int[] own, reach;
    final float[] x = new float[4], y = new float[4], safe = new float[4], speed = {190, 190, 190, 190}, lag = new float[4];
    final int[] power = {2, 2, 2, 2}, bombs = {1, 1, 1, 1}, down0 = new int[4], goal = {-1, -1, -1, -1};
    final float[] danger0 = new float[1];
    int[] from, line0, deep;
    float shrink = 32;
    int ringAt;

    protected void init() {
        theme = Scene.MEADOW;
        ground = Scene.GRASS;
        hearts(2);
        limit = 72;
        q = Math.min((aw - 20) / co, (ah - 24) / ro);
        while (co > 9 && q < 74) {
            co -= 2;
            q = Math.min((aw - 20) / co, (ah - 24) / ro);
        }
        gx = cx - co * q / 2;
        gy = cy - ro * q / 2 - 2;
        int m = co * ro;
        cell = new int[m];
        gift = new int[m];
        fuse = new float[m];
        fire = new float[m];
        own = new int[m];
        reach = new int[m];
        from = new int[m];
        line0 = new int[m];
        deep = new int[m];
        for (int k = 0; k < m; k++) {
            int a = k % co, b = k / co;
            boolean corner0 = (a < 2 || a > co - 3) && (b < 2 || b > ro - 3) && !(a % 2 == 1 && b % 2 == 1);
            cell[k] = a % 2 == 1 && b % 2 == 1 ? 1 : !corner0 && chance(0.56f) ? 2 : 0;
            if (cell[k] == 2) gift[k] = chance(0.42f) ? 1 + ri(3) : 0;
        }
        for (int i = 0; i < n; i++) {
            int k = (i == 0 || i == 3 ? 0 : co - 1) + (i == 0 || i == 2 ? ro - 1 : 0) * co;
            x[i] = px0(k);
            y[i] = py0(k);
        }
    }

    float px0(int k) { return gx + (k % co + 0.5f) * q; }

    float py0(int k) { return gy + (k / co + 0.5f) * q; }

    int at(float px1, float py1) {
        int a = (int) clamp((px1 - gx) / q, 0, co - 1), b = (int) clamp((py1 - gy) / q, 0, ro - 1);
        return a + b * co;
    }

    boolean solid(int a, int b, int me) {
        if (a < 0 || b < 0 || a >= co || b >= ro) return true;
        int k = a + b * co;
        return cell[k] > 0 || fuse[k] > 0 && k != me;
    }

    protected void release(int i) {
        int k = at(x[i], y[i]);
        if (down0[i] >= bombs[i] || fuse[k] > 0) return;
        fuse[k] = 2.5f;
        own[k] = i;
        reach[k] = power[i];
        down0[i]++;
        snd(Sfx.LAND);
    }

    int step(int k, int d) {
        int a = k % co + (d == 0 ? 1 : d == 2 ? -1 : 0), b = k / co + (d == 1 ? 1 : d == 3 ? -1 : 0);
        return a < 0 || b < 0 || a >= co || b >= ro ? -1 : a + b * co;
    }

    /** Is cell k in the blast of any bomb, or of an imagined one at `extra`? */
    boolean hot(int k, int extra, int power0) {
        if (fire[k] > 0) return true;
        for (int b = 0; b < cell.length; b++) {
            int r = b == extra ? power0 : fuse[b] > 0 ? reach[b] : 0;
            if (r == 0) continue;
            if (b == k) return true;
            if (b % co != k % co && b / co != k / co) continue;
            int d = b / co == k / co ? k > b ? 0 : 2 : k > b ? 1 : 3, z = b;
            for (int s = 0; s < r; s++) {
                z = step(z, d);
                if (z < 0 || cell[z] == 1) break;
                if (z == k) return true;
                if (cell[z] == 2) break;
            }
        }
        return false;
    }

    /** Seconds until the first bomb whose blast reaches cell k. */
    float soon(int k) {
        float s = 99;
        for (int b = 0; b < cell.length; b++) {
            if (fuse[b] <= 0 || fuse[b] >= s || b % co != k % co && b / co != k / co) continue;
            if (Math.abs(b % co - k % co) + Math.abs(b / co - k / co) > reach[b]) continue;
            int d = b / co == k / co ? k > b ? 0 : 2 : k > b ? 1 : 3, z = b;
            while (z != k && z >= 0 && cell[z] == 0) z = step(z, d);
            if (z == k) s = fuse[b];
        }
        return s;
    }

    /** Shortest way from cell a to a cell that suits the wish: 0 safe, 1 next to a crate or rival, 2 gift. Returns the first step, or -1. */
    int walk(int i, int a, int wish, int extra) {
        java.util.Arrays.fill(from, -1);
        int head = 0, end = 0;
        line0[end++] = a;
        from[a] = a;
        deep[a] = 0;
        while (head < end) {
            int k = line0[head++];
            boolean ok = wish == 0 ? !hot(k, extra, power[i]) : !hot(k, -1, 0) && (wish == 2 ? cell[k] == 0 && gift[k] < 0 : worth(i, k));
            if (ok) {
                goal[i] = k;
                while (from[k] != a) k = from[k];
                return k;
            }
            // Always the same order, or a robot would dither between two equally good corners.
            for (int d = 0; d < 4; d++) {
                int z = step(k, (d + i) % 4);
                if (z < 0 || from[z] >= 0 || cell[z] > 0 || fuse[z] > 0 && z != a || fire[z] > 0) continue;
                if (Math.abs(soon(z) - (deep[k] + 1) * q / speed[i]) < 0.45f) continue;
                from[z] = k;
                deep[z] = deep[k] + 1;
                line0[end++] = z;
            }
        }
        return -1;
    }

    boolean worth(int i, int k) {
        for (int d = 0; d < 4; d++) {
            int z = step(k, d);
            if (z >= 0 && cell[z] == 2) return true;
        }
        for (int j = 0; j < n; j++) if (j != i && !out[j]) {
            int z = at(x[j], y[j]);
            if ((z % co == k % co || z / co == k / co) && Math.abs(z % co - k % co) + Math.abs(z / co - k / co) < power[i]) return true;
        }
        return false;
    }

    protected void bot(int i, float dt) {
        if (!held[i]) btn(i, true);
        int me = at(x[i], y[i]);
        float ox = x[i] - px0(me), oy = y[i] - py0(me);
        lag[i] -= dt;
        boolean hot = hot(me, -1, 0);
        int go = -1;
        if (hot) go = lag[i] > 0 && lag[i] < 0.3f ? -1 : walk(i, me, 0, -1);
        else {
            if (lag[i] > 0) {
                stick(i, clamp(-ox / 12, -1, 1), clamp(-oy / 12, -1, 1));
                return;
            }
            go = walk(i, me, 2, -1);
            if (go < 0 || go == me) {
                go = walk(i, me, 1, -1);
                if (go == me) {
                    // Only light the fuse when there is a way out.
                    int out0 = walk(i, me, 0, me);
                    if (down0[i] < bombs[i] && out0 >= 0 && out0 != me && deep[goal[i]] * q / speed[i] < 1.9f && chance(0.3f + sk[i] * 0.5f)) {
                        btn(i, false);
                        btn(i, true);
                        lag[i] = 0;
                    } else lag[i] = rr(0.2f, 0.9f - sk[i] * 0.5f);
                    return;
                }
            }
            if (go < 0) go = me;
            if (chance((1 - sk[i]) * 0.01f)) lag[i] = 0.5f;
        }
        if (go < 0) go = me;
        // Do not walk into a blast that is about to go off.
        if (!hot && go != me && hot(go, -1, 0)) go = me;
        float dx = px0(go) - x[i], dy = py0(go) - y[i];
        if (go % co != me % co) stick(i, Math.signum(dx), clamp(-oy / 10, -1, 1));
        else if (go / co != me / co) stick(i, clamp(-ox / 10, -1, 1), Math.signum(dy));
        else stick(i, clamp(dx / 12, -1, 1), clamp(dy / 12, -1, 1));
    }

    protected void update(float dt) {
        for (int k = 0; k < cell.length; k++) {
            fire[k] -= dt;
            if (fuse[k] > 0) {
                fuse[k] -= dt;
                if (fuse[k] <= 0) boom(k);
            }
        }
        if (t > shrink) {
            // The hedge grows inwards near the end.
            shrink = t + 0.16f;
            int m = 0;
            for (int r = 0; r < 3; r++) for (int k = 0; k < cell.length; k++) {
                int a = k % co, b = k / co;
                if (Math.min(Math.min(a, co - 1 - a), Math.min(b, ro - 1 - b)) != r) continue;
                if (m++ != ringAt) continue;
                cell[k] = 1;
                gift[k] = 0;
                snd(Sfx.CHOP);
                fx.puff(px0(k), py0(k), 0xFF8FD46A);
                for (int i = 0; i < n; i++) if (!out[i] && at(x[i], y[i]) == k) {
                    // Pushed towards the middle, and pricked.
                    x[i] += Math.signum(cx - x[i]) * (a == r || a == co - 1 - r ? q : 0);
                    y[i] += Math.signum(cy - y[i]) * (b == r || b == ro - 1 - r ? q : 0);
                    if (cell[at(x[i], y[i])] > 0) unstick(i);
                    if (safe[i] <= 0) {
                        safe[i] = 1.6f;
                        hurt(i, x[i], y[i]);
                    }
                }
                ringAt++;
                r = 3;
                break;
            }
        }
        for (int i = 0; i < n; i++) {
            if (out[i]) continue;
            safe[i] -= dt;
            int me = at(x[i], y[i]);
            float vx = sx[i] * speed[i] * dt, vy = sy[i] * speed[i] * dt;
            slide(i, vx, vy, me);
            me = at(x[i], y[i]);
            if (gift[me] < 0) {
                int g = -gift[me];
                gift[me] = 0;
                if (g == 1) power[i] = Math.min(6, power[i] + 1);
                else if (g == 2) bombs[i] = Math.min(4, bombs[i] + 1);
                else speed[i] = Math.min(290, speed[i] + 26);
                fx.say(x[i], y[i] - 44, g == 1 ? "BIGGER BLAST!" : g == 2 ? "ONE MORE BOMB!" : "FASTER!", 24, GOLD);
                fx.stars(x[i], y[i], GOLD, 5);
                snd(Sfx.POWER);
            }
            if (fire[me] > 0 && safe[i] <= 0) {
                safe[i] = 1.8f;
                hurt(i, x[i], y[i]);
            }
        }
    }

    void unstick(int i) {
        int b = -1;
        float bd = 1e9f;
        for (int k = 0; k < cell.length; k++) if (cell[k] == 0 && fuse[k] <= 0) {
            float d = dist(x[i], y[i], px0(k), py0(k));
            if (d < bd) {
                bd = d;
                b = k;
            }
        }
        if (b < 0) return;
        x[i] = px0(b);
        y[i] = py0(b);
    }

    /** Moves along the rows; near a corner the player slips round it by itself. */
    void slide(int i, float vx, float vy, int me) {
        int a = me % co, b = me / co;
        float ox = x[i] - px0(me), oy = y[i] - py0(me), s = speed[i] / 60 * 0.9f;
        if (Math.abs(vx) >= Math.abs(vy)) vy = 0;
        else vx = 0;
        if (vx != 0) {
            int d = vx > 0 ? 1 : -1;
            boolean wall = solid(a + d, b, me);
            if (wall && ox * d >= -0.5f) {
                x[i] = px0(me);
                // Blocked: help towards the open row that is closer.
                int e = oy > 6 ? 1 : oy < -6 ? -1 : 0;
                if (e != 0 && !solid(a, b + e, me) && !solid(a + d, b + e, me)) y[i] += e * Math.abs(vx);
            } else {
                x[i] += vx;
                y[i] -= clamp(oy, -Math.abs(vx), Math.abs(vx));
            }
        } else if (vy != 0) {
            int d = vy > 0 ? 1 : -1;
            boolean wall = solid(a, b + d, me);
            if (wall && oy * d >= -0.5f) {
                y[i] = py0(me);
                int e = ox > 6 ? 1 : ox < -6 ? -1 : 0;
                if (e != 0 && !solid(a + e, b, me) && !solid(a + e, b + d, me)) x[i] += e * Math.abs(vy);
            } else {
                y[i] += vy;
                x[i] -= clamp(ox, -Math.abs(vy), Math.abs(vy));
            }
        }
    }

    void boom(int k) {
        fuse[k] = 0;
        down0[own[k]] = Math.max(0, down0[own[k]] - 1);
        snd(Sfx.BOOM);
        fx.shake = Math.max(fx.shake, 9);
        fx.wave(px0(k), py0(k), 90, 0xFFFFB04F);
        burn(k);
        for (int d = 0; d < 4; d++) {
            int z = k;
            for (int s = 0; s < reach[k]; s++) {
                z = step(z, d);
                if (z < 0 || cell[z] == 1) break;
                boolean crate = cell[z] == 2;
                if (crate) {
                    cell[z] = 0;
                    gift[z] = -gift[z];
                    fx.burst(px0(z), py0(z), 0xFFC98F55, 9, 280);
                    snd(Sfx.CHOP);
                } else if (gift[z] < 0) gift[z] = 0;
                burn(z);
                if (fuse[z] > 0) fuse[z] = Math.min(fuse[z], 0.09f);
                if (crate) break;
            }
        }
    }

    void burn(int k) {
        fire[k] = 0.46f;
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        slab(c, gx - 12, gy - 12, gx + co * q + 12, gy + ro * q + 8, 14, 12, 0xFF3F8F4A);
        for (int k = 0; k < cell.length; k++) {
            float x0 = gx + k % co * q, y0 = gy + k / co * q;
            rect(c, x0, y0, x0 + q, y0 + q, (k % co + k / co) % 2 == 0 ? 0xFFA6DE7C : 0xFF8FCC66);
        }
        Scene.skin(c, Scene.GRASS, gx, gy, gx + co * q, gy + ro * q, 0);
        Scene.grass(c, gx + 6, gy + 12, gx + co * q - 6, gy + ro * q - 4, 60, 0xFF97D46E, new java.util.Random(4));
    }

    void bush(Canvas c, float x0, float y0) {
        float r = q * 0.44f;
        shadow(c, x0, y0 + r * 0.8f, r);
        box(c, x0 - r - 3, y0 - r - 9, x0 + r + 3, y0 + r + 3, 15, 0xFF1F5F3A);
        box(c, x0 - r, y0 - r + 4, x0 + r, y0 + r, 12, 0xFF2F7F4A);
        box(c, x0 - r, y0 - r - 6, x0 + r, y0 + r - 14, 12, 0xFF4FB06A);
        for (int k = 0; k < 4; k++) circ(c, x0 - r * 0.55f + k % 2 * r * 1.05f, y0 - r * 0.7f + k / 2 * r * 0.75f, r * 0.24f, 0xFF6FCC86);
    }

    public void draw(Canvas c) {
        for (int k = 0; k < cell.length; k++) if (fire[k] > 0) {
            float s = Math.min(1, fire[k] * 4) * q * 0.5f;
            glow(c, px0(k), py0(k), q * 0.95f, 0xCCFF8A2E);
            box(c, px0(k) - s, py0(k) - s, px0(k) + s, py0(k) + s, 12, 0xFFFF7A2E);
            box(c, px0(k) - s * 0.7f, py0(k) - s * 0.7f, px0(k) + s * 0.7f, py0(k) + s * 0.7f, 11, 0xFFFFC23A);
            box(c, px0(k) - s * 0.36f, py0(k) - s * 0.36f, px0(k) + s * 0.36f, py0(k) + s * 0.36f, 9, 0xFFFFF6C0);
        }
        for (int b = 0; b < ro; b++) {
            for (int a = 0; a < co; a++) {
                int k = a + b * co;
                float x0 = px0(k), y0 = py0(k);
                if (cell[k] == 1) bush(c, x0, y0);
                else if (cell[k] == 2) Scene.crate(c, x0, y0 - 3, q * 0.42f);
                else if (gift[k] < 0) {
                    float z = sin(time * 5 + k) * 3 - 4;
                    int g = -gift[k];
                    shadow(c, x0, y0 + 20, 18);
                    glow(c, x0, y0 + z, 40, 0xAAFFE27A);
                    dot(c, x0, y0 + z, 21, g == 1 ? 0xFFFF7A4F : g == 2 ? 0xFF6A5AA8 : 0xFF4FB4FF);
                    if (g == 1) star(c, x0, y0 + z, 13, 0, GOLD);
                    else if (g == 2) text(c, "+1", x0, y0 + z, 20, WHITE);
                    else goodIcon(c, FAST, x0, y0 + z, 13);
                }
                if (fuse[k] > 0) {
                    float s = q * 0.33f * (1 + sin(time * (fuse[k] < 0.8f ? 26 : 11)) * 0.09f);
                    int bc = fuse[k] < 0.8f && (int) (fuse[k] * 14) % 2 == 0 ? 0xFFFF9A8A : 0xFF6FCC6A;
                    shadow(c, x0, y0 + s, s * 1.1f);
                    dot(c, x0, y0, s, bc);
                    for (int e = 0; e < 3; e++) arc(c, x0, y0 + s * 0.2f, s * (0.8f - e * 0.24f), 200 + e * 12, 140 - e * 24, 3, shade(bc, 0.25f));
                    ring(c, x0, y0, s + 5, 4, COL[own[k]]);
                    line(c, x0 + s * 0.3f, y0 - s, x0 + s * 0.7f, y0 - s * 1.5f, 5, 0xFF7A5230);
                    glow(c, x0 + s * 0.7f, y0 - s * 1.5f, 24, 0xFFFFD27A);
                    star(c, x0 + s * 0.7f, y0 - s * 1.5f, 8, time * 9, GOLD);
                }
            }
            for (int i = 0; i < n; i++) if (!out[i] && at(x[i], y[i]) / co == b) {
                if (safe[i] > 0 && (int) (safe[i] * 12) % 2 == 0) continue;
                boolean run = dist(0, 0, sx[i], sy[i]) > 0.2f;
                float hop = run ? Math.abs(sin(t * 15 + i)) * 7 : 0, r = Math.min(28, q * 0.36f);
                shadow(c, x[i], y[i] + r * 0.8f, r);
                critter(c, i, x[i], y[i] - 6 - hop, r, sx[i], sy[i], safe[i] > 0 ? DIZZY : hot(at(x[i], y[i]), -1, 0) ? SCARED : CALM, 1, 1, sx[i] * 7);
            }
        }
    }
}
