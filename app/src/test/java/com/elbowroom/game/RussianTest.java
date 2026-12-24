package com.elbowroom.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.Map;
import java.util.TreeSet;

/** Everything a player can read exists in Russian. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 26)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class RussianTest {
    private final Canvas c = new Canvas(Bitmap.createBitmap(72, 36, Bitmap.Config.ARGB_8888));

    @Before
    public void speakRussian() {
        Art.init(RuntimeEnvironment.getApplication().getAssets());
        Tr.ru = true;
        Tr.missing = new TreeSet<>();
        c.scale(0.05f, 0.05f);
    }

    @After
    public void stop() {
        Tr.ru = false;
        Tr.missing = null;
    }

    private static void nothingMissing(String where) {
        TreeSet<String> left = new TreeSet<>();
        // Signs such as x2 and formats with numbers only are the same in both languages.
        for (String s : Tr.missing) if (!s.matches("(x[0-9]+|[^A-Za-z]|#)*|[ELBOWRM ]")) left.add(s);
        assertTrue(where + " still speaks English: " + left, left.isEmpty());
    }

    @Test
    public void everyGameIsTranslated() {
        for (int id = 0; id < Games.COUNT; id++) {
            assertTrue(Games.NAME[id], Tr.RU.containsKey(Games.NAME[id]));
            assertTrue(Games.RULE[id], Tr.RU.containsKey(Games.RULE[id]));
            for (int seed = 0; seed < 2; seed++) {
                MiniGame g = AllGamesTest.robots(id, 4, 1440, seed == 0 ? 0.3f : 0.8f, seed + id);
                for (int k = 0; k < 60 * 170 && !g.done; k++) {
                    g.step(1 / 60f);
                    if (k % 25 == 0) {
                        g.draw(c);
                        g.fx.draw(c);
                    }
                }
            }
        }
        nothingMissing("a game");
    }

    @Test
    public void everyBigGameIsTranslated() {
        Canvas wide = new Canvas(Bitmap.createBitmap(144, 72, Bitmap.Config.ARGB_8888));
        wide.scale(0.1f, 0.1f);
        for (int id = Games.COUNT; id < Games.ALL; id++) for (int lv = 0; lv < Games.LEVEL[id - Games.COUNT].length; lv++) {
            assertTrue(Tr.RU.containsKey(Games.LEVEL[id - Games.COUNT][lv]));
            BigGame g = BigGamesTest.start(id, lv, 4, lv % 2 == 0 ? 0 : 4, true, 5 + lv);
            for (int k = 0; k < 60 * 150 && !g.done; k++) {
                if (k % 40 == 0) BigGamesTest.wild(g, k);
                g.step(1 / 60f);
                if (k % 50 == 0) {
                    g.render(wide);
                    g.overlay(wide, true);
                }
            }
            g.summary();
            g.scoreText(0);
        }
        nothingMissing("a big game");
        for (String[] t : new String[][]{com.elbowroom.game.Guns.NAME, Look.ANIMAL_NAME, Look.HAT_NAME, Look.EXTRA_NAME, Look.EYES_NAME, Look.FUR_NAME, Look.WEAR_NAME})
            for (String word : t) assertTrue(word, Tr.RU.containsKey(word));
    }

    @Test
    public void everyScreenIsTranslated() {
        FakeHost phone = FakeHost.with(2, 2);
        phone.numbers.put("language", 2);
        Shell s = new Shell(phone, 5);
        Sfx.choice = Sfx.AUTO;
        for (int screen : new int[]{Shell.MENU, Shell.SETUP, Shell.WARDROBE, Shell.SETTINGS, Shell.ARENA}) {
            s.go(screen);
            for (int k = 0; k < 90; k++) {
                s.frame(1 / 60f);
                s.screens.part = k % 7;
                s.screens.arena.door = k / 5 % (Games.ALL - Games.COUNT);
                if (k % 5 == 0) s.draw(c);
            }
        }
        s.startParty();
        for (int t = 0; t < Shell.TWIST.length; t++) {
            s.twist = t;
            s.frame(1 / 60f);
            s.draw(c);
        }
        s.play();
        for (int k = 0; k < 260; k++) s.frame(1 / 60f);
        s.setPaused(true);
        s.draw(c);
        s.go(Shell.PODIUM);
        for (int k = 0; k < 600; k++) {
            s.frame(1 / 60f);
            if (k % 40 == 0) s.draw(c);
        }
        // Languages are listed in their own language.
        Tr.missing.remove("ENGLISH");
        nothingMissing("a screen");
        for (String line : Credits.LINES) assertTrue(line, line.length() == 0 || Tr.RU.containsKey(line.startsWith("#") ? line.substring(1) : line));
    }

    /** A Latin letter that looks like a Russian one is invisible to the eye and breaks the font. */
    @Test
    public void noWordMixesAlphabets() {
        for (Map.Entry<String, String> e : Tr.RU.entrySet()) {
            for (String word : e.getValue().split("[^A-Za-zА-Яа-яЁё]+"))
                assertFalse(e.getValue(), word.matches(".*[A-Za-z].*") && word.matches(".*[А-Яа-яЁё].*"));
            int a = e.getKey().replaceAll("[^#]", "").length(), b = e.getValue().replaceAll("[^#]", "").length();
            assertEquals("blanks in " + e.getKey(), a, b);
        }
        assertEquals(Games.ALL, Ru.TITLE.length);
        assertEquals(Games.ALL, Ru.RULE.length);
    }

    /** Rules stay readable on the narrowest screen: two lines of at least size 19. */
    @Test
    public void rulesAreShort() {
        for (int i = 0; i < Games.COUNT; i++) assertTrue(Ru.RULE[i] + " " + Art.width(Games.RULE[i], 19), Art.width(Games.RULE[i], 19) < (1440 - 480) * 1.9f);
    }
}
