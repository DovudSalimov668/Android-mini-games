package com.elbowroom.game;

import static com.elbowroom.game.Art.*;

import android.graphics.Canvas;

import java.util.ArrayList;
import java.util.Collections;

/**
 * A game of the school: a panel game with questions. Every player has a grade of their own, so that
 * a child and a grown-up can play against each other. After a mistake the panel shows the right
 * answer and the rule behind it, and the question comes back a little later.
 */
public abstract class Lesson extends PadGame {
    /** School year of every player, 0..3. Set by the shell before the game starts. */
    public final int[] grade = new int[4];
    public final int[] right = new int[4], wrong = new int[4];
    /** Right answers in a row. */
    protected final int[] row = new int[4];
    protected final float[] yay = new float[4], ouch = new float[4];
    /** Above zero while the panel explains a mistake. */
    protected final float[] card = new float[4];
    private final float[] cardFor = new float[4];
    private final String[] head = new String[4], rule = new String[4];
    private final int[] mark = new int[4];
    /** Seconds since the card was opened. */
    private final float[] shown = new float[4];
    /** No rush: the shell gives more time. */
    public boolean calm;
    /** One person is reading a card: the clock and the robots wait. */
    private boolean still;

    /** One mistake, to be looked at after the game. */
    public static final class Slip {
        public final String answer, why;
        public final int accent;

        Slip(String answer, String why, int accent) {
            this.answer = answer;
            this.why = why;
            this.accent = accent;
        }
    }

    /** What went wrong, for every player. The same mistake is kept once. */
    public final ArrayList<ArrayList<Slip>> slips = new ArrayList<ArrayList<Slip>>();

    protected Lesson() {
        for (int i = 0; i < 4; i++) slips.add(new ArrayList<Slip>());
    }

    /** Questions in random order. */
    protected final class Bag {
        private final int size;
        private final ArrayList<Integer> left = new ArrayList<Integer>();

        public Bag(int size) {
            this.size = size;
        }

        public int next() {
            if (left.isEmpty()) {
                for (int k = 0; k < size; k++) left.add(k);
                Collections.shuffle(left, rnd);
            }
            return left.remove(0);
        }

        /** What went wrong comes back after two other questions. */
        public void again(int k) {
            left.add(Math.min(2, left.size()), k);
        }
    }

    protected final void good(int i, float x, float y) {
        right[i]++;
        row[i]++;
        yay[i] = 0.7f;
        // One point for the answer, more for a row without a mistake.
        int p = row[i] >= 6 ? 3 : row[i] >= 3 ? 2 : 1;
        point(i, p, x, y, "+" + p);
        if (row[i] == 3 || row[i] == 6) {
            // beside the face, never on top of the question
            fx.say(worldX(i, 58), worldY(i, 250), Tr.f("# IN A ROW!", row[i]), 15 * Math.abs(worldX(i, 1) - worldX(i, 0)), GOLD);
            snd(Sfx.POWER);
        }
    }

    /** A mistake: shows the answer in big letters and the rule. accent is the place of a stressed vowel in the answer, or -1. */
    protected final void bad(int i, String answer, String why, int accent) {
        wrong[i]++;
        row[i] = 0;
        ouch[i] = 0.7f;
        head[i] = answer;
        rule[i] = why;
        mark[i] = accent;
        card[i] = cardFor[i] = (2.6f + why.length() * 0.022f) ;
        shown[i] = 0;
        boolean seen = slips.get(i).size() >= 40;
        for (Slip e : slips.get(i)) seen |= e.answer.equals(answer) && e.why.equals(why);
        if (!seen) slips.get(i).add(new Slip(answer, why, accent));
        snd(Sfx.BUZZ);
        if (human[i] && !mute) Sfx.vibrate(40);
    }

    protected final void bad(int i, String answer, String why) {
        bad(i, answer, why, -1);
    }

    /** Is this a good moment for the preview picture? */
    protected boolean pretty(int i) {
        return yay[i] < -0.9f;
    }

    /** Right answers that are worth three stars. */
    protected int goal() {
        return 12;
    }

    /** 0..3: enough answers, and few mistakes. */
    public final int stars(int i) {
        int all = right[i] + wrong[i];
        if (all == 0) return 0;
        float k = right[i] / (float) all;
        return right[i] >= goal() && k >= 0.9f ? 3 : right[i] >= goal() * 0.7f && k >= 0.75f ? 2 : right[i] >= goal() * 0.4f && k >= 0.5f ? 1 : 0;
    }

    /** Says an English word or sentence for the person at panel i; robots learn in silence. */
    protected final void say(int i, String s) {
        if (human[i] && !mute) Voice.say(s);
    }

    /** Would robot i know the answer? */
    protected final boolean knows(int i) {
        return chance(0.6f + 0.37f * sk[i]);
    }

    // ---------------------------------------------------------------- frame

    protected abstract void tapped(int i, float x, float y);

    protected void think(int i, float dt) {}

    protected abstract void tick(float dt);

    protected abstract void board(Canvas c, int i);

    @Override
    protected final void down(int i, float x, float y) {
        if (card[i] > 0) {
            // Read, then tap the card itself: a stray finger on the panel does not close it.
            if (shown[i] > 0.9f && x > L && x < R && y > 44 && y < 296) card[i] = 0.01f;
            return;
        }
        tapped(i, x, y);
    }

    @Override
    protected final void bot(int i, float dt) {
        if (card[i] <= 0 && !still) think(i, dt);
    }

    @Override
    protected final void update(float dt) {
        int people = 0;
        for (int i = 0; i < n; i++) if (human[i]) people++;
        still = people == 1 && human[0] && card[0] > 0.02f;
        for (int i = 0; i < n; i++) {
            yay[i] -= dt;
            ouch[i] -= dt;
            shown[i] += dt;
            // a person closes the card with a tap; robots read by the clock
            if (!still && (!human[i] || card[i] <= 0.02f)) card[i] -= dt;
        }
        if (still) t -= dt;
        else tick(dt);
    }

    @Override
    protected int mood(int i) {
        return ouch[i] > 0 ? DIZZY : yay[i] > 0 ? HAPPY : CALM;
    }

    @Override
    protected final void panel(Canvas c, int i) {
        board(c, i);
        if (card[i] <= 0) return;
        float k = clamp(shown[i] * 6, 0, 1), y = 170 + (1 - k) * (1 - k) * 300;
        rect(c, L - 12, -300, R + 300, 700, alpha(0xFF100820, 0.45f * k));
        obox(c, L + 6, y - 122, R - 6, y + 122, 22, 0xFFFFF8E4);
        gbox(c, L + 6, y - 122, R - 6, y - 40, 20, 0xFFFFE9A8, 0xFFFFD97A);
        spell(c, head[i], MX, y - 80, 50, R - L - 50, 0xFF3A2A5E, 0xFFE8344F, mark[i], null);
        para(c, rule[i], MX, y - 12, 23, R - L - 56, 0xFF4A3F68);
        if (human[i]) text(c, "tap to go on", MX, y + 105, 18, 0xFFB07A2E);
        else box(c, L + 40, y + 104, L + 40 + (R - L - 80) * clamp(card[i] / cardFor[i], 0, 1), y + 110, 3, 0xFFFFB02E);
    }

    // ---------------------------------------------------------------- pieces for the boards

    /** Letters of a word, one by one. An underscore is a gap: empty, or filled with something. accent marks a stressed vowel. */
    protected static void spell(Canvas c, String w, float x, float y, float size, float max, int col, int fillCol, int accent, String fill) {
        w = Tr.t(w);
        float all = 0;
        for (int k = 0; k < w.length(); k++) all += wide(w.charAt(k), size, fill);
        if (all > max) {
            size *= max / all;
            all = max;
        }
        float at = x - all / 2;
        for (int k = 0; k < w.length(); k++) {
            char ch = w.charAt(k);
            float d = wide(ch, size, fill), m = at + d / 2;
            if (ch == '_' && fill == null) {
                box(c, at + size * 0.05f, y - size * 0.52f, at + d - size * 0.05f, y + size * 0.52f, size * 0.16f, alpha(fillCol, 0.22f));
                frame(c, at + size * 0.05f, y - size * 0.52f, at + d - size * 0.05f, y + size * 0.52f, size * 0.16f, size * 0.06f, fillCol);
            } else if (ch == '_') text(c, fill, m, y, size, fillCol);
            else if (ch != ' ') text(c, Tr.RAW + String.valueOf(ch), m, y, size, k == accent ? fillCol : col);
            if (k == accent) line(c, m - size * 0.03f, y - size * 0.44f, m + size * 0.09f, y - size * 0.62f, size * 0.09f, fillCol);
            at += d;
        }
    }

    private static float wide(char ch, float size, String fill) {
        return ch == '_' ? fill == null ? size * 0.8f : width(fill, size) : ch == ' ' ? size * 0.32f : width(Tr.RAW + String.valueOf(ch), size);
    }

    /** A thick button with a word or a number. */
    protected final void key(Canvas c, float x, float y, float w, float h, int col, String s, float size, boolean dim) {
        slab(c, x - w / 2, y - h / 2, x + w / 2, y + h / 2, Math.min(18, h * 0.3f), 7, dim ? mix(col, 0xFF8A84A0, 0.7f) : col);
        otext(c, s, x, y, fit(s, size, w - 16), dim ? 0xFFD8D2E8 : WHITE);
    }

    /** A wooden sign for the question. */
    protected static void sign(Canvas c, float x, float y, float w, float h) {
        obox(c, x - w / 2, y - h / 2, x + w / 2, y + h / 2, 14, 0xFFC98A52);
        gbox(c, x - w / 2 + 6, y - h / 2 + 6, x + w / 2 - 6, y + h / 2 - 6, 9, 0xFFFFF6E0, 0xFFF4E2BC);
        for (int e = -1; e <= 1; e += 2) circ(c, x + e * (w / 2 - 14), y - h / 2 + 14, 3, 0xFF8A5A34);
    }

    protected static boolean in(float x, float y, float cx, float cy, float w, float h) {
        return Math.abs(x - cx) < w / 2 && Math.abs(y - cy) < h / 2;
    }
}
