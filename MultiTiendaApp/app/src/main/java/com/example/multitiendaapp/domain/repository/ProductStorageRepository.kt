package com.example.multitiendaapp.domain.repository

import java.security.cert.Extension

//Una interfaz define todas las operaciones disponibles para una clase,
//Este repositorio administraa las imagenes(jpg, png, etc) de los productos en Firebase Storage,
// o sea subir, eliminar o actualizar las imagenes de los productos.
// en este caso .
// Solo se declaran las fun, que son suspendidas, pero no las implementaciones logicas.
// Es decir es un contrato que se debe cumplir.
// La implementacion logica se realizara en la clase ProductStorageRepositoryImpl.kt:

interface ProductStorageRepository {

    // Declaramos las funciones:
    // Fun 1 encargada de subir 1 imagen de 1 producto a Firebase Storage,
    suspend fun uploadProductImage(
        sellerId: String, //Recibe como parametro el id unico del vendedor que sube la imagen.
        byteArray: ByteArray, // Es el arreglo de bytes de la imagen convertida.
        // Porque Firebase Storage recibe arreglos de bytes en vez de archivos.
        extension: String //Recibe como parametro la extension del archivo: jpg, png, etc.
    ): Result<Pair<String, String>> //Devuelve un Result<Pair<String, String>>
// que es un par de strings: url publica de la imagen y ruta de la imagen en Firebase Storage.
//Result es un contenedor que devuelve exito o error, en este caso el subir la imagen..

    //    Fun 2: Actualizar (Remmplazar) la imagen de un producto en Firebase Storage:
    suspend fun updateProductImage(
        sellerId: String, //Recibe como parametro el id unico del vendedor que sube la imagen.
        oldStoragePath: String, //Recibe como parametro la ruta anterior(no url publica) de la imagen antigua que se quiere actualizar.
//    Para poder eliminarla y no ocupar espacio en Firebase Storage .
        newBaytes: ByteArray, // Es el arreglo de bytes de la nueva imagen convertida.
        // Porque Firebase Storage recibe arreglos de bytes en vez de archivos.
        extension: String //Recibe como parametro la extension del archivo: jpg, png, etc.
    ): Result<Pair<String, String>> //Devuelve un Result<Pair<String, String>>
// que es un par de strings: url publica de la nueva imagen y ruta de la nueva imagen en Firebase Storage.
//    Result es un contenedor que devuelve exito o error, en este caso el subir la imagen..


//    Fun 3: Eliminar imagen de un producto en Firebase Storage:
    suspend fun deleteProductImage(
        storagePath: String //Recibe como parametro la ruta interna path en Firebase Storage de la imagen que se quiere eliminar.
    // (no url publica) de la imagen que se quiere eliminar.
    ): Result<Unit> // Devuelve Result que significa que devuelve exito o error.
//    Unit significa que no devuelve datos.

}