package tn.sawti;

import static org.junit.Assert.*;
import static tn.sawti.SoundSwitch.Event.*;

import java.util.*;
import org.junit.Test;

public class SoundSwitchTest {
  final SoundSwitch detector = new SoundSwitch();
  final short[] silence = new short[320];
  final short[] vowel = wave(200, 2400);

  short[] wave(double hz, int gain) {
    short[] pcm = new short[320];
    for (int i = 0; i < 320; i++) {
      double phase = 2 * Math.PI * i * hz / 16000;
      pcm[i] = (short) (gain * (Math.sin(phase) + 0.25 * Math.sin(2 * phase)));
    }
    return pcm;
  }

  void feed(int frames, short[] data) {
    for (int i = 0; i < frames; i++) assertEquals(NONE, detector.feed(data));
  }

  void calibrate() {
    feed(99, silence);
    assertEquals(SAMPLE, detector.feed(silence));
    feed(7, vowel);
    assertEquals(READY, detector.feed(vowel));
    feed(40, silence);
  }

  @Test
  public void quietPeriodAndTwoSeparateSounds() {
    calibrate();
    feed(7, vowel);
    assertEquals(PRESS, detector.feed(vowel));
    feed(65, vowel);
    feed(15, silence);
    feed(7, wave(210, 1600));
    assertEquals(PRESS, detector.feed(wave(210, 1600)));
  }

  @Test
  public void silenceAndBriefSoundsDoNotPress() {
    calibrate();
    feed(120, silence);
    feed(5, vowel);
    feed(20, silence);
    feed(4, vowel);
  }

  @Test
  public void unrelatedPitchIsRejected() {
    calibrate();
    feed(30, wave(320, 2000));
  }

  @Test
  public void noiseSuspendsDetection() {
    calibrate();
    Random rng = new Random(12);
    for (int n = 0; n < 100; n++) {
      short[] noise = new short[320];
      for (int i = 0; i < noise.length; i++) noise[i] = (short) (rng.nextInt(7000) - 3500);
      assertEquals(n == 99 ? TOO_NOISY : NONE, detector.feed(noise));
    }
  }

  @Test
  public void rejectsLoudRoom() {
    short[] loud = wave(200, 14000);
    feed(99, loud);
    assertEquals(TOO_NOISY, detector.feed(loud));
  }

  @Test
  public void missingSampleTimesOut() {
    feed(99, silence);
    assertEquals(SAMPLE, detector.feed(silence));
    feed(350, silence);
    assertEquals(RETRY, detector.feed(silence));
  }

  @Test
  public void playbackRequiresNewSilence() {
    calibrate();
    detector.inhibit();
    feed(60, vowel);
    feed(15, silence);
    feed(7, vowel);
    assertEquals(PRESS, detector.feed(vowel));
  }
}
