package com.abkanov.quotes.di

import com.abkanov.quotes.data.QuotesSource
import com.abkanov.quotes.data.TradernetQuotesSource
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkModule {

    @Binds
    abstract fun bindQuotesSource(impl: TradernetQuotesSource): QuotesSource

    companion object {
        @Provides
        @Singleton
        fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            // Detects half-open connections (e.g. after switching networks).
            .pingInterval(20, TimeUnit.SECONDS)
            .build()
    }
}
