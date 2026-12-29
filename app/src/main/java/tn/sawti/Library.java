package tn.sawti;

import java.util.*;

// One instance per activity, confined to the UI thread. Only explicit saves persist.
final class Library {
    interface Store {
        Map<String,?> load();
        void apply(Map<String,Object> updates); // null removes a key
        void release(String uri);
    }

    private final Store store;
    private final Map<String,Object> data;
    private final SortedSet<String> stars = new TreeSet<>();
    private final Map<String,Integer> custom = new TreeMap<>();

    Library(Store store) {
        this.store = store;
        data = new HashMap<>(store.load());
        Object favorites = data.get("favorites");
        if (favorites instanceof Set) {
            for (Object item : (Set<?>)favorites) stars.add((String)item);
        } else {
            Collections.addAll(stars,"نحب نشرب شوية ماء","ما فهمتنيش","نحب نحكي معاك");
        }
        for (String key : data.keySet())
            if (key.startsWith("custom:")) custom.put(key.substring(7),(Integer)data.get(key));
    }

    private void save(Map<String,Object> changes) {
        store.apply(changes);
        for (String key : changes.keySet()) {
            Object value = changes.get(key);
            if (value == null) data.remove(key);
            else data.put(key,value);
        }
    }

    boolean simple() { return Boolean.TRUE.equals(data.get("simple")); }
    void setSimple(boolean value) { save(Collections.singletonMap("simple",value)); }
    Set<String> favorites() { return Collections.unmodifiableSet(stars); }
    boolean personal(String text) { return custom.containsKey(text); }

    void toggle(String text) {
        String s = text.trim();
        if (Words.key(s).isEmpty()) return;
        if (!stars.remove(s)) stars.add(s);
        save(Collections.singletonMap("favorites",new HashSet<>(stars)));
    }

    List<String> category(int index) {
        List<String> result = new ArrayList<>();
        for (String s : custom.keySet()) if (custom.get(s)==index) result.add(s);
        Collections.addAll(result,Words.groups[index]);
        return result;
    }

    List<String> suggest(String query) {
        Set<String> candidates = new LinkedHashSet<>(stars);
        candidates.addAll(custom.keySet());
        return Words.suggest(query,candidates);
    }

    String clip(String text) { return (String)data.get("clip:"+text.trim()); }

    void link(String text,String uri) {
        if (Words.key(text).isEmpty()) throw new IllegalArgumentException();
        String old = clip(text);
        save(Collections.singletonMap("clip:"+text.trim(),uri));
        releaseUnused(old);
    }

    private void releaseUnused(String uri) {
        if (uri!=null && !data.containsValue(uri)) store.release(uri);
    }

    // Editing the text invalidates recordings. Never speak an old recording for new words.
    boolean put(String original,String text,int category) {
        String s = text.trim();
        String key = Words.key(s);
        if (category<0 || category>=Words.groups.length || key.isEmpty()
            || (original!=null && !personal(original))) return false;
        for (String[] group : Words.groups)
            for (String word : group) if (Words.key(word).equals(key)) return false;
        for (String word : custom.keySet())
            if (!word.equals(original) && Words.key(word).equals(key)) return false;
        Map<String,Object> changes = new HashMap<>();
        boolean renamed = original!=null && !original.equals(s);
        String old = renamed ? clip(original) : null;
        if (renamed) {
            custom.remove(original);
            changes.put("custom:"+original,null);
            changes.put("clip:"+original,null);
            if (stars.remove(original)) {
                stars.add(s);
                changes.put("favorites",new HashSet<>(stars));
            }
        }
        custom.put(s,category);
        changes.put("custom:"+s,category);
        save(changes);
        releaseUnused(old);
        return true;
    }

    void delete(String s) {
        if (!personal(s)) return;
        String old = clip(s);
        custom.remove(s);
        stars.remove(s);
        Map<String,Object> changes = new HashMap<>();
        changes.put("custom:"+s,null);
        changes.put("clip:"+s,null);
        changes.put("favorites",new HashSet<>(stars));
        save(changes);
        releaseUnused(old);
    }
}
