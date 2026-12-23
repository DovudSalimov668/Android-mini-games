package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Follow the acorn. Everybody watches the same shuffle; only quick eyes get full points. The last round counts double. */
public class ShellShuffle extends PadGame {
    int cups = 3, round, ball, swaps, a = -1, b, order;
    /** 0 showing, 1 shuffling, 2 choosing, 3 reveal. */
    int st;
    float clock, mv, speed;
    final float[] pos = new float[5];
    final int[] pick = {-1, -1, -1, -1};
    final float[] think = new float[4];

    protected void init() {
        theme = Scene.STAGE;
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
                snd(Sfx.SLIDE);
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
                    int p = Math.max(1, 3 - (int) think[i]) * (round >= 6 ? 2 : 1);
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

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -90, 1100, 430, 0, 0xFF5A2F8F, 0xFF8A4FC0);
        for (int k = -14; k < 23; k++) gbox(c, 90 + k * 44, -90, 112 + k * 44, 236, 0, 0xFF7A3FB8, 0xFF9F5FE0);
        glow(c, MX, 110, 250, 0x66FFF0C0);
        gbox(c, -500, 224, 1100, 262, 0, 0xFF3FA878, 0xFF2F8F63);
        gbox(c, -500, 262, 1100, 276, 0, 0xFFE8C46A, 0xFFB98A2E);
        gbox(c, -500, 276, 1100, 430, 0, 0xFF9A3F5A, 0xFF6A2540);
    }

    static void acorn(Canvas c, float x, float y) {
        glow(c, x, y, 44, 0xAAFFF0A0);
        dot(c, x, y + 2, 16, 0xFFD9964F);
        pie(c, x, y - 2, 22, 180, 180, edge(0xFF7A5230));
        pie(c, x, y - 3, 18, 180, 180, 0xFF8F6238);
        for (int k = -1; k <= 1; k++) line(c, x + k * 9, y - 15 + Math.abs(k) * 3, x + k * 9, y - 5, 2.4f, 0xFF6A4524);
        line(c, x, y - 19, x + 3, y - 27, 5, 0xFF5A3A1E);
        for (int s = -1; s <= 1; s += 2) circ(c, x + s * 5, y + 4, 2.6f, INK);
    }

    protected void panel(Canvas c, int i) {
        String s0 = st == 0 ? "WATCH THE ACORN" : st == 1 ? "FOLLOW IT" : st == 2 ? pick[i] >= 0 ? "LOCKED IN" : "TAP A CUP!" : pick[i] == ball ? "SHARP EYES" : "NOPE";
        otext(c, s0, MX, 306, 30, st == 2 && pick[i] < 0 ? GOLD : WHITE);
        if (round >= 6) otext(c, "x2", R - 30, 40, 40, GOLD);
        float s = Math.min(1, 3.6f / cups);
        for (int pass = 0; pass < 2; pass++) for (int k = 0; k < cups; k++) {
            boolean front = a >= 0 && k == a;
            if (front != (pass == 1)) continue;
            float x = px0(pos[k]), y = 172, z = 0;
            if (a >= 0 && (k == a || k == b)) z = sin(Math.min(1, mv) * 3.14f) * (k == a ? -22 : 16);
            float up = k == ball ? st == 0 ? Math.min(1, clock * 3) * 74 : st == 3 ? 74 : 0 : st == 3 && k == pick[i] ? 74 : 0;
            float w = 54 * s, lean = a >= 0 && (k == a || k == b) ? (k == a ? 1 : -1) * Math.signum(to - from) * sin(Math.min(1, mv) * 3.14f) * 9 : 0;
            shadow(c, x, 246 - z * 0.5f, w * 1.1f);
            if (k == ball && up > 4) acorn(c, x, 230);
            y += -z * 0.5f - up;
            int col = pick[i] == k ? GOLD : COL[i];
            c.save();
            c.rotate(lean, x, y + 70);
            oval(c, x, y + 72, w + 4, 11, edge(col));
            float[] p = {x - w * 0.7f, y - 58 * s, x + w * 0.7f, y - 58 * s, x + w, y + 72, x - w, y + 72};
            opoly(c, col, 9, p, 4);
            oval(c, x, y + 72, w, 8, shade(col, 0.2f));
            gpoly(c, light(col, 0.15f), col, p, 4);
            poly(c, 0x44FFFFFF, x - w * 0.58f, y - 54 * s, x - w * 0.3f, y - 54 * s, x - w * 0.5f, y + 70, x - w * 0.86f, y + 70);
            poly(c, 0x22000000, x + w * 0.4f, y - 54 * s, x + w * 0.68f, y - 54 * s, x + w * 0.97f, y + 70, x + w * 0.56f, y + 70);
            line(c, x - w * 0.86f, y + 30, x + w * 0.86f, y + 30, 9, WHITE);
            oval(c, x, y - 58 * s, w * 0.7f + 3, 9, edge(col));
            oval(c, x, y - 58 * s, w * 0.7f, 6.5f, light(col, 0.3f));
            c.restore();
        }
    }
}
