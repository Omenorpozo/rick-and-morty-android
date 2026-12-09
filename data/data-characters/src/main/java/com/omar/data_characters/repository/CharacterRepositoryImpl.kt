package com.omar.data_characters.repository

import com.omar.data_characters.remote.api.CharacterApiService
import com.omar.data_characters.remote.dto.mapper.toDomain
import com.omar.domain_characters.model.CharacterDomainModel
import com.omar.domain_characters.model.CharactersPage
import com.omar.domain_characters.repository.CharacterRepository
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

class CharacterRepositoryImpl(
    private val apiService: CharacterApiService,
    private val charactersCache: CharacterCache<CharactersPage>,
    private val detailCache: CharacterCache<CharacterDomainModel>
) : CharacterRepository {

    override suspend fun getCharacters(
        query: String,
        page: Int?,
        forceRefresh: Boolean
    ): Result<CharactersPage> {
        val normalizeQuery = query.trim().lowercase()
        val resolvedPage = page ?: 1
        val cacheKey = "{$normalizeQuery}_${page ?: 1}"

        if (!forceRefresh) {
            charactersCache.get(cacheKey)?.let { return Result.success(it) }
        }

        return try {
            val response = apiService.getCharacters(
                name = normalizeQuery.ifEmpty { null },
                page = resolvedPage
            )

            val pageData = CharactersPage(
                characters = response.results.toDomain(),
                hasNextPage = response.info.next != null
            )

            charactersCache.put(cacheKey, pageData)
            Result.success(pageData)
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            if (e.code() == 404) {
                Result.success(
                    CharactersPage(
                        characters = emptyList(),
                        hasNextPage = false
                    )
                )
            } else {
                Result.failure(e)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCharacterById(
        id: Int,
        forceRefresh: Boolean
    ): Result<CharacterDomainModel> {
        val cacheKey = "detail_$id"

        if (!forceRefresh) {
            detailCache.get(cacheKey)?.let { return Result.success(it) }
        }

        return try {
            val character = apiService.getCharacterById(id).toDomain()
            detailCache.put(cacheKey, character)
            Result.success(character)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}