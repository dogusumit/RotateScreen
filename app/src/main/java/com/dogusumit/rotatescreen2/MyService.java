package com.dogusumit.rotatescreen2;

import android.app.Notification;
import android.app.Service;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.ServiceInfo;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.util.Log;
import android.view.Surface;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.RemoteViews;
import android.widget.Toast;


public class MyService extends Service {
    private static final String TAG = "MyService";

    LinearLayout oriChng;
    WindowManager.LayoutParams oriPrm;
    WindowManager wm;
    boolean isAdded;
    SharedPreferences sharedPreferences;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // Foreground servis başlatıldıktan sonra 5 saniye içinde bildirim şart.
        bildirimiGuncelle();

        try {
            if (!izinlerVerildi()) {
                stopSelf();
                return START_NOT_STICKY;
            }

            if (intent != null)
                if (intent.getAction() != null)
                    actionYorumla(intent.getAction());

            ekranDondur();
            updateWidget(getApplicationContext());
            bildirimiGuncelle();
        } catch (Exception e) {
            Log.e(TAG, String.valueOf(e.getMessage()));
        }
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        sharedPreferences = getApplicationContext().getSharedPreferences("com.dogusumit.rotatescreen2", 0);
        MyNotification.createChannels(this);

        oriChng = new LinearLayout(getBaseContext());
        oriChng.setClickable(false);
        oriChng.setFocusable(false);
        oriChng.setFocusableInTouchMode(false);
        oriChng.setLongClickable(false);
        oriChng.setVisibility(View.VISIBLE);

        int tip;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            tip = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        else
            tip = WindowManager.LayoutParams.TYPE_SYSTEM_OVERLAY;

        oriPrm = new WindowManager.LayoutParams(
                tip, WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.RGBA_8888);
        wm = (WindowManager) getSystemService(Service.WINDOW_SERVICE);

        isAdded = false;
    }

    @Override
    public void onDestroy() {
        if (isAdded && wm != null) {
            try {
                wm.removeView(oriChng);
            } catch (Exception e) {
                Log.e(TAG, String.valueOf(e.getMessage()));
            }
            isAdded = false;
        }
        super.onDestroy();
    }

    private boolean izinlerVerildi() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            boolean canWrite = Settings.System.canWrite(this);
            boolean canDraw = Settings.canDrawOverlays(this);
            Log.d(TAG, "izinlerVerildi: canWrite=" + canWrite + ", canDraw=" + canDraw);
            return canWrite && canDraw;
        }
        return true;
    }

    private void bildirimiGuncelle() {
        try {
            Notification bildirim = MyNotification.build(this);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
                startForeground(MyNotification.NOTIFICATION_ID, bildirim,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            else
                startForeground(MyNotification.NOTIFICATION_ID, bildirim);
        } catch (Exception e) {
            Log.e(TAG, String.valueOf(e.getMessage()));
        }
    }

    void ekranDondur() {
        try {
            boolean kilit = sharedPreferences.getBoolean("Lock", false);
            int yon = sharedPreferences.getInt("Orientation", 0);
            switch (yon) {
                default:
                    Settings.System.putInt(getContentResolver(), Settings.System.ACCELEROMETER_ROTATION, 1);
                    sharedPreferences.edit().putBoolean("Lock",false).apply();
                    if (isAdded) {
                        wm.removeView(oriChng);
                        isAdded = false;
                    }
                    break;
                case 1:
                    Settings.System.putInt(getContentResolver(), Settings.System.ACCELEROMETER_ROTATION, 0);
                    Settings.System.putInt(getContentResolver(), Settings.System.USER_ROTATION, Surface.ROTATION_0);
                    if (!kilit) {
                        if (isAdded) {
                            wm.removeView(oriChng);
                            isAdded = false;
                        }
                    } else {
                        oriPrm.screenOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
                        if (isAdded)
                            wm.updateViewLayout(oriChng, oriPrm);
                        else {
                            wm.addView(oriChng, oriPrm);
                            isAdded = true;
                        }
                    }
                    break;
                case 2:
                    Settings.System.putInt(getContentResolver(), Settings.System.ACCELEROMETER_ROTATION, 0);
                    Settings.System.putInt(getContentResolver(), Settings.System.USER_ROTATION, Surface.ROTATION_180);
                    if (!kilit) {
                        if (isAdded) {
                            wm.removeView(oriChng);
                            isAdded = false;
                        }
                    } else {
                        oriPrm.screenOrientation = ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT;
                        if (isAdded)
                            wm.updateViewLayout(oriChng, oriPrm);
                        else {
                            wm.addView(oriChng, oriPrm);
                            isAdded = true;
                        }
                    }
                    break;
                case 3:
                    Settings.System.putInt(getContentResolver(), Settings.System.ACCELEROMETER_ROTATION, 0);
                    Settings.System.putInt(getContentResolver(), Settings.System.USER_ROTATION, Surface.ROTATION_90);
                    if (!kilit) {
                        if (isAdded) {
                            wm.removeView(oriChng);
                            isAdded = false;
                        }
                    } else {
                        oriPrm.screenOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE;
                        if (isAdded)
                            wm.updateViewLayout(oriChng, oriPrm);
                        else {
                            wm.addView(oriChng, oriPrm);
                            isAdded = true;
                        }
                    }
                    break;
                case 4:
                    Settings.System.putInt(getContentResolver(), Settings.System.ACCELEROMETER_ROTATION, 0);
                    Settings.System.putInt(getContentResolver(), Settings.System.USER_ROTATION, Surface.ROTATION_270);
                    if (!kilit) {
                        if (isAdded) {
                            wm.removeView(oriChng);
                            isAdded = false;
                        }
                    } else {
                        oriPrm.screenOrientation = ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE;
                        if (isAdded)
                            wm.updateViewLayout(oriChng, oriPrm);
                        else {
                            wm.addView(oriChng, oriPrm);
                            isAdded = true;
                        }
                    }
                    break;
            }
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    void actionYorumla(String action) {
        try {
            if (action != null) {
                if (action.equals("action0")) {
                    sharedPreferences.edit().putInt("Orientation", 0).apply();
                } else if (action.equals("action1")) {
                    sharedPreferences.edit().putInt("Orientation", 1).apply();
                } else if (action.equals("action2")) {
                    sharedPreferences.edit().putInt("Orientation", 2).apply();
                } else if (action.equals("action3")) {
                    sharedPreferences.edit().putInt("Orientation", 3).apply();
                } else if (action.equals("action4")) {
                    sharedPreferences.edit().putInt("Orientation", 4).apply();
                } else if (action.equals("action5")) {
                    boolean kilit = sharedPreferences.getBoolean("Lock", false);
                    sharedPreferences.edit().putBoolean("Lock", !kilit).apply();
                }
            }
        } catch (Exception e) {
            Toast.makeText(getApplicationContext(), e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    void updateWidget(Context context) {
        try {
            ComponentName thisWidget = new ComponentName(context, AppWidget.class);
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            int[] allWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget);
            if (allWidgetIds != null && allWidgetIds.length > 0) {
                AppWidget appWidgetProvider = new AppWidget();
                for (int widgetId : allWidgetIds) {
                    RemoteViews remoteViews = appWidgetProvider.klikEkle(context);
                    appWidgetManager.updateAppWidget(widgetId, remoteViews);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "updateWidget error: " + e.getMessage());
        }
    }
}
