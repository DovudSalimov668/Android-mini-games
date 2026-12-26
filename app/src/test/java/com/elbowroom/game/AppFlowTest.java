package com.elbowroom.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowSystemClock;

import java.time.Duration;
import java.util.Random;

/** Runs the real activity on Android 8.0, 8.1 and 9 at the resolution of an Honor 9 Lite. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {26, 27, 28}, qualifiers = "w720dp-h360dp-land-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class AppFlowTest {
    private static final int PW = 2160, PH = 1080;
    /** Finger positions in pixels, one well inside each player's corner or panel. */
    private static final float[][] THUMB = {{500, 900}, {1500, 200}, {1500, 900}, {500, 200}};

    private ActivityController<MainActivity> app;
    private GameView view;
    private Shell shell;
    private final Bitmap screen = Bitmap.createBitmap(PW / 4, PH / 4, Bitmap.Config.ARGB_8888);
    private int fingers;

    private void launch(int people, int robots) {
        RuntimeEnvironment.getApplication().getSharedPreferences("elbowroom", Context.MODE_PRIVATE).edit()
                .putInt("humans", people).putInt("bots", robots).putInt("language", 1).commit();
        app = Robolectric.buildActivity(MainActivity.class).setup();
        view = (GameView) ((ViewGroup) app.get().findViewById(android.R.id.content)).getChildAt(0);
        view.measure(View.MeasureSpec.makeMeasureSpec(PW, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(PH, View.MeasureSpec.EXACTLY));
        view.layout(0, 0, PW, PH);
        shell = view.shell;
        fingers = 0;
    }

    private void frames(int k) {
        Canvas c = new Canvas(screen);
        c.scale(0.25f, 0.25f);
        for (int i = 0; i < k; i++) {
            ShadowSystemClock.advanceBy(Duration.ofMillis(16));
            view.draw(c);
        }
    }

    /** Sends one event in which the first `count` thumbs are on the glass and thumb `which` changed. */
    private void touch(int action, int count, int which, float[][] at) {
        MotionEvent.PointerProperties[] p = new MotionEvent.PointerProperties[count];
        MotionEvent.PointerCoords[] q = new MotionEvent.PointerCoords[count];
        for (int i = 0; i < count; i++) {
            p[i] = new MotionEvent.PointerProperties();
            p[i].id = i;
            p[i].toolType = MotionEvent.TOOL_TYPE_FINGER;
            q[i] = new MotionEvent.PointerCoords();
            q[i].x = at[i][0];
            q[i].y = at[i][1];
            q[i].pressure = 1;
            q[i].size = 1;
        }
        long now = android.os.SystemClock.uptimeMillis();
        MotionEvent e = MotionEvent.obtain(now, now, action | which << MotionEvent.ACTION_POINTER_INDEX_SHIFT, count, p, q, 0, 0, 1, 1, 0, 0,
                InputDevice.SOURCE_TOUCHSCREEN, 0);
        assertTrue(view.dispatchTouchEvent(e));
        e.recycle();
    }

    private void allDown(int count) {
        for (int i = 0; i < count; i++) touch(i == 0 ? MotionEvent.ACTION_DOWN : MotionEvent.ACTION_POINTER_DOWN, i + 1, i, THUMB);
        fingers = count;
    }

    private void allUp() {
        for (int i = fingers - 1; i >= 0; i--) touch(i == 0 ? MotionEvent.ACTION_UP : MotionEvent.ACTION_POINTER_UP, i + 1, i, THUMB);
        fingers = 0;
    }

    private void begin(int id, int people) {
        shell.startSingle(id);
        frames(30);
        allDown(people);
        allUp();
        assertEquals("everybody is ready", Shell.PLAY, shell.screen);
        frames(210);
        assertNotNull(shell.game);
    }

    /** Light graphics: a smaller picture, enlarged to the whole screen, and fingers still land where they should. */
    @Test
    public void lightGraphicsFillTheScreenAndCanBeTouched() {
        launch(2, 2);
        ViewGroup all = (ViewGroup) view.getParent();
        frames(60);
        for (int round = 0; round < 2; round++) {
            shell.graphics(round == 0 ? 1 : 2);
            for (int k = 0; k < 3; k++) {
                frames(2);
                org.robolectric.shadows.ShadowLooper.runUiThreadTasksIncludingDelayedTasks();
                all.measure(View.MeasureSpec.makeMeasureSpec(PW, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(PH, View.MeasureSpec.EXACTLY));
                all.layout(0, 0, PW, PH);
            }
            assertEquals(round == 0 ? Math.round(PW * GameView.LIGHT) : PW, view.getWidth());
            assertEquals(PW, view.getWidth() * view.getScaleX(), 0.5f);
            assertEquals(PH, view.getHeight() * view.getScaleY(), 0.5f);
            assertEquals(0, view.getX(), 0);
            assertEquals(1440, shell.W, 2);
            // the gear in the corner, in pixels of the glass
            shell.go(Shell.MENU);
            frames(60);
            for (int a : new int[]{MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP}) {
                MotionEvent e = MotionEvent.obtain(0, 0, a, (1440 - 62) * 1.5f, 62 * 1.5f, 0);
                all.dispatchTouchEvent(e);
                e.recycle();
                frames(1);
            }
            assertEquals(Shell.SETTINGS, shell.screen);
        }
        app.pause().stop().destroy();
        Art.lite = false;
    }

    @Test
    public void fillsAnEighteenByNineScreen() {
        launch(2, 2);
        frames(5);
        assertEquals(1440, shell.W, 0.5f);
        assertEquals(Shell.MENU, shell.screen);
        assertEquals("Oisha Room", app.get().getString(R.string.app_name));
    }

    @Test
    public void fourThumbsWorkAtTheSameTime() {
        launch(4, 0);
        begin(6, 4);
        allDown(4);
        for (int i = 0; i < 4; i++) assertTrue("player " + (i + 1) + " is pressing", shell.game.held[i]);
        touch(MotionEvent.ACTION_POINTER_UP, 4, 3, THUMB);
        fingers = 3;
        assertFalse(shell.game.held[3]);
        assertTrue(shell.game.held[0] && shell.game.held[1] && shell.game.held[2]);
        allUp();
        for (int i = 0; i < 4; i++) assertFalse(shell.game.held[i]);
        app.pause().stop().destroy();
    }

    @Test
    public void fourSticksSteerIndependently() {
        launch(4, 0);
        begin(28, 4);
        allDown(4);
        float[][] moved = {{620, 900}, {1500, 60}, {1380, 900}, {500, 320}};
        touch(MotionEvent.ACTION_MOVE, 4, 0, moved);
        assertEquals(1, shell.game.sx[0], 0.01f);
        assertEquals(-1, shell.game.sy[1], 0.01f);
        assertEquals(-1, shell.game.sx[2], 0.01f);
        assertEquals(1, shell.game.sy[3], 0.01f);
        frames(20);
        allUp();
        assertEquals(0, shell.game.sx[0], 0);
        app.pause().stop().destroy();
    }

    @Test
    public void everyGameSurvivesFourWildPlayers() {
        launch(4, 0);
        frames(3);
        Random r = new Random(11);
        for (int id = 0; id < Games.COUNT; id++) {
            begin(id, 4);
            for (int k = 0; k < 40 && shell.screen == Shell.PLAY; k++) {
                float[][] at = new float[4][];
                for (int i = 0; i < 4; i++) at[i] = new float[]{THUMB[i][0] + r.nextInt(420) - 210, THUMB[i][1] + r.nextInt(240) - 120};
                if (fingers == 0) allDown(4);
                touch(MotionEvent.ACTION_MOVE, 4, 0, at);
                frames(3);
                if (r.nextInt(3) == 0) allUp();
            }
            if (fingers > 0) allUp();
        }
        app.pause().stop().destroy();
    }

    @Test
    public void bigGamesSurviveFourWildPlayers() {
        launch(4, 0);
        frames(3);
        Random r = new Random(12);
        for (int id = Games.COUNT; id < Games.ALL; id++) {
            shell.startBig(id);
            frames(220);
            assertEquals(Shell.PLAY, shell.screen);
            for (int k = 0; k < 40 && shell.screen == Shell.PLAY; k++) {
                float[][] at = new float[4][];
                for (int i = 0; i < 4; i++) at[i] = new float[]{THUMB[i][0] + r.nextInt(420) - 210, THUMB[i][1] + r.nextInt(160) - 80};
                if (fingers == 0) allDown(4);
                touch(MotionEvent.ACTION_MOVE, 4, 0, at);
                frames(3);
                if (r.nextInt(3) == 0) allUp();
            }
            if (fingers > 0) allUp();
            if (shell.paused) shell.setPaused(false);
        }
        app.pause().stop().destroy();
    }

    @Test
    public void leavingTheAppPausesTheGame() {
        launch(1, 3);
        begin(0, 1);
        assertFalse(shell.paused);
        app.pause();
        assertTrue(shell.paused);
        app.resume();
        float before = shell.game.t;
        frames(30);
        assertEquals("time stands still while paused", before, shell.game.t, 0);
        app.get().onBackPressed();
        assertFalse(shell.paused);
        frames(30);
        assertTrue(shell.game.t > before);
        assertFalse(app.get().isFinishing());
    }

    private void tap(float x, float y) {
        float[][] at = {{x * 1.5f, y * 1.5f}};
        touch(MotionEvent.ACTION_DOWN, 1, 0, at);
        frames(2);
        touch(MotionEvent.ACTION_UP, 1, 0, at);
        frames(2);
    }

    private void stick(float x, float y, float turn, float trigger) {
        MotionEvent.PointerProperties[] who = {new MotionEvent.PointerProperties()};
        MotionEvent.PointerCoords[] at = {new MotionEvent.PointerCoords()};
        at[0].setAxisValue(MotionEvent.AXIS_X, x);
        at[0].setAxisValue(MotionEvent.AXIS_Y, y);
        at[0].setAxisValue(MotionEvent.AXIS_Z, turn);
        at[0].setAxisValue(MotionEvent.AXIS_RTRIGGER, trigger);
        app.get().dispatchGenericMotionEvent(MotionEvent.obtain(0, 0, MotionEvent.ACTION_MOVE, 1, who, at, 0, 0, 1, 1, 9, 0, InputDevice.SOURCE_JOYSTICK, 0));
    }

    private void key(int code, boolean down) {
        app.get().dispatchKeyEvent(new KeyEvent(0, 0, down ? KeyEvent.ACTION_DOWN : KeyEvent.ACTION_UP, code, 0, 0, 9, 0, 0, InputDevice.SOURCE_GAMEPAD));
    }

    /** Checkers against the robot, which thinks on a thread of its own; then the app is left and the game goes on. */
    @Test
    public void aBoardGameWorksByTouch() throws Exception {
        launch(1, 1);
        frames(60);
        tap(1098, 634);
        assertEquals(Shell.HALL, shell.screen);
        frames(60);
        tap(440, 180);
        assertEquals(Match.CHECKERS, shell.screens.hall.pick);
        tap(1240, 576);
        assertEquals(Shell.BOARD, shell.screen);
        frames(70);
        Match m = shell.match;
        tap(m.px(42), m.py(42));
        tap(m.px(35), m.py(35));
        assertEquals(1, m.b.turn);
        for (int k = 0; k < 400 && m.b.turn == 1; k++) {
            Thread.sleep(20);
            frames(2);
        }
        assertEquals("the robot answers", 0, m.b.turn);
        String now = m.b.key();
        app.pause().stop().destroy();
        launch(1, 1);
        Match again = Match.load(shell, Match.CHECKERS);
        assertNotNull(again);
        assertEquals(now, again.b.key());
    }

    /** From the menu into the School, a higher grade, the Russian page, a game, and a first answer. */
    @Test
    public void theSchoolWorksByTouch() {
        launch(1, 1);
        frames(60);
        tap(868, 634);
        assertEquals(Shell.SCHOOL, shell.screen);
        frames(60);
        tap(216, 148);
        assertEquals(1, shell.grade[0]);
        tap(368, 46);
        assertEquals(1, shell.screens.school.page);
        frames(60);
        // the list can be pulled up and down
        touch(MotionEvent.ACTION_DOWN, 1, 0, new float[][]{{600, 900}});
        for (int k = 1; k < 12; k++) {
            touch(MotionEvent.ACTION_MOVE, 1, 0, new float[][]{{600, 900 - k * 40}});
            frames(1);
        }
        touch(MotionEvent.ACTION_UP, 1, 0, new float[][]{{600, 460}});
        frames(5);
        assertTrue("scrolled", shell.screens.school.scroll > 100);
        assertEquals("pulling does not start a game", Shell.SCHOOL, shell.screen);
        shell.screens.school.scroll = 0;
        tap(721, 46);
        tap(368, 46);
        frames(60);
        tap(154, 280);
        assertEquals(Shell.INTRO, shell.screen);
        assertEquals(Games.RUSSIAN, shell.gameId);
        frames(40);
        tap(120, 640);
        assertEquals(Shell.PLAY, shell.screen);
        // three seconds to count down, five and a half for the first word
        frames(620);
        Lesson g = (Lesson) shell.game;
        assertEquals(1, g.grade[0]);
        assertTrue("somebody has answered by now", g.right[0] + g.wrong[0] + g.right[1] + g.wrong[1] > 0);
        app.get().onBackPressed();
        assertTrue(shell.paused);
        // five games in a row on the page for the third grade
        shell.go(Shell.SCHOOL);
        frames(60);
        tap(721, 46);
        assertEquals(2, shell.screens.school.page);
        frames(60);
        tap(1129, 142);
        assertEquals(Shell.INTRO, shell.screen);
        assertTrue(shell.party && shell.third);
        assertEquals(5, shell.list.length);
        frames(40);
        tap(120, 640);
        assertEquals(Shell.PLAY, shell.screen);
        assertEquals(2, ((Lesson) shell.game).grade[0]);
        app.pause().stop().destroy();
    }

    /** A controller as Android reports it: stick and trigger as axes, buttons and cross as keys. */
    @Test
    public void aControllerSteersTheRealApp() {
        launch(1, 3);
        shell.startBig(Games.COUNT + 2);
        frames(260);
        BigGame g = (BigGame) shell.game;
        stick(0.1f, -1, 0, 1);
        frames(2);
        assertTrue(g.sy[0] < -0.8f);
        assertTrue("trigger", g.a[0]);
        stick(0, 0, 0, 0);
        frames(2);
        assertEquals(0, g.sy[0], 0);
        assertFalse(g.a[0]);
        key(KeyEvent.KEYCODE_DPAD_LEFT, true);
        key(KeyEvent.KEYCODE_BUTTON_B, true);
        frames(2);
        assertEquals(-1, g.sx[0], 0);
        assertTrue(g.b[0]);
        assertFalse("B is not Back", app.get().isFinishing());
        shell.pads.gone(9);
        assertTrue("switched off: pause", shell.paused);
        assertFalse(g.b[0]);
        app.pause().stop().destroy();
    }

    /** Menu, settings, Russian, music, wardrobe and back again, all with real taps. */
    @Test
    public void menusWorkByTouch() {
        launch(2, 2);
        frames(60);
        tap(shell.W - 62, 62);
        assertEquals(Shell.SETTINGS, shell.screen);
        frames(40);
        tap(560, 146);
        assertTrue(Tr.ru);
        tap(700, 210);
        assertEquals(0, Sfx.choice);
        tap(250, 212);
        assertEquals("music slider", 0, Sfx.musicVol);
        tap(700, 210);
        app.get().onBackPressed();
        assertEquals(Shell.MENU, shell.screen);
        frames(40);
        tap(1300, 636);
        assertEquals(Shell.WARDROBE, shell.screen);
        frames(40);
        assertEquals(Look.FOX, Look.of[0].animal);
        tap(760, 182);
        assertEquals("another animal", Look.CAT, Look.of[0].animal);
        assertEquals(Look.of[0].pack(), RuntimeEnvironment.getApplication().getSharedPreferences("elbowroom", Context.MODE_PRIVATE).getInt("style0", -1));
        app.get().onBackPressed();
        assertEquals(Shell.MENU, shell.screen);
        frames(40);
        tap(140, 636);
        assertEquals(Shell.GRID, shell.screen);
        frames(40);
        assertNotNull("previews are in the app", app.get().preview(63));
        tap(170, 200);
        assertEquals(Shell.INTRO, shell.screen);
        assertEquals(0, shell.gameId);
        shell.go(Shell.MENU);
        frames(40);
        tap(358, 628);
        assertEquals(Shell.ARENA, shell.screen);
        frames(40);
        for (int id = Games.COUNT; id < Games.ALL; id++) assertNotNull("posters are in the app", app.get().preview(id));
        for (int id = Games.LEARN; id < Games.END; id++) {
            Tr.ru = !Tr.ru;
            assertNotNull("pictures of the school are in the app", app.get().preview(id));
            Tr.ru = !Tr.ru;
            assertNotNull(app.get().preview(id));
        }
        // the third poster on the shelf, then START
        tap(533, 557);
        frames(10);
        tap(720, 668);
        assertEquals(Shell.PLAY, shell.screen);
        assertEquals(Games.COUNT + 2, shell.gameId);
        frames(260);
        // the pause key in the middle, for two people
        tap(720, 360);
        assertTrue(shell.paused);
        Tr.ru = false;
        app.pause().stop().destroy();
    }

    @Test
    public void aWholePartyReachesThePodium() {
        launch(1, 3);
        shell.roundsAt = 0;
        shell.startParty();
        for (int guard = 0; guard < 40000 && shell.screen != Shell.PODIUM; guard++) {
            if (shell.screen == Shell.INTRO || shell.screen == Shell.RESULT) {
                frames(60);
                float[][] at = {{shell.screen == Shell.INTRO ? 300 : PW / 2f, 668 * 1.5f}};
                touch(MotionEvent.ACTION_DOWN, 1, 0, at);
                touch(MotionEvent.ACTION_UP, 1, 0, at);
                frames(1);
            } else shell.frame(1 / 60f);
        }
        assertEquals(Shell.PODIUM, shell.screen);
        assertEquals(4, shell.round - 1);
        frames(120);
        app.get().onBackPressed();
        assertEquals(Shell.MENU, shell.screen);
        app.get().onBackPressed();
        assertTrue(app.get().isFinishing());
    }
}
