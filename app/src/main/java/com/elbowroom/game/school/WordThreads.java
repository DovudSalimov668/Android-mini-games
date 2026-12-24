package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Join words with threads: opposites, words that mean the same, and sayings. */
public class WordThreads extends Quest {
    static final int M = 4;
    static final int[] TINT = {0xFFFF6F8A, 0xFF4F9BFF, 0xFFFFB02E, 0xFF5FC878};
    final String[][] a = new String[4][M], b = new String[4][M];
    /** Place on the right of the partner of word k on the left. */
    final int[][] mate = new int[4][M];
    final boolean[][] tied = new boolean[4][M];
    final int[] pick = {-1, -1, -1, -1}, kind = new int[4];
    final float[] fx0 = new float[4], fy0 = new float[4];
    final boolean[] pull = new boolean[4];

    protected void init() {
        theme = Scene.ROOM;
        paper = 0xFFFFF0E0;
        desk = 0xFF9A5A6A;
        span = 0.8f;
        begin(85);
    }

    void ask(int i) {
        int l = lv(i), k0 = ri(l == 2 ? 3 : 2);
        kind[i] = k0;
        deal(i, k0 == 2 ? Words3.SAYING.clone() : (k0 == 0 ? Words3.OPPOSITE : Words3.ALIKE)[l].split(" "));
    }

    /** Four pairs out of a list of "left=right". */
    final void deal(int i, String[] all) {
        for (int k = 0; k < M; k++) {
            int j = k + ri(all.length - k);
            String s = all[j];
            all[j] = all[k];
            all[k] = s;
        }
        int[] seat = {0, 1, 2, 3};
        for (int k = M - 1; k > 0; k--) {
            int j = ri(k + 1), v = seat[k];
            seat[k] = seat[j];
            seat[j] = v;
        }
        for (int k = 0; k < M; k++) {
            String[] e = all[k].split("=");
            a[i][k] = e[0];
            mate[i][k] = seat[k];
            b[i][seat[k]] = e[1];
            tied[i][k] = false;
        }
        pick[i] = -1;
        pull[i] = false;
    }

    static float ry(int k) {
        return 96 + k * 63;
    }

    private int rowAt(float y) {
        int k = Math.round((y - 96) / 63);
        return k < 0 || k >= M ? -1 : k;
    }

    static String why(int kind, String a, String b) {
        return kind == 0 ? "«" + a + "» и «" + b + "» – антонимы: слова с противоположным смыслом." : kind == 1 ? "«" + a + "» и «" + b + "» – синонимы: слова, близкие по смыслу." : "Так говорят: «" + a + "». Это значит: " + b + ".";
    }

    @Override
    void touch(int i, float x, float y) {
        int k = rowAt(y);
        if (k < 0) return;
        if (x < MX) {
            if (tied[i][k]) return;
            pick[i] = k;
            pull[i] = true;
            fx0[i] = x;
            fy0[i] = y;
            snd(Sfx.CARD);
        } else if (pick[i] >= 0) tie(i, k);
    }

    @Override
    protected void move(int i, float x, float y) {
        if (!pull[i]) return;
        fx0[i] = x;
        fy0[i] = y;
    }

    @Override
    protected void up(int i, float x, float y) {
        if (!pull[i]) return;
        pull[i] = false;
        int k = rowAt(y);
        if (x > MX + 20 && k >= 0 && open(i) && card[i] <= 0) tie(i, k);
    }

    String reason(int i, String a, String b) {
        return why(kind[i], a, b);
    }

    void joined(int i, String word) {}

    String heading(int i) {
        return kind[i] == 0 ? "АНТОНИМЫ: наоборот" : kind[i] == 1 ? "СИНОНИМЫ: похоже" : "ЧТО ЭТО ЗНАЧИТ?";
    }

    private void tie(int i, int k) {
        int p = pick[i];
        if (p < 0) return;
        for (int q = 0; q < M; q++) if (tied[i][q] && mate[i][q] == k) return;
        pick[i] = -1;
        if (mate[i][p] != k) {
            lose(i, a[i][p] + " – " + b[i][mate[i][p]], reason(i, a[i][p], b[i][mate[i][p]]));
            return;
        }
        tied[i][p] = true;
        joined(i, a[i][p]);
        snd(Sfx.ARROW);
        boolean all = true;
        for (int q = 0; q < M; q++) all &= tied[i][q];
        if (all) win(i, MX, ry(k));
        else good(i, MX, ry(k));
    }

    @Override
    protected void think(int i, float dt) {
        if (!open(i) || !every(i, dt, 1, 2.8f - sk[i])) return;
        if (pick[i] < 0) {
            for (int q = 0; q < M; q++) if (!tied[i][q]) {
                pick[i] = q;
                return;
            }
        } else tie(i, knows(i) ? mate[i][pick[i]] : ri(M));
    }

    @Override
    protected int goal() {
        return 14;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        for (int k = 0; k < 40; k++) line(c, -300 + k * 34, -300, -420 + k * 34, 700, 2, 0x22C08060);
        gbox(c, -500, 22, 1100, 62, 0, 0x55FFFFFF, 0x55FFFFFF);
    }

    protected void board(Canvas c, int i) {
        String s = heading(i);
        text(c, s, MX, 42, fit(s, 27, 440), 0xFF9A3A5A);
        for (int k = 0; k < M; k++) {
            if (!tied[i][k] && pick[i] != k) continue;
            float x1 = tied[i][k] ? 392 : pull[i] ? fx0[i] : 350, y1 = tied[i][k] ? ry(mate[i][k]) : pull[i] ? fy0[i] : ry(k);
            line(c, 308, ry(k), x1, y1, 10, INK);
            line(c, 308, ry(k), x1, y1, 5, TINT[k]);
        }
        for (int k = 0; k < M; k++) {
            boolean on = tied[i][k] || pick[i] == k;
            brick(c, 212, ry(k), a[i][k], on ? light(TINT[k], 0.45f) : 0xFFFFFFFF, true);
            int own = -1;
            for (int q = 0; q < M; q++) if (tied[i][q] && mate[i][q] == k) own = q;
            brick(c, 488, ry(k), b[i][k], own >= 0 ? light(TINT[own], 0.45f) : 0xFFFFFFFF, false);
        }
    }

    private static void brick(Canvas c, float x, float y, String s, int col, boolean left) {
        obox(c, x - 96, y - 25, x + 96, y + 25, 12, col);
        text(c, s, x, y, fit(s, 25, 176), 0xFF3A2A5E);
        dot(c, x + (left ? 96 : -96), y, 7, 0xFFFFD86A);
    }
}
