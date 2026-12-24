package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.school.English.en;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** A spelling bee: the letters of an English word are hidden in the honeycomb. */
public class LetterHive extends Quest {
    static final int M = 11;
    static final String ABC = "abcdefghiklmnoprstuwy";
    final Bag[] bag = new Bag[4];
    final int[] at = new int[4], done = new int[4], slips = new int[4], count = new int[4];
    final String[] word = new String[4], ru = new String[4];
    final char[][] let = new char[4][M];
    final boolean[][] used = new boolean[4][M];
    final float[][] bad0 = new float[4][M];
    final float[] beeX = {500, 500, 500, 500}, beeY = {40, 40, 40, 40}, toX = {500, 500, 500, 500}, toY = {40, 40, 40, 40};

    protected void init() {
        theme = Scene.JUNGLE;
        paper = 0xFFFFE39A;
        desk = 0xFFB8792E;
        span = 1.2f;
        for (int i = 0; i < n; i++) bag[i] = new Bag(English.WORDS[grade[i]].length);
        begin(90);
    }

    void ask(int i) {
        String[] e;
        do {
            at[i] = bag[i].next();
            e = English.WORDS[grade[i]][at[i]].split("=");
        } while (e[0].length() > 9);
        word[i] = e[0];
        ru[i] = e[1];
        done[i] = slips[i] = 0;
        int m = count[i] = Math.min(M, word[i].length() + (grade[i] == 0 ? 2 : 3));
        for (int k = 0; k < m; k++) {
            if (k < word[i].length()) let[i][k] = word[i].charAt(k);
            else do let[i][k] = ABC.charAt(ri(ABC.length())); while (word[i].toLowerCase().indexOf(let[i][k]) >= 0);
        }
        for (int k = m - 1; k > 0; k--) {
            int j = ri(k + 1);
            char q = let[i][k];
            let[i][k] = let[i][j];
            let[i][j] = q;
        }
        for (int k = 0; k < M; k++) {
            used[i][k] = false;
            bad0[i][k] = 0;
        }
        toX[i] = 540;
        toY[i] = 44;
    }

    float lx(int i, int k) {
        int up = (count[i] + 1) / 2;
        boolean top = k < up;
        return MX + ((top ? k : k - up) - ((top ? up : count[i] - up) - 1) / 2f) * 72;
    }

    float ly(int i, int k) {
        return k < (count[i] + 1) / 2 ? 206 : 274;
    }

    @Override
    void touch(int i, float x, float y) {
        for (int k = 0; k < count[i]; k++) if (!used[i][k] && dist(x, y, lx(i, k), ly(i, k)) < 36) {
            toX[i] = lx(i, k);
            toY[i] = ly(i, k) - 30;
            if (let[i][k] == word[i].charAt(done[i])) {
                used[i][k] = true;
                snd(Sfx.BUBBLE);
                if (++done[i] == word[i].length()) {
                    if (slips[i] == 0) score[i]++;
                    win(i, MX, 120);
                    say(i, word[i]);
                }
            } else {
                bad0[i][k] = 1;
                snd(Sfx.BUZZ);
                if (++slips[i] == 3) {
                    bag[i].again(at[i]);
                    lose(i, en(word[i]), "«" + ru[i] + "» по-английски – «" + word[i] + "». Прочитай слово по буквам.");
                    say(i, word[i]);
                }
            }
            return;
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 0.7f, 1.8f - sk[i] * 0.6f)) return;
        boolean ok = chance(0.88f + 0.11f * sk[i]);
        for (int k = 0; k < count[i]; k++) if (!used[i][k] && let[i][k] == word[i].charAt(done[i]) == ok) {
            touch(i, lx(i, k), ly(i, k));
            return;
        }
    }

    @Override
    void life(float dt) {
        for (int i = 0; i < n; i++) {
            beeX[i] += (toX[i] - beeX[i]) * Math.min(1, dt * 7);
            beeY[i] += (toY[i] - beeY[i]) * Math.min(1, dt * 7);
            for (int k = 0; k < M; k++) bad0[i][k] = Math.max(0, bad0[i][k] - dt * 2.5f);
        }
    }

    @Override
    protected int goal() {
        return 7;
    }

    @Override
    protected boolean pretty(int i) {
        return open(i) && done[i] == 2;
    }

    private static void hex(Canvas c, float x, float y, float r, int col) {
        float[] p = new float[12];
        for (int k = 0; k < 6; k++) {
            p[k * 2] = x + r * cos(k * 1.0472f + 0.5236f);
            p[k * 2 + 1] = y + r * sin(k * 1.0472f + 0.5236f);
        }
        opoly(c, col, 4, p, 6);
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFFFFEBAA, 0xFFFFC85A);
        for (int r = -8; r < 14; r++) for (int k = -9; k < 18; k++) ring(c, k * 62 + (r & 1) * 31, r * 54, 25, 3, 0x33C88A1E);
    }

    protected void board(Canvas c, int i) {
        text(c, ru[i], MX, 42, fit(ru[i], 36, 330), 0xFF6A3A1A);
        int m = word[i].length();
        float d = Math.min(50, 440f / m);
        for (int k = 0; k < m; k++) {
            float x = MX + (k - (m - 1) / 2f) * d;
            obox(c, x - d / 2 + 3, 82, x + d / 2 - 3, 136, 8, k < done[i] ? joy[i] > 0 ? 0xFF7CE08A : 0xFFFFFFFF : 0xFFF2C45A);
            if (k < done[i]) text(c, en(String.valueOf(word[i].charAt(k))), x, 108, d * 0.76f, 0xFF3A2A5E);
        }
        for (int k = 0; k < count[i]; k++) {
            float x = lx(i, k) + sin(bad0[i][k] * 30) * 5, y = ly(i, k);
            // after two slips the next letter gives itself away
            if (!used[i][k] && slips[i] == 2 && open(i) && let[i][k] == word[i].charAt(done[i])) glow(c, x, y, 60, WHITE);
            hex(c, x, y, 36, used[i][k] ? 0xFFD89A3A : bad0[i][k] > 0 ? 0xFFFF9A8A : 0xFFFFD04A);
            if (!used[i][k]) text(c, en(String.valueOf(let[i][k])), x, y, 38, 0xFF5A2A0A);
        }
        float x = beeX[i] + sin(time * 3 + i) * 6, y = beeY[i] + cos(time * 4) * 4;
        for (int e = -1; e <= 1; e += 2) oval(c, x + e * 9, y - 15 + sin(time * 40) * 3, 9, 13, 0xBBFFFFFF);
        oval(c, x, y, 21, 15, INK);
        oval(c, x, y, 18, 12, 0xFFFFC23F);
        for (int e = 0; e < 2; e++) line(c, x - 5 + e * 9, y - 10, x - 5 + e * 9, y + 10, 5, INK);
        circ(c, x - 14, y - 2, 2.5f, INK);
    }
}
