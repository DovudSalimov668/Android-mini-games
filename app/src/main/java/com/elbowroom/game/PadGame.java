package com.elbowroom.game;

import android.graphics.Canvas;

/**
 * A game in which every player has a private panel, turned to face them. Panels are designed in a
 * 600 x 340 box: the first 100 units hold the player's face and score, the rest is the game.
 */
public abstract class PadGame extends MiniGame {
    public static final float PW = 600, PH = 340, L = 112, R = 590, T = 10, B = 330, MX = 351, MY = 170;
    private final float[] ox = new float[4], oy = new float[4], ps = new float[4], bl = new float[4], bt2 = new float[4],
            br = new float[4], bb = new float[4];
    /** Background of the panels. */
    protected int paper = 0xFFFFF3DA, desk = 0xFF5B3F8C;

    @Override
    protected void layout() {
        int humans = 0;
        for (int i = 0; i < n; i++) if (human[i]) humans++;
        for (int i = 0; i < n; i++) {
            if (humans == 1) {
                // Solo: a big panel for the thumb, the robots watch from the side.
                float split = W * 0.68f, h = H / (n - 1);
                if (i == 0) place(i, 0, 0, split, H);
                else place(i, split, (i - 1) * h, W, i * h);
            } else if (n == 2) {
                place(i, 0, i == 0 ? H / 2 : 0, W, i == 0 ? H : H / 2);
            } else {
                boolean left = i == 0 || i == 3, low = i == 0 || i == 2;
                place(i, left ? 0 : W / 2, low ? H / 2 : 0, left ? W / 2 : W, low ? H : H / 2);
            }
        }
    }

    private void place(int i, float l, float t, float r, float b) {
        float m = 7;
        bl[i] = l + m;
        bt2[i] = t + m;
        br[i] = r - m;
        bb[i] = b - m;
        ps[i] = Math.min((r - l - m * 2) / PW, (b - t - m * 2) / PH);
        ox[i] = (l + r) / 2;
        oy[i] = (t + b) / 2;
    }

    /** Seat whose panel contains the point, or -1. */
    public final int seatAt(float x, float y) {
        for (int i = 0; i < n; i++) if (human[i] && x >= bl[i] - 8 && x <= br[i] + 8 && y >= bt2[i] - 8 && y <= bb[i] + 8) return i;
        return -1;
    }

    private float lx(int i, float x) {
        return (x - ox[i]) / ps[i] * (upsideDown(i) ? -1 : 1) + PW / 2;
    }

    private float ly(int i, float y) {
        return (y - oy[i]) / ps[i] * (upsideDown(i) ? -1 : 1) + PH / 2;
    }

    protected final float worldX(int i, float x) {
        return ox[i] + (x - PW / 2) * ps[i] * (upsideDown(i) ? -1 : 1);
    }

    protected final float worldY(int i, float y) {
        return oy[i] + (y - PH / 2) * ps[i] * (upsideDown(i) ? -1 : 1);
    }

    protected final void pop(int i, float x, float y, int col, int count) {
        fx.burst(worldX(i, x), worldY(i, y), col, count, 260);
    }

    protected final void point(int i, float pts, float x, float y, String word) {
        score[i] += pts;
        fx.say(worldX(i, x), worldY(i, y), word, 34 * Math.min(1.3f, ps[i]), pts > 0 ? Art.LIGHT[i] : 0xFFFF8080);
        snd(pts > 0 ? Sfx.COIN : Sfx.BUZZ);
    }

    /** Finger pressed at panel position x, y. Also called by robots. */
    protected void down(int i, float x, float y) {}

    protected void move(int i, float x, float y) {}

    protected void up(int i, float x, float y) {}

    @Override
    public final void touchDown(int i, float x, float y) {
        if (out[i] || overT >= 0) return;
        taps[i]++;
        held[i] = true;
        heldFor[i] = 0;
        down(i, lx(i, x), ly(i, y));
    }

    @Override
    public final void touchMove(int i, float x, float y) {
        if (held[i] && !out[i] && overT < 0) move(i, lx(i, x), ly(i, y));
    }

    @Override
    public final void touchUp(int i, float x, float y) {
        if (!held[i]) return;
        held[i] = false;
        if (!out[i] && overT < 0) up(i, lx(i, x), ly(i, y));
    }

    protected abstract void panel(Canvas c, int i);

    protected int mood(int i) {
        return out[i] ? Art.DIZZY : Art.CALM;
    }

    @Override
    public final void draw(Canvas c) {
        Art.bg(c, W, H, desk);
        Art.dots(c, W, H, 90, 12, 0x14FFFFFF);
        if (n == 3 && human[1]) {
            Art.otext(c, "50", W / 4, H / 4 - 20, 120, Art.alpha(Art.WHITE, 0.35f));
            Art.text(c, "this corner is taken by a ghost", W / 4, H / 4 + 60, 22, Art.alpha(Art.WHITE, 0.45f));
        }
        for (int i = 0; i < n; i++) {
            Art.obox(c, bl[i], bt2[i], br[i], bb[i], 26, out[i] ? Art.mix(paper, 0xFF6B5B7D, 0.55f) : paper);
            Art.frame(c, bl[i] + 6, bt2[i] + 6, br[i] - 6, bb[i] - 6, 20, 8, Art.COL[i]);
            c.save();
            c.translate(ox[i], oy[i]);
            if (upsideDown(i)) c.rotate(180);
            c.scale(ps[i], ps[i]);
            c.translate(-PW / 2, -PH / 2);
            Art.critter(c, i, 58, 118, 30, 0.6f, 0, mood(i));
            if (lives != null) {
                for (int k = 0; k < 3; k++) if (k < lives[i]) Art.heart(c, 58, 176 + k * 34, 12, 0xFFFF4F6D);
            } else {
                String s = scoreText(i);
                Art.otext(c, s, 58, 190, Art.fit(s, 44, 84), Art.COL[i]);
            }
            panel(c, i);
            c.restore();
        }
    }
}
