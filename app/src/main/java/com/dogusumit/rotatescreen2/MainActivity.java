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
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.Spinner;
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
    private CheckBox bildirimKutusu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        kenarBosluklariniAyarla();

        final SharedPreferences settings = context.getSharedPreferences("com.dogusumit.rotatescreen2", 0);
        final SharedPreferences.Editor editor = settings.edit();
        int yon = settings.getInt("Orientation",0);
        boolean kilit = settings.getBoolean("Lock", false);
        boolean bildirim = settings.getBoolean("Notification", false);


        Spinner spinner = (Spinner) findViewById(R.id.spinner1);
        spinner.setSelection(yon);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                editor.putInt("Orientation", position);
                editor.apply();
                if ( izinleriKontrolEt() )
                    servisBaslat();
                kilitIptal(position);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        CheckBox checkBox1 = (CheckBox) findViewById(R.id.checkbox1);
        checkBox1.setChecked(kilit);
        checkBox1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                editor.putBoolean("Lock", isChecked);
                editor.apply();
                if ( izinleriKontrolEt() )
                    servisBaslat();
            }
        });

        bildirimKutusu = (CheckBox) findViewById(R.id.checkbox2);
        bildirimKutusu.setChecked(bildirim);
        bildirimKutusu.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                editor.putBoolean("Notification", isChecked);
                editor.apply();
                if (isChecked)
                    bildirimIzniIste();
                if ( izinleriKontrolEt() )
                    servisBaslat();
            }
        });
    }

    /**
     * Android 15 (API 35) ve sonrasında uygulama kenardan kenara çizilir.
     * İçeriğin sistem çubuklarının altında kalmaması için boşluk eklenir.
     */
    private void kenarBosluklariniAyarla() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM)
            return;

        final View root = findViewById(R.id.root);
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
            boolean izinVerildi = grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            if (!izinVerildi && bildirimKutusu != null && bildirimKutusu.isChecked()) {
                bildirimKutusu.setChecked(false);
                toastla(getString(R.string.bildirim_izni_gerekli));
            }
        }
    }

    boolean izinleriKontrolEt() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (!Settings.canDrawOverlays(context)) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                    return false;
                }
                if (!Settings.System.canWrite(context)) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,
                            Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                    return false;
                }
                return true;
            }
            else
                return true;
        } catch (Exception e) {
            toastla(e.getLocalizedMessage());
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
            findViewById(R.id.checkbox1).setEnabled(false);
            ((CheckBox) findViewById(R.id.checkbox1)).setChecked(false);
        } else
            findViewById(R.id.checkbox1).setEnabled(true);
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
                toastla(e.getMessage());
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
                toastla(e.getMessage());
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
