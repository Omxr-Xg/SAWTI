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
  final Hommage homage;
  private String text, clip;
  private boolean ready, closed, initialized;
  private Runnable deadline;
  private MacLink remote;
  private String pair;
  private java.util.List<String> parts;
  private int position;
  private boolean macFailed;
  private Future<?> generation;

  LocalSpeech(Context context, Consumer<String> status) {
    this.context = context.getApplicationContext();
    this.status = status;
    homage = new Hommage(context);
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
                      status.accept(macFailed ? "نحكي بصوت التليفون" : "نحكي…");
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
      status.accept(
          !homage.clips.isEmpty()
              ? "صوت أمّي · " + homage.clips.size() + " جملة"
              : ready ? "صوت عربي محلّي" : "ما فماش صوت عربي محلّي، زيد تسجيل");
  }

  void speak(String message, String uri, boolean help) {
    stop();
    text = message;
    clip = uri != null ? uri : homage.lookup(message);
    macFailed = false;
    position = 0;
    if (clip == null && !help && PhoneVoice.enabled(context)) {
      parts = MacLink.split(message);
      if (!parts.isEmpty()) clip = "phone";
    }
    pair = clip == null && !help ? MacSettings.get(context) : null;
    if (pair != null) {
      parts = MacLink.split(message);
      if (!parts.isEmpty()) clip = "remote";
    }
    state.begin(clip != null, help);
    attempt();
  }

  private void attempt() {
    long token = state.token();
    switch (state.step()) {
      case RECORDING:
        if ("phone".equals(clip)) {
          status.accept("نحضّر في صوتي على التليفون… " + (position + 1) + "/" + parts.size());
          deadline = () -> fail(token);
          ui.postDelayed(deadline, 120000);
          generation =
              PhoneVoice.speak(
                  context,
                  parts.get(position),
                  audio ->
                      ui.post(
                          () -> {
                            if (token != state.token()) return;
                            generation = null;
                            if (audio == null) {
                              fail(token);
                              return;
                            }
                            cancelDeadline();
                            timeout(token);
                            prepare(token, null, audio);
                          }));
          break;
        }
        if ("remote".equals(clip)) {
          status.accept("الماك يحضّر في الصوت…");
          deadline = () -> fail(token);
          ui.postDelayed(deadline, 45000);
          String settings = pair, phrase = parts.get(position);
          files.execute(
              () -> {
                try {
                  MacLink link = new MacLink(settings);
                  ui.post(
                      () -> {
                        if (token != state.token()) {
                          link.close();
                          return;
                        }
                        remote = link;
                        files.execute(
                            () -> {
                              try {
                                byte[] audio = link.request(phrase);
                                ui.post(
                                    () -> {
                                      if (token != state.token()) return;
                                      cancelDeadline();
                                      timeout(token);
                                      prepare(token, null, audio);
                                    });
                              } catch (Exception ex) {
                                ui.post(() -> fail(token));
                              }
                            });
                      });
                } catch (Exception ex) {
                  ui.post(() -> fail(token));
                }
              });
          break;
        }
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
        status.accept(
            macFailed
                ? "الصوت الشخصي موش متاح، نجرّب صوت التليفون"
                : clip == null ? "نحضّر في الصوت…" : "التسجيل ما خدمش، نجرّب الصوت المحلّي");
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
      AssetFileDescriptor fd =
          "sawti".equals(uri.getScheme())
              ? context
                  .getAssets()
                  .openFd("prive/" + Integer.parseInt(uri.getSchemeSpecificPart()) + ".wav")
              : context.getContentResolver().openAssetFileDescriptor(uri, "r");
      if (fd == null) ui.post(() -> fail(token));
      else ui.post(() -> prepare(token, fd, null));
    } catch (IOException | RuntimeException ex) {
      ui.post(() -> fail(token));
    }
  }

  private void prepare(long token, AssetFileDescriptor fd, byte[] audio) {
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
              status.accept(
                  Hommage.original(clip)
                      ? "تسجيل أصلي"
                      : homage.pending(clip)
                          ? "صوت مولّد · يلزم مراجعة"
                          : audio == null
                              ? "تسجيل شخصي"
                              : "phone".equals(clip)
                                  ? "نحكي بصوتي على التليفون"
                                  : "نحكي بصوتي من الماك");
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
            if (token != state.token()) return;
            if (audio != null && position + 1 < parts.size()) {
              release();
              position++;
              state.begin(true, false);
              attempt();
            } else finish();
          });
      if (audio != null) player.setDataSource(new VoiceReview.Preview(audio));
      else player.setDataSource(source);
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
    if (("remote".equals(clip) || "phone".equals(clip))
        && state.step() == Playback.Step.RECORDING) {
      macFailed = true;
      if (position > 0) text = String.join(" ", parts.subList(position, parts.size()));
    }
    state.failed(token);
    release();
    attempt();
  }

  private void release() {
    if (generation != null) {
      generation.cancel(true);
      generation = null;
    }
    if (remote != null) {
      MacLink old = remote;
      remote = null;
      files.execute(old::close);
    }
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
    PhoneVoice.unload();
    files.shutdown();
    tts.shutdown();
  }
}
