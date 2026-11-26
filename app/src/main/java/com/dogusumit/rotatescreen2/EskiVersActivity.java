package com.dogusumit.rotatescreen2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class EskiVersActivity extends AppCompatActivity {

    ImageButton ib0,ib1,ib2,ib3,ib4,ib5;
    boolean kilit;
    private SharedPreferences sharedPreferences;
    private SharedPreferences.OnSharedPreferenceChangeListener preferenceChangeListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.eskiverslayout);

        sharedPreferences = getApplicationContext().getSharedPreferences("com.dogusumit.rotatescreen2", 0);

        ib0 = (ImageButton) findViewById(R.id.actv_but_0);
        ib0.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Intent intent=new Intent(getApplicationContext(),MyService.class);
                    intent.setAction("action0");
                    ContextCompat.startForegroundService(getApplicationContext(), intent);

                    renkGuncelle(0);
                } catch (Exception e){
                    Toast.makeText(getApplicationContext(),e.getMessage(),Toast.LENGTH_SHORT).show();
                }
            }
        });
        ib1 = (ImageButton) findViewById(R.id.actv_but_1);
        ib1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Intent intent=new Intent(getApplicationContext(),MyService.class);
                    intent.setAction("action1");
                    ContextCompat.startForegroundService(getApplicationContext(), intent);

                    renkGuncelle(1);
                } catch (Exception e){
                    Toast.makeText(getApplicationContext(),e.getMessage(),Toast.LENGTH_SHORT).show();
                }
            }
        });
        ib2 = (ImageButton) findViewById(R.id.actv_but_2);
        ib2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Intent intent=new Intent(getApplicationContext(),MyService.class);
                    intent.setAction("action2");
                    ContextCompat.startForegroundService(getApplicationContext(), intent);

                    renkGuncelle(2);
                } catch (Exception e){
                    Toast.makeText(getApplicationContext(),e.getMessage(),Toast.LENGTH_SHORT).show();
                }
            }
        });
        ib3 = (ImageButton) findViewById(R.id.actv_but_3);
        ib3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Intent intent=new Intent(getApplicationContext(),MyService.class);
                    intent.setAction("action3");
                    ContextCompat.startForegroundService(getApplicationContext(), intent);

                    renkGuncelle(3);
                } catch (Exception e){
                    Toast.makeText(getApplicationContext(),e.getMessage(),Toast.LENGTH_SHORT).show();
                }
            }
        });
        ib4 = (ImageButton) findViewById(R.id.actv_but_4);
        ib4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Intent intent=new Intent(getApplicationContext(),MyService.class);
                    intent.setAction("action4");
                    ContextCompat.startForegroundService(getApplicationContext(), intent);

                    renkGuncelle(4);
                } catch (Exception e){
                    Toast.makeText(getApplicationContext(),e.getMessage(),Toast.LENGTH_SHORT).show();
                }
            }
        });
        ib5 = (ImageButton) findViewById(R.id.actv_but_5);
        ib5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Intent intent=new Intent(getApplicationContext(),MyService.class);
                    intent.setAction("action5");
                    ContextCompat.startForegroundService(getApplicationContext(), intent);

                    kilit = !kilit;
                    renkGuncelle(5);
                } catch (Exception e){
                    Toast.makeText(getApplicationContext(),e.getMessage(),Toast.LENGTH_SHORT).show();
                }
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
        int yon = sharedPreferences.getInt("Orientation", 0);
        kilit = sharedPreferences.getBoolean("Lock", false);

        ib0.setImageResource(R.mipmap.otomatik);
        ib1.setImageResource(R.mipmap.telefon);
        ib2.setImageResource(R.drawable.ic_telefon_180);
        ib3.setImageResource(R.drawable.ic_telefon_90);
        ib4.setImageResource(R.drawable.ic_telefon_270);

        if (kilit) {
            ib5.setImageResource(R.mipmap.kilit_mavi);
        } else {
            ib5.setImageResource(R.mipmap.kilitle);
        }

        switch (yon) {
            case 0:
                ib0.setImageResource(R.mipmap.otomatik_mavi);
                break;
            case 1:
                ib1.setImageResource(R.mipmap.telefon_mavi);
                break;
            case 2:
                ib2.setImageResource(R.drawable.ic_telefon_mavi_180);
                break;
            case 3:
                ib3.setImageResource(R.drawable.ic_telefon_mavi_90);
                break;
            case 4:
                ib4.setImageResource(R.drawable.ic_telefon_mavi_270);
                break;
        }
    }

    void renkGuncelle(int tus) {
        switch (tus) {
            case 0:
                ib0.setImageResource(R.mipmap.otomatik_mavi);
                ib1.setImageResource(R.mipmap.telefon);
                ib2.setImageResource(R.drawable.ic_telefon_180);
                ib3.setImageResource(R.drawable.ic_telefon_90);
                ib4.setImageResource(R.drawable.ic_telefon_270);
                kilit = false;
                ib5.setImageResource(R.mipmap.kilitle);
                break;
            case 1:
                ib0.setImageResource(R.mipmap.otomatik);
                ib1.setImageResource(R.mipmap.telefon_mavi);
                ib2.setImageResource(R.drawable.ic_telefon_180);
                ib3.setImageResource(R.drawable.ic_telefon_90);
                ib4.setImageResource(R.drawable.ic_telefon_270);
                break;
            case 2:
                ib0.setImageResource(R.mipmap.otomatik);
                ib1.setImageResource(R.mipmap.telefon);
                ib2.setImageResource(R.drawable.ic_telefon_mavi_180);
                ib3.setImageResource(R.drawable.ic_telefon_90);
                ib4.setImageResource(R.drawable.ic_telefon_270);
                break;
            case 3:
                ib0.setImageResource(R.mipmap.otomatik);
                ib1.setImageResource(R.mipmap.telefon);
                ib2.setImageResource(R.drawable.ic_telefon_180);
                ib3.setImageResource(R.drawable.ic_telefon_mavi_90);
                ib4.setImageResource(R.drawable.ic_telefon_270);
                break;
            case 4:
                ib0.setImageResource(R.mipmap.otomatik);
                ib1.setImageResource(R.mipmap.telefon);
                ib2.setImageResource(R.drawable.ic_telefon_180);
                ib3.setImageResource(R.drawable.ic_telefon_90);
                ib4.setImageResource(R.drawable.ic_telefon_mavi_270);
                break;
            case 5:
                if (kilit)
                    ib5.setImageResource(R.mipmap.kilit_mavi);
                else
                    ib5.setImageResource(R.mipmap.kilitle);
        }
    }
}
