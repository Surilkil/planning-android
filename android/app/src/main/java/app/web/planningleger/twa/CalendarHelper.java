package app.web.planningleger.twa;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.provider.CalendarContract;
import android.provider.CalendarContract.Calendars;
import android.provider.CalendarContract.Events;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.TimeZone;

/** Ajoute le planning de l'utilisateur à un calendrier local « Planning » de l'agenda du téléphone. */
final class CalendarHelper {
    private static final String ACCOUNT = "Planning";

    private CalendarHelper() {
    }

    private static Uri syncUri(Uri base) {
        return base.buildUpon()
                .appendQueryParameter(CalendarContract.CALLER_IS_SYNCADAPTER, "true")
                .appendQueryParameter(Calendars.ACCOUNT_NAME, ACCOUNT)
                .appendQueryParameter(Calendars.ACCOUNT_TYPE, CalendarContract.ACCOUNT_TYPE_LOCAL)
                .build();
    }

    private static long ensureCalendar(ContentResolver cr) {
        Cursor cur = cr.query(Calendars.CONTENT_URI, new String[]{Calendars._ID},
                Calendars.ACCOUNT_NAME + "=? AND " + Calendars.ACCOUNT_TYPE + "=?",
                new String[]{ACCOUNT, CalendarContract.ACCOUNT_TYPE_LOCAL}, null);
        try {
            if (cur != null && cur.moveToFirst()) {
                return cur.getLong(0);
            }
        } finally {
            if (cur != null) {
                cur.close();
            }
        }
        ContentValues v = new ContentValues();
        v.put(Calendars.ACCOUNT_NAME, ACCOUNT);
        v.put(Calendars.ACCOUNT_TYPE, CalendarContract.ACCOUNT_TYPE_LOCAL);
        v.put(Calendars.NAME, "planning");
        v.put(Calendars.CALENDAR_DISPLAY_NAME, "Planning");
        v.put(Calendars.CALENDAR_COLOR, 0xFF1A73E8);
        v.put(Calendars.CALENDAR_ACCESS_LEVEL, Calendars.CAL_ACCESS_OWNER);
        v.put(Calendars.OWNER_ACCOUNT, ACCOUNT);
        v.put(Calendars.CALENDAR_TIME_ZONE, TimeZone.getDefault().getID());
        v.put(Calendars.VISIBLE, 1);
        v.put(Calendars.SYNC_EVENTS, 1);
        Uri created = cr.insert(syncUri(Calendars.CONTENT_URI), v);
        if (created == null) {
            throw new IllegalStateException("calendrier");
        }
        return ContentUris.parseId(created);
    }

    /** Remplace les événements de la semaine : pas de doublons si on relance l'ajout. */
    static String sync(Context context, String json) throws Exception {
        JSONObject p = new JSONObject(json);
        String weekTag = p.getString("weekTag");
        JSONArray events = p.getJSONArray("events");
        ContentResolver cr = context.getContentResolver();
        long calId = ensureCalendar(cr);

        cr.delete(syncUri(Events.CONTENT_URI),
                Events.CALENDAR_ID + "=? AND " + Events.SYNC_DATA1 + " LIKE ?",
                new String[]{String.valueOf(calId), "%" + weekTag + "%"});

        String tz = TimeZone.getDefault().getID();
        int added = 0;
        for (int i = 0; i < events.length(); i++) {
            JSONObject e = events.getJSONObject(i);
            boolean allDay = e.optBoolean("allDay", false);
            ContentValues v = new ContentValues();
            v.put(Events.CALENDAR_ID, calId);
            v.put(Events.SYNC_DATA1, e.getString("uid"));
            v.put(Events.TITLE, e.getString("title"));
            v.put(Events.DTSTART, e.getLong("start"));
            v.put(Events.DTEND, e.getLong("end"));
            v.put(Events.EVENT_TIMEZONE, allDay ? "UTC" : tz);
            v.put(Events.ALL_DAY, allDay ? 1 : 0);
            String color = e.optString("color", "");
            if (!color.isEmpty()) {
                try {
                    v.put(Events.EVENT_COLOR, Color.parseColor(color));
                } catch (IllegalArgumentException ignored) {
                    // couleur invalide : couleur du calendrier par défaut
                }
            }
            String loc = e.optString("location", "");
            if (!loc.isEmpty()) {
                v.put(Events.EVENT_LOCATION, loc);
            }
            String desc = e.optString("description", "");
            if (!desc.isEmpty()) {
                v.put(Events.DESCRIPTION, desc);
            }
            if (cr.insert(syncUri(Events.CONTENT_URI), v) != null) {
                added++;
            }
        }
        return added + " événement(s) ajouté(s) au calendrier « Planning » de votre téléphone.";
    }
}
