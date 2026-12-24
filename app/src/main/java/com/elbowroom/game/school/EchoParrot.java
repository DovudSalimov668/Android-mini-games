package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.school.English.en;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** The parrot says an English word to everybody at once. What does it mean? */
public class EchoParrot extends Choice {
    private static final float ROUND = 9;
    private int round = -1, level = 3, word;
    private float age;
    /** The round that player i has finished, waiting for the others. */
    private final int[] served = {-1, -1, -1, -1};
    private final boolean[] rest = new boolean[4];
    private Bag words;

    protected void init() {
        theme = Scene.SEA;
        paper = 0xFFFFE9B8;
        desk = 0xFF2F8A7A;
        span = 0.8f;
        // one voice for all: the words are those of the youngest
        for (int i = 0; i < n; i++) level = Math.min(level, grade[i]);
        words = new Bag(English.WORDS[level].length);
        next();
        begin(80);
    }

    private void next() {
        round++;
        word = words.next();
        age = 0;
    }

    private String english() {
        return English.WORDS[level][word].split("=")[0];
    }

    void ask(int i) {
        if (served[i] == round) {
            rest[i] = true;
            return;
        }
        served[i] = round;
        rest[i] = false;
        String[] all = English.WORDS[level], ru = new String[all.length];
        for (int k = 0; k < ru.length; k++) ru[k] = all[k].split("=")[1];
        bag[i] = words;
        at[i] = word;
        options(i, others(ru[word], ru, 2));
        aloud[i] = english();
        answer[i] = en(aloud[i] + " – " + ru[word]);
        why[i] = "Попугай сказал «" + aloud[i] + "». По-русски это «" + ru[word] + "».";
    }

    @Override
    void touch(int i, float x, float y) {
        if (rest[i]) return;
        if (y < 200) {
            say(i, english());
            return;
        }
        int was = right[i] + wrong[i];
        for (int k = 0; k < 3; k++) if (in(x, y, bx(i, k), by(i, k), bw(i) + 8, bh(i) + 8)) {
            if (k == yes[i]) win(i, bx(i, k), by(i, k) - 50);
            else lose(i, answer[i], why[i]);
            break;
        }
        // whoever is wrong hears it again; the others keep their quiet
        if (right[i] + wrong[i] > was && wrong[i] > 0 && card[i] > 0) say(i, english());
    }

    @Override
    protected void think(int i, float dt) {
        if (!rest[i]) super.think(i, dt);
    }

    @Override
    void life(float dt) {
        float was = age;
        age += dt;
        if (was < 0.35f && age >= 0.35f || was < 3.6f && age >= 3.6f) for (int i = 0; i < n; i++) if (human[i]) {
            say(i, english());
            break;
        }
        int waiting = 0;
        for (int i = 0; i < n; i++) if (rest[i]) waiting++;
        if (waiting < n && (waiting == 0 || age < ROUND)) return;
        next();
        for (int i = 0; i < n; i++) if (card[i] <= 0 && joy[i] <= 0 && !stale[i]) ask(i);
    }

    @Override
    protected int goal() {
        return 10;
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFFFFE08A, 0xFFFFB87A);
        dot(c, 540, 60, 34, 0xFFFFF4C8);
        Scene.palm(c, 150, 214, 1.15f);
        Scene.hills(c, 700, 330, 60, 0xFF3FA88A, 7);
    }

    private static void parrot(Canvas c, float x, float y, boolean talks) {
        float open = talks ? 5 + 5 * sin(time * 22) : 0;
        line(c, x - 90, y + 58, x + 90, y + 58, 13, INK);
        line(c, x - 90, y + 58, x + 90, y + 58, 7, 0xFFA8683A);
        opoly(c, 0xFF3F8AE8, 4, new float[]{x - 14, y + 40, x + 14, y + 40, x + 8, y + 104, x - 8, y + 104}, 4);
        oval(c, x, y + 10, 38, 52, INK);
        oval(c, x, y + 10, 34, 48, 0xFFE8453F);
        for (int e = -1; e <= 1; e += 2) {
            oval(c, x + e * 31, y + 18, 14, 34, INK);
            oval(c, x + e * 31, y + 18, 11, 31, e < 0 ? 0xFFFFC23F : 0xFF3FB86A);
        }
        circ(c, x, y - 34, 33, INK);
        circ(c, x, y - 34, 29, 0xFFF0574A);
        for (int e = -1; e <= 1; e += 2) {
            circ(c, x + e * 13, y - 40, 10, WHITE);
            circ(c, x + e * 13, y - 39, 5, INK);
        }
        opoly(c, 0xFFFFB02E, 4, new float[]{x - 11, y - 30 - open * 0.3f, x + 11, y - 30 - open * 0.3f, x, y - 14}, 3);
        if (open > 0) opoly(c, 0xFFE8902E, 3, new float[]{x - 8, y - 22 + open, x + 8, y - 22 + open, x, y - 12 + open}, 3);
        for (int k = -1; k <= 1; k++) line(c, x + k * 7, y - 62, x + k * 13, y - 78, 6, k == 0 ? 0xFFFFC23F : 0xFF3F8AE8);
    }

    protected void board(Canvas c, int i) {
        boolean talks = age > 0.35f && age < 1.3f || age > 3.6f && age < 4.5f;
        parrot(c, 250, 96, talks);
        if (talks) for (int k = 0; k < 3; k++) arc(c, 268, 66, 34 + k * 14, -38, 76, 5, alpha(0xFF3A2A5E, 0.75f - k * 0.2f));
        // written as well after a while, and at once when the sound is off
        boolean write = rest[i] || joy[i] > 0 || age > 5 || Sfx.soundVol == 0 || !human[i];
        obox(c, 356, 40, 578, 122, 22, 0xFFFFFFFF);
        text(c, write ? en(english()) : "listen...", 467, 81, fit(write ? en(english()) : "listen...", 38, 200), write ? 0xFF3A2A5E : 0xFFA89AC8);
        text(c, rest[i] ? "waiting for the others" : "tap the parrot to hear it again", 467, 148, fit(rest[i] ? "waiting for the others" : "tap the parrot to hear it again", 21, 232), 0xFF8A5A3A);
        if (opt[i] != null) buttons(c, i, rest[i] ? 0xFFB0A8C8 : 0xFF2FA890);
    }
}
