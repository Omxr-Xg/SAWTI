package tn.sawti;

import static org.junit.Assert.*;

import java.io.IOException;
import org.junit.Test;

public class MacLinkTest {
  @Test
  public void shortDerja() {
    assertEquals("نحب", MacLink.split(" نحب ").get(0));
  }

  @Test
  public void preservesWords() {
    String text = "غدوة عندي rendez-vous مع الطبيب وبعد نحب نرجع للدار باش نرتاح شوية ونحكي معاكم";
    assertEquals(text, String.join(" ", MacLink.split(text)));
    for (String p : MacLink.split(text)) assertTrue(p.length() <= 56);
  }

  @Test(expected = IOException.class)
  public void refusesPublicAddress() throws Exception {
    new MacLink(
        "SAWTI-1\n8.8.8.8\n" + new String(new char[64]).replace((char) 0, 'a') + "\ninvalid");
  }

  @Test(expected = IOException.class)
  public void refusesOtherFiles() throws Exception {
    new MacLink("Other");
  }
}
