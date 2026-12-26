package com.elbowroom.game;

import static com.elbowroom.game.Art.*;
import static com.elbowroom.game.MiniGame.clamp;
import static com.elbowroom.game.MiniGame.cos;
import static com.elbowroom.game.MiniGame.dist;
import static com.elbowroom.game.MiniGame.sin;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;

import com.elbowroom.game.board.Board;
import com.elbowroom.game.board.Checkers;
import com.elbowroom.game.board.Chess;
import com.elbowroom.game.board.Corners;
import com.elbowroom.game.board.InARow;
import com.elbowroom.game.board.Ludo;
import com.elbowroom.game.board.Mill;
import com.elbowroom.game.board.Nardy;
import com.elbowroom.game.board.Reversi;
import com.elbowroom.game.board.Robot;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Random;

/** A board game on the table: pictures, fingers, robots, undo, hints. The rules are in the package board. */
final class Match {
    static final int CHESS = 0, CHECKERS = 1, GIVEAWAY = 2, CORNERS = 3, REVERSI = 4, FOUR = 5, FIVE = 6, MILL = 7, NARDY = 8, LUDO = 9, GAMES = 10;
    static final String[] NAME = {"CHESS", "CHECKERS", "GIVEAWAY", "CORNERS", "REVERSI", "FOUR IN A ROW", "FIVE IN A ROW", "MILL", "LONG BACKGAMMON", "LUDO"};
    static final String[] RULE = {
            "Catch the king of the other side.",
            "Russian checkers. Jump over all men of the other side.",
            "Checkers the other way round: lose all your men first!",
            "Lead your nine men into the corner of the other side.",
            "Enclose discs and turn them over. Most discs win.",
            "Drop discs. Four in a line win.",
            "Take turns to put stones. Five in a line win.",
            "Three in a line take a man of the other side.",
            "Lead fifteen men round the board and take them off first.",
            "Throw the dice and bring your four friends home.",
    };
    /** The rules in full, one sentence after the other. */
    static final String[] RULES = {
            "Tap a piece to see where it can go. A king under attack is in check and must be saved. If it cannot be saved, that is checkmate and the end. "
                    + "Castling: move the king two squares towards a rook. A pawn that reaches the last row becomes a queen, rook, bishop or knight. No moves without a check, or the same position three times: a draw.",
            "Men go diagonally forwards and jump over a man of the other side, also backwards. Jumping is a must, and you go on as long as you can. A man that reaches the last row becomes a king. "
                    + "A king flies over any distance. Without men or without moves you lose.",
            "All rules of checkers, but whoever has no men or no moves left wins. Jumping is a must here too, so make the other side eat your men!",
            "Men go one step straight, or jump over any neighbour, several times in a row. Nothing is taken. Whoever first fills the corner on the other side wins. No diagonal moves.",
            "Put a disc so that discs of the other side stand in a line between it and another one of yours. All of them turn over. If you cannot, you miss a turn. When nobody can move, the discs are counted.",
            "Tap a column and the disc falls down. Four of your colour in a line win: across, up or diagonally.",
            "Put a stone on any crossing. Five of yours in a line win: across, up or diagonally. Hold the finger on the board to aim.",
            "First put nine men each on the board, then move them along the lines. Three in a line are a mill: take one man of the other side. With only three men left you may jump anywhere. "
                    + "Whoever has two men left, or cannot move, loses.",
            "Throw the dice and use both numbers, a double counts four times. Men travel against the clock, never onto a point with men of the other side. Only one man a turn may leave the start pile. "
                    + "When all fifteen are in the last quarter, take them off the board.",
            "A six brings a friend out of the house, and you throw again. Land on somebody and they go back to their house. On stars and on the coloured starts everybody is safe. "
                    + "All four friends in the middle win.",
    };
    /** Tests: robots answer at once and do not think hard. */
    static boolean quick;

    private final Shell s;
    private final Ui ui;
    final int game;
    /** Level of the robot. */
    final int level;
    /** Two people at one phone. */
    final boolean friends;
    /** 1 when player 1 moves second. */
    final int side;
    /** For Ludo: people, and everybody. */
    final int people, all;

    Board b;
    private final ArrayList<Board> past = new ArrayList<>();
    private final ArrayList<String> log = new ArrayList<>(), keys = new ArrayList<>();
    private ArrayList<int[]> legal = new ArrayList<>();
    private int[] sel = new int[0];
    /** The last move, for the marks on the board. */
    private int[] last;
    private float cx, cy = 360, u, W;
    private boolean flip, still;

    // a move on its way
    private Board before;
    private int[] way;
    private final float[] wx = new float[80], wy = new float[80];
    private int wn, moverTurn;
    private float go = 1, goTime = 1;

    // dice
    private int dieA = 1, dieB = 1;
    private float roll;
    private boolean rolling;

    private Brain brain;
    private boolean hinting;
    private float thinking, wait, over, hintT, say, unhappy;
    private int[] hint;
    private String word = "";
    boolean finished, rules, peek;
    int coins;

    /** Thinks while the picture keeps moving. */
    private static final class Brain extends Thread {
        final Board b;
        final int level;
        final long seed;
        volatile int[] out;
        volatile boolean ready;

        Brain(Board b, int level, long seed) {
            super("robot");
            this.b = b;
            this.level = level;
            this.seed = seed;
        }

        @Override
        public void run() {
            try {
                out = quick ? Robot.think(b, level, new Random(seed), 1000, 250) : Robot.think(b, level, new Random(seed));
            } catch (RuntimeException e) {
                // The first legal move will do.
            }
            ready = true;
        }
    }

    Match(Shell shell, int game, int level, boolean friends, int side, int people, int all) {
        s = shell;
        ui = shell.ui;
        this.game = game;
        this.level = level;
        this.friends = friends;
        this.side = side;
        this.people = people;
        this.all = Math.max(all, people);
        b = make(game, this.all);
        measure();
        legal = b.mustRoll() ? new ArrayList<int[]>() : b.moves();
        keys.add(b.key());
        wait = 0.7f;
    }

    static Board make(int game, int all) {
        switch (game) {
            case CHESS: return new Chess();
            case CHECKERS: return new Checkers(false);
            case GIVEAWAY: return new Checkers(true);
            case CORNERS: return new Corners();
            case REVERSI: return new Reversi();
            case FOUR: return new InARow(true);
            case FIVE: return new InARow(false);
            case MILL: return new Mill();
            case NARDY: return new Nardy();
            default: return new Ludo(all);
        }
    }

    // ---------------------------------------------------------------- who plays

    /** Player of the app who has a turn. */
    int who(int turn) {
        return game == LUDO ? turn : (turn + side) % 2;
    }

    boolean human(int turn) {
        return game == LUDO ? turn < people : friends || who(turn) == 0;
    }

    boolean dice() {
        return game >= NARDY;
    }

    /** Is the phone lying between two people, so that the far one reads upside down? */
    private boolean opposite() {
        return friends && s.table && game != LUDO;
    }

    // ---------------------------------------------------------------- saving

    private void save() {
        if (still) return;
        StringBuilder t = new StringBuilder();
        t.append(level).append(';').append(friends ? 1 : 0).append(';').append(side).append(';').append(people).append(';').append(all).append(';');
        for (String e : log) t.append(e).append(' ');
        s.host.text("board" + game, "", b.winner != Board.RUNNING ? "" : t.toString());
    }

    /** The game that was left before its end, or null. */
    static Match load(Shell s, int game) {
        String t = s.host.text("board" + game, "");
        if (t.length() == 0) return null;
        try {
            String[] p = t.split(";", -1);
            Match m = new Match(s, game, Integer.parseInt(p[0]), p[1].equals("1"), Integer.parseInt(p[2]), Integer.parseInt(p[3]), Integer.parseInt(p[4]));
            for (String e : p[5].split(" ")) if (e.length() > 0) {
                String[] q = e.substring(1).split("-");
                int[] v = new int[q.length];
                for (int k = 0; k < v.length; k++) v[k] = Integer.parseInt(q[k]);
                if (e.charAt(0) == 'r') {
                    m.dieA = v[0];
                    m.dieB = v[1];
                    m.b.roll(v[0], v[1]);
                    m.log.add(e);
                } else {
                    boolean ok = false;
                    for (int[] l : m.b.moves()) ok |= Arrays.equals(l, v);
                    if (!ok) return null;
                    m.record(v);
                }
            }
            if (m.b.winner != Board.RUNNING) return null;
            m.legal = m.b.moves();
            return m;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private void record(int[] m) {
        if (!dice()) past.add(b.copy());
        StringBuilder t = new StringBuilder("m");
        for (int k = 0; k < m.length; k++) t.append(k == 0 ? "" : "-").append(m[k]);
        log.add(t.toString());
        last = m;
        b.play(m);
        b.settle();
        String key = b.key();
        keys.add(key);
        int same = 0;
        if (key.length() > 0) for (String k : keys) if (k.equals(key)) same++;
        if (same >= 3 && b.winner == Board.RUNNING) b.winner = Board.DRAW;
    }

    // ---------------------------------------------------------------- time

    void step(float dt) {
        hintT = Math.max(0, hintT - dt);
        say = Math.max(0, say - dt);
        unhappy = Math.max(0, unhappy - dt * 2);
        if (rolling) {
            roll += dt;
            if (roll > 0.75f) thrown();
            return;
        }
        if (go < 1) {
            float was = go * goTime;
            go = Math.min(1, go + dt / goTime);
            // a click for every hop
            if (wn > 2 && (int) (go * (wn - 1)) > (int) (was / goTime * (wn - 1)) && go < 1) Sfx.play(Sfx.TAP, 0.5f, 1.2f);
            if (go >= 1) landed();
            return;
        }
        if (wait > 0) {
            wait -= dt;
            return;
        }
        if (b.winner != Board.RUNNING) {
            if (!finished) finish();
            over += dt;
            return;
        }
        if (rules) return;
        if (hinting) {
            if (brain != null && brain.ready) {
                hint = brain.out;
                hintT = 4;
                brain = null;
                hinting = false;
            }
            return;
        }
        if (human(b.turn)) {
            // nothing to choose: the friend walks alone
            if (game == LUDO && !b.mustRoll() && legal.size() == 1) {
                thinking += dt;
                if (thinking > 0.45f) play(legal.get(0));
            }
            return;
        }
        thinking += dt;
        if (b.mustRoll()) {
            if (thinking > 0.55f) toss();
            return;
        }
        if (brain == null) think(game == LUDO ? Robot.MEDIUM : level);
        if (brain.ready && thinking > (dice() ? 0.5f : 0.7f)) {
            int[] m = brain.out;
            brain = null;
            play(m == null ? legal.get(0) : m);
        }
    }

    private void think(int how) {
        brain = new Brain(b.copy(), how, s.rnd.nextLong());
        if (quick) brain.run();
        else {
            brain.setPriority(Thread.NORM_PRIORITY - 1);
            brain.start();
        }
    }

    void toss() {
        if (rolling || !b.mustRoll()) return;
        dieA = 1 + s.rnd.nextInt(6);
        dieB = 1 + s.rnd.nextInt(6);
        rolling = true;
        roll = thinking = 0;
        Sfx.play(Sfx.ROLL);
    }

    private void thrown() {
        rolling = false;
        int was = b.turn;
        b.roll(dieA, dieB);
        log.add("r" + dieA + "-" + dieB);
        thinking = 0;
        if (b.mustRoll()) {
            tell(was == b.turn ? "ONCE MORE!" : "NO MOVES");
            wait = 0.9f;
        }
        next();
        save();
    }

    private void tell(String t) {
        word = t;
        say = 1.6f;
    }

    private void next() {
        legal = b.mustRoll() ? new ArrayList<int[]>() : b.moves();
        sel = new int[0];
        hint = null;
        thinking = 0;
    }

    /** Makes a move that has been checked and shows it. */
    void play(int[] m) {
        before = b.copy();
        moverTurn = b.turn;
        way = m;
        path(m);
        sel = new int[0];
        hint = null;
        record(m);
        float hop = game == LUDO ? 0.13f : game == CORNERS || game == CHECKERS || game == GIVEAWAY ? 0.21f : 0.28f;
        goTime = game == REVERSI ? 0.55f : game == FIVE ? 0.16f : game == FOUR ? 0.18f + 0.07f * (m[0] / 7) : Math.max(0.26f, hop * (wn - 1));
        go = 0;
        legal = new ArrayList<>();
        save();
    }

    private void landed() {
        boolean took = false;
        if (game == LUDO) for (int k = 0; k < 16; k++) took |= ((Ludo) before).at[k] >= 0 && ((Ludo) b).at[k] < 0;
        else if (game == NARDY) took = way[1] == Nardy.OFF;
        else if (game != REVERSI) for (int c = 0; c < cells(); c++) took |= man(before, c) != 0 && man(b, c) == 0 && c != way[0];
        if (game == CHESS) took |= man(before, way[1]) != 0;
        Sfx.play(took ? game == LUDO ? Sfx.BOING : Sfx.POP : game == FOUR ? Sfx.DRUM : game == REVERSI ? Sfx.CARD : Sfx.CHOP, took ? 1 : 0.6f, 1);
        if (took) s.fx.party(wx[wn - 1], wy[wn - 1], 7);
        if (game == CHESS && b.winner == Board.RUNNING && ((Chess) b).check()) {
            tell("CHECK!");
            Sfx.play(Sfx.BELL);
        } else if (game == REVERSI && b.winner == Board.RUNNING && b.turn == moverTurn) tell("NO MOVES");
        else if (game == LUDO && b.winner == Board.RUNNING && b.turn == moverTurn) tell("ONCE MORE!");
        else if (game == MILL && took) tell("A MILL!");
        next();
        wait = 0.12f;
    }

    private void finish() {
        finished = true;
        save();
        boolean won = b.winner >= 0 && human(b.winner), alone = game == LUDO ? people == 1 : !friends;
        if (won && alone && game != LUDO) {
            String key = "bw" + game + "_" + level;
            s.host.put(key, s.host.get(key, 0) + 1);
        }
        coins = s.progress.board(won && (alone || game == LUDO && all > people), game == LUDO ? 1 : level, alone ? 1 : 2);
        if (won) {
            Sfx.play(Sfx.FANFARE);
            Sfx.play(Sfx.APPLAUSE);
            s.fx.confetti(W);
        } else Sfx.play(b.winner == Board.DRAW ? Sfx.BELL : Sfx.LOSE);
    }

    /** Moves and throws so far. */
    int moves() {
        return log.size();
    }

    /** Where a friend of Ludo stands. */
    float[] where(int man) {
        friend((Ludo) b, man);
        return at.clone();
    }

    boolean canUndo() {
        if (dice() || past.isEmpty() || finished || b.winner != Board.RUNNING || go < 1) return false;
        if (friends) return true;
        for (Board q : past) if (human(q.turn)) return true;
        return false;
    }

    /** Takes back the last move; against a robot its answer too. */
    void undo() {
        if (!canUndo()) return;
        brain = null;
        hinting = false;
        do {
            b = past.remove(past.size() - 1);
            log.remove(log.size() - 1);
            keys.remove(keys.size() - 1);
        } while (!human(b.turn));
        last = null;
        next();
        save();
        Sfx.play(Sfx.WHOOSH);
    }

    void help() {
        if (hinting || !ready() || b.mustRoll()) return;
        hinting = true;
        think(Robot.HARD);
    }

    /** May a person touch the men now? */
    boolean ready() {
        return go >= 1 && !rolling && b.winner == Board.RUNNING && human(b.turn) && !rules && !hinting;
    }

    // ---------------------------------------------------------------- places

    private static final int[] LX = {6, 6, 6, 6, 6, 5, 4, 3, 2, 1, 0, 0, 0}, LY = {13, 12, 11, 10, 9, 8, 8, 8, 8, 8, 8, 7, 6};
    private static final float TRAY = 66, BAR = 30;
    private final float[] at = new float[2];

    private void measure() {
        W = s.W;
        cx = W / 2;
        flip = side == 1 && (game <= CORNERS || game == NARDY);
        u = game == FOUR ? 90 : game == FIVE ? 48 : game == MILL ? 88 : game == LUDO ? 43 : game == NARDY ? clamp((W - 330 - BAR - TRAY - 44) / 12, 42, 60) : 76;
    }

    private int cells() {
        return game == FOUR ? 42 : game == FIVE ? 169 : game == MILL || game == NARDY ? 24 : 64;
    }

    private float half() {
        return game == FOUR ? 3.5f * u + 24 : game == FIVE ? 6.5f * u + 16 : game == MILL ? 3.6f * u + 16 : game == LUDO ? 7.5f * u + 12 : game == NARDY ? 6 * u + (BAR + TRAY) / 2 + 22 : 4 * u + 24;
    }

    float px(int c) {
        if (game == FOUR) return cx + (c % 7 - 3) * u;
        if (game == FIVE) return cx + (c % 13 - 6) * u;
        if (game == MILL) return cx + (Mill.SPOT[c][0] - 3) * u;
        if (game == NARDY) {
            float l = cx - half() + 22;
            if (c == Nardy.OFF) return l + 12 * u + BAR + TRAY / 2;
            int v = flip ? (c + 12) % 24 : c, col = v < 12 ? 11 - v : v - 12;
            return l + (col + 0.5f) * u + (col > 5 ? BAR : 0);
        }
        return cx + ((flip ? 7 - (c & 7) : c & 7) - 3.5f) * u;
    }

    float py(int c) {
        if (game == FOUR) return cy + (c / 7 - 2.5f) * u + 14;
        if (game == FIVE) return cy + (c / 13 - 6) * u;
        if (game == MILL) return cy + (Mill.SPOT[c][1] - 3) * u;
        if (game == NARDY) return c == Nardy.OFF ? cy + 150 : upper(c) ? cy - 200 : cy + 200;
        return cy + ((flip ? 7 - (c >> 3) : c >> 3) - 3.5f) * u;
    }

    private boolean upper(int point) {
        return (flip ? (point + 12) % 24 : point) < 12;
    }

    /** Centre of the k-th man of n on a point. */
    private float stack(int point, int k, int n) {
        float r = u * 0.44f, gap = n < 2 ? 0 : Math.min(r * 1.9f, (262 - 2 * r) / (n - 1)), y = 298 - r - k * gap;
        return upper(point) ? cy - y : cy + y;
    }

    /** Place of a friend on the way of a corner. */
    private void spot(int corner, int p, int k) {
        float x, y;
        int turn = corner;
        if (p < 0) {
            x = 3 + (k % 2 == 0 ? -1.15f : 1.15f);
            y = 12 + (k < 2 ? -1.15f : 1.15f);
        } else if (p >= Ludo.HOME) {
            x = 7.5f + (k - 1.5f) * 0.55f;
            y = 8.45f;
        } else if (p >= Ludo.LANE) {
            x = 7.5f;
            y = 13.5f - (p - Ludo.LANE);
        } else {
            turn += p / 13;
            x = LX[p % 13] + 0.5f;
            y = LY[p % 13] + 0.5f;
        }
        for (int q = 0; q < turn % 4; q++) {
            float z = x;
            x = 15 - y;
            y = z;
        }
        at[0] = cx + (x - 7.5f) * u;
        at[1] = cy + (y - 7.5f) * u;
    }

    /** The same with a little order when several stand on one cell. */
    private void friend(Ludo q, int man) {
        spot(q.corner(man / 4), q.at[man], man % 4);
        int c = q.cell(man), n = 0, me = 0;
        boolean lane = q.at[man] >= Ludo.LANE && q.at[man] < Ludo.HOME;
        if (c < 0 && !lane) return;
        for (int k = 0; k < q.n * 4; k++) if (c >= 0 ? q.cell(k) == c : k / 4 == man / 4 && q.at[k] == q.at[man]) {
            if (k < man) me++;
            n++;
        }
        if (n < 2) return;
        at[0] += (n == 2 ? me * 2 - 1 : (me % 2) * 2 - 1) * 9;
        at[1] += n == 2 ? 0 : (me / 2 * 2 - 1) * 8;
    }

    /** What stands on a cell, 0 for nothing. */
    private int man(Board q, int c) {
        switch (game) {
            case CHESS: return ((Chess) q).at[c];
            case CHECKERS:
            case GIVEAWAY: return ((Checkers) q).at[c];
            case CORNERS: return ((Corners) q).at[c];
            case REVERSI: return ((Reversi) q).at[c];
            case MILL: return ((Mill) q).at[c];
            case FOUR:
            case FIVE: return ((InARow) q).at[c];
            default: return 0;
        }
    }

    private boolean put() {
        return game == REVERSI || game == FOUR || game == FIVE || game == MILL && ((Mill) before).hand[moverTurn] > 0;
    }

    private void path(int[] m) {
        wn = 0;
        if (game == LUDO) {
            Ludo q = (Ludo) b;
            int c = q.corner(b.turn), from = q.at[m[0]], to = from < 0 ? 0 : from + q.die;
            for (int p = from; p <= to; p++) {
                spot(c, p, m[0] % 4);
                point(at[0], at[1]);
            }
        } else if (game == NARDY) {
            Nardy q = (Nardy) b;
            int n = Math.abs(q.at[m[0]]);
            point(px(m[0]), stack(m[0], n - 1, n));
            if (m[1] == Nardy.OFF) point(px(m[1]), who(b.turn) == 0 ? cy + 150 : cy - 150);
            else point(px(m[1]), stack(m[1], Math.abs(q.at[m[1]]), Math.abs(q.at[m[1]]) + 1));
        } else if (put()) {
            if (game == FOUR) point(px(m[0]), cy - 3.4f * u);
            else if (game == MILL) point(cx - half() - 60, who(b.turn) == 0 ? cy + 200 : cy - 200);
            else point(px(m[0]), py(m[0]));
            point(px(m[0]), py(m[0]));
        } else if (game == CORNERS) for (int c : ((Corners) b).way(m)) point(px(c), py(c));
        else for (int k = 0; k < (game == CHECKERS || game == GIVEAWAY ? m.length : 2); k++) point(px(m[k]), py(m[k]));
    }

    private void point(float x, float y) {
        if (wn == wx.length) return;
        wx[wn] = x;
        wy[wn++] = y;
    }

    // ---------------------------------------------------------------- fingers

    private int finger = -1, held = -1;
    private boolean grabbed;
    private float fx, fy, fx0, fy0;

    /** The cell under a finger, or -1. */
    int cellAt(float x, float y) {
        if (Math.abs(x - cx) > half() || Math.abs(y - cy) > (game == FOUR ? 350 : 330)) return -1;
        if (game == FOUR) {
            int col = Math.round((x - cx) / u) + 3;
            if (col < 0 || col > 6) return -1;
            for (int k = 35 + col; k >= 0; k -= 7) if (man(b, k) == 0) return k;
            return col;
        }
        if (game == LUDO) {
            int best = -1;
            float d = u * 1.1f;
            for (int[] m : legal) {
                friend((Ludo) b, m[0]);
                float e = dist(x, y, at[0], at[1]);
                if (e < d) {
                    d = e;
                    best = m[0];
                }
            }
            return best;
        }
        if (game == NARDY && x > px(Nardy.OFF) - TRAY / 2 - 6) return Nardy.OFF;
        int best = -1;
        float d = game == NARDY || game == FIVE ? 1e9f : u * 0.72f;
        for (int k = 0; k < cells(); k++) {
            float e = game == NARDY ? (upper(k) == y < cy ? Math.abs(x - px(k)) : 1e8f) : dist(x, y, px(k), py(k));
            if (e < d) {
                d = e;
                best = k;
            }
        }
        return best;
    }

    private static boolean starts(int[] m, int[] with, int then) {
        if (m.length <= with.length) return false;
        for (int k = 0; k < with.length; k++) if (m[k] != with[k]) return false;
        return m[with.length] == then;
    }

    private boolean any(int[] with, int then) {
        for (int[] m : legal) if (starts(m, with, then)) return true;
        return false;
    }

    /** A finger comes down. True when it belongs to the board. */
    boolean down(int id, float x, float y) {
        if (Math.abs(x - cx) > half() || finished && !peek || choosing()) return false;
        if (rules) return false;
        if (finger >= 0) return true;
        finger = id;
        fx = fx0 = x;
        fy = fy0 = y;
        held = -1;
        grabbed = false;
        if (!ready() || b.mustRoll()) return true;
        int c = cellAt(x, y);
        held = c;
        if (c < 0 || any(sel, c) && sel.length > 0) return true;
        boolean whole = false;
        for (int[] m : legal) whole |= m.length == 1 && m[0] == c;
        if (any(new int[0], c) && !whole && !(sel.length == 1 && sel[0] == c)) {
            sel = new int[]{c};
            grabbed = true;
            Sfx.play(Sfx.TICK);
        }
        return true;
    }

    void move(int id, float x, float y) {
        if (id != finger) return;
        fx = x;
        fy = y;
    }

    boolean up(int id, float x, float y) {
        if (id != finger) return false;
        finger = -1;
        if (finished) {
            peek = false;
            return true;
        }
        if (!ready()) return true;
        if (b.mustRoll()) {
            toss();
            return true;
        }
        int c = cellAt(x, y);
        boolean far = dist(x, y, fx0, fy0) > 20;
        if (grabbed && (c == held || c < 0)) return true;
        if (c >= 0) tap(c, far);
        else sel = new int[0];
        return true;
    }

    void drop() {
        finger = -1;
    }

    private void tap(int c, boolean dragged) {
        ArrayList<int[]> fit = new ArrayList<>();
        for (int[] m : legal) if (starts(m, sel, c)) fit.add(m);
        if (fit.isEmpty() && sel.length > 0) {
            // straight to the end of a long jump
            for (int[] m : legal) {
                boolean same = m.length > sel.length && m[m.length - 1] == c && game != CHESS && game != MILL;
                for (int k = 0; same && k < sel.length; k++) same = m[k] == sel[k];
                if (same) {
                    play(m);
                    return;
                }
            }
        }
        if (fit.isEmpty()) {
            boolean mine = false;
            for (int k = 0; k < 64 && game < REVERSI; k++) mine |= k == c && mine(k);
            if (mine && !dragged) {
                tell((game == CHECKERS || game == GIVEAWAY) && b.loud(legal.get(0)) ? "YOU MUST JUMP" : game == CHESS && ((Chess) b).check() ? "SAVE THE KING" : "IT CANNOT MOVE");
                unhappy = 1;
                Sfx.play(Sfx.BUZZ, 0.5f, 1);
            } else if (sel.length == 0 && !dragged) Sfx.play(Sfx.TICK, 0.4f, 0.7f);
            sel = new int[0];
            return;
        }
        int[] was = sel;
        sel = Arrays.copyOf(was, was.length + 1);
        sel[was.length] = c;
        for (int[] m : fit) if (m.length == sel.length) {
            play(m);
            return;
        }
        Sfx.play(Sfx.TICK);
    }

    private boolean mine(int c) {
        int m = man(b, c);
        return m != 0 && (game == CORNERS ? m == b.turn + 1 : m > 0 == (b.turn == 0));
    }

    /** A pawn waits to hear what it will become. */
    boolean choosing() {
        return game == CHESS && sel.length == 2;
    }

    // ---------------------------------------------------------------- pictures of the men

    private static Bitmap chess;
    private static boolean tried;
    private static final Rect SRC = new Rect();
    private static final RectF DST = new RectF();
    private static final Paint PIC = new Paint(Paint.FILTER_BITMAP_FLAG);
    private static final HashMap<Long, Bitmap> MEN = new HashMap<>();
    private static float menRes;

    /** Reads the picture of the chessmen. */
    private static void chessmen() {
        if (tried || Art.files == null) return;
        tried = true;
        try {
            InputStream in = Art.files.open("chess/men.webp");
            try {
                chess = BitmapFactory.decodeStream(in);
                if (chess != null) chess.setHasMipMap(true);
            } finally {
                in.close();
            }
        } catch (IOException e) {
            // Letters take the place of the pictures.
        }
    }

    private static void piece(Canvas c, int v, float x, float y, float size) {
        chessmen();
        int k = Math.abs(v) - 1;
        if (chess == null) {
            dot(c, x, y, size * 0.36f, v > 0 ? CREAM : 0xFF3A2A48);
            text(c, "\u0001" + "PNBRQK".charAt(k), x, y, size * 0.5f, v > 0 ? INK : CREAM);
            return;
        }
        int w = chess.getWidth() / 6;
        SRC.set(k * w, v > 0 ? 0 : w, k * w + w, v > 0 ? w : w * 2);
        DST.set(x - size / 2, y - size / 2, x + size / 2, y + size / 2);
        c.drawBitmap(chess, SRC, DST, PIC);
    }

    static final int IVORY = 0xFFF6E7C8, EBONY = 0xFF57405F;

    /** A turned wooden disc; style 0 with rings, 1 a smooth stone, 2 a counter with a star. */
    private static void disc(Canvas c, float x, float y, float r, int col, int style, boolean king) {
        if (menRes != Art.res) {
            MEN.clear();
            menRes = Art.res;
        }
        long key = (long) col << 24 ^ Math.round(r * 4) << 4 ^ style << 1 ^ (king ? 1 : 0);
        Bitmap p = MEN.get(key);
        float half = r * 1.3f;
        if (p == null) {
            if (MEN.size() > 60) MEN.clear();
            float z = Math.max(1, Art.res);
            p = Bitmap.createBitmap(Math.max(1, Math.round(half * 2 * z)), Math.max(1, Math.round(half * 2 * z)), Bitmap.Config.ARGB_8888);
            Canvas m = new Canvas(p);
            m.scale(z, z);
            float o = half, th = style == 1 ? 0 : r * 0.13f;
            glow(m, o + r * 0.1f, o + r * 0.24f, r * 1.12f, 0x88100818);
            circ(m, o, o + th, r, edge(col));
            circ(m, o, o + th, r - 1.6f, shade(col, 0.35f));
            circ(m, o, o - th * 0.3f, r, edge(col));
            gcirc(m, o, o - th * 0.3f, r - 1.8f, light(col, 0.22f), shade(col, 0.12f));
            if (style == 0) {
                for (int k = 0; k < 2; k++) {
                    ring(m, o, o - th * 0.3f + 1, r * (0.76f - k * 0.27f), r * 0.07f, light(col, 0.5f));
                    ring(m, o, o - th * 0.3f, r * (0.76f - k * 0.27f), r * 0.07f, shade(col, 0.3f));
                }
            } else if (style == 2) {
                ring(m, o, o - th * 0.3f, r * 0.72f, r * 0.08f, shade(col, 0.28f));
                star(m, o, o - th * 0.3f + 1.5f, r * 0.46f, 0, light(col, 0.4f));
                star(m, o, o - th * 0.3f, r * 0.46f, 0, shade(col, 0.2f));
            }
            lit(m, o, o - th * 0.3f, r, r);
            if (king) {
                Ui.icon(m, Ui.CROWN, o, o + 1.5f, r * 0.56f, INK);
                Ui.icon(m, Ui.CROWN, o, o - 1, r * 0.5f, GOLD);
            }
            MEN.put(key, p);
        }
        image(c, p, x - half, y - half, x + half, y + half);
    }

    private int tone(int turn) {
        return game == FOUR ? COL[who(turn)] : turn == 0 == (game != REVERSI && game != FIVE) ? IVORY : EBONY;
    }

    /** One man at a place that need not be its cell. */
    private void show(Canvas c, int v, float x, float y, float z) {
        if (z <= 0.02f) return;
        if (game == CHESS) {
            if (z > 0.9f) shadow(c, x, y + u * 0.36f, u * 0.38f);
            boolean turn = opposite() && who(v > 0 ? 0 : 1) != 0;
            if (turn) {
                c.save();
                c.rotate(180, x, y);
            }
            piece(c, v, x, y - 2, u * 0.94f * z);
            if (turn) c.restore();
        } else {
            boolean men = game == CHECKERS || game == GIVEAWAY;
            int t = men ? v > 0 ? 0 : 1 : v - 1;
            disc(c, x, y, z * u * (game == FOUR ? 0.41f : game == FIVE ? 0.43f : game == MILL ? 0.3f : 0.38f), tone(t), game == FIVE || game == REVERSI ? 1 : game == FOUR ? 2 : 0, men && Math.abs(v) == 2);
        }
    }

    // ---------------------------------------------------------------- the board

    /** Everything that does not move. Painted once. */
    void scenery(Canvas c) {
        rect(c, -80, -80, W + 80, 800, 0xFF7A4E32);
        Grain.lay(c, Grain.PLANKS, -80, -80, W + 80, 800, 0, 620, 0xCC2A0E04, 0x66FFDCA0);
        glow(c, cx, cy - 40, W * 0.5f, 0x55FFD89A);
        vignette(c, W, 720);
        float h = half(), t = cy - (game == FOUR ? 3 * u + 22 : game == NARDY || game == MILL || game == FIVE || game == LUDO ? 336 : h), d = game == FOUR ? cy + 3 * u + 50 : cy + (cy - t);
        for (int k = 0; k < 3; k++) box(c, cx - h - 8 + k * 6, t + 6, cx + h + 14 - k * 2, d + 20 - k * 5, 24, 0x33100408);
        int frame = game == FOUR ? 0xFF7A4A2C : game == LUDO ? 0xFF8A5A3A : 0xFF6E3F26;
        box(c, cx - h - 3, t - 3, cx + h + 3, d + 8, 21, edge(frame));
        box(c, cx - h, t, cx + h, d + 5, 19, shade(frame, 0.4f));
        gbox(c, cx - h, t, cx + h, d, 19, light(frame, 0.2f), frame);
        Grain.lay(c, Grain.PLANKS, cx - h, t, cx + h, d, 19, 300, 0x77200A02, 0x44FFD8A0);
        frame(c, cx - h + 4, t + 4, cx + h - 4, d - 4, 16, 2.5f, 0x44FFFFFF);
        if (game <= REVERSI) squares(c);
        else if (game == FIVE || game == MILL) lined(c, t, d);
        else if (game == NARDY) points(c);
        else if (game == LUDO) cross(c);
        else {
            float l = cx - 3.5f * u, y = cy - 3 * u + 14;
            gbox(c, l, y, l + 7 * u, y + 6 * u, 10, 0xFF3A2438, 0xFF2A1828);
        }
    }

    private void squares(Canvas c) {
        float l = cx - 4 * u, t = cy - 4 * u;
        box(c, l - 4, t - 4, l + 8 * u + 4, t + 8 * u + 4, 5, 0xFF2A140C);
        for (int k = 0; k < 64; k++) {
            boolean dark = ((k & 7) + (k >> 3)) % 2 == 1;
            float x = px(k) - u / 2, y = py(k) - u / 2;
            int col = game == REVERSI ? dark ? 0xFF2C8A57 : 0xFF339962 : dark ? 0xFFA66C45 : 0xFFF0D9B2;
            if (game == CORNERS && Corners.home(k, 0)) col = mix(col, 0xFFFFE28A, 0.4f);
            if (game == CORNERS && Corners.home(k, 1)) col = mix(col, 0xFF8A6AC0, 0.4f);
            rect(c, x, y, x + u, y + u, col);
            if (game == REVERSI) frame(c, x, y, x + u, y + u, 2, 2, 0x66104828);
        }
        if (game == REVERSI) {
            Grain.lay(c, Grain.CARPET, l, t, l + 8 * u, t + 8 * u, 0, 260, 0x55002010, 0x33E0FFE0);
            for (int k = 0; k < 4; k++) circ(c, cx + (k % 2 * 4 - 2) * u, cy + (k / 2 * 4 - 2) * u, 5, 0x99104828);
        } else {
            Grain.rub(c, Grain.CLOUDS, l, t, l + 8 * u, t + 8 * u, 0, 2.6f, 0.14f, 0, 0x30502608);
            Grain.rub(c, Grain.CLOUDS, l, t, l + 8 * u, t + 8 * u, 0, 1.7f, 0.08f, 0, 0x26FFE2B0);
            for (int k = 0; k < 8; k++) {
                float y = py(k * 8), x = px(k);
                text(c, String.valueOf(8 - k), l - 13, y, 14, 0xFFF0D9B2);
                text(c, Tr.RAW + "abcdefgh".substring(k, k + 1), x, t + 8 * u + 13, 14, 0xFFF0D9B2);
            }
        }
        gbox(c, l, t, l + 8 * u, t + 10, 0, 0x44100408, 0x00100408);
        frame(c, l - 1, t - 1, l + 8 * u + 1, t + 8 * u + 1, 2, 2.5f, 0x88200C06);
    }

    private void lined(Canvas c, float t, float d) {
        float h = half() - 14;
        gbox(c, cx - h, t + 14, cx + h, d - 14, 10, 0xFFEBC48A, 0xFFD9A868);
        Scene.skin(c, Scene.WOOD, cx - h, t + 14, cx + h, d - 14, 10);
        Grain.lay(c, Grain.PLANKS, cx - h, t + 14, cx + h, d - 14, 10, 900, 0x44401A04, 0x33FFF0D0);
        int ink = 0xFF5A3018;
        if (game == FIVE) {
            for (int k = 0; k < 13; k++) {
                float q = (k - 6) * u, w = k == 0 || k == 12 ? 3 : 1.8f;
                line(c, cx - 6 * u, cy + q, cx + 6 * u, cy + q, w, ink);
                line(c, cx + q, cy - 6 * u, cx + q, cy + 6 * u, w, ink);
            }
            for (int k = 0; k < 5; k++) circ(c, cx + (k == 4 ? 0 : k % 2 * 6 - 3) * u, cy + (k == 4 ? 0 : k / 2 * 6 - 3) * u, 5.5f, ink);
            return;
        }
        for (int pass = 0; pass < 2; pass++) for (int[] l : Mill.LINE) line(c, px(l[0]), py(l[0]) + 2 - pass * 2, px(l[2]), py(l[2]) + 2 - pass * 2, pass == 0 ? 7 : 5, pass == 0 ? 0x88FFF0D0 : ink);
        for (int k = 0; k < 24; k++) {
            circ(c, px(k), py(k), 13, ink);
            gcirc(c, px(k), py(k), 9.5f, 0xFFB07840, 0xFFD8A060);
        }
    }

    private void points(Canvas c) {
        float l = cx - half() + 22, t = cy - 300;
        int cloth = 0xFFE2BE8A;
        for (int e = 0; e < 2; e++) {
            float x = l + e * (6 * u + BAR);
            gbox(c, x, t, x + 6 * u, t + 600, 6, light(cloth, 0.12f), shade(cloth, 0.08f));
            Scene.skin(c, Scene.WOOD, x, t, x + 6 * u, t + 600, 6);
        }
        float x = l + 12 * u + BAR + 8;
        for (int e = 0; e < 2; e++) gbox(c, x, t + e * 306, x + TRAY - 8, t + 294 + e * 306, 8, 0xFF3A1E10, 0xFF4A2A18);
        for (int k = 0; k < 24; k++) {
            boolean up = upper(k);
            float y = up ? t : t + 600, tip = up ? t + 250 : t + 350, q = px(k);
            int col = k % 2 == 0 ? 0xFF8A3F2A : 0xFFFFF0D2;
            float[] p = {q - u * 0.46f, y, q + u * 0.46f, y, q, tip};
            opoly(c, 0x66401808, 3, p, 3);
            gpoly(c, light(col, 0.1f), shade(col, 0.1f), p, 3);
            line(c, q, y, q, tip + (up ? -30 : 30), 2, 0x33401808);
        }
        gbox(c, l, t, l + 12 * u + BAR, t + 12, 0, 0x55100408, 0x00100408);
    }

    private void cross(Canvas c) {
        float l = cx - 7.5f * u, t = cy - 7.5f * u;
        gbox(c, l, t, l + 15 * u, t + 15 * u, 8, 0xFFFFF6E0, 0xFFF1DDB8);
        Ludo q = (Ludo) b;
        for (int k = 0; k < 4; k++) {
            int p = -1;
            for (int i = 0; i < q.n; i++) if (q.corner(i) == k) p = i;
            int col = p < 0 ? 0xFFB8A890 : COL[p];
            // the house
            float hx = k == 0 || k == 1 ? l : l + 9 * u, hy = k == 0 || k == 3 ? t + 9 * u : t;
            gbox(c, hx + 3, hy + 3, hx + 6 * u - 3, hy + 6 * u - 3, 16, light(col, 0.18f), col);
            Grain.rub(c, Grain.DUST, hx + 3, hy + 3, hx + 6 * u - 3, hy + 6 * u - 3, 16, 1, 1, 0, 0x33FFFFFF);
            box(c, hx + 0.75f * u, hy + 0.75f * u + 3, hx + 5.25f * u, hy + 5.25f * u + 3, 22, shade(col, 0.35f));
            box(c, hx + 0.75f * u, hy + 0.75f * u, hx + 5.25f * u, hy + 5.25f * u, 22, 0xFFFFFAEC);
            for (int i = 0; i < 4; i++) {
                spot(k, -1, i);
                circ(c, at[0], at[1], u * 0.72f, shade(col, 0.15f));
                circ(c, at[0], at[1] + 1.5f, u * 0.64f, light(col, 0.45f));
            }
            for (int i = 0; i < 18; i++) {
                int w = i < 13 ? i : Ludo.LANE + i - 13;
                spot(k, w, 0);
                boolean own = i == 0 || i > 12, star = i == 8;
                float z = u / 2 - 1.5f;
                box(c, at[0] - z, at[1] - z, at[0] + z, at[1] + z, 7, shade(own ? col : 0xFFE8D4B0, 0.25f));
                gbox(c, at[0] - z, at[1] - z, at[0] + z, at[1] + z - 3, 7, own ? light(col, 0.3f) : WHITE, own ? col : 0xFFFFF3D8);
                if (star || i == 0) star(c, at[0], at[1] - 1, u * 0.34f, 0, i == 0 ? 0xCCFFFFFF : 0xFFE0B860);
            }
            // the way home ends in the middle
            float[][] e = {{-1.5f, 1.5f, 1.5f, 1.5f}, {-1.5f, -1.5f, -1.5f, 1.5f}, {-1.5f, -1.5f, 1.5f, -1.5f}, {1.5f, -1.5f, 1.5f, 1.5f}};
            float[] f = {cx + e[k][0] * u, cy + e[k][1] * u, cx + e[k][2] * u, cy + e[k][3] * u, cx, cy};
            opoly(c, 0x55401808, 2, f, 3);
            gpoly(c, light(col, 0.25f), col, f, 3);
        }
        star(c, cx, cy, 17, 0, GOLD);
    }

    private static Bitmap front;
    private static float frontOf;

    /** The wooden wall with holes behind which the discs fall. */
    private void wall(Canvas c) {
        float l = cx - 3.5f * u, t = cy - 3 * u + 14, z = Math.max(1, Art.res);
        if (front == null || frontOf != z) {
            frontOf = z;
            front = Bitmap.createBitmap(Math.round(7 * u * z), Math.round(6 * u * z), Bitmap.Config.ARGB_8888);
            Canvas m = new Canvas(front);
            m.scale(z, z);
            gbox(m, 0, 0, 7 * u, 6 * u, 12, 0xFFF6DDB0, 0xFFDDB47C);
            Paint hole = new Paint(Paint.ANTI_ALIAS_FLAG);
            hole.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
            for (int k = 0; k < 42; k++) {
                float x = (k % 7 + 0.5f) * u, y = (k / 7 + 0.5f) * u;
                circ(m, x, y, u * 0.43f, 0xFF8A5A34);
                circ(m, x, y + 2, u * 0.42f, 0xFFFFF0D0);
                m.drawCircle(x, y, u * 0.39f, hole);
            }
        }
        image(c, front, l, t, l + 7 * u, t + 6 * u);
    }

    // ---------------------------------------------------------------- what moves

    private float ease() {
        return game == FOUR ? go * go : go * go * (3 - 2 * go);
    }

    /** Where the man on its way is now. */
    private void mover() {
        float k = ease() * (wn - 1);
        int a = Math.min(wn - 2, (int) k);
        k -= a;
        at[0] = wx[a] + (wx[a + 1] - wx[a]) * k;
        at[1] = wy[a] + (wy[a + 1] - wy[a]) * k;
        if (game == LUDO || game == CORNERS || (game == CHECKERS || game == GIVEAWAY) && wn > 2) at[1] -= sin(k * 3.1416f) * 14;
    }

    void men(Canvas c) {
        if (W != s.W) measure();
        marks(c);
        if (game == NARDY) tables(c);
        else if (game == LUDO) runners(c);
        else flat(c);
        if (hintT > 0 && hint != null) {
            float p = 0.6f + 0.4f * sin(time * 7);
            if (game == LUDO) {
                friend((Ludo) b, hint[0]);
                ring(c, at[0], at[1], u * 0.62f, 6, alpha(0xFF3FE08A, p));
            } else for (int k = 0; k < hint.length; k++) if (game != CHESS || hint[k] < Chess.CROWN) {
                float x = px(hint[k]), y = game == NARDY && hint[k] < 24 ? stack(hint[k], 0, 1) : py(hint[k]);
                ring(c, x, y, u * 0.46f, 7, alpha(k == 0 ? 0xFF3FE08A : GOLD, p));
                if (k > 0 && game != MILL) line(c, px(hint[k - 1]), game == NARDY ? stack(hint[k - 1], 0, 1) : py(hint[k - 1]), x, y, 7, alpha(GOLD, p * 0.7f));
            }
        }
    }

    /** Squares of the last move and the places where the chosen man can go. */
    private void marks(Canvas c) {
        if (game <= CORNERS && last != null) for (int k = 0; k < last.length; k++) if (last[k] < 64) rect(c, px(last[k]) - u / 2, py(last[k]) - u / 2, px(last[k]) + u / 2, py(last[k]) + u / 2, 0x55FFE23A);
        if (game == CHESS && go >= 1 && ((Chess) b).check()) for (int k = 0; k < 64; k++) if (man(b, k) == (b.turn == 0 ? 6 : -6)) glow(c, px(k), py(k), u * 0.8f, 0xDDFF2A2A);
        if (!ready() || still) return;
        float beat = 0.5f + 0.5f * sin(time * 6);
        boolean must = (game == CHECKERS || game == GIVEAWAY) && !legal.isEmpty() && b.loud(legal.get(0));
        if (sel.length == 0 && must) for (int[] m : legal) ring(c, px(m[0]), py(m[0]), u * 0.45f, 5, alpha(0xFFFF5A5A, 0.5f + beat * 0.5f));
        if (sel.length == 0 || game == LUDO) return;
        if (game == NARDY) {
            for (int[] m : legal) if (m[0] == sel[0]) {
                if (m[1] == Nardy.OFF) {
                    glow(c, px(24), who(b.turn) == 0 ? cy + 150 : cy - 150, 90, alpha(0xFF5AFF9A, 0.6f + beat * 0.4f));
                    continue;
                }
                float y = upper(m[1]) ? cy - 300 : cy + 300, tip = upper(m[1]) ? cy - 50 : cy + 50;
                poly(c, alpha(0xFF3FE08A, 0.35f + beat * 0.3f), px(m[1]) - u * 0.46f, y, px(m[1]) + u * 0.46f, y, px(m[1]), tip);
            }
            return;
        }
        if (game != MILL) rect(c, px(sel[0]) - u / 2, py(sel[0]) - u / 2, px(sel[0]) + u / 2, py(sel[0]) + u / 2, 0x8840E890);
        if (unhappy > 0) glow(c, cx, cy, 200, alpha(0xFFFF4040, unhappy * 0.2f));
    }

    /** Dots on the goals, above the men. */
    private void goals(Canvas c) {
        if (!ready() || sel.length == 0) return;
        float beat = 0.5f + 0.5f * sin(time * 6);
        for (int[] m : legal) {
            if (m.length <= sel.length || !starts(m, sel, m[sel.length])) continue;
            int k = m[sel.length];
            if (game == CHESS && k >= Chess.CROWN) continue;
            float x = px(k), y = py(k);
            if (man(b, k) != 0) ring(c, x, y, u * (game == MILL ? 0.36f : 0.44f), 6, alpha(0xFFFF5A5A, 0.6f + beat * 0.4f));
            else {
                circ(c, x, y, u * 0.16f + beat * 2 + 2, 0x55104828);
                circ(c, x, y, u * 0.16f + beat * 2, 0xEE4FE896);
            }
        }
    }

    private void flat(Canvas c) {
        boolean moving = go < 1, put = moving && put();
        int from = moving && !put ? way[0] : -1, drag = -1;
        if (grabbed && finger >= 0 && sel.length == 1 && dist(fx, fy, fx0, fy0) > 14 && ready()) drag = sel[0];
        for (int k = 0; k < cells(); k++) {
            int v = man(moving ? before : b, k);
            if (v == 0 || k == from || k == drag) continue;
            float x = px(k), y = py(k), z = 1;
            if (moving) {
                int now = man(b, k);
                if (game == REVERSI && now != v) {
                    // turns over
                    float q = clamp(go * 1.6f - 0.4f - dist(x, y, wx[1], wy[1]) / 1400, 0, 1);
                    c.save();
                    c.scale(Math.max(0.05f, Math.abs(cos(q * 3.1416f))), 1, x, y);
                    show(c, q < 0.5f ? v : now, x, y, 1 + sin(q * 3.1416f) * 0.12f);
                    c.restore();
                    continue;
                }
                if (now != v) z = 1 - clamp((go - 0.65f) / 0.35f, 0, 1);
            }
            show(c, v, x, y, z);
        }
        if (moving) {
            mover();
            show(c, put ? moverTurn + 1 : man(before, way[0]), at[0], at[1], game == REVERSI || game == FIVE ? Math.min(1, 0.4f + go * 2) : 1.06f);
        }
        if (game == FOUR) wall(c);
        if ((game == REVERSI || game == FIVE || game == FOUR) && last != null && !moving) circ(c, px(last[0]), py(last[0]), 5, 0xFFFF4A5A);
        if (game == MILL && sel.length > 0 && ready()) {
            boolean hand = ((Mill) b).hand[b.turn] > 0;
            if (sel.length == (hand ? 1 : 2)) show(c, b.turn + 1, px(sel[sel.length - 1]), py(sel[sel.length - 1]), 1);
            ring(c, px(sel[0]), py(sel[0]), u * 0.38f, 5, 0xFF4FE896);
        }
        if (game == REVERSI && ready() && !still) for (int[] m : legal) circ(c, px(m[0]), py(m[0]), 7, 0x66FFFFFF);
        goals(c);
        InARow r = game == FOUR || game == FIVE ? (InARow) b : null;
        if (r != null && r.line != null && !moving) {
            int n = r.line.length - 1;
            line(c, px(r.line[0]), py(r.line[0]), px(r.line[n]), py(r.line[n]), 11, alpha(GOLD, 0.6f + 0.4f * sin(time * 6)));
        }
        if (finger >= 0 && ready() && (game == FIVE || game == FOUR || game == REVERSI)) {
            // aim
            int k = cellAt(fx, fy);
            if (k >= 0 && any(new int[0], k)) {
                if (game == FIVE) {
                    line(c, cx - 6 * u, py(k), cx + 6 * u, py(k), 4, 0xAA3FE08A);
                    line(c, px(k), cy - 6 * u, px(k), cy + 6 * u, 4, 0xAA3FE08A);
                }
                ring(c, px(k), py(k), u * 0.42f, 5, 0xFF4FE896);
            }
        }
        if (drag >= 0) {
            int k = cellAt(fx, fy);
            if (k >= 0 && any(sel, k)) ring(c, px(k), py(k), u * 0.5f, 6, 0xFF4FE896);
            // above the finger, so that it can be seen; for the person at the far side that is below
            show(c, man(b, drag), fx, fy - (opposite() && who(b.turn) != 0 ? -34 : 34), 1.25f);
        }
    }

    private void tables(Canvas c) {
        boolean moving = go < 1;
        Nardy q = (Nardy) (moving ? before : b);
        float r = u * 0.44f;
        for (int k = 0; k < 24; k++) {
            int n = Math.abs(q.at[k]), t = q.at[k] > 0 ? 0 : 1, less = moving && k == way[0] ? 1 : 0;
            boolean can = false;
            if (ready() && !still) for (int[] m : legal) can |= m[0] == k;
            for (int z = 0; z < n - less; z++) disc(c, px(k), stack(k, z, n), r, tone(t), 0, false);
            if (can && n > 0) {
                boolean on = sel.length > 0 && sel[0] == k;
                ring(c, px(k), stack(k, n - 1, n), r, on ? 6 : 4, on ? 0xFF4FE896 : alpha(0xFF4FE896, 0.4f + 0.3f * sin(time * 5)));
            }
            if (n > 5) otext(c, String.valueOf(n - less), px(k), stack(k, 0, n), 22, WHITE);
        }
        for (int t = 0; t < 2; t++) {
            boolean low = who(t) == 0;
            for (int z = 0; z < q.off[t]; z++) {
                float x = px(24) + 4, y = low ? cy + 290 - z * 18 : cy - 290 + z * 18, h = low ? -15 : 15;
                box(c, x - 25, Math.min(y, y + h), x + 25, Math.max(y, y + h), 5, edge(tone(t)));
                gbox(c, x - 23, Math.min(y, y + h) + 2, x + 23, Math.max(y, y + h) - 2, 4, light(tone(t), 0.3f), tone(t));
            }
        }
        if (moving) {
            mover();
            disc(c, at[0], at[1], r * 1.08f, tone(moverTurn), 0, false);
        }
    }

    private void runners(Canvas c) {
        boolean moving = go < 1;
        Ludo q = (Ludo) (moving ? before : b);
        for (int k = 0; k < q.n * 4; k++) {
            if (moving && k == way[0]) continue;
            friend(q, k);
            float x = at[0], y = at[1], z = 1;
            if (moving && ((Ludo) b).at[k] != q.at[k]) z = 1 - clamp((go - 0.75f) * 4, 0, 1);
            boolean can = false;
            if (ready() && !still) for (int[] m : legal) can |= m[0] == k;
            if (can) {
                ring(c, x, y, u * 0.5f, 5, WHITE);
                ring(c, x, y, u * 0.5f, 3, alpha(0xFF20A060, 0.6f + 0.4f * sin(time * 7)));
                y -= Math.abs(sin(time * 5)) * 5;
            }
            if (z > 0) runner(c, k / 4, x, y, z);
        }
        if (moving) {
            mover();
            runner(c, moverTurn, at[0], at[1], 1.15f);
        }
    }

    private void runner(Canvas c, int t, float x, float y, float z) {
        disc(c, x, y + 6 * z, u * 0.37f * z, COL[t], 1, false);
        critter(c, t, x, y - 5 * z, u * 0.33f * z, 0, 0, HAPPY);
    }

    // ---------------------------------------------------------------- round the board

    private void die(Canvas c, float x, float y, float r, int v, float turn, boolean used) {
        c.save();
        c.rotate(turn, x, y);
        shadow(c, x, y + r, r * 1.2f);
        box(c, x - r, y - r + 3, x + r, y + r + 7, r * 0.34f, 0xFF7A6A88);
        gbox(c, x - r, y - r, x + r, y + r, r * 0.34f, used ? 0xFFB8ACC4 : WHITE, used ? 0xFF9A8EA8 : 0xFFE8DDF6);
        for (int k = 0; k < 9; k++) {
            boolean on = k == 4 ? v % 2 == 1 : k == 0 || k == 8 ? v > 1 : k == 2 || k == 6 ? v > 3 : (k == 3 || k == 5) && v == 6;
            if (on) circ(c, x + (k % 3 - 1) * r * 0.5f, y + (k / 3 - 1) * r * 0.5f, r * 0.17f, v == 1 ? 0xFFE8405A : INK);
        }
        c.restore();
    }

    private void cup(Canvas c, float x, float y, float w) {
        boolean two = game == NARDY, mine = ready() && b.mustRoll();
        float r = Math.min(32, w * 0.2f), hop = rolling ? Math.abs(sin(roll * 12)) * (0.8f - roll) * 90 : mine ? Math.abs(sin(time * 4)) * 8 : 0, spin = rolling ? (0.75f - roll) * 900 : 0;
        if (mine) glow(c, x, y, w * 0.62f, alpha(GOLD, 0.5f + 0.3f * sin(time * 5)));
        int a = rolling ? 1 + (int) (roll * 23) % 6 : dieA, d = rolling ? 1 + (int) (roll * 19 + 2) % 6 : dieB;
        boolean idle = b.mustRoll() && !rolling;
        if (two) {
            int[] left = ((Nardy) b).dice;
            int na = 0;
            for (int v : left) if (v == dieA) na++;
            boolean nb = false;
            for (int v : left) nb |= v == dieB;
            die(c, x - r * 1.15f, y - hop, r, a, spin - 6, idle || !rolling && na == 0);
            die(c, x + r * 1.15f, y - hop * 0.8f, r, d, 8 - spin, idle || !rolling && (!nb || dieA == dieB && na < 2));
            if (!rolling && dieA == dieB && left.length > 0) otext(c, "x" + left.length, x, y + r + 24, 24, GOLD);
        } else die(c, x, y - hop, r * 1.25f, a, spin - 4, idle && !mine);
        if (mine) {
            otext(c, "THROW!", x, y - r - 30, fit("THROW!", 28, w), WHITE);
            if (ui.tap(x, y, w, 120, -1)) toss();
        }
    }

    private String tally(int t) {
        switch (game) {
            case CHECKERS:
            case GIVEAWAY: {
                int n = 0;
                for (int v : ((Checkers) b).at) if (t == 0 ? v > 0 : v < 0) n++;
                return Tr.f("Men: #", n);
            }
            case CORNERS: return Tr.f("# of #", ((Corners) b).arrived(t), 9);
            case REVERSI: return String.valueOf(((Reversi) b).count(t));
            case MILL: return ((Mill) b).hand[t] > 0 ? Tr.f("To place: #", ((Mill) b).hand[t]) : Tr.f("Men: #", ((Mill) b).count(t));
            case NARDY: return Tr.f("Off: # of #", ((Nardy) b).off[t], 15);
            case LUDO: {
                int n = 0;
                for (int k = 0; k < 4; k++) if (((Ludo) b).at[t * 4 + k] == Ludo.HOME) n++;
                return Tr.f("Home: # of #", n, 4);
            }
            default: return "";
        }
    }

    /** Men that this side has taken, as small pictures. */
    private void prey(Canvas c, int t, float x, float y, float w) {
        int[] left = new int[7], full = {0, 8, 2, 2, 2, 1, 0};
        for (int v : ((Chess) b).at) if (t == 0 ? v < 0 : v > 0) left[Math.abs(v)]++;
        int n = 0;
        for (int k = 1; k < 6; k++) n += Math.max(0, full[k] - left[k]);
        float gap = Math.min(20, (w - 24) / 8f);
        int z = 0;
        for (int k = 5; k > 0; k--) for (int q = 0; q < full[k] - left[k]; q++, z++) piece(c, t == 0 ? -k : k, x + (z % 8 - (Math.min(n, 8) - 1) / 2f) * gap, y + z / 8 * 24, 27);
    }

    private void seat(Canvas c, int t, float x, float y, float w) {
        int p = who(t);
        boolean on = b.turn == t && b.winner == Board.RUNNING, back = opposite() && p != 0;
        c.save();
        if (back) c.rotate(180, x, y);
        float l = x - w / 2, r = x + w / 2, h = 82;
        if (on) glow(c, x, y, w * 0.75f, alpha(LIGHT[p], 0.75f));
        box(c, l - 3, y - h - 3, r + 3, y + h + 6, 23, INK);
        gbox(c, l, y - h, r, y + h, 20, on ? light(COL[p], 0.1f) : 0xFF6A4F8C, on ? shade(COL[p], 0.2f) : 0xFF46336A);
        frame(c, l + 3, y - h + 3, r - 3, y + h - 3, 17, 2.5f, on ? WHITE : 0x33FFFFFF);
        boolean lost = b.winner >= 0 && who(b.winner) != p, won = b.winner >= 0 && !lost;
        critter(c, p, x, y - 34 - (won || on ? Math.abs(sin(time * 4)) * 6 : 0), 37, 0, 0, lost ? DIZZY : won || on ? HAPPY : CALM);
        text(c, "\u0001" + Art.NAME[p], x, y + 22, fit("\u0001" + Art.NAME[p], 24, w - 14), WHITE);
        if (game == CHESS) prey(c, t, x, y + 47, w);
        else {
            boolean chip = game != LUDO;
            String q = tally(t);
            float size = fit(q, 21, w - (chip ? 52 : 16));
            if (chip) disc(c, x - width(q, size) / 2 - (q.length() == 0 ? 0 : 9), y + 54, 13, tone(t), game == FOUR ? 2 : 0, false);
            text(c, q, x + (chip ? 14 : 0), y + 54, size, 0xFFFFE9A8);
        }
        c.restore();
    }

    void draw(Canvas c) {
        if (W != s.W) measure();
        men(c);
        float side = (W - 2 * half()) / 2, lx = side / 2, rx = W - side / 2, w = Math.min(230, side - 22);
        if (game == LUDO) {
            Ludo q = (Ludo) b;
            for (int i = 0; i < q.n; i++) seat(c, i, q.corner(i) < 2 ? lx : rx, q.corner(i) == 1 || q.corner(i) == 2 ? 104 : 612, w);
        } else for (int t = 0; t < 2; t++) seat(c, t, lx, who(t) == 0 ? 612 : 104, w);
        boolean busy = b.winner == Board.RUNNING;
        if (dice()) cup(c, lx, 372, w);
        else if (busy) {
            String st = brain != null ? hinting ? "LOOKING..." : "THINKING..." : ready() ? friends ? Art.NAME[who(b.turn)] : "YOUR TURN" : "";
            if (friends && brain == null) st = Tr.f("GO: #", Tr.RAW + st);
            if (st.length() > 0 && !(friends && !ready())) {
                float size = fit(st, 26, w - 8);
                otext(c, st, lx, 358, size, brain != null ? 0xFFFFE9A8 : WHITE);
                if (brain != null) for (int k = 0; k < 3; k++) circ(c, lx + (k - 1) * 20, 392 - Math.max(0, sin(time * 7 - k)) * 9, 6, GOLD);
            }
        }
        float br = Math.min(38, w * 0.27f), y0 = game == LUDO ? 258 : 76, dy = game == LUDO ? 96 : 112;
        if (ui.round(c, Ui.BACK, rx, y0, br, Ui.GREY)) {
            s.back();
            return;
        }
        if (ui.round(c, Ui.INFO, rx, y0 + dy, br, Ui.BLUE)) {
            rules = !rules;
            return;
        }
        if (ui.round(c, Ui.SPARK, rx, y0 + dy * 2, br, ready() && !b.mustRoll() ? Ui.AMBER : Ui.GREY)) help();
        if (!dice() && ui.round(c, Ui.UNDO, rx, y0 + dy * 3, br, canUndo() ? Ui.MINT : Ui.GREY)) undo();
        if (game != LUDO) {
            String[] cap = {"MENU", "RULES", "HINT", "UNDO"};
            for (int k = 0; k < (dice() ? 3 : 4); k++) text(c, cap[k], rx, y0 + dy * k + br + 19, fit(cap[k], 16, w), 0xFFFFE9C8);
        }
        if (say > 0 && !(b.winner != Board.RUNNING && over > 0.4f)) {
            float z = Math.min(1, (1.6f - say) * 7), size = fit(word, 54, half() * 1.6f);
            c.save();
            if (opposite() && who(b.turn) != 0) c.rotate(180, cx, cy);
            otext(c, word, cx, cy, size * z, GOLD);
            c.restore();
        }
        if (choosing()) choose(c);
        if (rules) page(c);
        else if (finished && over > 1.1f && !peek) result(c);
    }

    private void choose(Canvas c) {
        rect(c, -80, -80, W + 80, 800, 0x77100820);
        Ui.panel(c, cx - 250, cy - 100, cx + 250, cy + 90);
        text(c, "THE PAWN BECOMES", cx, cy - 68, fit("THE PAWN BECOMES", 26, 460), CREAM);
        for (int k = 0; k < 4; k++) {
            float x = cx + (k - 1.5f) * 116;
            box(c, x - 52, cy - 42, x + 52, cy + 66, 18, 0xFFD9A868);
            piece(c, (5 - k) * (b.turn == 0 ? 1 : -1), x, cy + 12, 96);
            if (ui.tap(x, cy + 12, 110, 112, Sfx.POWER)) {
                int[] m = {sel[0], sel[1], Chess.CROWN + 5 - k};
                play(m);
                return;
            }
        }
        if (ui.clicked) {
            ui.clicked = false;
            sel = new int[0];
        }
    }

    private void page(Canvas c) {
        rect(c, -80, -80, W + 80, 800, 0x99100820);
        float w = Math.min(820, W - 60);
        Ui.panel(c, cx - w / 2, 70, cx + w / 2, 650);
        text(c, NAME[game], cx, 120, fit(NAME[game], 42, w - 60), GOLD);
        float size = Tr.t(RULES[game]).length() < 300 ? 33 : 27;
        para(c, RULES[game], cx, 180, size, w - 80, WHITE);
        if (ui.button(c, "GOT IT", cx, 596, 260, 72, Ui.MINT) || ui.clicked) {
            ui.clicked = false;
            rules = false;
        }
    }

    private void result(Canvas c) {
        float in = clamp((over - 1.1f) * 4, 0, 1), y = 350 + (1 - in) * (1 - in) * 300;
        rect(c, -80, -80, W + 80, 800, alpha(0xFF100820, 0.5f * in));
        Ui.panel(c, cx - 300, y - 170, cx + 300, y + 190);
        boolean draw = b.winner == Board.DRAW;
        int p = draw ? 0 : who(b.winner);
        String t = draw ? "A DRAW" : !friends && game != LUDO ? p == 0 ? "YOU WON!" : "THE ROBOT WON" : Tr.f("# WINS!", Tr.RAW + Art.NAME[p]);
        if (draw) {
            critter(c, who(0), cx - 60, y - 96, 46, 0, 0, HAPPY);
            critter(c, who(1), cx + 60, y - 96, 46, 0, 0, HAPPY);
        } else {
            rays(c, cx, y - 96, 150, time * 20, 0x33FFE28A);
            critter(c, p, cx, y - 96 - Math.abs(sin(time * 5)) * 8, 54, 0, 0, HAPPY);
        }
        title(c, t, cx, y - 2, Math.min(48, 48 * 540 / Math.max(540, titleWidth(t, 48))), draw ? WHITE : GOLD);
        text(c, Tr.f("+# coins", coins), cx, y + 48, 26, 0xFFFFE28A);
        if (ui.button(c, "AGAIN", Ui.AGAIN, cx - 142, y + 118, 262, 78, Ui.MINT)) s.match(new Match(s, game, level, friends, friends || game == LUDO ? side : 1 - side, people, all));
        else if (ui.button(c, "OTHER GAMES", Ui.GRID, cx + 142, y + 118, 262, 78, Ui.BLUE)) s.go(Shell.HALL);
        else if (ui.clicked) {
            // a look at the last position
            ui.clicked = false;
            peek = true;
        }
    }

    // ---------------------------------------------------------------- pictures for the shelf

    /** A position from the middle of a game, painted in the middle of a canvas of 1440 x 720. */
    static void poster(Shell s, Canvas c, int game) {
        Match m = new Match(s, game, 1, false, 0, 1, 4);
        m.still = true;
        Random r = new Random(game + 4);
        int[] go = {9, 12, 9, 14, 20, 17, 15, 17, 34, 60};
        for (int k = 0; k < go[game] && m.b.winner == Board.RUNNING; k++) {
            if (m.b.mustRoll()) m.b.roll(1 + r.nextInt(6), 1 + r.nextInt(6));
            else m.b.play(Robot.think(m.b, Robot.MEDIUM, r, 60, 300));
        }
        m.scenery(c);
        m.men(c);
    }
}
