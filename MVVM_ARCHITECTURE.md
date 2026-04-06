# MVVM Mimarisi - Klasör Yapısı

## Proje Yapısı

```
com.example.localstorage/
├── data/
│   ├── model/
│   │   └── User.kt                 # Veri modeli
│   └── repository/
│       └── UserRepository.kt        # Veri işlemleri
├── ui/
│   ├── adapter/
│   │   └── UserAdapter.kt           # RecyclerView adapter'ı
│   └── viewmodel/
│       ├── BaseViewModel.kt          # ViewModel taban sınıfı
│       └── MainViewModel.kt          # Ana ViewModel
├── utils/
│   └── StringBindingAdapters.kt     # Data binding adapters
└── MainActivity.kt                   # Ana Activity
```

## MVVM Mimarisi Açıklaması

### 1. **Model (Data)**
- `User.kt`: Uygulamanın veri modelini tanımlar
- `UserRepository.kt`: Verilere erişim sağlayan veri katmanı

### 2. **ViewModel**
- `BaseViewModel.kt`: Tüm ViewModels için taban sınıf
- `MainViewModel.kt`: UI verileri ve işlemleri yönetir
  - LiveData ile veri değişikliklerini gözlemle
  - Business logic'i içerir
  - Configuration changes sırasında veriyi koruyan

### 3. **View (UI)**
- `MainActivity.kt`: UI kontrolü ve user interactions
  - ViewBinding kullanır
  - ViewModel'i observe eder
  - User events'i ViewModele gönderir

## MVVM'nin Faydaları

✅ **Separation of Concerns**: Kod katmanları ayrışır  
✅ **Testability**: Her katman bağımsız olarak test edilebilir  
✅ **Reusability**: Components tekrar kullanılabilir  
✅ **Lifecycle Awareness**: Configuration changes handled otomatik  
✅ **Data Binding**: XML ile UI ve model'i otomatik başla  

## Veri Akışı

```
User Event (Button Click)
    ↓
MainActivity
    ↓
MainViewModel.addNewUser()
    ↓
UserRepository.addUser()
    ↓
_userList.value = updatedList (LiveData)
    ↓
MainActivity.observe() → UI Update
```
