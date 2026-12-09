package com.omar.data_characters.remote.dto.mapper

import com.omar.data_characters.remote.dto.response.CharacterDto
import com.omar.data_characters.remote.dto.response.LocationSummaryDto
import org.junit.Assert.assertEquals
import org.junit.Test

class CharacterMapperTest {

    @Test
    fun `toDomain maps CharacterDto fields to CharacterDomainModel`() {
        val dto = CharacterDto(
            id = 1,
            name = "Rick Sanchez",
            status = "Alive",
            species = "Human",
            type = "Human",
            gender = "Male",
            image = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
            origin = LocationSummaryDto(name = "Earth", url = ""),
            location = LocationSummaryDto(name = "Citadel", url = "")
        )

        val domain = dto.toDomain()

        assertEquals(dto.id, domain.id)
        assertEquals(dto.name, domain.name)
        assertEquals(dto.status, domain.status)
        assertEquals(dto.species, domain.species)
        assertEquals(dto.image, domain.imageUrl)
        assertEquals(dto.origin.name, domain.originName)
        assertEquals(dto.location.name, domain.locationName)
    }

    @Test
    fun `list toDomain maps all items preserving order`() {
        val dtos = listOf(
            CharacterDto(
                id = 1,
                name = "Rick",
                status = "Alive",
                species = "Human",
                type = "Human",
                gender = "Male",
                image = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
                origin = LocationSummaryDto(name = "Earth (C-137)", url = ""),
                location = LocationSummaryDto(name = "Citadel of Ricks", url = "")
            ),
            CharacterDto(
                id = 2,
                name = "Morty",
                status = "Alive",
                species = "Human",
                type = "Human",
                gender = "Male",
                image = "https://rickandmortyapi.com/api/character/avatar/2.jpeg",
                origin = LocationSummaryDto(name = "Earth (C-137)", url = ""),
                location = LocationSummaryDto(name = "Citadel of Ricks", url = "")
            )
        )

        val result = dtos.toDomain()

        assertEquals(listOf(1, 2), result.map { it.id })
        assertEquals(listOf("Rick", "Morty"), result.map { it.name })
    }
}