package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** The other half of the picture is missing. Tap the cells that belong to it. */
public class MirrorGrid extends Quest {
    final int[] size = new int[4], slips = new int[4];
    /** Cells of the given half: 0 empty, 1 or 2 a colour. The mirror half is counted from the line outwards, too. */
    final int[][][] cell = new int[4][6][6];
    final boolean[][][] got = new boolean[4][6][6];
    /** The mirror line lies flat. */
    final boolean[] flat = new boolean[4];
    final float[][][] bad0 = new float[4][6][6];
    static final int[] TINT = {0, 0xFFFF7FA8, 0xFF5FB4FF, 0xFFFFC23F, 0xFF7CDF8A};

    protected void init() {
        theme = Scene.CANDY;
        paper = 0xFFE8E0FF;
        desk = 0xFF5A4A9A;
        begin(85);
    }

    void ask(int i) {
        int g = grade[i], s = g == 0 ? 3 : g == 1 ? 4 : 5, want = g == 0 ? 4 : g == 1 ? 6 : g == 2 ? 9 : 12, col = 1 + ri(4), have = 1;
        size[i] = s;
        flat[i] = g > 0 && right[i] > 1 && chance(0.4f);
        slips[i] = 0;
        for (int q = 0; q < 6; q++) for (int k = 0; k < 6; k++) {
            cell[i][q][k] = 0;
            got[i][q][k] = false;
            bad0[i][q][k] = 0;
        }
        // the shape grows out of the mirror line, so that both halves hang together
        cell[i][ri(s)][0] = col;
        for (int tries = 0; have < want && tries < 900; tries++) {
            int q = ri(s), k = ri(s);
            if (cell[i][q][k] > 0) continue;
            boolean near = k > 0 && cell[i][q][k - 1] > 0 || k < s - 1 && cell[i][q][k + 1] > 0 || q > 0 && cell[i][q - 1][k] > 0 || q < s - 1 && cell[i][q + 1][k] > 0;
            if (!near) continue;
            cell[i][q][k] = g == 3 && chance(0.4f) ? col % 4 + 1 : col;
            have++;
        }
    }

    float unit(int i) {
        return flat[i] ? 296f / (2 * size[i]) : Math.min(46, 276f / size[i]);
    }

    /** Middle of a cell: along is the place on the line, out the distance from it, side -1 for the given half. */
    float px(int i, int along, int out, int side) {
        float u = unit(i);
        return flat[i] ? MX + (along - (size[i] - 1) / 2f) * u : MX + side * (out + 0.5f) * u;
    }

    float py(int i, int along, int out, int side) {
        float u = unit(i);
        return flat[i] ? 172 + side * (out + 0.5f) * u : 176 + (along - (size[i] - 1) / 2f) * u;
    }

    int left(int i) {
        int m = 0;
        for (int q = 0; q < size[i]; q++) for (int k = 0; k < size[i]; k++) if (cell[i][q][k] > 0 && !got[i][q][k]) m++;
        return m;
    }

    @Override
    void touch(int i, float x, float y) {
        float u = unit(i);
        for (int q = 0; q < size[i]; q++) for (int k = 0; k < size[i]; k++) if (in(x, y, px(i, q, k, 1), py(i, q, k, 1), u, u)) {
            if (got[i][q][k]) return;
            if (cell[i][q][k] > 0) {
                got[i][q][k] = true;
                snd(Sfx.N0 + left(i) % 4);
                if (left(i) == 0) win(i, MX, 60);
            } else {
                bad0[i][q][k] = 1;
                snd(Sfx.SPLASH);
                if (++slips[i] == 3) lose(i, Tr.t("LIKE IN A MIRROR"), Tr.t("Count the cells from the line: the same number on both sides."));
            }
            return;
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 0.4f, 1.3f - sk[i] * 0.5f)) return;
        boolean ok = chance(0.86f + 0.13f * sk[i]);
        for (int tries = 0; tries < 200; tries++) {
            int q = ri(size[i]), k = ri(size[i]);
            if (got[i][q][k] || cell[i][q][k] > 0 != ok) continue;
            touch(i, px(i, q, k, 1), py(i, q, k, 1));
            return;
        }
    }

    @Override
    void life(float dt) {
        for (int i = 0; i < n; i++) for (int q = 0; q < 6; q++) for (int k = 0; k < 6; k++) bad0[i][q][k] = Math.max(0, bad0[i][q][k] - dt * 2);
    }

    @Override
    protected int goal() {
        return 6;
    }

    @Override
    protected boolean pretty(int i) {
        return open(i) && left(i) < 5 && left(i) > 2;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFFF0E8FF, 0xFFC0B0F0);
        for (int k = 0; k < 12; k++) circ(c, -30 + k * 61, 30 + k * 89 % 290, 14, 0x33FFFFFF);
    }

    protected void board(Canvas c, int i) {
        float u = unit(i), r = u / 2 - 1.5f;
        for (int side = -1; side <= 1; side += 2) for (int q = 0; q < size[i]; q++) for (int k = 0; k < size[i]; k++) {
            float x = px(i, q, k, side), y = py(i, q, k, side);
            boolean on = cell[i][q][k] > 0 && (side < 0 || got[i][q][k]);
            float hop = joy[i] > 0 && on ? sin(joy[i] * 9 + q + k) * 2.5f : 0;
            box(c, x - r, y - r + hop, x + r, y + r + hop, u * 0.16f, on ? TINT[cell[i][q][k]] : bad0[i][q][k] > 0 && side > 0 ? 0xFFFF8A8A : 0xFFFFFFFF);
            if (on) box(c, x - r + 3, y - r + 3 + hop, x + r - 3, y - r * 0.3f + hop, u * 0.12f, 0x44FFFFFF);
        }
        float h = size[i] * u / 2 + 12;
        for (int k = 0; k < 9; k++) {
            float a = -h + k * h * 2 / 9, b = a + h * 2 / 9 * 0.6f;
            if (flat[i]) line(c, MX + a, 172, MX + b, 172, 5, 0xFFE8344F);
            else line(c, MX, 176 + a, MX, 176 + b, 5, 0xFFE8344F);
        }
        if (!flat[i]) text(c, "finish the mirror picture", MX, 24, fit("finish the mirror picture", 20, 400), 0xFF5A4A9A);
    }
}
