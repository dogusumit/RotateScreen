package com.dogusumit.rotatescreen2;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.widget.RemoteViews;

import androidx.core.app.NotificationCompat;

/**
 * Uygulamanın kalıcı bildirimini oluşturur.
 *
 * Servis foreground servis olarak çalıştığı için her zaman bir bildirim gerekir.
 * Kullanıcı "Bildirim Alanında Göster" seçeneğini açtıysa yön düğmeli özel
 * bildirim, kapalıysa durum çubuğunda görünmeyen (IMPORTANCE_MIN) sessiz
 * bildirim kullanılır.
 */
final class MyNotification {

    private static final String CHANNEL_CONTROLS = "rotatescreen_controls";
    private static final String CHANNEL_SERVICE = "rotatescreen_service";

    static final int NOTIFICATION_ID = 1;

    private MyNotification() {
    }

    static void createChannels(Context ctx) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O)
            return;

        NotificationManager manager = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null)
            return;

        NotificationChannel controls = new NotificationChannel(
                CHANNEL_CONTROLS, ctx.getString(R.string.channel_controls),
                NotificationManager.IMPORTANCE_LOW);
        controls.setShowBadge(false);
        controls.enableVibration(false);
        controls.setSound(null, null);
        manager.createNotificationChannel(controls);

        NotificationChannel service = new NotificationChannel(
                CHANNEL_SERVICE, ctx.getString(R.string.channel_service),
                NotificationManager.IMPORTANCE_MIN);
        service.setShowBadge(false);
        service.enableVibration(false);
        service.setSound(null, null);
        manager.createNotificationChannel(service);
    }

    static Notification build(Context ctx) {
        createChannels(ctx);

        SharedPreferences settings = ctx.getSharedPreferences("com.dogusumit.rotatescreen2", 0);
        boolean paneldeGoster = settings.getBoolean("Notification", false);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(ctx,
                paneldeGoster ? CHANNEL_CONTROLS : CHANNEL_SERVICE)
                .setSmallIcon(R.mipmap.ic_none)
                .setContentTitle(ctx.getString(R.string.app_name))
                .setContentText(ctx.getString(R.string.str5))
                .setContentIntent(activityIntent(ctx))
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .setSilent(true)
                .setPriority(paneldeGoster ? NotificationCompat.PRIORITY_LOW : NotificationCompat.PRIORITY_MIN)
                .setVisibility(NotificationCompat.VISIBILITY_SECRET);

        if (paneldeGoster) {
            RemoteViews views = new RemoteViews(ctx.getPackageName(), R.layout.notifi_layout);
            setImages(ctx, views);
            setListeners(ctx, views);
            builder.setStyle(new NotificationCompat.DecoratedCustomViewStyle())
                    .setCustomContentView(views)
                    .setCustomBigContentView(views);
        }

        return builder.build();
    }

    static PendingIntent activityIntent(Context ctx) {
        Intent intent = new Intent(ctx, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(ctx, 0, intent, pendingIntentFlags());
    }

    static PendingIntent serviceIntent(Context ctx, String action, int requestCode) {
        Intent intent = new Intent(ctx, MyService.class);
        intent.setAction(action);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            return PendingIntent.getForegroundService(ctx, requestCode, intent, pendingIntentFlags());
        return PendingIntent.getService(ctx, requestCode, intent, pendingIntentFlags());
    }

    private static int pendingIntentFlags() {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            flags |= PendingIntent.FLAG_IMMUTABLE;
        return flags;
    }

    private static void setListeners(Context ctx, RemoteViews view) {
        view.setOnClickPendingIntent(R.id.notif_but_0, serviceIntent(ctx, "action0", 0));
        view.setOnClickPendingIntent(R.id.notif_but_1, serviceIntent(ctx, "action1", 1));
        view.setOnClickPendingIntent(R.id.notif_but_2, serviceIntent(ctx, "action2", 2));
        view.setOnClickPendingIntent(R.id.notif_but_3, serviceIntent(ctx, "action3", 3));
        view.setOnClickPendingIntent(R.id.notif_but_4, serviceIntent(ctx, "action4", 4));
        view.setOnClickPendingIntent(R.id.notif_but_5, serviceIntent(ctx, "action5", 5));
    }

    private static void setImages(Context ctx, RemoteViews remoteViews) {
        SharedPreferences settings = ctx.getSharedPreferences("com.dogusumit.rotatescreen2", 0);
        int yon = settings.getInt("Orientation", 0);
        boolean kilit = settings.getBoolean("Lock", false);

        if (kilit)
            remoteViews.setImageViewResource(R.id.notif_but_5, R.mipmap.kilit_mavi);
        else
            remoteViews.setImageViewResource(R.id.notif_but_5, R.mipmap.kilitle);
        switch (yon) {
            case 0:
                remoteViews.setImageViewResource(R.id.notif_but_0, R.mipmap.otomatik_mavi);
                remoteViews.setImageViewResource(R.id.notif_but_1, R.mipmap.telefon);
                remoteViews.setImageViewResource(R.id.notif_but_2, R.drawable.ic_telefon_180);
                remoteViews.setImageViewResource(R.id.notif_but_3, R.drawable.ic_telefon_90);
                remoteViews.setImageViewResource(R.id.notif_but_4, R.drawable.ic_telefon_270);
                break;
            case 1:
                remoteViews.setImageViewResource(R.id.notif_but_0, R.mipmap.otomatik);
                remoteViews.setImageViewResource(R.id.notif_but_1, R.mipmap.telefon_mavi);
                remoteViews.setImageViewResource(R.id.notif_but_2, R.drawable.ic_telefon_180);
                remoteViews.setImageViewResource(R.id.notif_but_3, R.drawable.ic_telefon_90);
                remoteViews.setImageViewResource(R.id.notif_but_4, R.drawable.ic_telefon_270);
                break;
            case 2:
                remoteViews.setImageViewResource(R.id.notif_but_0, R.mipmap.otomatik);
                remoteViews.setImageViewResource(R.id.notif_but_1, R.mipmap.telefon);
                remoteViews.setImageViewResource(R.id.notif_but_2, R.drawable.ic_telefon_mavi_180);
                remoteViews.setImageViewResource(R.id.notif_but_3, R.drawable.ic_telefon_90);
                remoteViews.setImageViewResource(R.id.notif_but_4, R.drawable.ic_telefon_270);
                break;
            case 3:
                remoteViews.setImageViewResource(R.id.notif_but_0, R.mipmap.otomatik);
                remoteViews.setImageViewResource(R.id.notif_but_1, R.mipmap.telefon);
                remoteViews.setImageViewResource(R.id.notif_but_2, R.drawable.ic_telefon_180);
                remoteViews.setImageViewResource(R.id.notif_but_3, R.drawable.ic_telefon_mavi_90);
                remoteViews.setImageViewResource(R.id.notif_but_4, R.drawable.ic_telefon_270);
                break;
            case 4:
                remoteViews.setImageViewResource(R.id.notif_but_0, R.mipmap.otomatik);
                remoteViews.setImageViewResource(R.id.notif_but_1, R.mipmap.telefon);
                remoteViews.setImageViewResource(R.id.notif_but_2, R.drawable.ic_telefon_180);
                remoteViews.setImageViewResource(R.id.notif_but_3, R.drawable.ic_telefon_90);
                remoteViews.setImageViewResource(R.id.notif_but_4, R.drawable.ic_telefon_mavi_270);
                break;
            default:
                break;
        }
    }
}
