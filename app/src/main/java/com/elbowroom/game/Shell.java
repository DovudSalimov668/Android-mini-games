package com.elbowroom.game;

import static com.elbowroom.game.Art.*;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import java.util.Random;

/**
 * Everything around the minigames: menus, set-up, previews, party rules, twists, scores. It knows
 * nothing about Android views, so it can be driven by tests. All coordinates are world units.
 */
public final class Shell {
    /** Small key-value store supplied by the activity. */
    public interface Store {
        int get(String key, int fallback);

        void put(String key, int value);
    }

    public static final int MENU = 0, SETUP = 1, GRID = 2, INTRO = 3, PLAY = 4, RESULT = 5, PODIUM = 6;
    public static final int NONE = 0, TURBO = 1, QUAKE = 2, CURTAIN = 3, FLY = 4, FLIP = 5, DOUBLE = 6;
    static final String[] TWIST = {"", "TURBO! Everything is faster", "EARTHQUAKE! Hold on to the phone", "CURTAIN CALL! You will not see everything",
            "THERE IS A FLY. Please ignore the fly", "UPSIDE DOWN! Same buttons, flipped world", "DOUBLE POINTS!"};
    static final int[] ROUNDS = {5, 10, 15, 50};
    static final float STEP = 1 / 60f;

    public final float H = 720;
    public float W = 1440;
    public int screen = MENU;
    public MiniGame game;
    public int gameId;
    public boolean paused;

    // saved choices
    int humans = 2, bots = 2, brain = 1, roundsAt = 1;
    boolean twists = true, table = true;
    final int[] crown = new int[Games.COUNT];
    private final Store store;

    // party
    public boolean party;
    int[] list = new int[0];
    public int round;
    int twist;
    final int[] total = new int[4], before = new int[4], earned = new int[4], tapsAll = new int[4], wins = new int[4], lasts = new int[4];
    int[] place = new int[4];

    private final Random rnd;
    private final Fx fx = new Fx();
    private final Bitmap[] thumb = new Bitmap[Games.COUNT];
    private MiniGame demo;
    private boolean thumbMade;
    private float acc, at, countdown, scroll, scrollV, flyX, flyY, flyA, flyRest;
    private int lastCount;
    private final boolean[] ready = new boolean[4];
    private int filter = -1;

    // pointers
    private static final int P = 16;
    private final int[] seatOf = new int[P];
    private final float[] ox = new float[P], oy = new float[P], qx = new float[P], qy = new float[P], sx0 = new float[P], sy0 = new float[P];
    private final boolean[] live = new boolean[P];
    private final int[] owner = {-1, -1, -1, -1};
    private boolean clicked, dragged;
    private float clickX, clickY;
    /** Fingers this touchscreen can track. */
    public int maxTouches = 10;

    public Shell(Store s, long seed) {
        store = s;
        rnd = new Random(seed);
        humans = s.get("humans", 2);
        bots = s.get("bots", 2);
        brain = s.get("brain", 1);
        roundsAt = s.get("rounds", 1);
        twists = s.get("twists", 1) == 1;
        table = s.get("table", 1) == 1;
        Sfx.sound = s.get("sound", 1) == 1;
        Sfx.music = s.get("music", 1) == 1;
        Sfx.buzz = s.get("buzz", 1) == 1;
        for (int i = 0; i < 4; i++) hat[i] = s.get("hat" + i, new int[]{6, 4, 1, 5}[i]) % HATS;
        for (int i = 0; i < Games.COUNT; i++) crown[i] = s.get("crown" + i, 0);
        fixCounts();
        Sfx.tune(Sfx.SONG_MENU);
    }

    private void fixCounts() {
        humans = Math.max(1, Math.min(4, humans));
        bots = Math.max(0, Math.min(3, bots));
        if (humans + bots > 4) bots = 4 - humans;
        if (humans + bots < 2) bots = 1;
    }

    private void save() {
        store.put("humans", humans);
        store.put("bots", bots);
        store.put("brain", brain);
        store.put("rounds", roundsAt);
        store.put("twists", twists ? 1 : 0);
        store.put("table", table ? 1 : 0);
        store.put("sound", Sfx.sound ? 1 : 0);
        store.put("music", Sfx.music ? 1 : 0);
        store.put("buzz", Sfx.buzz ? 1 : 0);
        for (int i = 0; i < 4; i++) store.put("hat" + i, hat[i]);
    }

    int seats() {
        return humans + bots;
    }

    private boolean isHuman(int i) {
        return i < humans;
    }

    private boolean[] humanMask() {
        return new boolean[]{true, humans > 1, humans > 2, humans > 3};
    }

    private void go(int s) {
        screen = s;
        at = 0;
        clicked = false;
        paused = false;
        dropTouches();
        Sfx.tune(s == PLAY ? Sfx.SONG_GAME : Sfx.SONG_MENU);
    }

    // ---------------------------------------------------------------- flow

    public void startParty() {
        party = true;
        round = 0;
        for (int i = 0; i < 4; i++) total[i] = tapsAll[i] = wins[i] = lasts[i] = 0;
        int want = ROUNDS[roundsAt];
        int[] deck = new int[Games.COUNT];
        for (int i = 0; i < deck.length; i++) deck[i] = i;
        for (int i = deck.length - 1; i > 0; i--) {
            int j = rnd.nextInt(i + 1), v = deck[i];
            deck[i] = deck[j];
            deck[j] = v;
        }
        // Keep the slower turn-based games apart, and rare in short parties.
        int turns = 0, allowed = want < 10 ? 1 : 3, k = 0;
        list = new int[want];
        for (int id : deck) {
            if (k == want) break;
            if (Games.KIND[id] == MiniGame.TURN && want < 50 && ++turns > allowed) continue;
            list[k++] = id;
        }
        intro(list[0]);
    }

    public void startSingle(int id) {
        party = false;
        round = 0;
        for (int i = 0; i < 4; i++) total[i] = 0;
        intro(id);
    }

    private void intro(int id) {
        gameId = id;
        twist = NONE;
        if (party && round == list.length - 1) twist = DOUBLE;
        else if (party && twists && round > 0 && rnd.nextInt(100) < 38) {
            twist = 1 + rnd.nextInt(6);
            if (twist == FLIP && Games.KIND[id] != MiniGame.BTN || Games.KIND[id] == MiniGame.TURN) twist = DOUBLE;
        }
        newDemo();
        for (int i = 0; i < 4; i++) ready[i] = false;
        go(INTRO);
    }

    private void newDemo() {
        demo = Games.make(gameId);
        demo.setup(Math.max(seats(), 2), null, W, H, 0.7f, rnd.nextLong(), true, false);
    }

    private void play() {
        demo = null;
        game = Games.make(gameId);
        game.setup(seats(), humanMask(), W, H, new float[]{0.3f, 0.62f, 0.92f}[brain], rnd.nextLong(), false, table && humans > 1);
        acc = 0;
        countdown = 3.2f;
        lastCount = 4;
        flyX = W * 0.3f;
        flyY = H * 0.4f;
        go(PLAY);
    }

    private void score() {
        int n = game.n;
        place = game.places();
        int[] pay = n == 4 ? new int[]{4, 2, 1, 0} : n == 3 ? new int[]{3, 1, 0} : new int[]{2, 0};
        int worst = 0;
        for (int i = 0; i < n; i++) worst = Math.max(worst, place[i]);
        for (int i = 0; i < n; i++) {
            earned[i] = pay[place[i]] * (twist == DOUBLE ? 2 : 1);
            before[i] = total[i];
            total[i] += earned[i];
            tapsAll[i] += game.taps[i];
            if (place[i] == 0) wins[i]++;
            if (place[i] == worst && worst > 0) lasts[i]++;
            if (place[i] == 0 && isHuman(i) && worst > 0) {
                crown[gameId] = i + 1;
                store.put("crown" + gameId, i + 1);
            }
        }
        Sfx.play(Sfx.WIN);
        go(RESULT);
    }

    private void next() {
        round++;
        if (round >= list.length) {
            go(PODIUM);
            Sfx.play(Sfx.FANFARE);
        } else intro(list[round]);
    }

    /** Handles the system back button. Returns false when the app should close. */
    public boolean back() {
        switch (screen) {
            case MENU:
                return false;
            case PLAY:
                setPaused(!paused);
                return true;
            case INTRO:
                go(party ? MENU : GRID);
                return true;
            case RESULT:
                go(party ? MENU : GRID);
                return true;
            default:
                save();
                go(MENU);
                return true;
        }
    }

    public void setPaused(boolean on) {
        if (screen != PLAY) return;
        paused = on;
        clicked = false;
        dropTouches();
    }

    // ---------------------------------------------------------------- time

    public void frame(float dt) {
        dt = Math.min(dt, 0.1f);
        time += dt;
        at += dt;
        fx.update(dt);
        thumbMade = false;
        if (screen == GRID) {
            scroll += scrollV * dt;
            scrollV *= (float) Math.exp(-4 * dt);
        } else if (screen == INTRO && demo != null) {
            acc += dt;
            while (acc >= STEP) {
                acc -= STEP;
                demo.step(STEP);
            }
            if (demo.done) newDemo();
        } else if (screen == PLAY && !paused) {
            if (countdown > 0) {
                countdown -= dt;
                int c = (int) Math.ceil(countdown - 0.2f);
                if (c < lastCount) {
                    lastCount = c;
                    Sfx.play(c > 0 ? Sfx.COUNT : Sfx.GO);
                }
                if (countdown > 0) return;
                acc = 0;
            }
            acc += dt * (twist == TURBO ? 1.4f : 1);
            while (acc >= STEP && screen == PLAY) {
                acc -= STEP;
                game.step(STEP);
                if (game.done) score();
            }
            if (twist == QUAKE && game != null) game.fx.shake = Math.max(game.fx.shake, 7);
            if (twist == FLY) {
                flyRest -= dt;
                if (flyRest < -1.6f) {
                    flyRest = 0.7f + rnd.nextFloat() * 1.6f;
                    flyA = (float) Math.atan2(H * (0.2f + rnd.nextFloat() * 0.6f) - flyY, W * (0.2f + rnd.nextFloat() * 0.6f) - flyX);
                }
                if (flyRest < 0) {
                    flyA += (rnd.nextFloat() - 0.5f) * dt * 14;
                    flyX = MiniGame.clamp(flyX + (float) Math.cos(flyA) * 420 * dt, 120, W - 120);
                    flyY = MiniGame.clamp(flyY + (float) Math.sin(flyA) * 420 * dt, 90, H - 90);
                }
            }
        } else if (screen == PODIUM && at < 9 && rnd.nextInt(3) == 0) fx.confetti(W);
    }

    // ---------------------------------------------------------------- touch

    private void dropTouches() {
        if (game != null) for (int i = 0; i < 4; i++) if (owner[i] >= 0 && screen == PLAY) game.touchUp(i, qx[owner[i]], qy[owner[i]]);
        for (int i = 0; i < 4; i++) owner[i] = -1;
        for (int i = 0; i < P; i++) {
            live[i] = false;
            seatOf[i] = -1;
        }
    }

    /** With private panels the far players tap along the top edge, so the timer moves between the panels. */
    private boolean timerInMiddle() {
        return Games.KIND[gameId] == MiniGame.PAD && humans > 1;
    }

    private boolean overTimer(float x, float y) {
        return Math.abs(x - W / 2) < 74 && (timerInMiddle() ? Math.abs(y - H / 2) < 27 : y < 46);
    }

    /** The human whose corner is closest to the point. */
    private int nearest(float x, float y) {
        int b = 0;
        float bd = 1e9f;
        for (int i = 0; i < humans; i++) {
            float d = MiniGame.dist(x, y, i == 0 || i == 3 ? 0 : W, i == 0 || i == 2 ? H : 0);
            if (d < bd) {
                bd = d;
                b = i;
            }
        }
        return b;
    }

    private boolean playing() {
        return screen == PLAY && !paused && countdown <= 0 && game != null;
    }

    public void down(int id, float x, float y) {
        if (id < 0 || id >= P) return;
        live[id] = true;
        seatOf[id] = -1;
        qx[id] = sx0[id] = ox[id] = x;
        qy[id] = sy0[id] = oy[id] = y;
        dragged = false;
        if (screen == INTRO && at > 0.35f && !(Math.abs(y - H / 2) < 70 && (x < 130 || x > W - 130))) {
            int i = nearest(x, y);
            if (!ready[i]) {
                ready[i] = true;
                Sfx.play(Sfx.POP);
                Sfx.vibrate(15);
            }
            boolean all = true;
            for (int k = 0; k < humans; k++) all &= ready[k];
            if (all) play();
            return;
        }
        if (!playing()) return;
        if (overTimer(x, y)) {
            setPaused(true);
            Sfx.play(Sfx.TAP);
            return;
        }
        int kind = Games.KIND[gameId];
        if (kind == MiniGame.TURN) {
            game.touchTap(x, y);
            return;
        }
        int s = kind == MiniGame.PAD ? ((PadGame) game).seatAt(x, y) : nearest(x, y);
        if (s < 0) return;
        if (owner[s] >= 0) {
            // A second finger in the same corner: buttons re-press, everything else ignores it.
            if (kind != MiniGame.BTN) return;
            game.touchUp(s, x, y);
            seatOf[owner[s]] = -1;
        }
        owner[s] = id;
        seatOf[id] = s;
        game.touchDown(s, x, y);
    }

    public void move(int id, float x, float y) {
        if (id < 0 || id >= P || !live[id]) return;
        if (screen == GRID) {
            scroll -= y - qy[id];
            scrollV = scrollV * 0.6f - (y - qy[id]) * 60 * 0.4f;
        }
        qx[id] = x;
        qy[id] = y;
        if (MiniGame.dist(x, y, sx0[id], sy0[id]) > 16) dragged = true;
        int s = seatOf[id];
        if (s < 0 || !playing()) return;
        if (Games.KIND[gameId] == MiniGame.STICK) {
            float dx = x - ox[id], dy = y - oy[id], l = MiniGame.dist(0, 0, dx, dy), r = 62;
            if (l > r) {
                // The stick follows the thumb, so turning round is always instant.
                ox[id] = x - dx / l * r;
                oy[id] = y - dy / l * r;
                l = r;
                dx = x - ox[id];
                dy = y - oy[id];
            }
            game.stick(s, l < 7 ? 0 : dx / r, l < 7 ? 0 : dy / r);
        }
        game.touchMove(s, x, y);
    }

    public void up(int id, float x, float y) {
        if (id < 0 || id >= P || !live[id]) return;
        live[id] = false;
        int s = seatOf[id];
        seatOf[id] = -1;
        if (s >= 0) {
            owner[s] = -1;
            if (playing()) game.touchUp(s, x, y);
            return;
        }
        if (!dragged) {
            clicked = true;
            clickX = x;
            clickY = y;
        }
    }

    public void cancel() {
        dropTouches();
    }

    // ---------------------------------------------------------------- widgets

    private boolean hit(float x, float y, float w, float h) {
        return clicked && Math.abs(clickX - x) < w / 2 && Math.abs(clickY - y) < h / 2;
    }

    private boolean button(Canvas c, String s, float x, float y, float w, float h, int col) {
        boolean over = false;
        for (int i = 0; i < P; i++) over |= live[i] && !dragged && Math.abs(qx[i] - x) < w / 2 && Math.abs(qy[i] - y) < h / 2;
        float d = over ? 5 : 0, r = Math.min(24, h * 0.36f);
        box(c, x - w / 2 - 4, y - h / 2 + 4, x + w / 2 + 4, y + h / 2 + 11, r + 4, INK);
        obox(c, x - w / 2, y - h / 2 + d, x + w / 2, y + h / 2 + d, r, over ? mix(col, INK, 0.15f) : col);
        box(c, x - w / 2 + 9, y - h / 2 + 6 + d, x + w / 2 - 9, y - h / 2 + 6 + h * 0.16f + d, h * 0.08f, 0x44FFFFFF);
        text(c, s, x, y + 1 + d, fit(s, h * 0.46f, w - 22), INK);
        if (hit(x, y, w + 8, h + 12)) {
            clicked = false;
            Sfx.play(Sfx.POP);
            return true;
        }
        return false;
    }

    /** A row of choices. Returns the index tapped, or the current one. */
    private int choices(Canvas c, String label, String[] opt, int cur, float x, float y, float w) {
        text(c, label, x - 108, y, fit(label, 23, 196), CREAM);
        float bw = w / opt.length;
        obox(c, x, y - 25, x + w, y + 25, 16, 0xFF3A2558);
        for (int k = 0; k < opt.length; k++) {
            float bx = x + bw * (k + 0.5f);
            if (k == cur) box(c, bx - bw / 2 + 4, y - 21, bx + bw / 2 - 4, y + 21, 13, GOLD);
            text(c, opt[k], bx, y, fit(opt[k], 24, bw - 14), k == cur ? INK : 0xFFCBB8E8);
            if (hit(bx, y, bw, 58) && k != cur) {
                clicked = false;
                Sfx.play(Sfx.TICK);
                cur = k;
            }
        }
        return cur;
    }

    private boolean toggle(Canvas c, String s, boolean on, float x, float y, float w) {
        obox(c, x - w / 2, y - 23, x + w / 2, y + 23, 15, on ? 0xFF6CE5A0 : 0xFF6B5B85);
        text(c, s, x, y, fit(s, 21, w - 16), on ? INK : 0xFFD8CBEA);
        if (hit(x, y, w, 54)) {
            clicked = false;
            Sfx.play(Sfx.TICK);
            return !on;
        }
        return on;
    }

    private float corner(int i, boolean yAxis, float inset) {
        return yAxis ? i == 0 || i == 2 ? H - inset : inset : i == 0 || i == 3 ? inset : W - inset;
    }

    // ---------------------------------------------------------------- drawing

    public void draw(Canvas c) {
        switch (screen) {
            case MENU: menu(c); break;
            case SETUP: setup(c); break;
            case GRID: grid(c); break;
            case INTRO: introScreen(c); break;
            case PLAY: playScreen(c); break;
            case RESULT: result(c); break;
            default: podium(c);
        }
        fx.draw(c);
        clicked = false;
    }

    private void sky(Canvas c) {
        bg(c, W, H, 0xFF6B3FD4);
        rays(c, W / 2, H * 0.45f, W * 0.75f, time * 5, 0xFF7B4FE4);
    }

    private void menu(Canvas c) {
        sky(c);
        float x = W / 2;
        for (int i = 0; i < 4; i++) {
            float bx = x + (i - 1.5f) * 150, hop = Math.abs((float) Math.sin(time * 3.4f + i * 0.8f));
            shadow(c, bx, 268, 46 - hop * 12);
            critter(c, i, bx, 222 - hop * 34, 48, (float) Math.sin(time + i), 0.2f, i == (int) (time * 0.7f) % 4 ? HAPPY : CALM);
        }
        c.save();
        c.rotate(-2 + (float) Math.sin(time * 1.6f), x, 360);
        float ts = fit("ELBOW ROOM", 150, W - 130);
        otext(c, "ELBOW ROOM", x + 5, 366, ts, 0xFFFF4F79);
        otext(c, "ELBOW ROOM", x, 356, ts, GOLD);
        c.restore();
        text(c, "50 tiny games. One phone. Up to four thumbs.", x, 452, 30, WHITE);
        if (button(c, "PARTY", x, 540, 380, 92, 0xFFFF7A8A)) go(SETUP);
        if (button(c, "ALL 50 GAMES", x - 215, 648, 330, 68, 0xFF6CE5A0)) go(GRID);
        if (button(c, "PLAYERS & OPTIONS", x + 215, 648, 330, 68, 0xFF8FD3FF)) go(SETUP);
        int k = 0;
        for (int v : crown) if (v > 0) k++;
        text(c, k + " / 50 crowns", W - 110, 36, 22, 0xFFE6D9FF);
    }

    private void setup(Canvas c) {
        bg(c, W, H, 0xFF4A2F78);
        dots(c, W, H, 96, 11, 0xFF52358A);
        float x = W / 2;
        otext(c, "WHO IS PLAYING?", x, 46, 50, GOLD);
        for (int i = 0; i < 4; i++) {
            float px = corner(i, false, 104), py = corner(i, true, i == 0 || i == 2 ? 108 : 124);
            boolean in = i < seats();
            circ(c, corner(i, false, 0), corner(i, true, 0), 236, in ? DARK[i] : 0xFF3A2558);
            circ(c, corner(i, false, 0), corner(i, true, 0), 218, in ? COL[i] : 0xFF43296B);
            if (in) {
                critter(c, i, px, py + 4, 46, 0, 0, isHuman(i) ? HAPPY : CALM);
                text(c, isHuman(i) ? "PLAYER " + (i + 1) : "ROBOT", px - (i == 0 || i == 3 ? 8 : -8), corner(i, true, i == 0 || i == 2 ? 28 : 24), 22, INK);
                float hy = corner(i, true, i == 0 || i == 2 ? 262 : 262), hx = corner(i, false, 92);
                obox(c, hx - 80, hy - 19, hx + 80, hy + 19, 14, CREAM);
                text(c, HAT_NAME[hat[i]], hx, hy, 20, INK);
                if (hit(px, py, 210, 210) || hit(hx, hy, 170, 50)) {
                    clicked = false;
                    hat[i] = (hat[i] + 1) % HATS;
                    Sfx.play(Sfx.POP);
                    save();
                }
            } else text(c, "EMPTY", px, py, 26, 0xFF7A63A3);
        }
        float w = Math.min(520, W - 700), l = x - w / 2 + 96;
        int was = humans * 100 + bots;
        humans = 1 + choices(c, "PEOPLE", new String[]{"1", "2", "3", "4"}, humans - 1, l, 122, w);
        String[] rb = new String[5 - humans];
        for (int k = 0; k < rb.length; k++) rb[k] = String.valueOf(k);
        if (humans == 4) text(c, "ROBOTS      full house!", x, 188, 24, 0xFFCBB8E8);
        else if (humans == 1) bots = 1 + choices(c, "ROBOTS", new String[]{"1", "2", "3"}, Math.max(1, bots) - 1, l, 188, w);
        else bots = choices(c, "ROBOTS", rb, Math.min(bots, 4 - humans), l, 188, w);
        fixCounts();
        brain = choices(c, "ROBOT BRAINS", new String[]{"SLEEPY", "DECENT", "RUTHLESS"}, brain, l, 254, w);
        roundsAt = choices(c, "ROUNDS", new String[]{"5", "10", "15", "ALL 50"}, roundsAt, l, 320, w);
        table = choices(c, "SEATS", new String[]{"ROUND THE TABLE", "ALL ONE SIDE"}, table ? 0 : 1, l, 386, w) == 0;
        float tw = Math.min(150, (W - 560) / 4.4f), ty = 452;
        twists = toggle(c, "TWISTS", twists, x - tw * 1.65f, ty, tw);
        Sfx.sound = toggle(c, "SOUND", Sfx.sound, x - tw * 0.55f, ty, tw);
        boolean m = toggle(c, "MUSIC", Sfx.music, x + tw * 0.55f, ty, tw);
        if (m != Sfx.music) {
            Sfx.music = m;
            Sfx.tune(m ? Sfx.SONG_MENU : -1);
        }
        Sfx.buzz = toggle(c, "BUZZ", Sfx.buzz, x + tw * 1.65f, ty, tw);
        if (was != humans * 100 + bots) save();
        if (humans > maxTouches) text(c, "This screen only feels " + maxTouches + " fingers at once.", x, 500, 22, 0xFFFFB3B8);
        else text(c, "Tap a face to change its hat.", x, 500, 21, 0xFFB49AD8);
        if (button(c, "START THE PARTY", x, 560, 400, 84, 0xFFFF7A8A)) {
            save();
            startParty();
            return;
        }
        if (button(c, "PICK A GAME", x - 112, 660, 206, 58, 0xFF6CE5A0)) {
            save();
            go(GRID);
            return;
        }
        if (button(c, "BACK", x + 112, 660, 206, 58, 0xFFCBB8E8)) {
            save();
            go(MENU);
        }
    }

    private void makeThumb(int id) {
        thumbMade = true;
        MiniGame g = Games.make(id);
        g.setup(4, null, W, H, 0.75f, 40 + id, true, false);
        int steps = Games.KIND[id] == MiniGame.TURN ? 700 : Games.KIND[id] == MiniGame.PAD ? 260 : 300;
        for (int k = 0; k < steps && g.overT < 0; k++) g.step(STEP);
        float s = 0.24f, keep = res;
        Bitmap b = Bitmap.createBitmap(Math.round(W * s), Math.round(H * s), Bitmap.Config.RGB_565);
        Canvas m = new Canvas(b);
        m.scale(s, s);
        res = 1;
        g.draw(m);
        g.fx.draw(m);
        res = keep;
        thumb[id] = b;
    }

    private void grid(Canvas c) {
        bg(c, W, H, 0xFF3D2A6B);
        dots(c, W, H, 96, 11, 0xFF46317A);
        int cols = W > 1300 ? 5 : 4;
        float gap = 18, tw = (W - 60 - gap * (cols - 1)) / cols, img = tw * H / W, th = img + 44, y0 = 104;
        int shown = 0;
        for (int id = 0; id < Games.COUNT; id++) if (filter < 0 || Games.KIND[id] == filter) shown++;
        float max = Math.max(0, (shown + cols - 1) / cols * (th + gap) - (H - y0) + 20);
        scroll = MiniGame.clamp(scroll, 0, max);
        int k = 0, chosen = -1;
        for (int id = 0; id < Games.COUNT; id++) {
            if (filter >= 0 && Games.KIND[id] != filter) continue;
            float x = 30 + k % cols * (tw + gap), y = y0 + k / cols * (th + gap) - scroll;
            k++;
            if (y > H || y + th < 60) continue;
            if (thumb[id] == null && !thumbMade) makeThumb(id);
            obox(c, x, y, x + tw, y + th, 14, CREAM);
            if (thumb[id] != null) image(c, thumb[id], x + 5, y + 5, x + tw - 5, y + img);
            else text(c, "...", x + tw / 2, y + img / 2, 40, 0xFFB9A98A);
            text(c, Games.NAME[id], x + tw / 2, y + img + 22, fit(Games.NAME[id], 23, tw - 70), INK);
            if (crown[id] > 0) {
                circ(c, x + tw - 24, y + img + 21, 17, COL[crown[id] - 1]);
                wear(c, 1, x + tw - 24, y + img + 30, 17);
            }
            if (clickY > 92 && hit(x + tw / 2, y + th / 2, tw, th)) chosen = id;
        }
        box(c, -80, -80, W + 80, 88, 0, 0xFF2B1B3D);
        String[] f = {"ALL", "ONE BUTTON", "STEER", "OWN PANEL", "TURNS"};
        float fw = Math.min(190, (W - 392) / 5), f0 = W / 2 - (fw + 8) * 2 - 10;
        for (int i = 0; i < 5; i++) {
            float x = f0 + i * (fw + 8);
            boolean on = filter == i - 1;
            obox(c, x - fw / 2, 20, x + fw / 2, 68, 16, on ? GOLD : 0xFF5A4585);
            text(c, f[i], x, 44, fit(f[i], 22, fw - 16), on ? INK : 0xFFE6D9FF);
            if (hit(x, 44, fw, 66)) {
                clicked = false;
                filter = i - 1;
                scroll = scrollV = 0;
                Sfx.play(Sfx.TICK);
                return;
            }
        }
        if (button(c, "BACK", 90, 40, 130, 48, 0xFFCBB8E8)) {
            go(MENU);
            return;
        }
        if (button(c, "RANDOM", W - 96, 40, 146, 48, 0xFFFF7A8A)) chosen = rnd.nextInt(Games.COUNT);
        if (max > 0) box(c, W - 13, 100 + (H - 190) * scroll / max, W - 5, 180 + (H - 190) * scroll / max, 4, 0x88FFFFFF);
        if (chosen >= 0) {
            clicked = false;
            Sfx.play(Sfx.POP);
            startSingle(chosen);
        }
    }

    static String how(int kind) {
        return kind == MiniGame.BTN ? "ONE BUTTON: press anywhere in your corner" : kind == MiniGame.STICK ? "STEER: drag your thumb in your corner"
                : kind == MiniGame.PAD ? "OWN PANEL: touch inside your panel" : "TURNS: tap the board when it is your turn";
    }

    private void introText(Canvas c) {
        float x = W / 2, max = W - 480;
        otext(c, Games.NAME[gameId], x, H - 164, fit(Games.NAME[gameId], 58, max), GOLD);
        String s = Games.RULE[gameId];
        float size = 28;
        para(c, s, x, H - 106 + (width(s, size) > max ? 0 : 14), size, max, WHITE);
        text(c, how(Games.KIND[gameId]), x, H - 24, 21, 0xFFCBB8E8);
    }

    private void introScreen(Canvas c) {
        bg(c, W, H, 0xFF4A2F78);
        stripes(c, W, H, 90, time * 20, 0xFF513584);
        boolean both = table && humans > 1;
        float k = both ? 0.43f : 0.56f, dw = W * k, dh = H * k, x = W / 2, y = both ? H / 2 : 58 + dh / 2;
        obox(c, x - dw / 2 - 8, y - dh / 2 - 8, x + dw / 2 + 8, y + dh / 2 + 8, 14, CREAM);
        if (demo != null) {
            c.save();
            c.clipRect(x - dw / 2, y - dh / 2, x + dw / 2, y + dh / 2);
            c.translate(x - dw / 2, y - dh / 2);
            c.scale(k, k);
            demo.draw(c);
            demo.fx.draw(c);
            c.restore();
            otext(c, "DEMO", x + dw / 2 - 44, y - dh / 2 + 20, 22, WHITE);
        }
        introText(c);
        if (both) {
            c.save();
            c.rotate(180, W / 2, H / 2);
            introText(c);
            c.restore();
        } else if (party) text(c, "ROUND " + (round + 1) + " OF " + list.length, x, 26, 26, CREAM);
        if (twist != NONE) {
            float p = 1 + (float) Math.sin(time * 6) * 0.03f;
            float tw = fit(TWIST[twist], 30, dw - 30) * p;
            obox(c, x - dw / 2 + 4, y + dh / 2 - 34, x + dw / 2 - 4, y + dh / 2 + 12, 14, 0xFFFF4F79);
            text(c, party && round == list.length - 1 ? "FINAL ROUND! DOUBLE POINTS" : TWIST[twist], x, y + dh / 2 - 11, tw, WHITE);
        } else if (both && party) {
            obox(c, x - 100, y + dh / 2 - 26, x + 100, y + dh / 2 + 10, 12, INK);
            text(c, "ROUND " + (round + 1) + " / " + list.length, x, y + dh / 2 - 8, 22, CREAM);
        }
        for (int i = 0; i < seats(); i++) {
            boolean ok = ready[i] || !isHuman(i);
            float cx = corner(i, false, 0), cy = corner(i, true, 0), r = 190 + (ok ? 0 : (float) Math.sin(time * 6 + i) * 9);
            circ(c, cx, cy, r + 8, INK);
            circ(c, cx, cy, r, ok ? COL[i] : mix(COL[i], INK, 0.35f));
            boolean turned = both && isHuman(i) && (i == 1 || i == 3);
            float px = corner(i, false, 74), py = corner(i, true, i == 0 || i == 2 || turned ? 78 : 96);
            c.save();
            if (turned) c.rotate(180, px, py);
            critter(c, i, px, py - 8, 38, 0, 0, ok ? HAPPY : CALM);
            text(c, !isHuman(i) ? "ROBOT" : ok ? "READY!" : "TAP!", px, py + (i == 0 || i == 2 || turned ? 54 : 45), i == 0 || i == 2 || turned ? 26 : 22, ok ? INK : WHITE);
            c.restore();
        }
        if (button(c, "QUIT", 62, H / 2, 96, 54, 0xFFCBB8E8)) {
            go(party ? MENU : GRID);
            return;
        }
        if (button(c, "SKIP", W - 62, H / 2, 96, 54, 0xFFCBB8E8)) {
            int id = rnd.nextInt(Games.COUNT);
            if (party) {
                boolean used = true;
                for (int tries = 0; used && tries < 300; tries++) {
                    id = rnd.nextInt(Games.COUNT);
                    used = false;
                    for (int v : list) used |= v == id;
                }
                list[round] = id;
            }
            intro(id);
        }
    }

    private void playScreen(Canvas c) {
        MiniGame g = game;
        c.save();
        if (g.fx.shake > 0 && !paused) c.translate((rnd.nextFloat() - 0.5f) * g.fx.shake, (rnd.nextFloat() - 0.5f) * g.fx.shake);
        if (twist == FLIP) c.rotate(180, W / 2, H / 2);
        g.draw(c);
        g.fx.draw(c);
        c.restore();
        if (twist == CURTAIN && countdown <= 0) {
            float p = (time * 0.16f) % 1.5f - 0.25f;
            for (int k = 0; k < 2; k++) {
                float x = (k == 0 ? p : 1 - p) * W;
                for (int q = 0; q < 4; q++) box(c, x - 100 + q * 50, -20, x - 48 + q * 50, H + 20, 22, q % 2 == 0 ? 0xFFD03A58 : 0xFFB52C49);
            }
        }
        if (twist == FLY) fly(c);
        hud(c, g);
        if (countdown > 0) {
            float q = countdown - 0.2f;
            String s = q > 0 ? String.valueOf((int) Math.ceil(q)) : "GO!";
            float z = q > 0 ? q % 1 : 1;
            rect(c, -80, -80, W + 80, H + 80, 0x55201030);
            otext(c, s, W / 2, H / 2, 150 + z * 90, GOLD);
        }
        if (g.overT >= 0) {
            float z = Math.min(1, g.overT * 5);
            otext(c, "FINISH!", W / 2, H / 2, 40 + 110 * z, GOLD);
        }
        if (paused) pauseMenu(c);
    }

    private void fly(Canvas c) {
        float x = flyX, y = flyY, b = flyRest < 0 ? (float) Math.sin(time * 90) * 12 : 0;
        shadow(c, x + 6, y + 44, 40);
        for (int s = -1; s <= 1; s += 2) {
            for (int k = -1; k <= 1; k++) line(c, x, y + k * 14, x + s * 58, y + k * 26 + (float) Math.sin(time * 9 + k) * 3, 6, INK);
            oval(c, x + s * 34, y - 18 + b, 34, 20, 0xAAD9EEFF);
        }
        oval(c, x, y + 10, 30, 42, INK);
        oval(c, x, y + 12, 24, 35, 0xFF4B3D66);
        for (int s = -1; s <= 1; s += 2) dot(c, x + s * 16, y - 34, 15, 0xFFE8475F);
    }

    private void hud(Canvas c, MiniGame g) {
        int kind = Games.KIND[gameId];
        if (kind != MiniGame.PAD) for (int i = 0; i < g.n; i++) {
            float cx = corner(i, false, 0), cy = corner(i, true, 0);
            boolean down = g.held[i] && !g.out[i];
            boolean go = g.turn() == i && g.overT < 0;
            float r = kind == MiniGame.BTN ? down ? 108 : 118 : go ? 112 + (float) Math.sin(time * 8) * 6 : 96;
            int col = g.out[i] ? 0xFF6B5B7D : COL[i];
            circ(c, cx, cy, r + 5, INK);
            circ(c, cx, cy, r, down && kind == MiniGame.BTN ? LIGHT[i] : col);
            if (kind == MiniGame.BTN && isHuman(i)) arc(c, cx, cy, r - 11, 0, 360, 5, 0x66FFFFFF);
            boolean up = g.upsideDown(i);
            float px = corner(i, false, 46), py = corner(i, true, 46);
            c.save();
            if (up) c.rotate(180, px, py);
            critter(c, i, px, py, 25, 0, 0, g.out[i] ? DIZZY : CALM);
            c.restore();
            if (go) {
                px = corner(i, false, 60);
                py = corner(i, true, 212);
                c.save();
                if (up) c.rotate(180, px, py);
                otext(c, "GO!", px, py, 46, WHITE);
                c.restore();
            }
            px = corner(i, false, 60);
            py = corner(i, true, 152);
            if (g.lives != null) {
                for (int k = 0; k < g.lives[i]; k++) heart(c, px + (k - (g.lives[i] - 1) / 2f) * 27, py, 11, 0xFFFF4F6D);
            } else {
                String s = g.scoreText(i);
                if (s.length() > 0) {
                    c.save();
                    if (up) c.rotate(180, px, py);
                    otext(c, s, px, py, fit(s, 46, 108), COL[i]);
                    c.restore();
                }
            }
        }
        if (kind == MiniGame.STICK) for (int i = 0; i < humans; i++) {
            int id = owner[i];
            if (id < 0 || g.out[i]) continue;
            ring(c, ox[id], oy[id], 62, 7, alpha(COL[i], 0.55f));
            circ(c, qx[id], qy[id], 28, alpha(COL[i], 0.6f));
        }
        // The timer doubles as the pause button.
        float left = Math.max(0, g.limit - g.t), x = W / 2;
        boolean hurry = left < 6 && g.overT < 0 && (int) (left * 4) % 2 == 0;
        boolean mid = timerInMiddle();
        float y = mid ? H / 2 : 19;
        obox(c, x - 58, mid ? y - 19 : -20, x + 58, y + 19, 16, hurry ? 0xFFFF5D5D : INK);
        String s = g.limit >= 99 ? "" : String.valueOf((int) Math.ceil(left));
        text(c, s, x + 14, y, 28, WHITE);
        float bx = g.limit >= 99 ? x : x - 26;
        rect(c, bx - 9, y - 11, bx - 3, y + 10, WHITE);
        rect(c, bx + 3, y - 11, bx + 9, y + 10, WHITE);
        if (g.between() && g.overT < 0) otext(c, "HEAT " + (g.heat + 1) + " OF " + g.heats, W / 2, H / 2, 92, GOLD);
    }

    private void pauseMenu(Canvas c) {
        rect(c, -80, -80, W + 80, H + 80, 0xAA201030);
        float x = W / 2;
        obox(c, x - 270, 70, x + 270, 650, 30, 0xFF5A3D9A);
        otext(c, "PAUSED", x, 128, 64, GOLD);
        para(c, Games.RULE[gameId], x, 188, 23, 480, WHITE);
        if (button(c, "KEEP PLAYING", x, 316, 400, 76, 0xFF6CE5A0)) setPaused(false);
        if (button(c, "RESTART", x, 418, 400, 68, 0xFF8FD3FF)) {
            play();
            return;
        }
        if (button(c, party ? "SKIP THIS GAME" : "PICK ANOTHER", x, 512, 400, 68, 0xFFFFC93C)) {
            game = null;
            if (party) next();
            else go(GRID);
            return;
        }
        if (button(c, "QUIT", x, 602, 400, 60, 0xFFFF7A8A)) {
            game = null;
            go(MENU);
        }
    }

    private static final String[] TH = {"1st", "2nd", "3rd", "4th"};

    private void result(Canvas c) {
        sky(c);
        int n = seats();
        float x0 = W / 2, gap = Math.min(250, (W - 240) / n), floor = 530, k = Math.min(1, Math.max(0, at - 0.5f) / 0.7f);
        otext(c, Games.NAME[gameId], x0, 44, fit(Games.NAME[gameId], 46, W - 200), GOLD);
        if (party) text(c, "after round " + (round + 1) + " of " + list.length, x0, 90, 24, CREAM);
        int top = 1;
        for (int i = 0; i < n; i++) top = Math.max(top, total[i]);
        int[] order = {0, 3, 2, 1};
        for (int q = 0; q < n; q++) {
            int i = n == 4 ? order[q] : q;
            float x = x0 + (q - (n - 1) / 2f) * gap;
            float v = party ? before[i] + (total[i] - before[i]) * k : (n - place[i]) * k, h = 34 + 200 * v / (party ? top : n);
            obox(c, x - gap * 0.36f, floor - h, x + gap * 0.36f, floor, 12, COL[i]);
            text(c, party ? String.valueOf(Math.round(v)) : TH[place[i]], x, floor - 22 + (h > 60 ? -4 : 5), h > 60 ? 40 : 26, INK);
            float hop = place[i] == 0 ? Math.abs((float) Math.sin(at * 6)) * 22 : 0;
            critter(c, i, x, floor - h - 46 - hop, 42, 0, 0, place[i] == 0 ? HAPPY : place[i] == n - 1 ? DIZZY : CALM);
            otext(c, TH[place[i]], x, floor + 30, 36, place[i] == 0 ? GOLD : WHITE);
            String s = game == null ? "" : game.scoreText(i);
            if (party && earned[i] > 0 && at > 0.3f) otext(c, "+" + earned[i], x + Math.max(gap * 0.3f, 70), floor - h - 96, 38, WHITE);
            if (s.length() > 0) text(c, "scored " + s, x, floor + 66, 23, LIGHT[i]);
        }
        if (at < 0.7f) return;
        if (party) {
            if (button(c, round + 1 >= list.length ? "THE PODIUM" : "NEXT GAME", x0, 668, 330, 68, 0xFF6CE5A0)) next();
        } else {
            if (button(c, "AGAIN", x0 - 230, 668, 210, 66, 0xFF6CE5A0)) startSingle(gameId);
            else if (button(c, "RANDOM", x0, 668, 210, 66, 0xFFFFC93C)) startSingle(rnd.nextInt(Games.COUNT));
            else if (button(c, "ALL GAMES", x0 + 230, 668, 210, 66, 0xFF8FD3FF)) go(GRID);
        }
    }

    private int most(int[] v, boolean low) {
        int b = 0;
        for (int i = 1; i < seats(); i++) if (low ? v[i] < v[b] : v[i] > v[b]) b = i;
        return b;
    }

    private void podium(Canvas c) {
        sky(c);
        int n = seats();
        float x0 = W / 2, floor = 514;
        int[] rank = new int[n];
        int best = 0;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) if (total[j] > total[i]) rank[i]++;
            if (rank[i] == 0) best++;
        }
        int w = most(total, false);
        otext(c, best > 1 ? "A TIE! SHARE THE CROWN" : NAME[w] + " WINS THE PARTY!", x0, 56, fit(NAME[w] + " WINS THE PARTY!", 72, W - 160), best > 1 ? GOLD : COL[w]);
        float[] slot = {0, -1, 1, 2};
        float gap = Math.min(220, W / 5);
        int next = 0;
        for (int r = 0; r < n; r++) for (int i = 0; i < n; i++) if (rank[i] == r) {
            float x = x0 + slot[next] * gap - (n == 4 ? gap / 2 : n == 2 ? -gap / 2 : 0), in = Math.min(1, Math.max(0, at - (n - next) * 0.35f) * 3);
            float h = (236 - r * 50) * in;
            next++;
            obox(c, x - gap * 0.44f, floor - h, x + gap * 0.44f, floor + 10, 10, COL[i]);
            if (h > 50) {
                text(c, String.valueOf(r + 1), x, floor - 34 - (h - 34) / 2, Math.min(60, h * 0.5f), INK);
                text(c, total[i] + " pts", x, floor - 15, 24, INK);
            }
            float hop = r == 0 ? Math.abs((float) Math.sin(at * 6)) * 26 : 0;
            critter(c, i, x, floor - h - 52 - hop, 48, 0, 0, r == 0 ? HAPPY : r == n - 1 ? SLEEPY : CALM);
            if (r == 0) star(c, x + 62, floor - h - 100 - hop, 24, at, GOLD);
        }
        String[] a = {NAME[most(tapsAll, false)] + ": BUTTON MASHER (" + tapsAll[most(tapsAll, false)] + " touches)",
                NAME[most(tapsAll, true)] + ": ZEN MASTER (" + tapsAll[most(tapsAll, true)] + " touches)",
                NAME[most(lasts, false)] + ": BRAVEST LOSER (last " + lasts[most(lasts, false)] + " times)"};
        int k = (int) (at / 2.6f) % 3;
        text(c, a[k], x0, 566, 27, WHITE);
        if (at < 1.4f) return;
        if (button(c, "REMATCH", x0 - 170, 644, 300, 76, 0xFF6CE5A0)) startParty();
        else if (button(c, "MENU", x0 + 170, 644, 300, 76, 0xFF8FD3FF)) go(MENU);
    }
}
