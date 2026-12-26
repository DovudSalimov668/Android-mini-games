package com.elbowroom.game;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;

import java.io.IOException;
import java.io.InputStream;
import java.util.Random;

/**
 * Materials. Three seamless patterns are computed once and rubbed over surfaces in any colour and
 * stretch: a pattern pulled long makes wood, a pinched one stone, veins make cracks or light on water.
 * Meant for pictures that are painted once, not for every frame.
 */
final class Grain {
    private Grain() {}

    static final int DUST = 0, CLOUDS = 1, VEINS = 2;
    private static final int N = 256;
    private static final BitmapShader[] SHADE = new BitmapShader[3];
    private static final Paint P = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private static final Matrix M = new Matrix();
    private static final RectF R = new RectF();

    /** Smooth random numbers on a ring of `cells`, so that the pattern has no seam. */
    private static float smooth(float[] v, int cells, float x, float y) {
        int i = (int) x, j = (int) y, i1 = (i + 1) % cells, j1 = (j + 1) % cells;
        float a = x - i, b = y - j;
        a = a * a * (3 - 2 * a);
        b = b * b * (3 - 2 * b);
        i %= cells;
        j %= cells;
        return (v[i + j * cells] * (1 - a) + v[i1 + j * cells] * a) * (1 - b) + (v[i + j1 * cells] * (1 - a) + v[i1 + j1 * cells] * a) * b;
    }

    private static BitmapShader pattern(int kind) {
        if (SHADE[kind] != null) return SHADE[kind];
        Random r = new Random(40 + kind);
        int[] px = new int[N * N];
        if (kind == DUST) for (int k = 0; k < px.length; k++) px[k] = (int) (Math.pow(r.nextFloat(), 3) * 255) << 24;
        else {
            float[] sum = new float[N * N];
            float amp = 1, all = 0;
            for (int cells = kind == CLOUDS ? 4 : 6; cells <= (kind == CLOUDS ? 64 : 24); cells *= 2) {
                float[] v = new float[cells * cells];
                for (int k = 0; k < v.length; k++) v[k] = r.nextFloat();
                for (int j = 0; j < N; j++) for (int i = 0; i < N; i++) {
                    float q = smooth(v, cells, i * cells / (float) N, j * cells / (float) N);
                    sum[i + j * N] += amp * (kind == CLOUDS ? q : 1 - Math.abs(q * 2 - 1));
                }
                all += amp;
                amp *= 0.55f;
            }
            for (int k = 0; k < px.length; k++) {
                float q = sum[k] / all;
                q = kind == CLOUDS ? (q - 0.38f) * 3.4f : (float) Math.pow(Math.max(0, q - 0.45f) / 0.55f, 3.2f) * 2.2f;
                px[k] = (int) (255 * Math.max(0, Math.min(1, q))) << 24;
            }
        }
        Bitmap b = Bitmap.createBitmap(px, N, N, Bitmap.Config.ARGB_8888);
        return SHADE[kind] = new BitmapShader(b.extractAlpha(), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
    }

    /** Rubs a pattern over a rounded box. sx and sy are the size of one pattern pixel in units, turn its direction in degrees. */
    static void rub(Canvas c, int kind, float l, float t, float r, float b, float rad, float sx, float sy, float turn, int col) {
        BitmapShader s = pattern(kind);
        M.setScale(sx, sy);
        M.postRotate(turn);
        M.postTranslate(l * 0.37f, t * 0.61f);
        s.setLocalMatrix(M);
        P.setShader(s);
        P.setColor(col);
        R.set(l, t, r, b);
        c.drawRoundRect(R, rad, rad, P);
        P.setShader(null);
    }

    static void rub(Canvas c, int kind, float l, float t, float r, float b, float size, int col) {
        rub(c, kind, l, t, r, b, 0, size, size, 0, col);
    }

    // ---------------------------------------------------------------- photographs

    /** Photographed surfaces in grey, one file each in assets/tex; what they show is in CREDITS.md. */
    static final int GRASS = 0, SAND = 1, SNOW = 2, PLANKS = 3, STONE = 4, METAL = 5, CARPET = 6, DIRT = 7, ROCK = 8, LEAVES = 9, ASPHALT = 10;
    static final String[] FILE = {"grass", "sand", "snow", "planks", "stone", "metal", "carpet", "dirt", "rock", "leaves", "asphalt"};
    private static AssetManager assets;
    private static final BitmapShader[][] PHOTO = new BitmapShader[FILE.length][];
    private static final int[] WIDE = new int[FILE.length];

    static void photos(AssetManager a) {
        assets = a;
    }

    /** A photograph as two patterns: where it is darker, and where it is lighter than the middle. */
    private static BitmapShader[] photo(int k) {
        if (PHOTO[k] != null || assets == null) return PHOTO[k];
        PHOTO[k] = new BitmapShader[0];
        try {
            InputStream in = assets.open("tex/" + FILE[k] + ".webp");
            Bitmap b;
            try {
                b = BitmapFactory.decodeStream(in);
            } finally {
                in.close();
            }
            if (b == null) return PHOTO[k];
            int w = b.getWidth(), h = b.getHeight();
            int[] px = new int[w * h], dark = new int[w * h], light = new int[w * h];
            b.getPixels(px, 0, w, 0, 0, w, h);
            b.recycle();
            for (int q = 0; q < px.length; q++) {
                int v = (px[q] >> 8 & 255) - 128;
                dark[q] = Math.min(255, Math.max(0, -v * 2)) << 24;
                light[q] = Math.min(255, Math.max(0, v * 2)) << 24;
            }
            WIDE[k] = w;
            BitmapShader[] r = new BitmapShader[2];
            for (int e = 0; e < 2; e++) r[e] = new BitmapShader(Bitmap.createBitmap(e == 0 ? dark : light, w, h, Bitmap.Config.ARGB_8888).extractAlpha(), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
            PHOTO[k] = r;
        } catch (IOException e) {
            // Without the picture the computed patterns do the work alone.
        }
        return PHOTO[k];
    }

    /** One tile out of a surface that goes on behind its neighbours. */
    static void tile(Canvas c, int k, float l, float t, float s, float size, int dark, int light) {
        still = true;
        lay(c, k, l, t, l + s, t + s, 0, size, dark, light);
        still = false;
    }

    private static boolean still;

    /** Lays the relief of a photograph over a painted surface. size is the width of one tile in units. */
    static void lay(Canvas c, int k, float l, float t, float r, float b, float rad, float size, int dark, int light) {
        BitmapShader[] s = photo(k);
        if (s == null || s.length == 0) return;
        for (int e = 0; e < 2; e++) {
            M.setScale(size / WIDE[k], size / WIDE[k]);
            if (!still) M.postTranslate(l * 0.37f, t * 0.61f);
            s[e].setLocalMatrix(M);
            P.setShader(s[e]);
            P.setColor(e == 0 ? dark : light);
            R.set(l, t, r, b);
            c.drawRoundRect(R, rad, rad, P);
        }
        P.setShader(null);
    }
}
