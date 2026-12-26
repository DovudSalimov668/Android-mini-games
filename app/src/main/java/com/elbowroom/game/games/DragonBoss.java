package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** One dragon, four heroes. Everybody shoots by themselves; you do the dodging. Lift your thumb to jump. */
public class DragonBoss extends MiniGame {
    static final int A = 40, F = 8;
    static final float JUMP = 0.62f;
    final float[] x = new float[4], y = new float[4], air = {-1, -1, -1, -1}, stun = new float[4], safe = new float[4], shot = new float[4];
    final float[] px0 = new float[A], py0 = new float[A], pvx = new float[A], pvy = new float[A];
    final boolean[] live = new boolean[A];
    final int[] po = new int[A];
    /** Fireballs: place and seconds until they land. */
    final float[] fx0 = new float[F], fy0 = new float[F], ft = new float[F];
    float hp = 1, dx, dy, mood0, act = 2.4f, breath = -1, breathA, breathV, ring0 = -1, hurt0, dead = -1, tail;
    /** 0 breathe fire, 1 rain fireballs, 2 stomp. */
    int plan = -1;
    float tough;

    protected void init() {
        theme = Scene.LAVA;
        ground = Scene.STONE;
        goods = new int[]{TWICE, FAST, SHIELD};
        limit = 58;
        dx = cx;
        dy = cy - 10;
        tough = n * 34;
        for (int i = 0; i < n; i++) {
            x[i] = spawnX(i, 0.7f);
            y[i] = spawnY(i, 0.66f);
            shot[i] = rr(0, 0.4f);
            air[i] = -1;
        }
        for (int k = 0; k < F; k++) ft[k] = -1;
    }

    protected boolean goodPlace(float[] p) {
        return dist(p[0], p[1], dx, dy) > 180;
    }

    protected void release(int i) {
        if (air[i] < 0 && stun[i] <= 0) {
            air[i] = 0;
            snd(Sfx.JUMP);
        }
    }

    protected void bot(int i, float dt) {
        if (!held[i]) btn(i, true);
        float d = dist(x[i], y[i], dx, dy), a = ang(x[i] - dx, y[i] - dy);
        // Jump over the ring as it arrives.
        if (ring0 > 0 && air[i] < 0 && ring0 < d && d - ring0 < 330 * JUMP * (0.42f + bt[i] * 0.3f)) {
            float a0 = sx[i], b0 = sy[i];
            btn(i, false);
            btn(i, true);
            stick(i, a0, b0);
            bt[i] = clamp(err(i, 1.1f), -1.4f, 1.4f);
        }
        float want = 290 - sk[i] * 105 + 30 * sin(t * 0.7f + i * 2), vx0 = cos(a) * (want - d) / 60, vy0 = sin(a) * (want - d) / 60, turn = sin(t * 0.5f + i * 1.9f) * 0.6f;
        if (breath > 0) {
            float q = adiff(a, breathA);
            if (Math.abs(q) < 0.9f) turn = (q >= 0 ? 1 : -1) * 2;
        }
        vx0 += -sin(a) * turn;
        vy0 += cos(a) * turn;
        for (int k = 0; k < F; k++) if (ft[k] > 0) {
            float q = dist(x[i], y[i], fx0[k], fy0[k]);
            if (q < 104) {
                vx0 += (x[i] - fx0[k]) / Math.max(q, 1) * 2.6f * sk[i];
                vy0 += (y[i] - fy0[k]) / Math.max(q, 1) * 2.6f * sk[i];
            }
        }
        float[] g = nearGood(x[i], y[i], 240);
        if (g != null && breath < 0) {
            vx0 += (g[0] - x[i]) / 60;
            vy0 += (g[1] - y[i]) / 60;
        }
        stick(i, clamp(vx0, -1, 1), clamp(vy0, -1, 1));
    }

    void hitHero(int i, float fromX, float fromY) {
        if (safe[i] > 0 || stun[i] > 0) return;
        if (shield[i] > 0) {
            shield[i] = 0;
            safe[i] = 1;
            fx.wave(x[i], y[i], 90, 0xFF7FE8FF);
            snd(Sfx.METAL);
            return;
        }
        stun[i] = 0.9f;
        safe[i] = 2.2f;
        float l = Math.max(1, dist(x[i], y[i], fromX, fromY));
        x[i] = clamp(x[i] + (x[i] - fromX) / l * 46, ax + 30, ax + aw - 30);
        y[i] = clamp(y[i] + (y[i] - fromY) / l * 46, ay + 30, ay + ah - 40);
        fx.burst(x[i], y[i], 0xFFFF8A3D, 12, 300);
        snd(Sfx.HIT);
        if (score[i] > 0) gain(i, -Math.min(3, score[i]), x[i], y[i] - 40);
        if (human[i] && !mute) Sfx.vibrate(35);
    }

    protected void update(float dt) {
        goods(dt, x, y, 24);
        hurt0 = Math.max(0, hurt0 - dt * 5);
        tail += dt;
        for (int i = 0; i < n; i++) {
            stun[i] -= dt;
            safe[i] -= dt;
            if (air[i] >= 0) {
                air[i] += dt;
                if (air[i] > JUMP) {
                    air[i] = -1;
                    snd(Sfx.LAND);
                }
            }
            if (stun[i] <= 0) {
                x[i] += sx[i] * 232 * pace(i) * dt;
                y[i] += sy[i] * 232 * pace(i) * dt;
            }
            float d = dist(x[i], y[i], dx, dy);
            if (d < 122 && d > 0.1f) {
                x[i] = dx + (x[i] - dx) / d * 122;
                y[i] = dy + (y[i] - dy) / d * 122;
            }
            x[i] = clamp(x[i], ax + 30, ax + aw - 30);
            y[i] = clamp(y[i], ay + 34, ay + ah - 40);
            shot[i] -= dt;
            if (shot[i] <= 0 && stun[i] <= 0 && dead < 0) {
                shot[i] = fast[i] > 0 ? 0.3f : 0.5f;
                for (int k = 0; k < A; k++) if (!live[k]) {
                    float a = ang(dx - x[i], dy - 20 - y[i]);
                    live[k] = true;
                    po[k] = i;
                    px0[k] = x[i] + cos(a) * 26;
                    py0[k] = y[i] + sin(a) * 26;
                    pvx[k] = cos(a) * 520;
                    pvy[k] = sin(a) * 520;
                    break;
                }
                if (human[i]) snd(Sfx.ARROW);
            }
        }
        for (int k = 0; k < A; k++) if (live[k]) {
            px0[k] += pvx[k] * dt;
            py0[k] += pvy[k] * dt;
            if (dist(px0[k], py0[k], dx, dy - 10) < 82 && dead < 0) {
                live[k] = false;
                int i = po[k];
                // Those who stand close hit harder.
                float d = dist(x[i], y[i], dx, dy), p = d < 200 ? 2 : 1;
                score[i] += p * bonus(i);
                hp -= p / tough / 2.6f;
                hurt0 = 1;
                fx.puff(px0[k], py0[k], LIGHT[i]);
                if (p > 1) fx.say(px0[k], py0[k] - 20, "+" + (int) (p * bonus(i)), 20, LIGHT[i]);
                if (hp <= 0) {
                    dead = 0;
                    breath = ring0 = -1;
                    plan = -1;
                    for (int q = 0; q < F; q++) ft[q] = -1;
                    snd(Sfx.CRASH);
                    snd(Sfx.APPLAUSE);
                    fx.punch = 1;
                    fx.shake = 20;
                    fx.flash = 1;
                    gain(i, 10, dx, dy - 90);
                    fx.say(dx, dy - 150, "LAST HIT!", 40, GOLD);
                }
            } else if (px0[k] < 0 || px0[k] > W || py0[k] < 0 || py0[k] > H) live[k] = false;
        }
        if (dead >= 0) {
            dead += dt;
            if (chance(0.5f)) fx.party(dx + rr(-80, 80), dy, 3);
            if (dead > 1.8f) finish();
            return;
        }
        // The dragon thinks, warns, and attacks.
        float angry = hp < 0.35f ? 1.5f : 1;
        if (plan < 0) {
            act -= dt * angry;
            if (act <= 0) {
                plan = t < 6 ? 0 : ri(3);
                act = 0.95f;
                breathA = rr(0, 6.28f);
                snd(plan == 0 ? Sfx.ROLL : plan == 1 ? Sfx.CAW : Sfx.GONG);
                if (plan == 0) breathV = (chance(0.5f) ? 1 : -1) * rr(1.1f, 1.7f) * angry;
            }
        } else if (act > 0) {
            act -= dt * angry;
            if (act <= 0) {
                if (plan == 0) {
                    breath = 2.4f;
                    snd(Sfx.BOOM);
                } else if (plan == 1) {
                    int q = 0;
                    for (int k = 0; k < F; k++) {
                        int i = k % n;
                        boolean aim = k < n;
                        fx0[k] = clamp((aim ? x[i] : cx + rr(-0.45f, 0.45f) * aw) + rr(-40, 40), ax + 50, ax + aw - 50);
                        fy0[k] = clamp((aim ? y[i] : cy + rr(-0.42f, 0.42f) * ah) + rr(-40, 40), ay + 50, ay + ah - 50);
                        ft[k] = 1.1f + q++ * 0.16f;
                    }
                } else {
                    ring0 = 60;
                    fx.shake = 18;
                    snd(Sfx.BOOM);
                }
            }
        } else if (breath < 0 && ring0 < 0 && rain() == 0) {
            plan = -1;
            act = rr(1, 1.9f);
        }
        attacks(dt);
    }

    int rain() {
        int q = 0;
        for (int k = 0; k < F; k++) if (ft[k] > 0) q++;
        return q;
    }

    /** Moves the running attacks. */
    void attacks(float dt) {
        if (breath > 0) {
            breath -= dt;
            breathA += breathV * dt;
            for (int k = 0; k < 2; k++) {
                float a = breathA + rr(-0.2f, 0.2f), d = rr(110, 380);
                fx.puff(dx + cos(a) * d, dy + sin(a) * d, chance(0.5f) ? 0xFFFFC23A : 0xFFFF5A2E);
            }
            for (int i = 0; i < n; i++) if (Math.abs(adiff(ang(x[i] - dx, y[i] - dy), breathA)) < 0.24f && dist(x[i], y[i], dx, dy) < 430 && air[i] < 0) hitHero(i, dx, dy);
            if (breath <= 0) breath = -1;
        }
        if (ring0 > 0) {
            float r0 = ring0;
            ring0 += 330 * dt;
            for (int i = 0; i < n; i++) {
                float d = dist(x[i], y[i], dx, dy);
                if (d >= r0 && d < ring0 + 14 && air[i] < 0) hitHero(i, dx, dy);
            }
            if (ring0 > 760) ring0 = -1;
        }
        for (int k = 0; k < F; k++) if (ft[k] > 0) {
            ft[k] -= dt;
            if (ft[k] > 0) continue;
            ft[k] = -1;
            snd(Sfx.HIT);
            fx.burst(fx0[k], fy0[k], 0xFFFF8A2E, 14, 320);
            for (int q = 0; q < 3; q++) fx.smoke(fx0[k] + rr(-20, 20), fy0[k], 34, 0xCC4A3A55);
            for (int i = 0; i < n; i++) if (dist(x[i], y[i], fx0[k], fy0[k]) < 58) hitHero(i, fx0[k], fy0[k]);
        }
    }

    public void draw(Canvas c) {
        for (int k = 0; k < F; k++) if (ft[k] > 0) {
            float q = clamp(1 - ft[k] / 1.3f, 0, 1);
            circ(c, fx0[k], fy0[k], 54, 0x44FF3020);
            circ(c, fx0[k], fy0[k], 54 * q, 0x66FF6A2E);
            ring(c, fx0[k], fy0[k], 54, 4, 0xCCFF5A3D);
        }
        if (ring0 > 0) {
            ring(c, dx, dy, ring0, 26, 0x55FFB04F);
            ring(c, dx, dy, ring0, 12, 0xFFFF9A3D);
            ring(c, dx, dy, ring0 + 3, 5, 0xFFFFF0A0);
        }
        if (plan == 0 && act > 0) {
            float l = 420;
            line(c, dx, dy, dx + cos(breathA) * l, dy + sin(breathA) * l, 120 * (1 - act), 0x44FF4A2E);
            arrow(c, dx + cos(breathA + Math.signum(breathV) * 0.4f) * 250, dy + sin(breathA + Math.signum(breathV) * 0.4f) * 250, 26, breathA + Math.signum(breathV) * 1.9f, 0xCCFFE27A);
        }
        if (breath > 0) {
            for (int q = 0; q < 3; q++) {
                int col = q == 0 ? 0x88FF4A1E : q == 1 ? 0xBBFF9A2E : 0xEEFFF0A0;
                for (int k = 0; k < 9; k++) {
                    float d = 90 + k * 40, w = (20 + k * 9) * (1 - q * 0.28f) + sin(time * 30 + k) * 4;
                    circ(c, dx + cos(breathA) * d, dy + sin(breathA) * d, w, col);
                }
            }
        }
        drawGoods(c);
        for (int i = 0; i < n; i++) if (y[i] < dy) hero(c, i);
        dragon(c);
        for (int i = 0; i < n; i++) if (y[i] >= dy) hero(c, i);
        for (int k = 0; k < A; k++) if (live[k]) {
            float a = ang(pvx[k], pvy[k]);
            line(c, px0[k] - cos(a) * 16, py0[k] - sin(a) * 16, px0[k] + cos(a) * 8, py0[k] + sin(a) * 8, 7, INK);
            line(c, px0[k] - cos(a) * 16, py0[k] - sin(a) * 16, px0[k] + cos(a) * 8, py0[k] + sin(a) * 8, 3.5f, COL[po[k]]);
            arrow(c, px0[k] + cos(a) * 12, py0[k] + sin(a) * 12, 9, a, WHITE);
        }
        for (int k = 0; k < F; k++) if (ft[k] > 0 && ft[k] < 0.6f) {
            float z = ft[k] * 900;
            glow(c, fx0[k], fy0[k] - z, 60, 0xEEFF9A2E);
            dot(c, fx0[k], fy0[k] - z, 20, 0xFFFF7A2E);
        }
        // life of the dragon
        float w = Math.min(420, aw * 0.4f), y0 = ay + ah - 14;
        obox(c, cx - w, y0 - 11, cx + w, y0 + 11, 10, 0xFF3A1D2E);
        if (hp > 0) gbox(c, cx - w + 3, y0 - 8, cx - w + 3 + (w * 2 - 6) * Math.max(0.02f, hp), y0 + 8, 8, 0xFFFF9A8A, hp < 0.35f && (int) (time * 6) % 2 == 0 ? 0xFFFFD23F : 0xFFD8304A);
        otext(c, "DRAGON", cx, y0 - 1, 19, WHITE);
    }

    void hero(Canvas c, int i) {
        float z = air[i] < 0 ? 0 : sin(air[i] / JUMP * 3.14f);
        if (safe[i] > 0 && stun[i] <= 0 && (int) (safe[i] * 12) % 2 == 0) return;
        float a = ang(dx - x[i], dy - y[i]), run = air[i] < 0 && dist(0, 0, sx[i], sy[i]) > 0.3f ? Math.abs(sin(t * 15 + i)) * 6 : 0, yy = y[i] - z * 58 - run;
        shadow(c, x[i], y[i] + 25, 28 - z * 9);
        // bow on the side that faces the dragon
        c.save();
        c.rotate(a * 57.2958f, x[i], yy);
        arc(c, x[i] + 20, yy, 24, -70, 140, 9, INK);
        arc(c, x[i] + 20, yy, 24, -70, 140, 4.5f, 0xFFE2A25B);
        c.restore();
        critter(c, i, x[i], yy, 26, cos(a), sin(a), stun[i] > 0 ? DIZZY : CALM, 1 - z * 0.08f, 1 + z * 0.08f, 0);
        aura(c, i, x[i], yy, 26);
    }

    void dragon(Canvas c) {
        float bob = sin(time * 2.4f) * 5, x0 = dx, y0 = dy + bob * 0.4f - (plan == 2 && act > 0 ? (1 - act) * 60 : 0), fade = dead > 0 ? Math.max(0, 1 - dead * 0.7f) : 1;
        if (fade <= 0) return;
        int g = mix(0xFF3FA86A, 0xFFFFC9A0, hurt0 * 0.4f), dk = shade(g, 0.3f);
        shadow(c, x0, dy + 84, 130);
        c.save();
        c.scale(fade, fade, x0, dy + 80);
        for (int k = 9; k >= 0; k--) {
            float q = 0.5f + k * 0.13f, w = sin(tail * 2.2f + k * 0.5f) * k * 4;
            dot(c, x0 + 58 + k * 17, y0 + 54 + w * 0.6f - k * k * 0.6f, 25 - k * 2.1f, k % 2 == 0 ? g : dk);
        }
        float fl = sin(time * (plan >= 0 ? 9 : 4)) * 18;
        for (int e = -1; e <= 1; e += 2) {
            float[] w = {x0 + e * 40, y0 - 22, x0 + e * 92, y0 - 96 - fl, x0 + e * 172, y0 - 78 - fl, x0 + e * 148, y0 - 34 - fl * 0.6f, x0 + e * 116, y0 - 42 - fl * 0.4f, x0 + e * 98, y0 - 4, x0 + e * 72, y0 - 14};
            opoly(c, 0xFFE8604F, 9, w, 7);
            gpoly(c, 0xFFFF9A7A, 0xFFB8384A, w, 7);
            for (int k = 0; k < 3; k++) line(c, x0 + e * 95, y0 - 92 - fl, x0 + e * (148 - k * 22), y0 - 38 - fl * 0.5f, 4, 0x88901F34);
            line(c, x0 + e * 42, y0 - 20, x0 + e * 96, y0 - 92 - fl, 9, dk);
        }
        for (int e = -1; e <= 1; e += 2) {
            oval(c, x0 + e * 44, y0 + 72, 30, 18, edge(g));
            oval(c, x0 + e * 44, y0 + 72, 26, 14, dk);
            for (int k = -1; k <= 1; k++) circ(c, x0 + e * 44 + k * 13, y0 + 82, 5, CREAM);
        }
        oval(c, x0, y0 + 14, 78, 72, edge(g));
        oval(c, x0, y0 + 14, 74, 68, g);
        Scene.hide(c, x0, y0 + 14, 74, 68, true, 0xFF3FA86A);
        lit(c, x0, y0 + 14, 74, 68);
        for (int k = 0; k < 4; k++) oval(c, x0, y0 + 30 + k * 12, 44 - k * 5, 9, k % 2 == 0 ? 0xFFFFE9A8 : 0xFFF0CF7A);
        // head
        float hx = x0 + (breath > 0 || plan == 0 ? cos(breathA) * 26 : sin(time) * 12), hy = y0 - 62 + (breath > 0 || plan == 0 ? sin(breathA) * 14 : 0);
        for (int e = -1; e <= 1; e += 2) {
            float[] h = {hx + e * 20, hy - 30, hx + e * 46, hy - 70, hx + e * 38, hy - 22};
            opoly(c, CREAM, 7, h, 3);
        }
        dot(c, hx, hy, 50, g);
        Scene.hide(c, hx, hy, 50, 50, true, 0xFF3FA86A);
        oval(c, hx, hy + 20, 38, 24, edge(g));
        oval(c, hx, hy + 19, 34, 20, light(g, 0.25f));
        for (int e = -1; e <= 1; e += 2) {
            circ(c, hx + e * 12, hy + 12, 4.5f, dk);
            circ(c, hx + e * 20, hy - 14, 14, dead >= 0 ? g : 0xFFFFF6B0);
            if (dead >= 0) {
                line(c, hx + e * 20 - 8, hy - 22, hx + e * 20 + 8, hy - 6, 5, INK);
                line(c, hx + e * 20 + 8, hy - 22, hx + e * 20 - 8, hy - 6, 5, INK);
            } else {
                oval(c, hx + e * 20 + clamp((nearX() - hx) / 80, -4, 4), hy - 13, 4.5f, 10, INK);
                line(c, hx + e * 32, hy - 32, hx + e * 10, hy - 22, 8, dk);
            }
        }
        if (breath > 0 || plan >= 0) {
            oval(c, hx, hy + 30, 22, 13, 0xFF5A1024);
            for (int k = -1; k <= 1; k += 2) poly(c, WHITE, hx + k * 14 - 5, hy + 20, hx + k * 14 + 5, hy + 20, hx + k * 14, hy + 32);
        } else arc(c, hx, hy + 20, 18, 20, 140, 5, dk);
        for (int k = 0; k < 4; k++) poly(c, 0xFFFFC23A, hx - 9 + k * 0.1f, hy - 46 + k * 0.1f, hx, hy - 66, hx + 9, hy - 46);
        c.restore();
    }

    float nearX() {
        float b = dx, bd = 1e9f;
        for (int i = 0; i < n; i++) {
            float d = dist(x[i], y[i], dx, dy);
            if (d < bd) {
                bd = d;
                b = x[i];
            }
        }
        return b;
    }
}
