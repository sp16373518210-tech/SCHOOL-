package com.example.data.firebase

import android.content.Context
import com.example.R
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings

object FirestoreProvider {
    @Volatile
    private var cachedDb: FirebaseFirestore? = null

    fun get(context: Context): FirebaseFirestore {
        return cachedDb ?: synchronized(this) {
            cachedDb ?: run {
                val appContext = context.applicationContext
                val dbId = appContext.getString(R.string.firestore_database_id)
                val instance = FirebaseFirestore.getInstance(dbId)
                try {
                    val settings = FirebaseFirestoreSettings.Builder()
                        .setLocalCacheSettings(
                            PersistentCacheSettings.newBuilder()
                                .setSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                                .build()
                        )
                        .build()
                    instance.firestoreSettings = settings
                } catch (_: IllegalStateException) {
                    // Already configured by an earlier reference
                }
                cachedDb = instance
                instance
            }
        }
    }
}
