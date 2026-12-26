package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Hop over the sweeping beam. Jump at the very last moment for style: three in a row mends a heart. */
public class LighthouseLeap extends MiniGame {
    final float[] q = new float[4], air = new float[4], safe = new float[4], flash = new float[4];
    final int[] style = new int[4];
    float b1, b2, dir = 1, flipAt = 9, warn, rx, ry;
    static final float JUMP = 0.62f;

    protected void init() {
        hearts(3);
        limit = 60;
        rx = aw * 0.40f;
        ry = ah * 0.34f;
        for (int i = 0; i < n; i++) {
            q[i] = ang((i == 0 || i == 3 ? -1 : 1) * 0.75f, (i == 0 || i == 2 ? 1 : -1) * 0.7f);
            air[i] = -1;
        }
        b1 = 0.1f;
        b2 = 0.1f + 3.14f;
    }

    float speed() { return 1.6f + t * 0.1f; }

    protected void press(int i) {
        if (air[i] < 0) {
            air[i] = 0;
            snd(Sfx.JUMP);
        }
    }

    protected void bot(int i, float dt) {
        if (air[i] >= 0 || warn > 0.15f) return;
        float d = adiff(q[i], b1) * dir;
        if (d < 0) d += 6.283f;
        if (t > 14) {
            float e = adiff(q[i], b2) * dir;
            if (e < 0) e += 6.283f;
            d = Math.min(d, e);
        }
        if (bt[i] > 1) bt[i] = JUMP * 0.36f + err(i, 0.22f);
        if (d / speed() < bt[i]) {
            botTap(i);
            bt[i] = 9;
        }
    }

    protected void update(float dt) {
        if (warn > 0) {
            warn -= dt;
            if (warn <= 0) dir = -dir;
        } else {
            float o1 = b1, o2 = b2, s = speed() * dir * dt;
            b1 += s;
            b2 += s;
            for (int i = 0; i < n; i++) {
                if (out[i]) continue;
                boolean hit = cross(o1, b1, q[i]) || t > 14 && cross(o2, b2, q[i]);
                if (!hit || safe[i] > 0) continue;
                float z = air[i] < 0 ? 0 : sin(air[i] / JUMP * 3.14f);
                if (z < 0.42f) {
                    safe[i] = 0.9f;
                    style[i] = 0;
                    snd(Sfx.ZAP);
                    hurt(i, px(i), py(i));
                } else {
                    fx.puff(px(i), py(i), 0xCCFFF3B0);
                    if (air[i] < JUMP * 0.36f) {
                        style[i]++;
                        flash[i] = 1;
                        fx.say(px(i), py(i) - 90, style[i] >= 3 ? "WHAT STYLE!" : "CLOSE!", 26, GOLD);
                        snd(style[i] >= 3 ? Sfx.POWER : Sfx.BELL);
                        if (style[i] >= 3) {
                            style[i] = 0;
                            lives[i] = Math.min(4, lives[i] + 1);
                            fx.stars(px(i), py(i) - 40, 0xFFFF7F92, 9);
                        }
                    } else style[i] = 0;
                }
            }
            if (t > flipAt) {
                flipAt = t + rr(4, 8);
                warn = 0.7f;
                snd(Sfx.TICK);
            }
        }
        for (int i = 0; i < n; i++) {
            safe[i] -= dt;
            flash[i] = Math.max(0, flash[i] - dt * 2);
            if (air[i] >= 0) {
                air[i] += dt;
                if (air[i] > JUMP) {
                    air[i] = -1;
                    fx.puff(px(i) - 16, py(i) + 26, 0x99FFFFFF);
                    fx.puff(px(i) + 16, py(i) + 26, 0x99FFFFFF);
                    snd(Sfx.LAND);
                }
            }
        }
    }

    boolean cross(float from, float to, float at) {
        float u = adiff(from, at), v = adiff(to, at);
        return Math.abs(u) < 1 && (u <= 0 && v > 0 || u >= 0 && v < 0);
    }

    float px(int i) { return cx + cos(q[i]) * rx; }

    float py(int i) { return cy + sin(q[i]) * ry; }

    protected void scenery(Canvas c) {
        bg(c, W, H, 0xFF1B2A66, 0xFF0C1238);
        java.util.Random r = new java.util.Random(4);
        for (int k = 0; k < 90; k++) circ(c, r.nextFloat() * W, r.nextFloat() * H, 0.8f + r.nextFloat() * 1.6f, 0xAAFFFFFF);
        glow(c, W * 0.16f, 70, 190, 0x66BFD0FF);
        circ(c, W * 0.16f, 70, 34, 0xFFF4F1DC);
        circ(c, W * 0.16f + 12, 62, 30, 0xFF1A2860);
        for (int k = 0; k < 90; k++) {
            float x = r.nextFloat() * W, y = 90 + r.nextFloat() * (H - 90), s = 14 + r.nextFloat() * 26;
            arc(c, x, y, s, 210, 120, 4, k % 2 == 0 ? 0x333FA0FF : 0x22FFFFFF);
        }
        Scene.water(c, W, H, 0.13f);
        glow(c, cx, cy + 20, rx * 0.95f, 0x66000820);
        Scene.rock(c, cx - 60, cy + 66, 1.5f, 0xFF6A6890);
        Scene.rock(c, cx + 64, cy + 60, 1.6f, 0xFF5E5C86);
        Scene.rock(c, cx, cy + 84, 1.9f, 0xFF74729C);
        for (int i = 0; i < n; i++) {
            float x = px(i), y = py(i) + 30;
            glow(c, x, y + 22, 100, 0x88000820);
            oval(c, x, y + 17, 68, 30, edge(COL[i]));
            oval(c, x, y + 14, 63, 26, DARK[i]);
            oval(c, x, y, 66, 28, edge(COL[i]));
            oval(c, x, y, 61, 24, LIGHT[i]);
            oval(c, x - 10, y - 5, 34, 10, 0x66FFFFFF);
        }
    }

    void beam(Canvas c, float a) {
        float l = Math.max(W, H);
        boolean w = warn > 0 && (int) (warn * 12) % 2 == 0;
        int col = w ? 0xFFFF5D73 : 0xFFFFF0A0;
        for (int k = 0; k < 3; k++) line(c, cx, cy - 20, cx + cos(a) * l, cy + sin(a) * l, 112 - k * 36, alpha(col, 0.12f + k * 0.1f));
        line(c, cx, cy - 20, cx + cos(a) * l, cy + sin(a) * l, 14, 0xDDFFFFFF);
    }

    public void draw(Canvas c) {
        beam(c, b1);
        if (t > 14) beam(c, b2);
        for (int i = 0; i < n; i++) if (cy > py(i)) hero(c, i);
        // the lighthouse stands in front of the far players
        obox(c, cx - 40, cy - 30, cx + 40, cy + 66, 10, 0xFFF6F2FA);
        for (int k = 0; k < 2; k++) gbox(c, cx - 40, cy - 6 + k * 36, cx + 40, cy + 12 + k * 36, 0, 0xFFFF7F8F, 0xFFC93A52);
        obox(c, cx - 50, cy - 46, cx + 50, cy - 26, 8, 0xFF5A4B7C);
        glow(c, cx, cy - 62, 150, warn > 0 ? 0xCCFF6B7E : 0xCCFFF3B0);
        obox(c, cx - 27, cy - 88, cx + 27, cy - 44, 12, warn > 0 ? 0xFFFF8A9A : 0xFFFFF3B0);
        float[] roof = {cx - 42, cy - 84, cx, cy - 124, cx + 42, cy - 84};
        opoly(c, 0xFFE8475F, 7, roof, 3);
        gpoly(c, 0xFFFF8A9A, 0xFFB52C49, roof, 3);
        if (warn > 0) otext(c, "!", cx, cy - 150, 70, 0xFFFF5D73);
        for (int i = 0; i < n; i++) if (cy <= py(i)) hero(c, i);
    }

    void hero(Canvas c, int i) {
        float x = px(i), y = py(i);
        if (out[i]) {
            critter(c, i, x, y + 6, 26, 0, 0, DIZZY);
            return;
        }
        float z = air[i] < 0 ? 0 : sin(air[i] / JUMP * 3.14f), v = air[i] < 0 ? 0 : cos(air[i] / JUMP * 3.14f);
        shadow(c, x, y + 30, 34 - z * 12);
        if (safe[i] > 0 && (int) (safe[i] * 14) % 2 == 0) return;
        if (flash[i] > 0) glow(c, x, y - z * 66, 90, alpha(GOLD, flash[i]));
        float idle = air[i] < 0 ? sin(time * 4 + i) * 0.03f : 0;
        critter(c, i, x, y - z * 68, 34, 0, z > 0 ? 0.6f : 0, z > 0.2f ? HAPPY : safe[i] > 0 ? SCARED : CALM, 1 - Math.abs(v) * 0.14f * z + idle, 1 + Math.abs(v) * 0.16f * z - idle, 0);
        for (int k = 0; k < style[i]; k++) star(c, x - 14 + k * 28, y + 58, 10, 0, GOLD);
    }
}
