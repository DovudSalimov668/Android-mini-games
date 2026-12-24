package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** A bridge made of letters: put in the missing plank. Weak vowels, voiced and voiceless endings. */
public class WordBridge extends Lesson {
    final Bag[] bag = new Bag[4];
    final int[] at = new int[4];
    final String[] word = new String[4], full = new String[4], check = new String[4];
    final char[][] opt = new char[4][2];
    final char[] yes = new char[4];
    final float[] walk = new float[4], fall = new float[4];
    final boolean[] stale = new boolean[4];

    protected void init() {
        theme = Scene.CAVE;
        paper = 0xFFBFE4F4;
        desk = 0xFF3A5A7A;
        limit = 80;
        for (int i = 0; i < n; i++) {
            bag[i] = new Bag(Words.BRIDGE[grade[i]].length);
            ask(i);
        }
    }

    void ask(int i) {
        at[i] = bag[i].next();
        String[] e = Words.BRIDGE[grade[i]][at[i]].split("/");
        int k = 0;
        while (!Character.isUpperCase(e[0].charAt(k))) k++;
        yes[i] = Character.toLowerCase(e[0].charAt(k));
        word[i] = e[0].substring(0, k) + "_" + e[0].substring(k + 1);
        full[i] = e[0].toLowerCase();
        check[i] = e[2];
        int s = ri(2);
        opt[i][s] = yes[i];
        opt[i][1 - s] = Character.toLowerCase(e[1].charAt(0));
        walk[i] = fall[i] = 0;
        stale[i] = false;
    }

    static String why(String check, int grade) {
        if (check.equals("!")) return "Словарное слово: проверить нельзя, его надо запомнить.";
        String w = check.toLowerCase();
        return grade == 0 ? "Проверь: «" + w + "». Измени слово так, чтобы после согласного стоял гласный." : "Проверь: «" + w + "». Поставь гласный под ударение.";
    }

    @Override
    protected void tapped(int i, float x, float y) {
        if (walk[i] > 0 || y < 226) return;
        for (int k = 0; k < 2; k++) if (Math.abs(x - (MX - 90 + k * 180)) < 86) {
            if (opt[i][k] == yes[i]) {
                walk[i] = 0.01f;
                snd(Sfx.BUILD);
                good(i, MX, 100);
            } else {
                fall[i] = 1;
                snd(Sfx.SPLASH);
                bag[i].again(at[i]);
                String c = check[i];
                bad(i, full[i], why(c, grade[i]));
                stale[i] = true;
            }
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (walk[i] > 0 || !every(i, dt, 1.4f, 3.8f - sk[i] * 1.5f)) return;
        boolean ok = knows(i);
        tapped(i, MX - 90 + (opt[i][0] == yes[i] == ok ? 0 : 180), 280);
    }

    protected void tick(float dt) {
        for (int i = 0; i < n; i++) {
            fall[i] = Math.max(0, fall[i] - dt);
            if (walk[i] > 0) {
                walk[i] += dt * 1.15f;
                if (walk[i] > 1) ask(i);
            }
            if (stale[i] && card[i] <= 0) ask(i);
        }
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFFD0F0FF, 0xFF8FC8E8);
        Scene.cloud(c, 230, 40, 0.5f, 0xDDFFFFFF);
        Scene.cloud(c, 500, 30, 0.6f, 0xDDFFFFFF);
        gbox(c, -500, 190, 1100, 232, 0, 0xFF4FA8E0, 0xFF2F78B8);
        for (int k = 0; k < 14; k++) line(c, 110 + k * 37, 200 + k * 17 % 26, 128 + k * 37, 200 + k * 17 % 26, 2.5f, 0x88FFFFFF);
        for (int e = 0; e < 2; e++) {
            float l = e == 0 ? -500 : 548, r = e == 0 ? 158 : 1100;
            gbox(c, l, 150, r, 240, 0, 0xFFB08058, 0xFF7A5234);
            gbox(c, l, 144, r, 162, 0, 0xFF8FDC6A, 0xFF5FAF4A);
        }
        gbox(c, -500, 232, 1100, 800, 0, 0xFF5A7898, 0xFF3A5474);
    }

    protected void board(Canvas c, int i) {
        String w = word[i];
        int m = w.length();
        float d = Math.min(50, 384f / m), l = MX + 2 - d * m / 2;
        float t0 = clamp(walk[i], 0, 1), hx = 140 + t0 * 436, wob = walk[i] > 0 ? Math.abs(sin(walk[i] * 26)) : 0;
        for (int e = 0; e < 2; e++) line(c, e == 0 ? 156 : 550, 152, e == 0 ? l : l + d * m, 152, 4, 0xFF8A5A34);
        for (int k = 0; k < m; k++) {
            float x = l + d * (k + 0.5f), y = 158 + sin(time * 2 + k * 0.7f) * 2 + (Math.abs(hx - x) < d * 0.7f && walk[i] > 0 ? 5 : 0);
            boolean gap = w.charAt(k) == '_';
            if (gap && walk[i] <= 0) {
                frame(c, x - d / 2 + 3, y - 20, x + d / 2 - 3, y + 24, 6, 4, 0xFFE8344F);
                text(c, "?", x, y + 2, d * 0.7f, 0xFFE8344F);
                continue;
            }
            obox(c, x - d / 2 + 2, y - 21, x + d / 2 - 2, y + 25, 6, gap ? 0xFF7CE08A : 0xFFE0AC6C);
            text(c, String.valueOf(gap ? yes[i] : w.charAt(k)), x, y + 1, d * 0.78f, 0xFF3A2418);
        }
        critter(c, i, hx, 118 - wob * 12, 20, walk[i] > 0 ? 1 : 0.4f, 0, mood(i));
        if (grade[i] == 3 && !check[i].equals("!")) {
            // words that sound alike: here the hint is part of the question
            obox(c, 238, 16, 464, 54, 12, 0xFFFFF8E4);
            String s = check[i].toLowerCase();
            text(c, "от слова «" + s + "»", MX, 35, fit("от слова «" + s + "»", 23, 208), 0xFF5A4A80);
        } else text(c, "which letter is missing?", MX, 34, fit("which letter is missing?", 23, 420), 0xFF3A6A90);
        for (int k = 0; k < 2; k++) key(c, MX - 90 + k * 180, 280, 160, 74, k == 0 ? 0xFFFF9A5A : 0xFF5FC0FF, String.valueOf(opt[i][k]), 54, walk[i] > 0);
    }
}
