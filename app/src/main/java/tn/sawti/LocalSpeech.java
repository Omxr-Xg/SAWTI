package tn.sawti;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.*;
import android.net.Uri;
import android.os.*;
import android.speech.tts.*;
import java.io.IOException;
import java.util.Set;
import java.util.concurrent.*;
import java.util.function.Consumer;

/** UI thread owns the player. File providers may block, so open descriptors off-thread. */
final class LocalSpeech {
  private final Context context;
  private final Consumer<String> status;
  private final Playback state = new Playback();
  private final Handler ui = new Handler(Looper.getMainLooper());
  private final ExecutorService files = Executors.newFixedThreadPool(2);
  private final TextToSpeech tts;
  private MediaPlayer player;
  private ToneGenerator signal;
  private String text, clip;
  private boolean ready, closed, initialized;
  private Runnable deadline;

  LocalSpeech(Context context, Consumer<String> status) {
    this.context = context.getApplicationContext();
    this.status = status;
    tts = new TextToSpeech(this.context, result -> ui.post(() -> init(result)));
  }

  private void init(int result) {
    if (closed) return;
    initialized = true;
    if (result == TextToSpeech.SUCCESS) {
      tts.setOnUtteranceProgressListener(
          new UtteranceProgressListener() {
            public void onStart(String id) {
              event(id, 0);
            }

            public void onDone(String id) {
              event(id, 1);
            }

            public void onError(String id) {
              event(id, 2);
            }

            private void event(String id, int event) {
              ui.post(
                  () -> {
                    if (closed || !Long.toString(state.token()).equals(id)) return;
                    if (event == 0) {
                      cancelDeadline();
                      status.accept("نحكي…");
                    } else if (event == 1) finish();
                    else fail(state.token());
                  });
            }
          });
      Set<Voice> voices = tts.getVoices();
      Voice best = null;
      if (voices != null)
        for (Voice v : voices) {
          if (v.isNetworkConnectionRequired() || !"ar".equals(v.getLocale().getLanguage()))
            continue;
          if (v.getFeatures() != null
              && v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) continue;
          best = v;
          if ("TN".equals(v.getLocale().getCountry())) break;
        }
      ready = best != null && tts.setVoice(best) == TextToSpeech.SUCCESS;
    }
    // A tap during startup owns the current request only until Stop or a new choice.
    if (state.step() == Playback.Step.SPEECH) {
      cancelDeadline();
      attempt();
      return;
    }
    if (state.token() == 0)
      status.accept(ready ? "صوت عربي محلّي" : "ما فماش صوت عربي محلّي، زيد تسجيل");
  }

  void speak(String message, String uri, boolean help) {
    stop();
    text = message;
    clip = uri;
    state.begin(uri != null, help);
    attempt();
  }

  private void attempt() {
    long token = state.token();
    switch (state.step()) {
      case RECORDING:
        status.accept("نحضّر في التسجيل…");
        timeout(token);
        Uri source = Uri.parse(clip);
        files.execute(() -> open(token, source));
        break;
      case SPEECH:
        if (!initialized && !Main.HELP.equals(text)) {
          status.accept("نحضّر في الصوت…");
          timeout(token);
          return;
        }
        if (!ready || text.length() > TextToSpeech.getMaxSpeechInputLength()) {
          fail(token);
          return;
        }
        status.accept(clip == null ? "نحضّر في الصوت…" : "التسجيل ما خدمش، نجرّب الصوت المحلّي");
        timeout(token);
        if (tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, Long.toString(token))
            == TextToSpeech.ERROR) fail(token);
        break;
      case SIGNAL:
        try {
          signal = new ToneGenerator(AudioManager.STREAM_MUSIC, 90);
          if (!signal.startTone(ToneGenerator.TONE_PROP_BEEP2, 800)) {
            fail(token);
            return;
          }
        } catch (RuntimeException unavailable) {
          fail(token);
          return;
        }
        status.accept("تنبيه فقط، ورّي الجملة وتثبّت من الصوت");
        ui.postDelayed(
            () -> {
              if (token == state.token()) {
                state.stop();
                release();
              }
            },
            1000);
        break;
      case FAILED:
        status.accept("الصوت ما خدمش، ورّي الجملة");
        break;
      default:
        break;
    }
  }

  private void open(long token, Uri uri) {
    try {
      AssetFileDescriptor fd = context.getContentResolver().openAssetFileDescriptor(uri, "r");
      if (fd == null) ui.post(() -> fail(token));
      else ui.post(() -> prepare(token, fd));
    } catch (IOException | RuntimeException ex) {
      ui.post(() -> fail(token));
    }
  }

  private void prepare(long token, AssetFileDescriptor fd) {
    try (AssetFileDescriptor source = fd) {
      if (token != state.token()) return;
      player = new MediaPlayer();
      player.setAudioAttributes(
          new AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_MEDIA)
              .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
              .build());
      player.setOnPreparedListener(
          p -> {
            if (token != state.token()) return;
            try {
              p.start();
              cancelDeadline();
              status.accept("تسجيل شخصي");
            } catch (IllegalStateException e) {
              fail(token);
            }
          });
      player.setOnErrorListener(
          (p, a, b) -> {
            fail(token);
            return true;
          });
      player.setOnCompletionListener(
          p -> {
            if (token == state.token()) finish();
          });
      player.setDataSource(source);
      player.prepareAsync();
    } catch (IOException | RuntimeException ex) {
      fail(token);
    }
  }

  private void timeout(long token) {
    deadline = () -> fail(token);
    ui.postDelayed(deadline, 3000);
  }

  private void cancelDeadline() {
    if (deadline != null) ui.removeCallbacks(deadline);
    deadline = null;
  }

  private void fail(long token) {
    if (token != state.token()) return;
    state.failed(token);
    release();
    attempt();
  }

  private void release() {
    cancelDeadline();
    if (initialized) tts.stop();
    if (player != null) {
      player.release();
      player = null;
    }
    if (signal != null) {
      signal.release();
      signal = null;
    }
  }

  private void finish() {
    state.stop();
    release();
    status.accept("كمّلت");
  }

  boolean active() {
    return state.step() == Playback.Step.RECORDING || state.step() == Playback.Step.SPEECH;
  }

  void stop() {
    boolean active = state.step() != Playback.Step.IDLE;
    state.stop();
    if (active) {
      release();
      status.accept("توقّف الصوت");
    }
  }

  void close() {
    closed = true;
    stop();
    files.shutdownNow();
    tts.shutdown();
  }
}
