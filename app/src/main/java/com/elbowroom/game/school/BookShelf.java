package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Books want to stand in alphabetical order. */
public class BookShelf extends Quest {
    static final int M = 5;
    final String[][] word = new String[4][M];
    /** rank[k]: place of book k in the alphabet. */
    final int[][] rank = new int[4][M];
    final int[] done = new int[4];
    final float[][] fly = new float[4][M];
    String[] last = new String[4];

    protected void init() {
        theme = Scene.ROOM;
        paper = 0xFFE8D4B8;
        desk = 0xFF6A4A3A;
        begin(75);
    }

    void ask(int i) {
        String[] g = Words3.SHELF[lv(i)];
        String was = last[i];
        do {
            String[] all = Words.list(g[ri(g.length)]);
            for (int k = 0; k < M; k++) {
                int j = k + ri(all.length - k);
                String s = all[j];
                all[j] = all[k];
                all[k] = s;
                word[i][k] = s;
            }
            last[i] = word[i][0] + word[i][1];
        } while (last[i].equals(was) || sorted(word[i]));
        for (int k = 0; k < M; k++) {
            rank[i][k] = 0;
            for (int j = 0; j < M; j++) if (word[i][j].compareTo(word[i][k]) < 0) rank[i][k]++;
            fly[i][k] = 0;
        }
        done[i] = 0;
    }

    static boolean sorted(String[] w) {
        for (int k = 1; k < w.length; k++) if (w[k - 1].compareTo(w[k]) > 0) return false;
        return true;
    }

    static float bx(int k) {
        return MX + (k - 2) * 92;
    }

    @Override
    void touch(int i, float x, float y) {
        if (y < 166) return;
        int k = (int) clamp((x - MX) / 92 + 2.5f, 0, M - 1);
        if (fly[i][k] > 0) return;
        if (rank[i][k] == done[i]) {
            fly[i][k] = 0.01f;
            snd(Sfx.CARD);
            if (++done[i] == M) win(i, MX, 60);
        } else {
            String[] s = word[i].clone();
            java.util.Arrays.sort(s);
            String all = "";
            for (String q : s) all += (all.length() > 0 ? ", " : "") + q;
            lose(i, all, why(lv(i)));
        }
    }

    static String why(int level) {
        return level == 0 ? "Вспомни алфавит: А Б В Г Д Е Ж З И К Л М Н О П Р С Т У Ф Х Ц Ч Ш Щ Э Ю Я." : level == 1 ? "Первые буквы одинаковые? Сравни вторые буквы." : "Первые буквы одинаковые? Сравни следующие, пока не найдёшь разные.";
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 0.8f, 2 - sk[i] * 0.7f)) return;
        int want = chance(0.88f + 0.11f * sk[i]) ? done[i] : done[i] + 1;
        for (int k = 0; k < M; k++) if (rank[i][k] == want) {
            touch(i, bx(k), 240);
            return;
        }
    }

    @Override
    void life(float dt) {
        for (int i = 0; i < n; i++) for (int k = 0; k < M; k++) if (fly[i][k] > 0) fly[i][k] = Math.min(1, fly[i][k] + dt * 3.4f);
    }

    @Override
    protected int goal() {
        return 6;
    }

    @Override
    protected boolean pretty(int i) {
        return open(i) && done[i] == 2 && fly[i][0] + fly[i][1] + fly[i][2] + fly[i][3] + fly[i][4] > 1.99f;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        for (int k = -8; k < 18; k++) rect(c, k * 48, -400, k * 48 + 24, 800, 0x33FFFFFF);
        obox(c, 116, 138, 586, 156, 5, 0xFF9A6A3A);
        gbox(c, -500, 316, 1100, 800, 0, 0xFFB0764A, 0xFF7A4A2A);
    }

    private void book(Canvas c, float x, float y, float h, int col, String s) {
        obox(c, x - 44, y - h, x + 44, y, 6, col);
        rect(c, x - 44, y - h + 10, x + 44, y - h + 15, 0x66FFFFFF);
        rect(c, x - 44, y - 16, x + 44, y - 11, 0x66FFFFFF);
        box(c, x - 41, y - h / 2 - 18, x + 41, y - h / 2 + 18, 5, 0xFFFFFBF0);
        text(c, s, x, y - h / 2, fit(s, 26, 78), 0xFF3A2A5E);
    }

    protected void board(Canvas c, int i) {
        if (done[i] == 0) text(c, "in the order of the alphabet", MX, 84, fit("in the order of the alphabet", 24, 420), 0xFF8A6A4A);
        for (int k = 0; k < M; k++) {
            float f = fly[i][k], h = 96 + (k * 37 + word[i][k].length() * 7) % 24, x = bx(k) + (bx(rank[i][k]) - bx(k)) * f, y = 308 + (138 - 308) * f - sin(f * 3.14f) * 20;
            if (joy[i] > 0) y -= Math.abs(sin(joy[i] * 8 + k)) * 6;
            book(c, x, y, h, new int[]{0xFFFF7A8A, 0xFF5FA8FF, 0xFFFFC23F, 0xFF6FCF8A, 0xFFB08AF0}[k], word[i][k]);
        }
    }
}
