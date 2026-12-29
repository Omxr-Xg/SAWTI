package tn.sawti;

import android.Manifest;
import android.app.AlertDialog;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;

/** Foreground-only scanning. Only explicit communication targets are selectable. */
final class ScanPanel {
  static final int REQUEST = 73;
  private static final int HOME = -1, SAVED = -2;
  private static final String[] INTRO = {"إي", "لا", Main.HELP, "المفضّلة"};
  private final Main a;
  private final Handler timer = new Handler(Looper.getMainLooper());
  private final SharedPreferences settings;
  private final LinearLayout body;
  private final TextView hint, next, heading;
  private final Button current, pause, mic;
  private final CheckBox confirm;
  private final SeekBar speed;
  private final ScrollView scroll;
  private final ArrayList<String> items = new ArrayList<>();
  int page = HOME, index;
  boolean paused, pending, calibrating, playing;
  private boolean waitingPermission, permissionResult, closed;
  private int seconds;
  private long changed;

  interface SwitchInput {
    void start();

    void block(boolean blocked);

    void close();
  }

  private SwitchInput input;
  private final Runnable advance =
      () -> {
        if (!running()) return;
        if (holding()) {
          schedule();
          return;
        }
        index = (index + 1) % items.size();
        render();
      };
  private final Runnable cancel =
      () -> {
        pending = false;
        cancelledHint();
        advanceNow();
      };

  ScanPanel(Main a) {
    this.a = a;
    settings = a.getSharedPreferences("scan", Context.MODE_PRIVATE);
    seconds = Math.max(1, Math.min(5, settings.getInt("seconds", 2)));
    LinearLayout root = a.box(false);
    root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    root.setBackgroundColor(0xfff8f7f2);
    root.setPadding(a.dp(8), a.dp(6), a.dp(8), a.dp(6));
    LinearLayout top = a.box(true);
    root.addView(top);
    a.button(top, "ارجع", Main.WHITE, a::leaveScan);
    pause = a.button(top, "وقفة", Main.LIGHT, this::togglePause);
    a.button(top, "وقّف الصوت", Main.WHITE, this::stopSpeech).setTextSize(16);
    scroll = new ScrollView(a);
    root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
    body = a.box(false);
    scroll.addView(body);
    heading = label(18);
    current = a.button(body, "", Main.TEAL, () -> choose(false));
    current.setTextSize(30);
    current.setMinHeight(a.dp(114));
    next = label(18);
    hint = label(17);
    hint.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
    hint.setText("اضغط على البطاقة وقت توصل للجملة اللي تحبّها");
    LinearLayout fast = a.box(true);
    body.addView(fast);
    a.button(fast, "إي", Main.LIGHT, () -> say("إي"));
    a.button(fast, "لا", 0xffffd7bc, () -> say("لا"));
    a.button(fast, "عاونّي", 0xfffbd0d6, () -> say(Main.HELP));
    mic = a.button(body, "فعّل الميكرو", Main.LIGHT, this::microphone);
    confirm = new CheckBox(a);
    confirm.setText("نأكّد بصوت ثاني قبل الكلام");
    confirm.setTypeface(a.font);
    confirm.setTextSize(18);
    confirm.setTextColor(Main.INK);
    confirm.setMinHeight(a.dp(52));
    confirm.setChecked(settings.getBoolean("confirm", true));
    confirm.setOnCheckedChangeListener(
        (v, on) -> {
          settings.edit().putBoolean("confirm", on).apply();
          pending = false;
          render();
        });
    a.add(body, confirm);
    TextView rate = label(17);
    rate.setText(a.getString(R.string.scan_seconds, seconds));
    speed = new SeekBar(a);
    speed.setContentDescription("مدّة كل اختيار بالثواني");
    speed.setMin(1);
    speed.setMax(5);
    speed.setProgress(seconds);
    speed.setMinimumHeight(a.dp(48));
    speed.setOnSeekBarChangeListener(
        new SeekBar.OnSeekBarChangeListener() {
          public void onProgressChanged(SeekBar v, int value, boolean user) {
            seconds = value;
            rate.setText(a.getString(R.string.scan_seconds, value));
            settings.edit().putInt("seconds", seconds).apply();
            schedule();
          }

          public void onStartTrackingTouch(SeekBar v) {}

          public void onStopTrackingTouch(SeekBar v) {}
        });
    a.add(body, speed);
    a.setContentView(root);
    open(HOME);
  }

  private TextView label(int size) {
    TextView v = new TextView(a);
    v.setTypeface(a.font);
    v.setTextSize(size);
    v.setTextColor(Main.INK);
    v.setGravity(Gravity.CENTER);
    a.add(body, v);
    return v;
  }

  private void open(int id) {
    page = id;
    index = 0;
    pending = false;
    items.clear();
    if (id == HOME) {
      Collections.addAll(items, INTRO);
      Collections.addAll(items, Words.titles);
    } else {
      if (id == SAVED) items.addAll(a.library.favorites());
      else items.addAll(a.library.category(id));
      items.add("ارجع");
    }
    render();
  }

  private boolean running() {
    return !closed && !paused && !calibrating && !playing && !pending;
  }

  private void schedule() {
    timer.removeCallbacks(advance);
    timer.removeCallbacks(cancel);
    if (running()) timer.postDelayed(advance, seconds * 1000L);
    else if (pending && !closed) timer.postDelayed(cancel, 5000);
  }

  private void render() {
    changed = SystemClock.elapsedRealtime();
    heading.setText(
        pending
            ? "أكّد بصوت ثاني"
            : page == HOME ? "اختار" : page == SAVED ? "المفضّلة" : Words.titles[page]);
    current.setText(items.get(index));
    a.paint(current, pending ? 0xff8a4b00 : Main.TEAL);
    next.setText(
        pending
            ? "بعد 5 ثواني يتلغى الاختيار"
            : "بعدها · " + items.get((index + 1) % items.size()));
    pause.setText(paused ? "كمّل" : "وقفة");
    mic.setText(input == null ? "فعّل الميكرو" : "سكّر الميكرو");
    schedule();
  }

  private boolean holding() {
    return current.isPressed();
  }

  private void cancelledHint() {
    hint.setText("تعدّينا للاختيار اللي بعدو");
  }

  private void advanceNow() {
    index = (index + 1) % items.size();
    render();
  }

  void choose(boolean byVoice) {
    if (closed || playing || (byVoice && (paused || calibrating))) return;
    if (calibrating) {
      closeMic();
      hint.setText("الميكرو مسكّر");
    }
    if (page == HOME && index >= 3) {
      open(index == 3 ? SAVED : index - 4);
      return;
    }
    if (page != HOME && index == items.size() - 1) {
      open(HOME);
      return;
    }
    if (byVoice && confirm.isChecked() && !pending) {
      pending = true;
      render();
      return;
    }
    say(items.get(index));
  }

  private void say(String phrase) {
    if (closed) return;
    timer.removeCallbacks(endSpeech);
    if (calibrating) {
      closeMic();
      mic.setText("فعّل الميكرو");
    }
    pending = false;
    if (input != null) input.block(true);
    a.stop();
    playing = true;
    schedule();
    scroll.scrollTo(0, 0);
    current.setText(phrase);
    heading.setText("الجملة");
    next.setText("");
    a.paint(current, Main.TEAL);
    hint.setText("");
    a.quick(phrase);
    poll();
  }

  private void poll() {
    timer.removeCallbacks(pollAgain);
    hint.setText(a.status.getText());
    if (a.speech.active()) {
      timer.postDelayed(pollAgain, 120);
      return;
    }
    timer.postDelayed(endSpeech, 1100);
  }

  private final Runnable pollAgain = this::poll;
  private final Runnable endSpeech = this::finished;

  private void finished() {
    playing = false;
    if (input != null) input.block(false);
    render();
  }

  private void stopSpeech() {
    timer.removeCallbacks(pollAgain);
    timer.removeCallbacks(endSpeech);
    a.stop();
    pending = false;
    if (calibrating) closeMic();
    hint.setText("توقّف الصوت");
    finished();
  }

  void togglePause() {
    if (!paused) {
      pause();
      return;
    }
    paused = false;
    hint.setText("المسح باللمس");
    render();
  }

  void pause() {
    permissionResult = false;
    paused = true;
    closeMic();
    stopSpeech();
    hint.setText("المسح واقف · الميكرو مسكّر");
  }

  void microphone() {
    if (input != null) {
      closeMic();
      hint.setText("الميكرو مسكّر");
      render();
      return;
    }
    pause();
    new AlertDialog.Builder(a)
        .setTitle("معايرة الميكرو")
        .setMessage(
            "اسكت ثانيتين، وبعد اعمل صوت مريح كيما «إيه» مرّة وحدة. الميكرو يسمع على التليفون من"
                + " غير ما يحفظ الصوت. أصوات الناس تنجم تختار بالغلط.")
        .setNegativeButton("ارجع", null)
        .setPositiveButton(
            "ابدأ",
            (d, w) -> {
              if (a.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                  == PackageManager.PERMISSION_GRANTED) startMic();
              else {
                waitingPermission = true;
                a.requestPermissions(new String[] {Manifest.permission.RECORD_AUDIO}, REQUEST);
              }
            })
        .show();
  }

  void permission(boolean granted) {
    if (!waitingPermission || closed) return;
    waitingPermission = false;
    if (!granted) {
      hint.setText("الميكرو موش متاح · تنجّم تكمّل باللمس");
      return;
    }
    permissionResult = true;
    resume();
  }

  void resume() {
    if (permissionResult && !closed && a.hasWindowFocus()) {
      permissionResult = false;
      startMic();
    }
  }

  private void startMic() {
    startSession(new MicInput(a.getApplicationContext(), this::event));
  }

  void startSession(SwitchInput session) {
    if (closed || input != null) return;
    scroll.scrollTo(0, 0);
    calibrating = true;
    paused = false;
    hint.setText("اسكت ثانيتين باش نقيسو الضجّة");
    input = session;
    render();
    input.start();
  }

  void event(SoundSwitch.Event e) {
    if (closed || paused || input == null) return;
    if (playing) {
      if (e == SoundSwitch.Event.RETRY || e == SoundSwitch.Event.TOO_NOISY) {
        closeMic();
        mic.setText("فعّل الميكرو");
        paused = true;
      }
      return;
    }
    switch (e) {
      case SAMPLE:
        hint.setText("توّا اعمل صوت مريح مرّة وحدة");
        break;
      case READY:
        calibrating = false;
        hint.setText("الميكرو يخدم · اعمل صوت للاختيار");
        render();
        break;
      case PRESS:
        if (SystemClock.elapsedRealtime() - changed >= 180) choose(true);
        break;
      case TOO_NOISY:
        pause();
        hint.setText("فمّا ضجّة · عاود في بلاصة أهدى");
        break;
      case RETRY:
        pause();
        hint.setText("ما نجّمتش نميّز الصوت · عاود ولا كمّل باللمس");
        break;
      default:
        break;
    }
  }

  private void closeMic() {
    if (input != null) {
      input.close();
    }
    input = null;
    pending = false;
    calibrating = false;
  }

  void close() {
    closed = true;
    closeMic();
    timer.removeCallbacksAndMessages(null);
    a.stop();
  }
}
