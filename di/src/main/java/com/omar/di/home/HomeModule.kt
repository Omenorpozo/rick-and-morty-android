package com.omar.di.home

import com.omar.data_characters.remote.api.CharacterApiService
import com.omar.data_characters.repository.CharacterCache
import com.omar.data_characters.repository.CharacterRepositoryImpl
import com.omar.di.qualifier.CharacterDetailCache
import com.omar.di.qualifier.CharactersPageCache
import com.omar.domain_characters.model.CharacterDomainModel
import com.omar.domain_characters.model.CharactersPage
import com.omar.domain_characters.repository.CharacterRepository
import com.omar.domain_characters.usecase.GetCharacterDetailUseCase
import com.omar.domain_characters.usecase.GetCharactersUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object HomeModule {

    private val CACHE_TTL_MILLIS = TimeUnit.MINUTES.toMillis(5)

    @Provides
    @Singleton
    fun provideCharacterApiService(retrofit: Retrofit): CharacterApiService {
        return retrofit.create(CharacterApiService::class.java)
    }

    @Provides
    @Singleton
    @CharactersPageCache
    fun provideCharactersPageCache(): CharacterCache<CharactersPage> {
        return CharacterCache(ttlMillis = CACHE_TTL_MILLIS)
    }

    @Provides
    @Singleton
    @CharacterDetailCache
    fun provideCharacterDetailCache(): CharacterCache<CharacterDomainModel> {
        return CharacterCache(ttlMillis = CACHE_TTL_MILLIS)
    }

    @Provides
    @Singleton
    fun provideCharacterRepository(
        apiService: CharacterApiService,
        @CharactersPageCache charactersCache: CharacterCache<CharactersPage>,
        @CharacterDetailCache detailCache: CharacterCache<CharacterDomainModel>
    ): CharacterRepository {
        return CharacterRepositoryImpl(
            apiService = apiService,
            charactersCache = charactersCache,
            detailCache = detailCache
        )
    }

    @Provides
    fun provideGetCharactersUseCase(
        repository: CharacterRepository
    ): GetCharactersUseCase {
        return GetCharactersUseCase(repository = repository)
    }

    @Provides
    fun provideGetCharacterDetailUseCase(
        repository: CharacterRepository
    ): GetCharacterDetailUseCase {
        return GetCharacterDetailUseCase(repository = repository)
    }
}