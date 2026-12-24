package com.elbowroom.game.school;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.elbowroom.game.Voice;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** The English word lists: complete, unambiguous, and with a recording of everything. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 26)
public class EnglishTest {
    private static void english(String s) {
        assertTrue(s, s.matches("[A-Za-z0-9 ',.!?-]+") && s.equals(s.trim()));
    }

    private static void russian(String s) {
        assertTrue(s, s.matches("[А-Яа-яЁё ,.!?–-]+") && s.equals(s.trim()));
    }

    /** Right and wrong answers are all different. */
    private static void three(String entry, String right, String wrong) {
        String[] no = wrong.split(",(?=[^ ])");
        assertEquals(entry, 2, no.length);
        Set<String> all = new HashSet<>();
        all.add(right);
        for (String w : no) {
            english(w);
            all.add(w);
        }
        assertEquals(entry, 3, all.size());
    }

    @Test
    public void wordsAreCleanAndHaveOneMeaning() {
        for (String[] l : English.WORDS) {
            Set<String> a = new HashSet<>(), b = new HashSet<>();
            for (String e : l) {
                String[] p = e.split("=");
                assertEquals(e, 2, p.length);
                english(p[0]);
                russian(p[1]);
                assertTrue(e, a.add(p[0]) && b.add(p[1]));
            }
        }
        for (String[] l : English.PICTURE) {
            Set<String> a = new HashSet<>(), b = new HashSet<>();
            for (String e : l) assertTrue(e, a.add(e.split("/")[0]) && b.add(e.split("/")[1]));
        }
        for (int l = 0; l < 2; l++) {
            Set<String> b = new HashSet<>();
            for (String e : English.VERB[l]) assertTrue(e, b.add(e.split("=")[1]));
        }
    }

    @Test
    public void questionsHaveOneAnswerAndARule() {
        for (String[] l : English.GAP) for (String e : l) {
            String[] p = e.split("[|]");
            assertTrue(e, p.length >= 4 && p[0].indexOf('_') == p[0].lastIndexOf('_') && p[0].contains("_"));
            three(e, p[1], p[2]);
            russian(p[3]);
            assertNotNull(e, English.RULE.get(p.length > 4 ? p[4] : p[1]));
        }
        for (String[] l : English.PLURAL) for (String e : l) {
            String[] p = e.split("[|]");
            assertEquals(e, 4, p.length);
            three(e, p[1], p[2]);
            String s = p[0], k = p[3], want = k.equals("s") || k.equals("oy") || k.equals("o") ? s + "s" : k.equals("es") ? s + "es" : k.equals("y") ? s.substring(0, s.length() - 1) + "ies" : k.equals("=") ? s : null;
            if (want != null) assertEquals(want, p[1]);
            if (k.equals("f")) assertTrue(e, p[1].endsWith("ves"));
        }
        for (int l = 2; l < 4; l++) for (String e : English.VERB[l]) {
            String[] p = e.split("[|]");
            assertEquals(e, 4, p.length);
            three(e, p[1], p[2]);
            russian(p[3]);
        }
        for (String[] l : English.TALK) for (String e : l) {
            String[] p = e.split("[|]");
            assertEquals(e, 4, p.length);
            three(e, p[1], p[2]);
        }
        for (String[] l : English.SENTENCE) for (String e : l) {
            String[] p = e.split("[|]");
            english(p[0]);
            russian(p[1]);
            assertTrue(e, p[0].split(" ").length >= 4);
        }
        for (String[] l : English.ARTICLE) for (String e : l) assertTrue(e, e.matches("[A-Za-z -]+/(a|an|-)"));
    }

    @Test
    public void coloursAreReadAsTheyLie() {
        assertEquals("three green balls", ColourHunt.phrase(new int[]{3, 2, 2, 0}));
        assertEquals("an orange star", ColourHunt.phrase(new int[]{1, 6, 0, 0}));
        assertEquals("a big red heart and two small black boxes", ColourHunt.phrase(new int[]{1, 0, 1, 1, 2, 4, 3, 2}));
    }

    @Test
    public void everythingHasARecording() throws Exception {
        Map<String, String> files = new HashMap<>();
        StringBuilder b = new StringBuilder();
        for (String s : English.spoken()) {
            String f = Voice.file(s), old = files.put(f, s);
            assertFalse(s, f.isEmpty());
            if (old == null) b.append(f).append('\t').append(s).append('\n');
        }
        String to = System.getProperty("say");
        if (to != null) {
            java.io.FileOutputStream o = new java.io.FileOutputStream(to);
            o.write(b.toString().getBytes("UTF-8"));
            o.close();
            return;
        }
        Set<String> have = new HashSet<>(java.util.Arrays.asList(RuntimeEnvironment.getApplication().getAssets().list("say")));
        for (String f : files.keySet()) assertTrue(files.get(f), have.contains(f + ".ogg"));
        assertEquals("no recordings that nobody needs", files.size(), have.size());
    }
}
