package com.dogusumit.rotatescreen2;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private static final int REQ_POST_NOTIFICATIONS = 1001;

    final Context context = this;
    private Spinner spinner;
    private CheckBox lockCheckBox;
    private CheckBox bildirimKutusu;
    private TextView tvActiveOrientation;

    private TextView tvOverlayPermStatus;
    private TextView tvOverlayPermDesc;
    private Button btnGrantOverlay;

    private TextView tvWriteSettingsStatus;
    private TextView tvWriteSettingsDesc;
    private Button btnGrantWriteSettings;

    private TextView tvNotificationPermStatus;
    private TextView tvNotificationPermDesc;
    private Button btnGrantNotification;

    private SharedPreferences sharedPreferences;
    private SharedPreferences.OnSharedPreferenceChangeListener preferenceChangeListener;
    private boolean isUpdatingUi = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        kenarBosluklariniAyarla();

        sharedPreferences = context.getSharedPreferences("com.dogusumit.rotatescreen2", 0);

        tvActiveOrientation = findViewById(R.id.tvActiveOrientation);
        spinner = findViewById(R.id.spinner1);
        lockCheckBox = findViewById(R.id.checkbox1);
        bildirimKutusu = findViewById(R.id.checkbox2);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.spin_items, R.layout.spinner_item);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinner.setAdapter(adapter);

        tvOverlayPermStatus = findViewById(R.id.tvOverlayPermStatus);
        tvOverlayPermDesc = findViewById(R.id.tvOverlayPermDesc);
        btnGrantOverlay = findViewById(R.id.btnGrantOverlay);

        tvWriteSettingsStatus = findViewById(R.id.tvWriteSettingsStatus);
        tvWriteSettingsDesc = findViewById(R.id.tvWriteSettingsDesc);
        btnGrantWriteSettings = findViewById(R.id.btnGrantWriteSettings);

        tvNotificationPermStatus = findViewById(R.id.tvNotificationPermStatus);
        tvNotificationPermDesc = findViewById(R.id.tvNotificationPermDesc);
        btnGrantNotification = findViewById(R.id.btnGrantNotification);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (isUpdatingUi) return;
                if (!izinlerSessizKontrolEt()) {
                    toastla("Bu özelliği kullanmak için lütfen aşağıdaki 'İZİN VER' butonuna tıklayarak gerekli izinleri onaylayın.");
                    return;
                }
                sharedPreferences.edit().putInt("Orientation", position).apply();
                servisBaslat();
                kilitIptal(position);
                aktifYonuGuncelle(position);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        lockCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isUpdatingUi) return;
                if (isChecked && !izinlerSessizKontrolEt()) {
                    lockCheckBox.setChecked(false);
                    toastla("Yön kilidini aktif etmek için lütfen aşağıdaki 'İZİN VER' butonuna tıklayarak gerekli izinleri onaylayın.");
                    return;
                }
                sharedPreferences.edit().putBoolean("Lock", isChecked).apply();
                if (izinlerSessizKontrolEt())
                    servisBaslat();
            }
        });

        bildirimKutusu.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isUpdatingUi) return;
                if (isChecked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    bildirimKutusu.setChecked(false);
                    bildirimIzniIste();
                    toastla(getString(R.string.bildirim_izni_gerekli));
                    return;
                }
                sharedPreferences.edit().putBoolean("Notification", isChecked).apply();
                if (izinlerSessizKontrolEt())
                    servisBaslat();
            }
        });

        preferenceChangeListener = new SharedPreferences.OnSharedPreferenceChangeListener() {
            @Override
            public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
                uiGuncelle();
            }
        };

        uiGuncelle();
    }

    @Override
    protected void onResume() {
        super.onResume();
        uiGuncelle();
        if (sharedPreferences != null && preferenceChangeListener != null) {
            sharedPreferences.registerOnSharedPreferenceChangeListener(preferenceChangeListener);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sharedPreferences != null && preferenceChangeListener != null) {
            sharedPreferences.unregisterOnSharedPreferenceChangeListener(preferenceChangeListener);
        }
    }

    private void uiGuncelle() {
        if (sharedPreferences == null) return;
        isUpdatingUi = true;
        try {
            int yon = sharedPreferences.getInt("Orientation", 0);
            boolean kilit = sharedPreferences.getBoolean("Lock", false);
            boolean bildirim = sharedPreferences.getBoolean("Notification", false);

            if (spinner != null && !spinner.hasFocus() && spinner.getSelectedItemPosition() != yon) {
                spinner.setSelection(yon);
            }
            if (lockCheckBox != null && lockCheckBox.isChecked() != kilit) {
                lockCheckBox.setChecked(kilit);
            }
            if (bildirimKutusu != null && bildirimKutusu.isChecked() != bildirim) {
                bildirimKutusu.setChecked(bildirim);
            }
            kilitIptal(yon);
            aktifYonuGuncelle(yon);
            izinDurumlariniGuncelle();
        } finally {
            isUpdatingUi = false;
        }
    }

    private void aktifYonuGuncelle(int yon) {
        if (tvActiveOrientation != null) {
            String[] items = getResources().getStringArray(R.array.spin_items);
            if (yon >= 0 && yon < items.length) {
                tvActiveOrientation.setText(getString(R.string.active_orientation_format, items[yon]));
            }
        }
    }

    private void izinDurumlariniGuncelle() {
        View cardPermissions = findViewById(R.id.cardPermissions);
        View layoutOverlayPerm = findViewById(R.id.layoutOverlayPerm);
        View dividerOverlay = findViewById(R.id.dividerOverlay);
        View layoutWriteSettings = findViewById(R.id.layoutWriteSettings);
        View dividerWriteSettings = findViewById(R.id.dividerWriteSettings);
        View layoutNotificationPerm = findViewById(R.id.layoutNotificationPerm);

        boolean hasVisiblePerms = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M || Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU;

        // 1. Üstte Gösterilme İzni (SYSTEM_ALERT_WINDOW) - Android 6.0+ (API 23+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (layoutOverlayPerm != null) {
                layoutOverlayPerm.setVisibility(View.VISIBLE);
            }
            if (tvOverlayPermDesc != null) {
                tvOverlayPermDesc.setText(R.string.perm_overlay_desc_req);
            }
            boolean overlayGranted = Settings.canDrawOverlays(this);
            if (overlayGranted) {
                setPermissionStatusBadge(tvOverlayPermStatus, btnGrantOverlay, R.string.perm_status_granted,
                        R.drawable.bg_badge_granted, R.color.badge_granted_text, false, null);
            } else {
                setPermissionStatusBadge(tvOverlayPermStatus, btnGrantOverlay, R.string.perm_status_denied,
                        R.drawable.bg_badge_denied, R.color.badge_denied_text, true, v -> ustteGosterIzniIste());
            }
        } else {
            if (layoutOverlayPerm != null) {
                layoutOverlayPerm.setVisibility(View.GONE);
            }
            if (dividerOverlay != null) {
                dividerOverlay.setVisibility(View.GONE);
            }
        }

        // 2. Sistem Ayarlarını Değiştirme (WRITE_SETTINGS) - Android 6.0+ (API 23+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (layoutWriteSettings != null) {
                layoutWriteSettings.setVisibility(View.VISIBLE);
            }
            if (tvWriteSettingsDesc != null) {
                tvWriteSettingsDesc.setText(R.string.perm_write_settings_desc_req);
            }
            boolean writeGranted = Settings.System.canWrite(this);
            if (writeGranted) {
                setPermissionStatusBadge(tvWriteSettingsStatus, btnGrantWriteSettings, R.string.perm_status_granted,
                        R.drawable.bg_badge_granted, R.color.badge_granted_text, false, null);
            } else {
                setPermissionStatusBadge(tvWriteSettingsStatus, btnGrantWriteSettings, R.string.perm_status_denied,
                        R.drawable.bg_badge_denied, R.color.badge_denied_text, true, v -> sistemAyariIzniIste());
            }
        } else {
            if (layoutWriteSettings != null) {
                layoutWriteSettings.setVisibility(View.GONE);
            }
            if (dividerWriteSettings != null) {
                dividerWriteSettings.setVisibility(View.GONE);
            }
        }

        // 3. Bildirim Gönderme İzni (POST_NOTIFICATIONS) - Android 13+ (API 33+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (layoutNotificationPerm != null) {
                layoutNotificationPerm.setVisibility(View.VISIBLE);
            }
            if (tvNotificationPermDesc != null) {
                tvNotificationPermDesc.setText(R.string.perm_notification_desc_req);
            }
            boolean notifGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
            if (notifGranted) {
                setPermissionStatusBadge(tvNotificationPermStatus, btnGrantNotification, R.string.perm_status_granted,
                        R.drawable.bg_badge_granted, R.color.badge_granted_text, false, null);
            } else {
                setPermissionStatusBadge(tvNotificationPermStatus, btnGrantNotification, R.string.perm_status_denied,
                        R.drawable.bg_badge_denied, R.color.badge_denied_text, true, v -> bildirimIzniIste());
            }
        } else {
            if (layoutNotificationPerm != null) {
                layoutNotificationPerm.setVisibility(View.GONE);
            }
        }

        if (cardPermissions != null) {
            cardPermissions.setVisibility(hasVisiblePerms ? View.VISIBLE : View.GONE);
        }

        if (spinner != null) {
            spinner.setEnabled(true);
            spinner.setAlpha(1.0f);
        }
        if (lockCheckBox != null) {
            int yon = sharedPreferences.getInt("Orientation", 0);
            kilitIptal(yon);
            lockCheckBox.setAlpha(1.0f);
        }
        if (bildirimKutusu != null) {
            bildirimKutusu.setEnabled(true);
            bildirimKutusu.setAlpha(1.0f);
        }
    }

    private void setPermissionStatusBadge(TextView statusTv, Button grantBtn, int textResId, int bgResId,
                                           int textColorResId, boolean showGrantBtn, View.OnClickListener grantClickListener) {
        if (statusTv != null) {
            statusTv.setText(textResId);
            statusTv.setBackgroundResource(bgResId);
            statusTv.setTextColor(ContextCompat.getColor(this, textColorResId));
            statusTv.setVisibility(View.VISIBLE);
        }
        if (grantBtn != null) {
            if (showGrantBtn) {
                grantBtn.setVisibility(View.VISIBLE);
                grantBtn.setOnClickListener(grantClickListener);
            } else {
                grantBtn.setVisibility(View.GONE);
                grantBtn.setOnClickListener(null);
            }
        }
    }

    private void ustteGosterIzniIste() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        } catch (Exception e) {
            toastla(e.getLocalizedMessage());
        }
    }

    private void sistemAyariIzniIste() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,
                        Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        } catch (Exception e) {
            toastla(e.getLocalizedMessage());
        }
    }

    private void kenarBosluklariniAyarla() {
        final View root = findViewById(R.id.root);
        if (root != null) {
            ViewCompat.setOnApplyWindowInsetsListener(root, new OnApplyWindowInsetsListener() {
                @Override
                public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
                    v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                    return insets;
                }
            });
        }
    }

    private void bildirimIzniIste() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_POST_NOTIFICATIONS);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_POST_NOTIFICATIONS) {
            boolean izinVerildi = grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            if (!izinVerildi && bildirimKutusu != null && bildirimKutusu.isChecked()) {
                bildirimKutusu.setChecked(false);
                toastla(getString(R.string.bildirim_izni_gerekli));
            }
            izinDurumlariniGuncelle();
        }
    }

    boolean izinlerSessizKontrolEt() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                boolean canDraw = Settings.canDrawOverlays(context);
                boolean canWrite = Settings.System.canWrite(context);
                return canDraw && canWrite;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void servisBaslat() {
        try {
            ContextCompat.startForegroundService(this, new Intent(this, MyService.class));
        } catch (Exception e) {
            toastla(e.getLocalizedMessage());
        }
    }

    void kilitIptal(int a){
        if (a == 0) {
            if (lockCheckBox != null) {
                lockCheckBox.setEnabled(false);
                lockCheckBox.setChecked(false);
            }
        } else {
            if (lockCheckBox != null) {
                lockCheckBox.setEnabled(true);
            }
        }
    }

    private void uygulamayiOyla() {
        Uri uri = Uri.parse("market://details?id=" + context.getPackageName());
        Intent goToMarket = new Intent(Intent.ACTION_VIEW, uri);
        goToMarket.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY |
                Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
        try {
            startActivity(goToMarket);
        } catch (ActivityNotFoundException e) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=" + context.getPackageName())));
            } catch (Exception ane) {
                toastla(ane.getMessage());
            }
        }
    }

    private void marketiAc() {
        try {
            Uri uri = Uri.parse("market://developer?id=" + getString(R.string.play_store_id));
            Intent goToMarket = new Intent(Intent.ACTION_VIEW, uri);
            goToMarket.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY |
                    Intent.FLAG_ACTIVITY_MULTIPLE_TASK);

            startActivity(goToMarket);
        } catch (ActivityNotFoundException e) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/developer?id=" + getString(R.string.play_store_id))));
            } catch (Exception ane) {
                toastla(ane.getMessage());
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.oyla) {
            uygulamayiOyla();
            return true;
        } else if (itemId == R.id.market) {
            marketiAc();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    void toastla(String s) {
        Toast.makeText(context, s, Toast.LENGTH_LONG).show();
    }
}
