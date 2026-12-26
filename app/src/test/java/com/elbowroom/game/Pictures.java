package com.elbowroom.game;

import android.graphics.Bitmap;

import org.junit.Assume;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.File;
import java.io.FileOutputStream;

/**
 * Not a test: makes the preview pictures for the list of games. Run it with -Dpictures=FOLDER and
 * turn the results into 400 x 200 WebP files in assets/thumb (800 x 400 for the full-size games).
 * With -Dru=true -Dfrom=75 it makes those of the School in Russian, for assets/thumb/ru.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 26)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Pictures {
    @Test
    public void draw() throws Exception {
        String out = System.getProperty("pictures");
        Assume.assumeNotNull(out);
        Art.init(RuntimeEnvironment.getApplication().getAssets());
        for (int i = 0; i < 4; i++) Look.apply(i);
        Tr.ru = Boolean.getBoolean("ru");
        Art.fine = true;
        for (int id = Integer.getInteger("from", 0); id < Integer.getInteger("to", Games.END); id++) {
            Bitmap b = id >= Games.LEARN ? Screens.lessonPicture(id, 0.9f) : id < Games.COUNT ? Screens.picture(id, 1440, 0.6f) : Screens.bigPicture(id, 1440, 0.9f);
            FileOutputStream f = new FileOutputStream(new File(out, (Tr.ru ? "ru" : "") + id + ".png"));
            b.compress(Bitmap.CompressFormat.PNG, 100, f);
            f.close();
        }
    }
}
