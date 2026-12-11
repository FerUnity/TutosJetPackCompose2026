package com.example.multitiendaapp.di

import com.example.multitiendaapp.data.repository.ProductStorageRepositoryImpl
import com.example.multitiendaapp.domain.repository.ProductStorageRepository
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

//Este modulo se encargara de proporcionar las dependencias de la capa de Repositorio de Productos con Firebase,,

@Module //Le decimos a Hilt que este modulo contiene dependencias.
@InstallIn(SingletonComponent::class) //Le decimos a Hilt que este modulo se instalara en la clase principal de la app.
object ProductRepositoryModule {
    @Provides //Le decimos a Hilt que este metodo sabe como construir una dependencia que se puede inyectar en otras clases.
    @Singleton //Le decimos a Hilt que solo se creara una sola instancia de la dependencia. ProductRepository.
    fun provideProductRepository(
        storage: FirebaseStorage
    ): ProductStorageRepository = ProductStorageRepositoryImpl(storage = storage)

}