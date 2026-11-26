package com.dogusumit.rotatescreen2;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;
import android.widget.RemoteViews;

import androidx.core.content.ContextCompat;

public class AppWidget extends AppWidgetProvider {

    private static final String TAG = "AppWidget";

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent != null ? intent.getAction() : null;
        if (action != null) {
            if (action.startsWith("action")) {
                try {
                    Intent serviceIntent = new Intent(context, MyService.class);
                    serviceIntent.setAction(action);
                    ContextCompat.startForegroundService(context, serviceIntent);
                } catch (Exception e) {
                    Log.e(TAG, "Error starting service from widget: " + e.getMessage());
                }
            } else if (Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)
                    || Intent.ACTION_BOOT_COMPLETED.equals(action)) {
                try {
                    AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
                    ComponentName thisWidget = new ComponentName(context, AppWidget.class);
                    int[] appWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget);
                    if (appWidgetIds != null && appWidgetIds.length > 0) {
                        onUpdate(context, appWidgetManager, appWidgetIds);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error updating widgets on package replace: " + e.getMessage());
                }
            }
        }
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        ComponentName thisWidget = new ComponentName(context, AppWidget.class);
        int[] allWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget);
        if (allWidgetIds != null) {
            for (int widgetId : allWidgetIds) {
                RemoteViews remoteViews = klikEkle(context);
                appWidgetManager.updateAppWidget(widgetId, remoteViews);
            }
        }
    }

    private static PendingIntent serviceIntent(Context ctx, String action, int requestCode) {
        Intent intent = new Intent(ctx, MyService.class);
        intent.setAction(action);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return PendingIntent.getForegroundService(ctx, requestCode, intent, flags);
        } else {
            return PendingIntent.getService(ctx, requestCode, intent, flags);
        }
    }

    RemoteViews klikEkle(Context context) {
        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.app_widget);
        remoteViews.setOnClickPendingIntent(R.id.wid_but_0, serviceIntent(context, "action0", 10));
        remoteViews.setOnClickPendingIntent(R.id.wid_but_1, serviceIntent(context, "action1", 11));
        remoteViews.setOnClickPendingIntent(R.id.wid_but_2, serviceIntent(context, "action2", 12));
        remoteViews.setOnClickPendingIntent(R.id.wid_but_3, serviceIntent(context, "action3", 13));
        remoteViews.setOnClickPendingIntent(R.id.wid_but_4, serviceIntent(context, "action4", 14));
        remoteViews.setOnClickPendingIntent(R.id.wid_but_5, serviceIntent(context, "action5", 15));

        SharedPreferences settings = context.getSharedPreferences("com.dogusumit.rotatescreen2", 0);
        int yon = settings.getInt("Orientation",0);
        boolean kilit = settings.getBoolean("Lock",false);

        if (kilit)
            remoteViews.setImageViewResource(R.id.wid_but_5,R.mipmap.kilit_mavi);
        else
            remoteViews.setImageViewResource(R.id.wid_but_5,R.mipmap.kilitle);
        switch (yon) {
            case 0:
                remoteViews.setImageViewResource(R.id.wid_but_0, R.mipmap.otomatik_mavi);
                remoteViews.setImageViewResource(R.id.wid_but_1, R.mipmap.telefon);
                remoteViews.setImageViewResource(R.id.wid_but_2, R.drawable.ic_telefon_180);
                remoteViews.setImageViewResource(R.id.wid_but_3, R.drawable.ic_telefon_90);
                remoteViews.setImageViewResource(R.id.wid_but_4, R.drawable.ic_telefon_270);
                break;
            case 1:
                remoteViews.setImageViewResource(R.id.wid_but_0, R.mipmap.otomatik);
                remoteViews.setImageViewResource(R.id.wid_but_1, R.mipmap.telefon_mavi);
                remoteViews.setImageViewResource(R.id.wid_but_2, R.drawable.ic_telefon_180);
                remoteViews.setImageViewResource(R.id.wid_but_3, R.drawable.ic_telefon_90);
                remoteViews.setImageViewResource(R.id.wid_but_4, R.drawable.ic_telefon_270);
                break;
            case 2:
                remoteViews.setImageViewResource(R.id.wid_but_0, R.mipmap.otomatik);
                remoteViews.setImageViewResource(R.id.wid_but_1, R.mipmap.telefon);
                remoteViews.setImageViewResource(R.id.wid_but_2, R.drawable.ic_telefon_mavi_180);
                remoteViews.setImageViewResource(R.id.wid_but_3, R.drawable.ic_telefon_90);
                remoteViews.setImageViewResource(R.id.wid_but_4, R.drawable.ic_telefon_270);
                break;
            case 3:
                remoteViews.setImageViewResource(R.id.wid_but_0, R.mipmap.otomatik);
                remoteViews.setImageViewResource(R.id.wid_but_1, R.mipmap.telefon);
                remoteViews.setImageViewResource(R.id.wid_but_2, R.drawable.ic_telefon_180);
                remoteViews.setImageViewResource(R.id.wid_but_3, R.drawable.ic_telefon_mavi_90);
                remoteViews.setImageViewResource(R.id.wid_but_4, R.drawable.ic_telefon_270);
                break;
            case 4:
                remoteViews.setImageViewResource(R.id.wid_but_0, R.mipmap.otomatik);
                remoteViews.setImageViewResource(R.id.wid_but_1, R.mipmap.telefon);
                remoteViews.setImageViewResource(R.id.wid_but_2, R.drawable.ic_telefon_180);
                remoteViews.setImageViewResource(R.id.wid_but_3, R.drawable.ic_telefon_90);
                remoteViews.setImageViewResource(R.id.wid_but_4, R.drawable.ic_telefon_mavi_270);
                break;
            default:
                break;
        }
        return remoteViews;
    }

    @Override
    public void onEnabled(Context context) {
        super.onEnabled(context);
        SharedPreferences settings = context.getSharedPreferences("com.dogusumit.rotatescreen2", 0);
        SharedPreferences.Editor editor = settings.edit();
        editor.putBoolean("Widget",true);
        editor.apply();
    }

    @Override
    public void onDisabled(Context context) {
        super.onDisabled(context);
        SharedPreferences settings = context.getSharedPreferences("com.dogusumit.rotatescreen2", 0);
        SharedPreferences.Editor editor = settings.edit();
        editor.putBoolean("Widget",false);
        editor.apply();
    }
}
