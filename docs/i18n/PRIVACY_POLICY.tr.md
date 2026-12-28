# Gizlilik Politikası — StullGlaze

**Yürürlük Tarihi:** 28 Aralık 2026  
**Geliştirici:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**İletişim:** support@northfieldsoftware.co.uk

## 1. Yerel Stüdyo Verileri
StullGlaze %100 çevrimdışı çalışır. Sır tarifleriniz, özel oksit malzemeleriniz, fırın pişirim günlükleriniz ve test karosu foto referanslarınız yerel cihaz depolama alanında (Room &amp; DataStore) kalır. Seçilen test karosu fotoğrafları, Android'in sıfır izinli Fotoğraf Seçicisi'ni kullanır.

## 2. İsteğe Bağlı Bulut Senkronizasyonu &amp; Google ile Giriş
Google ile oturum açmayı seçerseniz (isteğe bağlı, Stüdyo Ayarları içinde), Firebase Kimlik Doğrulama kimliğiniz özel `stull-glaze-qsq93` kiracısı ile sınırlıdır ve `stull-glaze` Cloud Firestore veritabanı içindeki özel `/users/{uid}` kayıtlarınızla kesin olarak senkronize edilir. İstediğiniz zaman oturumu kapatabilir veya verilerinizi dışa aktarabilirsiniz.

## 3. İsteğe Bağlı Yapay Zeka Kusur İncelemesi
Bir Studio Pro kullanıcısı Firebase AI Logic aracılığıyla bir Gemini 2.5 Flash test karosu analizi talep ettiğinde, yalnızca seçilen test karosu fotoğrafı ve sır UMF özeti bu analiz için gönderilir. Arka plan telemetri verileri, reklam SDK'ları veya üçüncü taraf izleyiciler dahil edilmez.

## 4. Satın Alımlar
Uygulama içi abonelikler ve ömür boyu kilit açma işlemleri, Google Play Billing (`com.northfield.stullglaze`) tarafından güvenli bir şekilde gerçekleştirilir. Northfield Software LTD ödeme kartı numaralarını depolamaz.
