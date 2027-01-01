package app.web.planningleger.twa;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.print.PrintManager;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;
import android.window.OnBackInvokedDispatcher;

import java.io.OutputStream;

public class MainActivity extends Activity {
    static final String HOME = "https://planningleger.web.app/";
    static final String HOST = "planningleger.web.app";
    private static final int REQ_FILE = 1001;
    private static final int REQ_CAL = 1002;
    private static final int REQ_NOTIF = 1003;

    private WebView web;
    private ValueCallback<Uri[]> fileCallback;
    private String pendingCalendarJson;

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        FrameLayout root = new FrameLayout(this);
        int bg = getResources().getColor(R.color.app_bg, getTheme());
        root.setBackgroundColor(bg);
        root.setFitsSystemWindows(true);
        web = new WebView(this);
        web.setBackgroundColor(bg);
        root.addView(web, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setMediaPlaybackRequiresUserGesture(true);
        s.setUserAgentString(s.getUserAgentString() + " PlanningApp/" + versionName(this));

        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(web, true);

        web.addJavascriptInterface(new Bridge(), "PlanningApp");
        web.setWebViewClient(new Client());
        web.setWebChromeClient(new Chrome());

        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT, () -> {
                        if (web.canGoBack()) {
                            web.goBack();
                        } else {
                            finish();
                        }
                    });
        }

        if (state != null) {
            web.restoreState(state);
        } else {
            web.loadUrl(startUrl(getIntent()));
        }
        UpdateChecker.check(this);
        scheduleUpdateJob();
        askNotificationPermission();
    }

    private void scheduleUpdateJob() {
        try {
            JobScheduler js = (JobScheduler) getSystemService(Context.JOB_SCHEDULER_SERVICE);
            if (js != null && js.getPendingJob(UpdateJobService.JOB_ID) == null) {
                js.schedule(new JobInfo.Builder(UpdateJobService.JOB_ID, new ComponentName(this, UpdateJobService.class))
                        .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                        .setPeriodic(12L * 3600L * 1000L)
                        .setPersisted(true)
                        .build());
            }
        } catch (Exception ignored) {
            // la vérification au lancement reste active
        }
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            SharedPreferences sp = getSharedPreferences("update", Context.MODE_PRIVATE);
            if (!sp.getBoolean("askedNotif", false)) {
                sp.edit().putBoolean("askedNotif", true).apply();
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIF);
            }
        }
    }

    static String versionName(Context c) {
        try {
            String v = c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
            return v == null ? "0" : v;
        } catch (Exception e) {
            return "0";
        }
    }

    private static String startUrl(Intent intent) {
        Uri d = intent == null ? null : intent.getData();
        if (d != null && "https".equals(d.getScheme()) && HOST.equals(d.getHost())) {
            return d.toString();
        }
        return HOME;
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent != null && intent.getData() != null) {
            web.loadUrl(startUrl(intent));
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        if (web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
    }

    @Override
    protected void onPause() {
        web.onPause();
        CookieManager.getInstance().flush();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.destroy();
        }
        super.onDestroy();
    }

    @SuppressWarnings("deprecation")
    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        if (request == REQ_FILE) {
            if (fileCallback != null) {
                fileCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result, data));
                fileCallback = null;
            }
            return;
        }
        super.onActivityResult(request, result, data);
    }

    private void startCalendarSync(String json) {
        boolean granted = checkSelfPermission(Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED
                && checkSelfPermission(Manifest.permission.WRITE_CALENDAR) == PackageManager.PERMISSION_GRANTED;
        if (granted) {
            runCalendarSync(json);
        } else {
            pendingCalendarJson = json;
            requestPermissions(new String[]{Manifest.permission.READ_CALENDAR, Manifest.permission.WRITE_CALENDAR}, REQ_CAL);
        }
    }

    private void runCalendarSync(final String json) {
        new Thread(() -> {
            try {
                toast(CalendarHelper.sync(getApplicationContext(), json));
            } catch (Exception e) {
                toast("Ajout au calendrier impossible.");
            }
        }).start();
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(code, permissions, results);
        if (code != REQ_CAL) {
            return;
        }
        String json = pendingCalendarJson;
        pendingCalendarJson = null;
        boolean ok = results.length == 2 && results[0] == PackageManager.PERMISSION_GRANTED
                && results[1] == PackageManager.PERMISSION_GRANTED;
        if (ok && json != null) {
            runCalendarSync(json);
        } else {
            toast("Calendrier non autorisé : activez-le dans Paramètres › Applications › Planning › Autorisations.");
        }
    }

    private boolean isInternal(Uri u) {
        String scheme = u.getScheme();
        if ("https".equals(scheme) && HOST.equals(u.getHost())) {
            return true;
        }
        return "file".equals(scheme) && u.getPath() != null && u.getPath().startsWith("/android_asset/");
    }

    private void toast(final String text) {
        runOnUiThread(() -> Toast.makeText(MainActivity.this, text, Toast.LENGTH_LONG).show());
    }

    private class Client extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            Uri u = request.getUrl();
            if (isInternal(u)) {
                return false;
            }
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, u));
            } catch (ActivityNotFoundException ignored) {
                // aucune application pour ce lien
            }
            return true;
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
            if (request.isForMainFrame()) {
                view.loadUrl("file:///android_asset/offline.html");
            }
        }

        @Override
        public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
            recreate();
            return true;
        }
    }

    private class Chrome extends WebChromeClient {
        @SuppressWarnings("deprecation")
        @Override
        public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
            if (fileCallback != null) {
                fileCallback.onReceiveValue(null);
            }
            fileCallback = callback;
            try {
                startActivityForResult(params.createIntent(), REQ_FILE);
            } catch (ActivityNotFoundException e) {
                fileCallback = null;
                return false;
            }
            return true;
        }
    }

    /** Pont JavaScript : uniquement des écritures locales (widget, fichiers, impression). */
    private class Bridge {
        @JavascriptInterface
        public String version() {
            return versionName(MainActivity.this);
        }

        @JavascriptInterface
        public void saveWeek(String json) {
            if (json == null || json.length() > 40000) {
                return;
            }
            Context app = getApplicationContext();
            if (WeekStore.save(app, json)) {
                WeekWidgetProvider.refreshAll(app);
            }
        }

        @JavascriptInterface
        public void clearWeek() {
            Context app = getApplicationContext();
            WeekStore.clear(app);
            WeekWidgetProvider.refreshAll(app);
        }

        @JavascriptInterface
        public void saveFile(String name, String mime, String base64) {
            try {
                String clean = name == null ? "planning.txt" : name.replaceAll("[\\\\/:*?\"<>|]", "_");
                if (clean.length() > 100) {
                    clean = clean.substring(clean.length() - 100);
                }
                String type = mime == null ? "application/octet-stream" : mime.split(";")[0].trim();
                byte[] data = Base64.decode(base64, Base64.DEFAULT);
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, clean);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, type);
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) {
                    throw new IllegalStateException("insert");
                }
                try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                    os.write(data);
                }
                toast("Enregistré dans Téléchargements : " + clean);
            } catch (Exception e) {
                toast("Enregistrement du fichier impossible.");
            }
        }

        @JavascriptInterface
        public void addToCalendar(final String json) {
            if (json == null || json.length() > 200000) {
                return;
            }
            runOnUiThread(() -> startCalendarSync(json));
        }

        @JavascriptInterface
        public void checkUpdate() {
            runOnUiThread(() -> UpdateChecker.manualCheck(MainActivity.this));
        }

        @JavascriptInterface
        public void print() {
            runOnUiThread(() -> {
                PrintManager pm = (PrintManager) getSystemService(Context.PRINT_SERVICE);
                pm.print("Planning", web.createPrintDocumentAdapter("Planning"), null);
            });
        }
    }
}
