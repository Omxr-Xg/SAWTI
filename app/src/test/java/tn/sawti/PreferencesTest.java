package tn.sawti;

import static org.junit.Assert.*;

import android.widget.*;
import java.io.IOException;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class PreferencesTest {
  ActivityController<Main> screen;
  Main a;

  @Before
  public void init() {
    screen = Robolectric.buildActivity(Main.class).setup();
    a = screen.get();
  }

  @After
  public void done() {
    screen.pause().stop().destroy();
  }

  @Test
  public void profileIsolationAndRemoval() throws Exception {
    Profiles x = new Profiles("أ", "عسلامة", new byte[640]);
    String id = x.save(a), other = new Profiles("ب", "بربي", new byte[800]).save(a);
    assertNull(Profiles.active(a));
    Profiles.select(a, id);
    assertEquals("أ", Profiles.active(a).name);
    Profiles.select(a, other);
    assertEquals(800, Profiles.active(a).tokens.length);
    Profiles.remove(a, id);
    assertEquals("ب", Profiles.active(a).name);
    Profiles.remove(a, other);
    assertNull(Profiles.active(a));
    assertFalse(Profiles.store(a).contains("v" + other));
  }

  @Test
  public void cacheClearedOnSwitch() throws Exception {
    PhoneVoice.engineThread.submit(() -> PhoneVoice.recent.put("سلام", new byte[8])).get();
    Profiles.select(a, "");
    assertTrue(PhoneVoice.engineThread.submit(() -> PhoneVoice.recent.isEmpty()).get());
  }

  @Test
  public void invalidInputs() throws Exception {
    try {
      new Profiles("صوت", "", new byte[640]);
      fail();
    } catch (IOException ok) {
    }
    try {
      new Profiles("صوت", "نعم", new byte[641]);
      fail();
    } catch (IOException ok) {
    }
    try {
      VoiceEncoder.encode(null, new float[48000]);
      fail();
    } catch (IOException ok) {
    }
  }

  @Test
  public void resample() {
    assertArrayEquals(
        new float[] {0, .5f, 1, 1}, SampleReader.resample(new float[] {0, 1}, 2, 12000), .001f);
  }

  @Test
  public void accessAndVoiceTabs() {
    a.settings.show(false);
    assertTrue(a.settings.dialog.isShowing());
    assertEquals(
        4,
        java.util.stream.IntStream.range(0, a.settings.body.getChildCount())
            .filter(i -> a.settings.body.getChildAt(i) instanceof CheckBox)
            .count());
    a.settings.show(true);
    assertTrue(a.settings.dialog.isShowing());
    assertTrue(((TextView) a.settings.body.getChildAt(0)).getText().toString().contains("تجريبي"));
    a.settings.close();
    assertFalse(a.settings.dialog.isShowing());
  }

  @Test
  public void consentRequired() {
    a.settings.edit(android.net.Uri.parse("content://example/voice"));
    LinearLayout b = a.settings.body;
    b.getChildAt(b.getChildCount() - 1).performClick();
    assertTrue(
        ((TextView) b.getChildAt(b.getChildCount() - 2)).getText().toString().contains("الموافقة"));
    assertNull(a.settings.work);
  }

  @Test
  public void accessibilityPersisted() {
    a.getSharedPreferences("access", 0)
        .edit()
        .putBoolean("big", true)
        .putBoolean("space", true)
        .putBoolean("contrast", true)
        .commit();
    screen.recreate();
    a = screen.get();
    assertTrue(a.big && a.spacious && a.contrast);
    assertEquals(26, a.size(21));
    a.list.removeAllViews();
    a.phrase("صوتي");
    assertTrue(((Button) a.list.getChildAt(0)).getMinHeight() >= a.dp(80));
  }

  @Test
  public void familyReviewKeepsExistingPhrases() {
    a.settings.show(false);
    a.settings.family();
    a.settings.form(null);
    LinearLayout b = a.settings.body;
    ((EditText) b.getChildAt(1)).setText("عيّط لعمر بالله\nنحب تاي\nحلّ الشباك شوية بالله");
    ((CheckBox) b.getChildAt(4)).setChecked(true);
    b.getChildAt(6).performClick();
    assertTrue(a.library.personalPhrases().isEmpty());
    org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog()
        .getButton(android.app.AlertDialog.BUTTON_POSITIVE)
        .performClick();
    org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
    assertEquals(2, a.library.personalPhrases().size());
    assertTrue(a.library.favorites().contains("عيّط لعمر بالله"));
    assertFalse(a.library.personal("نحب تاي"));
  }
}
