package app.web.planningleger.twa;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Widget « Ma semaine » : une ligne de 7 blocs (lundi à dimanche) colorés selon le type de journée. */
public class WeekWidgetProvider extends AppWidgetProvider {
    private static final int ACCENT = 0xFF1A73E8;
    private static final int NEUTRAL = 0xFFE3E5E8;
    private static final String[] NAMES = {"LUN", "MAR", "MER", "JEU", "VEN", "SAM", "DIM"};
    private static final int[] BLOCK = {R.id.b0, R.id.b1, R.id.b2, R.id.b3, R.id.b4, R.id.b5, R.id.b6};
    private static final int[] BORDER = {R.id.bd0, R.id.bd1, R.id.bd2, R.id.bd3, R.id.bd4, R.id.bd5, R.id.bd6};
    private static final int[] FILL = {R.id.bg0, R.id.bg1, R.id.bg2, R.id.bg3, R.id.bg4, R.id.bg5, R.id.bg6};
    private static final int[] DAYNAME = {R.id.dn0, R.id.dn1, R.id.dn2, R.id.dn3, R.id.dn4, R.id.dn5, R.id.dn6};
    private static final int[] DAYNUM = {R.id.dd0, R.id.dd1, R.id.dd2, R.id.dd3, R.id.dd4, R.id.dd5, R.id.dd6};
    private static final int[] TYPE = {R.id.ty0, R.id.ty1, R.id.ty2, R.id.ty3, R.id.ty4, R.id.ty5, R.id.ty6};

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) {
            manager.updateAppWidget(id, build(context));
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String a = intent == null ? null : intent.getAction();
        if (Intent.ACTION_DATE_CHANGED.equals(a) || Intent.ACTION_TIME_CHANGED.equals(a)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(a)) {
            refreshAll(context);
        }
    }

    static void refreshAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, WeekWidgetProvider.class));
        for (int id : ids) {
            manager.updateAppWidget(id, build(context));
        }
    }

    private static int color(String hex, int fallback) {
        try {
            return Color.parseColor(hex);
        } catch (Exception e) {
            return fallback;
        }
    }

    /** Journée travaillée : couleur du statut assombrie pour la distinguer des jours non travaillés. */
    private static int deepen(int c) {
        int r = (int) (Color.red(c) * 0.78f);
        int g = (int) (Color.green(c) * 0.78f);
        int b = (int) (Color.blue(c) * 0.78f);
        return Color.rgb(r, g, b);
    }

    private static String typeLabel(String kind) {
        switch (kind) {
            case "present":
                return "Présent";
            case "courte":
                return "Courte";
            case "longue":
                return "Longue";
            default:
                return "";
        }
    }

    private static RemoteViews build(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_week);
        Intent open = new Intent(c, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(c, 0, open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        v.setOnClickPendingIntent(R.id.widget_root, pi);

        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d MMM", Locale.FRENCH);
        v.setTextViewText(R.id.w_banner, "Planning : semaine du " + fmt.format(monday) + " au " + fmt.format(monday.plusDays(6)));

        JSONObject p = WeekStore.current(c);
        if (p == null) {
            v.setViewVisibility(R.id.blocks, View.GONE);
            v.setViewVisibility(R.id.w_empty, View.VISIBLE);
            return v;
        }
        v.setViewVisibility(R.id.blocks, View.VISIBLE);
        v.setViewVisibility(R.id.w_empty, View.GONE);

        Map<String, JSONObject> byDate = new HashMap<>();
        JSONArray days = p.optJSONArray("days");
        for (int i = 0; days != null && i < days.length(); i++) {
            JSONObject d = days.optJSONObject(i);
            if (d != null) {
                byDate.put(d.optString("d"), d);
            }
        }

        for (int i = 0; i < 7; i++) {
            LocalDate date = monday.plusDays(i);
            JSONObject d = byDate.get(date.toString());
            boolean isToday = date.equals(today);

            v.setTextViewText(DAYNAME[i], NAMES[i]);
            v.setTextViewText(DAYNUM[i], String.valueOf(date.getDayOfMonth()));
            v.setViewVisibility(BORDER[i], isToday ? View.VISIBLE : View.GONE);
            if (isToday) {
                v.setInt(BORDER[i], "setColorFilter", ACCENT);
            }

            int fill = NEUTRAL;
            String label = "";
            if (d != null) {
                String kind = d.optString("k", "");
                label = typeLabel(kind);
                int base = color(d.optString("c", "#F1F3F4"), 0xFFF1F3F4);
                fill = label.isEmpty() ? base : deepen(base);
                if (!d.optString("a", "").isEmpty()) {
                    label = label.isEmpty() ? "☎" : label + " ☎";
                }
            }
            v.setInt(FILL[i], "setColorFilter", fill);
            v.setTextViewText(TYPE[i], label);
        }
        return v;
    }
}
