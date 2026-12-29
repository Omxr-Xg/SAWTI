package tn.sawti;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.*;
import javax.net.ssl.*;

final class MacLink implements Closeable {
  final String host;
  private final String secret;
  private final X509Certificate cert;
  private volatile Socket current;
  private volatile boolean cancelled;

  MacLink(String settings) throws Exception {
    String[] lines = settings.trim().split("\\r?\\n");
    if (lines.length != 4 || !lines[0].equals("SAWTI-1") || !lines[2].matches("[a-f0-9]{64}"))
      throw new IOException();
    host = lines[1];
    validateHost(host);
    secret = lines[2];
    cert =
        (X509Certificate)
            CertificateFactory.getInstance("X.509")
                .generateCertificate(
                    new ByteArrayInputStream(Base64.getDecoder().decode(lines[3])));
    cert.checkValidity();
  }

  private static void validateHost(String host) throws IOException {
    if (!host.matches("[0-9]{1,3}(\\.[0-9]{1,3}){3}")) throw new IOException();
    byte[] addr = new byte[4];
    int k = 0;
    for (String n : host.split("\\.")) {
      int v = Integer.parseInt(n);
      if (v > 255 || !Integer.toString(v).equals(n)) throw new IOException();
      addr[k++] = (byte) v;
    }
    if (!InetAddress.getByAddress(addr).isSiteLocalAddress()) throw new IOException();
  }

  static MacLink discover(String ip) throws Exception {
    validateHost(ip);
    try (Socket sock = new Socket(Proxy.NO_PROXY)) {
      sock.connect(new InetSocketAddress(ip, 48731), 3000);
      sock.setSoTimeout(5000);
      sock.getOutputStream().write('C');
      DataInputStream in = new DataInputStream(sock.getInputStream());
      int n = in.readInt();
      if (n <= 0 || n > 4096) throw new IOException();
      byte[] der = new byte[n];
      in.readFully(der);
      return new MacLink(
          "SAWTI-1\n"
              + ip
              + "\n"
              + String.format(Locale.ROOT, "%064d", 0)
              + "\n"
              + Base64.getEncoder().encodeToString(der));
    }
  }

  String fingerprint() throws Exception {
    byte[] digest = java.security.MessageDigest.getInstance("SHA-256").digest(cert.getEncoded());
    StringBuilder result = new StringBuilder();
    for (int i = 0; i < 8; i++) result.append(String.format(Locale.ROOT, "%02X", digest[i]));
    return result.toString();
  }

  String pair(String code) throws Exception {
    if (!code.matches("[0-9]{6}")) throw new IOException();
    String key = new String(exchange(null, code), StandardCharsets.US_ASCII);
    if (!key.matches("[a-f0-9]{64}")) throw new IOException();
    return "SAWTI-1\n"
        + host
        + "\n"
        + key
        + "\n"
        + Base64.getEncoder().encodeToString(cert.getEncoded());
  }

  static List<String> split(String input) {
    ArrayList<String> out = new ArrayList<>();
    String text = input.trim().replaceAll("\\s+", " ");
    int start = 0;
    while (start < text.length()) {
      int end = Math.min(start + 56, text.length());
      if (end < text.length()) {
        int space = text.lastIndexOf(' ', end);
        if (space > start) end = space;
        else if (Character.isHighSurrogate(text.charAt(end - 1))) end--;
      }
      String part = text.substring(start, end).trim();
      if (!part.isEmpty()) out.add(part);
      start = end;
      while (start < text.length() && text.charAt(start) == ' ') start++;
    }
    return out;
  }

  byte[] request(String text) throws Exception {
    return exchange(text, null);
  }

  private byte[] exchange(String text, String pin) throws Exception {
    KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
    ks.load(null, null);
    ks.setCertificateEntry("mac", cert);
    TrustManagerFactory trust =
        TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
    trust.init(ks);
    SSLContext tls = SSLContext.getInstance("TLS");
    tls.init(null, trust.getTrustManagers(), null);
    try (Socket raw = new Socket(Proxy.NO_PROXY)) {
      current = raw;
      if (cancelled) throw new IOException();
      raw.connect(new InetSocketAddress(host, 48731), 2500);
      raw.setSoTimeout(5000);
      try (SSLSocket s = (SSLSocket) tls.getSocketFactory().createSocket(raw, host, 48731, true)) {
        s.setSoTimeout(5000);
        s.startHandshake();
        if (!cert.equals(s.getSession().getPeerCertificates()[0]) || cancelled)
          throw new IOException();
        if (pin != null) {
          DataOutputStream pairing = new DataOutputStream(s.getOutputStream());
          pairing.writeBytes("P" + pin);
          pairing.flush();
          byte[] answer = new byte[64];
          new DataInputStream(s.getInputStream()).readFully(answer);
          return answer;
        }
        byte[] body = text.getBytes(StandardCharsets.UTF_8);
        DataOutputStream out = new DataOutputStream(s.getOutputStream());
        out.writeBytes(secret);
        out.writeInt(body.length);
        out.write(body);
        out.flush();
        s.setSoTimeout(40000);
        DataInputStream in = new DataInputStream(s.getInputStream());
        int size = in.readInt();
        if (size < 4844 || size > 720044) throw new IOException();
        byte[] audio = new byte[size];
        in.readFully(audio);
        if (!VoicePack.valid(audio)) throw new IOException();
        return audio;
      }
    } finally {
      current = null;
    }
  }

  public void close() {
    cancelled = true;
    Socket socket = current;
    if (socket != null)
      try {
        socket.close();
      } catch (IOException ignored) {
      }
  }
}
