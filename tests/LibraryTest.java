package tn.sawti;
import java.util.*;

class LibraryTest {
    static class Memory implements Library.Store {
        Map<String,Object> data=new HashMap<>();
        List<String> released=new ArrayList<>();
        public Map<String,?> load(){return data;}
        public void apply(Map<String,Object> patch){
            patch.forEach((k,v)->{if(v==null)data.remove(k);else data.put(k,v);});
        }
        public void release(String uri){released.add(uri);}
    }

    public static void main(String[] args){
        Memory store=new Memory();
        String a="نمشي للبحر", b="نمشي للسوق";
        store.data.put("favorites",Collections.singleton(a));
        store.data.put("clip:"+a,"first");
        Library lib=new Library(store);
        assert lib.favorites().contains(a);
        assert "first".equals(lib.clip(a));
        assert !lib.put(null,"  ",0);
        assert !lib.put(null,"بدللي قعدتي",1);
        assert !lib.put(null,a,6);
        assert lib.put(null,a,4);
        assert !lib.put(null,"نمشي للبحرْ",3);
        lib.setSimple(true);
        lib=new Library(store);
        assert lib.simple();
        assert lib.category(4).contains(a);
        assert lib.suggest("نمشي").get(0).equals(a);
        assert lib.put(a,a,1);
        assert !lib.category(4).contains(a);
        assert "first".equals(lib.clip(a));
        lib.link("إي","first");
        assert lib.put(a,b,1);
        assert store.released.isEmpty();
        assert lib.clip(b)==null && lib.clip(a)==null;
        assert lib.favorites().equals(Collections.singleton(b));
        lib.link("إي",null);
        assert store.released.equals(Collections.singletonList("first"));
        lib.link(b,"second");
        lib.link(b,"third");
        assert store.released.contains("second");
        lib.delete(b);
        lib=new Library(store);
        assert !lib.personal(b) && lib.favorites().isEmpty();
        assert lib.clip(b)==null && store.released.contains("third");
        assert !lib.suggest("نمشي").contains(b);
        System.out.println("Library checks passed");
    }
}
