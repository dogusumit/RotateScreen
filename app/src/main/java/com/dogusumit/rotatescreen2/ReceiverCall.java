package com.dogusumit.rotatescreen2;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;

import androidx.core.content.ContextCompat;

public class ReceiverCall extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction()))
            return;

        // İzinler verilmemişse servisi başlatmanın anlamı yok.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                && (!Settings.System.canWrite(context) || !Settings.canDrawOverlays(context)))
            return;

        try {
            ContextCompat.startForegroundService(context, new Intent(context, MyService.class));
        } catch (Exception ignored) {
            // Android 12+ arka planda servis başlatma kısıtlamaları: cihaz yeniden
            // başlatıldığında sistem izin vermezse uygulama açılışta yeniden dener.
        }
    }
}
