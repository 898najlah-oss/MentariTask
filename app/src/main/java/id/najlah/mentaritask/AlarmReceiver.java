package id.najlah.mentaritask;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

public class AlarmReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID = "mentaritas_deadline_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        String judulTugas = intent.getStringExtra("judul_tugas");
        String mataKuliah = intent.getStringExtra("mata_kuliah");
        int notifId = intent.getIntExtra("notif_id", (int) (System.currentTimeMillis() % 100000));

        if (judulTugas == null || judulTugas.isEmpty()) {
            judulTugas = "Tugas Perkuliahan";
        }
        if (mataKuliah == null || mataKuliah.isEmpty()) {
            mataKuliah = "Umum";
        }

        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager != null) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Pengingat Deadline Tugas",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifikasi pengingat tenggat waktu tugas di MentariTask");
            manager.createNotificationChannel(channel);
        }

        Intent bukaAppIntent = new Intent(context, MainActivity.class);
        bukaAppIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                notifId,
                bukaAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Deadline Tugas: " + judulTugas)
                .setContentText("Mata Kuliah: " + mataKuliah)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        if (manager != null) {
            manager.notify(notifId, builder.build());
        }
    }
}