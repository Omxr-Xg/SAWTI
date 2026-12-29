package tn.sawti;
import java.util.*;
class WordsTest {
    public static void main(String[] args) {
        Set<String> all=new HashSet<>();
        for(String[] group:Words.groups) Collections.addAll(all,group);
        assert all.size()==54;
        assert Words.key("  إحكِيـلي ").equals("احكيلي");
        assert Words.suggest("قعدتي",Collections.emptyList()).contains("بدّللي قعدتي");
        assert Words.suggest("نحب",Arrays.asList("نحب نحكي")).get(0).equals("نحب نحكي");
        assert Words.suggest("نحب",all).size()==4;
        assert Words.suggest("zzz",all).isEmpty();
        System.out.println("6 checks passed");
    }
}
