package com.elbowroom.game;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;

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
}
