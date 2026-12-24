package com.elbowroom.game;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.MiniGame.clamp;

import android.graphics.Canvas;

import java.util.List;

/** After a lesson: every mistake once more, with the right answer and the rule, to read in peace. */
final class Review {
    private static final float TOP = 104, CARD = 176;
    private final Shell s;
    private final Ui ui;
    int who;
    float scroll;
    private float speed;

    Review(Shell shell) {
        s = shell;
        ui = shell.ui;
    }

    private Lesson lesson() {
        return s.game instanceof Lesson ? (Lesson) s.game : null;
    }

    /** Mistakes of all the people in the last game. */
    int count() {
        Lesson g = lesson();
        int k = 0;
        if (g != null) for (int i = 0; i < s.humans && i < g.n; i++) k += g.slips.get(i).size();
        return k;
    }

    /** Opens at the first player who has something to read. */
    void open() {
        scroll = speed = who = 0;
        Lesson g = lesson();
        if (g != null) while (who < s.humans - 1 && g.slips.get(who).isEmpty()) who++;
    }

    void drag(float dy) {
        scroll -= dy;
        speed = speed * 0.6f - dy * 60 * 0.4f;
    }

    void step(float dt) {
        scroll += speed * dt;
        speed *= (float) Math.exp(-4 * dt);
    }

    void draw(Canvas c) {
        float W = s.W, H = 720;
        bg(c, W, H, 0xFF2F7A6A, 0xFF1A4A48);
        Lesson g = lesson();
        if (g == null) {
            s.go(Shell.MENU);
            return;
        }
        who = Math.min(who, s.humans - 1);
        List<Lesson.Slip> all = g.slips.get(who);
        int cols = W > 1200 ? 2 : 1, rows = (all.size() + cols - 1) / cols;
        float w = (W - 60 - 18 * (cols - 1)) / cols, max = Math.max(0, rows * (CARD + 16) + 24 - (H - TOP));
        scroll = clamp(scroll, 0, max);
        for (int q = 0; q < all.size(); q++) {
            Lesson.Slip e = all.get(q);
            float in = clamp(s.at * 4 - q * 0.1f, 0, 1), l = 30 + q % cols * (w + 18), t = TOP + 16 + q / cols * (CARD + 16) - scroll + (1 - in) * (1 - in) * 80;
            if (t > H || t + CARD < TOP) continue;
            obox(c, l, t, l + w, t + CARD, 20, 0xFFFFF8E4);
            gbox(c, l, t, l + w, t + 62, 18, 0xFFFFE9A8, 0xFFFFD97A);
            Lesson.spell(c, e.answer, l + w / 2, t + 32, 38, w - 40, 0xFF3A2A5E, 0xFFE8344F, e.accent, null);
            para(c, e.why, l + w / 2, t + 88, 21, w - 40, 0xFF4A3F68);
        }
        if (all.isEmpty()) {
            critter(c, who, W / 2, 360, 70, 0, 0, HAPPY);
            otext(c, "NO MISTAKES!", W / 2, 500, 44, GOLD);
        }
        if (max > 0) box(c, W - 12, TOP + 12 + (H - TOP - 110) * scroll / max, W - 5, TOP + 92 + (H - TOP - 110) * scroll / max, 4, 0xAAFFFFFF);
        gbox(c, -80, -80, W + 80, TOP - 6, 0, 0xFF3B2470, 0xFF1F4F4C);
        rect(c, -80, TOP - 6, W + 80, TOP - 1, 0xFF1D1138);
        if (ui.round(c, Ui.BACK, 50, 48, 30, Ui.GREY)) {
            s.go(Shell.RESULT);
            return;
        }
        float r = s.humans > 1 ? W * 0.5f : W - 30, size = fit("LEARN FROM MISTAKES", 32, r - 120);
        text(c, "LEARN FROM MISTAKES", 100 + width("LEARN FROM MISTAKES", size) / 2, 48, size, 0xFFFFE9A8);
        if (s.humans > 1) {
            String[] nm = new String[s.humans];
            for (int i = 0; i < nm.length; i++) nm[i] = Tr.t(NAME[i]) + ": " + g.slips.get(i).size();
            int was = who;
            who = ui.tabs(c, nm, who, r + 10, 48, W - 34 - r - 10, 54);
            if (was != who) {
                scroll = speed = 0;
                s.at = 0.2f;
            }
        }
    }
}
