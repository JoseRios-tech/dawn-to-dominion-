package game.dawntodominion;
import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.*;
import android.util.Base64;
import java.io.File;
public class MainActivity extends Activity {
  private WebView web;
  private Updater up;
  private int running;
  private long looked;
  @Override protected void onCreate(Bundle state) {
    super.onCreate(state);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    if (Build.VERSION.SDK_INT >= 28) try { // draw behind the camera notch
      WindowManager.LayoutParams p = getWindow().getAttributes();
      p.getClass().getField("layoutInDisplayCutoutMode").setInt(p, 1);
      getWindow().setAttributes(p);
    } catch (Exception ignored) {}
    fastScreen();
    web = new WebView(this);
    web.setBackgroundColor(0xff140a10);
    web.setOverScrollMode(View.OVER_SCROLL_NEVER);
    web.setHapticFeedbackEnabled(false);
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setMediaPlaybackRequiresUserGesture(false);
    s.setAllowContentAccess(false);
    s.setAllowFileAccess(true); // an updated game is opened from the app's own private folder
    s.setBlockNetworkLoads(true);
    s.setSupportZoom(false);
    s.setTextZoom(100);
    web.setWebViewClient(new WebViewClient() {
      @Override public boolean shouldOverrideUrlLoading(WebView v, String url) { if ("dawn:update".equals(url)) web.post(new Runnable() { @Override public void run() { open(); } }); return true; }
      @Override public void onPageFinished(WebView v, String url) { if (running > 0) verify(); }
    });
    web.setWebChromeClient(new WebChromeClient());
    setContentView(web);
    try {
      up = new Updater(new File(getFilesDir(), "update"), Config.URL, Config.PUB, Config.VERSION, new Updater.Decoder() { @Override public byte[] decode(String t) { return Base64.decode(t, Base64.DEFAULT); } });
    } catch (Exception e) { up = null; }
    open();
    immerse();
  }
  private void open() {
    running = up == null ? 0 : up.current();
    if (running > 0) { up.starting(running); web.loadUrl("file://" + up.file(running).getPath()); }
    else web.loadUrl("file:///android_asset/game.html");
  }
  /** A new version that fails to start is dropped, and the last good one opens instead. */
  private void verify() {
    web.postDelayed(new Runnable() { @Override public void run() {
      web.evaluateJavascript("window.gameRuns===true", new ValueCallback<String>() { @Override public void onReceiveValue(String r) { if ("true".equals(r)) up.started(); else open(); } });
    } }, 4000);
  }
  private void look() {
    if (up == null || System.currentTimeMillis() - looked < 3600000L) return;
    looked = System.currentTimeMillis();
    new Thread() { @Override public void run() {
      try { final int v = up.check(); if (v > 0) runOnUiThread(new Runnable() { @Override public void run() { web.evaluateJavascript("window.updateReady&&updateReady(" + v + ")", null); } }); }
      catch (Exception e) { android.util.Log.i("Dawn", "update check: " + e.getMessage()); }
    } }.start();
  }
  private void immerse() {
    getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
      | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
  }
  private void fastScreen() { // asks the phone for its fastest screen mode at the same sharpness: 90, 120 or 144 Hz
    try {
      android.view.Display d = getWindowManager().getDefaultDisplay(); android.view.Display.Mode now = d.getMode(), best = now;
      for (android.view.Display.Mode m : d.getSupportedModes())
        if (m.getPhysicalWidth() == now.getPhysicalWidth() && m.getPhysicalHeight() == now.getPhysicalHeight() && m.getRefreshRate() > best.getRefreshRate() + 1) best = m;
      WindowManager.LayoutParams p = getWindow().getAttributes(); p.preferredDisplayModeId = best.getModeId(); p.preferredRefreshRate = best.getRefreshRate(); getWindow().setAttributes(p);
    } catch (Throwable ignored) {}
  }
  @Override public void onWindowFocusChanged(boolean focus) { super.onWindowFocusChanged(focus); if (focus) immerse(); }
  @Override protected void onPause() { web.evaluateJavascript("try{save();if(ac)ac.suspend()}catch(e){}", null); web.onPause(); super.onPause(); }
  @Override protected void onResume() { super.onResume(); web.onResume(); web.postDelayed(new Runnable() { @Override public void run() { look(); } }, 5000); web.evaluateJavascript("try{if(ac)ac.resume()}catch(e){}", null); }
  @Override protected void onDestroy() { web.destroy(); super.onDestroy(); }
  @Override public void onBackPressed() {
    // closes whatever is open, opens Settings during play, and leaves the app from the main menu
    web.evaluateJavascript("(function(){try{var s=document.getElementById('store');if(!s.hidden){s.hidden=true;return 'ok'}"
      + "if(intro&&['cfg','guide','camp','book'].every(function(i){return document.getElementById(i).hidden}))return 'exit';"
      + "dispatchEvent(new KeyboardEvent('keydown',{key:'Escape'}));return 'ok'}catch(e){return 'exit'}})()",
      new ValueCallback<String>() { @Override public void onReceiveValue(String r) { if (r == null || r.contains("exit") || r.equals("null")) finish(); } });
  }
}
