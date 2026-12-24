package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.school.English.en;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** The cat and the box: in, on, under, behind... */
public class WhereCat extends Choice {
    private static final int[] HOW = {3, 5, 7, 8};

    protected void init() {
        theme = Scene.ROOM;
        paper = 0xFFF8E8D0;
        desk = 0xFF7A5A8A;
        bags(HOW);
        begin(75);
    }

    void ask(int i) {
        int m = HOW[grade[i]], was = at[i];
        do at[i] = bag[i].next(); while (at[i] == was && ri(9) > 0);
        String[] all = new String[m];
        for (int k = 0; k < m; k++) all[k] = en(English.PLACE[k]);
        // beside a box is also "next to", so that word is left out where another one is meant
        boolean fair;
        do {
            options(i, others(all[at[i]], all, m == 3 ? 2 : 3));
            fair = true;
            if (at[i] >= 4 && at[i] <= 6) for (int k = 0; k < opt[i].length; k++) for (int q = 4; q <= 6; q++) fair &= k == yes[i] || q >= m || !opt[i][k].equals(all[q]);
        } while (!fair);
        aloud[i] = English.place(at[i]);
        answer[i] = en(aloud[i]);
        why[i] = "«" + English.PLACE[at[i]] + "» значит «" + English.PLACE_RU[at[i]] + "».";
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        for (int k = -9; k < 20; k++) line(c, k * 44, -400, k * 44, 172, 10, 0x22C08A5A);
        gbox(c, -500, 172, 1100, 800, 0, 0xFFC8946A, 0xFFA87450);
    }

    /** A cardboard box; part 0 is all of it, 1 the back and the dark inside, 2 the front. */
    private static void crate(Canvas c, float x, float y, int part) {
        if (part != 2) {
            obox(c, x - 50, y - 62, x + 50, y - 20, 5, part == 1 ? 0xFF6A4222 : 0xFFD8A46A);
        }
        if (part != 1) {
            obox(c, x - 54, y - 42, x + 54, y + 34, 6, 0xFFE0AC70);
            rect(c, x - 9, y - 40, x + 9, y + 32, 0x66FFF0C0);
        }
    }

    protected void board(Canvas c, int i) {
        String s = en(joy[i] > 0 ? aloud[i] : "Where is the cat?");
        text(c, s, MX, 30, fit(s, 28, 440), joy[i] > 0 ? 0xFF2F8A4A : 0xFF6A4A7A);
        float x = MX, y = 150, bob = joy[i] > 0 ? Math.abs(sin(joy[i] * 9)) * 7 : 0;
        Look cat = CAT;
        switch (at[i]) {
            case 0:
                crate(c, x, y, 1);
                Look.draw(c, cat, x, y - 38 - bob, 26, 0, 0, HAPPY);
                crate(c, x, y, 2);
                break;
            case 1:
                crate(c, x, y + 32, 0);
                Look.draw(c, cat, x, y - 53 - bob * 0.5f, 22, 0, 0, HAPPY);
                break;
            case 2:
                // the box stands on two stones
                Look.draw(c, cat, x, 172 - bob * 0.3f, 21, 0, 0, HAPPY);
                for (int e = -1; e <= 1; e += 2) obox(c, x + e * 66 - 14, 118, x + e * 66 + 14, 198, 6, 0xFF9A98B0);
                obox(c, x - 86, 56, x + 86, 124, 7, 0xFFE0AC70);
                rect(c, x - 10, 58, x + 10, 122, 0x66FFF0C0);
                break;
            case 3:
                Look.draw(c, cat, x + 40, y - 52 - bob, 27, 0, 0, HAPPY);
                crate(c, x, y + 10, 0);
                break;
            case 4:
                crate(c, x - 50, y + 10, 0);
                Look.draw(c, cat, x + 58, y + 8 - bob, 26, 0, 0, HAPPY);
                break;
            case 5:
                crate(c, x - 104, y + 10, 0);
                crate(c, x + 104, y + 10, 0);
                Look.draw(c, cat, x, y + 8 - bob, 25, 0, 0, HAPPY);
                break;
            case 6:
                crate(c, x, y - 16, 0);
                Look.draw(c, cat, x + 12, y + 18 - bob, 25, 0, 0, HAPPY);
                break;
            default:
                crate(c, x, y + 20, 0);
                line(c, x, 74, x, 60, 3, INK);
                for (int e = -1; e <= 1; e += 2) dot(c, x + e * 24, 58, 15, e < 0 ? 0xFFFF6F8A : 0xFF5FB4FF);
                Look.draw(c, cat, x, 82 + sin(time * 3) * 3, 20, 0, 0, HAPPY);
        }
        buttons(c, i, 0xFF8A6AD8);
    }

    private static final Look CAT = new Look(5, Look.CAT, 0, 0, 0, 0, 0);
}
