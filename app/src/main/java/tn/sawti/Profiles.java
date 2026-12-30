package tn.sawti;

import android.content.*;
import android.util.Base64;
import java.io.*;
import java.util.*;
import org.json.*;

final class Profiles {
  final String name, transcript;
  final byte[] tokens;

  Profiles(String name, String transcript, byte[] tokens) throws IOException {
    if (name.trim().isEmpty()
        || name.length() > 32
        || transcript.trim().isEmpty()
        || transcript.length() > 140
        || tokens.length % 16 != 0
        || tokens.length < 400
        || tokens.length > 3200) throw new IOException();
    this.name = name;
    this.transcript = transcript;
    this.tokens = tokens;
  }

  static SharedPreferences store(Context c) {
    return c.getSharedPreferences("profiles1", 0);
  }

  static String id(Context c) {
    return store(c).getString("selected", "");
  }

  static Profiles active(Context c) throws Exception {
    return read(c, id(c));
  }

  static Profiles read(Context c, String key) throws Exception {
    if (key.isEmpty()) return null;
    JSONObject x = new JSONObject(store(c).getString("v" + key, ""));
    return new Profiles(
        x.getString("name"),
        x.getString("text"),
        Base64.decode(x.getString("data"), Base64.NO_WRAP));
  }

  String save(Context c) throws Exception {
    String key = UUID.randomUUID().toString();
    String json =
        new JSONObject()
            .put("name", name)
            .put("text", transcript)
            .put("data", Base64.encodeToString(tokens, Base64.NO_WRAP))
            .toString();
    if (!store(c).edit().putString("v" + key, json).commit()) throw new IOException();
    return key;
  }

  static void select(Context c, String key) {
    PhoneVoice.unload();
    store(c).edit().putString("selected", key).apply();
    if (!key.isEmpty()) PhoneVoice.use(c, true);
  }

  static void remove(Context c, String key) {
    if (key.equals(id(c))) select(c, "");
    store(c).edit().remove("v" + key).apply();
  }

  static DerjaEngine engine(Context c, Profiles p) throws Exception {
    File dir = PhoneVoice.dir(c);
    InputStream bpe = c.getAssets().open("bpe.bin");
    if (p == null) return new DerjaEngine(dir, bpe, c.getAssets().open("voice.bin"));
    return new DerjaEngine(
        dir, bpe, new ByteArrayInputStream(p.tokens), p.tokens.length / 16, p.transcript);
  }
}
