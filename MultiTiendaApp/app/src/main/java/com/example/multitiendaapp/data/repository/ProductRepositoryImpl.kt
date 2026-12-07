package com.example.multitiendaapp.data.repository

import com.example.multitiendaapp.core.model.Product
import com.example.multitiendaapp.domain.repository.ProductRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

//Aca implermentamos la logica real de las fun declaradas en la interfaz ProductRepository.kt,
// es decir la logica real de FireStore;

class ProductRepositoryImpl(
//    Inyectamos las dependencias de Firebase y Firestore, a traves de Hilt.
//    O sea Hilt nos proporciona una instancia de FirebaseFirestore, ver carpeta di:
    private val firebase: FirebaseFirestore
) : ProductRepository //Implementamos con logica real, las fun declaradas en la interfaz ProductRepository.kt
{
    //    Debemos implememtar las fun declaradas en la interfaz ProductRepository.kt:
// Creamos una val que almacena la coleccion de todos los productos guardados en FireStore:
    private val collectionProducts = "products"

    //    Creamos una fun privada que haga referencia a esa coleccion de productos en FireStore,
    private fun productsRef() =
        firebase.collection(collectionProducts)

    //    Ahora si implementams las 7 fun declaradas en la interfaz ProductRepository.kt:

    //    Creamos una fun que cree un producto, que reciba un objeto Product(con 2 campos, id no) a ser creado,
    //    y devuelva un Result<Unit> o sea nada. Unit significa que no devuelve nada. Solo exito o error.
    override suspend fun createProduct(product: Product): Result<Unit> =
//        runCatching ejecuta el bloque que tenga entre {}
        // y si ocurre un error lo captura y devuelve un Result con el resultado o excepcion automationicamente:
        runCatching {
            val nameTrimmed = product.name.trim()
            val descriptionTrimmed = product.description.trim()
            val categoryIdTrimmed = product.categoryId.trim()
            val storeIdTrimmed = product.storeId.trim()
            val imageUrlTrimmed = product.imageUrl.trim()
            val storagePathTrimmed = product.storagePath.trim()

//            Ahora validamos que los campos del producto no esten vacios:
            if (nameTrimmed.isBlank()) {
                throw IllegalArgumentException("El nombre del producto no puede estar vacio")
            }
            if (descriptionTrimmed.isBlank()) {
                throw IllegalArgumentException("La descripcion del producto no puede estar vacio")
            }

//            Validamos que el precio deba ser mayor a 0:
            if (product.price <= 0.0) {
                throw IllegalArgumentException("El precio del producto debe ser mayor a 0")
            }

//            Idem Stock debe ser mayor a 0:
            if (product.stock < 0) {
                throw IllegalArgumentException("El stock del producto no puede ser negativo")
            }

            if (categoryIdTrimmed.isBlank()) {
                throw IllegalArgumentException("El id de la categoria no puede estar vacio")
            }
            if (storeIdTrimmed.isBlank()) {
                throw IllegalArgumentException("El id de la tienda no puede estar vacio")
            }
            if (imageUrlTrimmed.isBlank()) {
                throw IllegalArgumentException("La url de la imagen del producto no puede estar vacia")
            }
            if (storagePathTrimmed.isBlank()) {
                throw IllegalArgumentException("La ruta interna de almacenamiento del producto no puede estar vacia")
            }

//            Generamos un id temporal para el producto, porque FireStore lo genera automaticamente:
            val finalId = productsRef().document().id

//            Generamos una var que almacene el tiempo actual, para saber la fecha de cuando se creo el producto:
            val now = System.currentTimeMillis()

//            Ahora creamos el producto final a guardar en FireStore,
            // con los campos id, name, description, price, currency, stock, imageUrl, categoryId, storeId, attributes, storagePath y uploadedAt:
            val finalProduct = product.copy(
                //creamos una copia del producto para no modificar al original y poder usarlo en FireStore:
                id = finalId,
                name = nameTrimmed,
                description = descriptionTrimmed,
                categoryId = categoryIdTrimmed,
                storeId = storeIdTrimmed,
                imageUrl = imageUrlTrimmed,
                storagePath = storagePathTrimmed,
                uploadedAt = now,
            )

            // Finalmente convertimos el objeto finalProduct a un mapa para enviarlo a FireStore,
            // porque FireStore solo recibe mapas,
            // usamos mapOf para crear un mapa con los datos que enviaremos a la BBDD de FireStore:
            val data = mapOf(
                "id" to finalProduct.id,
                "name" to finalProduct.name,
                "description" to finalProduct.description,
                "price" to finalProduct.price,
                "currency" to finalProduct.currency,
                "stock" to finalProduct.stock,
                "imageUrl" to finalProduct.imageUrl,
                "categoryId" to finalProduct.categoryId,
                "storeId" to finalProduct.storeId,
                "attributes" to finalProduct.attributes,
                "storagePath" to finalProduct.storagePath,
                "uploadedAt" to finalProduct.uploadedAt,
                "nameLower" to nameTrimmed.lowercase() //Para tener el nombre del producto en minuscula, para poder hacer busquedas mas rapidas.
            )

//            Finalmente enviamos los datos mapeados a FireStore, para que sen guardados en la BBDD:
            productsRef()
                .document(finalId)
                .set(data) // set() nos permite guardar los datos en FireStore.
                .await() // Esperamos a que se complete la tarea de registro en Firebase sin bloquear el hilo principal de la aplicacion.

            Unit // Unit significa que si no hay error en la creacion del producto, no devuelve datos.
        }

    //   Creamos una Fun que no es suspendida, que nos permitira obtener todos los productos de una tienda en tiempo real,
    //    segun el id de la tienda, esta info se encuentra en la base de datos de FireStore:
    override fun getProductByStoreFlow(storeId: String): Flow<List<Product>> =
//        con callbackFlow creamos un Flow que se actualiza en tiempo real,
        callbackFlow {
            //callback captura los cambios en la base de datos de FireStore, para que se actualice el Flow.
//            con query creamos una consulta a la BBDD de FireStore,
            // para obtener todos los productos de una tienda en especifico, segun su id:
            val query = productsRef()
                .whereEqualTo("storeId", storeId)

//            Crreamos una var que almacena el listener de la consulta a la BBDD de FireStore,
            val registration = query.addSnapshotListener { snapshot, error ->
//                Si existe error en la consulta, cerramos el Flow con el error:
                if (error != null) {
                    close(error) // Cerramos el Flow con el error.
                    return@addSnapshotListener // Salimos de la fun addSnapshotListener no de la fun callbackFlow.
                }
//                Si no hay datos validos en la consulta, por ej si no hay productos en la tienda o si el id de la tienda esta vacio,
//                enviamos una lista vacia:
                if (snapshot == null) {
                    trySend(emptyList()) // Si no hay datos en la consulta, enviamos una lista vacia.
                    return@addSnapshotListener // Salimos de la fun addSnapshotListener no de la fun callbackFlow.
                }

//                Creamos una var que almacene los datos de la consulta de esta fun,
//                recibiendola en formato de lista de productos, obtenido de FireStore:
                val list = snapshot.documents.map { doc ->
                    //doc es un documento de FireStore, que representa un producto obtenido de Firestore,
                    // pero esta en formato json,
                    // entonces lo convertimos a un objeto Product:
                    Product(
                        id = doc.id,
                        name = doc.getString("name").orEmpty(),//.orEmpty() para conv null a vacio..
                        description = doc.getString("description").orEmpty(),
                        price = doc.getDouble("price") ?: 0.0,
                        currency = doc.getString("currency").orEmpty(),
                        stock = doc.getLong("stock")?.toInt() ?: 0,
                        imageUrl = doc.getString("imageUrl").orEmpty(),
                        categoryId = doc.getString("categoryId").orEmpty(),
                        storeId = doc.getString("storeId").orEmpty(),
                        attributes =
                            doc.get("attributes")
                                    as? Map<String, String> ?: emptyMap(),
                        // Significa que si no hay atributos, enviamos un mapa vacio.
                        storagePath = doc.getString("storagePath").orEmpty(),
                        uploadedAt = doc.getLong("uploadedAt") ?: 0L
                    )
                }
                trySend(list)
                // Si hay datos en la consulta, enviamos la lista de productos a la fun callbackFlow para que se actualice el Flow.
            }
//            Ahora cerramos el Flow con el listener, para evitar leaks o perdidas de memoria:
            awaitClose {
                registration.remove()
            }

        }

    //    Creamos una fun para obtener productos por categoria en tiempo real.
    //    O sea se filtran los productos segun el id de la categoria, esta info se encuentra en la base de datos de FireStore.
    //   Devuelve una Flow de una lista de productos, por ende no requiere que sea suspendida.
    //   Flow significa que se actualiza en tiempo real.:
    override fun getProductsByCategoryFlow(categoryId: String): Flow<List<Product>> =
        callbackFlow {
//            con query creamos una consulta a la BBDD de FireStore,
            val query = productsRef()
                .whereEqualTo("categoryId", categoryId)
            //Aqui hacemos la comparacion con el id de la categoria que se recibe como parametro.

//            Crreamos una var que almacena el listener de la consulta a la BBDD de FireStore,
            val registration = query.addSnapshotListener { snapshot, error ->
                //                Si existe error en la consulta, cerramos el Flow con el error:
                if (error != null) {
                    close(error) // Cerramos el Flow con el error.
                    return@addSnapshotListener // Salimos de la fun addSnapshotListener no de la fun callbackFlow.
                }
//                Si no hay datos validos en la consulta, por ej si no hay productos en la tienda o si el id de la tienda esta vacio,
//                enviamos una lista vacia:
                if (snapshot == null) {
                    trySend(emptyList()) // Si no hay datos en la consulta, enviamos una lista vacia.
                    return@addSnapshotListener // Salimos de la fun addSnapshotListener no de la fun callbackFlow.
                }

                //                Creamos una var que almacene los datos de la consulta de esta fun,
                //                recibiendola en formato de lista de productos, obtenido de FireStore:
                val list = snapshot.documents.map { doc ->
                    //doc es un documento de FireStore, que representa un producto obtenido de Firestore,
                    // pero esta en formato json,
                    // entonces lo convertimos a un objeto Product
                    Product(
                        id = doc.id,
                        name = doc.getString("name").orEmpty(),//.orEmpty() para conv null a vacio..
                        description = doc.getString("description").orEmpty(),
                        price = doc.getDouble("price") ?: 0.0,
                        currency = doc.getString("currency").orEmpty(),
                        stock = doc.getLong("stock")?.toInt()
                            ?: 0,//Conv a int porque es un numero entero.
                        imageUrl = doc.getString("imageUrl").orEmpty(),
                        categoryId = doc.getString("categoryId").orEmpty(),
                        storeId = doc.getString("storeId").orEmpty(),
                        attributes =
                            doc.get("attributes") as Map<String, String> ?: emptyMap(),
                        // Significa que si no hay atributos, enviamos un mapa vacio.
                        storagePath = doc.getString("storagePath").orEmpty(),
                        uploadedAt = doc.getLong("uploadedAt") ?: 0L
                    )
                }
                trySend(list)
                // Si hay datos en la consulta, enviamos la lista de productos a la fun callbackFlow para que se actualice el Flow.
            }
//            Ahora cerramos el Flow con el listener, para evitar leaks o perdidas de memoria:
            awaitClose {
                registration.remove()
            }


        }

    //    Creamos otra fun suspend para obtener un producto especifico segun su id:
    override suspend fun getProductById(productId: String): Result<Product?> =
//        runCatching ejecuta el bloque que tenga entre {}
        // y si ocurre un error lo captura y devuelve un Result con el resultado o excepcion automationicamente:
        runCatching {
            //Validamos que el id no esta vaciuo:
            if (productId.isBlank()) {
                throw IllegalArgumentException("El id del producto no puede estar vacio")
            }
            //Hacemos una consulta a la BBDD de FireStore, para obtener el producto a traves de un documento.
            // Creamos una var que almacena el resultado de la consulta a la BBDD de FireStore,:
            val snapshot =
                productsRef()
                    .document(productId)
                    .get() //get() nos permite obtener los datos de la consulta a la BBDD Firestore una vez
                    .await() // Esperamos a que se complete la tarea de registro en Firebase sin bloquear el hilo principal de la aplicacion.)

//            Condicion si el doc exoiste.
//            Si no existe el doc, retornamos null y salimos de la fun:
            if (!snapshot.exists()) {
                return@runCatching null //Si el doc no existe, retornamos null y salimos de la fun.
            }

 //         Si el doc existe, lo convertimos a un objeto Product:
            Product(
                id = snapshot.id,
                name = snapshot.getString("name").orEmpty(),// usamos .orEmpty() porque puede ser null.
                description = snapshot.getString("description").orEmpty(),
                price = snapshot.getDouble("price") ?: 0.0,
                currency = snapshot.getString("currency").orEmpty(),
                stock = snapshot.getLong("stock")?.toInt() ?: 0,
                imageUrl = snapshot.getString("imageUrl").orEmpty(),
                categoryId = snapshot.getString("categoryId").orEmpty(),
                storeId = snapshot.getString("storeId").orEmpty(),
                attributes =
                    snapshot.get("attributes") as? Map<String, String> ?: emptyMap(),
                storagePath = snapshot.getString("storagePath").orEmpty(),
                uploadedAt = snapshot.getLong("uploadedAt") ?: 0L
            )

        }

// Otra fun para actualizar, o sea modificar, un producto existente, pasando como parametro el producto a actualizar:
    override suspend fun updateProduct(product: Product): Result<Unit> =
        runCatching {
            //Validamos que el id no esta vacio:
            if (product.id.isBlank()) {
                throw IllegalArgumentException("El id del producto no puede estar vacio")
            }
            //Limpiamos los espacios en blanco del nombre y descripcion del producto:
            val nameTrimmed = product.name.trim()
            val descriptionTrimmed = product.description.trim()

            //Validamos que los 2 campos del producto no esten vacios:
            if (nameTrimmed.isBlank()) {
                throw IllegalArgumentException("El nombre del producto no puede estar vacio")
            }
            if (descriptionTrimmed.isBlank()) {
                throw IllegalArgumentException("La descripcion del producto no puede estar vacio")
            }

//            Creamos un mapa con los datos a actualizar, para despues enviarlos a FireStore como un update.
//            Fijarse que no todos los campos del producto se actualizan en FireStore,
//            solo los que se envian en el mapa:
            val updates = mapOf(
                "name" to nameTrimmed,
                "description" to descriptionTrimmed,
                "price" to product.price,
                "currency" to product.currency,
                "stock" to product.stock,
                "imageUrl" to product.imageUrl,
                "categoryId" to product.categoryId,
                "attributes" to product.attributes,
                "storagePath" to product.storagePath,
                "nameLower" to nameTrimmed.lowercase()
            // Para tener el nombre del producto en minuscula, para poder hacer busquedas mas rapidas.
            )
 //  Ahora enviamos los datos mapeados a FireStore, para actualizar el producto en la BBDD:
            productsRef()
                .document(product.id)
                .update(updates)
                // update() nos permite actualizar la BBDD, solo en los campos que se envien en el mapa llamado updates.
                .await() // Esperamos a que se complete la tarea de registro en Firebase sin bloquear el hilo principal de la aplicacion.

            Unit // Unit significa que si no hay error en la creacion del producto, no devuelve datos.

        }

//    Creamos otra fun para eliminar un producto segun su id:
    override suspend fun deleteProduct(productId: String): Result<Unit> =
        runCatching {
            //Validamos que el id no esta vacio:
            if (productId.isBlank()) {
                throw IllegalArgumentException("El id del producto no puede estar vacio")
            }

            //Si el id no esta vacio, hacemos una ref a la coleccion de productos en Firestore,
            // para eliminar el producto con el id que se recibe como parametro:
            productsRef()
                .document(productId)
                .delete() //delete() nos permite eliminar un documento de la coleccion de productos en Firestore.
                .await() // Esperamos a que se complete la tarea de registro en Firebase sin bloquear el hilo principal de la aplicacion.

            Unit // Unit significa que si no hay error en la creacion del producto, no devuelve datos.
        }

    //    Finalmente una fun que permita actualizar el stock de un producto especifico en la BBDD de Firestore,.
    //    Es mejor que sea aparte del updateProduct porque solo se actualiza el stock,:
    override suspend fun updateProductsStock(productId: String, newStock: Int): Result<Unit> =
        runCatching {
            //Validamos que el id no esta vacio:
            if (productId.isBlank()) {
                throw IllegalArgumentException("El id del producto no puede estar vacio")
            }
            //Validamos que el stock no sea negativo:
            if (newStock < 0) {
                throw IllegalArgumentException("El stock del producto no puede ser negativo")
            }
            //Si el id y el stock no estan vacios, hacemos una ref a la coleccion de productos en Firestore,
            // para actualizar el stock del producto con el id que se recibe como parametro
            productsRef()
                .document(productId)
                .update("stock", newStock)
                //update() nos permite actualizar la BBDD, solo en el campo "stock" que se recibe como parametro aca.
                .await()// Esperamos a que se complete la tarea de registro en Firebase sin bloquear el hilo principal de la aplicacion.

            Unit // Unit significa que si no hay error en la creacion del producto, no devuelve datos.
        }



}
