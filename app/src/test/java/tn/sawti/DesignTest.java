package tn.sawti;

import static org.junit.Assert.*;

import android.graphics.*;
import android.view.View;
import android.widget.*;
import java.io.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "fr-rFR-w360dp-h780dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class DesignTest {
  @Test
  public void renderHome() throws IOException {
    try (org.robolectric.android.controller.ActivityController<Main> screen =
        Robolectric.buildActivity(Main.class).setup()) {
      Main main = screen.get();
      main.preview("نحب نشرب شوية ماء");
      main.status.setText("صوت عربي محلّي");
      int w = main.dp(360), h = main.dp(780);
      main.root.measure(
          View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
          View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
      main.root.layout(0, 0, w, h);
      assertEquals(3, main.fast.getChildCount());
      assertTrue(main.fast.getChildAt(0).getLeft() > main.fast.getChildAt(2).getLeft());
      assertTrue(main.keys.getWidth() >= main.dp(48));
      // Produce a long screenshot by laying out the full scrollable content.
      h += main.scroll.getChildAt(0).getHeight() - main.scroll.getHeight();
      main.root.measure(
          View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
          View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
      main.root.layout(0, 0, w, h);
      File folder = new File("build/reports/sigma");
      folder.mkdirs();
      Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
      main.root.draw(new Canvas(bitmap));
      try (FileOutputStream file = new FileOutputStream(new File(folder, "accueil.png"))) {
        assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, file));
      }
    }
  }

  @Test
  public void renderScan() throws IOException {
    try (org.robolectric.android.controller.ActivityController<Main> screen =
        Robolectric.buildActivity(Main.class).setup()) {
      Main main = screen.get();
      main.openScan();
      View view = ((android.view.ViewGroup) main.findViewById(android.R.id.content)).getChildAt(0);
      int w = main.dp(360), h = main.dp(780);
      view.measure(
          View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
          View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
      view.layout(0, 0, w, h);
      assertTrue(main.scan != null);
      Bitmap bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
      view.draw(new Canvas(bitmap));
      File folder = new File("build/reports/sigma");
      folder.mkdirs();
      try (FileOutputStream file = new FileOutputStream(new File(folder, "scan.png"))) {
        assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, file));
      }
    }
  }
}
