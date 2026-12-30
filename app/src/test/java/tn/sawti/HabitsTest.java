package tn.sawti;

import static org.junit.Assert.*;

import java.util.*;
import org.junit.Test;

public class HabitsTest {
  @Test
  public void consentTimeAndErasure() {
    LibraryTest.Memory db = new LibraryTest.Memory();
    Library l = new Library(db);
    l.observe("نحب تاي", 8, 1);
    assertTrue(db.data.isEmpty());
    l.contextual(true);
    l.observe("نحب تاي", 8, 1);
    l.observe("نحب تاي", 9, 2);
    l = new Library(db);
    assertEquals(Collections.singletonList("نحب تاي"), l.predictions(10, 3));
    assertTrue(l.predictions(16, 3).isEmpty());
    l.contextual(false);
    l.contextual(true);
    assertTrue(l.predictions(10, 4).isEmpty());
    assertFalse(db.data.keySet().stream().anyMatch(s -> s.startsWith("ctx:")));
  }

  @Test
  public void learnsOnlyExplicitSavedSequencesAndForgetsOnEdit() {
    LibraryTest.Memory db = new LibraryTest.Memory();
    Library l = new Library(db);
    String a = "نحب قهوة", b = "زيدني سكّر بالله";
    l.put(null, b, 0);
    l.contextual(true);
    for (int i = 0; i < 2; i++) {
      l.observe(a, 8, 2 * i);
      l.observe(b, 8, 2 * i + 1);
    }
    l = new Library(db);
    l.observe(a, 20, 10);
    assertEquals(b, l.predictions(20, 11).get(0));
    assertTrue(l.predictions(20, 310000000011L).isEmpty());
    l.observe("مسودة خاصة", 20, 12);
    assertTrue(l.predictions(20, 13).isEmpty());
    l.put(b, "بلاش سكّر", 0);
    l.observe(a, 20, 14);
    assertFalse(l.predictions(20, 15).contains(b));
    assertFalse(l.predictions(8, 15).contains(b));
  }

  @Test
  public void shorthand() {
    assertTrue(Words.suggest("نح نش ما", Collections.emptyList()).contains("نحب نشرب شوية ماء"));
    assertFalse(Words.suggest("نح نا", Collections.emptyList()).contains("ما نحبّش ناكل توّا"));
  }
}
