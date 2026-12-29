package tn.sawti;

import static org.junit.Assert.*;

import java.util.*;
import org.junit.*;

public class DerjaTest {
  @Test
  public void fixedSetOfTenQueries() {
    String[][] cases = {
      {"نحب ماء", "نحب نشرب شوية ماء"},
      {"مانحبش", "ما نحبّش ناكل توّا"},
      {"التلفون", "أعطيني التليفون"},
      {"مش مرتاحة", "موش مرتاحة"},
      {"نحب نرتح", "نحب نرتاح"},
      {"كيفاش", "كيفاش حالك؟"},
      {"نحب نشرب", "نحب نشرب شوية ماء"},
      {"شنوة عملت", "شنوّة عملت اليوم؟"},
      {"للحمام", "نحب نمشي للحمّام"},
      {"ماء", "نحب نشرب شوية ماء"}
    };
    for (String[] row : cases)
      assertTrue(row[0], Words.suggest(row[0], Collections.emptyList()).contains(row[1]));
  }

  @Test
  public void preservesNegationAndLimitsFuzzyHealth() {
    assertFalse(Words.suggest("نحب ناكل", Arrays.asList("ما نحب ناكل")).contains("ما نحب ناكل"));
    assertFalse(Words.suggest("دواا", Collections.emptyList()).contains("نحب دوايا"));
  }

  @Test
  public void optInCountsOnlyKnownSelectionsAndErasesThem() {
    LibraryTest.Memory db = new LibraryTest.Memory();
    Library lib = new Library(db);
    lib.chosen("نحب تاي");
    assertTrue(db.data.isEmpty());
    lib.learn(true);
    lib.chosen("نص شخصي");
    assertFalse(db.data.containsKey("count:نص شخصي"));
    lib.chosen("نحب تاي");
    assertEquals(1, db.data.get("count:نحب تاي"));
    lib = new Library(db);
    assertEquals("نحب تاي", lib.suggest("نحب").get(2));
    lib.learn(false);
    assertFalse(db.data.containsKey("count:نحب تاي"));
    assertFalse(new Library(db).learning());
  }
}
