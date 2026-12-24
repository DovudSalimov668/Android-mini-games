package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Letters swim in the soup. Fish them out in the right order. */
public class LetterSoup extends Lesson {
    static final int M = 14;
    static final String ABC = "АБВГДЕЖЗИКЛМНОПРСТУФХЦЧШЯ";
    final Bag[] bag = new Bag[4];
    final String[] word = new String[4];
    final int[] pic = new int[4], done = new int[4], slips = new int[4], count = new int[4], at = new int[4];
    final char[][] let = new char[4][M];
    final float[][] gone = new float[4][M], bad = new float[4][M], ph = new float[4][M];
    final float[] yum = new float[4];

    protected void init() {
        theme = Scene.KITCHEN;
        paper = 0xFFFFE9C0;
        desk = 0xFFB0603A;
        limit = 90;
        for (int i = 0; i < n; i++) {
            bag[i] = new Bag(Words.SOUP[grade[i]].length);
            ask(i);
        }
    }

    void ask(int i) {
        at[i] = bag[i].next();
        String[] e = Words.SOUP[grade[i]][at[i]].split("/");
        word[i] = e[0].toUpperCase();
        pic[i] = Integer.parseInt(e[1]);
        done[i] = slips[i] = 0;
        yum[i] = 0;
        int m = Math.min(M, word[i].length() + (grade[i] == 0 ? 2 : 3));
        count[i] = m;
        for (int k = 0; k < m; k++) {
            if (k < word[i].length()) let[i][k] = word[i].charAt(k);
            else do let[i][k] = ABC.charAt(ri(ABC.length())); while (word[i].indexOf(let[i][k]) >= 0);
            gone[i][k] = bad[i][k] = 0;
            ph[i][k] = rr(0, 6);
        }
        for (int k = m - 1; k > 0; k--) {
            int j = ri(k + 1);
            char q = let[i][k];
            let[i][k] = let[i][j];
            let[i][j] = q;
        }
    }

    float lx(int i, int k) {
        int m = count[i], top = m / 2;
        boolean up = k < top;
        int c = up ? top : m - top, q = up ? k : k - top;
        return 400 + (q - (c - 1) / 2f) * Math.min(56, 330f / c) + sin(time * 0.9f + ph[i][k]) * 4;
    }

    float ly(int i, int k) {
        return (k < count[i] / 2 ? 200 : 258) + cos(time * 1.2f + ph[i][k]) * 4;
    }

    @Override
    protected void tapped(int i, float x, float y) {
        if (yum[i] > 0) return;
        int f = -1;
        float best = 36;
        for (int k = 0; k < count[i]; k++) if (gone[i][k] <= 0) {
            float d = dist(x, y, lx(i, k), ly(i, k));
            if (d < best) {
                best = d;
                f = k;
            }
        }
        if (f < 0) return;
        if (let[i][f] == word[i].charAt(done[i])) {
            gone[i][f] = 1;
            done[i]++;
            snd(Sfx.BUBBLE);
            if (done[i] == word[i].length()) {
                snd(Sfx.CHOMP);
                yum[i] = 0.01f;
                if (slips[i] == 0) score[i]++;
                good(i, 400, 120);
            }
        } else {
            bad[i][f] = 1;
            snd(Sfx.SPLASH);
            if (++slips[i] == 3) {
                bag[i].again(at[i]);
                bad(i, word[i], "Назови слово по звукам и собирай буквы слева направо.");
                done[i] = 0;
                for (int k = 0; k < count[i]; k++) gone[i][k] = 0;
            }
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (yum[i] > 0 || !every(i, dt, 0.7f, 1.8f - sk[i] * 0.6f)) return;
        char w = word[i].charAt(done[i]);
        boolean ok = chance(0.88f + 0.11f * sk[i]);
        for (int k = 0; k < count[i]; k++) if (gone[i][k] <= 0 && let[i][k] == w == ok) {
            tapped(i, lx(i, k), ly(i, k));
            return;
        }
    }

    protected void tick(float dt) {
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < M; k++) bad[i][k] = Math.max(0, bad[i][k] - dt * 2.5f);
            if (yum[i] > 0) {
                yum[i] += dt;
                if (yum[i] > 0.9f) ask(i);
            }
        }
    }

    @Override
    protected int goal() {
        return 7;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        for (int r = -5; r < 10; r++) for (int k = -8; k < 18; k++) if ((r + k) % 2 == 0) rect(c, k * 50, r * 50, k * 50 + 50, r * 50 + 50, 0x44FF7A5A);
        oval(c, 400, 250, 206, 92, 0x44401008);
        oval(c, 400, 236, 204, 90, INK);
        oval(c, 400, 236, 199, 85, 0xFFF4F6FF);
        oval(c, 400, 230, 180, 72, 0xFFC9D0E8);
        oval(c, 400, 230, 176, 69, 0xFFFFA83F);
        oval(c, 390, 220, 150, 50, 0xFFFFB95A);
        for (int k = 0; k < 9; k++) circ(c, 250 + k * 37, 184 + k * 53 % 92, 5, k % 2 == 0 ? 0xFF6FC05A : 0xFFFF7A3F);
    }

    protected void board(Canvas c, int i) {
        obox(c, 118, 210, 206, 312, 16, 0xFFFFFBF0);
        Pic.draw(c, pic[i], 162, 261, 0.8f + (yum[i] > 0 ? sin(yum[i] * 10) * 0.08f : 0));
        int m = word[i].length();
        float d = Math.min(52, 460f / m), l = MX - d * m / 2;
        for (int k = 0; k < m; k++) {
            float x = l + d * (k + 0.5f);
            boolean ok = k < done[i];
            obox(c, x - d / 2 + 3, 26, x + d / 2 - 3, 78, 8, ok ? 0xFF7CE08A : 0xFFFFF4D8);
            if (ok) text(c, String.valueOf(word[i].charAt(k)), x, 52, d * 0.72f, 0xFF2A4A34);
            else if (k == done[i]) text(c, "?", x, 52, d * 0.6f, 0xFFD8A870);
        }
        text(c, "spell the word in the picture", MX, 104, fit("spell the word in the picture", 20, 430), 0xFFA0562E);
        // after two slips the next letter gives itself away
        char next = done[i] < m ? word[i].charAt(done[i]) : ' ';
        for (int k = 0; k < count[i]; k++) if (gone[i][k] <= 0) {
            float x = lx(i, k) + sin(bad[i][k] * 30) * 5, y = ly(i, k), r = 24;
            if (slips[i] == 2 && let[i][k] == next) glow(c, x, y, 52, 0xEEFFFFFF);
            oval(c, x, y + 5, r, r * 0.8f, 0x55A05010);
            circ(c, x, y, r + 3, bad[i][k] > 0 ? 0xFFE8344F : 0xFFD8A24A);
            circ(c, x, y, r, 0xFFFFF0C0);
            text(c, String.valueOf(let[i][k]), x, y, 34, 0xFF6A3A1A);
        }
    }
}
