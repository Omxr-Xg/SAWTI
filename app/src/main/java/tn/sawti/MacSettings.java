package tn.sawti;

import android.app.AlertDialog;
import android.content.*;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;

final class MacSettings {
  static SharedPreferences prefs(Context a) {
    return a.getSharedPreferences("macVoice", Context.MODE_PRIVATE);
  }

  static String get(Context a) {
    return prefs(a).getString("pair", null);
  }

  private static EditText field(Main a, String hint) {
    EditText input = new EditText(a);
    input.setTextDirection(View.TEXT_DIRECTION_LTR);
    input.setHint(hint);
    return input;
  }

  static void menu(Main a) {
    a.stop();
    EditText host = field(a, "192.168.1.10");
    host.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
    AlertDialog.Builder b =
        new AlertDialog.Builder(a)
            .setTitle("صوتي مع الماك · BETA")
            .setMessage(
                "الكلام اللي ما عندوش تسجيل يتبعث مشفّر للماك وقت تطلب القراءة. اكتب عنوان الماك"
                    + " على نفس الويفي.")
            .setView(host)
            .setNegativeButton("ارجع", null)
            .setPositiveButton("اربط", (d, w) -> connect(a, host.getText().toString().trim()));
    if (get(a) != null)
      b.setNeutralButton(
          "افصل الماك",
          (d, w) -> {
            prefs(a).edit().remove("pair").apply();
            a.status.setText("فصلنا الماك");
          });
    b.show();
  }

  static void connect(Main a, String ip) {
    a.status.setText("نلوّج على الماك…");
    new Thread(
            () -> {
              try {
                MacLink link = MacLink.discover(ip);
                String mark = link.fingerprint();
                a.runOnUiThread(
                    () -> {
                      if (a.isFinishing() || a.isDestroyed()) return;
                      EditText pin = field(a, "000000");
                      pin.setInputType(
                          InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
                      new AlertDialog.Builder(a)
                          .setTitle(mark)
                          .setMessage(
                              "تثبّت اللي الحروف والأرقام كيف كيف على الماك. كان نفسهم، اكتب الكود"
                                  + " من 6 أرقام.")
                          .setView(pin)
                          .setNegativeButton("ارجع", null)
                          .setPositiveButton(
                              "فعّل", (d, w) -> activate(a, link, pin.getText().toString().trim()))
                          .show();
                    });
              } catch (Exception e) {
                a.runOnUiThread(() -> a.status.setText("تثبّت من عنوان الماك والويفي"));
              }
            })
        .start();
  }

  static void activate(Main a, MacLink link, String pin) {
    new Thread(
            () -> {
              try {
                String settings = link.pair(pin);
                prefs(a).edit().putString("pair", settings).apply();
                a.runOnUiThread(() -> a.status.setText("تمّ الربط، جرّب جملة جديدة"));
              } catch (Exception e) {
                a.runOnUiThread(() -> a.status.setText("تثبّت من الكود ولا عاود شغّل الماك"));
              }
            })
        .start();
  }
}
