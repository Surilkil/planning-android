package app.web.planningleger.twa;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Propose la mise à jour quand une version plus récente est publiée dans les Releases GitHub. */
final class UpdateChecker {
    static final String APK = "https://github.com/Surilkil/planning-android/releases/latest/download/Planning.apk";
    private static final String API = "https://api.github.com/repos/Surilkil/planning-android/releases/latest";
    private static final long SIX_HOURS = 6L * 3600L * 1000L;
    private static final Pattern VERSION = Pattern.compile("^v?(\\d+)\\.(\\d+)\\.(\\d+)");

    private UpdateChecker() {
    }

    /** Dernière version publiée (ex. « v1.2.0 »), ou null si GitHub ne répond pas. À appeler hors du fil principal. */
    static String fetchLatestTag() throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(API).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(8000);
        c.setRequestProperty("Accept", "application/vnd.github+json");
        c.setRequestProperty("User-Agent", "PlanningApp");
        if (c.getResponseCode() != 200) {
            return null;
        }
        return new JSONObject(read(c.getInputStream())).optString("tag_name", "");
    }

    /** Vérification automatique au lancement (au plus toutes les 6 h). */
    static void check(final Activity activity) {
        final SharedPreferences sp = activity.getSharedPreferences("update", Context.MODE_PRIVATE);
        final long now = System.currentTimeMillis();
        if (now - sp.getLong("checked", 0) < SIX_HOURS) {
            ask(activity, sp, sp.getString("tag", null));
            return;
        }
        new Thread(() -> {
            try {
                final String tag = fetchLatestTag();
                if (tag == null) {
                    return;
                }
                sp.edit().putLong("checked", now).putString("tag", tag).apply();
                activity.runOnUiThread(() -> ask(activity, sp, tag));
            } catch (Exception ignored) {
                // pas de réseau ou limite GitHub : on réessaiera au prochain lancement
            }
        }).start();
    }

    /** Vérification demandée par l'utilisateur : répond toujours (mise à jour disponible, ou à jour, ou échec). */
    static void manualCheck(final Activity activity) {
        final SharedPreferences sp = activity.getSharedPreferences("update", Context.MODE_PRIVATE);
        Toast.makeText(activity, "Recherche d’une mise à jour…", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            String found = null;
            try {
                found = fetchLatestTag();
            } catch (Exception ignored) {
                // traité ci-dessous
            }
            final String tag = found;
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                String current = MainActivity.versionName(activity);
                if (tag == null || tag.isEmpty()) {
                    Toast.makeText(activity, "Vérification impossible : vérifiez votre connexion.", Toast.LENGTH_LONG).show();
                } else if (isNewer(tag, current)) {
                    sp.edit().putString("tag", tag).putLong("checked", System.currentTimeMillis()).apply();
                    showDialog(activity, sp, tag, current);
                } else {
                    Toast.makeText(activity, "Vous avez la dernière version (" + current + ").", Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }

    private static String read(InputStream in) throws Exception {
        try (InputStream is = in; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            return out.toString("UTF-8");
        }
    }

    private static int[] parse(String s) {
        if (s == null) {
            return null;
        }
        Matcher m = VERSION.matcher(s.trim());
        if (!m.find()) {
            return null;
        }
        return new int[]{Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3))};
    }

    static boolean isNewer(String latest, String current) {
        int[] a = parse(latest);
        int[] b = parse(current);
        if (a == null || b == null) {
            return false;
        }
        for (int i = 0; i < 3; i++) {
            if (a[i] != b[i]) {
                return a[i] > b[i];
            }
        }
        return false;
    }

    private static void ask(final Activity activity, final SharedPreferences sp, final String tag) {
        if (tag == null || tag.isEmpty() || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        String current = MainActivity.versionName(activity);
        if (!isNewer(tag, current) || tag.equals(sp.getString("dismissed", ""))) {
            return;
        }
        showDialog(activity, sp, tag, current);
    }

    private static void showDialog(final Activity activity, final SharedPreferences sp, final String tag, String current) {
        new AlertDialog.Builder(activity)
                .setTitle("Mise à jour disponible")
                .setMessage("La version " + tag + " de l’application Planning est disponible (vous utilisez la " + current + ").")
                .setPositiveButton("Télécharger", (d, w) ->
                        activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(APK))))
                .setNegativeButton("Plus tard", (d, w) -> sp.edit().putString("dismissed", tag).apply())
                .show();
    }
}
