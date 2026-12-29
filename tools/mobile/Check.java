package tn.sawti;

import java.io.*;
import java.nio.file.*;

public class Check {
  public static void main(String[] args) throws Exception {
    String root = "app/src/main/assets/";
    System.out.println(
        new DerjaEngine.Bpe(new FileInputStream(root + "bpe.bin"))
            .encode("نحب نحكي معاك نحب نرتاح عمر وقتاش تروح للدار؟"));
    try (DerjaEngine engine =
        new DerjaEngine(
            new File(args[0]),
            new FileInputStream(root + "bpe.bin"),
            new FileInputStream(root + "voice.bin"))) {
      for (String t : new String[] {"عمر وقتاش تروح للدار؟", "عسلامة", "نحب نخرج شوية للبحر"}) {
        long s = System.currentTimeMillis();
        byte[] b = engine.speak(t, 16);
        Files.write(Path.of(args[0], "sample" + t.length() + ".wav"), b);
        System.out.println(
            t + " " + b.length + " bytes in " + (System.currentTimeMillis() - s) + " ms");
      }
    }
  }
}
