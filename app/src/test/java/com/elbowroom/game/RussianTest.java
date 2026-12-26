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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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
        // So are equations with x and Roman numbers.
        for (String s : Tr.missing) if (!s.matches("(x[0-9]+|[^A-Za-z]|#)*|[OISHARM ]") && !s.matches("[0-9x +−·:()=?]+|[IVXLC]+")) left.add(s);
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
    public void everyLessonIsTranslated() {
        for (int id = Games.LEARN; id < Games.END; id++) for (int grade = 0; grade < 4; grade++) {
            Lesson g = (Lesson) Games.make(id);
            for (int i = 0; i < 4; i++) g.grade[i] = grade;
            g.setup(4, null, 1440, 720, grade * 0.3f, id + grade, true, false);
            for (int k = 0; k < 60 * 100 && !g.done; k++) {
                g.step(1 / 60f);
                if (k % 30 == 0) {
                    g.draw(c);
                    g.fx.draw(c);
                }
            }
        }
        nothingMissing("a lesson");
    }

    @Test
    public void everyBigGameIsTranslated0() {
        bigGames(0);
    }

    @Test
    public void everyBigGameIsTranslated1() {
        bigGames(1);
    }

    @Test
    public void everyBigGameIsTranslated2() {
        bigGames(2);
    }

    private static void bigGames(int part) {
        Canvas wide = new Canvas(Bitmap.createBitmap(144, 72, Bitmap.Config.ARGB_8888));
        wide.scale(0.1f, 0.1f);
        for (int id = Games.COUNT + part; id < Games.ALL; id += 3) {
            String[] levels = Games.LEVEL[id - Games.COUNT], stages = Games.STAGE[id - Games.COUNT];
            for (int k = 0; k < Math.max(levels.length, stages.length); k++) {
                BigGame g = BigGamesTest.start(id, k % levels.length, k % stages.length, 4, k % 2 == 0 ? 0 : 4, true, 5 + k);
                for (int q = 0; q < 60 * 150 && !g.done; q++) {
                    if (q % 40 == 0) BigGamesTest.wild(g, q);
                    g.step(1 / 60f);
                    if (q % 50 == 0) {
                        g.render(wide);
                        g.overlay(wide, true);
                    }
                }
                g.summary();
                g.scoreText(0);
            }
        }
        nothingMissing("a big game");
    }

    @Test
    public void everyChoiceIsTranslated() {
        List<String[]> all = new ArrayList<>(Arrays.asList(Guns.NAME, Look.ANIMAL_NAME, Look.HAT_NAME, Look.EXTRA_NAME, Look.EYES_NAME, Look.FUR_NAME, Look.WEAR_NAME, Games.TOPIC, Progress.STAT, Progress.TASK, Games.LEVEL_IS, Games.STAGE_IS));
        all.addAll(Arrays.asList(Games.LEVEL));
        all.addAll(Arrays.asList(Games.STAGE));
        for (Object[] t : Progress.TROPHY) all.add(new String[]{(String) t[0], (String) t[1]});
        for (String[] t : all) for (String word : t) assertTrue(word, Tr.RU.containsKey(word));
    }

    @Test
    public void everyScreenIsTranslated() {
        FakeHost phone = FakeHost.with(2, 2);
        phone.numbers.put("language", 2);
        Shell s = new Shell(phone, 5);
        Sfx.choice = Sfx.AUTO;
        for (int screen : new int[]{Shell.MENU, Shell.SETUP, Shell.WARDROBE, Shell.SETTINGS, Shell.ARENA, Shell.TROPHIES, Shell.SCHOOL, Shell.STYLES}) {
            s.go(screen);
            for (int k = 0; k < 90; k++) {
                s.frame(1 / 60f);
                s.screens.part = k % 7;
                s.screens.arena.door = k / 5 % (Games.ALL - Games.COUNT);
                s.screens.trophies.tab = k / 5 % 3;
                s.screens.school.page = k / 5 % 4;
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
        // the diary, the mistakes of a lesson, a party that waits
        s.humans = 1;
        s.bots = 1;
        for (int round = 0; round < 2; round++) {
            s.calm = round == 0;
            s.go(Shell.DIARY);
            s.draw(c);
            s.diary.page = 3;
            s.draw(c);
            s.go(Shell.SCHOOL);
            s.draw(c);
            s.marathon(0);
            s.play();
            for (int k = 0; k < 250; k++) s.frame(1 / 60f);
            if (round == 0) ((Lesson) s.game).bad(0, "2 + 2 = 4", "4");
            for (int k = 0; k < 90; k++) s.frame(1 / 60f);
            s.draw(c);
            if (round == 0) s.down(0, 400, 360);
            for (int k = 0; k < 60 * 400 && s.screen == Shell.PLAY; k++) {
                s.frame(1 / 60f);
                DiaryTest.tapCard(s);
                if (k % 200 == 0) s.draw(c);
            }
            for (int k = 0; k < 90; k++) s.frame(1 / 60f);
            s.draw(c);
            s.go(Shell.REVIEW);
            s.draw(c);
            s.go(Shell.MENU);
            s.draw(c);
        }
        // Languages are listed in their own language.
        Tr.missing.remove("ENGLISH");
        nothingMissing("a screen");
        for (String line : Credits.LINES) assertTrue(line, line.length() == 0 || Tr.RU.containsKey(line.startsWith("#") ? line.substring(1) : line));
    }

    @Test
    public void everyBoardGameIsTranslated() {
        FakeHost phone = FakeHost.with(2, 2);
        phone.numbers.put("language", 2);
        Shell s = new Shell(phone, 5);
        for (int game = 0; game < Match.GAMES; game++) {
            s.go(Shell.HALL);
            s.screens.hall.pick = game;
            for (int k = 0; k < 40; k++) {
                s.frame(1 / 60f);
                s.draw(c);
            }
            BoardTest.playOut(s, new Match(s, game, 0, game % 2 == 1, 0, 1, 3), c);
            s.match.rules = true;
            s.draw(c);
        }
        nothingMissing("a board game");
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
        assertEquals(Games.END, Ru.TITLE.length);
        assertEquals(Games.END, Ru.RULE.length);
    }

    /** Rules stay readable on the narrowest screen: two lines of at least size 19. */
    @Test
    public void rulesAreShort() {
        for (int i = 0; i < Games.COUNT; i++) assertTrue(Ru.RULE[i] + " " + Art.width(Games.RULE[i], 19), Art.width(Games.RULE[i], 19) < (1440 - 480) * 1.9f);
    }
}
