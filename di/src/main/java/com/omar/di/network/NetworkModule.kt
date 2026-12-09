package com.omar.di.network

import com.omar.data_common.remote.api.CommonApi
import com.omar.data_common.remote.interceptor.CommonNetworkClient
import com.omar.di.qualifier.IsDebug
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = CommonNetworkClient.json

    @Provides
    @Singleton
    fun provideOkHttpClient(
        @IsDebug isDebug: Boolean
    ): OkHttpClient {
        return CommonNetworkClient.createOkHttpClient(isDebug = isDebug)
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit {
        return CommonNetworkClient.createRetrofit(
            baseUrl = CommonApi.BASE_URL,
            okHttpClient = okHttpClient,
            jsonSerializer = json
        )
    }
}