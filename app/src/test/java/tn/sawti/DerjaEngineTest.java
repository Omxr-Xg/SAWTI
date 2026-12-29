package tn.sawti;

import static org.junit.Assert.*;

import java.util.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class DerjaEngineTest {
  @Test
  public void qwenTokenIdsMatchOriginal() throws Exception {
    DerjaEngine.Bpe tokenizer =
        new DerjaEngine.Bpe(RuntimeEnvironment.getApplication().getAssets().open("bpe.bin"));
    assertEquals(
        Arrays.asList(
            11798, 126381, 50243, 29825, 124811, 23364, 125072, 31073, 50243, 126381, 50243, 126458,
            124210, 130657, 130133, 126409, 39434, 131429, 125006, 125573, 128332),
        tokenizer.encode("نحب نحكي معاك نحب نرتاح عمر وقتاش تروح للدار؟"));
    assertEquals(
        Arrays.asList(
            11798, 126381, 50243, 29825, 124811, 23364, 125072, 31073, 50243, 126381, 50243, 126458,
            124210, 50243, 126381, 50243, 123941, 21360, 52157, 126395, 23364, 98719, 39434, 128722,
            73771, 32790, 125492, 125040, 126385, 25871, 126195, 79820, 65551, 44225),
        tokenizer.encode(
            "نحب نحكي معاك نحب نرتاح نحب نشرب شوية ماء توحّشتك غدوة عندي rendez-vous"));
  }

  @Test
  public void neverStartsWithoutWeights() {
    android.content.Context context = RuntimeEnvironment.getApplication();
    PhoneVoice.use(context, true);
    assertFalse(PhoneVoice.enabled(context));
  }

  @Test
  public void shortAndLong() {
    assertTrue(DerjaEngine.frames("إي") >= 24);
    assertTrue(DerjaEngine.frames("وينك") < DerjaEngine.frames("نحب نخرج شوية للبحر"));
    assertTrue(
        DerjaEngine.frames(String.join("", Collections.nCopies(100, "نحب نحكي معاك"))) <= 230);
  }
}
