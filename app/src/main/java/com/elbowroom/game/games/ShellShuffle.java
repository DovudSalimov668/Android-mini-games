package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Follow the acorn. Everybody watches the same shuffle; only quick eyes get full points. */
public class ShellShuffle extends PadGame {
    int cups = 3, round, ball, swaps, a = -1, b, order;
    /** 0 showing, 1 shuffling, 2 choosing, 3 reveal. */
    int st;
    float clock, mv, speed;
    final float[] pos = new float[5];
    final int[] pick = {-1, -1, -1, -1};
    final float[] think = new float[4];

    protected void init() {
        limit = 90;
        paper = 0xFFE9E1FF;
        desk = 0xFF5A3D9A;
        fresh();
    }

    void fresh() {
        round++;
        cups = Math.min(5, 2 + (round + 1) / 2 + (round > 1 ? 1 : 0));
        ball = ri(cups);
        for (int k = 0; k < cups; k++) pos[k] = k;
        for (int i = 0; i < n; i++) pick[i] = -1;
        swaps = 4 + round * 2;
        speed = 2.1f + round * 0.55f;
        st = 0;
        clock = 1.3f;
        a = -1;
        order = 0;
    }

    float px0(float k) { return L + (R - L) * (k + 0.5f) / cups; }

    @Override
    protected void down(int i, float x, float y) {
        if (st != 2 || pick[i] >= 0) return;
        float w = (R - L) / cups;
        for (int k = 0; k < cups; k++) if (Math.abs(px0(pos[k]) - x) < w / 2) {
            pick[i] = k;
            think[i] = k == ball ? order++ : -1;
            snd(Sfx.TAP);
            return;
        }
    }

    protected void bot(int i, float dt) {
        if (st != 2 || pick[i] >= 0) return;
        bt[i] -= dt;
        if (bt[i] > 0) return;
        int k = chance(0.35f + sk[i] * 0.6f - round * 0.03f) ? ball : ri(cups);
        down(i, px0(pos[k]), 180);
    }

    protected void update(float dt) {
        clock -= dt;
        if (st == 0) {
            if (clock <= 0) st = 1;
        } else if (st == 1) {
            if (a < 0) {
                if (swaps-- <= 0) {
                    st = 2;
                    clock = 4;
                    for (int i = 0; i < n; i++) bt[i] = rr(0.4f, 1.2f) + (1 - sk[i]) * rr(0, 1.5f);
                    return;
                }
                a = ri(cups);
                do b = ri(cups); while (b == a);
                if (chance(0.45f)) a = ball != b ? ball : a;
                mv = 0;
                from = pos[a];
                to = pos[b];
                snd(Sfx.WHOOSH);
            }
            mv += dt * speed;
            float q = Math.min(1, mv), e = q * q * (3 - 2 * q);
            pos[a] = from + (to - from) * e;
            pos[b] = to + (from - to) * e;
            if (mv >= 1) {
                pos[a] = to;
                pos[b] = from;
                a = -1;
            }
        } else if (st == 2) {
            boolean all = true;
            for (int i = 0; i < n; i++) all &= pick[i] >= 0;
            if (all || clock <= 0) {
                st = 3;
                clock = 1.9f;
                for (int i = 0; i < n; i++) if (pick[i] == ball) {
                    int p = Math.max(1, 3 - (int) think[i]);
                    point(i, p, px0(pos[ball]), 80, "+" + p);
                    pop(i, px0(pos[ball]), 220, COL[i], 12);
                }
            }
        } else if (clock <= 0) {
            if (round >= 6) finish();
            else fresh();
        }
    }

    float from, to;

    @Override
    protected int mood(int i) {
        return st == 3 ? pick[i] == ball ? HAPPY : DIZZY : CALM;
    }

    protected void panel(Canvas c, int i) {
        box(c, L, 246, R, 270, 8, 0xFFA98BE0);
        text(c, st == 0 ? "WATCH THE ACORN" : st == 1 ? "FOLLOW IT" : st == 2 ? pick[i] >= 0 ? "LOCKED IN" : "TAP A CUP!" : pick[i] == ball ? "SHARP EYES" : "NOPE", MX, 302, 28, INK);
        float s = Math.min(1, 3.6f / cups);
        for (int pass = 0; pass < 2; pass++) for (int k = 0; k < cups; k++) {
            boolean front = a >= 0 && k == a;
            if (front != (pass == 1)) continue;
            float x = px0(pos[k]), y = 172, z = 0;
            if (a >= 0 && (k == a || k == b)) z = sin(Math.min(1, mv) * 3.14f) * (k == a ? -22 : 16);
            float up = k == ball ? st == 0 ? Math.min(1, clock * 3) * 74 : st == 3 ? 74 : 0 : st == 3 && k == pick[i] ? 74 : 0;
            if (k == ball && up > 4) {
                circ(c, x, 232, 19, INK);
                circ(c, x, 232, 15, 0xFFC98A4B);
                pie(c, x, 228, 19, 180, 180, 0xFF7A5230);
            }
            float w = 54 * s;
            y += -z * 0.5f - up;
            float[] p = {x - w * 0.72f, y - 62 * s, x + w * 0.72f, y - 62 * s, x + w, y + 72, x - w, y + 72};
            opoly(c, pick[i] == k ? GOLD : COL[i], 9, p, 4);
            line(c, x - w * 0.88f, y + 34, x + w * 0.88f, y + 34, 9, WHITE);
        }
    }
}
