# Android yayın ayarları

Debug varsayılan olarak emülatör için http://10.0.2.2:5062/ adresini kullanır. Fiziksel telefon için `-Phomemadefood.debugApiBaseUrl=http://localhost:5062/` ile derleyin ve ADB reverse kullanın.

Release için `homemadefood.releaseApiBaseUrl` veya `RELEASE_API_BASE_URL` Gradle özelliği ya da `RELEASE_API_BASE_URL` ortam değişkeni gerekir. Örnek komut (örnek alan adını gerçek dağıtım adresiyle değiştir):

```
./gradlew bundleRelease -PRELEASE_API_BASE_URL=https://api.example.com/
```

Release öncesi kontrol eksik, HTTP, yerel veya sayısal IP adreslerini reddeder. DNS adı zorunludur; bu kontrol DNS/TLS erişilebilirliğini veya sunucunun hazır olduğunu doğrulamaz. Gerçek URL henüz seçilmedi. Sunucu adresi gizli anahtar değildir; API anahtarları ve şifreler bu ayara konmaz.

İmzalama hesabı, release APK/AAB cihaz testi, sunucu TLS/dağıtım ve mağaza işlemleri ayrıca tamamlanmalıdır. API adresini ayarlamak uygulamayı otomatik canlıya almaz.

## Pilot ödeme kapsamı

Hedef kapıda nakit ve online ödemedir. Online sağlayıcı hesabı seçimi kullanıcı tarafından ertelendi; bu bağlantı kurulana kadar yeni siparişlerde yalnız kapıda nakit kullanılabilir. Kapıda kart seçimi kaldırıldı, geçmiş kart siparişlerinin etiketleri korunur. Online ödemenin etkinleştirilmesi yalnız bir buton veya yeni bir ödeme kodu eklemekle tamamlanmaz; gerçek tahsilat, bildirim doğrulama ve iade/mutabakat gerekir.
