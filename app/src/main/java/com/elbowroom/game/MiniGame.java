package com.elbowroom.game;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import java.util.Random;

/**
 * Base class of all games. A game never knows whether a seat is a thumb or a robot: both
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
    /** A full-size game with a stick and two buttons, see {@link BigGame}. */
    public static final int FULL = 4;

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
    /** Surroundings and ground, see {@link Scene}; -1 for none. */
    public int theme = -1;
    protected int ground = -1;
    /** Timed games may pay double in their last ten seconds. */
    protected boolean rushes;
    public boolean rush;
    /** Power-up seconds left per player. */
    public final float[] fast = new float[4], shield = new float[4], big = new float[4], slowed = new float[4], twice = new float[4];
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
                    sx[i] = sy[i] = fast[i] = shield[i] = big[i] = slowed[i] = twice[i] = 0;
                }
                startHeat();
                snd(Sfx.BELL);
            }
            return;
        }
        t += dt;
        for (int i = 0; i < n; i++) {
            fast[i] -= dt;
            shield[i] -= dt;
            big[i] -= dt;
            slowed[i] -= dt;
            twice[i] -= dt;
        }
        if (rushes && !rush && limit - t < 10) {
            rush = true;
            snd(Sfx.HURRY);
        }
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
        fx.burst(x, y, Art.COL[i], 24, 440);
        fx.stars(x, y, Art.GOLD, 5);
        fx.shake = 14;
        fx.punch = 1;
        snd(Sfx.LOSE);
        if (human[i] && !mute) Sfx.vibrate(90);
        if (heats > 1) for (int j = 0; j < n; j++) if (!out[j]) score[j]++;
        if (alive() <= 1) endHeat();
    }

    /** Takes a heart; kills on the last one. */
    protected final void hurt(int i, float x, float y) {
        if (out[i] || lives == null) return;
        if (shield[i] > 0) {
            shield[i] = 0;
            fx.wave(x, y, 90, 0xFF7FE8FF);
            fx.say(x, y - 40, "BLOCKED", 26, 0xFF9FF0FF);
            snd(Sfx.METAL);
            return;
        }
        lives[i]--;
        fx.punch = Math.max(fx.punch, 0.5f);
        fx.burst(x, y, Art.COL[i], 10, 300);
        fx.shake = 8;
        if (lives[i] <= 0) kill(i, x, y);
        else {
            snd(Sfx.HIT);
            if (human[i] && !mute) Sfx.vibrate(35);
        }
    }

    /** What a point is worth to player i right now. */
    protected final int bonus(int i) {
        return (rush ? 2 : 1) * (twice[i] > 0 ? 2 : 1);
    }

    protected final void hearts(int k) {
        lives = new int[4];
        for (int i = 0; i < 4; i++) lives[i] = k;
        elim = true;
    }

    protected final void gain(int i, float pts, float x, float y) {
        if (pts > 0) pts *= bonus(i);
        score[i] += pts;
        int p = Math.round(pts);
        fx.say(x, y, (p >= 0 ? "+" : "") + p, 30 + Math.min(16, p * 1.5f), p >= 0 ? rush || twice[i] > 0 ? Art.GOLD : Art.LIGHT[i] : 0xFFFF8080);
        if (p > 0) fx.stars(x, y, Art.LIGHT[i], Math.min(5, 1 + p));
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

    // ---------------------------------------------------------------- power-ups

    public static final int FAST = 0, SHIELD = 1, BIG = 2, FREEZE = 3, TWICE = 4, SPECIAL = 5, HEART = 6;
    private static final int[] GOOD_COL = {0xFFFFD23F, 0xFF5FD4FF, 0xFFFF7FBF, 0xFFBFE6FF, 0xFFFFA23F, 0xFFB98CFF, 0xFFFF5F78};
    private static final int GOODS = 3;
    private final float[] gox = new float[GOODS], goy = new float[GOODS], goAge = new float[GOODS];
    private final int[] gok = new int[GOODS];
    private float goodIn = 5;
    /** Kinds of power-ups that may appear in this game; empty for none. */
    protected int[] goods = {};

    /** Spawns power-ups in the arena and hands them to whoever touches them. Call from update. */
    protected final void goods(float dt, float[] x, float[] y, float reach) {
        if (goods.length == 0) return;
        goodIn -= dt;
        if (goodIn < 0) {
            goodIn = rr(4, 7.5f);
            for (int k = 0; k < GOODS; k++) if (goAge[k] <= 0) {
                goAge[k] = 9;
                gok[k] = goods[ri(goods.length)];
                goodSpot(k);
                fx.wave(gox[k], goy[k], 60, GOOD_COL[gok[k]]);
                snd(Sfx.BUBBLE);
                break;
            }
        }
        for (int k = 0; k < GOODS; k++) {
            if (goAge[k] <= 0) continue;
            goAge[k] -= dt;
            for (int i = 0; i < n; i++) if (!out[i] && dist(x[i], y[i], gox[k], goy[k]) < reach + 26) {
                goAge[k] = 0;
                take(i, gok[k], gox[k], goy[k]);
                break;
            }
        }
    }

    private void goodSpot(int k) {
        float[] p = {cx, cy};
        for (int tries = 0; tries < 20; tries++) {
            p[0] = cx + rr(-0.4f, 0.4f) * aw;
            p[1] = cy + rr(-0.36f, 0.36f) * ah;
            if (goodPlace(p)) break;
        }
        gox[k] = p[0];
        goy[k] = p[1];
    }

    /** Lets a game reject or move a spot for a power-up. */
    protected boolean goodPlace(float[] p) {
        return true;
    }

    /** Position of the nearest power-up for robots, or null. */
    protected final float[] nearGood(float x, float y, float within) {
        float[] best = null;
        for (int k = 0; k < GOODS; k++) if (goAge[k] > 0) {
            float d = dist(x, y, gox[k], goy[k]);
            if (d < within) {
                within = d;
                best = new float[]{gox[k], goy[k]};
            }
        }
        return best;
    }

    protected final void take(int i, int kind, float x, float y) {
        snd(Sfx.POWER);
        fx.stars(x, y, GOOD_COL[kind], 8);
        fx.wave(x, y, 90, GOOD_COL[kind]);
        String[] what = {"SPEED!", "SHIELD!", "GIANT!", "FREEZE!", "DOUBLE POINTS!", "", "+1 HEART"};
        if (kind != SPECIAL) fx.say(x, y - 34, what[kind], 30, GOOD_COL[kind]);
        switch (kind) {
            case FAST: fast[i] = 5; break;
            case SHIELD: shield[i] = 12; break;
            case BIG: big[i] = 6; break;
            case TWICE: twice[i] = 8; break;
            case HEART: if (lives != null) lives[i] = Math.min(4, lives[i] + 1); break;
            case FREEZE: for (int j = 0; j < n; j++) if (j != i) slowed[j] = 3; break;
            default:
        }
        picked(i, kind);
    }

    /** Called after a power-up was taken; games with a SPECIAL one act here. */
    protected void picked(int i, int kind) {}

    /** Speed factor of player i. */
    protected final float pace(int i) {
        return (fast[i] > 0 ? 1.42f : 1) * (slowed[i] > 0 ? 0.55f : 1);
    }

    protected final float girth(int i) {
        return big[i] > 0 ? 1.4f * Math.min(1, big[i] * 3) + 1 - Math.min(1, big[i] * 3) : 1;
    }

    protected final void drawGoods(Canvas c) {
        for (int k = 0; k < GOODS; k++) {
            if (goAge[k] <= 0 || goAge[k] < 2 && (int) (goAge[k] * 8) % 2 == 0) continue;
            float in = Math.min(1, (9 - goAge[k]) * 5), y = goy[k] - 12 + sin(Art.time * 4 + k) * 5, x = gox[k];
            Art.shadow(c, x, goy[k] + 20, 22 * in);
            Art.glow(c, x, y, 58 * in, Art.alpha(GOOD_COL[gok[k]], 0.55f));
            Art.dot(c, x, y, 23 * in, GOOD_COL[gok[k]]);
            goodIcon(c, gok[k], x, y, 13 * in);
        }
    }

    /** Symbol of a power-up. */
    protected void goodIcon(Canvas c, int kind, float x, float y, float s) {
        int w = Art.WHITE, d = 0xFF3A2558;
        switch (kind) {
            case FAST:
                float[] z = {x + s * 0.3f, y - s, x - s * 0.7f, y + s * 0.15f, x - s * 0.05f, y + s * 0.15f, x - s * 0.3f, y + s, x + s * 0.7f, y - s * 0.2f, x + s * 0.05f, y - s * 0.2f};
                Art.poly(c, d, z, 6);
                break;
            case SHIELD:
                float[] h = {x - s * 0.8f, y - s * 0.8f, x, y - s, x + s * 0.8f, y - s * 0.8f, x + s * 0.7f, y + s * 0.25f, x, y + s, x - s * 0.7f, y + s * 0.25f};
                Art.poly(c, d, h, 6);
                Art.line(c, x, y - s * 0.55f, x, y + s * 0.5f, s * 0.24f, w);
                break;
            case BIG:
                for (int q = -1; q <= 1; q += 2) Art.arrow(c, x + q * s * 0.62f, y, s * 0.62f, q > 0 ? 0 : 3.1416f, d);
                break;
            case FREEZE:
                for (int q = 0; q < 3; q++) Art.line(c, x - cos(q * 1.047f) * s * 0.85f, y - sin(q * 1.047f) * s * 0.85f, x + cos(q * 1.047f) * s * 0.85f, y + sin(q * 1.047f) * s * 0.85f, s * 0.24f, 0xFF2F7BD0);
                break;
            case TWICE:
                Art.text(c, "x2", x, y, s * 1.5f, d);
                break;
            case HEART:
                Art.heart(c, x, y, s * 0.8f, w);
                break;
            default:
                Art.star(c, x, y, s, 0, Art.GOLD);
        }
    }

    /** Glows and bubbles that show which power-ups player i has. Draw right after the player. */
    protected final void aura(Canvas c, int i, float x, float y, float r) {
        if (fast[i] > 0 && chance(0.4f)) fx.puff(x, y + r * 0.6f, 0x99FFE27A);
        if (slowed[i] > 0) {
            Art.circ(c, x, y, r * 1.12f, 0x66BFE6FF);
            for (int q = 0; q < 3; q++) Art.star(c, x + cos(q * 2.1f + 1) * r * 0.8f, y + sin(q * 2.1f + 1) * r * 0.7f, r * 0.2f, q, 0xFFE8F8FF);
        }
        if (shield[i] > 0 && (shield[i] > 2 || (int) (shield[i] * 7) % 2 == 0)) {
            Art.circ(c, x, y, r * 1.45f, 0x335FD4FF);
            Art.ring(c, x, y, r * 1.45f, 3.5f, 0xCC9FF0FF);
            Art.arc(c, x, y, r * 1.22f, 205, 50, 4, 0xCCFFFFFF);
        }
        if (twice[i] > 0) Art.otext(c, "x2", x + r, y - r * 1.25f, 20, Art.GOLD);
    }

    // ---------------------------------------------------------------- picture

    private static final int EDGE = 16;
    private static final Bitmap[] PLATE = new Bitmap[2];
    /** What each picture shows, see {@link #place}. */
    private static final String[] SHOWS = new String[2];
    private static int turnPlate;
    private static final RectF WHOLE = new RectF();
    private static final Paint COPY = new Paint(Paint.FILTER_BITMAP_FLAG);
    private int plate = -1;

    private String place;

    /** Does every game of this kind play in front of the same picture? Then the one of the preview serves the game as well. */
    protected boolean sameScenery() {
        return true;
    }

    private String place() {
        StringBuilder b = new StringBuilder(getClass().getName()).append(n).append('/').append(W);
        if (this instanceof PadGame) {
            // the panels turn towards the people
            for (int i = 0; i < n; i++) b.append(human[i] ? '+' : '-').append(upsideDown(i) ? '^' : '_');
            if (this instanceof Lesson) for (int i = 0; i < n; i++) b.append(((Lesson) this).grade[i]);
        }
        if (!sameScenery()) b.append('#').append(System.identityHashCode(this));
        return b.toString();
    }

    /** Everything that never moves. Painted once per game, so it may be detailed. */
    protected void scenery(Canvas c) {
        if (theme >= 0) Scene.paint(c, theme, W, H, getClass().getName().hashCode());
        else Art.bg(c, W, H, 0xFF5B4A8C);
        if (ground >= 0) Scene.floor(c, ground, ax, ay, ax + aw, ay + ah - 4, 26, 15, getClass().getName().hashCode() + 7);
    }

    /** Draws only what stands around the game; the result screen uses it too. */
    public final void backdrop(Canvas c) {
        // Full-size games paint their own world.
        if (this instanceof BigGame) return;
        if (place == null) place = place();
        if (plate < 0 || !place.equals(SHOWS[plate])) {
            plate = place.equals(SHOWS[0]) ? 0 : place.equals(SHOWS[1]) ? 1 : -1;
            if (plate >= 0) turnPlate = plate;
        }
        if (plate < 0) {
            plate = turnPlate = 1 - turnPlate;
            SHOWS[plate] = place;
            float s = Math.min(Art.fine ? 1.5f : 1, Art.res), keep = Art.res;
            int pw = Math.round((W + EDGE * 2) * s), ph = Math.round((H + EDGE * 2) * s);
            if (PLATE[plate] == null || PLATE[plate].getWidth() != pw || PLATE[plate].getHeight() != ph) PLATE[plate] = Bitmap.createBitmap(pw, ph, Bitmap.Config.ARGB_8888);
            Canvas m = new Canvas(PLATE[plate]);
            m.scale(s, s);
            m.translate(EDGE, EDGE);
            Art.res = s;
            scenery(m);
            // Part of the picture, so that it does not cost a full-screen layer in every frame.
            Art.vignette(m, W, H);
            Art.res = keep;
        }
        WHOLE.set(-EDGE, -EDGE, W + EDGE, H + EDGE);
        c.drawBitmap(PLATE[plate], null, WHOLE, COPY);
        if (theme >= 0) Scene.air(c, theme, W, H);
    }

    /** Draws the whole game: scenery, moving air, the game itself. */
    public final void render(Canvas c) {
        backdrop(c);
        draw(c);
    }

    /** Forgets the painted scenery, for example when a player changed colour. */
    public static void repaint() {
        SHOWS[0] = SHOWS[1] = null;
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
