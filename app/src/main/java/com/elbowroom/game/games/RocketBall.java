package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Left against right. Drag to drive, lift to fire your rocket into the giant ball. */
public class RocketBall extends MiniGame {
    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4], a = new float[4], boost = new float[4], cool = new float[4], lag = new float[4], ex = new float[4], ey = new float[4];
    float bx, by, bvx, bvy, spin, pause = 0.6f, flash;
    int left, right, last = -1, scorer = -1;
    static final float R = 40;

    protected void init() {
        theme = Scene.DUSK;
        ground = Scene.GRASS;
        goods = new int[]{FAST, BIG, FREEZE};
        limit = 64;
        kickoff();
    }

    boolean leftTeam(int i) { return i == 0 || i == 3; }

    /** A lone driver against two gets a bigger car. */
    boolean alone(int i) { return n == 3 && i == 0; }

    float size(int i) { return girth(i) * (alone(i) ? 1.3f : 1); }

    void kickoff() {
        bx = cx;
        by = cy;
        bvx = bvy = 0;
        pause = 1;
        for (int i = 0; i < n; i++) {
            x[i] = cx + (leftTeam(i) ? -1 : 1) * aw * (i < 2 ? 0.3f : 0.38f);
            y[i] = n == 2 || alone(i) ? cy : cy + (i == 0 || i == 2 ? 0.2f : -0.2f) * ah;
            vx[i] = vy[i] = boost[i] = 0;
            a[i] = leftTeam(i) ? 0 : 3.1416f;
        }
    }

    float goalHalf() { return ah * 0.19f; }

    protected void release(int i) {
        if (cool[i] > 0 || pause > 0) return;
        cool[i] = 1.6f;
        boost[i] = 0.36f;
        vx[i] += cos(a[i]) * 420;
        vy[i] += sin(a[i]) * 420;
        snd(Sfx.WHOOSH);
    }

    protected void bot(int i, float dt) {
        lag[i] -= dt;
        if (!held[i]) btn(i, true);
        if (lag[i] > 0) return;
        lag[i] = 0.05f + (1 - sk[i]) * 0.2f;
        float side = leftTeam(i) ? 1 : -1, goalX = cx + side * aw / 2, own = cx - side * aw / 2;
        // With a partner, the one further away keeps the goal.
        boolean keep = false;
        for (int j = 0; j < n; j++) if (j != i && leftTeam(j) == leftTeam(i)) keep = dist(x[j], y[j], bx, by) < dist(x[i], y[i], bx, by) - 30;
        float px0 = bx + bvx * 0.25f, py0 = by + bvy * 0.25f, gx, gy, l = Math.max(1, dist(px0, py0, goalX, cy));
        if (keep && (bx - cx) * side < aw * 0.2f) {
            gx = own + side * 130;
            gy = cy + (py0 - cy) * 0.4f;
        } else if ((x[i] - px0) * side > -10) {
            // On the wrong side of the ball: drive round it.
            gx = px0 - side * 110;
            gy = py0 + (y[i] > py0 ? 86 : -86);
        } else {
            gx = px0 - (goalX - px0) / l * 40;
            gy = py0 - (cy - py0) / l * 40;
        }
        float d = dist(x[i], y[i], gx, gy), q = ang(gx - x[i], gy - y[i]) + err(i, 0.35f);
        stick(i, cos(q) * Math.min(1, d / 40), sin(q) * Math.min(1, d / 40));
        float toBall = ang(px0 - x[i], py0 - y[i]);
        if (cool[i] <= 0 && dist(x[i], y[i], px0, py0) < 170 && Math.abs(adiff(a[i], toBall)) < 0.3f && (px0 - x[i]) * side > 0 && chance(0.2f + sk[i] * 0.4f)) {
            btn(i, false);
            btn(i, true);
        }
    }

    protected void update(float dt) {
        flash -= dt;
        if (pause > 0) {
            pause -= dt;
            if (scorer >= 0 && pause < 1) {
                scorer = -1;
                kickoff();
            }
            if (pause > 0) return;
            snd(Sfx.WHISTLE);
        }
        goods(dt, x, y, 28);
        for (int i = 0; i < n; i++) {
            cool[i] -= dt;
            boost[i] -= dt;
            float m = dist(0, 0, sx[i], sy[i]);
            if (m > 0.15f) a[i] += clamp(adiff(ang(sx[i], sy[i]), a[i]), -7.5f * dt, 7.5f * dt);
            float sp = (boost[i] > 0 ? 620 : 285 * m) * pace(i) * (alone(i) ? 1.1f : 1), k = Math.min(1, dt * (boost[i] > 0 ? 6 : 4.5f));
            vx[i] += (cos(a[i]) * sp - vx[i]) * k;
            vy[i] += (sin(a[i]) * sp - vy[i]) * k;
            x[i] = clamp(x[i] + vx[i] * dt, ax + 34, ax + aw - 34);
            y[i] = clamp(y[i] + vy[i] * dt, ay + 34, ay + ah - 40);
            if (boost[i] > 0) {
                fx.puff(x[i] - cos(a[i]) * 34, y[i] - sin(a[i]) * 34, chance(0.5f) ? 0xFFFFC23A : 0xFFFF7A3D);
            } else if (m > 0.5f && chance(0.2f)) fx.puff(x[i] - cos(a[i]) * 30, y[i] - sin(a[i]) * 30, 0x66E8E0C0);
            float d = dist(x[i], y[i], bx, by), reach = R + 28 * size(i);
            if (d < reach && d > 0.1f) {
                float nx = (bx - x[i]) / d, ny = (by - y[i]) / d, rel = (bvx - vx[i]) * nx + (bvy - vy[i]) * ny;
                bx = x[i] + nx * reach;
                by = y[i] + ny * reach;
                if (rel < 0) {
                    float p = boost[i] > 0 ? 1.95f : 1.5f;
                    bvx -= nx * rel * p;
                    bvy -= ny * rel * p;
                    vx[i] += nx * rel * 0.3f;
                    vy[i] += ny * rel * 0.3f;
                    last = i;
                    if (rel < -120) {
                        snd(Sfx.BOING);
                        fx.wave(bx, by, 60, COL[i]);
                        fx.punch = Math.max(fx.punch, Math.min(0.7f, -rel / 1100));
                    }
                }
            }
            for (int j = 0; j < i; j++) {
                float q = dist(x[i], y[i], x[j], y[j]), rc = 28 * (size(i) + size(j));
                if (q > rc || q < 0.1f) continue;
                float nx = (x[i] - x[j]) / q, ny = (y[i] - y[j]) / q, o = (rc - q) / 2;
                x[i] += nx * o; y[i] += ny * o; x[j] -= nx * o; y[j] -= ny * o;
                float rel = (vx[i] - vx[j]) * nx + (vy[i] - vy[j]) * ny;
                if (rel < 0) {
                    vx[i] -= nx * rel; vy[i] -= ny * rel; vx[j] += nx * rel; vy[j] += ny * rel;
                    if (rel < -200) snd(Sfx.METAL);
                }
            }
        }
        float f = (float) Math.exp(-0.55f * dt), v = dist(0, 0, bvx, bvy);
        bvx *= f;
        bvy *= f;
        if (v > 900) {
            bvx *= 900 / v;
            bvy *= 900 / v;
        }
        bx += bvx * dt;
        by += bvy * dt;
        spin += bvx * dt * 1.4f;
        boolean mouth = Math.abs(by - cy) < goalHalf() - 8;
        if (by < ay + R && bvy < 0 || by > ay + ah - R - 6 && bvy > 0) {
            bvy = -bvy * 0.86f;
            snd(Sfx.LAND);
        }
        by = clamp(by, ay + R - 2, ay + ah - R - 4);
        if (!mouth || bx > ax + 10 && bx < ax + aw - 10) {
            if ((bx < ax + R && bvx < 0 || bx > ax + aw - R && bvx > 0) && !mouth) {
                bvx = -bvx * 0.86f;
                snd(Sfx.LAND);
            }
            if (!mouth) bx = clamp(bx, ax + R - 2, ax + aw - R + 2);
        }
        if (bx < ax - 6 || bx > ax + aw + 6) {
            boolean toRight = bx > cx;
            if (toRight) left++;
            else right++;
            scorer = toRight ? 0 : 1;
            for (int i = 0; i < n; i++) if (leftTeam(i) == toRight) gain(i, 1, x[i], y[i] - 40);
            boolean own = last >= 0 && leftTeam(last) != toRight;
            fx.say(cx, cy - 60, own ? "OWN GOAL!" : "GOAL!", 90, GOLD);
            fx.party(bx, by, 40);
            fx.burst(bx, by, GOLD, 30, 620);
            fx.punch = 1;
            fx.shake = 16;
            flash = 1;
            snd(Sfx.APPLAUSE);
            snd(Sfx.BOOM);
            pause = 2;
            last = -1;
            if (left >= 4 || right >= 4) finish();
        }
    }

    protected void scenery(Canvas c) {
        super.scenery(c);
        line(c, cx, ay + 12, cx, ay + ah - 18, 6, 0x88FFFFFF);
        ring(c, cx, cy, 104, 6, 0x88FFFFFF);
        circ(c, cx, cy, 9, 0xAAFFFFFF);
        for (int e = -1; e <= 1; e += 2) {
            float gx = e < 0 ? ax : ax + aw, h = goalHalf();
            int col = e < 0 ? COL[0] : COL[1];
            frame(c, e < 0 ? ax + 4 : gx - 150, cy - h - 40, e < 0 ? ax + 150 : gx - 4, cy + h + 40, 14, 6, 0x88FFFFFF);
            float l = e < 0 ? gx - 74 : gx, r = l + 74;
            box(c, l - 5, cy - h - 5, r + 5, cy + h + 5, 12, INK);
            gbox(c, l, cy - h, r, cy + h, 9, shade(col, 0.2f), shade(col, 0.55f));
            for (float q = cy - h + 14; q < cy + h; q += 18) line(c, l + 2, q, r - 2, q, 2, 0x55FFFFFF);
            for (float q = l + 12; q < r; q += 16) line(c, q, cy - h + 2, q, cy + h - 2, 2, 0x55FFFFFF);
            for (int f = -1; f <= 1; f += 2) dot(c, gx, cy + f * h, 14, WHITE);
        }
    }

    public void draw(Canvas c) {
        drawGoods(c);
        float bs = scorer >= 0 ? Math.max(0, 1 - (2 - pause) * 2) : 1;
        shadow(c, bx + 6, by + R * 0.8f, R * 1.2f * bs);
        if (last >= 0) glow(c, bx, by, 86, alpha(COL[last], 0.45f));
        circ(c, bx, by, (R + 4) * bs, INK);
        gcirc(c, bx, by, R * bs, WHITE, 0xFFD5DEEE);
        for (int k = 0; k < 5; k++) {
            float q = k * 1.2566f + spin * 0.02f;
            circ(c, bx + cos(q) * R * 0.68f * bs, by + sin(q) * R * 0.68f * bs, 8 * bs, 0xFF4A4468);
        }
        circ(c, bx, by, 9 * bs, 0xFF4A4468);
        lit(c, bx, by, R * bs, R * bs);
        for (int i = 0; i < n; i++) {
            float g = size(i);
            shadow(c, x[i], y[i] + 20 * g, 42 * g);
            circ(c, x[i], y[i] + 4, 40 * g, alpha(COL[leftTeam(i) ? 0 : 1], 0.35f));
            ring(c, x[i], y[i] + 4, 40 * g, 4, COL[leftTeam(i) ? 0 : 1]);
            c.save();
            c.rotate(a[i] * 57.2958f, x[i], y[i]);
            c.scale(g, g, x[i], y[i]);
            for (int e = -1; e <= 1; e += 2) for (int f = -1; f <= 1; f += 2) obox(c, x[i] + e * 17 - 8, y[i] + f * 21 - 5, x[i] + e * 17 + 8, y[i] + f * 21 + 5, 4, 0xFF4A4468);
            obox(c, x[i] - 42, y[i] - 9, x[i] - 22, y[i] + 9, 5, 0xFF8A84A8);
            if (boost[i] > 0) poly(c, 0xFFFFB02E, x[i] - 42, y[i] - 9, x[i] - 72 - rnd.nextFloat() * 16, y[i], x[i] - 42, y[i] + 9);
            obox(c, x[i] - 28, y[i] - 20, x[i] + 32, y[i] + 20, 12, COL[i]);
            box(c, x[i] + 12, y[i] - 14, x[i] + 23, y[i] + 14, 4, 0xFFBFEAFF);
            c.restore();
            critter(c, i, x[i], y[i] - 9 * g, 21 * g, cos(a[i]), sin(a[i]), boost[i] > 0 ? ANGRY : flash > 0 && scorer == (leftTeam(i) ? 0 : 1) ? HAPPY : CALM);
            if (cool[i] > 0) arc(c, x[i], y[i], 44 * g, -90, 360 * (1 - cool[i] / 1.6f), 4, 0xAAFFFFFF);
            aura(c, i, x[i], y[i], 30 * g);
        }
        banner(c, left + " : " + right, ay + 40, 64, WHITE);
    }
}
