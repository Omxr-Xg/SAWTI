package tn.sawti;

import java.util.*;

class Words {
  static final String[] titles = {"الماكلة", "راحتي", "صحّتي", "الدار", "نحكيو", "مشاعري", "المرض"};
  static final String[][] groups = {
    {
      "نحب نشرب شوية ماء",
      "نحب ناكل",
      "شنوّة فما للماكلة؟",
      "شبعت",
      "ما نحبّش ناكل توّا",
      "نحب قهوة",
      "نحب تاي",
      "سخون برشا",
      "زيدني شوية",
      "أنا جيعانة",
      "ما عادش نحب",
      "نحب نشرب",
      "نحب كاس ماء",
      "نحب قهوة بالحليب",
      "نحب نفطر",
      "نحب شوية غلّة",
      "ما نحبّش توّا",
      "يكفّي هكّا"
    },
    {
      "بدّللي قعدتي",
      "نحب نمشي للحمّام",
      "نحب نرتاح",
      "غطّيني",
      "سخانة برشا",
      "بردانة",
      "صلّحلي المخدّة",
      "نحب نرقد",
      "حلّ الشباك",
      "بردت",
      "سخنت",
      "نحب نقعد",
      "نحب نتمدّد",
      "نحب نخرج شوية",
      "حلّلي الشباك بالله",
      "بدّللي المخدّة",
      "نحب نغسل وجهي",
      "نحب نبدّل حوايجي"
    },
    {
      "يوجعني",
      "راسي يوجع فيّا",
      "ظهري يوجع فيّا",
      "كرشي توجع فيّا",
      "تعبت",
      "موش مرتاحة",
      "صعيب عليّا نتنفّس",
      "نحب نحكي مع الطبيب",
      "لاباس عليّا",
      "نحسّ بوجيعة",
      "نحب نمشي للطبيب",
      "نحب دوايا",
      "نحب نمشي للبيت متاع الراحة"
    },
    {
      "أعطيني التليفون",
      "قرّبلي الشارجور",
      "حلّ الباب",
      "سكّر الباب",
      "طفّي الضوّ",
      "شعّل الضوّ",
      "نقّص في الصوت",
      "علّي في الصوت",
      "جيبلي ورقة وستيلو",
      "سكّر الضوّ",
      "وين تليفوني؟",
      "نحب نروّح",
      "قرّبلي الطاولة",
      "سكّر الشباك",
      "أعطيني الريموت",
      "نحب نتفرّج في التلفزة",
      "وين النظّارات؟",
      "جيبلي منديل",
      "حلّ الستار"
    },
    {
      "نحب نحكي معاك",
      "ما فهمتنيش",
      "استنّى شوية",
      "عاودلي بالله",
      "شنوّة عملت اليوم؟",
      "كيفاش حالك؟",
      "خلّيني نكمّل",
      "موش هذا قصدي",
      "احكيلي أكثر",
      "عاود قولها",
      "بالشوية، يعيشك",
      "نحب نحكي مع ولدي",
      "عندي حاجة نقولهالك",
      "اسمعني للآخر",
      "ما فهمتش",
      "موش هكّا",
      "إي بالضبط",
      "شنوّة أخباركم؟",
      "شنوّة صار؟",
      "وقتاش تروّح؟",
      "خلّيني نخمّم",
      "استنّى نكتبلك",
      "ما تستعجلنيش",
      "نحب نسقسيك",
      "أحكي بشويّة",
      "برا ارتاح",
      "صباح الخير",
      "تصبح على خير",
      "بالشفاء",
      "عسلامة",
      "بالسلامة",
      "يعطيك الصحّة"
    },
    {
      "نحبّك برشا",
      "توحّشتك",
      "ربي يفضّلك",
      "فرحانة",
      "مقلقة",
      "خايفة",
      "اقعد بحذايا",
      "نحب نقعد وحدي شوية",
      "يعطيك الصحّة",
      "أنا فرحانة",
      "أنا مقلقة",
      "أنا خايفة",
      "نحب نقعد معاكم",
      "ضحّكتني",
      "فرحت كي شفتك",
      "ربي يحفظكم",
      "ما تقلقش عليّا",
      "نحب نسمع صوتك",
      "أما توحّشتكم"
    },
    {"نحب دوايا", "نحب الزيت", "نحب العسل"}
  };

  static String key(String s) {
    return s.replaceAll("[ً-ْـ]", "").replaceAll("[أإآ]", "ا").replaceAll("\\s+", " ").trim();
  }

  static List<String> suggest(String query, Collection<String> saved) {
    return new Index(saved).search(query);
  }

  // Search keys never replace the user's wording or the exact key for an audio binding.
  private static String spelling(String s) {
    return key(s)
        .replaceAll("[؟،!,.…]+", " ")
        .replaceAll("\\s+", " ")
        .trim()
        .replace("تلفون", "تليفون")
        .replace("مانحبش", "ما نحبش")
        .replace("منحبش", "ما نحبش")
        .replaceAll("(^| )مش(?= |$)", "$1موش");
  }

  static final class Index {
    private final Map<String, Entry> entries = new LinkedHashMap<>();

    private static final class Entry {
      final String text, normalized, compact;
      final String[] tokens;
      final boolean medical;

      Entry(String text, boolean medical) {
        this.text = text;
        this.normalized = spelling(text);
        compact = normalized.replace(" ", "");
        tokens = normalized.split(" ");
        this.medical = medical;
      }
    }

    Index(Collection<String> saved) {
      Set<String> medical = new HashSet<>(Arrays.asList(groups[2]));
      Collections.addAll(medical, groups[6]);
      for (String text : saved) add(text, medical.contains(text));
      for (int i = 0; i < groups.length; i++)
        for (String text : groups[i]) add(text, medical.contains(text));
    }

    private void add(String phrase, boolean medical) {
      String normalized = key(phrase);
      if (!normalized.isEmpty()) entries.putIfAbsent(normalized, new Entry(phrase, medical));
    }

    private static boolean oneMissing(String typed, String word) {
      if (typed.length() < 4
          || word.length() != typed.length() + 1
          || typed.charAt(0) != word.charAt(0)
          || word.endsWith("ش")) return false;
      int i = 0;
      while (i < typed.length() && typed.charAt(i) == word.charAt(i)) i++;
      return word.regionMatches(i + 1, typed, i, typed.length() - i);
    }

    private static int rank(Entry e, String q, String joined, String[] query) {
      String k = e.normalized;
      if (q.isEmpty()) return 0;
      if (q.startsWith("نحب") && (k.startsWith("ما ") || k.startsWith("موش "))) return -1;
      if (k.startsWith(q)) return 0;
      // Derja shorthand, e.g. نح نش ما. Keep all typed prefixes in order.
      if (query.length >= 2
          && query[0].length() >= 2
          && e.tokens[0].startsWith(query[0])
          && !e.tokens[0].equals("ما")
          && !e.tokens[0].equals("موش")) {
        int j = 1;
        for (int i = 1; i < e.tokens.length && j < query.length; i++) {
          if (e.tokens[i].equals("ما") || e.tokens[i].equals("موش")) break;
          if (e.tokens[i].startsWith(query[j])) j++;
        }
        if (j == query.length) return 1;
      }
      if (e.compact.startsWith(joined)) return 1;
      if (k.contains(q)) return 2;
      if (query.length > e.tokens.length) return -1;
      int at = 0;
      boolean fuzzy = false;
      for (int n = 0; n < query.length; n++) {
        String token = query[n];
        boolean found = false;
        while (at < e.tokens.length) {
          String word = e.tokens[at++];
          if (word.equals(token) || (n == query.length - 1 && word.startsWith(token))) {
            found = true;
            break;
          }
          if (!e.medical && !fuzzy && oneMissing(token, word)) {
            fuzzy = true;
            found = true;
            break;
          }
          if (n == 0 && (token.equals("ما") || token.equals("موش"))) return -1;
        }
        if (!found) return -1;
      }
      return fuzzy ? 4 : 3;
    }

    List<String> search(String query) {
      return search(query, Collections.emptyMap(), Collections.emptySet());
    }

    List<String> search(String query, Map<String, Integer> counts, Set<String> stars) {
      String q = spelling(query), joined = q.replace(" ", "");
      String[] tokens = q.split(" ");
      List<String> result = new ArrayList<>(4);
      int[] scores = new int[4];
      for (Entry e : entries.values()) {
        if (e.text.equals(query.trim())) continue;
        int rank = rank(e, q, joined, tokens);
        if (rank < 0) continue;
        int score =
            rank * 100
                - (stars.contains(e.text) ? 40 : 0)
                - Math.min(30, counts.getOrDefault(e.text, 0));
        int pos = 0;
        while (pos < result.size() && scores[pos] <= score) pos++;
        if (pos >= 4) continue;
        if (result.size() == 4) result.remove(3);
        for (int j = result.size(); j > pos; j--) scores[j] = scores[j - 1];
        scores[pos] = score;
        result.add(pos, e.text);
      }
      return result;
    }
  }
}
