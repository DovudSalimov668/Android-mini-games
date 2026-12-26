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
        ps[i] = Math.min((r - l - m * 2 - 12) / PW, (b - t - m * 2 - 14) / PH);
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
        return (y - oy[i] + 4) / ps[i] * (upsideDown(i) ? -1 : 1) + PH / 2;
    }

    protected final float worldX(int i, float x) {
        return ox[i] + (x - PW / 2) * ps[i] * (upsideDown(i) ? -1 : 1);
    }

    protected final float worldY(int i, float y) {
        return oy[i] - 4 + (y - PH / 2) * ps[i] * (upsideDown(i) ? -1 : 1);
    }

    protected final void pop(int i, float x, float y, int col, int count) {
        fx.burst(worldX(i, x), worldY(i, y), col, count, 260);
    }

    protected final void point(int i, float pts, float x, float y, String word) {
        if (pts > 0 && bonus(i) > 1) {
            pts *= bonus(i);
            if (word.startsWith("+")) word = "+" + Math.round(pts);
        }
        score[i] += pts;
        fx.say(worldX(i, x), worldY(i, y), word, 36 * Math.min(1.3f, ps[i]), pts > 0 ? rush ? Art.GOLD : Art.LIGHT[i] : 0xFFFF8080);
        if (pts > 0) fx.stars(worldX(i, x), worldY(i, y), Art.LIGHT[i], 3);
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

    /** Paints the inside of a panel, once. The panel may be wider or taller than the 600 x 340 box, so walls should reach well outside it. */
    protected void backdrop(Canvas c, int i) {}

    @Override
    protected final void scenery(Canvas c) {
        if (theme >= 0) Scene.paint(c, theme, W, H, getClass().getName().hashCode());
        else {
            Art.bg(c, W, H, desk);
            Art.dots(c, W, H, 90, 12, 0x14FFFFFF);
        }
        if (n == 3 && human[1]) {
            Art.title(c, "3 / 4", W / 4, H / 4 - 20, 90, Art.alpha(Art.WHITE, 0.6f));
            Art.text(c, "this corner is taken by a ghost", W / 4, H / 4 + 64, 22, Art.alpha(Art.WHITE, 0.6f));
        }
        for (int i = 0; i < n; i++) {
            float l = bl[i], t = bt2[i], r = br[i], b = bb[i] - 8;
            Art.slab(c, l, t, r, b, 26, 8, Art.COL[i]);
            Art.box(c, l + 9, t + 9, r - 9, b - 9, 19, Art.edge(Art.COL[i]));
            Art.gbox(c, l + 12, t + 12, r - 12, b - 12, 16, Art.light(paper, 0.2f), Art.shade(paper, 0.09f));
            c.save();
            c.clipRect(l + 12, t + 12, r - 12, b - 12);
            enter(c, i);
            backdrop(c, i);
            c.restore();
            Grain.rub(c, Grain.CLOUDS, l + 12, t + 12, r - 12, b - 12, 16, 1.9f, 1.9f, 0, 0x16201038);
            Art.gbox(c, l + 12, t + 12, r - 12, t + 30, 14, 0x40201030, 0x00201030);
        }
    }

    private void enter(Canvas c, int i) {
        c.translate(ox[i], oy[i] - 4);
        if (upsideDown(i)) c.rotate(180);
        c.scale(ps[i], ps[i]);
        c.translate(-PW / 2, -PH / 2);
    }

    @Override
    public final void draw(Canvas c) {
        for (int i = 0; i < n; i++) {
            c.save();
            c.clipRect(bl[i] + 12, bt2[i] + 12, br[i] - 12, bb[i] - 20);
            enter(c, i);
            float hop = mood(i) == Art.HAPPY ? Math.abs(sin(Art.time * 9)) * 7 : 0;
            Art.shadow(c, 58, 152, 30);
            Art.critter(c, i, 58, 120 - hop, 31, 0.6f, 0, mood(i));
            if (lives != null) {
                for (int k = 0; k < 4; k++) if (k < lives[i]) Art.heart(c, 58, 182 + k * 33, 12, 0xFFFF4F6D);
            } else {
                String s = scoreText(i);
                Art.otext(c, s, 58, 194, Art.fit(s, 44, 84), rush ? Art.GOLD : Art.COL[i]);
            }
            panel(c, i);
            c.restore();
            if (out[i]) Art.box(c, bl[i] + 8, bt2[i] + 8, br[i] - 8, bb[i] - 16, 18, 0x66201030);
        }
    }
}
