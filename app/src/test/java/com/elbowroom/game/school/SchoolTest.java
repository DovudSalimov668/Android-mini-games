package com.elbowroom.game.school;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;

import com.elbowroom.game.Art;
import com.elbowroom.game.Games;
import com.elbowroom.game.Lesson;
import com.elbowroom.game.PadGame;
import com.elbowroom.game.Tr;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** What the School teaches is right, readable, and cannot get stuck. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 26)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SchoolTest {
    private final Canvas c = new Canvas(Bitmap.createBitmap(72, 36, Bitmap.Config.ARGB_8888));

    @Before
    public void open() {
        Art.init(RuntimeEnvironment.getApplication().getAssets());
        c.scale(0.05f, 0.05f);
    }

    @After
    public void close() {
        Tr.ru = false;
    }

    private static Lesson start(int id, int grade, int seats, int people, long seed, float skill) {
        Lesson g = (Lesson) Games.make(id);
        for (int i = 0; i < 4; i++) g.grade[i] = grade < 0 ? i : grade;
        boolean[] human = new boolean[4];
        for (int i = 0; i < people; i++) human[i] = true;
        g.setup(seats, human, 1440, 720, skill, seed, true, true);
        return g;
    }

    /** Works out a sum such as "7 + 6 · 8" the way it is taught: times and divided by first. */
    private static int workOut(String s) {
        String[] p = s.split(" ");
        List<Integer> num = new ArrayList<>();
        List<String> op = new ArrayList<>();
        num.add(Integer.parseInt(p[0]));
        for (int k = 1; k < p.length; k += 2) {
            int v = Integer.parseInt(p[k + 1]), last = num.size() - 1;
            if (p[k].equals("·") || p[k].equals("×")) num.set(last, num.get(last) * v);
            else if (p[k].equals(":") || p[k].equals("÷")) {
                assertEquals(s + " leaves a rest", 0, num.get(last) % v);
                num.set(last, num.get(last) / v);
            } else {
                op.add(p[k]);
                num.add(v);
            }
        }
        int sum = num.get(0);
        for (int k = 0; k < op.size(); k++) {
            assertTrue(s, op.get(k).equals("+") || op.get(k).equals("−"));
            sum += op.get(k).equals("+") ? num.get(k + 1) : -num.get(k + 1);
        }
        return sum;
    }

    @Test
    public void sumsAreRight() {
        Random r = new Random(1);
        int[] most = {20, 100, 100, 1000};
        for (int lang = 0; lang < 2; lang++) {
            Tr.ru = lang == 1;
            for (int grade = 0; grade < 4; grade++) for (int k = 0; k < 20000; k++) {
                Sums s = Sums.of(r, grade, k % 20);
                assertEquals(s.text, workOut(s.text), s.value);
                assertTrue(s.text, s.value >= 0 && s.value <= most[grade]);
                for (String n : s.text.split("[^0-9]+")) assertTrue(s.text + " in grade " + grade, Integer.parseInt(n) <= most[grade]);
                int[] c = Sums.choices(r, s.value, 3);
                Set<Integer> all = new HashSet<>();
                for (int v : c) assertTrue(s.text, all.add(v) && v >= 0);
                assertTrue(s.text, all.contains(s.value));
            }
        }
    }

    @Test
    public void robotsFinishEveryLesson() {
        for (int id = Games.LEARN; id < Games.END; id++) for (int grade = -1; grade < 4; grade++) for (int n = 2; n <= 4; n++) {
            Lesson g = start(id, grade, n, 0, id * 7 + grade + n, 0.7f);
            int answers = 0;
            while (!g.done && g.t < 200) g.step(1 / 60f);
            String where = Games.NAME[id] + " grade " + grade + " with " + n;
            assertTrue(where + " never ended", g.done);
            for (int i = 0; i < n; i++) {
                assertTrue(where + ": nothing learnt", g.right[i] > 0);
                assertTrue(where, g.stars(i) >= 0 && g.stars(i) <= 3);
                answers += g.right[i];
            }
            assertEquals(n, g.places().length);
            assertTrue(where, answers >= n * 4);
        }
    }

    @Test
    public void wildFingersNeverBreakALesson() {
        Random r = new Random(4);
        for (int id = Games.LEARN; id < Games.END; id++) for (int people = 1; people <= 4; people++) {
            Lesson g = start(id, -1, Math.max(2, people), people, id + people, 0.5f);
            for (int k = 0; k < 60 * 80 && !g.done; k++) {
                if (k % 5 == 0) for (int i = 0; i < people; i++) {
                    float x = r.nextFloat() * 1440, y = r.nextFloat() * 720;
                    if (((PadGame) g).seatAt(x, y) != i) continue;
                    if (r.nextInt(3) > 0) g.touchDown(i, x, y);
                    g.touchMove(i, x + r.nextInt(200) - 100, y + r.nextInt(200) - 100);
                    if (r.nextInt(3) > 0) g.touchUp(i, x, y);
                }
                g.step(1 / 60f);
                if (k % 60 == 0) {
                    g.draw(c);
                    g.fx.draw(c);
                }
            }
            for (int i = 0; i < people; i++) assertTrue(Games.NAME[id], g.right[i] >= 0 && g.wrong[i] >= 0);
        }
    }

    /** One capital per word, no word twice, and enough of them for a round. */
    @Test
    public void wordListsAreClean() {
        for (int grade = 0; grade < 4; grade++) {
            for (String[][] all : new String[][][]{Words.ROAD, Words.BRIDGE, Words.STRESS, Words.SIGN, Words.GLUE, Words.SOUP}) {
                Set<String> seen = new HashSet<>();
                for (String w : all[grade]) assertTrue("twice: " + w, seen.add(w.toLowerCase()));
                assertTrue(all[grade].length + " words are too few", all[grade].length >= 13);
            }
            for (String w : Words.ROAD[grade]) assertEquals(w, 1, w.replaceAll("[^А-ЯЁ]", "").length());
            for (String e : Words.BRIDGE[grade]) {
                String[] p = e.split("/");
                assertEquals(e, 3, p.length);
                assertEquals(e, 1, p[0].replaceAll("[^А-ЯЁ]", "").length());
                assertFalse(e, p[0].contains(p[1]));
            }
            for (String w : Words.STRESS[grade]) {
                int loud = 0;
                for (String s : w.split("-")) {
                    if (s.equals(s.toUpperCase())) loud++;
                    assertEquals("one vowel per syllable: " + w, 1, s.toLowerCase().replaceAll("[^аеёиоуыэюя]", "").length());
                }
                assertEquals(w, 1, loud);
            }
            for (String e : Words.SIGN[grade]) assertTrue(e, e.matches("[а-яё]+\\*[а-яё]*/[ьъ-]"));
            for (String e : Words.GLUE[grade]) assertTrue(e, e.matches("[а-яё]+\\|[а-яё]+/[+-]"));
            for (String e : Words.SOUP[grade]) assertTrue(e, e.matches("[а-яё]+/[0-9]+") && e.indexOf('/') <= 9);
            for (String[][][] kinds : new String[][][][]{Words.SORT, Words.GENDER}) {
                Set<String> seen = new HashSet<>();
                for (String[] l : kinds[grade]) for (String w : l) assertTrue(w, seen.add(w));
            }
        }
    }

    private static void fits(String rule) {
        assertTrue("too long for the card: " + rule, Art.width(rule, 23) < 422 * 3.6f);
    }

    /** Every rule on a card can be read at once. */
    @Test
    public void rulesFitTheCard() {
        for (int grade = 0; grade < 4; grade++) {
            for (String w : Words.ROAD[grade]) fits(LetterRoad.rule(w));
            for (String e : Words.BRIDGE[grade]) fits(WordBridge.why(e.split("/")[2], grade));
            for (String e : Words.SIGN[grade]) {
                String[] p = e.split("/");
                fits(MagicSign.why(p[0].replace('*', '_'), p[1].equals("ь") ? 0 : p[1].equals("ъ") ? 1 : 2, grade));
            }
            for (int k = 0; k < 3; k++) {
                for (String w : Words.SORT[grade][k]) fits(WordBalloons.why(w, k));
                for (String w : Words.GENDER[grade][k]) fits(ThreeHouses.why(w, k, grade));
            }
            fits(GlueScissors.why(grade, true));
            fits(GlueScissors.why(grade, false));
        }
    }

    /** The rule that is shown really speaks about the letter in the word. */
    @Test
    public void rulesMatchTheirWords() {
        assertTrue(LetterRoad.rule("машИна").contains("ШИ"));
        assertTrue(LetterRoad.rule("чАшка").contains("ЧА"));
        assertTrue(LetterRoad.rule("щУка").contains("ЩУ"));
        assertTrue(LetterRoad.rule("цИрк").contains("ЦИ"));
        assertTrue(LetterRoad.rule("огурцЫ").contains("ЦЫ"));
        assertTrue(LetterRoad.rule("цЫплёнок").contains("исключение"));
        assertTrue(LetterRoad.rule("шОв").contains("исключение"));
        assertTrue(LetterRoad.rule("жЁлтый").contains("пишем Ё"));
        assertTrue(LetterRoad.rule("рЫба").contains("Ы"));
        for (String w : Words.ROAD[0]) {
            char v = w.replaceAll("[^А-ЯЁ]", "").charAt(0);
            int k = w.indexOf(v);
            if (k > 0 && "жш".indexOf(w.charAt(k - 1)) >= 0) assertEquals(w, 'И', v);
        }
        assertTrue(MagicSign.why("ноч_", 0, 3).contains("Она моя"));
        assertTrue(MagicSign.why("мяч_", 2, 3).contains("Он мой"));
        assertTrue(MagicSign.why("точ_ка", 2, 1).contains("ЧК"));
        assertTrue(MagicSign.why("под_езд", 1, 2).contains("приставки"));
    }
}
