package tn.sawti;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.os.Looper;
import java.time.Duration;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
@LooperMode(LooperMode.Mode.PAUSED)
public class ScanPanelTest {
  private ActivityController<DirectSpeechTest.Recorder> screen;
  private DirectSpeechTest.Recorder main;
  private ScanPanel panel;

  @Before
  public void open() {
    screen = Robolectric.buildActivity(DirectSpeechTest.Recorder.class).setup();
    main = screen.get();
    main.openScan();
    panel = main.scan;
  }

  @After
  public void close() {
    screen.pause().stop().destroy();
  }

  void waitMs(int ms) {
    shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms));
  }

  @Test
  public void cyclesAndPausesWithoutSpeaking() {
    waitMs(2100);
    assertEquals(1, panel.index);
    panel.pause();
    waitMs(4200);
    assertEquals(1, panel.index);
    panel.togglePause();
    waitMs(2100);
    assertEquals(2, panel.index);
    assertTrue(main.spoken.isEmpty());
  }

  @Test
  public void twoSoundsSpeakExactlyOnce() {
    panel.choose(true);
    assertTrue(panel.pending);
    assertTrue(main.spoken.isEmpty());
    panel.choose(true);
    panel.choose(true);
    assertEquals(java.util.Collections.singletonList("إي"), main.spoken);
  }

  @Test
  public void timeoutCancels() {
    panel.choose(true);
    waitMs(5100);
    assertFalse(panel.pending);
    assertEquals(1, panel.index);
    assertTrue(main.spoken.isEmpty());
  }

  @Test
  public void topicThenTouchSpeaks() {
    panel.index = 4;
    panel.choose(true);
    assertEquals(0, panel.page);
    assertTrue(main.spoken.isEmpty());
    panel.choose(false);
    assertEquals(Words.groups[0][0], main.spoken.get(0));
    main.leaveScan();
    assertNull(main.scan);
    assertEquals(Words.groups[0][0], main.message());
  }

  @Test
  public void backgroundNeverRestartsListening() {
    panel.choose(true);
    screen.pause().resume();
    assertTrue(panel.paused);
    assertFalse(panel.pending);
    panel.choose(true);
    waitMs(2500);
    assertTrue(main.spoken.isEmpty());
  }

  static class FakeMic implements ScanPanel.SwitchInput {
    boolean started, closed, blocked;

    public void start() {
      started = true;
    }

    public void close() {
      closed = true;
    }

    public void block(boolean on) {
      blocked = on;
    }
  }

  @Test
  public void pauseClosesSessionAndIgnoresLateAudio() {
    FakeMic mic = new FakeMic();
    panel.startSession(mic);
    assertTrue(mic.started);
    panel.event(SoundSwitch.Event.READY);
    waitMs(400);
    panel.event(SoundSwitch.Event.PRESS);
    assertTrue(panel.pending);
    screen.pause().resume();
    assertTrue(mic.closed);
    panel.togglePause();
    waitMs(400);
    panel.event(SoundSwitch.Event.PRESS);
    assertFalse(panel.pending);
    assertTrue(main.spoken.isEmpty());
  }

  @Test
  public void voiceIsBlockedDuringPlayback() {
    FakeMic mic = new FakeMic();
    panel.startSession(mic);
    panel.event(SoundSwitch.Event.READY);
    waitMs(500);
    panel.event(SoundSwitch.Event.PRESS);
    waitMs(920);
    panel.event(SoundSwitch.Event.PRESS);
    assertTrue(mic.blocked);
    waitMs(1200);
    assertFalse(mic.blocked);
    assertEquals(1, main.spoken.size());
  }

  @Test
  public void refusingPermissionLeavesTouchAvailable() {
    panel.microphone();
    android.app.AlertDialog prompt =
        org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
    prompt.getButton(android.app.AlertDialog.BUTTON_POSITIVE).performClick();
    main.onRequestPermissionsResult(
        ScanPanel.REQUEST,
        new String[] {android.Manifest.permission.RECORD_AUDIO},
        new int[] {android.content.pm.PackageManager.PERMISSION_DENIED});
    assertFalse(panel.calibrating);
    panel.choose(false);
    assertEquals(1, main.spoken.size());
  }
}
