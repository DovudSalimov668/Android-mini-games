package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Sumo on melting ice. The arrow spins by itself; hold to wind up, let go to ram. */
public class BumperBlobs extends MiniGame {
    final float[] x = new float[4], y = new float[4], vx = new float[4], vy = new float[4], a = new float[4], spin = new float[4],
            fall = new float[4], want = new float[4];
    float r0, r;

    protected void init() {
        heats = 3;
        limit = 40;
        startHeat();
    }

    protected void startHeat() {
        r0 = r = Math.min(aw, ah) / 2;
        float turn = rr(0, 6.283f);
        for (int i = 0; i < n; i++) {
            float q = i * 6.283f / n + turn;
            vx[i] = vy[i] = fall[i] = 0;
            x[i] = cx + cos(q) * r * 0.62f;
            y[i] = cy + sin(q) * r * 0.62f;
            a[i] = q + 3.14f;
            spin[i] = 1;
        }
    }

    protected void release(int i) {
        float p = 250 + 600 * Math.min(1, heldFor[i] / 0.8f);
        vx[i] += cos(a[i]) * p;
        vy[i] += sin(a[i]) * p;
        spin[i] = -spin[i];
        snd(Sfx.WHOOSH);
    }

    protected void bot(int i, float dt) {
        if (held[i]) {
            if (heldFor[i] > want[i]) btn(i, false);
            return;
        }
        bt[i] -= dt;
        if (bt[i] > 0) return;
        float goal;
        boolean edge = dist(x[i], y[i], cx, cy) > r * 0.68f;
        if (edge) goal = ang(cx - x[i], cy - y[i]);
        else {
            int b = -1;
            float bd = 1e9f;
            for (int j = 0; j < n; j++) if (j != i && !out[j]) {
                float d = dist(x[i], y[i], x[j], y[j]);
                if (d < bd) { bd = d; b = j; }
            }
            if (b < 0) return;
            goal = ang(x[b] + vx[b] * 0.2f - x[i], y[b] + vy[b] * 0.2f - y[i]);
        }
        if (Math.abs(adiff(a[i], goal)) < 0.12f + (1 - sk[i]) * 0.4f) {
            btn(i, true);
            // Glide length is speed / 1.9; clever robots stop short of the edge.
            float room = -1, dx = x[i] - cx, dy = y[i] - cy, k = dx * cos(a[i]) + dy * sin(a[i]);
            room = -k + (float) Math.sqrt(Math.max(0, k * k + r * r - dx * dx - dy * dy)) - 34 + err(i, 130);
            want[i] = clamp((room * 1.9f - 250) / 600 * 0.8f, 0.02f, rr(0.2f, 0.8f));
            bt[i] = rr(0.3f, 1.5f - sk[i] * 0.8f);
        }
    }

    protected void update(float dt) {
        r = r0 * (1 - 0.74f * clamp((t - 4) / 28, 0, 1));
        for (int i = 0; i < n; i++) {
            if (out[i]) {
                fall[i] = Math.min(1, fall[i] + dt * 1.6f);
                continue;
            }
            if (!held[i]) a[i] += spin[i] * 2.7f * dt;
            float f = (float) Math.exp(-1.9f * dt);
            vx[i] *= f;
            vy[i] *= f;
            x[i] += vx[i] * dt;
            y[i] += vy[i] * dt;
            for (int j = 0; j < i; j++) {
                if (out[j]) continue;
                float d = dist(x[i], y[i], x[j], y[j]);
                if (d < 64 && d > 0.1f) {
                    float nx = (x[i] - x[j]) / d, ny = (y[i] - y[j]) / d, o = (64 - d) / 2;
                    x[i] += nx * o; y[i] += ny * o; x[j] -= nx * o; y[j] -= ny * o;
                    float rel = (vx[i] - vx[j]) * nx + (vy[i] - vy[j]) * ny;
                    if (rel < 0) {
                        float k = -rel * 1.16f;
                        vx[i] += nx * k; vy[i] += ny * k; vx[j] -= nx * k; vy[j] -= ny * k;
                        if (k > 120) {
                            snd(Sfx.BOING);
                            fx.burst((x[i] + x[j]) / 2, (y[i] + y[j]) / 2, WHITE, 8, 260);
                            fx.shake = Math.min(12, k / 60);
                        }
                    }
                }
            }
        }
        for (int i = 0; i < n; i++) if (!out[i] && dist(x[i], y[i], cx, cy) > r + 8) {
            snd(Sfx.SPLASH);
            kill(i, x[i], y[i]);
        }
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF1F7FB8);
        for (int k = 0; k < 9; k++) {
            float yy = k * 90 + 20 * sin(time + k);
            arc(c, 90 + k * 173 % W, yy, 60, 200, 140, 7, 0x33FFFFFF);
            arc(c, 700 + k * 211 % W, yy + 40, 60, 200, 140, 7, 0x33FFFFFF);
        }
        circ(c, cx, cy + 16, r + 12, 0xFF125A88);
        circ(c, cx, cy, r + 12, 0xFFFFFFFF);
        circ(c, cx, cy, r, 0xFFD3F3FF);
        ring(c, cx, cy, r * 0.6f, 6, 0xFFB4E4F7);
        ring(c, cx, cy, r * 0.2f, 6, 0xFFB4E4F7);
        for (int i = 0; i < n; i++) {
            if (fall[i] >= 1) continue;
            float s = 32 * (1 - fall[i]);
            if (!out[i]) {
                float ch = held[i] ? Math.min(1, heldFor[i] / 0.8f) : 0;
                shadow(c, x[i], y[i] + 30, 32);
                float al = 60 + ch * 46;
                line(c, x[i] + cos(a[i]) * 40, y[i] + sin(a[i]) * 40, x[i] + cos(a[i]) * al, y[i] + sin(a[i]) * al, 12, INK);
                arrow(c, x[i] + cos(a[i]) * al, y[i] + sin(a[i]) * al, 20, a[i], INK);
                arrow(c, x[i] + cos(a[i]) * al, y[i] + sin(a[i]) * al, 12, a[i], mix(COL[i], WHITE, ch));
                s += held[i] ? sin(time * 50) * 2 * ch : 0;
            }
            critter(c, i, x[i], y[i], s, cos(a[i]), sin(a[i]), out[i] ? DIZZY : held[i] ? ANGRY : CALM);
        }
    }
}
