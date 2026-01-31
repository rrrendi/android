package com.app.giftwish.presentation.home

import com.app.giftwish.data.model.GiftItem

data class HomeState(
    val gifts: List<GiftItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)