package tn.sawti;

import android.content.Context;
import android.media.*;
import android.net.Uri;
import android.os.SystemClock;
import java.io.*;
import java.nio.*;
import java.util.*;

final class SampleReader {
  // Decode a bounded excerpt without copying the source into app storage.
  static float[] read(Context c, Uri uri, int start, int seconds) throws Exception {
    if (!"content".equals(uri.getScheme())
        || start < 0
        || start > 7200
        || seconds < 1
        || seconds > 8) throw new IOException();
    MediaExtractor src = new MediaExtractor();
    MediaCodec decoder = null;
    try {
      src.setDataSource(c, uri, null);
      for (int i = 0; i < src.getTrackCount(); i++) {
        MediaFormat f = src.getTrackFormat(i);
        String mime = f.getString(MediaFormat.KEY_MIME);
        if (!mime.startsWith("audio/")) continue;
        src.selectTrack(i);
        if (start > 0) src.seekTo(start * 1000000L, MediaExtractor.SEEK_TO_PREVIOUS_SYNC);
        decoder = MediaCodec.createDecoderByType(mime);
        decoder.configure(f, null, null, 0);
        decoder.start();
        return decode(src, decoder, start, seconds);
      }
      throw new IOException();
    } finally {
      src.release();
      if (decoder != null) decoder.release();
    }
  }

  static float[] decode(MediaExtractor src, MediaCodec codec, int start, int seconds)
      throws Exception {
    float[] mono = new float[96000 * seconds];
    int n = 0, rate = 0;
    boolean end = false;
    MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
    long deadline = SystemClock.elapsedRealtime() + 20000;
    while (rate == 0 || n < rate * seconds) {
      if (Thread.currentThread().isInterrupted() || SystemClock.elapsedRealtime() > deadline)
        throw new IOException();
      int k = end ? -1 : codec.dequeueInputBuffer(10000);
      if (k >= 0) {
        ByteBuffer b = codec.getInputBuffer(k);
        b.clear();
        int size = src.readSampleData(b, 0);
        end = size < 0;
        codec.queueInputBuffer(
            k,
            0,
            Math.max(size, 0),
            end ? 0 : src.getSampleTime(),
            end ? MediaCodec.BUFFER_FLAG_END_OF_STREAM : 0);
        if (!end) src.advance();
      }
      int j = codec.dequeueOutputBuffer(info, 10000);
      if (j < 0) continue;
      if (info.size > 0) {
        MediaFormat format = codec.getOutputFormat(j);
        int channels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
        int r = format.getInteger(MediaFormat.KEY_SAMPLE_RATE);
        if (channels < 1
            || channels > 8
            || r < 8000
            || r > 96000
            || (rate != 0 && rate != r)
            || (format.containsKey(MediaFormat.KEY_PCM_ENCODING)
                && format.getInteger(MediaFormat.KEY_PCM_ENCODING)
                    != AudioFormat.ENCODING_PCM_16BIT)) throw new IOException();
        rate = r;
        ByteBuffer pcm = codec.getOutputBuffer(j).order(ByteOrder.nativeOrder());
        long skip = Math.max(0, Math.round((start - info.presentationTimeUs / 1e6) * rate));
        while (pcm.remaining() >= channels * 2 && n < rate * seconds) {
          int sum = 0;
          for (int ch = 0; ch < channels; ch++) sum += pcm.getShort();
          if (skip-- <= 0) mono[n++] = sum / (32768f * channels);
        }
      }
      codec.releaseOutputBuffer(j, false);
      if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break;
    }
    if (rate == 0 || n < rate) throw new IOException();
    return resample(mono, n, rate);
  }

  static float[] resample(float[] mono, int n, int rate) {
    float[] out = new float[(int) (24000L * n / rate)];
    for (int i = 0; i < out.length; i++) {
      double pos = i * (rate / 24000.0);
      int k = (int) pos;
      out[i] = (float) (mono[k] + (mono[Math.min(k + 1, n - 1)] - mono[k]) * (pos - k));
    }
    return out;
  }
}
