package com.elbowroom.game;

import java.util.Calendar;
import java.util.Random;

/**
 * What stays when a game is over: coins, experience, things bought, trophies, the tasks of the day.
 * All of it is earned by playing and lives only on this phone.
 */
public final class Progress {
    // Counters. Those from BEST on keep the highest value instead of a sum.
    public static final int PLAYED = 0, WON = 1, PARTIES = 2, BIG = 3, TOGETHER = 4, RECORDS = 5, EARNED = 6, SPENT = 7, MONSTERS = 8, RACES = 9, FRAGS = 10, ROYALES = 11, KOS = 12, SHIPS = 13, ROOMS = 14,
            GEMS = 15, GOALS = 16, PLANES = 17, TOWERS = 18, BOSSES = 19, DAILIES = 20, DRESSED = 21, CUPS = 22, BEST = 23, WAVE = 23, SECTOR = 24, FLOOR = 25, DEPTH = 26, SIEGE = 27, STREAK = 28, DIFFERENT = 29,
            ALLBIG = 30,
            RIGHT = 31, LESSONS = 32, STATS = 33;
    static final String[] STAT = {"GAMES PLAYED", "GAMES WON", "PARTIES FINISHED", "BIG GAMES PLAYED", "GAMES WITH FRIENDS", "RECORDS BEATEN", "COINS EARNED", "COINS SPENT", "MONSTERS BEATEN", "RACES WON", "KNOCK-OUTS IN THE LAB",
            "ISLANDS CONQUERED", "KNOCK-OUTS IN THE RING", "SHIPS SHOT DOWN", "DUNGEON ROOMS CLEARED", "GEMS DUG UP", "GOALS SCORED", "PLANES SHOT DOWN", "TOWERS BUILT", "BOSSES BEATEN", "DAILY TASKS DONE", "NEW OUTFITS", "CUPS WON",
            "BEST WAVE OF THE NIGHT", "FURTHEST SECTOR", "DEEPEST DUNGEON FLOOR", "DEEPEST SHAFT", "LONGEST SIEGE", "DAYS IN A ROW", "DIFFERENT PARTY GAMES", "DIFFERENT BIG GAMES", "RIGHT ANSWERS", "LEARNING GAMES PLAYED"};

    /** Name, what to do, counter, how many, coins. */
    static final Object[][] TROPHY = {
            {"FIRST STEPS", "Play a game", PLAYED, 1, 20}, {"REGULAR", "Play 50 games", PLAYED, 50, 100}, {"LEGEND", "Play 500 games", PLAYED, 500, 600},
            {"WINNER", "Win 10 games", WON, 10, 60}, {"CHAMPION", "Win 100 games", WON, 100, 400}, {"EXPLORER", "Play 32 different party games", DIFFERENT, 32, 150}, {"SEEN IT ALL", "Play all 64 party games", DIFFERENT, 64, 400},
            {"PARTY ANIMAL", "Finish 5 parties", PARTIES, 5, 120}, {"BIG LEAGUE", "Play every big game", ALLBIG, 11, 250}, {"GOOD COMPANY", "Play 30 games with friends", TOGETHER, 30, 150}, {"RECORD HUNTER", "Beat 15 records", RECORDS, 15, 150},
            {"NIGHT WATCH", "Reach wave 10 in Nightfall", WAVE, 10, 120}, {"DAWN", "Reach wave 20 in Nightfall", WAVE, 20, 400}, {"MONSTER HUNTER", "Beat 1000 monsters", MONSTERS, 1000, 250},
            {"PODIUM", "Win a race", RACES, 1, 60}, {"SPEED KING", "Win 15 races", RACES, 15, 250}, {"CUP COLLECTOR", "Win a cup", CUPS, 1, 300},
            {"SHARPSHOOTER", "Knock out 100 in Black Lab", FRAGS, 100, 200}, {"LAST ONE STANDING", "Win in Zero Zone", ROYALES, 1, 150}, {"KING OF THE ISLAND", "Win 10 times in Zero Zone", ROYALES, 10, 500},
            {"HEAVY PAW", "50 knock-outs in Claw Clash", KOS, 50, 200}, {"STAR PILOT", "Shoot down 500 ships", SHIPS, 500, 200}, {"INTO THE UNKNOWN", "Reach sector 6 in Starfall", SECTOR, 6, 300},
            {"LANTERN BEARER", "Reach floor 4 in Depths", FLOOR, 4, 150}, {"DUNGEON MASTER", "Reach floor 9 in Depths", FLOOR, 9, 500}, {"GEM COLLECTOR", "Dig up 200 gems", GEMS, 200, 200}, {"HEART OF THE WORLD", "Dig down to the core", DEPTH, 100, 300},
            {"STRIKER", "Score 25 goals", GOALS, 25, 200}, {"ACE", "Shoot down 50 planes", PLANES, 50, 200}, {"ARCHITECT", "Build 100 towers", TOWERS, 100, 200}, {"UNBREAKABLE", "Hold out 15 waves in Tower Siege", SIEGE, 15, 300},
            {"GIANT SLAYER", "Beat 25 bosses", BOSSES, 25, 350}, {"FAITHFUL", "Play 7 days in a row", STREAK, 7, 300}, {"BUSY BEE", "Finish 20 daily tasks", DAILIES, 20, 300}, {"FASHION ICON", "Buy 10 things in the wardrobe", DRESSED, 10, 150},
            {"BRIGHT MIND", "Give 100 right answers", RIGHT, 100, 100}, {"PROFESSOR", "Give 1000 right answers", RIGHT, 1000, 500}, {"TOP OF THE CLASS", "Play 25 learning games", LESSONS, 25, 200}};

    /** Tasks of the day: text with a number, counter, choices of numbers. */
    static final String[] TASK = {"Play # games", "Win # games", "Play # big games", "Play # games with friends", "Beat # monsters", "Knock out # in Black Lab or Claw Clash", "Finish a party", "Score # goals", "Shoot down # planes or ships",
            "Dig up # gems", "Win a race", "Build # towers", "Clear # dungeon rooms", "Beat # bosses", "Give # right answers", "Play # learning games"};
    private static final int[][] TASK_OF = {{PLAYED}, {WON}, {BIG}, {TOGETHER}, {MONSTERS}, {FRAGS, KOS}, {PARTIES}, {GOALS}, {PLANES, SHIPS}, {GEMS}, {RACES}, {TOWERS}, {ROOMS}, {BOSSES}, {RIGHT}, {LESSONS}};
    private static final int[] TASK_GOAL = {6, 3, 2, 3, 60, 10, 1, 3, 25, 15, 1, 8, 8, 1, 25, 2}, TASK_PAY = {60, 70, 60, 70, 60, 70, 100, 70, 60, 60, 80, 60, 70, 90, 70, 60};

    /** Prices of things that cannot be worn from the start: part of the wardrobe, number, coins. */
    static final int ANIMAL = 0, WEAR = 3, HAT = 4, EXTRA = 5;
    private static final int[][] PRICE = {{ANIMAL, 20, 400}, {ANIMAL, 21, 400}, {ANIMAL, 22, 500}, {ANIMAL, 23, 600},
            {WEAR, 12, 250}, {WEAR, 13, 300}, {WEAR, 14, 300}, {WEAR, 15, 450},
            {HAT, 28, 80}, {HAT, 29, 100}, {HAT, 30, 120}, {HAT, 31, 120}, {HAT, 32, 150}, {HAT, 33, 150}, {HAT, 34, 180}, {HAT, 35, 200}, {HAT, 36, 250}, {HAT, 37, 250}, {HAT, 38, 350}, {HAT, 39, 500},
            {EXTRA, 14, 120}, {EXTRA, 15, 150}, {EXTRA, 16, 250}, {EXTRA, 17, 400}, {ANIMAL, 24, 300}};

    private final Shell.Host h;
    int coins, xp;
    final int[] stat = new int[STATS];
    /** One bit per trophy that has been handed out. */
    private long trophies;
    private long bought;
    /** Party games that have been played, and big ones. */
    private long seen;
    private int seenBig;
    final int[] task = new int[3], done = new int[3];
    private int day, lastDay;

    /** News waiting to be shown on the screen: a title, a line, coins. */
    final java.util.ArrayDeque<String[]> news = new java.util.ArrayDeque<String[]>();
    /** Coins and experience of the last game. */
    int lastCoins, lastXp;

    Progress(Shell.Host host) {
        h = host;
        coins = h.get("coins", 50);
        xp = h.get("xp", 0);
        for (int i = 0; i < STATS; i++) stat[i] = h.get("stat" + i, 0);
        trophies = big("trophies");
        bought = big("bought");
        seen = big("seen");
        seenBig = h.get("seenBig", 0);
        wake();
    }

    /** Looks at the calendar: the app may stay open past midnight. */
    void wake() {
        Calendar c = Calendar.getInstance();
        int d = c.get(Calendar.YEAR) * 366 + c.get(Calendar.DAY_OF_YEAR);
        if (d != day) today(d);
    }

    private long big(String key) {
        return h.get(key + "Lo", 0) & 0xFFFFFFFFL | (long) h.get(key + "Hi", 0) << 32;
    }

    private void big(String key, long v) {
        h.put(key + "Lo", (int) v);
        h.put(key + "Hi", (int) (v >>> 32));
    }

    /** A new day brings three new tasks. */
    void today(int d) {
        day = d;
        lastDay = h.get("day", 0);
        Random r = new Random(d * 7919L);
        for (int k = 0; k < 3; k++) {
            boolean twin;
            do {
                task[k] = r.nextInt(TASK.length);
                twin = false;
                for (int q = 0; q < k; q++) twin |= task[q] == task[k];
            } while (twin);
            done[k] = lastDay == d ? h.get("task" + k, 0) : 0;
        }
        if (lastDay == d) return;
        h.put("day", d);
        for (int k = 0; k < 3; k++) h.put("task" + k, 0);
        int row = lastDay > 0 && follows(lastDay, d) ? h.get("row", 1) + 1 : 1;
        h.put("row", row);
        if (row > stat[STREAK]) h.put("stat" + STREAK, stat[STREAK] = row);
        if (lastDay > 0) {
            int gift = Math.min(100, 20 + row * 10);
            pay(gift);
            news.add(new String[]{"WELCOME BACK!", Tr.f("Day # in a row", row), String.valueOf(gift)});
            check();
        }
    }

    /** Is b the day after a? Days are numbered year * 366 + day of the year, so a short year leaves a gap. */
    private static boolean follows(int a, int b) {
        return b == a + 1 || b == a + 2 && b % 366 == 1;
    }

    // ---------------------------------------------------------------- coins

    private void pay(int k) {
        coins += k;
        stat[EARNED] += k;
        h.put("coins", coins);
        h.put("stat" + EARNED, stat[EARNED]);
    }

    /** Experience for level v: every level takes a little longer. */
    static int need(int v) {
        return 40 * v + 10 * v * v;
    }

    int level() {
        int v = 0;
        while (need(v + 1) <= xp) v++;
        return v + 1;
    }

    /** 0..1 on the way to the next level. */
    float along() {
        int v = level();
        return (xp - need(v - 1)) / (float) (need(v) - need(v - 1));
    }

    static int price(int part, int item) {
        for (int[] p : PRICE) if (p[0] == part && p[1] == item) return p[2];
        return 0;
    }

    private static int slot(int part, int item) {
        for (int k = 0; k < PRICE.length; k++) if (PRICE[k][0] == part && PRICE[k][1] == item) return k;
        return -1;
    }

    boolean owns(int part, int item) {
        int k = slot(part, item);
        return k < 0 || (bought >> k & 1) == 1;
    }

    /** What has been bought, for whoever keeps a picture of the shelves. */
    long wares() {
        return bought;
    }

    boolean buy(int part, int item) {
        int k = slot(part, item), p = price(part, item);
        if (k < 0 || owns(part, item) || coins < p) return false;
        coins -= p;
        bought |= 1L << k;
        h.put("coins", coins);
        big("bought", bought);
        add(SPENT, p);
        add(DRESSED, 1);
        check();
        return true;
    }

    // ---------------------------------------------------------------- what happened

    /** Counters that keep the highest value. */
    private static boolean best(int what) {
        return what >= BEST && what < RIGHT;
    }

    private void add(int what, int v) {
        if (v == 0) return;
        int was = stat[what];
        stat[what] = best(what) ? Math.max(was, v) : was + v;
        if (stat[what] != was) h.put("stat" + what, stat[what]);
        if (!best(what)) for (int k = 0; k < 3; k++) for (int q : TASK_OF[task[k]]) if (q == what) work(k, v);
    }

    int goal(int k) {
        return TASK_GOAL[task[k]];
    }

    int reward(int k) {
        return TASK_PAY[task[k]];
    }

    String task(int k) {
        return Tr.f(TASK[task[k]], goal(k));
    }

    private void work(int k, int v) {
        if (done[k] >= goal(k)) return;
        done[k] = Math.min(goal(k), done[k] + v);
        h.put("task" + k, done[k]);
        if (done[k] < goal(k)) return;
        pay(reward(k));
        news.add(new String[]{"DAILY TASK DONE!", task(k), String.valueOf(reward(k))});
        stat[DAILIES]++;
        h.put("stat" + DAILIES, stat[DAILIES]);
    }

    boolean has(int trophy) {
        return (trophies >> trophy & 1) == 1;
    }

    int trophyCount() {
        return Long.bitCount(trophies);
    }

    private void check() {
        for (int k = 0; k < TROPHY.length; k++) {
            if (has(k) || stat[(Integer) TROPHY[k][2]] < (Integer) TROPHY[k][3]) continue;
            trophies |= 1L << k;
            big("trophies", trophies);
            pay((Integer) TROPHY[k][4]);
            news.add(new String[]{"TROPHY: #", (String) TROPHY[k][0], String.valueOf(TROPHY[k][4])});
        }
    }

    /**
     * A game is over.
     *
     * @param won     a person came first against somebody
     * @param people  number of people at the table
     * @param seconds how long it took
     */
    void finished(int id, boolean won, int people, float seconds, boolean record, int[] deeds) {
        boolean full = id >= Games.COUNT && id < Games.LEARN, lesson = id >= Games.LEARN;
        lastCoins = (full ? 6 + Math.min(40, (int) (seconds / 9)) : 5) + (won ? full ? 15 : 7 : 0) + (record ? 10 : 0) + (people > 1 ? 3 : 0);
        // Knowledge pays: a coin for every second right answer.
        if (lesson && deeds != null) lastCoins += Math.min(15, deeds[RIGHT] / 2);
        lastXp = (full ? 10 + Math.min(50, (int) (seconds / 7)) : 8) + (won ? 8 : 0);
        pay(lastCoins);
        int was = level();
        xp += lastXp;
        h.put("xp", xp);
        if (level() > was) {
            int gift = 30 + level() * 10;
            pay(gift);
            news.add(new String[]{"LEVEL #", String.valueOf(level()), String.valueOf(gift)});
        }
        add(PLAYED, 1);
        if (won) add(WON, 1);
        if (full) {
            add(BIG, 1);
            seenBig |= 1 << id - Games.COUNT;
            h.put("seenBig", seenBig);
            add(ALLBIG, Integer.bitCount(seenBig));
        } else if (lesson) add(LESSONS, 1);
        else {
            seen |= 1L << id;
            big("seen", seen);
            add(DIFFERENT, Long.bitCount(seen));
        }
        if (people > 1) add(TOGETHER, 1);
        if (record) add(RECORDS, 1);
        if (deeds != null) for (int k = 0; k < STATS; k++) add(k, deeds[k]);
        check();
    }

    /** A board game is over; pays coins and says how many. */
    int board(boolean won, int level, int people) {
        int pay = won ? 10 + level * 8 : people > 1 ? 6 : 4;
        pay(pay);
        add(PLAYED, 1);
        if (won) add(WON, 1);
        if (people > 1) add(TOGETHER, 1);
        check();
        return pay;
    }

    void partyOver() {
        add(PARTIES, 1);
        pay(25);
        check();
    }
}
