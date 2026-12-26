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
    public void thereAreSixtyFourDifferentGames() {
        assertEquals(64, Games.COUNT);
        assertEquals(75, Games.ALL);
        assertEquals(123, Games.END);
        assertEquals(Games.END - Games.LEARN, Games.TOPIC.length);
        assertEquals(Games.END, Games.NAME.length);
        assertEquals(Games.END, Games.RULE.length);
        assertEquals(Games.END, Games.KIND.length);
        assertEquals(Games.END, Games.TUNE.length);
        java.util.Set<Class<?>> seen = new java.util.HashSet<>();
        for (int id = 0; id < Games.ALL; id++) {
            MiniGame g = Games.make(id);
            assertTrue(seen.add(g.getClass()));
            assertEquals(Games.NAME[id], id >= Games.COUNT, g instanceof BigGame);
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

    /** Plays one game with four people of whom only `seat` touches the phone. Returns a fingerprint of what was on screen. */
    private static String only(int id, int seat, long seed, boolean active) {
        Shell shell = new Shell(FakeHost.with(4, 0), seed);
        Art.time = 0;
        Bitmap b = Bitmap.createBitmap(180, 90, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.scale(0.125f, 0.125f);
        int[] px = new int[180 * 90];
        StringBuilder seen = new StringBuilder();
        shell.startSingle(id);
        for (int k = 0; k < 30; k++) shell.frame(1 / 60f);
        float[] cornerX = {90, 1350, 1350, 90}, cornerY = {630, 90, 630, 90};
        for (int i = 0; i < 4; i++) {
            shell.down(i, cornerX[i], cornerY[i]);
            shell.up(i, cornerX[i], cornerY[i]);
        }
        assertEquals(Shell.PLAY, shell.screen);
        MiniGame g = shell.game;
        Random r = new Random(seed);
        boolean down = false;
        float x = 0, y = 0;
        // From frantic to patient: some games reward the one, some the other.
        int pace = new int[]{7, 40, 120, 250}[(int) (seed % 4)];
        for (int k = 0; k < 60 * 26 && shell.screen == Shell.PLAY; k++) {
            if (active && r.nextInt(pace) == 0) {
                // Anywhere in the player's own quarter of the screen; turn-based boards are shared.
                boolean board = Games.KIND[id] == MiniGame.TURN;
                float nx = board ? 150 + r.nextInt(1140) : (seat == 0 || seat == 3 ? 130 : 850) + r.nextInt(480);
                float ny = board ? 60 + r.nextInt(640) : (seat == 0 || seat == 2 ? 390 : 60) + r.nextInt(280);
                if (!down) shell.down(5, x = nx, y = ny);
                else if (r.nextInt(3) == 0) shell.up(5, x, y);
                else shell.move(5, x = nx, y = ny);
                down = !down || x == nx;
                if (r.nextInt(3) == 0 && down) {
                    shell.up(5, x, y);
                    down = false;
                }
            }
            shell.frame(1 / 60f);
            if (k % 150 == 149) {
                g.render(c);
                b.getPixels(px, 0, 180, 0, 0, 180, 90);
                seen.append(java.util.Arrays.hashCode(px)).append(' ');
            }
        }
        if (Games.KIND[id] != MiniGame.TURN) for (int i = 0; i < 4; i++) {
            String who = Games.NAME[id] + ": touches of seat " + seat + " seen by seat " + i;
            if (i != seat || !active) assertEquals(who, 0, g.taps[i]);
            else if (pace < 50) assertTrue(who, g.taps[i] > 0);
        }
        return seen.toString();
    }

    @Test
    public void everyThumbControlsItsOwnPlayer() {
        for (int id = 0; id < Games.COUNT; id++) for (int seat = 0; seat < 4; seat++) {
            boolean differs = false;
            for (int seed = 0; seed < 12 && !differs; seed++) differs = !only(id, seat, seed, true).equals(only(id, seat, seed, false));
            assertTrue(Games.NAME[id] + " ignores player " + (seat + 1), differs);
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
            g.render(c);
            java.util.Set<Integer> colours = new java.util.HashSet<>();
            for (int k = 0; k < 900; k++) colours.add(b.getPixel(k * 37 % 480, k * 53 % 240));
            assertNotNull(b);
            assertTrue(Games.NAME[id] + " looks blank", colours.size() > 6);
        }
    }

    /** The background of the preview is used again for the game: it has to be the very same picture. */
    @Test
    public void sharedBackgroundsAreEqual() {
        for (int id = 0; id < Games.END; id++) {
            if (id >= Games.COUNT && id < Games.LEARN || !Games.make(id).sameScenery()) continue;
            int first = 0;
            for (int k = 0; k < 3; k++) {
                MiniGame g = Games.make(id);
                g.setup(4, null, 1440, 720, 0.5f, 100 + k * 977, true, false);
                android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(180, 90, android.graphics.Bitmap.Config.ARGB_8888);
                android.graphics.Canvas c = new android.graphics.Canvas(b);
                c.scale(0.125f, 0.125f);
                g.scenery(c);
                int[] px = new int[180 * 90];
                b.getPixels(px, 0, 180, 0, 0, 180, 90);
                int h = java.util.Arrays.hashCode(px);
                if (k == 0) first = h;
                assertEquals(Games.NAME[id], first, h);
            }
        }
    }
}
