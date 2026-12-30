package tn.sawti;

import ai.onnxruntime.*;
import java.io.*;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.*;
import java.util.concurrent.CancellationException;
import java.util.regex.*;

final class DerjaEngine implements AutoCloseable {
  private static final Pattern PIECES =
      Pattern.compile(
          "(?i:'s|'t|'re|'ve|'m|'ll|'d)|[^\\r"
              + "\\n"
              + "\\p{L}\\p{N}]?\\p{L}+|\\p{N}| ?[^\\s\\p{L}\\p{N}]+[\\r"
              + "\\n"
              + "]*|\\s*[\\r"
              + "\\n"
              + "]+|\\s+(?!\\S)|\\s+");

  static final class Bpe {
    final int[] base = new int[256], rank, merged;
    final long[] keys;

    Bpe(InputStream stream) throws IOException {
      try (DataInputStream in = new DataInputStream(new BufferedInputStream(stream))) {
        for (int i = 0; i < 256; i++) base[i] = in.readInt();
        int n = in.readInt();
        keys = new long[n];
        rank = new int[n];
        merged = new int[n];
        for (int i = 0; i < n; i++) {
          keys[i] = in.readLong();
          rank[i] = in.readInt();
          merged[i] = in.readInt();
        }
      }
    }

    List<Integer> encode(String text) {
      List<Integer> result = new ArrayList<>();
      Matcher m = PIECES.matcher(Normalizer.normalize(text, Normalizer.Form.NFC));
      while (m.find()) {
        byte[] bytes = m.group().getBytes(StandardCharsets.UTF_8);
        int n = bytes.length;
        int[] ids = new int[n];
        for (int i = 0; i < n; i++) ids[i] = base[bytes[i] & 255];
        while (n > 1) {
          int choice = -1, at = 0;
          for (int i = 0; i < n - 1; i++) {
            int index = Arrays.binarySearch(keys, ids[i] * 1000000L + ids[i + 1]);
            if (index >= 0 && (choice < 0 || rank[index] < rank[choice])) {
              choice = index;
              at = i;
            }
          }
          if (choice < 0) break;
          ids[at] = merged[choice];
          System.arraycopy(ids, at + 2, ids, at + 1, n - at - 2);
          n--;
        }
        for (int i = 0; i < n; i++) result.add(ids[i]);
      }
      return result;
    }
  }

  private final OrtEnvironment env = OrtEnvironment.getEnvironment();
  private final OrtSession net, decoder;
  private final Bpe bpe;
  private final int[][] ref;
  private final String transcript;

  DerjaEngine(File dir, InputStream vocab, InputStream voice) throws Exception {
    this(dir, vocab, voice, 40, "نحب نحكي معاك");
  }

  DerjaEngine(File dir, InputStream vocab, InputStream voice, int frames, String label)
      throws Exception {
    transcript = label;
    ref = new int[8][frames];
    try (DataInputStream in = new DataInputStream(new BufferedInputStream(voice))) {
      bpe = new Bpe(vocab);
      for (int[] row : ref) for (int i = 0; i < row.length; i++) row[i] = in.readUnsignedShort();
    }
    try (OrtSession.SessionOptions opts = new OrtSession.SessionOptions()) {
      opts.setIntraOpNumThreads(2);
      opts.setInterOpNumThreads(1);
      opts.setMemoryPatternOptimization(false);
      opts.setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT);
      net = env.createSession(new File(dir, "omnivoice.qint8_per_channel.onnx").getPath(), opts);
      try {
        decoder =
            env.createSession(new File(dir, "audio_tokenizer_decoder_int8.onnx").getPath(), opts);
      } catch (Exception e) {
        net.close();
        throw e;
      }
    }
  }

  static int frames(String text) {
    double w = 0;
    for (int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      if (c == 'ـ' || Character.getType(c) == Character.NON_SPACING_MARK) continue;
      w +=
          Character.isWhitespace(c)
              ? .3
              : !Character.isLetterOrDigit(c) ? .5 : c >= 1536 && c <= 1791 ? 1.5 : 1;
    }
    double duration = w * 25 / 13.5;
    return Math.min(
        230,
        Math.max(24, (int) (1.15 * (duration < 50 ? 50 * Math.cbrt(duration / 50) : duration))));
  }

  private FloatBuffer predict(long[][][] x, boolean[][] flags) throws Exception {
    try (OnnxTensor ids = OnnxTensor.createTensor(env, x);
        OnnxTensor mask = OnnxTensor.createTensor(env, flags)) {
      Map<String, OnnxTensor> map = new HashMap<>();
      map.put("input_ids", ids);
      map.put("audio_mask", mask);
      long[][] att = new long[1][flags[0].length], pos = new long[1][flags[0].length];
      Arrays.fill(att[0], 1);
      for (int i = 0; i < pos[0].length; i++) pos[0][i] = i;
      try (OnnxTensor mask2 = OnnxTensor.createTensor(env, att);
          OnnxTensor position = OnnxTensor.createTensor(env, pos)) {
        map.put("attention_mask", mask2);
        map.put("position_ids", position);
        try (OrtSession.Result r = net.run(map)) {
          return ((OnnxTensor) r.get(0)).getFloatBuffer();
        }
      }
    }
  }

  private static void check() {
    if (Thread.currentThread().isInterrupted()) throw new CancellationException();
  }

  byte[] speak(String text, int steps) throws Exception {
    List<Integer> prompt =
        new ArrayList<>(
            Arrays.asList(151669, 151670, 64, 3065, 151671, 151672, 4064, 151673, 151674));
    prompt.addAll(bpe.encode(transcript + ". " + text));
    prompt.add(151675);
    int t = frames(text), p = prompt.size(), start = p + ref[0].length, n = start + t;
    long[][][] cond = new long[1][8][n], un = new long[1][8][t];
    boolean[][] cm = new boolean[1][n], um = new boolean[1][t];
    Arrays.fill(cm[0], p, n, true);
    Arrays.fill(um[0], true);
    for (int c = 0; c < 8; c++) {
      for (int i = 0; i < p; i++) cond[0][c][i] = prompt.get(i);
      for (int i = 0; i < ref[c].length; i++) cond[0][c][p + i] = ref[c][i];
      Arrays.fill(cond[0][c], start, n, 1024);
      Arrays.fill(un[0][c], 1024);
    }
    Random random = new Random(42);
    double[] score = new double[8 * t];
    int[] best = new int[8 * t];
    int remaining = 8 * t;
    for (int step = 0; step < steps; step++) {
      check();
      FloatBuffer a = predict(cond, cm);
      check();
      FloatBuffer b = predict(un, um);
      Integer[] order = new Integer[remaining];
      int count = 0;
      double[] logit = new double[1025];
      for (int j = 0; j < t * 8; j++) {
        int c = j / t, k = j % t;
        if (un[0][c][k] != 1024) continue;
        int offset = (c * n + start + k) * 1025;
        double max = Double.NEGATIVE_INFINITY;
        for (int i = 0; i <= 1024; i++) {
          double v = 3 * a.get(offset + i) - 2 * b.get(j * 1025 + i);
          logit[i] = v;
          if (i < 1024 && v > max) {
            max = v;
            best[j] = i;
          }
        }
        double sum = 0;
        for (double v : logit) sum += Math.exp(v - max);
        score[j] =
            (-Math.log(sum) - 5 * c) / 5
                - Math.log(-Math.log(Math.max(1.e-12, random.nextDouble())));
        order[count++] = j;
      }
      Arrays.sort(order, (i, j) -> Double.compare(score[j], score[i]));
      int fill = (remaining + steps - step - 1) / (steps - step);
      for (int i = 0; i < fill; i++) {
        int j = order[i];
        cond[0][j / t][start + j % t] = un[0][j / t][j % t] = best[j];
      }
      remaining -= fill;
    }
    check();
    try (OnnxTensor tokens = OnnxTensor.createTensor(env, un);
        OrtSession.Result r = decoder.run(Collections.singletonMap("audio_tokens", tokens))) {
      FloatBuffer wave = ((OnnxTensor) r.get(0)).getFloatBuffer();
      int bytes = wave.remaining() * 2;
      ByteBuffer out = ByteBuffer.allocate(44 + bytes).order(ByteOrder.LITTLE_ENDIAN);
      out.putInt(0x46464952)
          .putInt(36 + bytes)
          .putInt(0x45564157)
          .putInt(0x20746d66)
          .putInt(16)
          .putShort((short) 1)
          .putShort((short) 1)
          .putInt(24000)
          .putInt(48000)
          .putShort((short) 2)
          .putShort((short) 16)
          .putInt(0x61746164)
          .putInt(bytes);
      while (wave.hasRemaining()) {
        float sample = wave.get();
        if (!Float.isFinite(sample)) throw new IOException();
        out.putShort((short) (32767 * Math.max(-1, Math.min(sample, 1))));
      }
      if (!VoicePack.valid(out.array())) throw new IOException("Silent output");
      return out.array();
    }
  }

  public void close() throws OrtException {
    try {
      net.close();
    } finally {
      decoder.close();
    }
  }
}
