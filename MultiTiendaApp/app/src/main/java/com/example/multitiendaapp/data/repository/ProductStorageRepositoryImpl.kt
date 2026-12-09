package com.example.multitiendaapp.data.repository

import com.example.multitiendaapp.domain.repository.ProductStorageRepository
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

//Aca implermentamos la logica real de las fun declaradas en la interfaz ProductStorageRepository.kt,
// es decir la logica real de Firebase Storage ;

class ProductStorageRepositoryImpl(
//    Inyectamos las dependencias de Firebase y Firestore, a traves de Hilt.
//    O sea Hilt nos proporciona una instancia de FirebaseStorage, ver carpeta di.
//    Creamos una val que almacena la instancia de FirebaseStorage:
    private val storage: FirebaseStorage
) : ProductStorageRepository //Implementamos con logica real, las fun declaradas en la interfaz ProductStorageRepository.kt
{
    //    Entonces implementamos con logica real, las 3 fun declaradas en la interfaz ProductStorageRepository.kt:
//    Primero creamos una fun de ayuda para encontrar la ruta exacta de la imagen en el backet de Firebase Storage:
    private fun fileRef(path: String) =
        storage.reference
            .child(path)

    //    Ahora si implementams las 3 fun declaradas en la interfaz ProductStorageRepository.kt:
// Fun 1 encargada de subir 1 imagen de 1 producto a Firebase Storage:
    override suspend fun uploadProductImage(
        sellerId: String,
        byteArray: ByteArray,
        extension: String
    ): Result<Pair<String, String>> =
//        Usamos runCatching para ejecutar el bloque que tenga entre {}
        // y si ocurre un error lo captura y devuelve un Result con el resultado o excepcion automationicamente:
        runCatching {
//            Limpiamos la extension del archivo: Solo nos interesa la extension sin el punto: "jpg" o "png"
            val cleanExtension = extension
                .trim() // Removemos los espacios en blanco del principio y del final de la extension.
                .removePrefix(".")// Removemos el punto del principio de la extension del archivo.

//            Generamos un id unico para la imagen que se subira a Firebase Storage, UUID genera un id unico
//            y tomamos los primeros 8 caracteres de ese id para usarlo como id unico de la imagen:
            val imageUId =
                UUID.randomUUID().toString().take(8)
        }



}