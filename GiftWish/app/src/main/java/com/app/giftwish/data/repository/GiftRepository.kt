package com.app.giftwish.data.repository

import com.app.giftwish.data.model.GiftItem
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class GiftRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val giftCollection: CollectionReference = firestore.collection("gift_ideas")

    fun getGifts(userId: String): Flow<List<GiftItem>> = callbackFlow {
        // Hapus .orderBy dulu untuk menghindari error Index saat testing awal
        val query = giftCollection.whereEqualTo("userId", userId)

        val listener: ListenerRegistration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val gifts = snapshot.documents.mapNotNull { doc ->
                    // --- PERBAIKAN UTAMA: COPY ID DOKUMEN ---
                    doc.toObject(GiftItem::class.java)?.copy(id = doc.id)
                }
                trySend(gifts)
            }
        }
        awaitClose { listener.remove() }
    }

    suspend fun addGift(gift: GiftItem): Result<Unit> {
        return try {
            giftCollection.add(gift).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Fungsi Update yang lebih spesifik agar tombol ceklis jalan
    suspend fun updateGiftStatus(giftId: String, isBought: Boolean): Result<Unit> {
        return try {
            giftCollection.document(giftId).update("isBought", isBought).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteGift(giftId: String): Result<Unit> {
        return try {
            giftCollection.document(giftId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateGiftDetails(
        id: String,
        name: String,
        recipient: String,
        price: Long,
        imageUrl: String,
        category: String // Parameter Baru
    ): Result<Unit> {
        return try {
            val updateData = mapOf(
                "name" to name,
                "recipient" to recipient,
                "price" to price,
                "imageUrl" to imageUrl,
                "category" to category // Simpan Kategori
            )
            giftCollection.document(id).update(updateData).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}