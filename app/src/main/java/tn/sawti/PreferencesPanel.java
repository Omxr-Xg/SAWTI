package tn.sawti;

import android.app.*;
import android.content.*;
import android.media.*;
import android.net.Uri;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.concurrent.*;

final class PreferencesPanel {
  static final int PICK = 403;
  final Main a;
  AlertDialog dialog;
  LinearLayout body;
  Future<?> work;
  AudioTrack track;
  int epoch;

  PreferencesPanel(Main a) {
    this.a = a;
  }

  void stop() {
    epoch++;
    if (work != null) work.cancel(true);
    if (track != null) {
      track.release();
      track = null;
    }
  }

  void close() {
    stop();
    if (dialog != null) dialog.dismiss();
  }

  void show(boolean train) {
    close();
    a.stop();
    a.closeKeyboard();
    LinearLayout layout = a.box(false);
    layout.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    layout.setPadding(a.dp(12), 0, a.dp(12), 0);
    LinearLayout tabs = a.box(true);
    layout.addView(tabs);
    a.button(tabs, "التدريب", train ? Main.TEAL : Main.LIGHT, () -> show(true)).setSelected(train);
    a.button(tabs, "تسهيل الاستعمال", !train ? Main.TEAL : Main.LIGHT, () -> show(false))
        .setSelected(!train);
    ScrollView scroll = new ScrollView(a);
    body = a.box(false);
    scroll.addView(body);
    layout.addView(scroll, new LinearLayout.LayoutParams(-1, -2, 1));
    dialog =
        new AlertDialog.Builder(a)
            .setTitle("الإعدادات")
            .setView(layout)
            .setNegativeButton("سكّر", null)
            .create();
    dialog.setOnDismissListener(
        d -> {
          if (d == dialog) stop();
        });
    if (train) training();
    else access();
    dialog.show();
  }

  TextView note(String text) {
    TextView v = new TextView(a);
    v.setText(text);
    v.setTextColor(Main.INK);
    v.setTextSize(a.size(17));
    v.setTypeface(a.font);
    v.setPadding(12, 16, 12, 16);
    a.add(body, v);
    return v;
  }

  Button action(String label, Runnable r) {
    return a.button(body, label, Main.TEAL, r);
  }

  CheckBox check(String title, boolean value) {
    CheckBox b = new CheckBox(a);
    b.setText(title);
    b.setTextSize(a.size(18));
    b.setTextColor(Main.INK);
    b.setTypeface(a.font);
    b.setMinHeight(a.dp(54));
    b.setChecked(value);
    a.add(body, b);
    return b;
  }

  void habits() {
    boolean enabled = a.library.contextual();
    new AlertDialog.Builder(a)
        .setTitle("اقتراحات حسب عاداتي")
        .setMessage(
            "نقترح عليك جمل حسب وقت النهار وشنوّة تختار بعد كل جملة. نخزّن كان عدّادات للجمل"
                + " الجاهزة واللي سجّلتها، على تليفونك بلا تواريخ ولا مسودّات. الاقتراحات تظهر في"
                + " الصفحة الكاملة وما تتقرا كان كي تختارها. كي توقّفها نمسح عدّادات العادات.")
        .setNegativeButton("ارجع", null)
        .setPositiveButton(
            enabled ? "وقّف وامسح" : "فعّل",
            (d, w) -> {
              a.library.contextual(!enabled);
              a.show(-1);
              show(false);
            })
        .show();
  }

  void family() {
    body.removeAllViews();
    note("ركن العايلة · حضّروا الجمل مع بعضكم. ما يتسجّل شي كان ما توافقوا عليه.");
    action("زيد جمل", () -> form(null));
    a.button(body, "ارجع للإعدادات", Main.LIGHT, () -> show(false));
    for (String s : a.library.personalPhrases()) {
      a.button(
          body,
          (a.library.favorites().contains(s) ? "★ " : "")
              + s
              + " · "
              + Words.titles[a.library.topic(s)],
          Main.LIGHT,
          () -> form(s));
    }
  }

  void form(String original) {
    body.removeAllViews();
    boolean edit = original != null;
    EditText input =
        field(
            edit ? "بدّل الجملة" : "كلّ جملة في سطر وحدها",
            edit ? original : "",
            edit ? Math.max(300, original.length()) : 3000,
            false);
    input.setSingleLine(edit);
    if (!edit) {
      input.setMinLines(3);
      input.setMaxLines(6);
    }
    note("اختار الموضوع");
    Spinner topics = new Spinner(a);
    topics.setAdapter(
        new ArrayAdapter<String>(a, android.R.layout.simple_spinner_dropdown_item, Words.titles));
    topics.setMinimumHeight(a.dp(54));
    topics.setContentDescription("الموضوع");
    if (edit) topics.setSelection(a.library.topic(original));
    a.add(body, topics);
    CheckBox star = check("حطّ في المفضّلة", edit && a.library.favorites().contains(original));
    TextView msg = note("");
    action(
        "راجع قبل ما تسجّل",
        () -> {
          java.util.List<String> items = new java.util.ArrayList<>();
          for (String line : input.getText().toString().split("\\n")) {
            String s = line.trim();
            if (!Words.key(s).isEmpty()) items.add(s);
          }
          if (items.isEmpty() || items.size() > 30 || (edit && items.size() != 1)) {
            msg.setText("اكتب من جملة لثلاثين جملة");
            return;
          }
          int topic = topics.getSelectedItemPosition();
          String warning =
              edit && !items.get(0).equals(original)
                  ? "تبديل الكلام ينحّي التسجيل والاقتراحات القديمة للجملة هاذي.\n"
                  : "";
          new AlertDialog.Builder(a)
              .setTitle(Words.titles[topic])
              .setMessage(warning + String.join("\n", items))
              .setNegativeButton("ارجع", null)
              .setPositiveButton(
                  "موافق، سجّل",
                  (d, w) -> {
                    int saved = 0;
                    for (String s : items)
                      if (a.library.put(original, s, topic)) {
                        if (a.library.favorites().contains(s) != star.isChecked())
                          a.library.toggle(s);
                        saved++;
                      }
                    if (saved == 0) {
                      msg.setText("الجمل موجودة قبل");
                      return;
                    }
                    a.show(-1);
                    a.updateStar();
                    family();
                    note("تسجّل " + saved + " من " + items.size() + " · ما عاودناش الجمل الموجودة");
                  })
              .show();
        });
    if (edit)
      a.button(
          body,
          "امسح الجملة",
          Main.LIGHT,
          () ->
              new AlertDialog.Builder(a)
                  .setMessage("نمسح الجملة وتسجيلها من التطبيق؟")
                  .setNegativeButton("لا", null)
                  .setPositiveButton(
                      "إي",
                      (d, w) -> {
                        a.library.delete(original);
                        a.show(-1);
                        a.updateStar();
                        family();
                      })
                  .show());
    a.button(body, "ارجع للعايلة", Main.LIGHT, this::family);
  }

  void access() {
    action("ركن العايلة · حضّر الجمل", this::family);
    action((a.library.contextual() ? "✓ " : "") + "اقتراحات حسب عاداتي", this::habits);
    CheckBox big = check("كبّر الخطّ", a.big),
        space = check("كبّر أزرار الجمل", a.spacious),
        dark = check("قوّي حدود الأزرار", a.contrast),
        simple = check("بسّط الصفحة الأولى", a.simple);
    action(
        "سجّل التغييرات",
        () -> {
          a.getSharedPreferences("access", 0)
              .edit()
              .putBoolean("big", big.isChecked())
              .putBoolean("space", space.isChecked())
              .putBoolean("contrast", dark.isChecked())
              .apply();
          a.library.setSimple(simple.isChecked());
          close();
          a.recreate();
        });
    a.button(
        body,
        "التنقّل الآلي بالصوت · تجريبي",
        Main.LIGHT,
        () -> {
          close();
          a.openScan();
        });
  }

  void training() {
    note(
        "تدريب صوتي · تجريبي\n"
            + "كلّ صوت عندو تسجيل قصير وشنوّة تقال فيه. نستعملوه كمرجع للجمل الجديدة على التليفون."
            + " النطق ينجم يغلط. الجمل المسجّلة تبقى كيف ما هي.");
    String selected = Profiles.id(a);
    boolean ready = PhoneVoice.ready(a);
    if (!ready || new File(PhoneVoice.dir(a), VoiceEncoder.FILE).length() != PhoneVoice.SIZE[3]) {
      note(
          "يلزم الويفي وتنزيل من Hugging Face. التسجيلات ما تخرجش من تليفونك. للاستعمال غير"
              + " التجاري.");
      action(
          ready ? "نزّل أدوات التدريب · ٣٣١ م.ب" : "نزّل الصوت والتدريب · ١٫٠٣ ج.ب",
          () -> {
            close();
            PhoneVoice.install(a, true);
          });
    } else
      action(
          "زيد صوت من تسجيل",
          () -> {
            Intent i =
                new Intent(Intent.ACTION_OPEN_DOCUMENT)
                    .setType("audio/*")
                    .addCategory(Intent.CATEGORY_OPENABLE);
            try {
              a.startActivityForResult(i, PICK);
              close();
            } catch (ActivityNotFoundException e) {
              note("ما لقيناش تطبيق للملفّات");
            }
          });
    if (!PhoneVoice.enabled(a)) note("توليد الصوت على التليفون موش مفعّل");
    if (ready)
      a.button(
          body,
          selected.isEmpty() && PhoneVoice.enabled(a) ? "✓ صوت التطبيق" : "استعمل صوت التطبيق",
          Main.LIGHT,
          () -> {
            Profiles.select(a, "");
            PhoneVoice.use(a, true);
            show(true);
          });
    for (String k : Profiles.store(a).getAll().keySet()) {
      if (!k.startsWith("v")) continue;
      String key = k.substring(1);
      try {
        Profiles p = Profiles.read(a, key);
        note((selected.equals(key) && PhoneVoice.enabled(a) ? "✓ نستعمل توّا · " : "") + p.name);
        if (ready)
          action(
              "استعمل " + p.name,
              () -> {
                Profiles.select(a, key);
                show(true);
              });
      } catch (Exception e) {
        note("الصوت هذا ما تحلّش");
      }
      a.button(
          body,
          "امسح الصوت",
          Main.LIGHT,
          () ->
              new AlertDialog.Builder(a)
                  .setMessage("نمسح بيانات الصوت هاذي من التليفون؟ التسجيل الأصلي يبقى.")
                  .setNegativeButton("لا", null)
                  .setPositiveButton(
                      "إي",
                      (d, w) -> {
                        Profiles.remove(a, key);
                        show(true);
                      })
                  .show());
    }
  }

  EditText field(String label, String initial, int max, boolean number) {
    note(label);
    EditText e = new EditText(a);
    e.setHint(label);
    e.setText(initial);
    e.setMinHeight(a.dp(50));
    e.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
    e.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
    if (number) e.setInputType(InputType.TYPE_CLASS_NUMBER);
    e.setFilters(new InputFilter[] {new InputFilter.LengthFilter(max)});
    a.add(body, e);
    return e;
  }

  void edit(Uri uri) {
    show(true);
    body.removeAllViews();
    note(
        "اختار من ثانية لثمانية ثواني، صوت واحد واضح بلا موسيقى. اسمع المقطع واكتب نفس الكلام"
            + " بالتونسي.");
    EditText offset = field("من الثانية", "0", 4, true),
        duration = field("قدّاش من ثانية؟", "4", 1, true);
    CheckBox agree = check("هذا صوتي ولا عندي موافقة مولاه باش نولّد كلام بصوتو", false);
    TextView state = note("");
    state.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
    action(
        "اسمع المقطع",
        () -> {
          if (!agree.isChecked()) {
            state.setText("ثبّت الموافقة قبل");
            return;
          }
          int start, len;
          try {
            start = Integer.parseInt(offset.getText().toString());
            len = Integer.parseInt(duration.getText().toString());
          } catch (Exception e) {
            state.setText("اكتب الثواني بالأرقام");
            return;
          }
          stop();
          int id = epoch;
          state.setText("نحضّر في المقطع…");
          work =
              PhoneVoice.engineThread.submit(
                  () -> {
                    try {
                      float[] sample = SampleReader.read(a, uri, start, len);
                      post(id, () -> sample(uri, sample));
                    } catch (Exception e) {
                      post(id, () -> state.setText("جرّب تسجيل آخر ولا بدّل الثواني"));
                    }
                  });
        });
  }

  void post(int id, Runnable r) {
    a.runOnUiThread(
        () -> {
          if (epoch == id && !a.isDestroyed() && dialog.isShowing()) r.run();
        });
  }

  boolean play(short[] pcm) {
    try {
      if (track != null) track.release();
      track =
          new AudioTrack.Builder()
              .setAudioAttributes(
                  new AudioAttributes.Builder()
                      .setUsage(AudioAttributes.USAGE_MEDIA)
                      .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                      .build())
              .setAudioFormat(
                  new AudioFormat.Builder()
                      .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                      .setSampleRate(24000)
                      .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                      .build())
              .setTransferMode(AudioTrack.MODE_STATIC)
              .setBufferSizeInBytes(pcm.length * 2)
              .build();
      if (track.write(pcm, 0, pcm.length) != pcm.length) return false;
      track.play();
      return true;
    } catch (RuntimeException e) {
      return false;
    }
  }

  void sample(Uri uri, float[] x) {
    body.removeAllViews();
    short[] pcm = new short[x.length];
    for (int i = 0; i < x.length; i++) pcm[i] = (short) (32767 * x[i]);
    TextView state = note("اسمع المقطع وثبّت الكلام قبل التدريب");
    if (!play(pcm)) state.setText("ما نجّمناش نشغّل الصوت");
    a.button(body, "عاود اسمع", Main.LIGHT, () -> play(pcm));
    a.button(body, "بدّل المقطع", Main.LIGHT, () -> edit(uri));
    EditText name = field("اسم الصوت", "", 32, false),
        text = field("شنوّة تقال بالضبط؟", "", 140, false);
    note(
        "باش نجرّب جملة جديدة «عسلامة، شنوة حوالك؟». نخزّن اسم الصوت والكلام وبصمة صوتيّة كان كي"
            + " توافق.");
    Button go = action("حضّر الصوت وجرّب", () -> {});
    TextView progress = note("");
    progress.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
    go.setOnClickListener(
        v -> {
          String n = name.getText().toString().trim(), s = text.getText().toString().trim();
          if (n.isEmpty() || Words.key(s).isEmpty()) {
            progress.setText("اكتب الاسم والكلام");
            return;
          }
          stop();
          PhoneVoice.unload();
          int id = epoch;
          progress.setText("نحضّر في الصوت، استنّى شوية…");
          work =
              PhoneVoice.engineThread.submit(
                  () -> {
                    try {
                      Profiles p = new Profiles(n, s, VoiceEncoder.encode(PhoneVoice.dir(a), x));
                      if (Thread.currentThread().isInterrupted()) return;
                      try (DerjaEngine e = Profiles.engine(a, p)) {
                        byte[] wav = e.speak("عسلامة، شنوة حوالك؟", 16);
                        short[] result = new short[(wav.length - 44) / 2];
                        java.nio.ByteBuffer.wrap(wav, 44, wav.length - 44)
                            .order(java.nio.ByteOrder.LITTLE_ENDIAN)
                            .asShortBuffer()
                            .get(result);
                        post(id, () -> review(uri, p, result));
                      }
                    } catch (Exception | LinkageError | OutOfMemoryError ex) {
                      post(
                          id,
                          () ->
                              progress.setText(
                                  "ما نجحش التدريب. جرّب مقطع واضح ولا سكّر التطبيقات الأخرى."));
                    }
                  });
        });
  }

  void review(Uri uri, Profiles p, short[] result) {
    body.removeAllViews();
    TextView state = note(p.name + " · عسلامة، شنوة حوالك؟\nثبّت النطق والتشابه قبل ما تسجّل.");
    Button save =
        action(
            "موافق، سجّل واستعمل الصوت",
            () -> {
              try {
                String key = p.save(a);
                Profiles.select(a, key);
                show(true);
              } catch (Exception e) {
                state.setText("ما تسجّلش الصوت");
              }
            });
    save.setEnabled(play(result));
    a.button(body, "عاود اسمع التجربة", Main.LIGHT, () -> save.setEnabled(play(result)));
    a.button(body, "جرّب مقطع آخر", Main.LIGHT, () -> edit(uri));
  }
}
