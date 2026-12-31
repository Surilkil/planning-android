package app.web.planningleger.twa;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Stocke, par semaine, le planning de l'utilisateur envoyé par le site (utilisé par le widget). */
final class WeekStore {
    private static final String PREFS = "widget";
    private static final String KEY = "weeks";

    private WeekStore() {
    }

    static synchronized boolean save(Context c, String json) {
        try {
            JSONObject p = new JSONObject(json);
            String weekStart = p.getString("weekStart");
            LocalDate.parse(weekStart);
            JSONArray days = p.getJSONArray("days");
            if (days.length() == 0 || days.length() > 7) {
                return false;
            }
            SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            JSONObject all = new JSONObject(sp.getString(KEY, "{}"));
            all.put(weekStart, p);
            String cutoff = LocalDate.now().minusDays(28).toString();
            List<String> old = new ArrayList<>();
            Iterator<String> it = all.keys();
            while (it.hasNext()) {
                String k = it.next();
                if (k.compareTo(cutoff) < 0) {
                    old.add(k);
                }
            }
            for (String k : old) {
                all.remove(k);
            }
            sp.edit().putString(KEY, all.toString()).apply();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    static synchronized void clear(Context c) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY).apply();
    }

    /** Planning de la semaine en cours, ou null si le site ne l'a pas encore transmis. */
    static synchronized JSONObject current(Context c) {
        try {
            SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            JSONObject all = new JSONObject(sp.getString(KEY, "{}"));
            String monday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toString();
            return all.optJSONObject(monday);
        } catch (Exception e) {
            return null;
        }
    }
}
