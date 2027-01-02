# Destek robotu

Müşteri: Hesabım → Destek Merkezi. Üretici: Üretici Paneli → Destek Merkezi. Hazır sorular ve yazılı mesaj girişi vardır. Harici LLM/API yoktur; kullanıcı Gemini bağlantısını iptal etti.

Yemeğim nerede / siparişlerim ne durumda sorusunda mevcut yetkili müşteri veya üretici sipariş GET ucu okunur. En son beş sipariş numarası ve kayıtlı durum gösterilir; dış teslimat kaydı varsa kendi durum ucu da okunur ve demo teslimat DEMO olarak işaretlenir; hata durumunda tahmin yapılmaz. Her tıklamada yeniden okunur, sürekli canlı GPS değildir. Hazır durumundaki sipariş kurye yolda diye gösterilmez.

Diğer cevaplar uygulama içi kurallı yönlendirmedir. Üretici hakediş/banka aktarımı henüz bağlı değildir. Destek numarası kullanıcı tarafından henüz verilmedi; numara uydurulmaz. Gerçek destek talebi kaydı, ödeme, iade veya sipariş değişikliği yapılmaz.

Mesajlar yalnız ekran belleğinde, son 12 balonla tutulur; en fazla 500 karakter yazılır. Şifre/kart/doğrulama kodu istenmez. C3.3 planlı tarih/saat gösterimi ve C4 kapasite geçişi arkadaşın çalışma alanıdır; bu robot mevcut sipariş durumlarını okumakla sınırlıdır.

Başarılı sipariş yanıtlarında Türkiye saatine göre kontrol tarihi ve saati gösterilir. Eski yanıtlar konuşma geçmişidir; sürekli güncel bilgi gibi etiketlenmez. Son durum yanıtında veya başarısız sorguda "Sipariş durumunu yenile" bulunur; yeni istek tamamlanana kadar tekrar gönderim kapatılır. Bağlantı hatasında durum tahmin edilmez; yeniden deneme aynı yetkili sipariş uçlarını okur.

Bağlantı kesik açılışta kayıtlı oturum silinmez ve doğrulanmadan müşteri/üretici/yönetici ekranına geçilmez. Giriş ekranındaki "Oturumu yeniden dene" aynı kayıtlı token ile profil kontrolünü tekrarlar; sunucu başarılı yanıt verdikten sonra sunucunun güncel rol/yetki bilgileri uygulanır. 401 geldiğinde eski oturum temizlenir; bu durumda yeniden deneme yerine normal giriş gerekir.


## Destek talebi çalışmasının durumu

Backend'de kalıcı talep/mesaj ve yönetici yanıt/durum API'leri eklendi. Android modelleri, Retrofit servisi ve SupportTicketsViewModel başlangıcı hazır. Talep ekranları ve müşteri/üretici/yönetici navigasyon bağlantıları **henüz tamamlanmadı ve kullanıcıya açılmadı**. Mevcut Destek Merkezi hâlâ durum sorgulama ve kurallı rehber işlevini sunar. Tamamlanan robot, yenileme ve oturum toparlanması Pixel 7'de test edildi; yeni talep ekranı için böyle bir doğrulama henüz yok.

GitHub'daki C9 değişikliğiyle uyum: Android'de yönetici ekranı veya yeni yöneticiye özel destek API istemcisi eklenmez. Müşteri/üretici talep ekranları henüz eksik; yönetici yanıt/durum arayüzü Web Yönetim Paneli kapsamında tamamlanmalıdır.
