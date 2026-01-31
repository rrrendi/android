package com.app.giftwish.presentation.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.giftwish.data.model.GiftItem
import com.app.giftwish.data.repository.GiftRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: GiftRepository = GiftRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state = _state.asStateFlow()

    fun loadGifts(userId: String) {
        viewModelScope.launch {
            repository.getGifts(userId)
                .onStart { _state.update { it.copy(isLoading = true) } }
                .catch { e -> _state.update { it.copy(isLoading = false, error = e.message) } }
                .collect { gifts ->
                    _state.update { it.copy(gifts = gifts, isLoading = false, error = null) }
                }
        }
    }

    fun addGift(userId: String, name: String, recipient: String, price: Long, imageUrl: String, category: String) {
        val newGift = GiftItem(
            userId = userId, name = name, recipient = recipient, price = price, imageUrl = imageUrl, category = category, isBought = false
        )
        viewModelScope.launch { repository.addGift(newGift) }
    }

    fun toggleGiftStatus(gift: GiftItem) {
        viewModelScope.launch {
            // Log untuk memastikan ID terbaca
            Log.d("HomeViewModel", "Update ID: ${gift.id} to Status: ${!gift.isBought}")
            repository.updateGiftStatus(gift.id, !gift.isBought)
        }
    }

    fun deleteGift(giftId: String) {
        viewModelScope.launch {
            repository.deleteGift(giftId)
        }
    }

    fun updateGiftDetails(id: String, name: String, recipient: String, price: Long, imageUrl: String, category: String) {
        viewModelScope.launch {
            repository.updateGiftDetails(id, name, recipient, price, imageUrl, category)
        }
    }
}