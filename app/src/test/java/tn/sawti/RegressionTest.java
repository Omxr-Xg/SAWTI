package tn.sawti;

import static org.junit.Assert.*;

import java.util.*;
import org.junit.Test;

public class RegressionTest {
  @Test
  public void lexicon() {
    assertTrue(WordsTest.class.desiredAssertionStatus());
    WordsTest.main(new String[0]);
  }

  @Test
  public void library() {
    assertTrue(LibraryTest.class.desiredAssertionStatus());
    LibraryTest.main(new String[0]);
  }

  @Test
  public void spellingVariantsUseOneSlot() {
    assertEquals(
        Collections.singletonList("أهلا"),
        Words.suggest("اه", Arrays.asList("أهلا", "اهلا", "أهْلا")));
  }

  @Test
  public void indexReflectsChangesWithoutSavingTypedQueries() {
    LibraryTest.Memory db = new LibraryTest.Memory();
    Library library = new Library(db);
    assertTrue(library.suggest("كلمة خاصة").isEmpty());
    assertTrue(db.data.isEmpty());
    String phrase = "كلمة خاصة جديدة";
    assertTrue(library.put(null, phrase, 1));
    assertEquals(phrase, library.suggest("كلمة خاصة").get(0));
    library.delete(phrase);
    assertTrue(library.suggest("كلمة خاصة").isEmpty());
  }
}
