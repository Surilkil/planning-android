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

import java.text.DateFormat;
import java.time.LocalDate;
import java.util.Date;

/** Widget « Ma semaine » : affiche le planning de l'utilisateur connecté pour la semaine en cours. */
public class WeekWidgetProvider extends AppWidgetProvider {
    private static final int[] ROW = {R.id.row0, R.id.row1, R.id.row2, R.id.row3, R.id.row4, R.id.row5, R.id.row6};
    private static final int[] DAY = {R.id.day0, R.id.day1, R.id.day2, R.id.day3, R.id.day4, R.id.day5, R.id.day6};
    private static final int[] TXT = {R.id.txt0, R.id.txt1, R.id.txt2, R.id.txt3, R.id.txt4, R.id.txt5, R.id.txt6};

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

    private static RemoteViews build(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_week);
        Intent open = new Intent(c, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(c, 0, open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        v.setOnClickPendingIntent(R.id.widget_root, pi);

        JSONObject p = WeekStore.current(c);
        for (int i = 0; i < 7; i++) {
            v.setViewVisibility(ROW[i], View.GONE);
        }
        if (p == null) {
            v.setTextViewText(R.id.w_title, c.getString(R.string.widget_label));
            v.setTextViewText(R.id.w_sub, c.getString(R.string.widget_empty));
            v.setTextViewText(R.id.w_foot, "");
            return v;
        }

        String today = LocalDate.now().toString();
        String site = p.optString("site", "");
        String user = p.optString("user", "");
        v.setTextViewText(R.id.w_title, c.getString(R.string.widget_label) + (site.isEmpty() ? "" : " · " + site));
        v.setTextViewText(R.id.w_sub, user);

        JSONArray days = p.optJSONArray("days");
        int n = days == null ? 0 : Math.min(days.length(), 7);
        for (int i = 0; i < n; i++) {
            JSONObject d = days.optJSONObject(i);
            if (d == null) {
                continue;
            }
            boolean isToday = today.equals(d.optString("d"));
            String text = d.optString("t", "");
            String astr = d.optString("a", "");
            if (!astr.isEmpty()) {
                text = text + "  ☎ " + astr;
            }
            v.setViewVisibility(ROW[i], View.VISIBLE);
            v.setTextViewText(DAY[i], (isToday ? "▸ " : "") + d.optString("l", ""));
            v.setTextViewText(TXT[i], text);
            v.setInt(ROW[i], "setBackgroundColor", color(d.optString("c", "#F1F3F4"), 0xFFF1F3F4));
            v.setTextColor(DAY[i], isToday ? 0xFF1A73E8 : 0xFF202124);
            v.setTextColor(TXT[i], 0xFF202124);
        }

        long updated = p.optLong("updated", 0);
        v.setTextViewText(R.id.w_foot, updated > 0
                ? c.getString(R.string.widget_updated) + " "
                + DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(new Date(updated))
                : "");
        return v;
    }
}
