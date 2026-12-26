package com.elbowroom.game;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;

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

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/** The board games: rules, robots, fingers, saving. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 26)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class BoardTest {
    private final Canvas c = new Canvas(Bitmap.createBitmap(72, 36, Bitmap.Config.ARGB_8888));

    @Before
    public void open() {
        Art.init(RuntimeEnvironment.getApplication().getAssets());
        Match.quick = true;
        Tr.ru = false;
        c.scale(0.05f, 0.05f);
    }

    // ---------------------------------------------------------------- rules

    private static long count(Board b, int deep) {
        List<int[]> l = b.moves();
        if (deep == 1) return l.size();
        long n = 0;
        for (int[] m : l) {
            Board d = b.copy();
            d.play(m);
            d.winner = Board.RUNNING;
            n += count(d, deep - 1);
        }
        return n;
    }

    /** Known numbers of positions, with castling, en passant, promotions and pins. */
    @Test
    public void chessKnowsAllMoves() {
        assertEquals(8902, count(new Chess(), 3));
        assertEquals(97862, count(Chess.of("r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1"), 3));
        assertEquals(43238, count(Chess.of("8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1"), 4));
        assertEquals(9467, count(Chess.of("r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 w kq - 0 1"), 3));
        assertEquals(62379, count(Chess.of("rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ - 1 8"), 3));
    }

    @Test
    public void chessEnds() {
        Chess mate = Chess.of("R5k1/5ppp/8/8/8/8/8/4K3 b - - 0 1");
        mate.settle();
        assertEquals(0, mate.winner);
        Chess stale = Chess.of("k7/2Q5/8/8/8/8/8/4K3 b - - 0 1");
        stale.settle();
        assertEquals(Board.DRAW, stale.winner);
        Chess bare = Chess.of("k7/8/8/8/8/8/4p3/4K1N1 w - - 0 1");
        bare.play(new int[]{60, 52});
        assertEquals(Board.DRAW, bare.winner);
        // mate in one is found on every level but the easy one
        for (int level = 1; level < 3; level++) assertArrayEquals(new int[]{56, 0}, Robot.think(Chess.of("6k1/5ppp/8/8/8/8/8/R3K3 w - - 0 1"), level, new Random(1)));
    }

    private static Checkers men(int turn, int... cells) {
        Checkers b = new Checkers(false);
        Arrays.fill(b.at, 0);
        for (int k = 0; k < cells.length; k += 2) b.at[cells[k]] = cells[k + 1];
        b.turn = turn;
        return b;
    }

    @Test
    public void checkersFollowTheRussianRules() {
        assertEquals(7, new Checkers(false).moves().size());
        // a man takes backwards and has to
        Checkers b = men(0, 28, 1, 37, -1, 60, 1);
        assertEquals(1, b.moves().size());
        assertArrayEquals(new int[]{28, 46}, b.moves().get(0));
        // it becomes a king on the way and goes on as one
        b = men(0, 17, 1, 10, -1, 21, -1);
        assertEquals(3, b.moves().get(0)[1]);
        assertTrue(b.moves().get(0).length > 2);
        b.play(b.moves().get(0));
        assertEquals("both are gone", 0, b.winner == Board.RUNNING ? b.moves().size() : 1);
        // a king flies, lands where it likes, but where it can go on taking it must
        b = men(0, 56, 2, 42, -1);
        assertEquals(5, b.moves().size());
        // whoever cannot move has lost, or won in giveaway
        Checkers g = new Checkers(true);
        Arrays.fill(g.at, 0);
        g.at[1] = -1;
        g.settle();
        assertEquals(0, g.winner);
    }

    @Test
    public void theOtherRules() {
        InARow four = new InARow(true);
        for (int m : new int[]{35, 28, 36, 29, 37, 30, 38}) four.play(new int[]{m});
        assertEquals(0, four.winner);
        assertEquals(4, four.line.length);
        assertEquals(4, new Reversi().moves().size());
        Mill mill = new Mill();
        for (int m : new int[]{0, 5, 1, 13}) mill.play(new int[]{m});
        int takes = 0;
        for (int[] m : mill.moves()) if (m.length == 2 && m[0] == 2) takes++;
        assertEquals("a mill takes one of two", 2, takes);
        Corners corners = new Corners();
        for (int k = 0; k < 9; k++) assertTrue(corners.moves().size() > 0);
        Nardy n = new Nardy();
        n.roll(5, 2);
        n.play(new int[]{0, 5});
        for (int[] m : n.moves()) assertFalse("only one man leaves the head", m[0] == 0);
        Ludo l = new Ludo(2);
        l.roll(3, 0);
        assertEquals("no six, nobody comes out", 1, l.turn);
        l.roll(6, 0);
        l.play(new int[]{4});
        assertEquals("a six throws again", 1, l.turn);
        assertTrue(l.mustRoll());
    }

    // ---------------------------------------------------------------- whole games

    private static void frames(Shell s, int n) {
        for (int k = 0; k < n; k++) s.frame(1 / 30f);
    }

    private static void tap(Shell s, float x, float y) {
        s.down(0, x, y);
        s.up(0, x, y);
    }

    /** People play by touch and robots by themselves until the game is over. */
    static void playOut(Shell s, Match m, Canvas c) {
        s.match(m);
        Random r = new Random(m.game + 11);
        for (int k = 0; k < 60000 && !m.finished; k++) {
            s.frame(1 / 20f);
            if (k % 23 == 0) s.draw(c);
            if (!m.ready()) continue;
            if (m.b.mustRoll()) {
                tap(s, s.W / 2, 360);
                assertFalse("a tap throws the dice", m.ready());
                continue;
            }
            int[] v = Robot.think(m.b, Robot.MEDIUM, r, 1000, 200);
            int before = m.moves();
            if (m.game == Match.LUDO) {
                float[] p = m.where(v[0]);
                tap(s, p[0], p[1]);
            } else for (int q = 0; q < v.length && m.moves() == before; q++) {
                if (m.game == Match.CHESS && v[q] >= Chess.CROWN) {
                    assertTrue(m.choosing());
                    tap(s, s.W / 2 + (5 - v[q] + Chess.CROWN - 1.5f) * 116, 372);
                    s.draw(c);
                } else tap(s, m.px(v[q]), m.py(v[q]));
            }
            assertTrue(Match.NAME[m.game] + " refuses " + Arrays.toString(v), m.moves() > before || m.finished);
        }
        assertTrue(Match.NAME[m.game] + " never ends", m.finished);
        frames(s, 60);
        s.draw(c);
    }

    private void whole(int game, int from) {
        for (int k = from; k < from + 2; k++) {
            FakeHost phone = FakeHost.with(2, 1);
            Shell s = new Shell(phone, game * 7 + k);
            s.W = k == 0 ? 1440 : k == 1 ? 960 : k == 2 ? 1700 : 1280;
            int coins = s.progress.coins;
            playOut(s, new Match(s, game, k % 3, k == 1, k % 2, 1 + k, 4), c);
            assertTrue("pays", s.progress.coins > coins);
            assertEquals("a finished game is not kept", "", phone.text("board" + game, ""));
        }
    }

    @Test public void chess() { whole(Match.CHESS, 0); }
    @Test public void chess2() { whole(Match.CHESS, 2); }
    @Test public void checkers() { whole(Match.CHECKERS, 0); whole(Match.CHECKERS, 2); }
    @Test public void giveaway() { whole(Match.GIVEAWAY, 0); whole(Match.GIVEAWAY, 2); }
    @Test public void corners() { whole(Match.CORNERS, 0); }
    @Test public void reversi() { whole(Match.REVERSI, 0); whole(Match.REVERSI, 2); }
    @Test public void rows() { whole(Match.FOUR, 0); whole(Match.FIVE, 0); }
    @Test public void mill() { whole(Match.MILL, 0); whole(Match.MILL, 2); }
    @Test public void nardy() { whole(Match.NARDY, 0); }
    @Test public void ludo() { whole(Match.LUDO, 0); }

    // ---------------------------------------------------------------- saving, undo, hints

    @Test
    public void aGameThatWasLeftGoesOn() {
        for (int game = 0; game < Match.GAMES; game++) {
            FakeHost phone = FakeHost.with(1, 1);
            Shell s = new Shell(phone, 3);
            Match m = new Match(s, game, 1, false, 0, 1, 3);
            s.match(m);
            Random r = new Random(5);
            for (int k = 0; k < 9000 && m.moves() < 9; k++) {
                s.frame(1 / 20f);
                if (m.ready() && m.b.mustRoll()) m.toss();
                else if (m.ready()) m.play(Robot.think(m.b, 0, r, 1000, 100));
            }
            frames(s, 40);
            Shell later = new Shell(phone, 8);
            Match n = Match.load(later, game);
            assertNotNull(Match.NAME[game], n);
            assertEquals(m.b.turn, n.b.turn);
            assertEquals(m.b.mustRoll(), n.b.mustRoll());
            assertEquals(m.b.value(), n.b.value());
            assertEquals(m.b.key(), n.b.key());
            // damaged notes are no reason to fall over
            for (String bad : new String[]{"1", "1;0;0;1;2;m99-3", "x;y", "1;0;0;1;2;mq", "1;0;0;1;2;r"}) {
                phone.texts.put("board" + game, bad);
                Match.load(later, game);
            }
        }
    }

    @Test
    public void undoAndHint() {
        Shell s = new Shell(FakeHost.with(1, 1), 3);
        Match m = new Match(s, Match.CHESS, 1, false, 0, 1, 2);
        s.match(m);
        frames(s, 40);
        String start = m.b.key();
        assertFalse(m.canUndo());
        tap(s, m.px(52), m.py(52));
        tap(s, m.px(36), m.py(36));
        frames(s, 90);
        assertTrue("the robot has answered", m.ready());
        assertEquals(2, m.moves());
        m.undo();
        assertEquals(start, m.b.key());
        assertEquals(0, m.moves());
        // the same by dragging
        s.down(0, m.px(52), m.py(52));
        s.move(0, m.px(44), m.py(44));
        s.draw(c);
        s.up(0, m.px(36), m.py(36));
        assertEquals(1, m.moves());
        frames(s, 90);
        m.help();
        frames(s, 3);
        s.draw(c);
        assertTrue("a hint does not move", m.ready());
        assertEquals(2, m.moves());
        // the robot begins when the player sits on the other side
        m = new Match(s, Match.CHESS, 1, false, 1, 1, 2);
        s.match(m);
        frames(s, 90);
        assertEquals(1, m.moves());
        assertFalse("nothing to take back yet", m.canUndo());
        assertTrue(s.back());
        assertEquals(Shell.HALL, s.screen);
    }

    /** A better robot has to be better. */
    @Test
    public void levelsDiffer() {
        for (int game : new int[]{Match.CHECKERS, Match.REVERSI, Match.FOUR, Match.MILL, Match.CORNERS}) {
            int score = 0;
            Random r = new Random(game);
            for (int k = 0; k < 6; k++) {
                Board b = Match.make(game, 2);
                for (int q = 0; q < 400 && b.winner == Board.RUNNING; q++) {
                    boolean good = (b.turn + k) % 2 == 0;
                    b.play(Robot.think(b, good ? 2 : 0, r, 100000, good ? 6000 : 3000));
                    b.settle();
                }
                if (b.winner >= 0) score += (b.winner + k) % 2 == 0 ? 1 : -1;
            }
            assertTrue(Match.NAME[game] + " " + score, score >= 2);
        }
    }
}
