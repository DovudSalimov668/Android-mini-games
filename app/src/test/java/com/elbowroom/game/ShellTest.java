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

    private static int[] portrait(Look k, int mood, boolean rear) {
        Bitmap b = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        if (rear) Look.drawRear(c, k, 48, 56, 28);
        else Look.draw(c, k, 48, 56, 28, 0.5f, 0, mood);
        int[] px = new int[96 * 96];
        b.getPixels(px, 0, 96, 0, 0, 96, 96);
        return px;
    }

    private static int inked(int[] px) {
        int n = 0;
        for (int p : px) if (p >>> 24 > 100) n++;
        return n;
    }

    /** Every animal exists in every drawing style, in every mood, from the front and from behind. */
    @Test
    @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    public void allStylesDrawAllAnimals() {
        Art.init(org.robolectric.RuntimeEnvironment.getApplication().getAssets());
        try {
            for (int a = 0; a < Look.ANIMALS; a++) {
                java.util.Set<Integer> looks = new java.util.HashSet<>();
                for (int st = 0; st < Toon.STYLES; st++) {
                    Toon.style = st;
                    if (Toon.head()) org.junit.Assert.assertNotNull(Look.ANIMAL_NAME[a] + " in style " + st, Toon.picture(st, a));
                    Look k = new Look(a % Look.PAINT.length, a, a % Look.EYES, a % 9 == 0 ? 2 : 0, a % 2 == 0 ? 0 : a, a % Look.EXTRAS, a % Look.WEARS);
                    int[] px = portrait(k, a % 6, false);
                    assertTrue(Look.ANIMAL_NAME[a] + " is missing in style " + st, inked(px) > 700);
                    assertTrue(Look.ANIMAL_NAME[a] + " from behind in style " + st, inked(portrait(k, 0, true)) > 700);
                    looks.add(java.util.Arrays.hashCode(px));
                }
                // the big-eyed collection has no hedgehog and borrows one
                assertEquals(Look.ANIMAL_NAME[a] + " looks different in every style", Toon.STYLES - (a == Look.HEDGEHOG ? 1 : 0), looks.size());
            }
        } finally {
            Toon.style = 0;
        }
    }

    /** Every picture that a detailed character may need is in the app. */
    @Test
    @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    public void detailedCharactersAreComplete() {
        Art.init(org.robolectric.RuntimeEnvironment.getApplication().getAssets());
        assertEquals(Look.ANIMALS, Live.ANIMAL.length);
        assertEquals(Look.WEARS, Live.WEAR.length);
        for (String a : Live.ANIMAL) {
            for (String m : new String[]{"calm", "happy", "angry", "scared", "closed", "rear"}) assertTrue(a + " " + m, Live.has("head_" + a + "_" + m));
            assertTrue(a, Live.has("limbs_" + a) && Live.has("limbs_" + a + "_rear"));
        }
        for (String w : Live.WEAR) for (String e : new String[]{"0", "1", "0_rear", "1_rear"}) assertTrue(w + e, Live.has("body_" + w + "_" + e));
        for (int k = 1; k < Look.HATS; k++) assertTrue("hat " + k, Live.has("hat_" + k) && Live.has("hat_" + k + "_rear"));
        for (int k : new int[]{3, 4, 8, 12, 15, 16, 17}) assertTrue("extra " + k, Live.has("extra_" + k));
        for (int k : new int[]{1, 2, 5, 6, 7, 9, 10, 11, 13, 14}) for (String a : Live.ANIMAL) assertTrue("extra " + k + " " + a, Live.has("face_" + k + "_" + a));
        for (int k : new int[]{4, 8, 9, 16, 17}) assertTrue("extra from behind " + k, Live.has("extra_" + k + "_rear"));
        try {
            Toon.style = Toon.LIVE;
            java.util.Set<Integer> seen = new java.util.HashSet<>();
            for (int m : new int[]{Art.HAPPY, Art.ANGRY, Art.SCARED}) seen.add(java.util.Arrays.hashCode(portrait(new Look(0, 0, 0, 0, 0, 0, 0), m, false)));
            // every hat, extra, cloth, fur and colour changes the picture
            for (int k = 1; k < Look.HATS; k++) assertTrue("hat " + k, seen.add(java.util.Arrays.hashCode(portrait(new Look(0, 0, 0, 0, k, 0, 0), Art.HAPPY, false))));
            for (int k = 1; k < Look.EXTRAS; k++) assertTrue("extra " + k, seen.add(java.util.Arrays.hashCode(portrait(new Look(0, 0, 0, 0, 0, k, 0), Art.HAPPY, false))));
            for (int k = 1; k < Look.WEARS; k++) assertTrue("clothes " + k, seen.add(java.util.Arrays.hashCode(portrait(new Look(0, 0, 0, 0, 0, 0, k), Art.HAPPY, false))));
            for (int k = 1; k < Look.FURS; k++) assertTrue("fur " + k, seen.add(java.util.Arrays.hashCode(portrait(new Look(0, 0, 0, k, 0, 0, 0), Art.HAPPY, false))));
            for (int k = 1; k < Look.PAINT.length; k++) assertTrue("colour " + k, seen.add(java.util.Arrays.hashCode(portrait(new Look(k, 0, 0, 0, 0, 0, 0), Art.HAPPY, false))));
        } finally {
            Toon.style = 0;
        }
    }

    @Test
    public void theStyleIsChosenAndKept() {
        FakeHost phone = FakeHost.with(1, 1);
        Shell s = new Shell(phone, 1);
        try {
            s.go(Shell.SETTINGS);
            Canvas c = new Canvas(Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888));
            for (int k = 0; k < 40; k++) s.frame(1 / 60f);
            // the middle one of the three buttons in the left panel
            s.down(0, 24 + (s.W * 0.42f - 24) / 2, 574);
            s.up(0, 24 + (s.W * 0.42f - 24) / 2, 574);
            s.draw(c);
            assertEquals(Shell.STYLES, s.screen);
            for (int k = 0; k < 40; k++) s.frame(1 / 60f);
            float w = (s.W - 40) / 5;
            s.down(0, 20 + w * 2.5f, 104 + 296 * 1.5f);
            s.up(0, 20 + w * 2.5f, 104 + 296 * 1.5f);
            s.draw(c);
            assertEquals(Toon.PIXELS, Toon.style);
            Toon.style = 0;
            new Shell(phone, 2);
            assertEquals("after a restart", Toon.PIXELS, Toon.style);
            assertTrue(s.back());
            assertEquals(Shell.SETTINGS, s.screen);
        } finally {
            Toon.style = 0;
        }
    }
}
