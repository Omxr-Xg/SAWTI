package tn.sawti;

import static org.junit.Assert.*;

import android.widget.Button;
import java.util.ArrayList;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class DirectSpeechTest {
  public static class Recorder extends Main {
    final ArrayList<String> spoken = new ArrayList<>();

    @Override
    void speak() {
      spoken.add(message());
    }
  }

  private ActivityController<Recorder> screen;
  private Recorder main;

  @Before
  public void open() {
    screen = Robolectric.buildActivity(Recorder.class).setup();
    main = screen.get();
  }

  @After
  public void close() {
    screen.pause().stop().destroy();
  }

  private void tap(Button choice) {
    String expected = choice.getText().toString();
    int count = main.spoken.size();
    assertTrue(choice.performClick());
    assertEquals(count + 1, main.spoken.size());
    assertEquals(expected, main.spoken.get(count));
    assertEquals(expected, main.message());
  }

  @Test
  public void originalPhrasesSpeakOnce() {
    for (int i = 0; i < Hommage.ORIGINALS.size(); i++) {
      main.show(-4);
      Button button = (Button) main.list.getChildAt(i + 1);
      assertEquals(Hommage.ORIGINALS.get(i), button.getText().toString());
      assertTrue(Hommage.original(main.speech.homage.lookup(button.getText().toString())));
      tap(button);
    }
  }

  @Test
  public void phrasesAndFavoritesSpeakOncePerTap() {
    tap((Button) main.list.getChildAt(1));
    tap((Button) main.list.getChildAt(1));
    main.show(6);
    tap((Button) main.list.getChildAt(1));
    main.show(-3);
    tap((Button) main.list.getChildAt(1));
    main.mode.performClick();
    tap((Button) main.list.getChildAt(0));
    assertEquals(5, main.spoken.size());
  }

  @Test
  public void suggestionsSpeakOnlyOnSelectionAndBackRestoresDraft() {
    main.draft.setText("نحب");
    assertTrue(main.spoken.isEmpty());
    tap((Button) main.list.getChildAt(0));
    main.back();
    assertEquals("نحب", main.message());
    main.keys.performClick();
    tap((Button) main.predictions.getChildAt(0));
    assertEquals(2, main.spoken.size());
    screen.recreate();
    main = screen.get();
    assertTrue(main.spoken.isEmpty());
  }

  @Test
  public void manualTextRequiresPlay() {
    main.show(1);
    main.back();
    main.draft.setText("سلام");
    assertTrue(main.spoken.isEmpty());
    main.talk.performClick();
    assertEquals(java.util.Collections.singletonList("سلام"), main.spoken);
  }
}
