package tn.sawti;

import java.util.*;

class Words {
    static final String[] titles = {"💧 الماكلة","🌿 راحتي","🩺 صحّتي","🏠 الدار","💬 نحكيو","❤️ مشاعري"};
    static final String[][] groups = {
        {"نحب نشرب شوية ماء","نحب ناكل","شنوّة فما للماكلة؟","شبعت","ما نحبّش ناكل توّا","نحب قهوة","نحب تاي","سخون برشا","زيدني شوية"},
        {"بدّللي قعدتي","نحب نمشي للحمّام","نحب نرتاح","غطّيني","سخانة برشا","بردانة","صلّحلي المخدّة","نحب نرقد","حلّ الشباك"},
        {"يوجعني","راسي يوجع فيّا","ظهري يوجع فيّا","كرشي توجع فيّا","تعبت","موش مرتاحة","صعيب عليّا نتنفّس","نحب نحكي مع الطبيب","لاباس عليّا"},
        {"أعطيني التليفون","قرّبلي الشارجور","حلّ الباب","سكّر الباب","طفّي الضوّ","شعّل الضوّ","نقّص في الصوت","علّي في الصوت","جيبلي ورقة وستيلو"},
        {"نحب نحكي معاك","ما فهمتنيش","استنّى شوية","عاودلي بالله","شنوّة عملت اليوم؟","كيفاش حالك؟","خلّيني نكمّل","موش هذا قصدي","احكيلي أكثر"},
        {"نحبّك برشا","توحّشتك","ربي يفضّلك","فرحانة","مقلقة","خايفة","اقعد بحذايا","نحب نقعد وحدي شوية","يعطيك الصحّة"}
    };
    static String key(String s) {
        return s.replaceAll("[ً-ْـ]","").replaceAll("[أإآ]","ا").replaceAll("\\s+"," ").trim();
    }
    static List<String> suggest(String query, Collection<String> saved) {
        String q = key(query);
        Set<String> all = new LinkedHashSet<>(saved);
        for (String[] group : groups) Collections.addAll(all,group);
        List<String> result = new ArrayList<>();
        for (boolean prefix : new boolean[]{true,false})
            for (String s : all) {
                String k = key(s);
                if (!k.equals(q) && k.contains(q) && k.startsWith(q)==prefix) result.add(s);
                if (result.size()==4) return result;
            }
        return result;
    }
}
