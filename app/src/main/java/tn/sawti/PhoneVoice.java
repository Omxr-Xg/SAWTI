package tn.sawti;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Build;
import android.view.WindowManager;
import android.widget.ProgressBar;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.*;

final class PhoneVoice {
  static final String[] NAMES = {
    "omnivoice.qint8_per_channel.onnx",
    "omnivoice.qint8_per_channel.onnx_data",
    "audio_tokenizer_decoder_int8.onnx",
    VoiceEncoder.FILE
  };
  static final int[] SIZE = {3951539, 612773952, 84175148, 331241941};
  static final String[] HASH = {
    "f5751767fce63afa5fab6ba61daacab4f55cf57cfb98f007621873be00bde705",
    "983fbe174700f9537ca52dc0b49ea12a8e51c5cf56f01d127cf26d9fa990c365",
    "0d8179a2414ba1e293750bf0cdcc8d5f064621c717883d365410ded8c562e075",
    "854f729b57e56f7a8788956be9f4b639573d46cd706798edca6bfc0e2254e450"
  };
  static final String URL_BASE =
      "https://huggingface.co/hussainak11/omnivoice-mobile-onnx/resolve/4ea769c1a5f0e7e8d5e1602b4a11e60bc08448e4/";
  static final AtomicBoolean loading = new AtomicBoolean();
  static final ExecutorService engineThread = Executors.newSingleThreadExecutor();
  static DerjaEngine engine;
  // Accessed only on engineThread. Keep recent audio until the activity is backgrounded.
  static final Map<String, byte[]> recent =
      new LinkedHashMap<String, byte[]>(8, .75f, true) {
        protected boolean removeEldestEntry(Map.Entry<String, byte[]> entry) {
          return size() > 8;
        }
      };

  static File dir(Context c) {
    return new File(c.getNoBackupFilesDir(), "omni1");
  }

  static boolean ready(Context c) {
    for (int i = 0; i < 3; i++) if (new File(dir(c), NAMES[i]).length() != SIZE[i]) return false;
    return true;
  }

  static boolean enabled(Context c) {
    return c.getSharedPreferences("phone", 0).getBoolean("use", false) && ready(c);
  }

  static void use(Context c, boolean on) {
    c.getSharedPreferences("phone", 0).edit().putBoolean("use", on).apply();
  }

  static Future<?> speak(Context c, String text, Consumer<byte[]> callback) {
    return engineThread.submit(
        () -> {
          try {
            byte[] cached = recent.get(text);
            if (cached == null) {
              if (engine == null) engine = Profiles.engine(c, Profiles.active(c));
              cached = engine.speak(text, 16);
              recent.put(text, cached);
            }
            callback.accept(cached);
          } catch (CancellationException ignored) {
          } catch (Exception | LinkageError | OutOfMemoryError problem) {
            callback.accept(null);
          }
        });
  }

  static void unload() {
    engineThread.execute(
        () -> {
          recent.clear();
          if (engine != null) {
            try {
              engine.close();
            } catch (Exception ignored) {
            }
            engine = null;
          }
        });
  }

  static void menu(Main a) {
    a.stop();
    if (!Arrays.asList(Build.SUPPORTED_ABIS).contains("arm64-v8a")) {
      a.status.setText("يلزم تليفون ARM64");
      return;
    }
    boolean installed = ready(a);
    AlertDialog.Builder b =
        new AlertDialog.Builder(a)
            .setTitle("صوتي بلا ماك · BETA")
            .setMessage(
                installed
                    ? "نولّد صوت للجمل الجديدة على التليفون. ينجم يبطّأ ولا يغلط في النطق."
                    : "تنزيل مرّة واحدة (701 MB) من Hugging Face. خلّي التطبيق محلول على الويفي."
                        + " بعد التنزيل الكلام يبقى على التليفون. النطق ينجم يغلط.\n"
                        + "OmniVoice · CC BY-NC")
            .setNegativeButton("ارجع", null)
            .setPositiveButton(
                installed ? "فعّل" : "نزّل الصوت",
                (d, w) -> {
                  if (installed) {
                    use(a, true);
                    a.status.setText("صوتي جاهز بلا ماك");
                  } else install(a);
                });
    if (installed)
      b.setNeutralButton(
          "وقّف",
          (d, w) -> {
            use(a, false);
            unload();
            a.status.setText("توقّف التوليد على التليفون");
          });
    b.show();
  }

  static void install(Main a) {
    install(a, false);
  }

  static void install(Main a, boolean training) {
    if (!loading.compareAndSet(false, true)) {
      a.status.setText("التنزيل متواصل");
      return;
    }
    ProgressBar bar = new ProgressBar(a, null, android.R.attr.progressBarStyleHorizontal);
    bar.setMax(100);
    AtomicBoolean cancel = new AtomicBoolean();
    AlertDialog dialog =
        new AlertDialog.Builder(a)
            .setTitle("نحضّر في الصوت…")
            .setView(bar)
            .setNegativeButton("وقّف", (d, w) -> cancel.set(true))
            .setCancelable(false)
            .show();
    dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    Context c = a.getApplicationContext();
    new Thread(
            () -> {
              String msg;
              try {
                download(
                    dir(c),
                    training,
                    cancel,
                    pct ->
                        a.runOnUiThread(
                            () -> {
                              if (!a.isDestroyed() && dialog.isShowing()) {
                                bar.setProgress(pct);
                                dialog.setTitle("تنزيل الصوت  " + pct + "%");
                              }
                            }));
                if (!training) use(c, true);
                msg =
                    training ? "كمّل التنزيل، ارجع للتدريب" : "صوتي جاهز بلا ماك، جرّب جملة جديدة";
              } catch (InterruptedIOException ex) {
                msg = cancel.get() ? "التنزيل واقف" : "عاود التنزيل، تثبّت من الويفي";
              } catch (Exception ex) {
                msg = "تثبّت من الويفي والمساحة وعاود التنزيل";
              } finally {
                loading.set(false);
              }
              String result = msg;
              a.runOnUiThread(
                  () -> {
                    if (!a.isDestroyed()) {
                      dialog.dismiss();
                      a.status.setText(result);
                    }
                  });
            })
        .start();
  }

  static void download(File root, boolean training, AtomicBoolean cancel, IntConsumer progress)
      throws Exception {
    if (!root.isDirectory() && !root.mkdirs()) throw new IOException();
    int completed = 0, last = -1;
    byte[] buf = new byte[65536];
    for (int i = 0; i < (training ? 4 : 3); i++) {
      File out = new File(root, NAMES[i]), part = new File(root, NAMES[i] + ".part");
      if (out.length() == SIZE[i]) {
        completed += SIZE[i];
        continue;
      }
      long offset = part.length();
      if (offset > SIZE[i]) {
        if (!part.delete()) throw new IOException();
        offset = 0;
      }
      if (offset < SIZE[i]) {
        HttpURLConnection con =
            (HttpURLConnection)
                new URL(
                        (i >= 2
                                ? URL_BASE
                                : "https://huggingface.co/gluschenko/omnivoice-onnx/resolve/4d4bb31790c2de902de0d19645fd13cf2d71a88b/onnx/")
                            + NAMES[i]
                            + "?download=true")
                    .openConnection();
        try {
          con.setConnectTimeout(20000);
          con.setReadTimeout(40000);
          con.setRequestProperty("Accept-Encoding", "identity");
          if (offset > 0) con.setRequestProperty("Range", "bytes=" + offset + "-");
          int code = con.getResponseCode();
          if (code == 200) offset = 0;
          else if (code != 206
              || !String.valueOf(con.getHeaderField("Content-Range"))
                  .startsWith("bytes " + offset + "-")) throw new IOException();
          try (InputStream in = con.getInputStream();
              FileOutputStream dest = new FileOutputStream(part, offset != 0)) {
            for (int n; (n = in.read(buf)) >= 0; ) {
              if (cancel.get()) throw new InterruptedIOException();
              offset += n;
              if (offset > SIZE[i]) throw new IOException();
              dest.write(buf, 0, n);
              int pct =
                  (int)
                      ((completed + offset)
                          * 100
                          / (SIZE[0] + SIZE[1] + SIZE[2] + (training ? SIZE[3] : 0)));
              if (pct != last) {
                progress.accept(pct);
                last = pct;
              }
            }
          }
        } finally {
          con.disconnect();
        }
      }
      if (part.length() != SIZE[i]) throw new IOException();
      MessageDigest md = MessageDigest.getInstance("SHA-256");
      try (InputStream in = new FileInputStream(part)) {
        for (int n; (n = in.read(buf)) >= 0; ) md.update(buf, 0, n);
      }
      StringBuilder hash = new StringBuilder();
      for (byte b : md.digest()) hash.append(String.format(Locale.ROOT, "%02x", b));
      if (!hash.toString().equals(HASH[i])) {
        part.delete();
        throw new IOException();
      }
      if (cancel.get()) throw new InterruptedIOException();
      if (!part.renameTo(out)) throw new IOException();
      completed += SIZE[i];
    }
  }
}
