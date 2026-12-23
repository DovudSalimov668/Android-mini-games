package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** One warm patch of sun, several cats. Sit in it alone to purr; lift your finger to pounce. */
public class SunnySpot extends MiniGame {
    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4], cool = new float[4], stun = new float[4], purr = new float[4];
    float px0, py0, gx, gy, r = 96;
    int boss = -1;

    protected void init() {
        theme = Scene.ROOM;
        ground = Scene.CARPET;
        goods = new int[]{FAST, BIG, FREEZE};
        rushes = true;
        limit = 46;
        px0 = gx = cx;
        py0 = gy = cy;
        for (int i = 0; i < n; i++) {
            x[i] = spawnX(i, 0.75f);
            y[i] = spawnY(i, 0.7f);
        }
    }

    protected void release(int i) {
        if (cool[i] > 0 || stun[i] > 0) return;
        float l = dist(0, 0, sx[i], sy[i]);
        if (l < 0.2f) return;
        vx[i] = sx[i] / l * 820;
        vy[i] = sy[i] / l * 820;
        cool[i] = 0.9f;
        snd(Sfx.WHOOSH);
    }

    protected void bot(int i, float dt) {
        if (stun[i] > 0) return;
        bt[i] -= dt;
        if (bt[i] > 0) return;
        bt[i] = 0.08f + (1 - sk[i]) * 0.25f;
        btn(i, true);
        for (int j = 0; j < n; j++) if (j != i && cool[i] <= 0) {
            float d = dist(x[i], y[i], x[j], y[j]);
            if (d < 170 && dist(x[j], y[j], px0, py0) < r && chance(0.2f + sk[i] * 0.35f)) {
                float a = ang(x[j] - x[i], y[j] - y[i]) + err(i, 0.3f);
                stick(i, cos(a), sin(a));
                btn(i, false);
                return;
            }
        }
        float dx = px0 - x[i], dy = py0 - y[i], l = dist(0, 0, dx, dy);
        if (l < 20) stick(i, 0, 0);
        else stick(i, dx / l, dy / l);
    }

    float mass(int i) {
        return big[i] > 0 ? 2.6f : 1;
    }

    protected void update(float dt) {
        goods(dt, x, y, 26);
        float d = dist(px0, py0, gx, gy);
        if (d < 8) {
            gx = cx + rr(-0.38f, 0.38f) * aw;
            gy = cy + rr(-0.34f, 0.34f) * ah;
        } else {
            float v = (42 + t * 1.8f) * dt;
            px0 += (gx - px0) / d * v;
            py0 += (gy - py0) / d * v;
        }
        r = 96 - t * 0.5f;
        for (int i = 0; i < n; i++) {
            cool[i] -= dt;
            stun[i] -= dt;
            boolean dash = cool[i] > 0.62f;
            float k = Math.min(1, dt * (dash ? 1.5f : stun[i] > 0 ? 3 : 8)), sp = stun[i] > 0 ? 0 : 238 * pace(i);
            vx[i] += (sx[i] * sp - vx[i]) * k;
            vy[i] += (sy[i] * sp - vy[i]) * k;
            x[i] = clamp(x[i] + vx[i] * dt, ax + 28, ax + aw - 28);
            y[i] = clamp(y[i] + vy[i] * dt, ay + 28, ay + ah - 28);
            for (int j = 0; j < i; j++) {
                float q = dist(x[i], y[i], x[j], y[j]);
                float reach = 28 * (girth(i) + girth(j));
                if (q >= reach || q < 0.1f) continue;
                float nx = (x[i] - x[j]) / q, ny = (y[i] - y[j]) / q, o = (reach - q) / 2;
                x[i] += nx * o; y[i] += ny * o; x[j] -= nx * o; y[j] -= ny * o;
                boolean di = cool[i] > 0.6f, dj = cool[j] > 0.6f;
                if (di && !dj) shove(i, j, -nx, -ny);
                else if (dj && !di) shove(j, i, nx, ny);
            }
        }
        boss = -1;
        int in = 0;
        for (int i = 0; i < n; i++) if (dist(x[i], y[i], px0, py0) < r) {
            in++;
            boss = i;
        }
        if (in != 1) boss = -1;
        else {
            purr[boss] += dt;
            if (purr[boss] > 0.5f) {
                purr[boss] = 0;
                gain(boss, 1, x[boss], y[boss] - 40);
                if (chance(0.12f)) snd(Sfx.MEOW);
            }
        }
    }

    void shove(int a, int b, float nx, float ny) {
        if (stun[b] > 0) return;
        float k = 760 * Math.min(1.5f, mass(a) / mass(b));
        vx[b] = nx * k;
        vy[b] = ny * k;
        vx[a] *= 0.2f;
        vy[a] *= 0.2f;
        stun[b] = big[b] > 0 ? 0.3f : 0.75f;
        fx.punch = Math.max(fx.punch, 0.35f);
        snd(Sfx.BOING);
        fx.burst(x[b], y[b], WHITE, 12, 320);
        fx.shake = 7;
    }

    public void draw(Canvas c) {
        c.save();
        c.clipRect(ax + 4, ay + 4, ax + aw - 4, ay + ah - 8);
        // a shaft of light falls in from the window
        for (int q = 0; q < 3; q++) line(c, px0 - 330, -140, px0, py0, r * (1.9f - q * 0.45f), 0x1CFFF3B0);
        glow(c, px0, py0, r * 1.9f, 0xBBFFE98A);
        circ(c, px0, py0, r, 0x99FFE680);
        circ(c, px0, py0, r * 0.84f, 0x99FFF4C0);
        ring(c, px0, py0, r, 4, 0x99FFFFFF);
        for (int k = 0; k < 9; k++) circ(c, px0 + cos(k * 2.4f + time * 0.5f) * r * (0.2f + k * 0.08f), py0 + sin(k * 2.4f + time * 0.6f) * r * (0.2f + k * 0.08f) - 10, 2.2f, 0xCCFFFFFF);
        c.restore();
        drawGoods(c);
        for (int i = 0; i < n; i++) {
            float g = girth(i), a = ang(-vx[i], -vy[i] - 1) + sin(time * 6 + i) * 0.3f, da = cool[i] > 0.62f ? 0.2f : 0;
            shadow(c, x[i], y[i] + 28 * g, 30 * g);
            for (int q = 1; q < 8; q++) circ(c, x[i] + cos(a + q * 0.08f) * (18 + q * 6) * g, y[i] + 12 + sin(a + q * 0.08f) * (10 + q * 5) * g, 9 * g, edge(COL[i]));
            for (int q = 1; q < 8; q++) circ(c, x[i] + cos(a + q * 0.08f) * (18 + q * 6) * g, y[i] + 12 + sin(a + q * 0.08f) * (10 + q * 5) * g, 6 * g, q > 5 ? LIGHT[i] : COL[i]);
            critter(c, i, x[i], y[i], 30 * g, sx[i], sy[i], stun[i] > 0 ? DIZZY : boss == i ? SLEEPY : cool[i] > 0.6f ? ANGRY : CALM, 1 + da, 1 - da, clamp(vx[i] * 0.04f, -14, 14));
            if (cool[i] > 0) arc(c, x[i], y[i], 42 * g, -90, 360 * (1 - cool[i] / 0.9f), 5, 0xAAFFFFFF);
            aura(c, i, x[i], y[i], 28 * g);
        }
        if (boss >= 0) {
            glow(c, x[boss], y[boss], 90, alpha(GOLD, 0.3f + 0.2f * sin(time * 10)));
            otext(c, "purr", x[boss] + 52, y[boss] - 38 + sin(time * 10) * 3, 24, WHITE);
        }
    }
}
