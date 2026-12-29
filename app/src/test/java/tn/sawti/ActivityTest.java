package tn.sawti;

import static org.junit.Assert.*;

import android.content.Intent;
import android.view.View;
import android.widget.Button;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "fr-rFR-w360dp-h780dp")
public class ActivityTest {
  private ActivityController<Main> screen;
  private Main main;

  @Before
  public void open() {
    screen = Robolectric.buildActivity(Main.class).setup();
    main = screen.get();
  }

  @After
  public void close() {
    screen.pause().stop().destroy();
  }

  @Test
  public void interruptedDraftSurvivesRotation() {
    main.draft.setText("نحب نحكي");
    main.quick("إي");
    main.quick("لا");
    screen.recreate();
    main = screen.get();
    main.back();
    assertEquals("نحب نحكي", main.message());
  }

  @Test
  public void categoryAndSelectionSurviveRotation() {
    main.show(3);
    screen.recreate();
    main = screen.get();
    assertEquals(3, main.page);
  }

  @Test
  public void storageReopensAndKeepsTextAndFavorites() {
    String text = "نمشي للبحر";
    assertTrue(main.library.put(null, text, 1));
    main.library.toggle(text);
    main.library.setSimple(true);
    screen.recreate();
    main = screen.get();
    assertTrue(main.simple);
    assertTrue(main.library.favorites().contains(text));
    assertTrue(main.library.category(1).contains(text));
    main.library.delete(text);
    assertFalse(new Library(new AndroidStore(main)).personal(text));
  }

  @Test
  public void rtlAndSuggestionPreview() {
    assertEquals(View.LAYOUT_DIRECTION_RTL, main.root.getLayoutDirection());
    main.draft.setText("نحب");
    assertEquals(4, main.list.getChildCount());
    Button choice = (Button) main.list.getChildAt(0);
    String text = choice.getText().toString();
    choice.performClick();
    assertEquals(text, main.message());
    assertEquals(-1, main.page);
  }

  @Test
  public void clearIsReversibleAndPreservesSpaces() {
    main.draft.setText("نحب ");
    main.preview("");
    main.back();
    assertEquals("نحب ", main.draft.getText().toString());
  }

  @Test
  public void malformedPickerResultPreservesBinding() {
    main.pending = "إي";
    main.library.link("إي", "content://previous");
    main.onActivityResult(8, Main.RESULT_OK, new Intent());
    assertNull(main.pending);
    assertEquals("content://previous", main.library.clip("إي"));
  }

  @Test
  public void cancelledPickerDoesNotLeavePendingLink() {
    main.pending = "لا";
    main.onActivityResult(8, Main.RESULT_CANCELED, null);
    assertNull(main.pending);
    assertNull(main.library.clip("لا"));
  }

  @Test
  public void compactViewportCanScrollToLastAction() {
    int width = View.MeasureSpec.makeMeasureSpec(main.dp(360), View.MeasureSpec.EXACTLY);
    int height = View.MeasureSpec.makeMeasureSpec(main.dp(280), View.MeasureSpec.EXACTLY);
    main.root.measure(width, height);
    main.root.layout(0, 0, main.dp(360), main.dp(280));
    assertTrue(main.scroll.getHeight() >= main.dp(48));
    assertTrue(main.scroll.canScrollVertically(1));
    assertTrue(main.root.getChildAt(0).getHeight() >= main.dp(48));
  }

  @Test
  public void quickReplyAtZeroVolumeKeepsTextAndWarns() {
    android.media.AudioManager audio = main.getSystemService(android.media.AudioManager.class);
    audio.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, 0, 0);
    main.quick(Main.HELP);
    assertEquals(Main.HELP, main.message());
    assertEquals(main.getString(R.string.muted), main.status.getText().toString());
  }

  @Test
  public void recordingNeedsExplicitConfirmation() {
    main.pending = "إي";
    Intent data = new Intent().setData(android.net.Uri.parse("content://provider/recording"));
    main.onActivityResult(8, Main.RESULT_OK, data);
    assertNull(main.library.clip("إي"));
    android.app.AlertDialog prompt =
        org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
    assertTrue(prompt.isShowing());
    prompt.getButton(android.app.AlertDialog.BUTTON_NEGATIVE).performClick();
    assertNull(main.library.clip("إي"));
  }
}
