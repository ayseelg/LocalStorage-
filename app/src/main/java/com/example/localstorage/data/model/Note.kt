package com.example.localstorage.data.model

import com.google.gson.annotations.SerializedName

data class Note(
    @SerializedName("id")
    val id: String = "",
    @SerializedName("title")
    val title: String = "",
    @SerializedName("content")
    val content: String = ""
)
//notun bilgisini saklar  uygulamadaki veri taşımak için kullanılır