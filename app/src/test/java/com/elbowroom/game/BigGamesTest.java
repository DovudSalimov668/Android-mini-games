package com.elbowroom.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.Random;

/** The full-size games: robots, wild thumbs, empty chairs, split screens and records. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 26)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class BigGamesTest {
    private static final Random R = new Random(9);

    static BigGame start(int id, int level, int seats, int people, boolean table, long seed) {
        return start(id, level, (int) (seed % Games.STAGE[id - Games.COUNT].length), seats, people, table, seed);
    }

    static BigGame start(int id, int level, int stage, int seats, int people, boolean table, long seed) {
        BigGame g = (BigGame) Games.make(id);
        g.level = level;
        g.stage = stage;
        g.table = table;
        boolean[] human = new boolean[4];
        for (int i = 0; i < people; i++) human[i] = true;
        g.setup(seats, human, 1440, 720, 0.6f, seed, true, table);
        return g;
    }

    /** Random sticks and buttons for all people. */
    static void wild(BigGame g, long seed) {
        for (int i = 0; i < 4; i++) if (i < g.n && g.human[i]) {
            g.stick(i, R.nextFloat() * 2 - 1, R.nextFloat() * 2 - 1);
            g.button(i, 0, R.nextInt(3) > 0);
            g.button(i, 1, R.nextInt(3) == 0);
            g.swipe(i, R.nextInt(200) - 100);
        }
    }

    private static int[] levels(int id) {
        int[] all = new int[Games.LEVEL[id - Games.COUNT].length];
        for (int k = 0; k < all.length; k++) all[k] = k;
        return all;
    }

    @Test
    public void robotsPlayEveryLevelAndMode0() {
        robotsPlay(0);
    }

    @Test
    public void robotsPlayEveryLevelAndMode1() {
        robotsPlay(1);
    }

    @Test
    public void robotsPlayEveryLevelAndMode2() {
        robotsPlay(2);
    }

    @Test
    public void robotsPlayEveryLevelAndMode3() {
        robotsPlay(3);
    }

    /** Every combination of the two choices, with two, three or four robots; a quarter of them all. */
    private static void robotsPlay(int part) {
        int turn = 0;
        for (int id = Games.COUNT; id < Games.ALL; id++) for (int lv : levels(id)) for (int st = 0; st < Games.STAGE[id - Games.COUNT].length; st++) {
            if (++turn % 4 != part) continue;
            int n = 2 + turn / 4 % 3;
            BigGame g = start(id, lv, st, n, 0, true, id * 10 + lv + n);
            // Playing together against the dark can last for ever, all others come to an end.
            float cap = g.coop ? 90 : 640;
            while (!g.done && g.t < cap) g.step(1 / 60f);
            String where = Games.NAME[id] + " level " + lv + " mode " + st + " with " + n;
            if (!g.coop) assertTrue(where + " never ended", g.done);
            for (int i = 0; i < n; i++) assertFalse(where, Float.isNaN(g.score[i]));
            assertTrue(where, g.result() >= 0);
            for (int d : g.deeds) assertTrue(where, d >= 0);
            g.summary();
        }
    }

    @Test
    public void wildThumbsNeverBreakABigGame() {
        wildThumbs(0);
    }

    @Test
    public void wildThumbsNeverBreakABigGameEither() {
        wildThumbs(1);
    }

    private static void wildThumbs(int part) {
        Canvas c = new Canvas(Bitmap.createBitmap(144, 72, Bitmap.Config.ARGB_8888));
        c.scale(0.1f, 0.1f);
        for (int id = Games.COUNT + part; id < Games.ALL; id += 2) for (int people = 1; people <= 4; people++) {
            BigGame g = start(id, people % levels(id).length, Math.max(2, people), people, people != 3, id + people);
            for (int k = 0; k < 60 * 100 && !g.done; k++) {
                if (k % 9 == 0) wild(g, k);
                g.step(1 / 60f);
                if (k % 120 == 0) {
                    g.render(c);
                    g.overlay(c, k < 300);
                }
            }
        }
    }

    /** If everybody leaves the table, nothing waits for them for ever. */
    @Test
    public void emptyChairsEndTheGame() {
        for (int id = Games.COUNT; id < Games.ALL; id++) {
            BigGame g = start(id, 0, 0, 2, 2, true, id);
            for (int k = 0; k < 60 * 1000 && !g.done; k++) g.step(1 / 60f);
            assertTrue(Games.NAME[id] + " waits forever", g.done);
        }
    }

    @Test
    public void viewsShareTheGlass() {
        for (int people = 1; people <= 4; people++) for (int t = 0; t < 2; t++) {
            BigGame g = start(Games.COUNT + 1, 0, Math.max(2, people), people, t == 0, 3);
            assertEquals(people, g.views);
            for (int k = 0; k < 400; k++) {
                float x = R.nextFloat() * 1439, y = R.nextFloat() * 719;
                int owners = 0;
                for (int v = 0; v < g.views; v++) if (x >= g.vl[v] && x < g.vl[v] + g.vw[v] && y >= g.vt[v] && y < g.vt[v] + g.vh[v]) owners++;
                assertTrue(owners <= 1);
                if (people != 3) assertEquals(1, owners);
                int v = g.viewAt(x, y);
                if (v >= 0) assertTrue(g.localX(v, x) >= 0 && g.localX(v, x) <= g.vw[v] && g.localY(v, y) >= 0 && g.localY(v, y) <= g.vh[v]);
            }
        }
    }

    /** Point on the glass of a spot given in the owner's own picture. */
    private static float[] glass(BigGame g, int v, float lx, float ly) {
        return g.turned[v] ? new float[]{g.vl[v] + g.vw[v] - lx, g.vt[v] + g.vh[v] - ly} : new float[]{g.vl[v] + lx, g.vt[v] + ly};
    }

    /** Everybody pushes their stick to their own right and holds one button, all at once. */
    @Test
    public void everyThumbReachesItsOwnPlayer() {
        for (int id = Games.COUNT; id < Games.ALL; id++) for (int people = 1; people <= 4; people++) for (int side = 0; side < 2; side++) {
            FakeHost phone = FakeHost.with(people, people == 1 ? 1 : 0);
            phone.numbers.put("oneSide", side);
            Shell s = new Shell(phone, 4);
            s.startBig(id);
            for (int k = 0; k < 60 * 5; k++) s.frame(1 / 60f);
            assertEquals(Shell.PLAY, s.screen);
            BigGame g = (BigGame) s.game;
            String where = Games.NAME[id] + " with " + people;
            for (int v = 0; v < people; v++) {
                float[] p = glass(g, v, g.stickX(v), g.stickY(v)), q = glass(g, v, g.stickX(v) + 60 * g.grip(v), g.stickY(v)), r = glass(g, v, g.buttonX(v, v % 2), g.buttonY(v, v % 2));
                s.down(v * 2, p[0], p[1]);
                s.move(v * 2, q[0], q[1]);
                s.down(v * 2 + 1, r[0], r[1]);
            }
            for (int v = 0; v < people; v++) {
                // In a shared picture "right" is a direction of the picture, in a split one of the player.
                float want = !g.split && g.turned[v] ? -1 : 1;
                assertEquals(where + ", stick " + v, want, Math.signum(g.sx[v]), 0);
                assertTrue(where, Math.abs(g.sx[v]) > 0.8f);
                assertEquals(where + ", button A " + v, v % 2 == 0, g.a[v]);
                assertEquals(where + ", button B " + v, v % 2 == 1, g.b[v]);
            }
            for (int v = 0; v < people; v++) {
                s.up(v * 2, 0, 0);
                s.up(v * 2 + 1, 0, 0);
            }
            for (int v = 0; v < people; v++) {
                assertEquals(where, 0, g.sx[v], 0);
                assertFalse(where, g.a[v] || g.b[v]);
            }
        }
    }

    @Test
    public void splitScreensShowDifferentPictures() {
        Bitmap b = Bitmap.createBitmap(360, 180, Bitmap.Config.ARGB_8888);
        for (int id = Games.COUNT; id < Games.ALL; id++) {
            BigGame g = start(id, 0, 4, 4, false, 6);
            if (!g.split) continue;
            for (int k = 0; k < 120; k++) g.step(1 / 60f);
            Canvas c = new Canvas(b);
            c.scale(0.25f, 0.25f);
            g.render(c);
            int[] hash = new int[4];
            for (int v = 0; v < 4; v++) for (int k = 0; k < 500; k++) hash[v] = hash[v] * 31 + b.getPixel((int) (g.vl[v] / 4) + 5 + k * 7 % 160, (int) (g.vt[v] / 4) + 5 + k * 13 % 80);
            for (int v = 1; v < 4; v++) assertNotEquals(Games.NAME[id], hash[0], hash[v]);
        }
    }

    @Test
    public void recordsAreKeptForEveryLevel() {
        FakeHost phone = FakeHost.with(1, 1);
        Shell s = new Shell(phone, 4);
        s.level[4] = 2;
        s.startBig(Games.COUNT + 4);
        for (int k = 0; k < 60 * 500 && s.screen != Shell.RESULT; k++) s.frame(1 / 60f);
        assertEquals(Shell.RESULT, s.screen);
        int v = ((BigGame) s.game).result();
        assertEquals(v, s.record[4][2][0]);
        assertEquals(0, s.record[4][0][0]);
        assertEquals(v, new Shell(phone, 5).record[4][2][0]);
        s.back();
        assertEquals(Shell.ARENA, s.screen);
        s.back();
        assertEquals(Shell.MENU, s.screen);
    }
}
