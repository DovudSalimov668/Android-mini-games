package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Rub circles to spin the washing machine. Mind the arrow, it changes direction. */
public class SpinCycle extends PadGame {
    final float[] last = new float[4], rot = new float[4], vel = new float[4], ba = new float[4], lag = new float[4];
    final boolean[] on = new boolean[4];
    float dir = 1, flip0 = 4, warn;
    static final float CX = 356, CY = 172;

    protected void init() {
        limit = 24;
        paper = 0xFFE6F3FA;
        desk = 0xFF3A6EA5;
    }

    void turn(int i, float d) {
        d *= dir;
        if (Math.abs(d) > 1.2f) return;
        score[i] = Math.max(0, score[i] + (d > 0 ? d : d * 0.7f) / 6.2832f);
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
                snd(Sfx.BELL);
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

    protected void panel(Canvas c, int i) {
        float sh = vel[i] > 0.1f ? sin(time * 70) * 2.5f : 0, x = CX + sh;
        obox(c, x - 168, 12, x + 168, 328, 22, WHITE);
        circ(c, x + 142, 34, 9, COL[i]);
        box(c, x - 156, 24, x - 100, 42, 6, 0xFFD5DEE8);
        dot(c, x, CY + 6, 138, 0xFFC3D0DC);
        circ(c, x, CY + 6, 118, INK);
        circ(c, x, CY + 6, 113, 0xFF5EB6EA);
        int[] sock = {0xFFFF6B8A, 0xFFFFD23F, 0xFF7CF29A, 0xFFB98CFF};
        for (int k = 0; k < 4; k++) {
            float a = rot[i] * 0.8f + k * 1.5708f;
            dot(c, x + cos(a) * 66, CY + 6 + sin(a) * 66, 24, sock[k]);
            circ(c, x + cos(a) * 66, CY + 6 + sin(a) * 66, 9, WHITE);
        }
        for (int k = 0; k < 7; k++) circ(c, x + cos(k + rot[i]) * (30 + k * 10), CY + 6 + sin(k + rot[i]) * (30 + k * 10), 7, 0x99FFFFFF);
        boolean bl = warn > 0 && (int) (warn * 12) % 2 == 0;
        int col = bl ? 0xFFFF5D5D : WHITE;
        float s = dir > 0 ? 0 : 180;
        arc(c, x, CY + 6, 128, 200 + s, 110, 11, INK);
        arc(c, x, CY + 6, 128, 200 + s, 110, 6, col);
        float ea = (dir > 0 ? 310 : 20) * 0.01745f;
        arrow(c, x + cos(ea) * 128, CY + 6 + sin(ea) * 128, 22, ea + dir * 1.5708f, INK);
        arrow(c, x + cos(ea) * 128, CY + 6 + sin(ea) * 128, 14, ea + dir * 1.5708f, col);
    }
}
