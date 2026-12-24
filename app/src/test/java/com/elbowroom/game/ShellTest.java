package com.elbowroom.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/** Looks, names, songs and saved choices. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 26)
public class ShellTest {
    @Test
    public void nobodySharesAColour() {
        Shell s = new Shell(FakeHost.with(4, 0), 1);
        Random r = new Random(5);
        for (int k = 0; k < 500; k++) {
            s.dress(r.nextInt(4), Look.random(r, Look.HATS, Look.EXTRAS));
            Set<Integer> seen = new HashSet<>();
            for (int i = 0; i < 4; i++) {
                assertTrue(seen.add(Look.of[i].color));
                assertEquals(Look.PAINT[Look.of[i].color], Art.COL[i]);
            }
        }
    }

    @Test
    public void looksSurviveARestart() {
        FakeHost phone = FakeHost.with(2, 2);
        Shell s = new Shell(phone, 1);
        for (int hat = 0; hat < Look.HATS; hat++) for (int extra = 0; extra < Look.EXTRAS; extra++) {
            Look k = new Look(hat % Look.PAINT.length, hat % Look.ANIMALS, extra % Look.EYES, extra % Look.FURS, hat, extra, extra % Look.WEARS);
            assertEquals(k.pack(), Look.unpack(k.pack()).pack());
        }
        s.dress(2, new Look(12, 15, 6, 7, 21, 12, 11));
        new Shell(phone, 2);
        assertEquals(21, Look.of[2].hat);
        assertEquals(12, Look.of[2].extra);
    }

    @Test
    public void hatsFromTheFirstVersionAreKept() {
        FakeHost phone = FakeHost.with(2, 2);
        phone.put("hat1", 7);
        new Shell(phone, 1);
        assertEquals(7, Look.of[1].hat);
    }

    @Test
    public void namesAreShortAndCanBeReset() {
        FakeHost phone = FakeHost.with(2, 2);
        Shell s = new Shell(phone, 1);
        s.named(0, "  Очень длинное имя ");
        assertEquals("ОЧЕНЬ ДЛИН", Art.NAME[0]);
        new Shell(phone, 2);
        assertEquals("ОЧЕНЬ ДЛИН", Art.NAME[0]);
        s.named(0, "   ");
        assertEquals("RUSTY", Art.NAME[0]);
    }

    @Test
    public void ownSongsAreRememberedAndPlayed() {
        FakeHost phone = FakeHost.with(2, 2);
        Shell s = new Shell(phone, 1);
        s.songs(Arrays.asList("content://a", "content://b"));
        assertEquals(Sfx.MINE, Sfx.wanted());
        Sfx.mine.clear();
        Sfx.choice = Sfx.AUTO;
        new Shell(phone, 2);
        assertEquals(2, Sfx.mine.size());
        assertEquals(Sfx.MINE, Sfx.wanted());
        // Without songs the game's own music plays instead of silence.
        Sfx.mine.clear();
        assertTrue(Sfx.wanted() >= 0 && Sfx.wanted() < Sfx.TRACK.length);
        Sfx.choice = Sfx.AUTO;
    }

    @Test
    public void everyGameHasATuneAndEveryTuneIsUsed() {
        Set<Integer> used = new HashSet<>();
        for (int t : Games.TUNE) used.add(t);
        for (int t = 0; t < Sfx.TRACK.length; t++) {
            boolean menu = t == Sfx.THEME || t == Sfx.NEWYEAR;
            assertTrue(Sfx.TRACK[t], menu || used.contains(t));
        }
        assertEquals(Sfx.TRACK.length, Sfx.TRACK_NAME.length);
    }

    @Test
    public void aFullPartyNeverRepeatsAGame() {
        Shell s = new Shell(FakeHost.with(1, 3), 8);
        for (int k = 0; k < Shell.ROUNDS.length; k++) {
            s.roundsAt = k;
            s.startParty();
            Set<Integer> seen = new HashSet<>();
            for (int id : s.list) assertTrue(seen.add(id));
            assertEquals(Shell.ROUNDS[k], seen.size());
        }
        assertFalse(s.paused);
    }

    @Test
    public void aSlowPhoneGetsLightGraphics() {
        FakeHost phone = FakeHost.with(1, 1);
        Shell s = new Shell(phone, 3);
        try {
            s.startSingle(3);
            s.play();
            while (s.countdown > 0) s.frame(1 / 60f);
            for (int k = 0; k < 600; k++) s.measure(1 / 60f);
            assertFalse("fast enough", Art.lite);
            for (int k = 0; k < 90; k++) s.measure(1 / 30f);
            assertFalse("a short hiccup", Art.lite);
            for (int k = 0; k < 300; k++) s.measure(1 / 30f);
            assertTrue(Art.lite);
            assertTrue("remembered", new Shell(phone, 3).graphics == 0 && Art.lite);
            s.graphics(2);
            for (int k = 0; k < 600; k++) s.measure(1 / 20f);
            assertFalse("the player wants everything", Art.lite);
            s.graphics(1);
            assertTrue(Art.lite);
        } finally {
            Art.lite = false;
        }
    }
}
