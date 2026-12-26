package com.elbowroom.game;

import static com.elbowroom.game.Art.time;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import java.util.Calendar;
import java.util.List;
import java.util.Random;

/**
 * Everything around the minigames: which screen is shown, party rules, twists, scores, fingers. The
 * screens themselves are painted by {@link Screens}. It knows nothing about Android views, so it can
 * be driven by tests. All coordinates are world units.
 */
public final class Shell {
    /** What the shell needs from the phone. */
    public interface Host {
        int get(String key, int fallback);

        void put(String key, int value);

        String text(String key, String fallback);

        void text(String key, String fallback, String value);

        /** Ready-made preview picture of a game, or null. */
        Bitmap preview(int id);

        /** Asks for a player's name and later calls {@link #named}. */
        void askName(int player, String now);

        /** Lets the player pick songs from the phone and later calls {@link #songs}. */
        void pickSongs();
    }

    public static final int MENU = 0, SETUP = 1, GRID = 2, INTRO = 3, PLAY = 4, RESULT = 5, PODIUM = 6, WARDROBE = 7, SETTINGS = 8, CREDITS = 9, ARENA = 10, TROPHIES = 11, SCHOOL = 12, REVIEW = 13, DIARY = 14, HALL = 15, BOARD = 16, STYLES = 17;
    public static final int NONE = 0, TURBO = 1, QUAKE = 2, CURTAIN = 3, FLY = 4, FLIP = 5, DOUBLE = 6, WARP = 7, PARADE = 8;
    static final String[] TWIST = {"", "TURBO! Everything is faster", "EARTHQUAKE! Hold on to the phone", "CURTAIN CALL! You will not see everything",
            "THERE IS A FLY. Please ignore the fly", "UPSIDE DOWN! Same buttons, flipped world", "DOUBLE POINTS!", "TIME WARP! Slow, fast, slow, fast", "GOOSE PARADE! They live here now"};
    static final int[] ROUNDS = {5, 10, 15, Games.COUNT};
    static final float STEP = 1 / 60f;
    /** Crowns needed for the trophies in the wardrobe: hats and extras. */
    private static final int[][] HAT_LOCK = {{16, 5}, {18, 10}, {19, 16}, {20, 25}, {21, 40}}, EXTRA_LOCK = {{12, 8}, {8, 3}};

    public final float H = 720;
    public float W = 1440;
    public int screen = MENU;
    public MiniGame game;
    public int gameId;
    public boolean paused;
    public final Pads pads = new Pads(this);

    // saved choices
    int humans = 2, bots = 2, brain = 1, roundsAt = 1;
    /** 0 follows the phone, 1 English, 2 Russian. */
    int language;
    boolean twists = true, table = true;
    final int[] crown = new int[Games.COUNT];
    /** School year of every player, 0..3, and the best stars per learning game and grade. */
    final int[] grade = new int[4];
    final int[][] star = new int[Games.END - Games.LEARN][4];
    /** Learning games in a party: 0 none, 1 every second one, 2 only them. */
    int learn;
    /** The lesson was chosen on the page for the third grade: everybody works on that level. */
    boolean third;
    /** Lessons without a hurry: more time, and time to read. */
    boolean calm;
    /** Graphics: 0 the app decides by the speed of the phone, 1 light, 2 full. */
    int graphics;
    /** The app has found this phone too slow for full graphics. */
    private boolean slow;
    private float gauge;
    private int gauged, lazy;
    /** A party that was left before its end, as text, or "". */
    private String unfinished;
    final Host host;
    private static final String[] NAMES = Art.NAME.clone();

    /** Choice and record of every full-size game. */
    final int[] level = new int[Games.ALL - Games.COUNT], stage = new int[Games.ALL - Games.COUNT];
    /** Best results, one for every pair of choices. */
    final int[][][] record = new int[Games.ALL - Games.COUNT][10][4];
    public final Progress progress;
    boolean newRecord;

    // party
    public boolean party;
    int[] list = new int[0];
    public int round;
    int twist;
    final int[] total = new int[4], before = new int[4], earned = new int[4], tapsAll = new int[4], wins = new int[4], lasts = new int[4];
    int[] place = new int[4];

    final Random rnd;
    final Fx fx = new Fx();
    final Ui ui = new Ui();
    final Diary diary;
    final Screens screens;
    MiniGame demo;
    /** The board game on the table, or null. */
    Match match;
    float at, countdown, flyX, flyY, flyRest;
    private float acc, flyA;
    private int lastCount;
    final boolean[] ready = new boolean[4];
    /** Circle that opens up on a new screen: 1 closed, 0 gone. */
    float wipe, wipeX, wipeY;

    // pointers that steer a game
    private final int[] seatOf = new int[Ui.P];
    private final float[] ox = new float[Ui.P], oy = new float[Ui.P];
    private final int[] owner = {-1, -1, -1, -1};
    /** Fingers this touchscreen can track. */
    public int maxTouches = 10;
    /** True around New Year: snow, garlands and a festive tune. */
    boolean festive;
    int hour;

    public Shell(Host h, long seed) {
        host = h;
        rnd = new Random(seed);
        humans = h.get("humans", 2);
        bots = h.get("bots", 2);
        brain = h.get("brain", 1);
        roundsAt = h.get("rounds", 1);
        twists = h.get("twists", 1) == 1;
        table = h.get("table", 1) == 1;
        language = h.get("language", 0);
        Sfx.choice = h.get("tune", Sfx.AUTO);
        // Version 1 only knew on and off.
        Sfx.musicVol = h.get("musicVol", h.get("music", 1) == 1 ? 6 : 0);
        Sfx.soundVol = h.get("soundVol", h.get("sound", 1) == 1 ? 9 : 0);
        Sfx.buzz = h.get("buzz", 1) == 1;
        Sfx.mine.clear();
        for (String s : h.text("songs", "").split("\n")) if (s.length() > 0) Sfx.mine.add(s);
        for (int i = 0; i < 4; i++) {
            Look k = Look.first(i);
            // Version 2 had round monsters: their colour, hat and accessories move to the new animals.
            int old = h.get("look" + i, -1);
            if (old >= 0) {
                k.color = (old & 15) % Look.PAINT.length;
                k.hat = (old >> 16 & 31) % Look.HATS;
                k.extra = (old >> 21 & 15) % Look.EXTRAS;
            } else k.hat = h.get("hat" + i, k.hat) % Look.HATS;
            Look.of[i] = Look.unpack(h.get("style" + i, k.pack()));
            Look.apply(i);
            Art.NAME[i] = h.text("name" + i, NAMES[i]);
        }
        for (int i = 0; i < Games.COUNT; i++) crown[i] = h.get("crown" + i, 0);
        for (int i = 0; i < 4; i++) grade[i] = h.get("grade" + i, 0) & 3;
        for (int i = 0; i < star.length; i++) for (int k = 0; k < 4; k++) star[i][k] = h.get("star" + i + "_" + k, 0);
        learn = h.get("learn", 0);
        calm = h.get("calm", 0) == 1;
        graphics = h.get("graphics", 0);
        Toon.style = Math.max(0, h.get("style", Toon.LIVE)) % Toon.STYLES;
        slow = h.get("slow", 0) == 1;
        paintWith();
        unfinished = h.text("party", "");
        for (int i = 0; i < level.length; i++) {
            boolean hard = Games.LEVEL_IS[i].equals("DIFFICULTY"), later = Games.STAGE_IS[i].equals("DIFFICULTY");
            level[i] = Math.min(Games.LEVEL[i].length - 1, h.get("level" + i, hard ? 1 : 0));
            stage[i] = Math.min(Games.STAGE[i].length - 1, h.get("stage" + i, later ? 1 : 0));
            for (int k = 0; k < Games.LEVEL[i].length; k++) for (int q = 0; q < Games.STAGE[i].length; q++) record[i][k][q] = h.get(recordKey(i, k, q), 0);
        }
        speak();
        progress = new Progress(h);
        Calendar now = Calendar.getInstance();
        int month = now.get(Calendar.MONTH), day = now.get(Calendar.DAY_OF_MONTH);
        festive = month == Calendar.DECEMBER && day >= 15 || month == Calendar.JANUARY && day <= 14;
        hour = now.get(Calendar.HOUR_OF_DAY);
        fixCounts();
        diary = new Diary(this);
        screens = new Screens(this);
        music();
    }

    /** The first stage uses the names of version 3, so old records stay. */
    private static String recordKey(int game, int level, int stage) {
        return "record" + game + "_" + level + (stage == 0 ? "" : "_" + stage);
    }

    /** Set by the activity: enough memory for pictures as sharp as the screen. */
    static boolean strong;

    void paintWith() {
        boolean was = Art.lite;
        Art.lite = graphics == 1 || graphics == 0 && slow;
        boolean sharp = Art.fine;
        Art.fine = !Art.lite && (graphics == 2 || strong);
        if (was != Art.lite || sharp != Art.fine) {
            Scene.forget();
            MiniGame.repaint();
        }
    }

    /** The drawing style of all characters. */
    void style(int k) {
        Toon.style = k;
        Toon.forget();
        MiniGame.repaint();
        screens.hall.forget();
        host.put("style", k);
    }

    /** Chosen anew in the settings: "auto" measures again. */
    void graphics(int choice) {
        graphics = choice;
        slow = false;
        lazy = 0;
        host.put("slow", 0);
        paintWith();
        save();
    }

    /** Real time between two pictures of a running game. Three slow stretches of two seconds each turn the light graphics on. */
    void measure(float dt) {
        if (graphics != 0 || slow || !playing() || dt > 0.25f) return;
        gauge += dt;
        gauged++;
        if (gauge < 2) return;
        // fewer than 42 pictures in a second
        if (gauged < gauge * 42) lazy++;
        else lazy = Math.max(0, lazy - 1);
        gauge = gauged = 0;
        if (lazy < 3) return;
        slow = true;
        host.put("slow", 1);
        paintWith();
    }

    void speak() {
        Tr.ru = language == 2 || language == 0 && java.util.Locale.getDefault().getLanguage().equals("ru");
    }

    void fixCounts() {
        humans = Math.max(1, Math.min(4, humans));
        bots = Math.max(0, Math.min(3, bots));
        if (humans + bots > 4) bots = 4 - humans;
        if (humans + bots < 2) bots = 1;
    }

    void save() {
        host.put("humans", humans);
        host.put("bots", bots);
        host.put("brain", brain);
        host.put("rounds", roundsAt);
        host.put("learn", learn);
        host.put("calm", calm ? 1 : 0);
        host.put("graphics", graphics);
        host.put("twists", twists ? 1 : 0);
        host.put("table", table ? 1 : 0);
        host.put("language", language);
        host.put("tune", Sfx.choice);
        host.put("musicVol", Sfx.musicVol);
        host.put("soundVol", Sfx.soundVol);
        host.put("buzz", Sfx.buzz ? 1 : 0);
        for (int i = 0; i < 4; i++) host.put("style" + i, Look.of[i].pack());
    }

    /** Puts on a new look. Two players never share a colour: whoever had it gets the old one. */
    void dress(int i, Look k) {
        for (int j = 0; j < 4; j++) if (j != i && Look.of[j].color == k.color) {
            Look.of[j].color = Look.of[i].color;
            Look.apply(j);
        }
        Look.of[i] = k;
        Look.apply(i);
        MiniGame.repaint();
        save();
    }

    public void named(int player, String s) {
        s = s == null ? "" : s.trim().toUpperCase(java.util.Locale.ROOT);
        if (s.length() > 10) s = s.substring(0, 10).trim();
        Art.NAME[player] = s.length() == 0 ? NAMES[player] : s;
        host.text("name" + player, NAMES[player], Art.NAME[player]);
    }

    /** The songs that the player picked from the phone. */
    public void songs(List<String> uris) {
        if (uris.isEmpty()) return;
        Sfx.mine.clear();
        StringBuilder b = new StringBuilder();
        for (String s : uris) {
            Sfx.mine.add(s);
            b.append(s).append('\n');
        }
        host.text("songs", "", b.toString());
        Sfx.choice = Sfx.MINE;
        Sfx.skipMine();
        save();
    }

    int crowns() {
        int k = 0;
        for (int v : crown) if (v > 0) k++;
        return k;
    }

    static int hatLock(int hat) {
        for (int[] k : HAT_LOCK) if (k[0] == hat) return k[1];
        return 0;
    }

    static int extraLock(int extra) {
        for (int[] k : EXTRA_LOCK) if (k[0] == extra) return k[1];
        return 0;
    }

    int seats() {
        return humans + bots;
    }

    boolean isHuman(int i) {
        return i < humans;
    }

    private boolean[] humanMask() {
        return new boolean[]{true, humans > 1, humans > 2, humans > 3};
    }

    void music() {
        Sfx.hurry(false);
        if (screen == PLAY || screen == INTRO) Sfx.tune(Games.TUNE[gameId]);
        else if (screen == PODIUM) Sfx.tune(Sfx.SAMBA);
        else if (screen == WARDROBE || screen == STYLES || screen == TROPHIES || screen == HALL || screen == BOARD) Sfx.tune(Sfx.LOUNGE);
        else if (screen == ARENA) Sfx.tune(Sfx.NEON);
        else if (screen == SCHOOL || screen == DIARY) Sfx.tune(Sfx.SNOWDAY);
        else if (screen != RESULT && screen != REVIEW) Sfx.tune(festive ? Sfx.NEWYEAR : Sfx.THEME);
    }

    void go(int s) {
        boolean soft = screen == INTRO && s == PLAY;
        screen = s;
        at = 0;
        ui.clicked = false;
        paused = false;
        dropTouches();
        if (s != PLAY) Voice.quiet();
        if (!soft) {
            wipe = 1;
            wipeX = ui.clickX == 0 ? W / 2 : ui.clickX;
            wipeY = ui.clickX == 0 ? H / 2 : ui.clickY;
        }
        if (s == MENU) progress.wake();
        screens.entered(s);
        music();
    }

    // ---------------------------------------------------------------- flow

    public void startParty() {
        party = true;
        third = false;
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
            if (Games.KIND[id] == MiniGame.TURN && want < Games.COUNT && ++turns > allowed) continue;
            list[k++] = id;
        }
        if (learn > 0) {
            // Russian is for those who read the menus in Russian.
            int[] pool = lessons(Tr.ru ? -1 : 0);
            for (int q = learn == 1 ? 1 : 0, m = 0; q < want; q += learn == 1 ? 2 : 1, m++) list[q] = pool[m % pool.length];
        }
        intro(list[0]);
    }

    /** Learning games in random order: of one page of the School, or of all subjects together (-1). */
    private int[] lessons(int page) {
        int[] a = page >= 0 ? Games.page(page).clone() : new int[Games.END - Games.LEARN];
        if (page < 0) for (int k = 0; k < a.length; k++) a[k] = Games.LEARN + k;
        for (int i = a.length - 1; i > 0; i--) {
            int j = rnd.nextInt(i + 1), v = a[i];
            a[i] = a[j];
            a[j] = v;
        }
        return a;
    }

    /** Five learning games of one page in a row, with points and a podium. */
    void marathon(int page) {
        row(java.util.Arrays.copyOf(lessons(page), 5), page == 2);
    }

    /** The same with the topics that player i knows least. */
    void drill(int i, int page) {
        row(diary.weak(i, page), false);
    }

    private void row(int[] games, boolean grade3) {
        party = true;
        third = grade3;
        round = 0;
        for (int i = 0; i < 4; i++) total[i] = tapsAll[i] = wins[i] = lasts[i] = 0;
        list = games;
        intro(list[0]);
    }

    // ---------------------------------------------------------------- a party that goes on another time

    /** Remembers the party: the phone may ring, and Android may close the app. next is the round to go on with. */
    private void keep(int next) {
        StringBuilder b = new StringBuilder().append(next).append(',').append(third ? 1 : 0).append(',').append(humans).append(',').append(bots);
        for (int i = 0; i < 4; i++) b.append(',').append(total[i]).append(',').append(tapsAll[i]).append(',').append(wins[i]).append(',').append(lasts[i]);
        for (int id : list) b.append(',').append(id);
        forget(b.toString());
    }

    private void forget(String now) {
        unfinished = now;
        host.text("party", "", now);
    }

    private int[] kept() {
        String[] p = unfinished.split(",");
        int[] v = new int[p.length];
        try {
            for (int k = 0; k < v.length; k++) v[k] = Integer.parseInt(p[k]);
        } catch (NumberFormatException e) {
            return null;
        }
        if (v.length < 22 || v[0] < 0 || v[0] > v.length - 20 || v[2] < 1 || v[3] < 0 || v[2] + v[3] < 2 || v[2] + v[3] > 4) return null;
        for (int k = 20; k < v.length; k++) if (v[k] < 0 || v[k] >= Games.END || v[k] >= Games.COUNT && v[k] < Games.LEARN) return null;
        return v;
    }

    /** Round (from 1) and number of rounds of a party that can go on, or null. The first round is not worth a button. */
    int[] waiting() {
        int[] v = unfinished.length() == 0 ? null : kept();
        return v == null || v[0] == 0 ? null : new int[]{Math.min(v[0] + 1, v.length - 20), v.length - 20};
    }

    void resume() {
        int[] v = kept();
        if (v == null) return;
        party = true;
        third = v[1] == 1;
        humans = v[2];
        bots = v[3];
        for (int i = 0; i < 4; i++) {
            total[i] = v[4 + i * 4];
            tapsAll[i] = v[5 + i * 4];
            wins[i] = v[6 + i * 4];
            lasts[i] = v[7 + i * 4];
        }
        list = java.util.Arrays.copyOfRange(v, 20, v.length);
        round = v[0] - 1;
        save();
        next();
    }

    /** The page of the School on which the present lesson is found, and the lesson after it. */
    int lessonPage() {
        return third ? 2 : gameId >= Games.ENGLISH ? 3 : Games.russian(gameId) ? 1 : 0;
    }

    int nextLesson() {
        int[] a = Games.page(lessonPage());
        for (int k = 0; k < a.length; k++) if (a[k] == gameId) return a[(k + 1) % a.length];
        return a[0];
    }

    /** The grade on which player i works now; robots know as much as the first player. */
    int gradeOf(int i) {
        return third ? 2 : grade[isHuman(i) ? i : 0];
    }

    public void startSingle(int id) {
        party = false;
        round = 0;
        for (int i = 0; i < 4; i++) total[i] = 0;
        intro(id);
    }

    /** Puts a board game on the table. */
    void match(Match m) {
        match = m;
        go(BOARD);
    }

    /** Starts a full-size game straight away: its first seconds explain the controls. */
    public void startBig(int id) {
        party = false;
        round = 0;
        twist = NONE;
        gameId = id;
        for (int i = 0; i < 4; i++) total[i] = 0;
        host.put("level" + (id - Games.COUNT), level[id - Games.COUNT]);
        host.put("stage" + (id - Games.COUNT), stage[id - Games.COUNT]);
        play();
    }

    boolean big() {
        return gameId >= Games.COUNT && gameId < Games.LEARN;
    }

    /** A learning game. */
    boolean lesson() {
        return gameId >= Games.LEARN;
    }

    /** The screen on which the present game was chosen. */
    int shelf() {
        return big() ? ARENA : lesson() ? SCHOOL : GRID;
    }

    private void grades(MiniGame g) {
        if (g instanceof Lesson) for (int i = 0; i < 4; i++) ((Lesson) g).grade[i] = gradeOf(i);
    }

    void intro(int id) {
        gameId = id;
        twist = NONE;
        if (party && round == list.length - 1) twist = DOUBLE;
        else if (party && twists && !lesson() && round > 0 && rnd.nextInt(100) < 40) {
            twist = 1 + rnd.nextInt(8);
            if (twist == FLIP && Games.KIND[id] != MiniGame.BTN || Games.KIND[id] == MiniGame.TURN) twist = DOUBLE;
        }
        if (party) keep(round);
        newDemo();
        for (int i = 0; i < 4; i++) ready[i] = false;
        go(INTRO);
    }

    /** Swaps the coming game for another one that this party has not seen. */
    void another() {
        // The same kind of game: a lesson for a lesson.
        int[] pool = lesson() ? lessons(lessonPage()) : null;
        int id = pool == null ? rnd.nextInt(Games.COUNT) : pool[pool[0] == gameId ? 1 : 0];
        if (party) {
            boolean used = true;
            for (int tries = 0; used && tries < 300; tries++) {
                id = pool == null ? rnd.nextInt(Games.COUNT) : pool[tries % pool.length];
                used = false;
                for (int v : list) used |= v == id;
            }
            list[round] = id;
        }
        intro(id);
    }

    private void newDemo() {
        demo = Games.make(gameId);
        grades(demo);
        demo.setup(Math.max(seats(), 2), null, W, H, 0.7f, rnd.nextLong(), true, false);
    }

    void play() {
        demo = null;
        game = Games.make(gameId);
        grades(game);
        if (game instanceof BigGame) {
            BigGame g = (BigGame) game;
            g.level = level[gameId - Games.COUNT];
            g.stage = stage[gameId - Games.COUNT];
            g.record = record[gameId - Games.COUNT][g.level][g.stage];
            g.table = table;
        }
        game.setup(seats(), humanMask(), W, H, new float[]{0.3f, 0.62f, 0.92f}[brain], rnd.nextLong(), false, table && humans > 1);
        if (calm && lesson()) {
            ((Lesson) game).calm = true;
            game.limit *= 1.6f;
        }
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
            if (place[i] == 0 && isHuman(i) && worst > 0 && !big() && !lesson()) {
                crown[gameId] = i + 1;
                host.put("crown" + gameId, i + 1);
            }
        }
        newRecord = false;
        if (big()) {
            int k = gameId - Games.COUNT, v = ((BigGame) game).result();
            newRecord = v > record[k][level[k]][stage[k]];
            if (newRecord) host.put(recordKey(k, level[k], stage[k]), record[k][level[k]][stage[k]] = v);
        }
        boolean won = false;
        for (int i = 0; i < humans; i++) won |= place[i] == 0 && worst > 0;
        if (big() && ((BigGame) game).coop) won = newRecord;
        int[] deeds = big() ? ((BigGame) game).deeds : null;
        if (lesson()) {
            Lesson g = (Lesson) game;
            deeds = new int[Progress.STATS];
            for (int i = 0; i < humans; i++) {
                deeds[Progress.RIGHT] += g.right[i];
                diary.note(i, gameId, g.right[i], g.wrong[i]);
                int k = gameId - Games.LEARN, v = g.stars(i);
                int w = g.grade[i];
                if (v > star[k][w]) host.put("star" + k + "_" + w, star[k][w] = v);
            }
        }
        progress.finished(gameId, won, humans, game.t, newRecord, deeds);
        if (party) keep(round + 1);
        for (int i = n - 1; i >= 0; i--) if (place[i] == 0) Sfx.voice(i);
        Sfx.play(Sfx.WIN);
        go(RESULT);
        for (int k = 0; k < 3; k++) fx.party(W * (0.25f + k * 0.25f), H * 0.9f, 22);
    }

    void next() {
        round++;
        if (round >= list.length) {
            forget("");
            progress.partyOver();
            go(PODIUM);
            Sfx.play(Sfx.FANFARE);
            Sfx.play(Sfx.APPLAUSE);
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
            case RESULT:
                go(party ? MENU : shelf());
                return true;
            case STYLES:
                go(screens.stylesFrom);
                return true;
            case CREDITS:
                go(SETTINGS);
                return true;
            case REVIEW:
                go(RESULT);
                return true;
            case DIARY:
                go(SCHOOL);
                return true;
            case BOARD:
                go(HALL);
                return true;
            case WARDROBE:
                save();
                go(screens.wardrobeFrom);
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
        if (on) Voice.quiet();
        ui.clicked = false;
        dropTouches();
    }

    // ---------------------------------------------------------------- time

    public void frame(float dt) {
        dt = Math.min(dt, 0.1f);
        time += dt;
        at += dt;
        fx.update(dt);
        Sfx.tick(dt);
        wipe = Math.max(0, wipe - dt * 2.6f);
        screens.step(dt);
        pads.step(dt);
        if (screen == INTRO && demo != null) {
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
            // The finish plays in slow motion.
            float speed = game.overT >= 0 && game.overT < 0.35f ? 0.35f : twist == TURBO ? 1.4f : twist == WARP ? 1.05f + 0.5f * MiniGame.sin(time * 1.7f) : 1;
            acc += dt * speed;
            while (acc >= STEP && screen == PLAY) {
                acc -= STEP;
                game.step(STEP);
                if (game.done) score();
            }
            if (screen != PLAY) return;
            Sfx.hurry(game.rush && game.overT < 0);
            if (twist == QUAKE) game.fx.shake = Math.max(game.fx.shake, 7);
            if (twist == FLY) buzz(dt);
        } else if (screen == PODIUM && at < 9 && rnd.nextInt(3) == 0) fx.confetti(W);
    }

    private void buzz(float dt) {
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

    // ---------------------------------------------------------------- touch

    private void dropTouches() {
        if (match != null) match.drop();
        if (game instanceof BigGame && screen == PLAY) for (int i = 0; i < Ui.P; i++) if (seatOf[i] >= 0) drop(i, seatOf[i]);
        if (game != null) for (int i = 0; i < 4; i++) if (owner[i] >= 0 && screen == PLAY) game.touchUp(i, ui.qx[owner[i]], ui.qy[owner[i]]);
        for (int i = 0; i < 4; i++) owner[i] = -1;
        for (int i = 0; i < Ui.P; i++) {
            ui.live[i] = false;
            seatOf[i] = -1;
        }
    }

    /** With private panels the far players tap along the top edge, so the timer moves between the panels. */
    boolean timerInMiddle() {
        return Games.KIND[gameId] == MiniGame.PAD && humans > 1;
    }

    private boolean overTimer(float x, float y) {
        if (big()) return Math.abs(x - W / 2) < 46 && (humans > 1 ? Math.abs(y - H / 2) < 30 : y < 56);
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

    boolean playing() {
        return screen == PLAY && !paused && countdown <= 0 && game != null;
    }

    /** Player i has read the rules. */
    void readyUp(int i) {
        if (screen != INTRO || at <= 0.35f) return;
        if (!ready[i]) {
            ready[i] = true;
            Sfx.voice(i);
            Sfx.vibrate(15);
            fx.party(i == 0 || i == 3 ? 90 : W - 90, i == 0 || i == 2 ? H - 90 : 150, 10);
        }
        boolean all = true;
        for (int k = 0; k < humans; k++) all &= ready[k];
        if (all) play();
    }

    /** A controller presses the one button of player i. */
    void press(int id, int i) {
        if (owner[i] >= 0) return;
        ui.live[id] = true;
        ui.qx[id] = ui.x0[id] = ox[id] = i == 0 || i == 3 ? 60 : W - 60;
        ui.qy[id] = ui.y0[id] = oy[id] = i == 0 || i == 2 ? H - 60 : 60;
        owner[i] = id;
        seatOf[id] = i;
        game.touchDown(i, ox[id], oy[id]);
    }

    public void down(int id, float x, float y) {
        if (id < 0 || id >= Ui.P) return;
        ui.live[id] = true;
        seatOf[id] = -1;
        ui.qx[id] = ui.x0[id] = ox[id] = x;
        ui.qy[id] = ui.y0[id] = oy[id] = y;
        ui.dragged = false;
        if (screen == BOARD) {
            match.down(id, x, y);
            return;
        }
        if (screen == INTRO && at > 0.35f && !(Math.abs(y - H / 2) < 70 && (x < 130 || x > W - 130))) {
            readyUp(nearest(x, y));
            return;
        }
        if (!playing()) return;
        if (overTimer(x, y)) {
            setPaused(true);
            Sfx.play(Sfx.UI);
            return;
        }
        int kind = Games.KIND[gameId];
        if (kind == MiniGame.FULL) {
            grab(id, x, y);
            return;
        }
        if (kind == MiniGame.TURN) {
            game.touchTap(x, y);
            return;
        }
        int s = kind == MiniGame.PAD ? ((PadGame) game).seatAt(x, y) : nearest(x, y);
        if (s < 0) return;
        if (owner[s] >= 0) {
            // A second finger in the same corner: buttons re-press, everything else ignores it. In a lesson the newest
            // finger counts, or a palm resting on the panel would block every answer.
            if (kind != MiniGame.BTN && !lesson()) return;
            game.touchUp(s, ui.qx[owner[s]], ui.qy[owner[s]]);
            seatOf[owner[s]] = -1;
        }
        owner[s] = id;
        seatOf[id] = s;
        game.touchDown(s, x, y);
    }

    public void move(int id, float x, float y) {
        if (id < 0 || id >= Ui.P || !ui.live[id]) return;
        screens.dragged(x - ui.qx[id], y - ui.qy[id]);
        ui.qx[id] = x;
        ui.qy[id] = y;
        if (MiniGame.dist(x, y, ui.x0[id], ui.y0[id]) > 16) ui.dragged = true;
        if (screen == BOARD) match.move(id, x, y);
        int s = seatOf[id];
        if (s < 0 || !playing()) return;
        if (game instanceof BigGame) {
            drag(id, x, y);
            return;
        }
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
        if (id < 0 || id >= Ui.P || !ui.live[id]) return;
        ui.live[id] = false;
        if (screen == BOARD && match.up(id, x, y)) return;
        int s = seatOf[id];
        seatOf[id] = -1;
        if (s >= 0 && game instanceof BigGame) {
            if (screen == PLAY) drop(id, s);
            return;
        }
        if (s >= 0) {
            owner[s] = -1;
            if (playing()) game.touchUp(s, x, y);
            return;
        }
        if (!ui.dragged) {
            ui.clicked = true;
            ui.clickX = x;
            ui.clickY = y;
        }
    }

    // ---------------------------------------------------------------- stick and buttons of the full-size games

    /** What a finger holds: 0 the stick, 1 button A, 2 button B. */
    private final int[] role = new int[Ui.P];

    private void grab(int id, float x, float y) {
        BigGame g = (BigGame) game;
        int v = g.viewAt(x, y);
        if (v < 0) return;
        float lx = g.localX(v, x), ly = g.localY(v, y);
        int want = lx < g.vw[v] * 0.48f ? 0 : MiniGame.dist(lx, ly, g.buttonX(v, 0), g.buttonY(v, 0)) - 14 <= MiniGame.dist(lx, ly, g.buttonX(v, 1), g.buttonY(v, 1)) ? 1 : 2;
        for (int k = 0; k < Ui.P; k++) if (k != id && seatOf[k] == g.seat[v] && role[k] == want) drop(k, seatOf[k]);
        g.pad[g.seat[v]] = false;
        seatOf[id] = g.seat[v];
        role[id] = want;
        slide[id] = lx;
        if (want > 0) g.button(g.seat[v], want - 1, true);
        else {
            // The stick appears under the thumb, a little pulled towards its usual place.
            g.baseX[v] = g.thumbX[v] = lx;
            g.baseY[v] = g.thumbY[v] = ly;
        }
    }

    private final float[] slide = new float[Ui.P];

    private void drag(int id, float x, float y) {
        BigGame g = (BigGame) game;
        int s = seatOf[id];
        int v = s;
        float lx = g.localX(v, x), ly = g.localY(v, y), r = 62 * g.grip(v), dx = lx - g.baseX[v], dy = ly - g.baseY[v], l = MiniGame.dist(0, 0, dx, dy);
        if (role[id] != 0) {
            if (role[id] == 1) g.swipe(s, (lx - slide[id]) / g.grip(v));
            slide[id] = lx;
            return;
        }
        g.thumbX[v] = lx;
        g.thumbY[v] = ly;
        if (l > r) {
            g.baseX[v] = lx - dx / l * r;
            g.baseY[v] = ly - dy / l * r;
            dx = dx / l * r;
            dy = dy / l * r;
        }
        // In a shared picture "right" is the same direction for everybody; in a split one it is the owner's right.
        float m = g.split || !g.turned[v] ? 1 : -1;
        g.stick(s, l < 7 ? 0 : dx / r * m, l < 7 ? 0 : dy / r * m);
    }

    private void drop(int id, int s) {
        BigGame g = (BigGame) game;
        seatOf[id] = -1;
        if (role[id] == 0) {
            g.thumbX[s] = Float.NaN;
            g.stick(s, 0, 0);
        } else g.button(s, role[id] - 1, false);
    }

    public void cancel() {
        dropTouches();
    }

    /** Finger that steers seat i, or -1, with the centre of its stick. */
    int finger(int i) {
        return owner[i];
    }

    float stickX(int finger) {
        return ox[finger];
    }

    float stickY(int finger) {
        return oy[finger];
    }

    public void draw(Canvas c) {
        screens.draw(c);
        pads.draw(c);
        ui.clicked = false;
    }
}
