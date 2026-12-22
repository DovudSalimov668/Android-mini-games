package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Magnetic dogs. Hold to pull everything close, bones and bombs alike. */
public class MagnetMutts extends MiniGame {
    static final int M = 16;
    final float[] x = new float[M], y = new float[M], vx = new float[M], vy = new float[M], in = new float[M], rot = new float[M], roam = new float[M];
    /** 0 bone, 1 golden bone, 2 bomb. */
    final int[] k = new int[M];
    final float[] mx = new float[4], my = new float[4], bat = {1, 1, 1, 1}, stun = new float[4], chew = new float[4];

    protected void init() {
        limit = 42;
        for (int i = 0; i < n; i++) {
            mx[i] = spawnX(i, 0.86f);
            my[i] = spawnY(i, 0.74f);
        }
        for (int j = 0; j < M; j++) {
            spawn(j);
            in[j] = j * 0.16f;
        }
    }

    void spawn(int j) {
        float a = rr(0, 6.28f), v = rr(60, 190);
        x[j] = cx + rr(-40, 40);
        y[j] = cy + rr(-40, 40);
        vx[j] = cos(a) * v;
        vy[j] = sin(a) * v;
        in[j] = rr(0.4f, 1.6f);
        float q = rnd.nextFloat();
        k[j] = q < 0.6f ? 0 : q < 0.74f ? 1 : 2;
        rot[j] = a * 57;
        roam[j] = a;
    }

    protected void bot(int i, float dt) {
        bt[i] -= dt;
        if (bt[i] > 0) return;
        bt[i] = 0.05f + (1 - sk[i]) * 0.3f;
        float v = 0;
        for (int j = 0; j < M; j++) {
            if (in[j] > 0) continue;
            // Look a moment ahead: things already flying toward us count as closer.
            float d = dist(x[j] + vx[j] * 0.2f, y[j] + vy[j] * 0.2f, mx[i], my[i]), w = k[j] == 2 ? -3.6f : k[j] == 1 ? 3 : 1;
            v += d < 210 ? w * (1.3f - d / 210) * 2 : d < 560 ? w * 0.12f * (1.3f - d / 560) : 0;
        }
        boolean pull = v + err(i, 1.5f) > 0.1f;
        btn(i, stun[i] <= 0 && pull && (bat[i] > 0.3f || held[i] && bat[i] > 0.04f));
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) {
            stun[i] -= dt;
            chew[i] -= dt;
            boolean on = held[i] && stun[i] <= 0 && bat[i] > 0;
            bat[i] = clamp(bat[i] + (on ? -0.36f : 0.3f) * dt, 0, 1);
            if (on && bat[i] <= 0) stun[i] = 0.7f;
        }
        for (int j = 0; j < M; j++) {
            if (in[j] > 0) {
                in[j] -= dt;
                continue;
            }
            for (int i = 0; i < n; i++) {
                float d = Math.max(50, dist(x[j], y[j], mx[i], my[i]));
                if (held[i] && stun[i] <= 0 && bat[i] > 0) {
                    float f = 5.2e7f / (d * d + 14000) * dt;
                    vx[j] += (mx[i] - x[j]) / d * f;
                    vy[j] += (my[i] - y[j]) / d * f;
                }
                if (d < 58) {
                    if (k[j] == 2) {
                        gain(i, -3, mx[i], my[i] - 60);
                        stun[i] = 1.4f;
                        snd(Sfx.BOOM);
                        fx.burst(mx[i], my[i], 0xFFFFB02E, 26, 480);
                        fx.shake = 14;
                    } else {
                        gain(i, k[j] == 1 ? 3 : 1, mx[i], my[i] - 60);
                        snd(Sfx.CHOMP);
                        chew[i] = 0.3f;
                    }
                    spawn(j);
                    break;
                }
            }
            // Thick air: let go of the magnet and everything soon hangs still, drifting lazily.
            roam[j] += rr(-3, 3) * dt;
            float f = (float) Math.exp(-3 * dt);
            vx[j] = (vx[j] + cos(roam[j]) * 190 * dt) * f;
            vy[j] = (vy[j] + sin(roam[j]) * 190 * dt) * f;
            x[j] += vx[j] * dt;
            y[j] += vy[j] * dt;
            rot[j] += vx[j] * dt;
            if (x[j] < ax + 40 || x[j] > ax + aw - 40 || y[j] < ay + 40 || y[j] > ay + ah - 40) roam[j] = ang(cx - x[j], cy - y[j]);
            if (x[j] < ax + 18 && vx[j] < 0 || x[j] > ax + aw - 18 && vx[j] > 0) vx[j] = -vx[j] * 0.8f;
            if (y[j] < ay + 18 && vy[j] < 0 || y[j] > ay + ah - 18 && vy[j] > 0) vy[j] = -vy[j] * 0.8f;
            x[j] = clamp(x[j], ax + 16, ax + aw - 16);
            y[j] = clamp(y[j], ay + 16, ay + ah - 16);
        }
    }

    public void draw(Canvas c) {
        bg(c, W, H, 0xFF5CA8A0);
        obox(c, ax, ay, ax + aw, ay + ah, 30, 0xFF8FD8C6);
        dots(c, W, H, 110, 8, 0x18000000);
        circ(c, cx, cy, 78, 0xFF5CA8A0);
        circ(c, cx, cy, 62, 0xFF3E7D78);
        for (int i = 0; i < n; i++) {
            boolean on = held[i] && stun[i] <= 0 && bat[i] > 0;
            if (on) for (int q = 0; q < 3; q++) {
                float r = 230 - (time * 190 + q * 76) % 230 + 40;
                ring(c, mx[i], my[i], r, 5, alpha(COL[i], 0.5f * (1 - r / 290)));
            }
        }
        for (int j = 0; j < M; j++) {
            if (in[j] > 0) continue;
            if (k[j] == 2) {
                dot(c, x[j], y[j], 17, 0xFF3A2D52);
                line(c, x[j] + 8, y[j] - 14, x[j] + 16, y[j] - 25, 5, INK);
                circ(c, x[j] + 17, y[j] - 27, 5 + sin(time * 20) * 2, 0xFFFFB02E);
                circ(c, x[j] - 6, y[j] - 5, 4, 0xFF7A6C94);
            } else {
                c.save();
                c.rotate(rot[j], x[j], y[j]);
                for (int p = 0; p < 2; p++) {
                    float g = p == 0 ? 3.5f : 0;
                    int col = p == 0 ? INK : k[j] == 1 ? GOLD : WHITE;
                    box(c, x[j] - 13 - g, y[j] - 5 - g, x[j] + 13 + g, y[j] + 5 + g, 4, col);
                    for (int s = -1; s <= 1; s += 2) for (int u = -1; u <= 1; u += 2) circ(c, x[j] + s * 14, y[j] + u * 6, 7 + g, col);
                }
                c.restore();
            }
        }
        for (int i = 0; i < n; i++) {
            for (int s = -1; s <= 1; s += 2) {
                line(c, mx[i] + s * 40, my[i] - 26, mx[i] + s * 48, my[i] + 14, 30, INK);
                line(c, mx[i] + s * 40, my[i] - 26, mx[i] + s * 48, my[i] + 14, 21, DARK[i]);
            }
            float b = chew[i] > 0 ? sin(time * 40) * 4 : 0;
            critter(c, i, mx[i], my[i] + b, 43, clamp((cx - mx[i]) / 200, -1, 1), clamp((cy - my[i]) / 200, -1, 1), stun[i] > 0 ? DIZZY : held[i] ? ANGRY : CALM);
            obox(c, mx[i] - 44, my[i] + 56, mx[i] + 44, my[i] + 66, 5, 0xFF2F5C58);
            box(c, mx[i] - 44, my[i] + 56, mx[i] - 44 + 88 * bat[i], my[i] + 66, 5, bat[i] < 0.25f ? 0xFFFF5D5D : GOLD);
        }
    }
}
