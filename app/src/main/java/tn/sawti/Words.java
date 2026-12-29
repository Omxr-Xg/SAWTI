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
      "ما عادش نحب"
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
      "سخنت"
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
      "نحب نروّح"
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
      "أنا خايفة"
    },
    {"نحب دوايا", "نحب الزيت", "نحب العسل"}
  };

  static String key(String s) {
    return s.replaceAll("[ً-ْـ]", "").replaceAll("[أإآ]", "ا").replaceAll("\\s+", " ").trim();
  }

  static List<String> suggest(String query, Collection<String> saved) {
    return new Index(saved).search(query);
  }

  static final class Index {
    private final Map<String, String> entries = new LinkedHashMap<>();

    Index(Collection<String> saved) {
      for (String phrase : saved) add(phrase);
      for (String[] group : groups) for (String phrase : group) add(phrase);
    }

    private void add(String phrase) {
      String normalized = key(phrase);
      if (!normalized.isEmpty()) entries.putIfAbsent(normalized, phrase);
    }

    List<String> search(String query) {
      String q = key(query);
      List<String> result = new ArrayList<>(4);
      for (boolean prefix : new boolean[] {true, false}) {
        for (Map.Entry<String, String> item : entries.entrySet()) {
          String k = item.getKey();
          if (k.equals(q) || !k.contains(q) || k.startsWith(q) != prefix) continue;
          result.add(item.getValue());
          if (result.size() == 4) return result;
        }
      }
      return result;
    }
  }
}
