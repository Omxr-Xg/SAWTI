package tn.sawti;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.*;
import android.os.*;
import java.util.Arrays;
import java.util.function.Consumer;

/** One foreground session. No files, recording buffers or callbacks survive a stop. */
final class MicInput implements ScanPanel.SwitchInput {
  private final Handler ui = new Handler(Looper.getMainLooper());
  private final Context context;
  private final Consumer<SoundSwitch.Event> listener;
  private volatile boolean closed, blocked;
  private volatile int generation;
  private final SoundSwitch detector = new SoundSwitch();

  MicInput(Context context, Consumer<SoundSwitch.Event> listener) {
    this.context = context;
    this.listener = listener;
  }

  public void start() {
    new Thread(this::read, "Sawti switch").start();
  }

  public void block(boolean value) {
    blocked = value;
    generation++;
  }

  public void close() {
    closed = true;
    generation++;
  }

  private void send(SoundSwitch.Event e, int version, long time) {
    ui.post(
        () -> {
          if (closed) return;
          if (e != SoundSwitch.Event.RETRY
              && e != SoundSwitch.Event.TOO_NOISY
              && (blocked || generation != version)) return;
          if (e == SoundSwitch.Event.PRESS && SystemClock.elapsedRealtime() - time > 250) return;
          listener.accept(e);
        });
  }

  private void read() {
    AudioRecord audio = null;
    short[] frame = new short[SoundSwitch.SIZE];
    int version = generation;
    try {
      if (closed) return;
      if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
          != PackageManager.PERMISSION_GRANTED) throw new SecurityException();
      int size =
          AudioRecord.getMinBufferSize(
              SoundSwitch.RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
      if (size <= 0) throw new IllegalStateException();
      audio =
          new AudioRecord(
              MediaRecorder.AudioSource.VOICE_RECOGNITION,
              SoundSwitch.RATE,
              AudioFormat.CHANNEL_IN_MONO,
              AudioFormat.ENCODING_PCM_16BIT,
              Math.max(size, SoundSwitch.SIZE * 8));
      if (closed) return;
      audio.startRecording();
      if (audio.getRecordingState() != AudioRecord.RECORDSTATE_RECORDING)
        throw new IllegalStateException();
      while (!closed) {
        int n = audio.read(frame, 0, frame.length, AudioRecord.READ_BLOCKING);
        if (n != frame.length) throw new IllegalStateException();
        if (blocked || version != generation) {
          detector.inhibit();
          version = generation;
          continue;
        }
        SoundSwitch.Event e = detector.feed(frame);
        if (e != SoundSwitch.Event.NONE) send(e, version, SystemClock.elapsedRealtime());
        if (e == SoundSwitch.Event.RETRY || e == SoundSwitch.Event.TOO_NOISY) break;
      }
    } catch (RuntimeException error) {
      ui.post(
          () -> {
            if (!closed) listener.accept(SoundSwitch.Event.RETRY);
          });
    } finally {
      Arrays.fill(frame, (short) 0);
      if (audio != null) audio.release();
    }
  }
}
