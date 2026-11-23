# Rotate Screen 2 — Modernizasyon, Reklamsız Sürüm ve Test Planı

**Tarih:** 23.11.2026
**Kapsam:** Reklamların tamamen kaldırılması, `minSdk` 14 → 19, build altyapısının
modernleştirilmesi ve uygulamanın modern Android sürümlerinde işlevini koruması.
**Durum:** Kod tamam, derleme doğrulandı, **cihaz testleri henüz yapılmadı**.

---

## 1. Özet

| | Önce | Sonra |
|---|---|---|
| Android Gradle Plugin | 3.0.1 | **9.5.2** |
| Gradle | 4.1 | **9.9.2** |
| compileSdk | 26 | **36** |
| targetSdk | 26 | **36** (Play zorunluluğu) |
| minSdk | 14 | **19** (Android 4.4) |
| Java kaynak seviyesi | 7 | **17** |
| Depo | `jcenter()` (kapalı) | `google()` + `mavenCentral()` |
| UI kütüphanesi | `com.android.support:appcompat-v7:27.0.2` | `androidx.appcompat:appcompat:1.6.1` |
| Ek kütüphane | `play-services-ads:11.8.0` | **yok** (reklamlar kaldırıldı) |
| Firebase | `google-services` plugin + json | **yok** |
| Ölü kod | `com.dogusumit.rotatescreen` paketi | **silindi** |

**Neden minSdk 19'da duruldu?** AndroidX'in minSdk 19'u destekleyen son sürümleri
kullanıldı: `appcompat 1.6.1`, `core 1.13.1`. Daha yenileri (appcompat 1.7.1+,
core 1.19.1+) minSdk 21/23 ister.

---

## 2. Yapılan Değişiklikler

### 2.1 Build altyapısı

| Dosya | Değişiklik |
|---|---|
| `build.gradle` | AGP 9.5.2, `jcenter()` → `google()`+`mavenCentral()`, `google-services` plugin'i kaldırıldı, `clean` görevi yeni API'ye taşındı |
| `app/build.gradle` | `compileSdk 36`, `minSdk 19`, `targetSdk 36`, `namespace` eklendi, Java 17, `proguard-android-optimize.txt`, ads bağımlılığı kaldırıldı, AndroidX bağımlılıkları |
| `gradle.properties` | `android.useAndroidX=true`, heap 2 GB, UTF-8 |
| `gradle/wrapper/*`, `gradlew`, `gradlew.bat` | Gradle 9.9.2 ile yeniden üretildi |
| `.gitignore` | **Yeni** — `local.properties`, `build/`, `.gradle/`, `.idea/`, `*.iml` |

AGP 8/9 zorunlulukları:

- Manifest'teki `package=` yerine `namespace` kullanıldı.
- `R.id` alanları artık `final` değil → `MainActivity.onOptionsItemSelected`
  içindeki `switch` `if/else`'e çevrildi.
- `getDefaultProguardFile('proguard-android.txt')` → `proguard-android-optimize.txt`.
- `compile` konfigürasyonu → `implementation`.

### 2.2 Reklamların kaldırılması

| Dosya | Değişiklik |
|---|---|
| `app/build.gradle` | `com.google.android.gms:play-services-ads:11.8.0` bağımlılığı silindi |
| `app/src/main/res/layout/activity_main.xml` | `AdView` bileşeni ve `xmlns:ads` namespace'i silindi |
| `MainActivity.java` | `AdRequest` / `AdView` importları ve `loadAd(...)` kodu silindi |
| `values/strings.xml`, `values-tr/strings.xml` | `banner_ad_unit_id` silindi |
| `app-ads.txt` | Silindi (AdMob doğrulama dosyası) |
| `app/google-services.json` | Silindi — **başka bir uygulamaya** ait (`com.dogusumit.ikitariharasigunsayisi`); kodda Firebase kullanımı yoktu, plugin eşleşen client bulamadığı için build'i kırıyordu |

### 2.3 Temizlik

- `app/src/main/java/com/dogusumit/rotatescreen/` (6 sınıf) silindi. Manifest'te
  kayıtlı olmayan, hiçbir yerden referans verilmeyen eski kopyaydı; build'i bozuyordu.
- `app/src/main/res/values-v14/dimens.xml` silindi (minSdk 19'da gereksiz).
- `values*/strings.xml` içindeki kullanılmayan `jellybean` metni silindi.

### 2.4 AndroidX göçü

`android.support.v7.app.AppCompatActivity` → `androidx.appcompat.app.AppCompatActivity`
(`MainActivity`, `EskiVersActivity`), `android.support.v4.app.NotificationCompat` →
`androidx.core.app.NotificationCompat`.

### 2.5 Modern Android uyumluluk düzeltmeleri

Bunlar yapılmasaydı uygulama targetSdk 36'da **kurulmuyor veya çöküyordu**.

| Sorun | Çözüm | Dosya |
|---|---|---|
| Android 12+ `android:exported` zorunlu | Tüm activity/service/receiver'lara `android:exported` | `AndroidManifest.xml` |
| Android 12+ PendingIntent'te mutability zorunlu (aksi halde çökme) | `FLAG_IMMUTABLE` (API 23+) | `MyNotification.java` (tek merkez) |
| Android 8+ `TYPE_SYSTEM_OVERLAY` çalışmıyor | API 26+ için `TYPE_APPLICATION_OVERLAY`, altı için eski tip | `MyService.java` |
| Android 8+ arka plan servisi öldürülüyor; boot/widget/bildirimden `startService` yasak | Servis **foreground service** yapıldı; `startForegroundService` kullanılıyor | `MyService.java`, `MainActivity.java`, `EskiVersActivity.java`, `ReceiverCall.java`, `MyNotification.java` |
| Android 14+ foreground serviste `type` zorunlu | `foregroundServiceType="specialUse"` + `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` + `FOREGROUND_SERVICE(_SPECIAL_USE)` izinleri | `AndroidManifest.xml`, `MyService.java` |
| Android 8+ bildirim kanalı zorunlu (yoksa bildirim görünmez) | İki kanal: `rotatescreen_controls` (IMPORTANCE_LOW, butonlu) ve `rotatescreen_service` (IMPORTANCE_MIN, sessiz) | `MyNotification.java` |
| Android 13+ bildirim izni | `POST_NOTIFICATIONS` manifest izni + runtime istek; reddedilirse kutucuk geri kapanır ve uyarı gösterilir | `MainActivity.java` |
| Android 15+ edge-to-edge: içerik sistem çubuklarının altında kalıyor | API 35+ için `WindowInsets` ile kök görünüme padding | `MainActivity.java`, `activity_main.xml` (`@+id/root`) |
| Android 12+ notification trampoline kısıtı | Bildirime tıklama doğrudan `MainActivity`'ye gidiyor | `MyNotification.java` |
| İzinler kaldırılmışsa servis sürekli hata üretiyordu | Servis, `WRITE_SETTINGS`/overlay izni yoksa kendini kapatıyor; boot alıcısı da başlatmıyor | `MyService.java`, `ReceiverCall.java` |
| Overlay view sızıntısı | `onDestroy`'da overlay penceresi kaldırılıyor | `MyService.java` |

### 2.6 Kullanıcıya yansıyan davranış değişiklikleri

1. **Kalıcı bildirim artık her zaman var.**
   Android 8+ arka planda çalışan servis yaşayamadığı için foreground servis zorunlu
   ve foreground servisin bildirimi zorunlu.
   - "Bildirim Alanında Göster" **kapalıyken**: `IMPORTANCE_MIN` kanal → ses yok,
     durum çubuğunda ikon yok, sadece bildirim panelinde satır olarak görünür.
   - **Açıkken**: eski butonlu özel bildirim (yön seçimi + kilit) aynen görünür,
     üstüne tıklayınca uygulama açılır.
2. **Bildirim izni sorulur** (Android 13+). Reddedilirse bildirim paneli kontrolleri
   çalışmaz; kutucuk otomatik kapanır ve bilgi mesajı gösterilir.
3. **İzinler yoksa servis çalışmaz.** Overlay veya "sistem ayarlarını değiştirme"
   izni kaldırıldığında servis kendini durdurur.
4. **Yeniden başlatma sonrası otomatik başlatma** artık foreground servis olarak
   yapılır; Android 15+ kısıtlamalarına uygundur (`specialUse` tipi kısıtlı tiplerden
   değildir).
5. **`EskiVersActivity` artık hiçbir akıştan açılmıyor** (eski bildirim yolu
   kaldırıldı). Sınıf ve layout silinmedi, istenirse ileride temizlenebilir.
6. **Ekran düzeni:** `activity_main.xml` içindeki `ScrollView` yüksekliği
   `wrap_content` → `match_parent` yapıldı (`fillViewport` ile tutarlı hale getirildi).

---

## 3. Dosya Bazlı Değişiklik Özeti

| Dosya | Durum |
|---|---|
| `.gitignore` | yeni |
| `DEGISIKLIKLER.md` | yeni (bu dosya) |
| `build.gradle` | değişti |
| `app/build.gradle` | değişti |
| `gradle.properties` | değişti |
| `gradle/wrapper/gradle-wrapper.jar`, `gradle-wrapper.properties`, `gradlew`, `gradlew.bat` | değişti (Gradle 9.9.2) |
| `app/src/main/AndroidManifest.xml` | değişti |
| `app/src/main/java/com/dogusumit/rotatescreen2/MainActivity.java` | değişti |
| `app/src/main/java/com/dogusumit/rotatescreen2/MyService.java` | değişti |
| `app/src/main/java/com/dogusumit/rotatescreen2/MyNotification.java` | değişti (yeniden yazıldı) |
| `app/src/main/java/com/dogusumit/rotatescreen2/AppWidget.java` | değişti |
| `app/src/main/java/com/dogusumit/rotatescreen2/ReceiverCall.java` | değişti |
| `app/src/main/java/com/dogusumit/rotatescreen2/EskiVersActivity.java` | değişti (AndroidX + FGS) |
| `app/src/main/res/layout/activity_main.xml` | değişti |
| `app/src/main/res/values/strings.xml`, `values-tr/strings.xml` | değişti |
| `app/src/main/java/com/dogusumit/rotatescreen/*` | silindi (6 dosya) |
| `app/src/main/res/values-v14/dimens.xml` | silindi |
| `app-ads.txt`, `app/google-services.json` | silindi |

---

## 4. Yapılan Doğrulamalar (kod tarafı)

```
gradlew.bat :app:assembleDebug   → BUILD SUCCESSFUL
gradle      :app:lintDebug       → 0 error, 11 warning
aapt2 dump badging app-debug.apk → minSdkVersion:'19'
                                   targetSdkVersion:'36'
                                   compileSdkVersion='36'
```

Kalan lint uyarıları bilinçli/önemsiz:

| Uyarı | Neden bırakıldı |
|---|---|
| `OldTargetApi` (targetSdk 37 mevcut) | Play 36 istiyor; 37'ye geçiş ayrı bir karar |
| `GradleDependency` (appcompat 1.8.0, core 1.19.1) | minSdk 23 isterler |
| `DataExtractionRules` | `fullBackupContent` deprecated; yedekleme davranışını değiştirmemek için dokunulmadı |
| `Overdraw` (3 layout) | kozmetik |

> **Not:** Derleme JDK 17+ (Android Studio JBR) ile yapıldı. Komut satırında
> `JAVA_HOME` ve `ANDROID_HOME` (veya `local.properties` içinde `sdk.dir`) gerekir.

---

## 5. Yapılması Gereken Testler

### 5.1 Ön koşullar

- [ ] Android Studio'da projeyi aç, Gradle sync hatasız tamamlanıyor mu?
- [ ] `local.properties` oluştu mu / SDK yolu doğru mu?
- [ ] `./gradlew clean assembleDebug` sıfırdan çalışıyor mu? (cache temiz)
- [ ] `./gradlew assembleRelease` çalışıyor mu? (imza yapılandırması ayrıca gerekli)
- [ ] `./gradlew lint` sonucu 0 error mu?

### 5.2 Cihaz / API matrisi

En azından aşağıdaki seviyelerde duman testi yapılmalı. Kalın olanlar kritik.

| API | Android | Neden |
|---|---|---|
| **19** | 4.4 | minSdk sınırı — `startForeground`, overlay tipi, Java 17 bytecode |
| 21 / 22 | 5.x | Eski WebView/ART davranışı |
| **23** | 6.0 | Runtime izinler ilk kez burada devreye giriyor (`canWrite`, overlay) |
| **26** | 8.0 | Kanallar, background service limitleri, `TYPE_APPLICATION_OVERLAY` |
| 29 | 10 | Background activity start kısıtı |
| **31** | 12 | `FLAG_IMMUTABLE`, `exported`, notification trampoline |
| **33** | 13 | `POST_NOTIFICATIONS` runtime izni |
| **34** | 14 | Foreground service `type` zorunluluğu |
| **35** | 15 | Edge-to-edge zorunlu, BOOT_COMPLETED FGS kısıtları |
| **36** | 16 | Hedef sürüm; büyük ekranda yön kilidi yok sayılması |

Ek: varsa **tablet / katlanabilir** cihaz (sw ≥ 600dp) ve üretici özelleştirmeleri
(Samsung, Xiaomi, Huawei — arka plan servisi öldürme eğilimleri farklı).

### 5.3 Fonksiyonel test senaryoları

**A. İlk kurulum ve izinler**
- [ ] Temiz kurulumda uygulama açılıyor, çökme yok.
- [ ] Yön seçildiğinde overlay izni ekranı açılıyor; verildikten sonra geri dönünce akış devam ediyor.
- [ ] "Sistem ayarlarını değiştirme" (WRITE_SETTINGS) izni isteniyor ve akış devam ediyor.
- [ ] İzin verilmeden geri dönüldüğünde uygulama çökmüyor, makul davranıyor.
- [ ] Android 13+: bildirim kutucuğu işaretlenince izin diyaloğu çıkıyor.
- [ ] Bildirim izni **reddedilirse**: kutucuk kapanıyor, uyarı metni görünüyor.

**B. Yön seçimi (5 mod)**
- [ ] Otomatik → hızlandırıcı sensörü açılıyor, kilit devre dışı.
- [ ] Dikey → sensör kapanıyor, ekran dikey kalıyor.
- [ ] Ters Dikey → 180° dönüyor.
- [ ] Yatay → 90°, Ters Yatay → 270°.
- [ ] Seçim uygulamayı kapatıp açınca korunuyor (SharedPreferences).
- [ ] Başka uygulamalarda (YouTube tam ekran, kamera, tarayıcı) yön değişmiyor.

**C. Kilit**
- [ ] "Yönü Kilitle" işaretlenince diğer uygulamalar yönü değiştiremiyor.
- [ ] Kilidi kaldırınca normal davranışa dönüyor.
- [ ] Otomatik mod seçilince kilit kutucuğu devre dışı kalıyor ve temizleniyor.

**D. Bildirim paneli**
- [ ] Kutucuk açıkken butonlu özel bildirim görünüyor; 6 buton da doğru ikonları gösteriyor.
- [ ] Butonlara basınca yön değişiyor ve ikonlar güncelleniyor.
- [ ] Kilit butonu (5) aç/kapa çalışıyor.
- [ ] Kutucuk kapalıyken durum çubuğunda ikon **görünmüyor** (IMPORTANCE_MIN).
- [ ] Bildirime tıklanınca uygulama açılıyor (çökme yok).
- [ ] Bildirim "ongoing" — kaydırıp kapatılamıyor.

**E. Widget**
- [ ] Widget ana ekrana eklenebiliyor, eklenince `Widget` tercihi true oluyor.
- [ ] Widget butonları yön değiştiriyor ve ikonlar güncelleniyor.
- [ ] Widget kaldırılınca `Widget` tercihi false oluyor.
- [ ] Yön değişince widget otomatik güncelleniyor.

**F. Servis yaşam döngüsü**
- [ ] Uygulama arka plana atıldıktan 10+ dakika sonra yön kilidi hâlâ çalışıyor.
- [ ] Uygulama "son kullanılanlardan" kaydırılıp kapatıldıktan sonra kilit çalışmaya devam ediyor (START_STICKY).
- [ ] Cihaz yeniden başlatıldığında servis otomatik başlıyor ve kilit uygulanıyor.
- [ ] İzinler uygulama ayarlarından kaldırılırsa servis duruyor, çökme yok.
- [ ] Pil optimizasyonu / "arka planda çalışmayı kısıtla" açıkken davranış not edilmeli.
- [ ] Doze / uzun süre ekran kapalı senaryosu.

**G. Arayüz / uyumluluk**
- [ ] Android 15/16'da içerik durum çubuğu/navigasyon çubuğunun altında kalmıyor.
- [ ] Çentikli (notch) cihazda içerik kesilmiyor.
- [ ] Karanlık mod / sistem teması ile okunabilirlik bozulmuyor.
- [ ] Türkçe ve İngilizce dilde yeni metinler görünüyor (`channel_controls`, `channel_service`, `bildirim_izni_gerekli`).
- [ ] Menü → "Uygulamayı Oyla" ve "Diğer Uygulamalarım" çalışıyor.
- [ ] Ekran döndürme sırasında (kilit yokken) activity yeniden oluşuyor, spinner seçimi bozulmuyor.

**H. Reklam kaldırma doğrulaması**
- [ ] APK içinde `com.google.android.gms` sınıfı yok (`aapt2 dump badging`/APK Analyzer).
- [ ] Ana ekranda reklam alanı/boşluk yok, layout düzgün.
- [ ] İnternet izni yok — uygulama tamamen çevrimdışı çalışıyor.

### 5.4 Yayın (Play Store) öncesi

- [ ] `versionCode` artırıldı mı? (şu an `1` — Play'de yayınlanmışsa mutlaka artırılmalı)
- [ ] `versionName` güncellendi mi? (`1.0`)
- [ ] Release keystore + `signingConfigs` yapılandırıldı mı?
- [ ] `assembleRelease` + `bundleRelease` (AAB) üretildi mi?
- [ ] Play Console: targetSdk 36 şartı karşılanıyor mu? (evet)
- [ ] **Gizlilik politikası güncellenmeli** — artık reklam/AdMob yok, kişisel veri toplanmıyor.
      `gizlilik_politikasi` dosyası reklam SDK'sından bahsediyorsa temizlenmeli.
- [ ] Play Console'daki "Reklam içerir" beyanı **Hayır** olarak güncellenmeli.
- [ ] Mağaza görselleri/ekran görüntüleri reklam alanı olmadan yenilenmeli.
- [ ] `app-ads.txt` kaldırıldığı için AdMob doğrulaması artık gerekmiyor.
- [ ] Android 13+ bildirim izni açıklaması (varsa) güncel.

### 5.5 Bilinen riskler / açık konular

1. **Yön kilidinin tabletlerde çalışmaması:** Android 16, sw ≥ 600dp ekranlarda
   uygulamaların yön kısıtlamalarını yok sayıyor. Bu uygulama yönü overlay penceresi
   üzerinden zorluyor; üretici/OS sürümüne göre çalışmayabilir. Cihazda doğrulanmalı.
2. **Foreground servis zorunluluğu:** Android 8+ için kaçınılmaz. Bazı üreticiler
   (Xiaomi/Huawei/Samsung) agresif pil yönetimiyle servisi yine de öldürebilir;
   kullanıcıya "pil optimizasyonundan muaf tut" yönlendirmesi eklenmesi düşünülebilir.
3. **`EskiVersActivity`** artık erişilemiyor; ileride silinebilir.
4. **`values-v14`** kaldırıldı; başka bir `-vNN` klasörü gerekirse yeniden eklenmeli.
5. **Java 17 bytecode:** minSdk 19'da D8 desugaring sorunsuz derlendi, ancak API 19
   cihazda mutlaka denenmeli.

---

## 6. Faydalı Komutlar

```powershell
# Ortam (Windows / PowerShell)
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"

# Derleme
.\gradlew.bat clean :app:assembleDebug
.\gradlew.bat :app:assembleRelease
.\gradlew.bat :app:bundleRelease

# Lint
.\gradlew.bat :app:lintDebug
# Rapor: app\build\reports\lint-results-debug.txt

# APK bilgisi
& "$env:ANDROID_HOME\build-tools\36.0.0\aapt2.exe" dump badging `
    app\build\outputs\apk\debug\app-debug.apk

# Cihaza kur
& "$env:ANDROID_HOME\platform-tools\adb.exe" install -r `
    app\build\outputs\apk\debug\app-debug.apk

# Log takibi
& "$env:ANDROID_HOME\platform-tools\adb.exe" logcat -s MyService:* AndroidRuntime:E
```

---

## 7. Geri Alma

Tüm değişiklikler tek commit'tedir. Sorun çıkarsa:

```powershell
git revert <commit-hash>     # değişiklikleri geri alan yeni commit
# veya
git reset --hard <onceki-commit>   # yerel geçmişi geri sar (push edilmediyse)
```

Silinen dosyalar git geçmişinde duruyor (`app-ads.txt`, `app/google-services.json`,
`com/dogusumit/rotatescreen/*`) — gerektiğinde `git checkout <hash> -- <yol>` ile
geri getirilebilir.
