package tn.sawti;

import ai.onnxruntime.*;
import java.io.*;
import java.util.*;

final class VoiceEncoder {
  static final String FILE = "audio_tokenizer_encoder.onnx";

  static byte[] encode(File dir, float[] samples) throws Exception {
    if (samples.length < 24000 || samples.length > 192000) throw new IOException();
    double energy = 0, peak = 0;
    for (float x : samples) {
      energy += x * x;
      peak = Math.max(peak, Math.abs(x));
    }
    double rms = Math.sqrt(energy / samples.length);
    if (!Double.isFinite(rms) || rms < .003) throw new IOException();
    float[] x = Arrays.copyOf(samples, 960 * ((samples.length + 959) / 960));
    double gain = Math.min(.1 / rms, .97 / peak);
    for (int i = 0; i < samples.length; i++) x[i] *= gain;
    OrtEnvironment env = OrtEnvironment.getEnvironment();
    try (OrtSession.SessionOptions opts = new OrtSession.SessionOptions()) {
      opts.setIntraOpNumThreads(2);
      opts.setInterOpNumThreads(1);
      try (OrtSession net = env.createSession(new File(dir, FILE).getPath(), opts);
          OnnxTensor in = OnnxTensor.createTensor(env, new float[][] {x});
          OrtSession.Result result = net.run(Collections.singletonMap("waveform", in))) {
        long[][] tokens = ((long[][][]) result.get(0).getValue())[0];
        if (tokens.length != 8) throw new IOException();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        for (long[] channel : tokens) {
          if (channel.length != x.length / 960) throw new IOException();
          for (long t : channel) {
            if (t < 0 || t >= 1024) throw new IOException();
            out.writeShort((int) t);
          }
        }
        return bytes.toByteArray();
      }
    }
  }
}
