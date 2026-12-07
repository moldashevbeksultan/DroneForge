package com.example.droneforge.services;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.example.droneforge.R;
import com.example.droneforge.activities.MainActivity;

public class MusicService extends Service {

    public static final String ACTION_START = "com.example.droneforge.action.START_MUSIC";
    public static final String ACTION_STOP = "com.example.droneforge.action.STOP_MUSIC";

    private static final String CHANNEL_ID = "droneforge_music";
    private static final int NOTIFICATION_ID = 501;

    private MediaPlayer mediaPlayer;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        Log.d("DroneMusicService", "MusicService создан.");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? ACTION_START : intent.getAction();
        if (ACTION_STOP.equals(action)) {
            stopPlayback();
            stopForeground(true);
            stopSelf(startId);
            return START_NOT_STICKY;
        }

        startForeground(NOTIFICATION_ID, createNotification());
        if (mediaPlayer == null) {
            startPlayback();
        }
        return START_STICKY;
    }

    private void startPlayback() {
        Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        if (soundUri == null) {
            Log.e("DroneMusicService", "На устройстве не задан системный звук уведомления.");
            stopForeground(true);
            stopSelf();
            return;
        }

        mediaPlayer = MediaPlayer.create(this, soundUri);
        if (mediaPlayer == null) {
            Log.e("DroneMusicService", "MediaPlayer не смог открыть системный звук.");
            stopForeground(true);
            stopSelf();
            return;
        }

        mediaPlayer.setLooping(true);
        mediaPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener() {
            @Override
            public boolean onError(MediaPlayer player, int what, int extra) {
                Log.e("DroneMusicService", "Ошибка воспроизведения MediaPlayer: "
                        + what + ", " + extra);
                stopSelf();
                return true;
            }
        });
        mediaPlayer.start();
        Log.d("DroneMusicService", "Воспроизводится системный звук-заглушка.");
    }

    private Notification createNotification() {
        Intent openAppIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_part_motor)
                .setContentTitle(getString(R.string.music_notification_title))
                .setContentText(getString(R.string.music_notification_text))
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.music_notification_channel),
                    NotificationManager.IMPORTANCE_LOW);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    private void stopPlayback() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        stopPlayback();
        stopForeground(true);
        Log.d("DroneMusicService", "MusicService остановлен, MediaPlayer освобождён.");
        super.onDestroy();
    }
}
