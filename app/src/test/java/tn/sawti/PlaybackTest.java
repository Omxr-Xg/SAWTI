package tn.sawti;

import static org.junit.Assert.*;
import static tn.sawti.Playback.Step.*;

import org.junit.Test;

public class PlaybackTest {
  @Test
  public void helpTriesSpeechThenSignalOnlyOnce() {
    Playback p = new Playback();
    p.begin(true, true);
    assertEquals(RECORDING, p.step());
    long old = p.token();
    p.failed(old);
    assertEquals(SPEECH, p.step());
    p.failed(old);
    assertEquals(SPEECH, p.step());
    p.failed(p.token());
    assertEquals(SIGNAL, p.step());
    p.failed(p.token());
    assertEquals(FAILED, p.step());
  }

  @Test
  public void normalPhraseNeverSignals() {
    Playback p = new Playback();
    p.begin(false, false);
    assertEquals(SPEECH, p.step());
    p.failed(p.token());
    assertEquals(FAILED, p.step());
  }

  @Test
  public void interruptionInvalidatesLateErrors() {
    Playback p = new Playback();
    p.begin(true, true);
    long first = p.token();
    p.begin(false, false);
    p.failed(first);
    assertEquals(SPEECH, p.step());
    long second = p.token();
    p.stop();
    p.failed(second);
    assertEquals(IDLE, p.step());
  }
}
