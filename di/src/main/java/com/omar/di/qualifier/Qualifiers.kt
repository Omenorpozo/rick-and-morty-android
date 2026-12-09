package com.omar.di.qualifier

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IsDebug

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CharactersPageCache

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CharacterDetailCache