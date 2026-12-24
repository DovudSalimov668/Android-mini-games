package com.elbowroom.game;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

/** The diary, the mistakes after a lesson, lessons without a hurry, and parties that go on another time. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 26)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class DiaryTest {
    private final FakeHost phone = FakeHost.with(1, 1);

    private Shell shell(FakeHost h) {
        Art.init(RuntimeEnvironment.getApplication().getAssets());
        return new Shell(h, 5);
    }

    private static void run(Shell s, float seconds) {
        for (int k = 0; k < seconds * 60; k++) s.frame(1 / 60f);
    }

    /** Cards wait for a tap. */
    static void tapCard(Shell s) {
        if (!(s.game instanceof Lesson) || s.screen != Shell.PLAY || ((Lesson) s.game).card[0] <= 0.02f) return;
        s.down(0, 500, 360);
        s.up(0, 500, 360);
    }

    private static void finish(Shell s) {
        for (int k = 0; k < 60 * 400 && s.screen == Shell.PLAY; k++) {
            s.frame(1 / 60f);
            tapCard(s);
        }
        assertEquals(Shell.RESULT, s.screen);
    }

    @Test
    public void marksFollowTheAnswersAndStay() {
        Shell s = shell(phone);
        assertEquals(0, s.diary.mark(0, 3));
        s.diary.note(0, Games.LEARN + 3, 4, 6);
        assertEquals(2, s.diary.mark(0, 3));
        for (int k = 0; k < 5; k++) s.diary.note(0, Games.LEARN + 3, 12, 0);
        assertEquals("practice helps", 5, s.diary.mark(0, 3));
        s.diary.note(0, Games.LEARN + 4, 0, 0);
        assertEquals("no answers, no mark", 0, s.diary.mark(0, 4));
        Diary again = shell(phone).diary;
        assertEquals(64, again.right[0][3]);
        assertEquals(6, again.wrong[0][3]);
        assertEquals(5, again.mark(0, 3));
    }

    @Test
    public void trainingTakesTheWeakestTopics() {
        Shell s = shell(phone);
        int[] page = Games.page(1);
        for (int k = 0; k < page.length; k++) s.diary.note(0, page[k], k % 6 == 0 ? 2 : 20, k % 6 == 0 ? 8 : 0);
        s.drill(0, 1);
        assertEquals(5, s.list.length);
        assertTrue(s.party && !s.third);
        int weak = 0;
        for (int id : s.list) if (s.diary.mark(0, id - Games.LEARN) == 2) weak++;
        assertEquals("all four weak topics are practised", 4, weak);
    }

    @Test
    public void mistakesCanBeReadAfterTheLesson() {
        Shell s = shell(phone);
        s.startSingle(82);
        s.play();
        run(s, 4);
        Lesson g = (Lesson) s.game;
        g.bad(0, "жираф", "ЖИ и ШИ пиши с И.");
        g.bad(0, "жираф", "ЖИ и ШИ пиши с И.");
        g.bad(1, "шило", "ЖИ и ШИ пиши с И.");
        finish(s);
        assertEquals("the same mistake is listed once, robots not at all", g.slips.get(0).size(), s.screens.review.count());
        assertTrue(s.screens.review.count() >= 1);
        s.go(Shell.REVIEW);
        assertTrue(s.back());
        assertEquals(Shell.RESULT, s.screen);
        assertTrue("written into the diary", s.diary.wrong[0][82 - Games.LEARN] >= 2);
    }

    @Test
    public void theClockWaitsForAReader() {
        phone.numbers.put("calm", 1);
        Shell s = shell(phone);
        s.startSingle(82);
        s.play();
        assertEquals(80 * 1.6f, s.game.limit, 0.1f);
        run(s, 4);
        Lesson g = (Lesson) s.game;
        g.bad(0, "жираф", "ЖИ и ШИ пиши с И.");
        run(s, 0.1f);
        float t = g.t;
        run(s, 30);
        assertEquals(t, g.t, 0.05f);
        assertEquals("robots wait too", 0, g.right[1] + g.wrong[1]);
        // a tap goes on
        s.down(0, 400, 360);
        s.up(0, 400, 360);
        run(s, 2);
        assertTrue(g.t > t + 1);
    }

    @Test
    public void theCardStaysUntilItsOwnerTaps() {
        Shell s = shell(FakeHost.with(2, 1));
        s.startSingle(82);
        s.play();
        run(s, 4);
        Lesson g = (Lesson) s.game;
        g.bad(0, "жираф", "ЖИ и ШИ пиши с И.");
        g.bad(1, "шило", "ЖИ и ШИ пиши с И.");
        g.bad(2, "шина", "ЖИ и ШИ пиши с И.");
        float t = g.t;
        run(s, 20);
        assertTrue("the others play on", g.t > t + 19);
        assertTrue(g.card[0] > 1 && g.card[1] > 1);
        assertTrue("robots go on by themselves", g.right[2] + g.wrong[2] > 1);
        s.down(0, 40, 700);
        s.up(0, 40, 700);
        run(s, 0.1f);
        assertTrue("a tap beside the card does nothing", g.card[0] > 1);
        s.down(0, 400, 540);
        s.up(0, 400, 540);
        run(s, 0.1f);
        assertTrue(g.card[0] <= 0 && g.card[1] > 1);
    }

    @Test
    public void aRestingPalmDoesNotBlockTheAnswers() {
        Shell s = shell(FakeHost.with(2, 0));
        s.startSingle(82);
        s.play();
        run(s, 4);
        s.down(0, 60, 600);
        int before = s.game.taps[0];
        s.down(3, 700, 600);
        s.up(3, 700, 600);
        s.down(4, 700, 600);
        assertEquals(before + 2, s.game.taps[0]);
    }

    @Test
    public void aPartyGoesOnAfterTheAppWasClosed() {
        FakeHost h = FakeHost.with(2, 1);
        Shell s = shell(h);
        assertNull(s.waiting());
        s.startParty();
        assertNull("nothing played yet", s.waiting());
        s.play();
        finish(s);
        int[] list = s.list.clone(), total = s.total.clone();
        Shell b = shell(h);
        b.humans = 4;
        b.bots = 0;
        assertArrayEquals(new int[]{2, list.length}, b.waiting());
        b.resume();
        assertEquals(Shell.INTRO, b.screen);
        assertEquals(1, b.round);
        assertEquals(list[1], b.gameId);
        assertEquals(2, b.humans);
        assertEquals(1, b.bots);
        assertArrayEquals(list, b.list);
        assertArrayEquals(total, b.total);
        while (b.screen != Shell.PODIUM) b.next();
        assertNull("a finished party is forgotten", b.waiting());
        assertNull(shell(h).waiting());
    }

    @Test
    public void brokenNotesAreIgnored() {
        for (String bad : new String[]{"x", "1,2,3", "9,0,2,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,2", "1,0,2,1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,1,999"}) {
            FakeHost h = FakeHost.with(2, 0);
            h.texts.put("party", bad);
            Shell s = shell(h);
            assertNull(bad, s.waiting());
            s.resume();
            assertEquals(Shell.MENU, s.screen);
        }
    }
}
