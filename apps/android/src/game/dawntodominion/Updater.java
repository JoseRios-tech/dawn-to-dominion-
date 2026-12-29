package game.dawntodominion;
import java.io.*;
import java.net.*;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.regex.*;
/** Looks for a newer game on the web, checks that it is genuine, and keeps it for later starts. */
class Updater {
  interface Decoder { byte[] decode(String base64); }
  final File dir; final String url; final int bundled; final PublicKey key; final Decoder b64;
  Updater(File dir, String url, String pub, int bundled, Decoder b64) throws Exception {
    this.dir = dir; this.url = url; this.bundled = bundled; this.b64 = b64;
    key = KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(b64.decode(pub)));
  }
  static class Info { int version; String sha, raw; }
  File file(int v) { return new File(dir, "game-" + v + ".html"); }
  Info parse(String t) throws Exception {
    Matcher v = Pattern.compile("\"version\"\\s*:\\s*(\\d{1,9})").matcher(t), h = Pattern.compile("\"sha256\"\\s*:\\s*\"([0-9a-f]{64})\"").matcher(t), s = Pattern.compile("\"sig\"\\s*:\\s*\"([A-Za-z0-9+/=]+)\"").matcher(t);
    if (!v.find() || !h.find() || !s.find()) throw new IOException("bad manifest");
    Info i = new Info(); i.version = Integer.parseInt(v.group(1)); i.sha = h.group(1); i.raw = t;
    Signature g = Signature.getInstance("SHA256withRSA"); g.initVerify(key); g.update(("dawn|" + i.version + "|" + i.sha).getBytes("UTF-8"));
    if (!g.verify(b64.decode(s.group(1)))) throw new IOException("not signed by us");
    return i;
  }
  static String sha(byte[] b) throws Exception {
    StringBuilder o = new StringBuilder(); for (byte x : MessageDigest.getInstance("SHA-256").digest(b)) o.append(String.format("%02x", x & 255)); return o.toString();
  }
  static byte[] all(InputStream in, int max) throws IOException {
    try { ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] b = new byte[16384]; int n; while ((n = in.read(b)) > 0) { o.write(b, 0, n); if (o.size() > max) throw new IOException("too big"); } return o.toByteArray(); } finally { in.close(); }
  }
  static void write(File f, byte[] b) throws IOException {
    File p = new File(f.getPath() + ".part"); FileOutputStream o = new FileOutputStream(p); try { o.write(b); o.getFD().sync(); } finally { o.close(); }
    if (!p.renameTo(f)) throw new IOException("could not save");
  }
  String read(String n) { try { return new String(all(new FileInputStream(new File(dir, n)), 20000), "UTF-8"); } catch (IOException e) { return ""; } }
  /** Version of the newest good copy on this phone, or 0 to use the one inside the app. */
  int current() {
    try { Info i = parse(read("update.json")); if (i.version <= bundled || read("trying").equals("" + i.version)) return 0;
      return sha(all(new FileInputStream(file(i.version)), 12000000)).equals(i.sha) ? i.version : 0; } catch (Exception e) { return 0; }
  }
  void starting(int v) { try { dir.mkdirs(); write(new File(dir, "trying"), ("" + v).getBytes("UTF-8")); } catch (IOException ignored) {} }
  void started() { new File(dir, "trying").delete(); }
  byte[] get(String u, int max) throws IOException {
    HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection(); c.setConnectTimeout(10000); c.setReadTimeout(20000); c.setUseCaches(false);
    try { if (c.getResponseCode() != 200) throw new IOException("web " + c.getResponseCode()); return all(c.getInputStream(), max); } finally { c.disconnect(); }
  }
  /** Returns the new version once it is stored, or 0 when there is nothing new. */
  int check() throws Exception {
    int have = Math.max(current(), bundled); Info i = parse(new String(get(url + "update.json?t=" + System.currentTimeMillis(), 20000), "UTF-8"));
    if (i.version <= have || read("trying").equals("" + i.version)) return 0;
    byte[] b = get(url + "game.html?v=" + i.version, 12000000); if (!sha(b).equals(i.sha)) throw new IOException("damaged download");
    dir.mkdirs(); write(file(i.version), b); write(new File(dir, "update.json"), i.raw.getBytes("UTF-8"));
    File[] l = dir.listFiles(); if (l != null) for (File f : l) if (f.getName().matches("game-\\d+\\.html") && !f.equals(file(i.version)) && !f.equals(file(have))) f.delete();
    return i.version;
  }
}
