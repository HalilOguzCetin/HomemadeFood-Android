# Android API adresi

Android debug derlemesi emülatörde 10.0.2.2:5062 adresini kullanır. Backend aynı bilgisayarda localhost:5062 üzerinde çalışmalıdır. Debug manifesti HTTP'ye izin verir.

USB ile bağlı fiziksel telefonda ADB reverse kullanılır. Debug API adresi Gradle özelliğidir; `local.properties` içindeki aynı adlı satır Gradle tarafından okunmaz.

```powershell
adb -s <CIHAZ_KIMLIGI> reverse tcp:5062 tcp:<BACKEND_PORTU>
.\gradlew.bat :app:assembleDebug '-Phomemadefood.debugApiBaseUrl=http://localhost:5062/'
```

Yemek görselleri API'den `/uploads/foods/...` gibi göreli yollarla gelir. Android bu yolları aynı `API_BASE_URL` ile çözer. Backend'in başlatıldığı web kökünde yüklenmiş dosyalar bulunmalı veya backend `--webroot <MEVCUT_WWWROOT_DIZINI>` parametresiyle başlatılmalıdır. USB bağlantısı ve ADB reverse açık kalmalıdır.

Medya dosyaları Git clone ile gelmez. Backend deposundaki `docs/MEDIA-SETUP.md`, Git dışındaki medya dizinine güvenli içe aktarmayı ve yapılandırılabilir başlatmayı açıklar.

Backend deposunun kökünde medya yedeğini içe aktarıp `scripts/Start-Development.ps1 -Port 5062` komutuyla başlatın. Farklı bir port kullanılırsa ADB reverse komutundaki `<BACKEND_PORTU>` aynı olmalıdır.

LAN bağlantısı kullanılacaksa `homemadefood.debugApiBaseUrl` derleme sırasında bilgisayarın telefondan erişilebilir adresine ayarlanır; backend'in bu adreste dinlemesi ve güvenlik duvarı izinleri gerekir.

Release için doğrulanmış HTTPS adresi gerekir.

homemadefood.releaseApiBaseUrl=https://API_ALAN_ADI/

Release manifesti HTTP'yi engeller. Yayın adresi verilmediğinde release derlemesi durdurulur. Yerel ve sayısal IP adresleri kabul edilmez. `homemadefood.releaseApiBaseUrl` veya `RELEASE_API_BASE_URL` Gradle özelliği; alternatif olarak `RELEASE_API_BASE_URL` ortam değişkeni kullanılabilir. Bu adres API anahtarı veya parola değildir.
