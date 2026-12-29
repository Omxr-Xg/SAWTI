package tn.sawti;

import android.content.*;
import android.net.Uri;
import java.util.*;

final class AndroidStore implements Library.Store {
    private final SharedPreferences prefs;
    private final ContentResolver resolver;

    AndroidStore(Context context) {
        prefs = context.getSharedPreferences("local",Context.MODE_PRIVATE);
        resolver = context.getContentResolver();
    }

    public Map<String,?> load() { return prefs.getAll(); }

    @SuppressWarnings("unchecked")
    public void apply(Map<String,Object> updates) {
        SharedPreferences.Editor editor = prefs.edit();
        for (String key : updates.keySet()) {
            Object value = updates.get(key);
            if (value==null) editor.remove(key);
            else if (value instanceof Boolean) editor.putBoolean(key,(Boolean)value);
            else if (value instanceof Integer) editor.putInt(key,(Integer)value);
            else if (value instanceof Set) editor.putStringSet(key,(Set<String>)value);
            else editor.putString(key,(String)value);
        }
        editor.apply();
    }

    public void release(String uri) {
        try {
            resolver.releasePersistableUriPermission(Uri.parse(uri),Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (SecurityException ignored) { /* Already revoked by the provider. */ }
    }
}
