package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.school.English.en;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** Every wagon is a word. Put the English sentence together. */
public class WordTrain extends ProverbPuzzle {
    @Override
    protected void init() {
        theme = Scene.DESERT;
        paper = 0xFFFFE8C0;
        desk = 0xFF9A5A3A;
        span = 1.9f;
        for (int i = 0; i < n; i++) bag[i] = new Bag(English.SENTENCE[grade[i]].length);
        begin(100);
    }

    @Override
    void ask(int i) {
        at[i] = bag[i].next();
        String[] e = English.SENTENCE[grade[i]][at[i]].split("[|]"), w = e[0].split(" ");
        for (int k = 0; k < w.length; k++) w[k] = en(w[k]);
        deal(i, w, e[1]);
    }

    @Override
    String whole(int i, int m) {
        return en(super.whole(i, m).replace(String.valueOf(Tr.RAW), ""));
    }

    @Override
    void spoken(int i) {
        say(i, whole(i, w[i].length).substring(1));
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFFBFE8FF, 0xFFFFE8B8);
        gbox(c, -500, 160, 1100, 800, 0, 0xFFE8C07A, 0xFFC8944A);
        for (int e = 0; e < 2; e++) line(c, -500, 150 + e * 7, 1100, 150 + e * 7, 4, 0xFF6A5A6A);
        for (int k = -14; k < 32; k++) line(c, k * 34, 146, k * 34 - 5, 164, 5, 0xFF8A5A3A);
    }

    @Override
    protected void board(Canvas c, int i) {
        text(c, means[i], MX, 36, fit(means[i], 29, 450), 0xFF6A3A2A);
        // wagons fill up from the left
        int m = w[i].length;
        float free = 400, all = 0, size = 25;
        for (String s : w[i]) all += width(s, size) + 20;
        if (all > free) size *= (free - 20 * m) / (all - 20 * m);
        float go = joy[i] > 1.1f ? (joy[i] - 1.1f) * (joy[i] - 1.1f) * 1400 : 0, x = 126 - go, y = 118;
        obox(c, x, y - 34, x + 46, y + 22, 7, 0xFFE8453F);
        obox(c, x + 4, y - 50, x + 16, y - 32, 3, 0xFF4A3A5A);
        obox(c, x + 24, y - 24, x + 40, y - 6, 3, 0xFFBFE6FF);
        for (int e = 0; e < 2; e++) dot(c, x + 12 + e * 24, y + 25, 9, 0xFF5A4A6A);
        x += 50;
        for (int k = 0; k < m; k++) {
            float d = width(w[i][k], size) + 16;
            boolean on = k < done[i];
            obox(c, x, y - 22, x + d, y + 18, 6, on ? joy[i] > 0 ? 0xFF7CE08A : 0xFFFFFFFF : 0xFFD8B080);
            if (on) text(c, w[i][k], x + d / 2, y - 2, size, 0xFF3A2A5E);
            dot(c, x + d / 2, y + 25, 7, 0xFF5A4A6A);
            x += d + 4;
        }
        if (joy[i] > 0) return;
        for (int k = 0; k < tile[i].length; k++) if (!used[i][k]) {
            float px0 = this.x[i][k] + sin(bad0[i][k] * 30) * 5, y0 = ty(i, k);
            obox(c, px0 - d[i][k] / 2 - 9, y0 - 21, px0 + d[i][k] / 2 + 9, y0 + 21, 9, bad0[i][k] > 0 ? 0xFFFF9A9A : 0xFFFFFFFF);
            text(c, tile[i][k], px0, y0, size(tile[i].length), 0xFF3A2A5E);
        }
    }
}
