package com.omar.data_characters.remote.dto.mapper

import com.omar.data_characters.remote.dto.response.CharacterDto
import com.omar.domain_characters.model.CharacterDomainModel

fun CharacterDto.toDomain(): CharacterDomainModel {
    return CharacterDomainModel(
        id = id,
        name = name,
        status = status,
        species = species,
        imageUrl = image,
        originName = origin.name,
        locationName = location.name
    )
}

fun List<CharacterDto>.toDomain(): List<CharacterDomainModel> = map { it.toDomain() }