package tn.sawti;

import android.app.*;
import android.content.*;
import android.media.*;
import android.net.Uri;
import android.widget.*;
import java.io.*;
import java.util.*;

/** Staged previews never invoke TTS. Only a reviewed, individually approved clip becomes active. */
final class VoiceReview {
  static final int PICK = 47;
  final Main a;
  private int generation;
  private AlertDialog review, selector;
  private MediaPlayer player;

  // Unapproved audio stays in memory, including previews closed during playback.
  static final class Preview extends MediaDataSource {
    private final byte[] bytes;

    Preview(byte[] bytes) {
      this.bytes = bytes;
    }

    public long getSize() {
      return bytes.length;
    }

    public int readAt(long position, byte[] buffer, int offset, int size) {
      if (size == 0) return 0;
      if (position < 0 || position >= bytes.length) return -1;
      int n = Math.min(bytes.length - (int) position, size);
      System.arraycopy(bytes, (int) position, buffer, offset, n);
      return n;
    }

    public void close() {}
  }

  private Map<String, byte[]> clips;
  private int selected;
  private String[] names;

  VoiceReview(Main a) {
    this.a = a;
  }

  void menu() {
    a.stop();
    boolean bundled;
    try (InputStream ignored = a.getAssets().open("derja.zip")) {
      bundled = true;
    } catch (IOException missing) {
      bundled = false;
    }
    final boolean available = bundled;
    new AlertDialog.Builder(a)
        .setTitle("الأصوات")
        .setItems(
            new String[] {
              !a.speech.homage.clips.isEmpty()
                  ? "صوت أمّي · مراجعة التسجيلات"
                  : available ? "جرّب الصوت التونسي" : "كيفاش نزيد صوت؟",
              "اختار ملفّ أصوات ZIP",
              "تسجيل للجملة المكتوبة",
              "الجمل المسجّلة",
              "ترتيب الاقتراحات"
            },
            (d, i) -> {
              if (i == 0) {
                if (!a.speech.homage.clips.isEmpty()) a.speech.homage.review(a);
                else if (available) load(null);
                else a.status.setText("اختار ملفّ أصوات ZIP ولا تسجيل من التليفون");
              }
              if (i == 1) {
                try {
                  a.startActivityForResult(
                      new Intent(Intent.ACTION_OPEN_DOCUMENT)
                          .setType("*/*")
                          .addCategory(Intent.CATEGORY_OPENABLE)
                          .putExtra(Intent.EXTRA_LOCAL_ONLY, true),
                      PICK);
                } catch (ActivityNotFoundException unavailable) {
                  error();
                }
              }
              if (i == 2) a.manageAudio();
              if (i == 3) existing();
              if (i == 4) learning();
            })
        .show();
  }

  private void learning() {
    new AlertDialog.Builder(a)
        .setTitle("ترتيب الاقتراحات")
        .setMessage(
            "نقدّم الجمل الجاهزة اللي تستعملها أكثر؟ نخزّن عدد الاختيارات على التليفون فقط، من غير"
                + " تواريخ ولا نصوص تكتبها. كي توقّف الخاصيّة نمسح العدّادات.")
        .setPositiveButton("فعّل", (d, w) -> a.library.learn(true))
        .setNegativeButton("وقّف وامسح", (d, w) -> a.library.learn(false))
        .setNeutralButton("ارجع", null)
        .show();
  }

  private void existing() {
    String[] keys = a.library.recordings().toArray(new String[0]);
    if (keys.length == 0) {
      a.status.setText("ما فماش تسجيلات");
      return;
    }
    new AlertDialog.Builder(a)
        .setTitle("الجمل المسجّلة")
        .setItems(
            keys,
            (d, i) -> {
              a.select(keys[i]);
              a.manageAudio();
            })
        .show();
  }

  private void error() {
    a.status.setText("ما نجّمناش نفتح الملفّ، تثبّت من الصيغة");
  }

  void load(Uri source) {
    read(source, null);
  }

  void single(String text, Uri source) {
    read(source, text);
  }

  private void read(Uri source, String single) {
    close();
    int request = generation;
    a.status.setText("نحضّر في الأصوات…");
    new Thread(
            () -> {
              try (InputStream in =
                  source == null
                      ? a.getAssets().open("derja.zip")
                      : a.getContentResolver().openInputStream(source)) {
                if (in == null) throw new IOException();
                Map<String, byte[]> incoming =
                    single == null
                        ? VoicePack.read(in)
                        : Collections.singletonMap(single, VoicePack.bytes(in, 2 * 1024 * 1024));
                a.runOnUiThread(
                    () -> {
                      if (request != generation || a.isFinishing() || a.isDestroyed()) return;
                      clips = incoming;
                      names = clips.keySet().toArray(new String[0]);
                      selected = 0;
                      a.stop();
                      a.status.setText("اسمع كلّ تسجيل قبل ما تختارو");
                      show();
                    });
              } catch (IOException | RuntimeException ex) {
                a.runOnUiThread(
                    () -> {
                      if (request == generation) error();
                    });
              }
            },
            "Sawti import")
        .start();
  }

  private void show() {
    if (selected >= names.length) {
      close();
      a.status.setText("كمّلنا مراجعة الأصوات");
      return;
    }
    String text = names[selected];
    boolean replacing = a.library.clip(text) != null;
    LinearLayout content = a.box(false);
    content.setPadding(a.dp(16), a.dp(10), a.dp(16), a.dp(10));
    content.setLayoutDirection(android.view.View.LAYOUT_DIRECTION_RTL);
    TextView tip = new TextView(a);
    tip.setTextSize(18);
    tip.setText(
        replacing
            ? "عندك تسجيل للجملة هاذي. الموافقة تبدّلو."
            : "تثبّت من الكلام والصوت قبل الموافقة");
    if (!known(text) && !a.library.favorites().contains(text))
      tip.append(" · الجملة باش تتزاد للمفضّلة");
    a.add(content, tip);
    Button approve =
        a.button(
            content, replacing ? "بدّل التسجيل" : "اعتمد التسجيل", Main.TEAL, () -> approve(text));
    approve.setEnabled(false);
    approve.setAlpha(.45f);
    a.button(content, "اسمع التسجيل", Main.LIGHT, () -> listen(text, tip, approve));
    a.button(content, "تعدّى للجملة اللي بعدها", Main.WHITE, this::next);
    if (names.length > 1)
      a.button(
          content,
          "اختار جملة من القائمة",
          Main.WHITE,
          () -> {
            release();
            selector =
                new AlertDialog.Builder(a)
                    .setItems(
                        names,
                        (d, i) -> {
                          selected = i - 1;
                          next();
                        })
                    .show();
          });
    ScrollView wrapper = new ScrollView(a);
    wrapper.addView(content);
    review =
        new AlertDialog.Builder(a)
            .setTitle(text)
            .setView(wrapper)
            .setNegativeButton("سكّر", (d, w) -> close())
            .setOnCancelListener(d -> close())
            .show();
  }

  private void listen(String text, TextView tip, Button approve) {
    release();
    approve.setEnabled(false);
    approve.setAlpha(.45f);
    try {
      player = new MediaPlayer();
      player.setDataSource(new Preview(clips.get(text)));
      player.setOnPreparedListener(
          p -> {
            if (p != player) return;
            try {
              if (p.getDuration() <= 0 || p.getDuration() > 30000) {
                release();
                tip.setText(R.string.clip_duration);
                return;
              }
              p.start();
            } catch (IllegalStateException ex) {
              release();
              tip.setText("التسجيل ما خدمش");
            }
          });
      player.setOnCompletionListener(
          p -> {
            if (p != player) return;
            release();
            approve.setEnabled(true);
            approve.setAlpha(1);
            tip.setText("إذا الصوت والكلام صحيحين، وافق على التسجيل");
          });
      player.setOnErrorListener(
          (p, x, y) -> {
            if (p == player) {
              release();
              tip.setText("التسجيل ما خدمش");
            }
            return true;
          });
      player.prepareAsync();
    } catch (RuntimeException e) {
      release();
      tip.setText("التسجيل ما خدمش");
    }
  }

  private void approve(String text) {
    try {
      String uri = AndroidStore.saveAudio(a, clips.get(text));
      a.library.link(text, uri);
      if (!known(text) && !a.library.favorites().contains(text)) a.library.toggle(text);
      next();
    } catch (IOException e) {
      error();
    }
  }

  private boolean known(String text) {
    if (text.equals("إي")
        || text.equals("لا")
        || text.equals(Main.HELP)
        || a.library.personal(text)) return true;
    for (String[] group : Words.groups)
      for (String phrase : group) if (phrase.equals(text)) return true;
    return false;
  }

  private void next() {
    release();
    review.dismiss();
    selected++;
    show();
  }

  private void release() {
    if (player != null) {
      player.release();
      player = null;
    }
  }

  void close() {
    generation++;
    if (selector != null) selector.dismiss();
    selector = null;
    if (review != null) review.dismiss();
    release();
    review = null;
    clips = null;
    names = null;
  }
}
