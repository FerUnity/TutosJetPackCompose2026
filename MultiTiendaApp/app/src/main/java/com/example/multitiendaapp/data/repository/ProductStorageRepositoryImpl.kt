package com.example.multitiendaapp.data.repository

import com.example.multitiendaapp.domain.repository.ProductStorageRepository
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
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

    // implementamos la logica de la Fun 1 encargada de subir 1 imagen de 1 producto a Firebase Storage:
    override suspend fun uploadProductImage(
        sellerId: String,
        byteArray: ByteArray,
        extension: String
    ): Result<Pair<String, String>> =
    //Devolvemos un Result con un par de Strings, la URL publica de la imagen y la ruta interna (path) en el backet de Firebase storage.
//        Usamos runCatching para ejecutar el bloque que tenga entre {}
        // y si ocurre un error lo captura y devuelve un Result con el resultado o excepcion automationicamente:
        runCatching {
//            Limpiamos la extension del archivo que se subira a Firebase Storage, sin punto:
            //  Solo nos interesa la extension sin el punto: "jpg" o "png"
            val cleanExtension = extension
                .trim() // Removemos los espacios en blanco del principio y del final de la extension.
                .removePrefix(".")// Removemos el punto del principio de la extension del archivo.

//            Generamos un id unico para la imagen que se subira a Firebase Storage, usando UUID que genera un id unico
//            y tomamos los primeros 8 caracteres de ese id para usarlo como id unico de la imagen:
            val imageUId =
                UUID.randomUUID().toString().take(8)

//            Construimos una ruta interna en el backet de Firebase storage, llamada path.
//            //            Rexcordar que el backet es el lugar donde se guardan los archivos de la app,
//        //            en este caso los archivos de las imagenes de los productos.
//        El backet estara en la nube: Firebase Storage:
            val path = "products/$sellerId/$imageUId.$cleanExtension"
//            O sea que la ruta en el backet de Firebase storage sera: "products/abc123/imagen123.jpeg"


//            Ahora creamos una ref real al archivo en el backet de Firebase storage.
            //            O sea creamos una ref a la ruta path, para poder alojar el archivo en el backet de Firebase storage.:
            val ref =
                fileRef(path) //es solo una referencia al archivo en el backet de Firebase storage. Como texto

//             Ahora necesitamos subir el archivo a Firebase Storage. Para eso usamos putBytes, porque es un archivo de bytes.
//             O sea estamos subiendo un archivo de imagen que es un archivo de bytes.:
            ref.putBytes(byteArray).await() //Espera a que se suba el archivo a Firebase Storage

//            Ahora obtenemos la URL publica para poder acceder a la imagen en Firebase Storage, y asi poder mostrarla en la app:
            val imageUrl = ref.downloadUrl.await().toString()
            //Espera a que se obtenga la URL publica de la imagen en Firebase Storage

//            Finalmente retornamos la url publica de la imagen y la ruta interna (path) en el backet de Firebase storage.
//            Esto porque debemos retornar un par de Strings, la URL publica de la imagen y la ruta interna (path) en el backet de Firebase storage.:
            imageUrl to path //Esto significa que se subio la imagen a Firebase Storage y se obtuvo la URL publica de la imagen.

        } //Cierre de runCatching

    //            Ahora implementamos la logica de la fun 2, para borrar una imagen de Firebase Storage:
    override suspend fun deleteProductImage(
        storagePath: String //Recibe como parametro la ruta interna path en Firebase Storage de la imagen que se quiere eliminar.
    ): Result<Unit> =
        runCatching {
//                    Ahora creamos una ref real al archivo en el backet de Firebase storage.
            fileRef(storagePath).delete().await()
            Unit //Esto significa que se borro la imagen de Firebase Storage.
        }

//    Ahora implementamos la logica de la fun 3, para actualizar una imagen de Firebase Storage.

//    El flujo: subir la img, obtener su url publica, borrar la img vieja, y luego subir la nueva img.

    //    Se hace asi porque si se borra la img vieja y se sube una nueva img pero falla esa subida, queda vacio ese espacio en Firebase Storage.
//    Y eso no es bueno.:
    override suspend fun updateProductImage(
        sellerId: String, //Recibe como parametro el id unico del vendedor que sube la imagen.
        oldStoragePath: String, //Recibe como parametro la ruta anterior(no url publica) de la imagen antigua que se quiere actualizar.
        newBaytes: ByteArray, // Es el arreglo de bytes de la nueva imagen convertida.
        extension: String //Recibe como parametro la extension del archivo: jpg, png, etc.
    ): Result<Pair<String, String>> =
    // Devolvemos un Result con un par de Strings:
        // la URL publica de la imagen y la ruta interna (path) en el backet de Firebase storage.
        runCatching {
            //Limpiamos la extension del archivo que se subira a Firebase Storage, sin punto:
            //  Solo nos interesa la extension sin el punto: "jpg" o "png"
            val cleanExtension = extension
                .trim() // Removemos los espacios en blanco del principio y del final de la extension.
                .removePrefix(".")// Removemos el punto del principio de la extension del archivo.

//                    Ahora generamos un id unico para la nueva imagen que se subira a Firebase Storage,
            //   usando UUID que genera un id unico y tomamos los primeros 8 caracteres de ese id para usarlo como id unico de la imagen:
            val newImageUId =
                UUID.randomUUID().toString().take(8)

            //            Construimos una ruta interna en el backet de Firebase storage, llamada path.
            //            El backet estara en la nube: Firebase Storage:
            val newPath = "products/$sellerId/$newImageUId.$cleanExtension"
            //            O sea que la ruta en el backet de Firebase storage sera: "products/abc123/imagen123.jpeg"

            //            Ahora creamos una ref real al archivo en el backet de Firebase storage.
            //            O sea creamos una ref a la ruta path, para poder alojar el archivo en el backet de Firebase storage:
            val newRef =
                fileRef(newPath) //es solo una referencia al archivo en el backet de Firebase storage. Como texto

            //            Ahora necesitamos subir el archivo a Firebase Storage. Para eso usamos putBytes, porque es un archivo de bytes.
            //            O sea estamos subiendo un archivo de imagen que es un archivo de bytes.:
            newRef.putBytes(newBaytes).await() //Espera a que se suba el archivo a Firebase Storage

            //   Ahora obtenemos la URL publica de la nueva imagen en Firebase Storage, y asi poder mostrarla en la app:
            val newImageUrl = newRef.downloadUrl.await().toString()
            //Espera a que se obtenga la URL publica de la imagen en Firebase Storage

//            Ahora verificamos si la img antigua existe en Firebase Storage, y si no existe no hay nada que borrar:
            if (oldStoragePath.isBlank()) {
                return@runCatching newImageUrl to newPath
                //Esto significa que se subio la nueva imagen a Firebase Storage
                // y se obtuvo la URL publica de la nueva imagen.
            }
//                    Ahora si existe la img antigua, la borramos de Firebase Storage,
//                    usando la fun 2 que implementamos anteriormente,
//                    con parametro oldStoragePath que es la ruta interna (path) de la imagen antigua:
            deleteProductImage(oldStoragePath).getOrThrow()
            //getOrThrow significa que si falla se lanza una excepcion*//*
            //Y si no falla, no se lanza ninguna excepcion y se borra la imagen de Firebase Storage.

//                    Finalmente retornamos la url publica de la nueva imagen y la ruta interna (path) en el backet de Firebase storage:
            newImageUrl to newPath
//                    Esto porque debemos retornar un par de Strings:
            //    la URL publica de la nueva imagen y la ruta interna (path) en el backet de Firebase storage.

        }


}

