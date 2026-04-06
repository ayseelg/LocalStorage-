package com.example.localstorage.data.exception

open class AppException(// open deme bir classtan baska bır class türeyebilir,  bu class tum hataların ana sınıfı
    message: String = "Bir hata oluştu",// hata mesajı
    cause: Throwable? = null// hataya sebep olan asıl hata
) : Exception(message, cause)


class StorageException(// sharedpreferences hata verirse dosya kaydedılmezse
    message: String = "Depolama işlemi başarısız",
    cause: Throwable? = null
) : AppException(message, cause)


class ValidationException(// kullanıcı boş ınput girerse hatalı verı girerse
    message: String = "Geçersiz veri",
    cause: Throwable? = null
) : AppException(message, cause)

class NoteNotFoundException(// ıd ıle not aradın ama yoksa
    message: String = "Not bulunamadı",
    cause: Throwable? = null
) : AppException(message, cause)


class SerializationException(// JSON parse ederken hata olursa
    message: String = "Veri dönüşüm hatası",
    cause: Throwable? = null
) : AppException(message, cause)


class InvalidStateException(// uygulama yanlıs statte ıse
    message: String = "Geçersiz durum",
    cause: Throwable? = null
) : AppException(message, cause)
