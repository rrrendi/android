package com.app.giftwish.data.model

import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.PropertyName

data class GiftItem(
    @get:Exclude
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val recipient: String = "",
    val price: Long = 0,
    val imageUrl: String = "",
    val category: String = "Lainnya", // Field Baru

    @get:PropertyName("isBought")
    @set:PropertyName("isBought")
    var isBought: Boolean = false
)