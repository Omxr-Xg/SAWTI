package tn.sawti;

import java.util.Arrays;

/** 16 kHz mono PCM, 20 ms frames. A vowel-like switch, not word or speaker recognition. */
final class SoundSwitch {
  static final int RATE = 16000, SIZE = 320;

  enum Event {
    NONE,
    SAMPLE,
    READY,
    PRESS,
    TOO_NOISY,
    RETRY
  }

  private final double[] room = new double[100];
  private final double[] sample = new double[8];
  private final double[] pitch = new double[8];
  private int frames, run, quiet, noisy, refractory;
  private double threshold, frequency;
  private boolean ready, armed;

  // Find the first strong repetition, avoiding octave errors on harmonic vowels.
  private double pitch(short[] pcm) {
    double best = 0;
    int period = 0;
    for (int lag = 40; lag <= 178; lag += 2) {
      double xy = 0, xx = 0, yy = 0;
      for (int i = lag; i < SIZE; i += 2) {
        double a = pcm[i], b = pcm[i - lag];
        xy += a * b;
        xx += a * a;
        yy += b * b;
      }
      double r = xy / Math.sqrt(1 + xx * yy);
      if (r > best + 0.03) {
        best = r;
        period = lag;
      }
    }
    return best >= 0.64 ? (double) RATE / period : 0;
  }

  void inhibit() {
    armed = false;
    quiet = run = noisy = 0;
    refractory = 25;
  }

  Event feed(short[] pcm) {
    double power = 0;
    for (short s : pcm) power += (double) s * s;
    double rms = Math.sqrt(power / SIZE);
    if (frames < room.length) {
      room[frames++] = rms;
      if (frames == room.length) {
        Arrays.sort(room);
        threshold = Math.max(85, room[90] * 2.5);
        return threshold > 5500 ? Event.TOO_NOISY : Event.SAMPLE;
      }
      return Event.NONE;
    }
    if (!ready) {
      if (++frames > 450) return Event.RETRY;
      double hz = rms >= threshold ? pitch(pcm) : 0;
      if (hz == 0) {
        run = 0;
        return Event.NONE;
      }
      pitch[run] = hz;
      sample[run++] = rms;
      if (run < sample.length) return Event.NONE;
      Arrays.sort(sample);
      Arrays.sort(pitch);
      run = 0;
      if (pitch[6] > pitch[1] * 1.4) return Event.NONE;
      frequency = pitch[4];
      threshold = Math.max(threshold, sample[4] * 0.28);
      ready = true;
      inhibit();
      return Event.READY;
    }
    if (refractory > 0) {
      refractory--;
      return Event.NONE;
    }
    if (rms < threshold * 0.75) {
      if (++quiet >= 12) armed = true;
      noisy = run = 0;
      return Event.NONE;
    }
    quiet = 0;
    if (++noisy >= 100) return Event.TOO_NOISY;
    double hz = armed && rms >= threshold ? pitch(pcm) : 0;
    if (hz < frequency * 0.72 || hz > frequency * 1.32) {
      run = 0;
      return Event.NONE;
    }
    if (++run < 8) return Event.NONE;
    inhibit();
    return Event.PRESS;
  }
}
