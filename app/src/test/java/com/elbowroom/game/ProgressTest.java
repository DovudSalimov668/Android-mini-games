package com.elbowroom.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.HashSet;
import java.util.Set;

/** Coins, the shop, trophies, daily tasks and game controllers. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 26)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ProgressTest {
    @Test
    public void gamesPayAndThingsCanBeBought() {
        FakeHost phone = FakeHost.with(1, 3);
        phone.numbers.put("coins", 0);
        Progress p = new Progress(phone);
        assertFalse(p.owns(Progress.ANIMAL, Look.SHARK));
        assertTrue(p.owns(Progress.ANIMAL, Look.LION));
        assertFalse("too expensive", p.buy(Progress.ANIMAL, Look.SHARK));
        for (int k = 0; k < 40; k++) p.finished(k, k % 2 == 0, 1, 60, false, null);
        assertTrue(p.coins > 400);
        int was = p.coins;
        assertTrue(p.buy(Progress.ANIMAL, Look.SHARK));
        assertTrue(p.coins < was);
        assertFalse("only once", p.buy(Progress.ANIMAL, Look.SHARK));
        Progress again = new Progress(phone);
        assertTrue(again.owns(Progress.ANIMAL, Look.SHARK));
        assertFalse(again.owns(Progress.ANIMAL, Look.ALIEN));
        assertEquals(p.coins, again.coins);
        assertEquals(p.level(), again.level());
        assertEquals(p.trophyCount(), again.trophyCount());
    }

    @Test
    public void trophiesAreHandedOutOnce() {
        FakeHost phone = FakeHost.with(1, 3);
        Progress p = new Progress(phone);
        assertEquals(0, p.trophyCount());
        p.finished(3, false, 1, 60, false, null);
        assertTrue(p.has(0));
        int n = p.trophyCount();
        p.finished(3, false, 1, 60, false, null);
        assertEquals(n, p.trophyCount());
        int[] deeds = new int[Progress.STATS];
        deeds[Progress.WAVE] = 20;
        deeds[Progress.MONSTERS] = 1500;
        p.finished(Games.COUNT, false, 1, 60, true, deeds);
        assertEquals(20, p.stat[Progress.WAVE]);
        deeds[Progress.WAVE] = 4;
        p.finished(Games.COUNT, false, 1, 60, false, deeds);
        assertEquals("the best wave stays", 20, p.stat[Progress.WAVE]);
        assertEquals("monsters add up", 3000, p.stat[Progress.MONSTERS]);
        assertTrue(Progress.TROPHY.length <= 64);
    }

    @Test
    public void everyDayBringsNewTasks() {
        FakeHost phone = FakeHost.with(1, 3);
        Progress p = new Progress(phone);
        Set<String> seen = new HashSet<>();
        for (int d = 1; d < 60; d++) {
            p.today(2030 * 366 + d);
            assertTrue(p.task[0] != p.task[1] && p.task[1] != p.task[2] && p.task[0] != p.task[2]);
            for (int k = 0; k < 3; k++) {
                assertEquals(0, p.done[k]);
                assertTrue(p.goal(k) > 0 && p.reward(k) > 0);
                seen.add(p.task(k));
            }
        }
        assertEquals("all tasks turn up", Progress.TASK.length, seen.size());
        assertEquals("59 days in a row", 59, p.stat[Progress.STREAK]);
        p.today(2031 * 366 + 1);
        assertEquals(1, (int) phone.numbers.get("row"));
    }

    @Test
    public void tryingOnCostsNothing() {
        FakeHost phone = FakeHost.with(1, 3);
        phone.numbers.put("coins", 10000);
        Shell s = new Shell(phone, 3);
        for (int k = 0; k < Look.HATS; k++) assertEquals(k < 28, s.progress.owns(Progress.HAT, k));
        for (int k = 28; k < Look.HATS; k++) assertTrue(s.progress.buy(Progress.HAT, k));
        for (int k = 12; k < Look.WEARS; k++) assertTrue(s.progress.buy(Progress.WEAR, k));
        for (int k = 14; k < Look.EXTRAS; k++) assertTrue(s.progress.buy(Progress.EXTRA, k));
        for (int k = 20; k < Look.ANIMALS; k++) assertTrue(s.progress.buy(Progress.ANIMAL, k));
        assertTrue(s.progress.coins > 0);
    }

    private static void run(Shell s, int frames) {
        Canvas c = new Canvas(Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888));
        for (int k = 0; k < frames; k++) {
            s.frame(1 / 60f);
            if (k % 10 == 0) s.draw(c);
        }
    }

    @Test
    public void controllersSteerTheBigGames() {
        Shell s = new Shell(FakeHost.with(2, 0), 4);
        s.startBig(Games.COUNT);
        run(s, 300);
        assertEquals(Shell.PLAY, s.screen);
        BigGame g = (BigGame) s.game;
        s.pads.axes(11, 0.9f, 0, 0);
        s.pads.axes(12, 0, -1, 0);
        run(s, 3);
        assertTrue(g.sx[0] > 0.8f && g.sy[1] < -0.8f);
        assertTrue(g.pad[0] && g.pad[1]);
        s.pads.key(12, Pads.A, true);
        assertTrue(g.a[1]);
        assertFalse(g.a[0]);
        s.pads.key(12, Pads.A, false);
        s.pads.key(12, Pads.B, true);
        assertTrue(!g.a[1] && g.b[1]);
        // START stops everything, buttons included
        s.pads.key(11, Pads.START, true);
        assertTrue(s.paused);
        run(s, 3);
        assertFalse(g.b[1]);
        assertEquals(0, g.sx[0], 0);
        s.pads.key(11, Pads.START, true);
        run(s, 3);
        assertFalse(s.paused);
        // SELECT hands the controller on
        s.pads.axes(12, 0, 0, 0);
        s.pads.key(11, Pads.SELECT, true);
        s.pads.axes(11, -1, 0, 0);
        run(s, 3);
        assertTrue(g.sx[1] < -0.8f);
        assertEquals(0, g.sx[0], 0);
        s.pads.gone(11);
        run(s, 3);
        assertEquals(0, g.sx[1], 0.01f);
        // a finger on the glass brings the controls back
        s.down(0, 100, 640);
        assertFalse(g.pad[0]);
    }

    @Test
    public void controllersPressAndPoint() {
        Shell s = new Shell(FakeHost.with(1, 1), 4);
        run(s, 90);
        // The pointer starts in the middle; from there to PARTY
        s.pads.key(5, Pads.Y, false);
        for (int k = 0; k < 20; k++) {
            s.pads.axes(5, -0.35f, 1, 0);
            run(s, 1);
        }
        s.pads.axes(5, 0, 0, 0);
        run(s, 20);
        s.pads.key(5, Pads.A, true);
        run(s, 2);
        s.pads.key(5, Pads.A, false);
        run(s, 12);
        assertEquals(Shell.SETUP, s.screen);
        s.startSingle(0);
        run(s, 60);
        assertEquals(Shell.INTRO, s.screen);
        s.pads.key(5, Pads.A, true);
        s.pads.key(5, Pads.A, false);
        assertEquals(Shell.PLAY, s.screen);
        run(s, 260);
        int was = s.game.taps[0];
        s.pads.key(5, Pads.A, true);
        run(s, 2);
        s.pads.key(5, Pads.A, false);
        run(s, 2);
        s.pads.key(5, Pads.B, true);
        s.pads.key(5, Pads.B, false);
        assertEquals(was + 2, s.game.taps[0]);
    }
}
