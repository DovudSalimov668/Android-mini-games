package com.elbowroom.game.school;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.school.English.en;

import android.graphics.Canvas;

import com.elbowroom.game.*;

/** A telephone exchange: connect English words with Russian ones. */
public class PhoneLines extends WordThreads {
    @Override
    void ask(int i) {
        String[] all = English.WORDS[grade[i]].clone();
        for (int k = 0; k < all.length; k++) all[k] = en(all[k]);
        deal(i, all);
    }

    @Override
    String reason(int i, String a, String b) {
        return "«" + a.substring(1) + "» – это «" + b + "». Повтори вслух три раза.";
    }

    @Override
    void joined(int i, String word) {
        say(i, word.substring(1));
    }

    @Override
    String heading(int i) {
        return "connect the word with its meaning";
    }

    @Override
    protected void backdrop(Canvas c, int i) {
        gbox(c, -500, -400, 1100, 800, 0, 0xFFD8ECFF, 0xFFA8C8F0);
        for (int k = -6; k < 16; k++) line(c, -400, k * 40, 1000, k * 40, 2, 0x334F7AB8);
        for (int k = 0; k < 4; k++) circ(c, MX, ry(k), 5, 0x554F7AB8);
    }
}
