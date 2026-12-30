package tn.sawti;

import android.app.*;
import android.content.*;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.Locale;

public class Main extends Activity {
  static final int INK = 0xff062832, TEAL = 0xff005c57, LIGHT = 0xffdaefe9, WHITE = 0xffffffff;
  static final String HELP = "عاونّي بالله";
  LinearLayout list, root;
  ScanPanel scan;
  PreferencesPanel settings;
  boolean big, contrast, spacious;

  int size(int sp) {
    return big ? sp + 5 : sp;
  }

  VoiceReview voices;
  ScrollView scroll;
  EditText draft;
  TextView status;
  Button fav;
  LocalSpeech speech;
  Library library;
  boolean simple, selecting;
  int page = -1;
  String pending, previous;

  int dp(int n) {
    return Math.round(n * getResources().getDisplayMetrics().density);
  }

  LinearLayout box(boolean horizontal) {
    LinearLayout b = new LinearLayout(this);
    b.setOrientation(horizontal ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
    return b;
  }

  void add(LinearLayout row, View v) {
    boolean horizontal = row.getOrientation() == LinearLayout.HORIZONTAL;
    LinearLayout.LayoutParams p =
        new LinearLayout.LayoutParams(
            horizontal ? 0 : ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            horizontal ? 1 : 0);
    p.setMargins(dp(3), dp(3), dp(3), dp(3));
    row.addView(v, p);
  }

  void paint(View v, int color) {
    GradientDrawable bg = new GradientDrawable();
    bg.setColor(color);
    if (contrast) bg.setStroke(dp(2), 0xff000000);
    bg.setCornerRadius(dp(16));
    v.setBackground(bg);
  }

  Button button(LinearLayout row, String label, int color, Runnable action) {
    Button b = new Button(this);
    b.setTextLocale(java.util.Locale.forLanguageTag("ar-TN"));
    b.setText(label);
    b.setTypeface(font);
    b.setStateListAnimator(null);
    b.setForeground(
        new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(0x23005c57),
            null,
            new android.graphics.drawable.ColorDrawable(WHITE)));
    b.setTextSize(size(19));
    b.setTextColor(color == TEAL ? WHITE : contrast ? 0xff000000 : INK);
    b.setPadding(dp(5), dp(7), dp(5), dp(7));
    b.setMinimumHeight(dp(54));
    b.setMinHeight(dp(54));
    paint(b, color);
    b.setOnClickListener(v -> action.run());
    if (spacious && row.getOrientation() == LinearLayout.VERTICAL) b.setMinHeight(dp(80));
    add(row, b);
    return b;
  }

  String message() {
    return draft.getText().toString().trim();
  }

  void closeKeyboard() {
    getSystemService(InputMethodManager.class).hideSoftInputFromWindow(draft.getWindowToken(), 0);
    draft.clearFocus();
    keypad = false;
  }

  void select(String s) {
    closeKeyboard();
    stop();
    selecting = true;
    draft.setText(s);
    selecting = false;
    previous = null;
    draft.setSelection(draft.length());
    show(-1);
  }

  void quick(String s) {
    library.chosen(s);
    String before = previous == null ? draft.getText().toString() : previous;
    select(s);
    previous = before;
    updateHeader();
    speak();
  }

  void preview(String s) {
    String before = previous == null ? draft.getText().toString() : previous;
    select(s);
    if (!before.isEmpty() && !before.equals(s)) previous = before;
    updateHeader();
  }

  private static final int PAPER = 0xfff8f7f2;
  private static final int[] ART = {
    R.drawable.sigma_food,
    R.drawable.sigma_comfort,
    R.drawable.sigma_health,
    R.drawable.sigma_house,
    R.drawable.sigma_talk,
    R.drawable.sigma_feelings,
    R.drawable.sigma_illness
  };
  private static final int[] TILE = {
    0xffffe2cd, 0xffead9fa, 0xffcef3de, 0xffffefca, 0xffc8e8f7, 0xfffbd9db, 0xffe4e9fc
  };
  Button mode, brand, talk, keys;
  LinearLayout fast, predictions;
  boolean keypad;
  android.graphics.Typeface font;

  android.graphics.drawable.Drawable icon(int id, int width, int height, int color) {
    android.graphics.drawable.Drawable d = getDrawable(id).mutate();
    if (color != 0) d.setTint(color);
    d.setBounds(0, 0, dp(width), dp(height));
    return d;
  }

  void leading(TextView v, int id, int width, int height, int color) {
    v.setCompoundDrawablesRelative(icon(id, width, height, color), null, null, null);
    v.setCompoundDrawablePadding(dp(5));
  }

  void fixed(View v, int width) {
    LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) v.getLayoutParams();
    params.weight = 0;
    params.width = dp(width);
    if (v instanceof Button && ((Button) v).getText().length() == 0) ((Button) v).setTextSize(1);
    params.gravity = Gravity.CENTER_VERTICAL;
    v.setLayoutParams(params);
  }

  void outline(View v, int fill, int stroke, int thickness) {
    GradientDrawable bg = new GradientDrawable();
    bg.setColor(fill);
    bg.setCornerRadius(dp(14));
    bg.setStroke(dp(contrast ? 3 : thickness), contrast ? 0xff000000 : stroke);
    v.setBackground(bg);
  }

  void heading(String label) {
    TextView h = new TextView(this);
    h.setText(label);
    h.setTextSize(size(24));
    h.setTextColor(INK);
    h.setTypeface(font);
    h.setGravity(Gravity.START);
    if (android.os.Build.VERSION.SDK_INT >= 28) h.setAccessibilityHeading(true);
    h.setPadding(dp(4), dp(7), dp(4), 0);
    add(list, h);
  }

  void phrase(String s) {
    Button b = button(list, s, WHITE, () -> quick(s));
    b.setOnLongClickListener(
        v -> {
          preview(s);
          return true;
        });
    b.setTextSize(size(21));
    b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
    b.setPadding(dp(11), dp(5), dp(11), dp(5));
    leading(b, R.drawable.sigma_bubble, 25, 25, TEAL);
    outline(b, WHITE, 0xffa7baba, 1);
  }

  void reply(String label, String text, int image, int fill, int ink) {
    Button b = button(fast, label, fill, () -> quick(text));
    b.setTextColor(ink);
    b.setTextSize(22);
    b.setCompoundDrawables(null, icon(image, 29, 29, ink), null, null);
  }

  void applyMode() {
    mode.setText(simple ? "الكلّ" : "تبسيط");
    mode.setSelected(simple);
    for (int i = 0; i < fast.getChildCount(); i++) {
      Button b = (Button) fast.getChildAt(i);
      b.setMinHeight(dp(simple || spacious ? 100 : 72));
      b.setTextSize(size(simple ? 26 : 22));
    }
  }

  void header() {
    LinearLayout top = box(true);
    root.addView(top);
    brand = button(top, "صوتي", PAPER, this::back);
    brand.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
    mode =
        button(
            top,
            "تبسيط",
            PAPER,
            () -> {
              simple = !simple;
              library.setSimple(simple);
              applyMode();
              closeKeyboard();
              show(-1);
            });
    fixed(mode, 102);
    Button scanButton = button(top, "", LIGHT, this::openScan);
    scanButton.setAllCaps(false);
    scanButton.setText(R.string.scan_beta);
    scanButton.setPadding(dp(3), dp(2), dp(3), dp(2));
    scanButton.setContentDescription(getString(R.string.scan_description));
    fixed(scanButton, 74);
    leading(mode, R.drawable.sigma_grid, 22, 22, INK);
    outline(mode, PAPER, INK, 2);
    fast = box(true);
    root.addView(fast);
    reply("إي", "إي", R.drawable.sigma_check, 0xffb3eacd, 0xff003e25);
    reply("لا", "لا", R.drawable.sigma_cross, 0xffffd7bc, 0xff800909);
    reply("عاونّي", HELP, R.drawable.sigma_bell, 0xfffbd0d6, 0xff78090d);
    applyMode();
  }

  void updateHeader() {
    boolean home = page == -1 && previous == null && !keypad;
    brand.setText(home ? "صوتي" : "ارجع");
    brand.setTextSize(home ? 28 : 23);
    leading(
        brand,
        home ? R.drawable.sigma_logo : R.drawable.sigma_back,
        home ? 30 : 26,
        home ? 33 : 26,
        TEAL);
    brand.setClickable(!home);
    brand.setFocusable(!home);
    keys.setSelected(keypad);
    keys.setContentDescription(keypad ? "سكّر الكلافيي" : "حلّ الكلافيي");
    outline(keys, keypad ? LIGHT : PAPER, 0xffdeddd7, 1);
  }

  void show(int id) {
    if (id != -2) keypad = false;
    page = id;
    updateHeader();
    list.removeAllViews();
    scroll.scrollTo(0, 0);
    if (id == -2) {
      if (keypad) {
        predictions = box(false);
        list.addView(predictions);
        suggestKeys();
        drawKeys();
        return;
      }
      for (String s : library.suggest(message())) phrase(s);
      if (list.getChildCount() == 0) button(list, "ما فماش اقتراحات · رجوع", LIGHT, () -> show(-1));
    } else if (id == -4) {
      heading("صوت أمّي · تسجيلات أصليّة");
      for (String s : Hommage.ORIGINALS) phrase(s);
    } else if (id == -3) {
      heading("المفضّلة");
      for (String s : library.favorites()) phrase(s);
      if (library.favorites().isEmpty()) heading("اضغط على النجمة باش تزيد جملة");
    } else if (id >= 0) {
      heading(Words.titles[id]);
      for (String s : library.category(id)) phrase(s);
    } else {
      if (!simple) {
        heading("جمل سريعة");
        phrase("بدّللي قعدتي");
        phrase("نحب نحكي معاك");
        java.util.List<String> next = library.predictions();
        next.removeIf(s -> s.equals("بدّللي قعدتي") || s.equals("نحب نحكي معاك"));
        if (!next.isEmpty()) {
          heading("يمكن تحبّ تقول");
          for (String s : next) phrase(s);
        }
        heading("المواضيع");
        for (int i = 0; i < ART.length; i += 2) {
          LinearLayout row = box(true);
          list.addView(row);
          for (int k = i; k < Math.min(i + 2, ART.length); k++) {
            final int topic = k;
            Button b =
                button(
                    row,
                    Words.titles[k],
                    TILE[k],
                    () -> {
                      closeKeyboard();
                      show(topic);
                    });
            b.setMinHeight(dp(spacious ? 88 : 68));
            b.setTextSize(size(20));
            b.setPadding(dp(8), dp(4), dp(8), dp(4));
            leading(b, ART[k], 57, 46, 0);
          }
        }
      } else {
        for (String s : new String[] {"يوجعني", "بدّللي قعدتي", "نحب نرتاح", "نحب نحكي معاك"})
          phrase(s);
      }
      if (!simple)
        button(
            list,
            "صوت أمّي · تسجيلات أصليّة",
            LIGHT,
            () -> {
              closeKeyboard();
              show(-4);
            });
      Button saved =
          button(
              list,
              "المفضّلة",
              WHITE,
              () -> {
                closeKeyboard();
                show(-3);
              });
      leading(saved, R.drawable.sigma_saved, 25, 25, 0xffb68400);
      outline(saved, WHITE, 0xffa7baba, 1);
      if (!simple) {
        button(list, "جُملي  ·  زيد ولا بدّل", LIGHT, this::managePhrase);
        button(list, "الأصوات والاقتراحات", LIGHT, voices::menu);
        button(list, "صوتي بلا ماك · BETA", LIGHT, () -> PhoneVoice.menu(this));
        button(list, "صوتي مع الماك · BETA", LIGHT, () -> MacSettings.menu(this));
      }
    }
  }

  void suggestKeys() {
    predictions.removeAllViews();
    java.util.List<String> phrases = library.suggest(message());
    // Keep two suggestion slots and show the full message before a tap speaks it.
    for (int i = 0; i < 2; i++) {
      String text = i < phrases.size() ? phrases.get(i) : "";
      Button choice = button(predictions, text, LIGHT, () -> quick(text));
      if (text.isEmpty()) choice.setVisibility(View.INVISIBLE);
      choice.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
      leading(choice, R.drawable.sigma_bubble, 22, 22, TEAL);
    }
  }

  void drawKeys() {
    String[] rows = {"ابتثج", "حخدذر", "زسشصض", "طظعغف", "قكلمن", "هويأة", "ىءإؤئ"};
    for (String letters : rows) {
      LinearLayout row = box(true);
      list.addView(row);
      for (int i = 0; i < letters.length(); i++) {
        String letter = letters.substring(i, i + 1);
        button(row, letter, WHITE, () -> edit(letter)).setTextSize(23);
      }
    }
    LinearLayout row = box(true);
    list.addView(row);
    button(row, "فراغ", LIGHT, () -> edit(" "));
    button(row, "؟", WHITE, () -> edit("؟"));
    button(row, "امسح الكلّ", WHITE, () -> preview(""));
  }

  void edit(String replacement) {
    int a = Math.min(draft.getSelectionStart(), draft.getSelectionEnd());
    int b = Math.max(draft.getSelectionStart(), draft.getSelectionEnd());
    if (a < 0) return;
    if (replacement.isEmpty() && a == b && a > 0)
      a = Character.offsetByCodePoints(draft.getText(), a, -1);
    draft.getText().replace(a, b, replacement);
    draft.setSelection(a + replacement.length());
  }

  void playbackButton() {
    boolean playing = speech != null && speech.active();
    talk.setText(playing ? "وقّف" : "احكي");
    leading(talk, playing ? R.drawable.sigma_stop : R.drawable.sigma_sound, 28, 28, WHITE);
    paint(talk, playing ? 0xff8b252d : TEAL);
  }

  void updateStar() {
    boolean saved = library.favorites().contains(message());
    fav.setCompoundDrawables(
        null,
        icon(saved ? R.drawable.sigma_saved : R.drawable.sigma_star, 28, 28, 0xffb58400),
        null,
        null);
    fav.setSelected(saved);
    fav.setContentDescription(
        library.favorites().contains(message()) ? "نحّي من المفضّلة" : "زيد للمفضّلة");
  }

  void toggle() {
    String s = message();
    if (Words.key(s).isEmpty()) return;
    closeKeyboard();
    library.toggle(s);
    updateStar();
    show(-1);
  }

  public void onCreate(Bundle state) {
    super.onCreate(state);
    SharedPreferences prefs = getSharedPreferences("access", 0);
    big = prefs.getBoolean("big", false);
    contrast = prefs.getBoolean("contrast", false);
    spacious = prefs.getBoolean("space", false);
    settings = new PreferencesPanel(this);

    font = getResources().getFont(R.font.tajawal_bold);
    library = new Library(new AndroidStore(this));
    voices = new VoiceReview(this);
    setVolumeControlStream(AudioManager.STREAM_MUSIC);
    simple = library.simple();
    pending = state == null ? null : state.getString("pending");
    root = box(false);
    root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    root.setBackgroundColor(PAPER);
    root.setPadding(dp(8), dp(4), dp(8), dp(4));
    setContentView(root);
    getWindow().setStatusBarColor(INK);
    root.setFocusableInTouchMode(true);
    root.requestFocus();
    header();
    draft = new EditText(this);
    draft.setTextDirection(View.TEXT_DIRECTION_RTL);
    draft.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
    draft.setHint("اكتب هنا بالتونسي…");
    draft.setTextColor(INK);
    draft.setHintTextColor(0xff55717a);
    draft.setTextSize(23);
    draft.setTextLocale(java.util.Locale.forLanguageTag("ar-TN"));
    draft.setMaxLines(2);
    draft.setImeOptions(
        EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING | EditorInfo.IME_FLAG_NO_EXTRACT_UI);

    draft.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);

    draft.setMinHeight(dp(62));
    draft.setPadding(dp(12), dp(6), dp(12), dp(6));
    draft.setImeHintLocales(new android.os.LocaleList(Locale.forLanguageTag("ar-TN")));
    paint(draft, WHITE);
    // Keep immediate replies reachable even while the keyboard reduces the viewport.
    scroll = new ScrollView(this);
    scroll.setVerticalScrollBarEnabled(false);
    root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
    LinearLayout body = box(false);
    scroll.addView(body);
    LinearLayout card = box(false);
    card.setPadding(dp(5), dp(4), dp(5), dp(5));
    outline(card, WHITE, 0xff00786e, 2);
    add(body, card);
    LinearLayout editor = box(true);
    card.addView(editor);
    draft.setTypeface(font);
    draft.setTextSize(size(24));
    draft.setPadding(dp(5), dp(4), dp(5), dp(4));
    add(editor, draft);
    fav = button(editor, "", WHITE, this::toggle);
    fixed(fav, 50);
    LinearLayout actions = box(true);
    card.addView(actions);
    talk =
        button(
            actions,
            "احكي",
            TEAL,
            () -> {
              if (speech.active()) stop();
              else speak();
            });
    talk.setTextSize(23);
    talk.setMinHeight(dp(56));
    talk.setPadding(dp(14), dp(6), dp(14), dp(6));
    playbackButton();
    keys =
        button(
            actions,
            "",
            PAPER,
            () -> {
              boolean open = !keypad;
              closeKeyboard();
              keypad = open;
              show(open ? -2 : -1);
            });
    fixed(keys, 54);
    keys.setMinHeight(dp(56));
    keys.setCompoundDrawables(null, icon(R.drawable.sigma_keyboard, 28, 28, INK), null, null);
    Button erase = button(actions, "", PAPER, () -> edit(""));
    fixed(erase, 54);
    erase.setMinHeight(dp(56));
    erase.setCompoundDrawables(null, icon(R.drawable.sigma_erase, 27, 27, INK), null, null);
    erase.setContentDescription("امحي حرف");
    erase.setOnLongClickListener(
        v -> {
          preview("");
          return true;
        });
    outline(erase, PAPER, 0xffdeddd7, 1);
    status = new TextView(this);
    status.setTypeface(font);
    status.setTextColor(TEAL);
    status.setGravity(Gravity.CENTER);
    status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
    status.setText("نحضّر في الصوت…");
    LinearLayout info = box(true);
    card.addView(info);
    add(info, status);
    Button settingsButton = button(info, "⚙", LIGHT, () -> settings.show(false));
    settingsButton.setContentDescription("الإعدادات");
    fixed(settingsButton, 54);
    list = box(false);
    body.addView(list);
    draft.setOnClickListener(
        v -> {
          if (keypad) {
            keypad = false;
            show(-2);
          }
        });
    draft.addTextChangedListener(
        new TextWatcher() {
          public void beforeTextChanged(CharSequence s, int a, int b, int c) {}

          public void onTextChanged(CharSequence s, int a, int b, int c) {}

          public void afterTextChanged(Editable e) {
            updateStar();
            if (selecting) return;
            stop();
            previous = null;
            if (keypad) {
              suggestKeys();
              updateHeader();
              return;
            }
            show(e.length() == 0 ? -1 : -2);
          }
        });
    select(state == null ? "" : state.getString("draft", ""));
    if (state != null) {
      keypad = state.getBoolean("keypad");
      previous = state.getString("previous");
      show(state.getInt("page", -1));
      draft.setSelection(Math.min(state.getInt("cursor", draft.length()), draft.length()));
      int y = state.getInt("scroll");
      scroll.post(() -> scroll.scrollTo(0, y));
    }
    speech =
        new LocalSpeech(
            this,
            value -> {
              status.setText(value);
              playbackButton();
            });
  }

  void stop() {
    if (speech != null) speech.stop();
  }

  void speak() {
    String s = message();
    if (Words.key(s).isEmpty()) {
      status.setText("اختار جملة قبل");
      return;
    }
    AudioManager audio = getSystemService(AudioManager.class);
    if (audio != null && audio.getStreamVolume(AudioManager.STREAM_MUSIC) == 0) {
      stop();
      status.setText(R.string.muted);
      return;
    }
    speech.speak(s, library.clip(s), HELP.equals(s));
  }

  void managePhrase() {
    String s = message();
    if (!library.personal(s)) {
      chooseCategory(null, s);
      return;
    }
    new AlertDialog.Builder(this)
        .setTitle(s)
        .setItems(
            new String[] {"بدّل الجملة", "بدّل الموضوع", "امسح الجملة"},
            (dialog, i) -> {
              if (i == 1) {
                chooseCategory(s, s);
                return;
              }
              if (i == 2) {
                new AlertDialog.Builder(this)
                    .setMessage("نمسح الجملة من جُملي والمفضّلة وننحّي التسجيل المحلّي؟")
                    .setNegativeButton("لا", null)
                    .setPositiveButton(
                        "إي",
                        (d, w) -> {
                          stop();
                          library.delete(s);
                          select("");
                        })
                    .show();
                return;
              }
              EditText edit = new EditText(this);
              edit.setTextDirection(View.TEXT_DIRECTION_RTL);
              edit.setText(s);
              new AlertDialog.Builder(this)
                  .setView(edit)
                  .setMessage("كي تبدّل الجملة، يتنحّى التسجيل بالتسجيل القديم")
                  .setNegativeButton("رجوع", null)
                  .setPositiveButton(
                      "اختار الموضوع", (d, w) -> chooseCategory(s, edit.getText().toString()))
                  .show();
            })
        .show();
  }

  void chooseCategory(String original, String value) {
    if (Words.key(value).isEmpty()) {
      status.setText("اكتب جملة قبل");
      return;
    }
    new AlertDialog.Builder(this)
        .setTitle(value)
        .setItems(
            Words.titles,
            (d, i) -> {
              if (library.put(original, value, i)) {
                stop();
                select(value.trim());
                show(i);
                status.setText("تسجّلت الجملة");
              } else status.setText("الجملة موجودة قبل");
            })
        .show();
  }

  void manageAudio() {
    if (Words.key(message()).isEmpty()) {
      status.setText("اختار جملة قبل");
      return;
    }
    String s = message();
    new AlertDialog.Builder(this)
        .setTitle(s)
        .setItems(
            new String[] {"اختار تسجيل من التليفون", "نحّي التسجيل المحلّي"},
            (d, i) -> {
              if (i == 1) {
                new AlertDialog.Builder(this)
                    .setTitle("تحبّ تنحّي التسجيل من صوتي؟")
                    .setMessage(s)
                    .setNegativeButton("لا", null)
                    .setPositiveButton(
                        "نحّي",
                        (dialog, button) -> {
                          stop();
                          library.link(s, null);
                          status.setText("تنحّى التسجيل");
                        })
                    .show();
                return;
              }
              pending = s;
              try {
                startActivityForResult(
                    new Intent(Intent.ACTION_OPEN_DOCUMENT)
                        .setType("audio/*")
                        .addCategory(Intent.CATEGORY_OPENABLE)
                        .putExtra(Intent.EXTRA_LOCAL_ONLY, true),
                    8);
              } catch (ActivityNotFoundException unavailable) {
                pending = null;
                status.setText("ما فماش تطبيق يفتح الملفّات");
              }
            })
        .show();
  }

  protected void onActivityResult(int code, int result, Intent data) {
    super.onActivityResult(code, result, data);
    if (code == PreferencesPanel.PICK) {
      if (result == RESULT_OK && data != null && data.getData() != null)
        settings.edit(data.getData());
      else settings.show(true);
      return;
    }
    if (code == VoiceReview.PICK) {
      if (result == RESULT_OK
          && data != null
          && data.getData() != null
          && "content".equals(data.getData().getScheme())) voices.load(data.getData());
      return;
    }
    if (code != 8) return;
    String target = pending;
    pending = null;
    if (result != RESULT_OK || data == null || target == null) return;
    Uri uri = data.getData();
    if (uri == null || !"content".equals(uri.getScheme())) {
      status.setText("ملفّ موش صالح");
      return;
    }
    new AlertDialog.Builder(this)
        .setTitle(target)
        .setMessage("اسمع التسجيل قبل ما تعتمد نسخة على التليفون")
        .setNegativeButton("رجوع", null)
        .setPositiveButton("اسمع وراجع", (dialog, which) -> voices.single(target, uri))
        .show();
  }

  void back() {
    stop();
    if (page == -1 && previous != null) select(previous);
    else {
      closeKeyboard();
      show(-1);
    }
  }

  public void onBackPressed() {
    if (scan != null) {
      leaveScan();
      return;
    }
    if (page == -1 && previous == null) super.onBackPressed();
    else back();
  }

  protected void onSaveInstanceState(Bundle b) {
    super.onSaveInstanceState(b);
    b.putString("draft", draft.getText().toString());
    b.putString("pending", pending);
    b.putBoolean("keypad", keypad);
    b.putString("previous", previous);
    b.putInt("page", page);
    b.putInt("cursor", Math.max(0, draft.getSelectionStart()));
    b.putInt("scroll", scroll.getScrollY());
  }

  void openScan() {
    voices.close();
    if (scan != null) return;
    closeKeyboard();
    stop();
    scan = new ScanPanel(this);
  }

  void leaveScan() {
    if (scan == null) return;
    scan.close();
    scan = null;
    setContentView(root);
    show(-1);
  }

  @Override
  public void onRequestPermissionsResult(int code, String[] names, int[] grants) {
    super.onRequestPermissionsResult(code, names, grants);
    if (code == ScanPanel.REQUEST && scan != null)
      scan.permission(
          grants.length > 0 && grants[0] == android.content.pm.PackageManager.PERMISSION_GRANTED);
  }

  @Override
  public void onWindowFocusChanged(boolean focused) {
    super.onWindowFocusChanged(focused);
    if (focused && scan != null) scan.resume();
  }

  @Override
  protected void onPause() {
    voices.close();
    if (scan != null) scan.pause();
    super.onPause();
  }

  protected void onStop() {
    library.resetSession();
    settings.stop();
    PhoneVoice.unload();
    stop();
    super.onStop();
  }

  protected void onDestroy() {
    settings.close();
    if (scan != null) scan.close();
    if (speech != null) speech.close();
    super.onDestroy();
  }
}
