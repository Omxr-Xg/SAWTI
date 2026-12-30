package tn.sawti;

import android.app.AlertDialog;
import android.content.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

final class Hommage {
  static final List<String> ORIGINALS =
      Collections.unmodifiableList(
          Arrays.asList(
              "إن شاء الله",
              "وربّي معاكم إن شاء الله يا ربّ",
              "Merci, c’est très gentil",
              "شكراً لكِ",
              "À la prochaine إن شاء الله",
              "وربّي يفرحك بوليدك ويعطيك الصحّة وشكراً"));

  static boolean original(String id) {
    return id != null && id.matches("sawti:12[4-9]");
  }

  final Map<String, String> clips = new LinkedHashMap<>();
  final Set<String> approved = new HashSet<>();
  private final SharedPreferences decisions;

  Hommage(Context context) {
    decisions = context.getSharedPreferences("review09", Context.MODE_PRIVATE);
    try (BufferedReader labels = reader(context, "catalogue.txt");
        BufferedReader checked = reader(context, "controle.txt")) {
      String line;
      int i = 0;
      while ((line = labels.readLine()) != null) {
        ++i;
        if (!line.isEmpty()) clips.put(line, "sawti:" + i);
      }
      for (int j = 0; j < ORIGINALS.size(); j++) clips.put(ORIGINALS.get(j), "sawti:" + (124 + j));
      while ((line = checked.readLine()) != null) approved.add("sawti:" + line);
    } catch (IOException missing) {
      clips.clear();
      approved.clear();
    }
  }

  private static BufferedReader reader(Context a, String file) throws IOException {
    return new BufferedReader(
        new InputStreamReader(a.getAssets().open("prive/" + file), StandardCharsets.UTF_8));
  }

  String lookup(String label) {
    String id = clips.get(label);
    return id != null && decisions.getInt(id, 0) >= 0 ? id : null;
  }

  boolean pending(String id) {
    return id != null
        && id.startsWith("sawti:")
        && !approved.contains(id)
        && decisions.getInt(id, 0) == 0;
  }

  void review(Main a) {
    a.stop();
    ArrayList<String> order =
        new ArrayList<>(Arrays.asList("إي", "لا", Main.HELP, "صعيب عليّا نتنفّس"));
    for (String name : clips.keySet()) if (!order.contains(name)) order.add(name);
    order.retainAll(clips.keySet());
    String[] titles = new String[order.size()];
    for (int i = 0; i < titles.length; i++) {
      String name = order.get(i);
      titles[i] = (lookup(name) == null ? "×  " : pending(clips.get(name)) ? "○  " : "✓  ") + name;
    }
    new AlertDialog.Builder(a)
        .setTitle("صوت أمّي · ○ يلزم مراجعة")
        .setItems(titles, (d, i) -> inspect(a, order.get(i)))
        .setNegativeButton("ارجع", null)
        .show();
  }

  private void inspect(Main a, String name) {
    String id = clips.get(name);
    AlertDialog dialog =
        new AlertDialog.Builder(a)
            .setTitle(name)
            .setMessage(
                original(id)
                    ? "تسجيل أصلي من صوت أمّي. تنجّم تعطّلو وقت تحبّ."
                    : "هذا صوت مولّد. تثبّت من الكلمات والمعنى. تنجّم توقف التسجيل كان فيه غلطة.")
            .setPositiveButton("صحيح", (d, w) -> decisions.edit().putInt(id, 1).apply())
            .setNegativeButton("عطّل التسجيل", (d, w) -> decisions.edit().putInt(id, -1).apply())
            .setNeutralButton("عاود اسمع", null)
            .create();
    dialog.setOnDismissListener(d -> a.stop());
    dialog.show();
    dialog
        .getButton(AlertDialog.BUTTON_NEUTRAL)
        .setOnClickListener(v -> a.speech.speak(name, id, false));
    a.speech.speak(name, id, false);
  }
}
