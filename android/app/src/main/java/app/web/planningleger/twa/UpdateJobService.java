package app.web.planningleger.twa;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.job.JobParameters;
import android.app.job.JobService;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;

/** Vérifie en arrière-plan (environ toutes les 12 h) si une nouvelle version existe et envoie une notification. */
public class UpdateJobService extends JobService {
    static final int JOB_ID = 7001;
    private static final String CHANNEL = "updates";

    @Override
    public boolean onStartJob(final JobParameters params) {
        new Thread(() -> {
            try {
                String tag = UpdateChecker.fetchLatestTag();
                Context c = getApplicationContext();
                if (tag != null && UpdateChecker.isNewer(tag, MainActivity.versionName(c))) {
                    notifyUpdate(c, tag);
                }
            } catch (Exception ignored) {
                // réessai à la prochaine échéance
            } finally {
                jobFinished(params, false);
            }
        }).start();
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return false;
    }

    static void notifyUpdate(Context c, String tag) {
        SharedPreferences sp = c.getSharedPreferences("update", Context.MODE_PRIVATE);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null || !nm.areNotificationsEnabled() || tag.equals(sp.getString("notified", ""))) {
            return;
        }
        nm.createNotificationChannel(new NotificationChannel(CHANNEL, "Mises à jour", NotificationManager.IMPORTANCE_DEFAULT));
        PendingIntent pi = PendingIntent.getActivity(c, 1, new Intent(Intent.ACTION_VIEW, Uri.parse(UpdateChecker.APK)),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification n = new Notification.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_stat_update)
                .setContentTitle("Mise à jour de Planning")
                .setContentText("La version " + tag + " est disponible. Touchez pour la télécharger.")
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();
        nm.notify(1001, n);
        sp.edit().putString("notified", tag).apply();
    }
}
