package tn.sawti;

import static org.junit.Assert.*;

import android.content.Context;
import android.net.Uri;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class VoiceTest {
  final Context context = RuntimeEnvironment.getApplication();

  @Test
  public void packagedSamplesMatchLabels() throws Exception {
    Hommage h = new Hommage(context);
    LinkedHashSet<String> expected = new LinkedHashSet<>();
    for (String[] g : Words.groups) Collections.addAll(expected, g);
    Collections.addAll(expected, "إي", "لا", Main.HELP);
    assertEquals(123, expected.size());
    expected.addAll(Hommage.ORIGINALS);
    assertEquals(129, expected.size());
    assertEquals(expected, h.clips.keySet());
    assertEquals(4, h.approved.size());
    assertTrue(h.pending(h.lookup(Main.HELP)));
    assertFalse(h.pending(h.lookup("نحب نحكي معاك")));
    for (String id : h.clips.values()) {
      try (InputStream stream = context.getAssets().open("prive/" + id.substring(6) + ".wav")) {
        assertTrue(VoicePack.valid(VoicePack.bytes(stream, 720044)));
      }
    }
  }

  @Test
  public void rejectedClipDoesNotReturnAfterReopen() {
    Hommage h = new Hommage(context);
    String id = h.lookup("إي");
    context.getSharedPreferences("review09", Context.MODE_PRIVATE).edit().putInt(id, -1).apply();
    assertNull(new Hommage(context).lookup("إي"));
    assertNotNull(h.lookup("لا"));
  }

  @Test
  public void previewEndAndOffsets() {
    VoiceReview.Preview p = new VoiceReview.Preview(new byte[] {2, 4, 6});
    byte[] buffer = new byte[5];
    assertEquals(2, p.readAt(1, buffer, 1, 4));
    assertEquals(4, buffer[1]);
    assertEquals(6, buffer[2]);
    assertEquals(-1, p.readAt(3, buffer, 0, 5));
  }

  @Test
  public void privateFileSurvivesReopenAndLastUnlinkDeletesIt() throws Exception {
    Library l = new Library(new AndroidStore(context));
    String uri = AndroidStore.saveAudio(context, new byte[] {1, 2, 3});
    File f = new File(Uri.parse(uri).getPath());
    assertTrue(f.exists());
    l.link("إي", uri);
    l.link("لا", uri);
    l = new Library(new AndroidStore(context));
    assertEquals(uri, l.clip("إي"));
    l.link("إي", null);
    assertTrue(f.exists());
    l.link("لا", null);
    assertFalse(f.exists());
  }

  @Test
  public void refusesIncompleteArchives() throws Exception {
    ByteArrayOutputStream dest = new ByteArrayOutputStream();
    try (ZipOutputStream out = new ZipOutputStream(dest)) {
      out.putNextEntry(new ZipEntry("001.txt"));
      out.write("إي".getBytes("UTF-8"));
      out.closeEntry();
    }
    assertThrows(
        IOException.class, () -> VoicePack.read(new ByteArrayInputStream(dest.toByteArray())));
    assertFalse(VoicePack.valid(new byte[8000]));
  }

  @Test
  public void longPressIsSilent() {
    try (org.robolectric.android.controller.ActivityController<DirectSpeechTest.Recorder> screen =
        Robolectric.buildActivity(DirectSpeechTest.Recorder.class).setup()) {
      DirectSpeechTest.Recorder main = screen.get();
      assertTrue(main.list.getChildAt(1).performLongClick());
      assertEquals("بدّللي قعدتي", main.message());
      assertTrue(main.spoken.isEmpty());
    }
  }
}
