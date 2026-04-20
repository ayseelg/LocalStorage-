# LocalStorage

LocalStorage, Android platformu için geliştirilmiş; not ekleme, silme, güncelleme, listeleme ve **fotoğraf yükleme** işlemlerini yapabileceğiniz kapsamlı bir uygulamadır. Tüm kullanıcı bilgileri, notlar ve fotoğraflar **Supabase** bulut hizmetleri (Database & Storage) kullanılarak uzak sunucuda güvenle saklanmaktadır.

## Özellikler
- Not Ekleme, Güncelleme, Silme ve Okuma (CRUD)
- **Fotoğraf Yükleme ve Görüntüleme Desteği (Supabase Storage)**
- Verilerin Supabase uzak veritabanında gerçek zamanlı ve güvenle saklanması
- Oturum Yönetimi (Yerel çerezler için SharedPreferences)
- Asenkron dosya/ağ işlemleri (Kotlin Coroutines)
- Test edilebilir ve sürdürülebilir mimari (Unit Tests)

## Kullanılan Teknolojiler ve Mimari
- **Dil:** Kotlin
- **Mimari:** MVVM (Model-View-ViewModel)
- **Asenkron Programlama:** Kotlin Coroutines
- **Veri Saklama:** Supabase (Uzak Veritabanı) & SharedPreferences (Yerel Çerezler)
- **Arkaplan Görevleri:** WorkManager & Foreground Services
- **UI Gözlemleme:** LiveData (viewLifecycleOwner ile)
- **Test:** JUnit & Mockito

## Performans ve Mimari Altyapısı
Projede, stabiliteyi, kaynak yönetimini ve kullanıcı deneyimini en üst düzeye çıkarmak için çeşitli performans optimizasyonları ve modern Android mimari desenleri uygulanmıştır:

1. **Lifecycle Duyarlı Sistemler (Lifecycle-Aware Components):** Uygulama ve ekran (Fragment) seviyesinde (`viewLifecycleOwner`) yaşam döngüleri izlenmiş, arayüz yok edildiğinde veri dinlemeleri (LiveData observer) otomatik kesilerek işlemci (CPU) ve batarya tasarrufu sağlanmıştır.
2. **View-ViewModel İlişkisi (Separation of Concerns):** Arayüz bileşenlerini yöneten kodlar ile veriyi/iş mantığını işleyen sınıflar (Repository & ViewModel) birbirinden tamamen izole edilmiştir. Cihaz döndürüldüğünde dahi veriler korunur.
3. **Arkaplan Görevleri (Background Tasks):** Uygulamadaki asenkron ve zamanlanmış işlemler (örn. veritabanı temizliği, log yönetimi) `WorkManager` (CleanupWorker) kullanılarak ana iş parçacığını (Main Thread) yormadan gerçekleştirilmektedir.
4. **Foreground (Önplan) Servisler:** Kritik veri eşzamanlama vb. işlemler, kesintiye uğramaması adına `SyncForegroundService` kullanılarak güvenilir bir şekilde yürütülmektedir.
5. **Hafıza Sızıntıları (Memory Leak) Engelleme:** Fragment'lar arası geçişlerde kullanılmayan arayüzlerin (binding) RAM'de tutulmasını engellemek için, `onDestroyView()` metodu içerisinde referanslar manuel olarak `null` yapılarak cihazın Garbage Collector sistemine yardımcı olunmuş ve bellek taşması (OOM) sorunları çözülmüştür.

## Birim Testleri (Unit Tests)
Proje, veri katmanı (Repository), iş mantığı (ViewModel) ve hata yönetimi (ExceptionHandler) için birim testleri içerir. Testleri çalıştırmak için:
```bash
./gradlew test
```
veya Android Studio içerisinden "Run All Tests" seçeneğini kullanabilirsiniz.

## Kurulum
1. Projeyi bilgisayarınıza klonlayın.
2. Android Studio ile açın.
3. Gradle senkronizasyonunun tamamlanmasını bekleyin.
4. Cihazınızda veya bir emülatörde projeyi çalıştırın.
