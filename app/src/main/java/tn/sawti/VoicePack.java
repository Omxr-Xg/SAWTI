package tn.sawti;

import java.io.*;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.*;

/** Ordered pairs: 001.txt, 001.wav, etc. The caller supplies no filesystem paths. */
final class VoicePack {
  static final int MAX_SECONDS = 15;

  static Map<String, byte[]> read(InputStream source) throws IOException {
    Map<String, byte[]> clips = new LinkedHashMap<>();
    if (source == null) throw new IOException();
    try (ZipInputStream zip = new ZipInputStream(source)) {
      int total = 0;
      for (int i = 1; ; i++) {
        ZipEntry title = zip.getNextEntry();
        if (title == null) break;
        String base = String.format(Locale.ROOT, "%03d", i);
        if (i > 120 || !title.getName().equals(base + ".txt")) throw new IOException();
        String phrase = new String(bytes(zip, 1024), StandardCharsets.UTF_8).trim();
        if (Words.key(phrase).isEmpty()
            || phrase.length() > 200
            || phrase.matches("(?s).*[\\p{Cc}\\p{Cf}�].*")
            || clips.containsKey(phrase)) throw new IOException();
        ZipEntry wav = zip.getNextEntry();
        if (wav == null || !wav.getName().equals(base + ".wav")) throw new IOException();
        byte[] data = bytes(zip, 48000 * MAX_SECONDS + 44);
        total += data.length;
        if (total > 12 * 1024 * 1024 || !valid(data)) throw new IOException();
        clips.put(phrase, data);
      }
    }
    if (clips.isEmpty()) throw new IOException();
    return clips;
  }

  static byte[] bytes(InputStream input, int limit) throws IOException {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    byte[] buf = new byte[8192];
    for (int n; (n = input.read(buf)) != -1; ) {
      if (out.size() + n > limit) throw new IOException();
      out.write(buf, 0, n);
    }
    return out.toByteArray();
  }

  static boolean valid(byte[] wav) {
    if (wav.length < 4844 || wav.length % 2 != 0) return false;
    ByteBuffer b = ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN);
    if (b.getInt(0) != 0x46464952
        || b.getInt(4) != wav.length - 8
        || b.getInt(8) != 0x45564157
        || b.getInt(12) != 0x20746d66
        || b.getInt(16) != 16
        || b.getShort(20) != 1
        || b.getShort(22) != 1
        || b.getInt(24) != 24000
        || b.getInt(28) != 48000
        || b.getShort(32) != 2
        || b.getShort(34) != 16
        || b.getInt(36) != 0x61746164
        || b.getInt(40) != wav.length - 44) return false;
    int audible = 0;
    for (int i = 44; i < wav.length; i += 2) if (Math.abs((int) b.getShort(i)) > 100) audible++;
    return audible > 240;
  }
}
