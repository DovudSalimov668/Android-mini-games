package com.elbowroom.game.games;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Chop left or right as fast as you dare. Branches do not negotiate. */
public class LumberJam extends PadGame {
    static final int M = 8;
    /** -1 branch on the left, 1 on the right, 0 none. Index 0 is at head height. */
    final int[][] br = new int[4][M];
    final int[] side = {-1, -1, -1, -1};
    final float[] stun = new float[4], fall = new float[4], swing = new float[4];

    protected void init() {
        limit = 30;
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
        for (int k = 0; k < M - 1; k++) br[i][k] = br[i][k + 1];
        br[i][M - 1] = grow(i, M - 1);
        fall[i] = 1;
        swing[i] = 1;
        score[i]++;
        snd(Sfx.CHOP);
        pop(i, MX, 262, 0xFFD79B5C, 3);
        if (br[i][0] == side[i]) bonk(i);
        else if (score[i] % 25 == 0) point(i, 3, MX, 120, "+3 COMBO");
    }

    void bonk(int i) {
        stun[i] = 1.3f;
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

    protected void panel(Canvas c, int i) {
        box(c, L, 300, R, 328, 10, 0xFF7CCB5A);
        text(c, "<", L + 40, 170, 70, 0x332B1B3D);
        text(c, ">", R - 40, 170, 70, 0x332B1B3D);
        c.save();
        c.clipRect(L, 8, R, 304);
        for (int k = 0; k < M; k++) {
            float y = 238 - k * 62 - fall[i] * 62;
            rect(c, MX - 39, y - 32, MX + 39, y + 34, INK);
            rect(c, MX - 34, y - 32, MX + 34, y + 34, k % 2 == 0 ? 0xFFB5793F : 0xFFAA6F38);
            line(c, MX - 16, y - 18, MX - 16, y + 8, 5, 0xFF8C5628);
            line(c, MX + 14, y - 4, MX + 14, y + 20, 5, 0xFF8C5628);
            if (br[i][k] != 0) {
                float s = br[i][k];
                line(c, MX + s * 40, y, MX + s * 116, y - 8, 21, INK);
                line(c, MX + s * 40, y, MX + s * 116, y - 8, 13, 0xFFB5793F);
                dot(c, MX + s * 122, y - 12, 21, 0xFF4FB05A);
                dot(c, MX + s * 98, y - 20, 14, 0xFF63C46C);
            }
        }
        rect(c, MX - 39, 268, MX + 39, 304, INK);
        rect(c, MX - 34, 268, MX + 34, 304, 0xFFB5793F);
        c.restore();
        float x = MX + side[i] * 94, sw = swing[i];
        critter(c, i, x, 264, 29, -side[i] * 0.8f, 0, mood(i));
        float hx = x - side[i] * (26 + sw * 30), hy = 262 - (1 - sw) * 34;
        line(c, x - side[i] * 10, 272, hx, hy, 8, INK);
        line(c, x - side[i] * 10, 272, hx, hy, 4, 0xFFE2A25B);
        dot(c, hx, hy, 11, 0xFFC7D2E0);
    }
}
