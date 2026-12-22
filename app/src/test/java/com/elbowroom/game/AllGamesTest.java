package com.elbowroom.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.Random;

/** Robots play every game to the end, on several screen shapes and with every number of players. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 26)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class AllGamesTest {
    private static final float[] WIDTHS = {960, 1280, 1440, 1600};

    static MiniGame robots(int id, int n, float w, float skill, long seed) {
        MiniGame g = Games.make(id);
        g.setup(n, null, w, 720, skill, seed, true, false);
        return g;
    }

    @Test
    public void thereAreFiftyDifferentGames() {
        assertEquals(50, Games.COUNT);
        assertEquals(50, Games.NAME.length);
        assertEquals(50, Games.RULE.length);
        assertEquals(50, Games.KIND.length);
        java.util.Set<Class<?>> seen = new java.util.HashSet<>();
        for (int id = 0; id < 50; id++) {
            MiniGame g = Games.make(id);
            assertTrue(seen.add(g.getClass()));
            assertEquals(Games.NAME[id], Games.KIND[id] == MiniGame.PAD, g instanceof PadGame);
        }
    }

    @Test
    public void everyGameEndsWithARanking() {
        for (int id = 0; id < Games.COUNT; id++) {
            for (int n = 2; n <= 4; n++) for (int k = 0; k < 3; k++) {
                MiniGame g = robots(id, n, WIDTHS[(n + k) % 4], 0.3f + k * 0.3f, id * 100 + n * 10 + k);
                int steps = 0;
                while (!g.done && steps < 60 * 200) {
                    g.step(1 / 60f);
                    steps++;
                }
                String where = Games.NAME[id] + " with " + n;
                assertTrue(where + " never ended", g.done);
                int[] p = g.places();
                boolean first = false;
                for (int i = 0; i < n; i++) {
                    assertFalse(where, Float.isNaN(g.score[i]));
                    assertTrue(where, p[i] >= 0 && p[i] < n);
                    first |= p[i] == 0;
                }
                assertTrue(where + " had no winner", first);
            }
        }
    }

    /** Hammering random input into every seat must never crash or hang a game. */
    @Test
    public void randomThumbsNeverBreakAGame() {
        Random r = new Random(3);
        boolean[] all = {true, true, true, true};
        for (int id = 0; id < Games.COUNT; id++) for (int n = 2; n <= 4; n++) {
            float w = WIDTHS[(id + n) % 4];
            MiniGame g = Games.make(id);
            g.setup(n, all, w, 720, 0.5f, id + n, true, n % 2 == 0);
            for (int s = 0; s < 60 * 200 && !g.done; s++) {
                for (int i = 0; i < n; i++) if (r.nextInt(5) == 0) {
                    float x = r.nextFloat() * w, y = r.nextFloat() * 720;
                    int q = r.nextInt(4);
                    if (Games.KIND[id] == MiniGame.TURN) g.touchTap(x, y);
                    else if (q == 0) g.touchDown(i, x, y);
                    else if (q == 1) g.touchUp(i, x, y);
                    else {
                        if (Games.KIND[id] == MiniGame.STICK) g.stick(i, r.nextFloat() * 2 - 1, r.nextFloat() * 2 - 1);
                        g.touchMove(i, x, y);
                    }
                }
                g.step(1 / 60f);
            }
            assertTrue(Games.NAME[id] + " hung on random input", g.done);
        }
    }

    /** Nobody touches the phone: games must still finish by themselves. */
    @Test
    public void abandonedGamesFinish() {
        boolean[] all = {true, true, true, true};
        for (int id = 0; id < Games.COUNT; id++) {
            MiniGame g = Games.make(id);
            g.setup(4, all, 1440, 720, 0.5f, id, true, true);
            for (int s = 0; s < 60 * 260 && !g.done; s++) g.step(1 / 60f);
            assertTrue(Games.NAME[id] + " waits forever", g.done);
        }
    }

    @Test
    public void everyGameDrawsSomething() {
        Bitmap b = Bitmap.createBitmap(480, 240, Bitmap.Config.ARGB_8888);
        for (int id = 0; id < Games.COUNT; id++) {
            MiniGame g = robots(id, 4, 1440, 0.7f, id);
            for (int s = 0; s < 200; s++) g.step(1 / 60f);
            Canvas c = new Canvas(b);
            c.scale(1 / 3f, 1 / 3f);
            g.draw(c);
            java.util.Set<Integer> colours = new java.util.HashSet<>();
            for (int k = 0; k < 900; k++) colours.add(b.getPixel(k * 37 % 480, k * 53 % 240));
            assertNotNull(b);
            assertTrue(Games.NAME[id] + " looks blank", colours.size() > 6);
        }
    }
}
