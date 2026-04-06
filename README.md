# LocalStorage

LocalStorage, Android platformu için geliştirilmiş, not ekleme, silme, güncelleme ve listeleme işlemlerini yapabileceğiniz bir not defteri uygulamasıdır. Veriler cihazın yerel hafızasında saklanır.

## Özellikler
- Not Ekleme, Güncelleme, Silme ve Okuma (CRUD)
- Verilerin cihaz hafızasında güvenle saklanması (SharedPreferences + Gson yapılandırması)
- Asenkron dosya işlemleri (Kotlin Coroutines)
- Test edilebilir ve sürdürülebilir mimari (Unit Tests)

## Kullanılan Teknolojiler ve Mimari
- **Dil:** Kotlin
- **Mimari:** MVVM (Model-View-ViewModel)
- **Asenkron Programlama:** Kotlin Coroutines
- **Veri Saklama:** SharedPreferences & Gson (JSON formatında)
- **UI Gözlemleme:** LiveData
- **Test:** JUnit & Mockito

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
