package com.example.multitiendaapp.domain.repository

import com.example.multitiendaapp.core.model.Product
import kotlinx.coroutines.flow.Flow

//Una interfaz define todas las operaciones disponibles para una clase,
// en este caso Category.
// Solo se declaran las fun, que son suspendidas, pero no las implementaciones logicas.
// Es decir es un contrato que se debe cumplir:

interface ProductRepository {
    //    Una suspend fun se puede ejecutar en un hilo secundario, pero no en el principal, para no bloquear la app.
    //    Creamos una fun que cree un producto, que reciba un objeto Product(con 2 campos, id no) a ser creado,
    //    y devuelva un Result<Unit> o sea nada. Unit significa que no devuelve nada. Solo exito o error.
    //    Ademas una suspend fun se ejecuta en una corrutina:
    suspend fun createProduct(
//    Esta fun recibe un objeto Product que es el producto a crear,
//    que contendra los campos o atributos del producto definidos en la data class de la clase Product.kt:
        product: Product,
    ): Result<Unit>

    //   Creamos una Fun que nos permitira obtener todos los productos de una tienda en tiempo real, por eso no es suspendida,
    //    segun el id de la tienda, esta info se encuentra en la base de datos de FireStore:
    fun getProductByStoreFlow(
        storeId: String
    ): Flow<List<Product>> //Devuelve una Flow de una lista de productos, por ende no requiere que sea suspendida.
// Flow significa que se actualiza en tiempo real.

    //    Creamos una fun para obtener productos por categorias en tiemnpo real.
    //    O sea se filtran los productos segun la categoria:
    fun getProductsByCategoryFlow(
        categoryId: String
    ): Flow<List<Product>> //Devuelve una Flow de una lista de productos, por ende no requiere que sea suspendida.
// Flow significa que se actualiza en tiempo real.

    //    Creamos otra fun suspend para obtener un producto segun su id:
    suspend fun getProductById(
//        Recibe el id del producto que se quiere obtener:
        productId: String
    ): Result<Product?> //Devuelve un producto o null si no existe.

    //    Otra fun para actualizar o modificar un producto existente
    suspend fun updateProduct(
//    Recibe un objeto Product que es el producto a actualizar,
        product: Product
    ): Result<Unit> //Devuelve nada, o sea solo exito o error.

    //    Otra fun para eliminar un producto segun su id:
    suspend fun deleteProduct(
        productId: String
    ): Result<Unit> //Devuelve nada, o sea solo exito o error.

    //    Finalmente una fun que permita actualizar el stock de un producto.
    //    Es mejor que sea aparte del updateProduct porque solo se actualiza el stock,:
    suspend fun updateProductsStock(
        productId: String,
        newStock: Int
    ): Result<Unit> //Devuelve nada, o sea solo exito o error.


}