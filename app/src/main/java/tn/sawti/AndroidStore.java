package tn.sawti;

import android.content.*;
import android.net.Uri;
import java.io.*;
import java.util.*;

final class AndroidStore implements Library.Store {
  private final SharedPreferences prefs;
  private final ContentResolver resolver;
  private final File directory;

  static String saveAudio(Context context, byte[] bytes) throws IOException {
    File file = File.createTempFile("voice-", ".audio", context.getFilesDir());
    try (FileOutputStream out = new FileOutputStream(file)) {
      out.write(bytes);
    } catch (IOException e) {
      file.delete();
      throw e;
    }
    return Uri.fromFile(file).toString();
  }

  AndroidStore(Context context) {
    directory = context.getFilesDir();
    prefs = context.getSharedPreferences("local", Context.MODE_PRIVATE);
    resolver = context.getContentResolver();
  }

  public Map<String, ?> load() {
    return prefs.getAll();
  }

  @SuppressWarnings("unchecked")
  public void apply(Map<String, Object> updates) {
    SharedPreferences.Editor editor = prefs.edit();
    for (String key : updates.keySet()) {
      Object value = updates.get(key);
      if (value == null) editor.remove(key);
      else if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
      else if (value instanceof Integer) editor.putInt(key, (Integer) value);
      else if (value instanceof Set) editor.putStringSet(key, (Set<String>) value);
      else editor.putString(key, (String) value);
    }
    editor.apply();
  }

  public void release(String uri) {
    Uri value = Uri.parse(uri);
    if ("file".equals(value.getScheme())) {
      if (value.getPath() == null) return;
      File file = new File(value.getPath());
      if (directory.equals(file.getParentFile()) && file.getName().startsWith("voice-"))
        file.delete();
      return;
    }
    try {
      resolver.releasePersistableUriPermission(
          Uri.parse(uri), Intent.FLAG_GRANT_READ_URI_PERMISSION);
    } catch (SecurityException ignored) {
      /* Already revoked by the provider. */
    }
  }
}
