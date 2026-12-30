package tn.sawti;

import java.util.*;

// One instance per activity, confined to the UI thread. Only explicit saves persist.
final class Library {
  interface Store {
    Map<String, ?> load();

    void apply(Map<String, Object> updates); // null removes a key

    void release(String uri);
  }

  private final Store store;
  private Words.Index index;
  private final Map<String, Integer> counts = new HashMap<>();

  Set<String> recordings() {
    Set<String> result = new TreeSet<>();
    for (String key : data.keySet()) if (key.startsWith("clip:")) result.add(key.substring(5));
    return result;
  }

  // Optional, independent of the older catalogue frequency setting.
  private String last;
  private long lastAt;
  private final Map<String, String> ids = new LinkedHashMap<>();

  boolean contextual() {
    return Boolean.TRUE.equals(data.get("contextual"));
  }

  void contextual(boolean on) {
    Map<String, Object> changes = new HashMap<>();
    changes.put("contextual", on);
    if (!on) {
      for (String k : data.keySet()) if (k.startsWith("ctx:")) changes.put(k, null);
      resetSession();
    }
    save(changes);
  }

  void resetSession() {
    last = null;
    lastAt = 0;
  }

  private static int period(int hour) {
    return hour < 5 || hour >= 22 ? 0 : hour < 12 ? 1 : hour < 17 ? 2 : 3;
  }

  private int value(String k) {
    return (Integer) data.getOrDefault(k, 0);
  }

  private void increment(String k, Map<String, Object> changes) {
    changes.put(k, Math.min(100, value(k) + 1));
  }

  private String recent(long now) {
    return now >= lastAt && now - lastAt < 300000000000L ? last : null;
  }

  void observe(String text, int hour, long now) {
    if (!contextual()) return;
    String id = ids.get(text);
    if (id == null) {
      resetSession();
      return;
    }
    Map<String, Object> updates = new HashMap<>();
    increment("ctx:t" + period(hour) + ":" + id, updates);
    String prior = recent(now);
    if (prior != null && !prior.equals(id)) increment("ctx:p:" + prior + ":" + id, updates);
    last = id;
    lastAt = now;
    data.putAll(updates);
    store.apply(updates);
  }

  List<String> predictions() {
    return predictions(Calendar.getInstance().get(Calendar.HOUR_OF_DAY), System.nanoTime());
  }

  List<String> predictions(int hour, long now) {
    List<String> result = new ArrayList<>();
    if (!contextual()) return result;
    String prev = recent(now);
    Map<String, Integer> scores = new HashMap<>();
    for (Map.Entry<String, String> row : ids.entrySet()) {
      String id = row.getValue();
      if (id.equals(prev)) continue;
      int t = value("ctx:t" + period(hour) + ":" + id);
      int pair = prev == null ? 0 : value("ctx:p:" + prev + ":" + id);
      if (t < 2 && pair < 2) continue;
      scores.put(row.getKey(), (pair >= 2 ? 200 + pair : 0) + t);
      result.add(row.getKey());
    }
    result.sort((a, b) -> Integer.compare(scores.get(b), scores.get(a)));
    return result.subList(0, Math.min(2, result.size()));
  }

  private void forget(String phrase, Map<String, Object> changes) {
    String id = ids.remove(phrase);
    if (id == null) return;
    if (id.equals(last)) resetSession();
    for (String k : data.keySet())
      if (k.startsWith("ctx:") && (k.endsWith(":" + id) || k.startsWith("ctx:p:" + id + ":")))
        changes.put(k, null);
  }

  private void identify(String text) {
    ids.computeIfAbsent(
        text,
        k ->
            UUID.nameUUIDFromBytes(k.getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString());
  }

  Set<String> personalPhrases() {
    return new TreeSet<>(custom.keySet());
  }

  int topic(String text) {
    return custom.getOrDefault(text, -1);
  }

  boolean learning() {
    return Boolean.TRUE.equals(data.get("learning"));
  }

  void learn(boolean on) {
    Map<String, Object> changes = new HashMap<>();
    changes.put("learning", on);
    if (!on) {
      for (String key : data.keySet()) if (key.startsWith("count:")) changes.put(key, null);
      counts.clear();
    }
    save(changes);
  }

  // Only count explicit choices from the built-in catalogue. No free text, audio or timestamps.
  void chosen(String phrase) {
    if (contextual())
      observe(phrase, Calendar.getInstance().get(Calendar.HOUR_OF_DAY), System.nanoTime());
    if (!learning()) return;
    for (String[] group : Words.groups)
      for (String word : group)
        if (word.equals(phrase)) {
          int n = Math.min(30, counts.getOrDefault(word, 0) + 1);
          counts.put(word, n);
          String key = "count:" + word;
          data.put(key, n);
          store.apply(Collections.singletonMap(key, n));
          return;
        }
  }

  private final Map<String, Object> data;
  private final SortedSet<String> stars = new TreeSet<>();
  private final Map<String, Integer> custom = new TreeMap<>();

  Library(Store store) {
    this.store = store;
    data = new HashMap<>(store.load());
    for (String[] group : Words.groups) for (String text : group) identify(text);
    for (String key : data.keySet()) if (key.startsWith("custom:")) identify(key.substring(7));
    if (learning())
      for (String key : data.keySet())
        if (key.startsWith("count:")) counts.put(key.substring(6), (Integer) data.get(key));
    Object favorites = data.get("favorites");
    if (favorites instanceof Set) {
      for (Object item : (Set<?>) favorites) stars.add((String) item);
    } else {
      Collections.addAll(stars, "نحب نشرب شوية ماء", "ما فهمتنيش", "نحب نحكي معاك");
    }
    for (String key : data.keySet())
      if (key.startsWith("custom:")) custom.put(key.substring(7), (Integer) data.get(key));
  }

  private void save(Map<String, Object> changes) {
    store.apply(changes);
    index = null;
    for (String key : changes.keySet()) {
      Object value = changes.get(key);
      if (value == null) data.remove(key);
      else data.put(key, value);
    }
  }

  boolean simple() {
    return Boolean.TRUE.equals(data.get("simple"));
  }

  void setSimple(boolean value) {
    save(Collections.singletonMap("simple", value));
  }

  Set<String> favorites() {
    return Collections.unmodifiableSet(stars);
  }

  boolean personal(String text) {
    return custom.containsKey(text);
  }

  void toggle(String text) {
    String s = text.trim();
    if (Words.key(s).isEmpty()) return;
    if (!stars.remove(s)) stars.add(s);
    save(Collections.singletonMap("favorites", new HashSet<>(stars)));
  }

  List<String> category(int index) {
    List<String> result = new ArrayList<>();
    for (String s : custom.keySet()) if (custom.get(s) == index) result.add(s);
    Collections.addAll(result, Words.groups[index]);
    return result;
  }

  List<String> suggest(String query) {
    if (index == null) {
      Set<String> candidates = new LinkedHashSet<>(stars);
      candidates.addAll(custom.keySet());
      index = new Words.Index(candidates);
    }
    return index.search(query, counts, stars);
  }

  String clip(String text) {
    return (String) data.get("clip:" + text.trim());
  }

  void link(String text, String uri) {
    if (Words.key(text).isEmpty()) throw new IllegalArgumentException();
    String old = clip(text);
    save(Collections.singletonMap("clip:" + text.trim(), uri));
    releaseUnused(old);
  }

  private void releaseUnused(String uri) {
    if (uri != null && !data.containsValue(uri)) store.release(uri);
  }

  // Editing the text invalidates recordings. Never speak an old recording for new words.
  boolean put(String original, String text, int category) {
    String s = text.trim();
    String key = Words.key(s);
    if (category < 0
        || category >= Words.groups.length
        || key.isEmpty()
        || (original != null && !personal(original))) return false;
    for (String[] group : Words.groups)
      for (String word : group) if (Words.key(word).equals(key)) return false;
    for (String word : custom.keySet())
      if (!word.equals(original) && Words.key(word).equals(key)) return false;
    Map<String, Object> changes = new HashMap<>();
    boolean renamed = original != null && !original.equals(s);
    String old = renamed ? clip(original) : null;
    if (renamed) {
      forget(original, changes);
      custom.remove(original);
      changes.put("custom:" + original, null);
      changes.put("clip:" + original, null);
      if (stars.remove(original)) {
        stars.add(s);
        changes.put("favorites", new HashSet<>(stars));
      }
    }
    identify(s);
    custom.put(s, category);
    changes.put("custom:" + s, category);
    save(changes);
    releaseUnused(old);
    return true;
  }

  void delete(String s) {
    if (!personal(s)) return;
    String old = clip(s);
    custom.remove(s);
    stars.remove(s);
    Map<String, Object> changes = new HashMap<>();
    forget(s, changes);
    changes.put("custom:" + s, null);
    changes.put("clip:" + s, null);
    changes.put("favorites", new HashSet<>(stars));
    save(changes);
    releaseUnused(old);
  }
}
