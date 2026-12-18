# Ortak arayüz ve renk paleti

Referans: mercan `#E65747`, sıcak sarı `#F5C46B`, açık sarı `#FAEB95`, mint `#90DCCA`.

## Renk kullanımı

- Mercan: kampanya/vurgu; koyulaştırılmış mercan ana aksiyonlarda beyaz yazının okunması için kullanılır.
- Mint: bilgi, seçili durum, rozet ve destek yüzeyleri; koyu mint başlık/ikincil aksiyonlar.
- Sıcak ve açık sarı: destek yüzeyleri, kampanyalar ve dekoratif vurgular.
- Kırık beyaz arka plan, beyaz kartlar, koyu gövde metni; hata rengi ayrı semantik token.

Tek kaynak `ui/theme/BrandColors.kt`. Eski AuthVisualColors/CustomerHomeColors ve Homemade* adları uyumluluk için aynı palete işaret eder. Ekranlara özel hex renkler ortak temaya taşındı. Android başlangıç penceresi, vektörler ve launcher arka planı da eşlendi. Uygulama varsayılan olarak ortak açık tema kullanır; cihaz duvar kâğıdı veya gece modu ekranlar arasında farklı tema oluşturmaz.

## Ortak bileşenler

- `BrandComponents.kt`: ana/çerçeveli butonlar, normal/tıklanabilir kartlar.
- Butonlar: 16 dp köşe, varsayılan en az 52 dp yükseklik.
- Kartlar: 24 dp köşe, ortak yüzey, ince kenarlık ve hafif gölge.
- `BrandFields.kt`: String ve TextFieldValue destekleyen ortak form alanları; 16 dp köşe ve 56 dp temel yükseklik.
- Tema Shapes: 8/12/16/24 dp ölçeği. Mevcut ekranların içerik yapısı ve özel yerleşim gereksinimleri korunur.

Giriş/kayıt/şifre ekranları, müşteri, adres, sepet/sipariş/yorum, üretici, yönetici ve dış teslimat bölümleri aynı bileşenleri kullanır. Butonlar 38, çerçeveli butonlar 29, kartlar 29, form alanları 24 kaynak dosyasında ortak bileşenlere bağlandı. Yemek/işletme fotoğrafları değiştirilmedi.

## Okunabilirlik

Beyaz/ana buton yaklaşık 5.84:1, beyaz/koyu mint yaklaşık 8.17:1 kontrast verir. Açık renkli yüzeylerde koyu metin kullanılır. Ana sayfa kampanyalarında koyu metnin altındaki koyu yeşil geçiş açık mintle değiştirildi. Üç kontrast testi, butonlar, dört vurgu yüzeyi ve gövde/ikincil/hata metinleri için en az 4.5:1 oranını doğrular. Bu kontrol tanımlı renk çiftlerini kapsar; fotoğraf ve her olası saydamlık birleşimi için otomatik garanti değildir.

## Kontrol

Android debug APK, test APK, birim testleri ve yayın manifesti kontrolü başarılı. Pixel 7'de altı ekran testi: dış teslimat akışı, yönetici navigasyonu, müşteri hesabı, üretici kendi teslimatı, müşteri yorum/taslak ve giriş ekranı. Giriş, ana sayfa, yönetici, üretici ve sipariş/yorum görüntüleri ayrıca gözle incelendi. İş kuralları/backend bu tasarım değişikliğinin kapsamına alınmadı.

## Son işlev kontrolleri

Pixel 7'de 7 ekran testi geçti. Dış teslimat yönetiminde önceki/sonraki sayfa, sunucunun açıklayıcı hata yanıtı ve iptal edilen demo taşımayı yeniden isteme eklendi. Yeni taşıma sonrası ilk sayfa gösterilir; başarısız sayfa isteği mevcut sayfayı yanlış etiketlemez. Yetki kaybında özel yönetici listesi temizlenir. Bu özellikler ortak palet ve bileşenleri kullanır.

## Konum ve asistan güncellemesi

Ana sayfanın normal işletme listesi ve popüler listeler seçili teslimat adresinin şehrine göre gösterilir. Adres değişiminde popüler içerik temizlenip yeniden istenir; adres yoksa genel liste çağrılmaz.

Görünür Yapay Zeka Asistanı düğmesi yemek/miktar → adres → öneri akışını açar. Mevcut öneri servisi kullanılır; açık uçlu dil modeli bağlı değildir. Yönetici başvuru/kullanıcı işlemlerinde 401/403 alınırsa özel veriler temizlenir.

Güncel APK ve birim testleri derlendi; Pixel 7 üzerinde 11 ekran testi geçti. Bu sayı tüm ekranların her olasılığının veya tüm cihazların doğrulandığı anlamına gelmez.
