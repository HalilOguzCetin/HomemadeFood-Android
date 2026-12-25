# Android API adresi

Android debug derlemesi emülatörde 10.0.2.2:5062 adresini kullanır. Backend aynı bilgisayarda localhost:5062 üzerinde çalışmalıdır. Debug manifesti HTTP'ye izin verir.

Fiziksel telefonda bilgisayarın telefondan erişilebilir IP adresi gerekir. Proje dışındaki veya Git tarafından yok sayılan local.properties dosyasına şu özellik eklenir.

homemadefood.debugApiBaseUrl=http://BILGISAYARIN_LAN_IP_ADRESI:5062/

Backend'in o IP üzerinde dinlemesi ve güvenlik duvarı izinleri ayrıca gerekir. Bu bilgisayarın doğru LAN adresi ve telefon bağlantısı bu çalışmada doğrulanmadı.

Release için doğrulanmış HTTPS adresi gerekir.

homemadefood.releaseApiBaseUrl=https://API_ALAN_ADI/

Release manifesti HTTP'yi engeller. Release adresi sağlanmadığında derleme örnek amaçlı https://example.invalid/ değerini kullanır. Bu APK gerçek sunucuya bağlanmaz. Gerçek dağıtımda yerel değeri vermeden APK yayınlanmamalı. Bu adresler API key veya parola değildir.
