package com.example.multitiendaapp.di

import com.google.firebase.Firebase
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.storage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

//Este modulo se encargara de proporcionar las dependencias de la capa de Storage con Firebase,
//Hilt nos proporciona una instancia de FirebaseStorage, ver carpeta di.
// Entonces se podra reutilizar la instancia de FirebaseStorage por Hilt en cualquier parte de la app.

@Module //Le decimos a Hilt que este modulo contiene dependencias.
@InstallIn(SingletonComponent::class) //Le decimos a Hilt que este modulo se instalara en la clase principal de la app.
object StorageModule {
    @Provides //Le decimos a Hilt que este metodo se encargara de proporcionar una instancia de FirebaseStorage.
    @Singleton //Le decimos a Hilt que solo se creara una instancia de FirebaseStorage.
    fun provideFirebaseStorage(): FirebaseStorage = Firebase.storage //Retornamos una instancia de FirebaseStorage.
}