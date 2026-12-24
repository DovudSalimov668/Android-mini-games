package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.school.English.en;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** One egg, one thing. Two eggs: how is it spelled now? */
public class EggNest extends Choice {
    private final String[] one = new String[4];

    protected void init() {
        theme = Scene.JUNGLE;
        paper = 0xFFD8F0C8;
        desk = 0xFF5A7A3A;
        bags(sizes(English.PLURAL));
        begin(75);
    }

    void ask(int i) {
        at[i] = bag[i].next();
        String[] p = English.PLURAL[grade[i]][at[i]].split("[|]"), no = p[2].split(",");
        one[i] = p[0];
        options(i, en(p[1]), en(no[0]), en(no[1]));
        aloud[i] = p[1];
        answer[i] = en(p[0] + " – " + p[1]);
        why[i] = English.plural(p[3]);
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFFBFE8FF, 0xFFE8F8C8);
        gbox(c, -500, 214, 1100, 800, 0, 0xFF8FCF6A, 0xFF5FA04A);
        for (int e = 0; e < 2; e++) {
            float x = e == 0 ? 218 : 474;
            oval(c, x, 176, e == 0 ? 84 : 108, 32, INK);
            oval(c, x, 176, e == 0 ? 79 : 103, 27, 0xFFB07A42);
            for (int k = -4; k <= 4; k++) line(c, x + k * (e == 0 ? 17 : 23) - 8, 166, x + k * (e == 0 ? 17 : 23) + 9, 192, 3, 0xFF8A5A2A);
        }
    }

    private static void egg(Canvas c, float x, float y, int col, float wob) {
        c.save();
        c.rotate(wob, x, y + 40);
        oval(c, x, y, 38, 49, INK);
        oval(c, x, y, 34, 45, col);
        oval(c, x - 12, y - 18, 9, 13, 0x99FFFFFF);
        c.restore();
    }

    protected void board(Canvas c, int i) {
        float w = joy[i] > 0 ? sin(joy[i] * 22) * 9 : sin(time * 2 + i) * 2;
        egg(c, 218, 122, 0xFFFFE9C0, w);
        egg(c, 432, 122, 0xFFFFD0DC, w);
        egg(c, 516, 122, 0xFFCFE6FF, -w);
        String a = en("one " + one[i]), b = en("two " + (joy[i] > 0 ? aloud[i] : "..."));
        text(c, a, 218, 44, fit(a, 32, 200), 0xFF3A4A2A);
        text(c, b, 474, 44, fit(b, 32, 220), joy[i] > 0 ? 0xFF2F8A4A : 0xFF3A4A2A);
        buttons(c, i, 0xFFF08A4A);
    }
}
