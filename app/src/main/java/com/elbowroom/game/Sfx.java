package com.elbowroom.game;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.PlaybackParams;
import android.media.SoundPool;
import android.net.Uri;
import android.os.SystemClock;
import android.os.Vibrator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Sound effects and music. Effects are short recordings played through SoundPool; music is one
 * looping track at a time with soft fades. Safe to call before (or without) {@link #start}.
 */
public final class Sfx {
    private Sfx() {}

    public static final int TAP = 0, POP = 1, BOING = 2, COIN = 3, HIT = 4, LOSE = 5, WIN = 6, TICK = 7, HONK = 8, SPLASH = 9, WHOOSH = 10, BOOM = 11, MOO = 12, DRUM = 13,
            HAT = 14, BUZZ = 15, CHOMP = 16, SQUEAK = 17, BELL = 18, CRASH = 19, CHOP = 20, N0 = 21, N1 = 22, N2 = 23, N3 = 24, COUNT = 25, GO = 26, FANFARE = 27,
            APPLAUSE = 28, UI = 29, OPEN = 30, JUMP = 31, LAND = 32, ZAP = 33, POWER = 34, CARD = 35, METAL = 36, ARROW = 37, SLIDE = 38, DOOR = 39, BUBBLE = 40, MEOW = 41,
            BAA = 42, BARK = 43, RIBBIT = 44, CAW = 45, BURP = 46, QUACK = 47, CLUCK = 48, WHISTLE = 49, TILL = 50, ROLL = 51, HURRY = 52, GONG = 53, ENGINE = 54, STEP = 55,
            VOICE = 56, SHOT = 60, SHOTGUN = 61, LASER = 62, ROCKET = 63, GROWL = 64, ROAR = 65, HEAL = 66, RELOAD = 67, DRIFT = 68, SLASH = 69, EMP = 70, PUNCH = 71, SWORD = 72, DIG = 73, BALL = 74, CROWD = 75, PLANE = 76, BUILD = 77, MAGIC = 78, CHEST = 79, LEVELUP = 80;
    static final String[] FILE = {"tap", "pop", "boing", "coin", "hit", "lose", "win", "tick", "honk", "splash", "whoosh", "boom", "moo", "drum", "hat", "buzz", "chomp",
            "squeak", "bell", "crash", "chop", "note0", "note1", "note2", "note3", "count", "go", "fanfare", "applause", "ui", "open", "jump", "land", "zap", "power", "card",
            "metal", "arrow", "slide", "door", "bubble", "meow", "baa", "bark", "ribbit", "caw", "burp", "quack", "cluck", "whistle", "till", "roll", "hurry", "gong",
            "engine", "step", "voice0", "voice1", "voice2", "voice3", "shot", "shotgun", "laser", "rocket", "growl", "roar", "heal",
            "reload", "drift", "slash", "emp", "punch", "sword", "dig", "ball", "crowd", "plane", "build", "magic", "chest", "levelup"};

    /** Music, in the order of the settings screen. */
    public static final String[] TRACK = {"elbow_room", "table_tornado", "goose_on_the_loose", "midnight_arcade", "boss_on_the_table", "snow_day", "lounge_lizard", "surf_crab",
            "ghost_elevator", "disco_octopus", "samba_de_moss", "dust_and_donuts", "korobeiniki", "mountain_king", "can_can", "turkish_march", "shchedryk", "new_year",
            "nightfall", "neon_mile", "black_lab", "star_hunters",
            "lanterns", "mine_cart", "stadium", "sky_aces", "last_gate",
            "pixel_duel", "paper_carnival", "cable_town", "crown_of_static", "firefly_square", "coupon_king", "hero_in_socks"};
    public static final String[] TRACK_NAME = {"Oisha Room", "Table Tornado", "Goose on the Loose", "Midnight Arcade", "Boss on the Table", "Snow Day", "Lounge Lizard",
            "Surf Crab", "Ghost Elevator", "Disco Octopus", "Samba de Moss", "Dust and Donuts", "Korobeiniki", "Mountain King", "Can-Can", "Turkish March", "Shchedryk",
            "New Year", "Nightfall", "Neon Mile", "Black Lab", "Star Hunters", "Lanterns", "Mine Cart", "Stadium", "Sky Aces", "Last Gate",
            "Pixel Duel", "Paper Carnival", "Cable Town", "Crown of Static", "Firefly Square", "Coupon King", "Hero in Socks"};
    public static final int THEME = 0, TORNADO = 1, GOOSE = 2, ARCADE = 3, BOSS = 4, SNOWDAY = 5, LOUNGE = 6, SURF = 7, GHOST = 8, DISCO = 9, SAMBA = 10, WESTERN = 11,
            KOROBEINIKI = 12, MOUNTAIN = 13, CANCAN = 14, TURKISH = 15, SHCHEDRYK = 16, NEWYEAR = 17, NIGHT = 18, NEON = 19, LAB = 20, STARS = 21, CRYPT = 22, MINE_CART = 23, STADIUM = 24, SKY = 25, SIEGE = 26,
            DUEL = 27, CARNIVAL = 28, CABLE = 29, CROWN = 30, FIREFLY = 31, COUPON = 32, HERO = 33;

    /** What the player picked: AUTO lets every game choose its own tune. */
    public static final int AUTO = -1, MINE = 100;
    public static int choice = AUTO;
    /** Volumes, 0 to 10. */
    public static int musicVol = 6, soundVol = 9;
    public static boolean buzz = true;
    /** The player's own songs, as content addresses. */
    public static final List<String> mine = new ArrayList<>();

    private static Context app;
    private static volatile SoundPool pool;
    private static final int[] ids = new int[FILE.length];
    private static final boolean[] ready = new boolean[FILE.length];
    private static final long[] lastAt = new long[FILE.length];
    private static final Random rnd = new Random();
    private static Vibrator vib;

    public static void start(Context context) {
        if (pool != null) return;
        app = context.getApplicationContext();
        vib = (Vibrator) app.getSystemService(Context.VIBRATOR_SERVICE);
        final SoundPool p = new SoundPool.Builder().setMaxStreams(12).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
        p.setOnLoadCompleteListener(new SoundPool.OnLoadCompleteListener() {
            @Override
            public void onLoadComplete(SoundPool sp, int id, int status) {
                if (status != 0 || sp != pool) return;
                synchronized (ids) {
                    for (int i = 0; i < ids.length; i++) if (ids[i] == id) ready[i] = true;
                }
            }
        });
        pool = p;
        Thread th = new Thread("sounds") {
            @Override
            public void run() {
                for (int i = 0; i < FILE.length && pool == p; i++) {
                    try {
                        AssetFileDescriptor f = app.getAssets().openFd("fx/" + FILE[i] + ".ogg");
                        // The lock keeps the "loaded" callback from overtaking this assignment.
                        synchronized (ids) {
                            ids[i] = p.load(f, 1);
                        }
                        f.close();
                    } catch (Exception e) {
                        // One silent effect is no reason to stop the game.
                    }
                }
            }
        };
        th.setPriority(Thread.MIN_PRIORITY);
        th.start();
    }

    public static void stop() {
        SoundPool p = pool;
        pool = null;
        for (int i = 0; i < ready.length; i++) ready[i] = false;
        if (p != null) p.release();
        close();
        playing = NOTHING;
    }

    public static void pause() {
        if (pool != null) pool.autoPause();
        held = true;
        try {
            if (mp != null && prepared) mp.pause();
        } catch (IllegalStateException e) {
            close();
        }
    }

    public static void resume() {
        if (pool != null) pool.autoResume();
        held = false;
        try {
            if (mp != null && prepared) mp.start();
        } catch (IllegalStateException e) {
            close();
        }
    }

    public static void play(int id) {
        // A little variation in pitch keeps repeated sounds from turning into a machine gun.
        boolean tuned = id >= N0 && id <= FANFARE || id == TICK || id == WIN;
        play(id, 1, tuned ? 1 : 0.94f + rnd.nextFloat() * 0.13f);
    }

    public static void play(int id, float vol, float rate) {
        SoundPool p = pool;
        if (p == null || soundVol == 0 || !ready[id]) return;
        long now = SystemClock.uptimeMillis();
        if (now - lastAt[id] < 40) return;
        lastAt[id] = now;
        float v = vol * soundVol / 10f;
        p.play(ids[id], v, v, 1, 0, rate);
    }

    /** A happy syllable in the voice of player i. */
    public static void voice(int i) {
        int e = Look.of[i].animal % 8;
        play(VOICE + e % 4, 0.9f, e >= 4 ? 1.18f : 0.98f + rnd.nextFloat() * 0.05f);
    }

    @SuppressWarnings("deprecation")
    public static void vibrate(int ms) {
        try {
            if (buzz && vib != null && vib.hasVibrator()) vib.vibrate(ms);
        } catch (RuntimeException e) {
            // Some phones forbid vibration in battery-saver mode.
        }
    }

    // ---------------------------------------------------------------- music

    private static final int NOTHING = -9;
    private static MediaPlayer mp;
    private static boolean prepared, held, hurry;
    private static int suggestion = THEME, playing = NOTHING, mineAt;
    private static float level, goal = 1, hush;

    /** The music makes room for a voice. */
    static void hush(float seconds) {
        hush = seconds;
    }

    /** Says which tune fits the current screen. The player's own choice, if any, wins. */
    public static void tune(int track) {
        suggestion = track;
    }

    /** The track that should be heard now. */
    static int wanted() {
        if (musicVol == 0) return NOTHING;
        if (choice == MINE && !mine.isEmpty()) return MINE;
        return choice >= 0 && choice < TRACK.length ? choice : suggestion;
    }

    /** Next song of the player's own list. */
    public static void skipMine() {
        if (!mine.isEmpty()) mineAt = (mineAt + 1) % mine.size();
        if (playing == MINE) playing = NOTHING - 1;
    }

    /** Call once per frame: fades, and changes the track in between. */
    public static void tick(float dt) {
        if (app == null || held) return;
        hush -= dt;
        int want = wanted();
        goal = want == playing ? 1 : 0;
        level += Math.max(-dt * 3.5f, Math.min(dt * 1.8f, goal - level));
        if (want != playing && level <= 0.02f) {
            close();
            playing = want;
            if (want != NOTHING) open(want);
        }
        try {
            if (mp != null && prepared) {
                float v = level * musicVol / 10f * (hush > 0 ? 0.3f : 1);
                mp.setVolume(v, v);
            }
        } catch (IllegalStateException e) {
            close();
        }
    }

    private static void close() {
        MediaPlayer m = mp;
        mp = null;
        prepared = false;
        if (m != null) m.release();
    }

    private static void open(final int track) {
        final MediaPlayer m = new MediaPlayer();
        mp = m;
        prepared = false;
        level = 0;
        try {
            m.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
            if (track == MINE) {
                mineAt %= mine.size();
                m.setDataSource(app, Uri.parse(mine.get(mineAt)));
            } else {
                AssetFileDescriptor f = app.getAssets().openFd("music/" + TRACK[track] + ".ogg");
                try {
                    m.setDataSource(f.getFileDescriptor(), f.getStartOffset(), f.getLength());
                } finally {
                    f.close();
                }
                m.setLooping(true);
            }
            m.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer q) {
                    if (q != mp) return;
                    prepared = true;
                    q.setVolume(0, 0);
                    if (!held) q.start();
                    tempo();
                }
            });
            m.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer q) {
                    if (q == mp && track == MINE) skipMine();
                }
            });
            m.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                @Override
                public boolean onError(MediaPlayer q, int what, int extra) {
                    if (q == mp) {
                        close();
                        // A song that cannot be played is skipped; when it was the only one, silence.
                        if (track == MINE && mine.size() > 1) skipMine();
                    }
                    return true;
                }
            });
            m.prepareAsync();
        } catch (Exception e) {
            if (m == mp) close();
        }
    }

    /** Speeds the music up for the last seconds of a game. */
    public static void hurry(boolean on) {
        if (hurry == on) return;
        hurry = on;
        tempo();
    }

    private static void tempo() {
        try {
            if (mp == null || !prepared || held) return;
            float k = hurry ? 1.14f : 1;
            if (hurry || mp.getPlaybackParams().getSpeed() != 1) mp.setPlaybackParams(new PlaybackParams().setSpeed(k).setPitch(hurry ? 1.06f : 1));
        } catch (RuntimeException e) {
            // Not every music chip can change the tempo.
        }
    }
}
