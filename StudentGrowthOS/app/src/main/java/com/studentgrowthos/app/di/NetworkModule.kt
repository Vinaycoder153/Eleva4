package com.studentgrowthos.app.di

import com.google.ai.client.generativeai.GenerativeModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.studentgrowthos.app.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance().apply {
        val settings = com.google.firebase.firestore.FirebaseFirestoreSettings.Builder(firestoreSettings)
            .setPersistenceEnabled(true) // offline-first cache
            .build()
        firestoreSettings = settings
    }

    @Provides @Singleton
    fun provideStorage(): FirebaseStorage = FirebaseStorage.getInstance()

    // NOTE: Never hardcode the API key. Store it in local.properties -> BuildConfig,
    // or better, proxy Gemini calls through a Cloud Function so the key never ships in the APK.
    @Provides @Singleton
    fun provideGeminiModel(): GenerativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )
}
