package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Rub circles to spin the washing machine. Mind the arrow, it changes direction. Keep going for turbo foam. */
public class SpinCycle extends PadGame {
    final float[] last = new float[4], rot = new float[4], vel = new float[4], ba = new float[4], lag = new float[4];
    final boolean[] on = new boolean[4];
    /** Foam builds up while the drum turns the right way; when full, every turn counts double. */
    final float[] foam = new float[4];
    float dir = 1, flip0 = 4, warn;
    static final float CX = 356, CY = 172;

    protected void init() {
        theme = Scene.ROOM;
        limit = 27;
        paper = 0xFFE6F3FA;
        desk = 0xFF3A6EA5;
    }

    void turn(int i, float d) {
        d *= dir;
        if (Math.abs(d) > 1.2f) return;
        boolean full = foam[i] >= 1;
        foam[i] = clamp(foam[i] + (d > 0 ? d * 0.011f : d * 0.12f), 0, 1);
        if (foam[i] >= 1 && !full) {
            fx.say(worldX(i, CX), worldY(i, 60), "TURBO!", 40, GOLD);
            snd(Sfx.POWER);
        }
        score[i] = Math.max(0, score[i] + (d > 0 ? foam[i] >= 1 ? d * 2 : d : d * 0.7f) / 6.2832f);
        rot[i] += d * dir;
        vel[i] = d;
    }

    @Override
    protected void down(int i, float x, float y) {
        last[i] = ang(x - CX, y - CY);
        on[i] = true;
    }

    @Override
    protected void move(int i, float x, float y) {
        if (dist(x, y, CX, CY) < 22) {
            on[i] = false;
            return;
        }
        float a = ang(x - CX, y - CY);
        if (on[i]) turn(i, adiff(a, last[i]));
        last[i] = a;
        on[i] = true;
    }

    protected void bot(int i, float dt) {
        lag[i] -= dt;
        float d = lag[i] > 0 ? -dir : dir;
        ba[i] = d * (8 + sk[i] * 8 + sin(t * 3 + i) * 2.5f) * dt;
        turn(i, ba[i]);
    }

    protected void update(float dt) {
        if (warn > 0) {
            warn -= dt;
            if (warn <= 0) {
                dir = -dir;
                flip0 = rr(2.5f, 5);
                snd(Sfx.WHISTLE);
                for (int i = 0; i < n; i++) lag[i] = 0.12f + (1 - sk[i]) * 0.5f;
            }
        } else {
            flip0 -= dt;
            if (flip0 <= 0) {
                warn = 0.7f;
                snd(Sfx.TICK);
            }
        }
        for (int i = 0; i < n; i++) {
            vel[i] *= 0.9f;
            if (vel[i] < 0.03f) foam[i] = Math.max(0, foam[i] - dt * 0.4f);
            if (foam[i] >= 1 && chance(0.3f)) fx.puff(worldX(i, CX + rr(-150, 150)), worldY(i, 30), WHITE);
            if (vel[i] > 0.05f && chance(0.25f)) pop(i, CX + rr(-90, 90), CY + rr(-90, 90), 0xFFBFE9FF, 1);
        }
    }

    @Override
    public String scoreText(int i) {
        int q = Math.round(score[i] * 10);
        return q / 10 + "." + q % 10;
    }

    @Override
    protected int mood(int i) {
        return vel[i] < -0.03f ? DIZZY : vel[i] > 0.1f ? HAPPY : CALM;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        for (float y = -96; y < 430; y += 48) for (float x = -480; x < 1100; x += 48) gbox(c, x + 2, y + 2, x + 46, y + 46, 6, 0xFFDDF2FB, 0xFFBFE2F2);
        gbox(c, -500, 296, 1100, 430, 0, 0xFFB98A5B, 0xFF8A5F38);
        oval(c, CX, 326, 196, 16, 0x55302010);
    }

    protected void panel(Canvas c, int i) {
        boolean full = foam[i] >= 1;
        float sh = vel[i] > 0.1f ? sin(time * 70) * (full ? 4 : 2.5f) : 0, x = CX + sh;
        obox(c, x - 170, 10, x + 170, 326, 24, 0xFFF4F7FC);
        gbox(c, x - 160, 18, x + 160, 48, 12, 0xFFCBD6E6, 0xFFE3EAF6);
        dot(c, x + 140, 33, 11, COL[i]);
        line(c, x + 140, 33, x + 140 + cos(rot[i]) * 8, 33 + sin(rot[i]) * 8, 3, WHITE);
        obox(c, x - 150, 24, x - 40, 42, 7, 0xFF3A3350);
        gbox(c, x - 147, 27, x - 147 + 104 * Math.max(0.05f, foam[i]), 39, 5, full ? 0xFFFFF0A0 : 0xFFBFF0FF, full ? GOLD : 0xFF4FB9F0);
        circ(c, x, CY + 14, 138, edge(0xFFB9C6D8));
        gcirc(c, x, CY + 14, 134, 0xFFE8EFF8, 0xFFA8B6CC);
        circ(c, x, CY + 14, 114, 0xFF26304A);
        gcirc(c, x, CY + 14, 109, 0xFF8FD8FA, 0xFF2F8FD0);
        int[] sock = {0xFFFF6B8A, 0xFFFFD23F, 0xFF7CF29A, 0xFFB98CFF};
        for (int k = 0; k < 4; k++) {
            float a = rot[i] * 0.8f + k * 1.5708f, qx = x + cos(a) * 62, qy = CY + 14 + sin(a) * 62;
            c.save();
            c.rotate(a * 57.3f + 90, qx, qy);
            obox(c, qx - 11, qy - 26, qx + 11, qy + 14, 7, sock[k]);
            obox(c, qx - 11, qy + 2, qx + 27, qy + 22, 9, sock[k]);
            box(c, qx - 10, qy - 25, qx + 10, qy - 17, 3, WHITE);
            c.restore();
        }
        float up = foam[i] * 60;
        for (int k = 0; k < 9; k++) {
            float bx = x - 88 + k * 22, h = 14 + (k * 7 % 5) * 3 + sin(time * 4 + k) * 3;
            if (foam[i] > 0.06f) circ(c, bx, CY + 116 - up * (1 - Math.abs(k - 4) * 0.08f) - Math.abs(k - 4) * 9, h, 0xDDFFFFFF);
        }
        for (int k = 0; k < 8; k++) {
            float d = 26 + k * 10, a = k * 1.3f + rot[i];
            ring(c, x + cos(a) * d, CY + 14 + sin(a) * d, 5 + k % 3 * 2, 2, 0xCCFFFFFF);
        }
        arc(c, x, CY + 14, 98, 200, 70, 9, 0x77FFFFFF);
        boolean bl = warn > 0 && (int) (warn * 12) % 2 == 0;
        int col = bl ? 0xFFFF5D5D : full ? GOLD : 0xFF3FC46A;
        float s = dir > 0 ? 0 : 180, r = 124;
        arc(c, x, CY + 14, r, 200 + s, 110, 14, INK);
        arc(c, x, CY + 14, r, 200 + s, 110, 8, col);
        float ea = (dir > 0 ? 310 : 20) * 0.01745f;
        arrow(c, x + cos(ea) * r, CY + 14 + sin(ea) * r, 27, ea + dir * 1.5708f, INK);
        arrow(c, x + cos(ea) * r, CY + 14 + sin(ea) * r, 18, ea + dir * 1.5708f, col);
    }
}
