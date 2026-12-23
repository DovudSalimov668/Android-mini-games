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
        theme = Scene.MEADOW;
        ground = Scene.GRASS;
        rushes = true;
        limit = 44;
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
                        fx.punch = 0.6f;
                        for (int z = 0; z < 6; z++) fx.smoke(mx[i] + rr(-30, 30), my[i] + rr(-30, 20), 36, 0xCC4A3A55);
                    } else {
                        gain(i, k[j] == 1 ? 3 : 1, mx[i], my[i] - 60);
                        snd(Sfx.CHOMP);
                        chew[i] = 0.3f;
                        if (k[j] == 1) snd(Sfx.BARK);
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

    protected void scenery(Canvas c) {
        super.scenery(c);
        for (int i = 0; i < n; i++) {
            glow(c, mx[i], my[i] + 40, 110, 0x44000000);
            oval(c, mx[i], my[i] + 40, 84, 34, edge(COL[i]));
            oval(c, mx[i], my[i] + 37, 79, 30, DARK[i]);
            oval(c, mx[i], my[i] + 33, 66, 21, light(COL[i], 0.3f));
        }
        oval(c, cx, cy + 6, 96, 78, 0xFF6A4A2A);
        oval(c, cx, cy + 10, 84, 66, 0xFF3F2814);
        oval(c, cx + 6, cy + 18, 60, 44, 0xFF2A180A);
    }

    public void draw(Canvas c) {
        for (int i = 0; i < n; i++) {
            boolean on = held[i] && stun[i] <= 0 && bat[i] > 0;
            if (!on) continue;
            glow(c, mx[i], my[i], 220, alpha(COL[i], 0.35f));
            for (int q = 0; q < 4; q++) {
                float r = 290 - (time * 240 + q * 72) % 290 + 44;
                ring(c, mx[i], my[i], r, 6, alpha(light(COL[i], 0.4f), 0.6f * (1 - r / 340)));
            }
        }
        for (int j = 0; j < M; j++) {
            if (in[j] > 0) continue;
            shadow(c, x[j], y[j] + 15, 19);
            if (k[j] == 2) {
                dot(c, x[j], y[j], 18, 0xFF4A3F68);
                line(c, x[j] + 9, y[j] - 14, x[j] + 17, y[j] - 26, 5, 0xFFC9B28A);
                glow(c, x[j] + 18, y[j] - 28, 24, 0xFFFFB04F);
                star(c, x[j] + 18, y[j] - 28, 7 + sin(time * 20) * 2, time * 8, 0xFFFFE27A);
                for (int s = -1; s <= 1; s += 2) line(c, x[j] + s * 9, y[j] - 5, x[j] + s * 3, y[j] - 1, 3.4f, 0xFFFF6B6B);
            } else {
                int bc = k[j] == 1 ? 0xFFFFD04A : 0xFFFDF6E8;
                if (k[j] == 1) glow(c, x[j], y[j], 46, 0xAAFFE27A);
                c.save();
                c.rotate(rot[j], x[j], y[j]);
                for (int p = 0; p < 3; p++) {
                    float g = p == 0 ? 3.5f : p == 1 ? 0 : -2.5f, o = p == 2 ? -1.5f : 0;
                    int col = p == 0 ? edge(bc) : p == 1 ? shade(bc, 0.14f) : bc;
                    box(c, x[j] - 14 - g, y[j] - 6 - g + o, x[j] + 14 + g, y[j] + 6 + g + o, 4, col);
                    for (int s = -1; s <= 1; s += 2) for (int u = -1; u <= 1; u += 2) circ(c, x[j] + s * 15, y[j] + u * 7 + o, 8 + g, col);
                }
                c.restore();
            }
        }
        for (int i = 0; i < n; i++) {
            float b = chew[i] > 0 ? sin(time * 40) * 0.12f : held[i] ? 0.06f : 0, fl = held[i] && stun[i] <= 0 ? -12 : 0;
            for (int s = -1; s <= 1; s += 2) {
                line(c, mx[i] + s * 41, my[i] - 28, mx[i] + s * (52 - fl * 0.3f), my[i] + 14 + fl, 34, edge(COL[i]));
                line(c, mx[i] + s * 41, my[i] - 28, mx[i] + s * (52 - fl * 0.3f), my[i] + 14 + fl, 26, DARK[i]);
            }
            critter(c, i, mx[i], my[i], 45, clamp((cx - mx[i]) / 200, -1, 1), clamp((cy - my[i]) / 200, -1, 1), stun[i] > 0 ? DIZZY : chew[i] > 0 ? HAPPY : held[i] ? ANGRY : CALM, 1 + b, 1 - b, 0);
            obox(c, mx[i] - 48, my[i] + 60, mx[i] + 48, my[i] + 75, 7, 0xFF2F4A3A);
            gbox(c, mx[i] - 45, my[i] + 62, mx[i] - 45 + 90 * Math.max(0.04f, bat[i]), my[i] + 71, 4, bat[i] < 0.25f ? 0xFFFF9A9A : 0xFFFFF3B0, bat[i] < 0.25f ? 0xFFE83A3A : 0xFFFFB31F);
        }
    }
}
