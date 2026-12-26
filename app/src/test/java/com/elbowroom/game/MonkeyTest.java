package com.elbowroom.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.Random;

/** A monkey with ten fingers taps, drags and presses Back on every screen, and restarts the app now and then. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 26)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class MonkeyTest {
    private static final int[] TOUR = {Shell.SCHOOL, Shell.DIARY, Shell.SETTINGS, Shell.SETUP, Shell.ARENA, Shell.WARDROBE, Shell.TROPHIES, Shell.GRID, Shell.CREDITS, Shell.REVIEW, Shell.HALL, Shell.STYLES, Shell.MENU};

    @After
    public void close() {
        Tr.ru = false;
    }

    @Test
    public void monkeyOnTheHonor() {
        monkey(1440, 1, 5000);
    }

    @Test
    public void monkeyInRussian() {
        monkey(1440, 2, 5000);
    }

    @Test
    public void monkeyOnASquareScreen() {
        monkey(960, 3, 5000);
    }

    @Test
    public void monkeyOnALongScreen() {
        monkey(1700, 4, 5000);
    }

    private static void monkey(float w, int seed, int taps) {
        Art.init(RuntimeEnvironment.getApplication().getAssets());
        seed = Integer.getInteger("seed", 0) * 10 + seed;
        Random r = new Random(seed);
        FakeHost phone = FakeHost.with(1 + r.nextInt(4), 1);
        phone.numbers.put("language", seed % 2 == 0 ? 2 : 1);
        phone.numbers.put("coins", 3000);
        Shell s = new Shell(phone, seed);
        s.W = w;
        Canvas c = new Canvas(Bitmap.createBitmap(48, 24, Bitmap.Config.ARGB_8888));
        c.scale(48 / w, 24 / 720f);
        int[] seen = new int[18];
        StringBuilder log = new StringBuilder();
        int was = -1, stop = 0;
        try {
            for (int k = 0; k < taps; k++) {
                if (s.screen != was) {
                    was = s.screen;
                    log.append(' ').append(s.screen).append(was == Shell.PLAY || was == Shell.INTRO ? "(" + s.gameId + ")" : "");
                    if (log.length() > 300) log.delete(0, log.length() - 300);
                }
                // now and then it is carried to another screen, so that every run sees all of them
                if (k % 120 == 119 && (s.screen != Shell.PLAY || s.game.t > 90)) s.go(TOUR[stop++ % TOUR.length]);
                seen[s.screen]++;
                float x = r.nextFloat() * w, y = r.nextFloat() * 720;
                int id = r.nextInt(5), kind = r.nextInt(100);
                if (kind < 78) {
                    s.down(id, x, y);
                    if (r.nextInt(4) == 0) for (int q = 0; q < 4; q++) s.move(id, x += r.nextInt(160) - 80, y += r.nextInt(160) - 80);
                    if (r.nextInt(9) > 0) s.up(id, x, y);
                } else if (kind < 80) {
                    if (!s.back()) s.go(Shell.MENU);
                } else if (kind < 82) s.pads.key(7 + r.nextInt(2), r.nextInt(8), r.nextBoolean());
                else if (kind < 84) s.pads.axes(7 + r.nextInt(2), r.nextFloat() * 2 - 1, r.nextFloat() * 2 - 1, r.nextFloat() * 2 - 1);
                else if (kind == 84 && r.nextInt(6) == 0) s.setPaused(true);
                else if (kind == 85 && r.nextInt(20) == 0) s.cancel();
                else if (kind == 86 && r.nextInt(40) == 0) {
                    // the phone kills the app
                    s = new Shell(phone, r.nextInt());
                    s.W = w;
                    log.append(" restart");
                }
                // time flies while a game is on, so that all of them come to an end
                int steps = s.screen == Shell.PLAY ? 1 + r.nextInt(12) : 2 + r.nextInt(4);
                for (int q = 0; q < steps; q++) s.frame(s.screen == Shell.PLAY ? 0.05f : 1 / 60f);
                s.draw(c);
                assertTrue("players " + s.humans + "+" + s.bots, s.humans >= 1 && s.seats() >= 2 && s.seats() <= 4);
                assertTrue("coins", s.progress.coins >= 0);
                for (int i = 0; i < 4; i++) for (int j = 0; j < i; j++) assertTrue("two players in one colour", Look.of[i].color != Look.of[j].color);
            }
        } catch (Throwable t) {
            throw new AssertionError("seed " + seed + ", screens" + log + ", game " + s.gameId + ", people " + s.humans + "+" + s.bots, t);
        }
        for (int k : new int[]{Shell.MENU, Shell.SETUP, Shell.GRID, Shell.INTRO, Shell.PLAY, Shell.RESULT, Shell.WARDROBE, Shell.SETTINGS, Shell.ARENA, Shell.TROPHIES, Shell.SCHOOL, Shell.DIARY, Shell.HALL, Shell.BOARD, Shell.STYLES}) assertTrue("never came to screen " + k, seen[k] > 0);
        assertEquals("saved", s.progress.coins, new Progress(phone).coins);
    }
}
