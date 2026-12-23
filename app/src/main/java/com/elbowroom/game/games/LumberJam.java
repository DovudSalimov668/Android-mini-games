package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Chop left or right as fast as you dare. Branches do not negotiate. Golden logs are worth five. */
public class LumberJam extends PadGame {
    static final int M = 8;
    /** -1 branch on the left, 1 on the right, 0 none. Index 0 is at head height. */
    final int[][] br = new int[4][M];
    final boolean[][] gold = new boolean[4][M];
    final int[] side = {-1, -1, -1, -1}, run = new int[4];
    final float[] stun = new float[4], fall = new float[4], swing = new float[4];

    protected void init() {
        theme = Scene.SNOW;
        rushes = true;
        limit = 34;
        paper = 0xFFD9F2FF;
        desk = 0xFF2F6B3A;
        for (int i = 0; i < n; i++) for (int k = 2; k < M; k++) br[i][k] = grow(i, k);
    }

    int grow(int i, int k) {
        return k > 0 && br[i][k - 1] != 0 ? 0 : ri(3) - 1;
    }

    @Override
    protected void down(int i, float x, float y) {
        if (stun[i] > 0) return;
        side[i] = x < MX ? -1 : 1;
        if (br[i][0] == side[i]) {
            bonk(i);
            return;
        }
        boolean g = gold[i][0];
        for (int k = 0; k < M - 1; k++) {
            br[i][k] = br[i][k + 1];
            gold[i][k] = gold[i][k + 1];
        }
        gold[i][M - 1] = chance(0.06f);
        br[i][M - 1] = grow(i, M - 1);
        fall[i] = 1;
        swing[i] = 1;
        score[i] += bonus(i);
        run[i]++;
        if (g) point(i, 4, MX, 200, "+4");
        snd(Sfx.CHOP);
        pop(i, MX, 262, 0xFFD79B5C, 3);
        if (br[i][0] == side[i]) bonk(i);
        else if (run[i] % 20 == 0) {
            fx.say(worldX(i, MX), worldY(i, 60), "TIMBER!", 38, GOLD);
            snd(Sfx.POWER);
            point(i, 5, MX, 120, "+5");
        }
    }

    void bonk(int i) {
        stun[i] = 1.3f;
        run[i] = 0;
        fx.punch = Math.max(fx.punch, 0.4f);
        score[i] = Math.max(0, score[i] - 3);
        br[i][0] = 0;
        snd(Sfx.HIT);
        pop(i, MX + side[i] * 80, 210, WHITE, 14);
        fx.say(worldX(i, MX), worldY(i, 90), "BONK -3", 32, 0xFFFF8080);
    }

    protected void bot(int i, float dt) {
        if (stun[i] > 0 || !every(i, dt, 0.13f, 0.34f - sk[i] * 0.14f)) return;
        int danger = br[i][1] != 0 ? br[i][1] : br[i][0];
        int s = danger != 0 ? -danger : side[i];
        if (br[i][0] == s) s = -s;
        if (chance((1 - sk[i]) * 0.07f)) s = -s;
        down(i, MX + s * 100, MY);
    }

    protected void update(float dt) {
        for (int i = 0; i < n; i++) {
            stun[i] -= dt;
            fall[i] = Math.max(0, fall[i] - dt * 11);
            swing[i] = Math.max(0, swing[i] - dt * 8);
        }
    }

    @Override
    protected int mood(int i) {
        return stun[i] > 0 ? DIZZY : CALM;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -90, 1100, 430, 0, 0xFF9FD8FA, 0xFFE4F6FF);
        glow(c, 540, 46, 90, 0xAAFFF6C0);
        circ(c, 540, 46, 20, 0xFFFFF3B0);
        c.save();
        c.translate(-500, 0);
        Scene.peaks(c, 1600, 300, 130, 0xFF9FB8DC, true, i + 2);
        c.restore();
        for (int k = -6; k < 12; k++) if (k != 2 && k != 3) Scene.pine(c, 130 + k * 90, 304, 0.62f, 0xFF3F8F63, true);
        gbox(c, -500, 292, 1100, 430, 0, 0xFFFFFFFF, 0xFFC8DDF2);
        for (int s = -1; s <= 1; s += 2) {
            circ(c, MX + s * 196, 150, 32, 0x44203050);
            arrow(c, MX + s * 196, 150, 20, s > 0 ? 0 : 3.1416f, 0x99FFFFFF);
        }
        oval(c, MX, 306, 70, 12, 0x44203050);
    }

    protected void panel(Canvas c, int i) {
        c.save();
        c.clipRect(L - 10, 8, R + 6, 306);
        for (int k = 0; k < M; k++) {
            float y = 238 - k * 62 - fall[i] * 62;
            int col = gold[i][k] ? 0xFFFFC93C : k % 2 == 0 ? 0xFFB5793F : 0xFFA86C36;
            if (gold[i][k]) glow(c, MX, y, 90, 0xAAFFE27A);
            if (br[i][k] != 0) {
                float s = br[i][k];
                line(c, MX + s * 34, y + 2, MX + s * 112, y - 10, 23, edge(0xFFB5793F));
                line(c, MX + s * 34, y + 2, MX + s * 112, y - 10, 15, 0xFFA86C36);
                line(c, MX + s * 34, y - 2, MX + s * 108, y - 13, 4, 0xFFD8A06A);
                dot(c, MX + s * 122, y - 14, 24, 0xFF4FA868);
                dot(c, MX + s * 97, y - 24, 16, 0xFF63BC7A);
                oval(c, MX + s * 124, y - 28, 18, 8, WHITE);
                oval(c, MX + s * 97, y - 34, 12, 6, WHITE);
            }
            rect(c, MX - 41, y - 32, MX + 41, y + 34, edge(col));
            gsides(c, y, col);
            line(c, MX - 16, y - 18, MX - 16, y + 8, 5, shade(col, 0.28f));
            line(c, MX + 14, y - 4, MX + 14, y + 20, 5, shade(col, 0.28f));
            line(c, MX - 36, y + 33, MX + 36, y + 33, 3, shade(col, 0.4f));
        }
        rect(c, MX - 41, 268, MX + 41, 308, edge(0xFFB5793F));
        gsides(c, 300, 0xFFB5793F);
        c.restore();
        float x = MX + side[i] * 96, sw = swing[i];
        shadow(c, x, 292, 32);
        critter(c, i, x, 262, 29, -side[i] * 0.8f, 0, run[i] > 15 ? HAPPY : mood(i), 1, 1, -side[i] * (sw * 16 - 4));
        // the axe swings around the hand
        c.save();
        c.translate(x - side[i] * 20, 268);
        c.rotate(-side[i] * (-52 + (1 - (1 - sw) * (1 - sw)) * 128) * (sw > 0 ? 1 : 1));
        line(c, 0, 0, 0, -52, 10, INK);
        line(c, 0, 0, 0, -52, 5, 0xFFE2A25B);
        float[] ax0 = {-side[i] * 2, -58, -side[i] * 27, -64, -side[i] * 27, -34, -side[i] * 2, -42};
        opoly(c, 0xFFC7D2E0, 6, ax0, 4);
        line(c, -side[i] * 25, -61, -side[i] * 25, -37, 4, WHITE);
        c.restore();
        if (run[i] > 4) {
            box(c, L, 14, L + 90, 24, 5, 0x44203050);
            gbox(c, L, 14, L + 90 * Math.max(0.06f, run[i] % 20 / 20f), 24, 5, 0xFFFFF0A0, GOLD);
        }
    }

    /** A length of trunk, rounded by light from the left. */
    void gsides(Canvas c, float y, int col) {
        rect(c, MX - 36, y - 32, MX + 36, y + 34, col);
        rect(c, MX - 32, y - 32, MX - 22, y + 34, light(col, 0.28f));
        rect(c, MX + 20, y - 32, MX + 36, y + 34, shade(col, 0.2f));
    }
}
