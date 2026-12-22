package com.elbowroom.game;

import android.graphics.Canvas;

import java.util.Random;

/**
 * Base class of all fifty games. A game never knows whether a seat is a thumb or a robot: both
 * arrive through {@link #btn}, {@link #stick} and {@link #point}. World units: 720 high, 960-1700 wide.
 */
public abstract class MiniGame {
    /** One big button per player. */
    public static final int BTN = 0;
    /** Drag anywhere in your corner to steer. */
    public static final int STICK = 1;
    /** Each player gets a private panel. */
    public static final int PAD = 2;
    /** Players take turns on one shared board. */
    public static final int TURN = 3;

    public int n = 4;
    public boolean[] human = new boolean[4];
    public float W, H, ax, ay, aw, ah, cx, cy;
    public Random rnd;
    /** Seconds played, and the limit at which the game ends by itself. */
    public float t, limit = 40;
    /** True when the last one standing wins. */
    public boolean elim;
    public final float[] score = new float[4];
    public final boolean[] out = new boolean[4];
    public final float[] outAt = new float[4];
    /** Non-null when the game uses hearts. */
    public int[] lives;
    public final boolean[] held = new boolean[4];
    public final float[] heldFor = new float[4];
    /** Steering vector per player, length 0..1. */
    public final float[] sx = new float[4], sy = new float[4];
    /** World position of each player's finger; valid while held. */
    public final float[] px = new float[4], py = new float[4];
    public final int[] taps = new int[4];
    public final Fx fx = new Fx();
    public boolean mute, flip;
    public float overT = -1;
    public boolean done;
    /** Heats played and planned. A game with heats pays one point for every rival outlived. */
    public int heat = 1, heats = 1;
    private float interval;
    /** Robot skill, 0..1, and a scratch timer per robot. */
    protected final float[] sk = new float[4], bt = new float[4];

    // ---------------------------------------------------------------- lifecycle

    public final void setup(int players, boolean[] humans, float w, float h, float skill, long seed, boolean quiet, boolean flipTop) {
        n = players;
        W = w;
        H = h;
        mute = quiet;
        flip = flipTop;
        rnd = new Random(seed);
        for (int i = 0; i < 4; i++) {
            human[i] = humans != null && humans[i];
            sk[i] = clamp(skill + rr(-0.1f, 0.1f), 0.1f, 0.98f);
            bt[i] = rr(0.1f, 0.6f);
        }
        ax = 130;
        ay = 52;
        aw = W - 260;
        ah = H - 68;
        cx = ax + aw / 2;
        cy = ay + ah / 2;
        layout();
        init();
    }

    protected void layout() {}

    protected abstract void init();

    protected abstract void update(float dt);

    public abstract void draw(Canvas c);

    protected void press(int i) {}

    protected void release(int i) {}

    /** Shared-board tap (TURN games). */
    protected void tap(float x, float y) {}

    /** Decide what robot i does this tick. */
    protected abstract void bot(int i, float dt);

    /** Called once when time is up or someone has won. */
    protected void ending() {}

    public final void step(float dt) {
        if (done) return;
        if (overT >= 0) {
            overT += dt;
            fx.update(dt);
            if (overT > 1.4f) done = true;
            return;
        }
        if (interval > 0) {
            interval -= dt;
            fx.update(dt);
            if (interval <= 0) {
                heat++;
                t = 0;
                for (int i = 0; i < n; i++) {
                    out[i] = held[i] = false;
                    sx[i] = sy[i] = 0;
                }
                startHeat();
                snd(Sfx.BELL);
            }
            return;
        }
        t += dt;
        for (int i = 0; i < n; i++) if (!human[i] && !out[i]) bot(i, dt);
        for (int i = 0; i < n; i++) if (held[i]) heldFor[i] += dt;
        if (overT < 0) update(dt);
        fx.update(dt);
        if (t >= limit && overT < 0) endHeat();
    }

    /** Sets the board up again for the next heat. */
    protected void startHeat() {}

    private void endHeat() {
        if (heat >= heats) finish();
        else if (interval <= 0) interval = 1.5f;
    }

    /** True in the short pause between two heats. */
    public final boolean between() {
        return interval > 0;
    }

    protected final void finish() {
        if (overT >= 0) return;
        overT = 0;
        ending();
    }

    // ---------------------------------------------------------------- input

    public final void btn(int i, boolean down) {
        if (i >= n || held[i] == down) return;
        if (down && (out[i] || overT >= 0 || interval > 0)) return;
        held[i] = down;
        if (down) {
            heldFor[i] = 0;
            taps[i]++;
            press(i);
        } else {
            if (!out[i] && overT < 0) release(i);
            sx[i] = sy[i] = 0;
        }
    }

    public final void stick(int i, float x, float y) {
        float l = (float) Math.sqrt(x * x + y * y);
        if (l > 1) {
            x /= l;
            y /= l;
        }
        sx[i] = x;
        sy[i] = y;
    }

    public final void point(int i, float x, float y) {
        px[i] = x;
        py[i] = y;
    }

    public void touchDown(int i, float x, float y) {
        point(i, x, y);
        btn(i, true);
    }

    public void touchMove(int i, float x, float y) {
        point(i, x, y);
    }

    public void touchUp(int i, float x, float y) {
        btn(i, false);
    }

    public final void touchTap(float x, float y) {
        if (overT < 0) tap(x, y);
    }

    // ---------------------------------------------------------------- scoring

    public final int alive() {
        int k = 0;
        for (int i = 0; i < n; i++) if (!out[i]) k++;
        return k;
    }

    protected final void kill(int i, float x, float y) {
        if (out[i]) return;
        out[i] = true;
        outAt[i] = t;
        held[i] = false;
        sx[i] = sy[i] = 0;
        fx.burst(x, y, Art.COL[i], 22, 420);
        fx.shake = 14;
        snd(Sfx.LOSE);
        if (human[i] && !mute) Sfx.vibrate(90);
        if (heats > 1) for (int j = 0; j < n; j++) if (!out[j]) score[j]++;
        if (alive() <= 1) endHeat();
    }

    /** Takes a heart; kills on the last one. */
    protected final void hurt(int i, float x, float y) {
        if (out[i] || lives == null) return;
        lives[i]--;
        fx.burst(x, y, Art.COL[i], 10, 300);
        fx.shake = 8;
        if (lives[i] <= 0) kill(i, x, y);
        else {
            snd(Sfx.HIT);
            if (human[i] && !mute) Sfx.vibrate(35);
        }
    }

    protected final void hearts(int k) {
        lives = new int[4];
        for (int i = 0; i < 4; i++) lives[i] = k;
        elim = true;
    }

    protected final void gain(int i, float pts, float x, float y) {
        score[i] += pts;
        int p = Math.round(pts);
        fx.say(x, y, (p >= 0 ? "+" : "") + p, 30, p >= 0 ? Art.LIGHT[i] : 0xFFFF8080);
        snd(pts >= 0 ? Sfx.COIN : Sfx.BUZZ);
    }

    /** Higher is better. */
    public float rankValue(int i) {
        if (elim) return out[i] ? outAt[i] : 100000 + (lives != null ? lives[i] : 0);
        return score[i];
    }

    /** 0 for first place; tied players share the better place. */
    public final int[] places() {
        int[] r = new int[n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) if (rankValue(j) > rankValue(i) + 0.001f) r[i]++;
        return r;
    }

    public String scoreText(int i) {
        return elim ? "" : String.valueOf(Math.round(score[i]));
    }

    // ---------------------------------------------------------------- geometry of the seats

    public final float cornerX(int i) {
        return i == 0 || i == 3 ? 0 : W;
    }

    public final float cornerY(int i) {
        return i == 0 || i == 2 ? H : 0;
    }

    /** True when seat i sits on the far side of the phone and reads upside down. */
    public final boolean upsideDown(int i) {
        return flip && human[i] && (i == 1 || i == 3);
    }

    /** Spreads the players over the arena: k of 1 is the arena edge, 0 its centre. */
    protected final float spawnX(int i, float k) {
        return cx + (i == 0 || i == 3 ? -1 : 1) * aw / 2 * k;
    }

    protected final float spawnY(int i, float k) {
        return cy + (i == 0 || i == 2 ? 1 : -1) * ah / 2 * k;
    }

    // ---------------------------------------------------------------- small helpers

    protected final void snd(int id) {
        if (!mute) Sfx.play(id);
    }

    protected final float rr(float a, float b) {
        return a + rnd.nextFloat() * (b - a);
    }

    protected final int ri(int k) {
        return rnd.nextInt(k);
    }

    protected final boolean chance(float p) {
        return rnd.nextFloat() < p;
    }

    /** Robot aiming error: zero-mean, `size` at the worst skill. */
    protected final float err(int i, float size) {
        return (float) rnd.nextGaussian() * size * (1.05f - sk[i]);
    }

    /** True each time robot i's timer runs out; the timer restarts between a and b seconds. */
    protected final boolean every(int i, float dt, float a, float b) {
        bt[i] -= dt;
        if (bt[i] > 0) return false;
        bt[i] = rr(a, b);
        return true;
    }

    protected final void botTap(int i) {
        btn(i, true);
        btn(i, false);
    }

    public static float clamp(float v, float a, float b) {
        return v < a ? a : v > b ? b : v;
    }

    public static float dist(float x1, float y1, float x2, float y2) {
        float dx = x1 - x2, dy = y1 - y2;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    public static float sin(float a) {
        return (float) Math.sin(a);
    }

    public static float cos(float a) {
        return (float) Math.cos(a);
    }

    public static float ang(float dx, float dy) {
        return (float) Math.atan2(dy, dx);
    }

    /** Signed difference a-b wrapped to -PI..PI. */
    public static float adiff(float a, float b) {
        float d = (a - b) % 6.2831855f;
        if (d > 3.1415927f) d -= 6.2831855f;
        if (d < -3.1415927f) d += 6.2831855f;
        return d;
    }

    public static float[] fill(float v) {
        return new float[]{v, v, v, v};
    }

    /** True when somebody reads the screen from the far side of the phone. */
    protected final boolean twoSided() {
        return upsideDown(1) || upsideDown(3);
    }

    /**
     * Words that everybody has to read. With players on both sides of the phone they appear twice,
     * once facing each side, so that nobody has to read upside down.
     */
    protected final void banner(Canvas c, String s, float y, float size, int col) {
        size = Art.fit(s, size, aw * 0.9f);
        if (!twoSided()) {
            Art.otext(c, s, cx, y, size, col);
            return;
        }
        for (int side = 0; side < 2; side++) {
            c.save();
            if (side == 1) c.rotate(180, cx, cy);
            Art.otext(c, s, cx, 2 * cy - y, size, col);
            c.restore();
        }
    }

    /** Seat whose turn it is, or -1 when everybody plays at once. */
    public int turn() {
        return -1;
    }
}
