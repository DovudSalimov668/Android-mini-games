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

    /** A second calculator, written another way: brackets first, then left to right. */
    private static int calc(String s) {
        while (s.contains("(")) {
            int b = s.indexOf(')'), a = s.lastIndexOf('(', b);
            s = s.substring(0, a) + workOut(s.substring(a + 1, b)) + s.substring(b + 1);
        }
        return workOut(s);
    }

    private static <T extends Quest> T quest(T g, int grade, int seed) {
        for (int i = 0; i < 4; i++) g.grade[i] = grade;
        g.setup(4, null, 1440, 720, 0.7f, seed, true, false);
        return g;
    }

    @Test
    public void storiesHaveExactlyOneRightSum() {
        for (int lang = 0; lang < 2; lang++) {
            Tr.ru = lang == 1;
            Set<String> why = new HashSet<>();
            for (int grade = 0; grade < 4; grade++) {
                WordTasks g = quest(new WordTasks(), grade, grade);
                for (int k = 0; k < 6000; k++) {
                    g.ask(0);
                    String t = g.text[0] + " " + g.opt[0][g.yes[0]];
                    assertEquals(t, g.value[0], calc(g.opt[0][g.yes[0]]));
                    assertEquals(t, g.value[0], Sums.work(g.opt[0][g.yes[0]]));
                    assertTrue(t, g.value[0] > 0);
                    for (int o = 0; o < 3; o++) if (o != g.yes[0]) assertTrue(t + " and " + g.opt[0][o], Sums.work(g.opt[0][o]) != g.value[0]);
                    // the story and the sum use the same numbers
                    for (String n : g.opt[0][g.yes[0]].split("[^0-9]+")) if (n.length() > 0 && !g.why[0].contains("two")) assertTrue(t, (" " + g.text[0].replaceAll("[^0-9]+", " ") + " ").contains(" " + n + " "));
                    assertFalse(t, g.text[0].matches("(?s).*\\b1 (яблок|мячей|звёзд|роз|рублей|книг)\\b.*"));
                    if (lang == 1 && why.add(g.why[0])) assertTrue(g.why[0], Tr.t(g.why[0]).matches("(?s).*[а-я].*"));
                }
            }
        }
    }

    @Test
    public void stepsLeadToTheRightNumber() {
        for (int grade = 0; grade < 4; grade++) {
            FirstStep g = quest(new FirstStep(), grade, grade + 3);
            for (int k = 0; k < 1200; k++) {
                g.ask(0);
                String t = g.whole[0];
                int want = calc(t), guard = 0;
                assertTrue(t, want >= 0);
                while (g.e[0].size() > 1) {
                    int may = 0;
                    for (int q = 1; q < g.e[0].size() - 1; q++) if ("+−·×:÷".contains(g.e[0].get(q)) && g.may(0, q)) may = q;
                    assertTrue(t + " is stuck at " + g.e[0], may > 0 && guard++ < 9);
                    int a = Integer.parseInt(g.e[0].get(may - 1)), b = Integer.parseInt(g.e[0].get(may + 1));
                    if (":÷".contains(g.e[0].get(may))) assertEquals(t, 0, a % b);
                    // work it out on the board of the game
                    g.joy[0] = 0;
                    step(g, may);
                    assertFalse(t + " goes below zero", g.e[0].toString().contains("-"));
                }
                assertEquals(t, String.valueOf(want), g.e[0].get(0));
            }
        }
    }

    private static void step(FirstStep g, int k) {
        int size = g.e[0].size();
        // find the spot on the glass that belongs to the sign
        for (float x = 100; x < 600; x += 2) {
            java.util.List<String> was = new ArrayList<>(g.e[0]);
            if (!g.near(0, x, k)) continue;
            g.touch(0, x, 170);
            assertTrue(was + "", g.e[0].size() < size);
            return;
        }
        throw new AssertionError("no spot for " + g.e[0] + " " + k);
    }

    @Test
    public void equationsAndColumnsAreRight() {
        for (int grade = 0; grade < 4; grade++) {
            SafeCracker g = quest(new SafeCracker(), grade, grade);
            ColumnSum h = quest(new ColumnSum(), grade, grade);
            FairDonuts d = quest(new FairDonuts(), grade, grade);
            PizzaParts p = quest(new PizzaParts(), grade, grade);
            for (int k = 0; k < 5000; k++) {
                g.ask(0);
                String[] e = g.text[0].replace("x", String.valueOf(g.value[0])).split(" = ");
                assertEquals(g.text[0], calc(e[0]), calc(e[1]));
                assertEquals(g.way[0], g.value[0], calc(g.way[0].split(" = ")[1]));
                assertTrue(g.text[0], g.value[0] >= 0 && g.value[0] < 1000);
                h.ask(0);
                assertEquals(h.kind[0] == 0 ? h.a[0] + h.b[0] : h.kind[0] == 1 ? h.a[0] - h.b[0] : h.a[0] * h.b[0], h.out[0]);
                assertTrue(h.a[0] + " " + h.b[0] + " " + h.out[0], h.a[0] >= h.b[0] && h.b[0] > 1 && h.out[0] < 10000);
                // digit by digit with what is carried gives the same result
                for (int q = 0; q < 4; q++) {
                    int x = ColumnSum.digit(h.a[0], q), y = ColumnSum.digit(h.b[0], q), c = h.carry(0, q), v = h.kind[0] == 0 ? x + y + c : h.kind[0] == 1 ? x - y - c + 20 : x * h.b[0] + c;
                    assertEquals(h.a[0] + " " + h.kind[0] + " " + h.b[0], ColumnSum.digit(h.out[0], q), v % 10);
                }
                d.ask(0);
                assertTrue(d.all[0] >= d.by[0] && d.by[0] > 1 && d.all[0] < 100);
                p.ask(0);
                assertEquals(0, p.cuts[0] % p.low[0]);
                assertTrue(p.top[0] < p.low[0] && p.cuts[0] <= 12);
            }
        }
    }

    @Test
    public void numbersHaveTheirNames() {
        Tr.ru = true;
        assertEquals("триста пять", Abacus.name(305));
        assertEquals("одна тысяча двенадцать", Abacus.name(1012));
        assertEquals("две тысячи сорок", Abacus.name(2040));
        assertEquals("пять тысяч девятьсот девяносто девять", Abacus.name(5999));
        Tr.ru = false;
        assertEquals("three hundred and five", Abacus.name(305));
        assertEquals("two thousand and forty", Abacus.name(2040));
        assertEquals("XLIX", MemoryPairs.roman(49));
        assertEquals("XCIV", MemoryPairs.roman(94));
        assertEquals("XVIII", MemoryPairs.roman(18));
        Set<String> all = new HashSet<>();
        for (int v = 10; v < 10000; v++) assertTrue(all.add(Abacus.name(v)));
    }

    /** Everybody can solve what the garden and the memory ask for. */
    @Test
    public void gardensAndPairsCanBeSolved() {
        for (int grade = 0; grade < 4; grade++) {
            GardenPlot g = quest(new GardenPlot(), grade, grade);
            MemoryPairs m = quest(new MemoryPairs(), grade, grade);
            for (int k = 0; k < 3000; k++) {
                g.ask(0);
                boolean ok = false;
                for (int w = 1; w <= GardenPlot.CO; w++) for (int h = 1; h <= GardenPlot.RO; h++) ok |= (g.area[0] == 0 || w * h == g.area[0]) && (g.round[0] == 0 || 2 * (w + h) == g.round[0]);
                assertTrue(g.area[0] + " " + g.round[0], ok && g.area[0] + g.round[0] > 0);
                m.ask(0);
                Set<String> values = new HashSet<>();
                for (int q = 0; q < MemoryPairs.M; q++) {
                    String a = m.face[0][q], b = m.face[0][m.mate[0][q]];
                    assertEquals(q, m.mate[0][m.mate[0][q]]);
                    if (a.matches("[0-9]+")) assertTrue("two cards with " + a, values.add(a));
                    else if (a.matches("[IVXLC]+")) assertEquals(MemoryPairs.roman(Integer.parseInt(b)), a);
                    else assertEquals(a, calc(a), Integer.parseInt(b));
                }
                assertEquals(6, values.size());
            }
        }
    }

    @Test
    public void thirdGradeWordsAreClean() {
        for (int l = 0; l < 3; l++) {
            for (String[][] all : new String[][][]{Words3.PARTS, Words3.CASES, Words3.SILENT, Words3.TWINS, Words3.LINES, Words3.PROVERBS, Words3.CAPITAL, Words3.ROOTS}) {
                Set<String> seen = new HashSet<>();
                for (String w : all[l]) assertTrue("twice: " + w, seen.add(w));
                assertTrue(all[l].length >= 8);
            }
            for (String w : Words3.PARTS[l]) assertTrue(w, w.matches("([а-яё]+-)?[А-ЯЁ]+(\\^[а-яё]+)*(=[а-яё]+)?") && w.matches(".*[-^=].*"));
            for (String w : Words3.CASES[l]) assertTrue(w, w.matches("[^*]*\\*[А-Яа-яё]+\\*[^*]*/[ИРДВТП]"));
            for (String w : Words3.SILENT[l]) assertTrue(w, w.matches("[а-яё]+_[а-яё]+/[а-я]/[+-]/([а-яё]+|!)"));
            for (String w : Words3.LINES[l]) assertTrue(w, w.matches("[^*#]*[*#][^*#]*[*#][^*#]*\\.") && w.contains("*") && w.contains("#"));
            for (String w : Words3.PROVERBS[l]) assertTrue(w, w.matches("[А-ЯЁ][^|]*\\.\\|[А-ЯЁ].*\\."));
            for (String w : Words3.CAPITAL[l]) assertTrue(w, w.startsWith("*") && w.equals(w.toLowerCase()) && w.endsWith("."));
            Set<String> verbs = new HashSet<>();
            for (String[] t : Words3.TENSE[l]) for (String w : t) assertTrue(w, verbs.add(w));
            for (String e : Words3.ROOTS[l]) {
                String[] p = e.split(":");
                assertTrue(e, p.length == 3 && p[1].split(" ").length >= 4 && p[2].split(" ").length >= 3);
            }
            for (String g : Words3.SHELF[l]) {
                String[] w = g.split(" ");
                assertTrue(g, w.length >= 5 && BookShelf.sorted(w));
            }
            for (String s : new String[]{Words3.OPPOSITE[l], Words3.ALIKE[l]}) {
                Set<String> seen = new HashSet<>();
                for (String e : s.split(" ")) for (String w : e.split("=")) assertTrue("twice in one list: " + w, seen.add(w));
                assertTrue(seen.size() >= 16);
            }
        }
    }

    @Test
    public void thirdGradeRulesFitTheCard() {
        for (int l = 0; l < 3; l++) {
            for (String e : Words3.CASES[l]) fits(CaseLift.why(e.replaceAll(".*\\*(.*)\\*.*", "$1"), CaseLift.KEYS.indexOf(e.charAt(e.length() - 1))));
            for (String e : Words3.SILENT[l]) {
                String[] p = e.split("/");
                fits(GhostLetter.why(p[3], p[2].equals("+"), p[1].charAt(0)));
            }
            for (String e : Words3.TWINS[l]) fits(TwinLetters.why(e.contains("/") ? e.split("/")[1] : "", "н", true));
            for (int k = 0; k < 2; k++) for (String e : (k == 0 ? Words3.OPPOSITE : Words3.ALIKE)[l].split(" ")) fits(WordThreads.why(k, e.split("=")[0], e.split("=")[1]));
            for (int k = 0; k < 3; k++) for (String w : Words3.TENSE[l][k]) fits(TimeGates.why(w, k));
            for (String e : Words3.PROVERBS[l]) fits("Это значит: " + e.split("[|]")[1]);
            fits(BookShelf.why(l));
        }
        for (String e : Words3.SAYING) fits(WordThreads.why(2, e.split("=")[0], e.split("=")[1]));
        for (String e : WordLego.WHY) fits("Приставка: «пере». " + e);
        fits(CapitalHunt.WHY);
        for (String e : English.RULE.values()) fits(e);
        for (String[] l : English.PLURAL) for (String e : l) fits(English.plural(e.split("[|]")[3]));
        for (String[] l : English.ARTICLE) for (String e : l) fits(ArticleShop.why(e.split("/")[0], e.split("/")[1]));
        for (String[] l : English.TALK) for (String e : l) fits(e.split("[|]")[3]);
        for (int l = 2; l < 4; l++) for (String e : English.VERB[l]) fits(TimeMachine.why(e.split("[|]")[0], e.split("[|]")[1]));
        fits(SentenceLines.why("бабушка", "успокаивает", 0));
        fits(SentenceLines.why("бабушка", "успокаивает", 1));
        // the third grade writes the texts of the maths cards in Russian as well
        for (int k = 0; k < Games.END - Games.LEARN; k++) assertTrue(Games.TOPIC[k], Tr.f(Games.TOPIC[k]).length() > 0);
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
