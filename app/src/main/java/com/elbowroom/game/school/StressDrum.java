package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Every syllable is a drum. Hit the one that is stressed. */
public class StressDrum extends Lesson {
    final Bag[] bag = new Bag[4];
    final int[] at = new int[4], loud = new int[4], hit = {-1, -1, -1, -1};
    final String[][] part = new String[4][];
    final float[] show = new float[4], beat = new float[4];
    final boolean[] stale = new boolean[4];

    protected void init() {
        theme = Scene.STAGE;
        paper = 0xFFFFDCC0;
        desk = 0xFF7A2F6A;
        limit = 75;
        for (int i = 0; i < n; i++) {
            bag[i] = new Bag(Words.STRESS[grade[i]].length);
            ask(i);
        }
    }

    void ask(int i) {
        at[i] = bag[i].next();
        part[i] = Words.STRESS[grade[i]][at[i]].split("-");
        for (int k = 0; k < part[i].length; k++) {
            String s = part[i][k];
            // a syllable of one letter is stressed when it is a capital
            if (s.equals(s.toUpperCase())) loud[i] = k;
            part[i][k] = s.toLowerCase();
        }
        show[i] = 0;
        hit[i] = -1;
        stale[i] = false;
    }

    String whole(int i) {
        String s = "";
        for (String q : part[i]) s += q;
        return s;
    }

    /** Place of the stressed vowel in the whole word. */
    int accent(int i) {
        int k = 0;
        for (int q = 0; q < loud[i]; q++) k += part[i][q].length();
        String s = part[i][loud[i]];
        for (int q = 0; q < s.length(); q++) if ("аеёиоуыэюя".indexOf(s.charAt(q)) >= 0) return k + q;
        return k;
    }

    float wide(int i) {
        return Math.min(122, 456f / part[i].length);
    }

    float dx(int i, int k) {
        return MX + (k - (part[i].length - 1) / 2f) * wide(i);
    }

    @Override
    protected void tapped(int i, float x, float y) {
        if (show[i] > 0 || y < 110) return;
        int k = (int) Math.floor((x - MX) / wide(i) + part[i].length / 2f);
        if (k < 0 || k >= part[i].length) return;
        hit[i] = k;
        beat[i] = 1;
        snd(Sfx.DRUM);
        if (k == loud[i]) {
            good(i, dx(i, k), 110);
            show[i] = 0.01f;
        } else {
            bag[i].again(at[i]);
            bad(i, whole(i), "Ударный слог – «" + part[i][loud[i]] + "». Скажи слово вслух, как будто зовёшь его: этот слог звучит дольше.", accent(i));
            stale[i] = true;
        }
    }

    @Override
    protected void think(int i, float dt) {
        if (show[i] > 0 || !every(i, dt, 1.2f, 3.6f - sk[i] * 1.4f)) return;
        tapped(i, dx(i, knows(i) ? loud[i] : ri(part[i].length)), 210);
    }

    protected void tick(float dt) {
        for (int i = 0; i < n; i++) {
            beat[i] = Math.max(0, beat[i] - dt * 3);
            if (show[i] > 0) {
                float was = show[i];
                show[i] += dt * 1.1f;
                int k = (int) (show[i] * part[i].length), j = (int) (was * part[i].length);
                if (k != j && k < part[i].length) snd(k == loud[i] ? Sfx.GONG : Sfx.TAP);
                if (show[i] > 1.15f) ask(i);
            }
            if (stale[i] && card[i] <= 0) ask(i);
        }
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFF8A3A6A, 0xFF4A1F50);
        for (int k = -8; k < 18; k++) gbox(c, k * 50, -400, k * 50 + 25, 270, 0, 0x33FF9AC0, 0x11FF9AC0);
        glow(c, MX, 160, 260, 0x66FFE0A0);
        gbox(c, -500, 262, 1100, 800, 0, 0xFFC98A52, 0xFF8A5A34);
    }

    protected void board(Canvas c, int i) {
        sign(c, MX, 52, 420, 78);
        spell(c, whole(i), MX, 52, 50, 380, 0xFF3A2A5E, 0xFFE8344F, show[i] > 0 ? accent(i) : -1, null);
        float w = wide(i), r = w / 2 - 6;
        for (int k = 0; k < part[i].length; k++) {
            float x = dx(i, k), h = 66;
            boolean now = show[i] > 0 && (int) (show[i] * part[i].length) == k;
            float y = 176 + (k == hit[i] ? beat[i] * 9 : 0) - (now ? k == loud[i] ? 24 : 9 : 0);
            int col = show[i] > 0 && k == loud[i] ? 0xFFFFC93F : Look.PAINT[(k * 3 + 1) % 8];
            oval(c, x, 282, r + 4, 11, 0x55200818);
            obox(c, x - r, y, x + r, y + h + 26, 8, shade(col, 0.12f));
            for (int q = 0; q < 4; q++) line(c, x - r + 4 + q * (r * 2 - 8) / 4, y + 14, x - r + 4 + (q + 1) * (r * 2 - 8) / 4, y + h + 20, 3, 0x66FFFFFF);
            oval(c, x, y, r + 3, 18, INK);
            oval(c, x, y, r, 15, 0xFFFFF4DC);
            obox(c, x - r + 3, y + 28, x + r - 3, y + 72, 8, 0xFFFFFBF0);
            text(c, part[i][k], x, y + 50, fit(part[i][k], 34, r * 2 - 14), 0xFF3A2A5E);
        }
        text(c, "hit the stressed syllable", MX, 116, fit("hit the stressed syllable", 21, 420), 0xFFFFE0F0);
    }
}
