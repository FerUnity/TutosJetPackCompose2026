package com.example.multitiendaapp.core.model

//Un data class es una clase que solo contiene datos y no tiene logica de negocio,
// se compone de solo datos de tipo val o var que representan las propiedades del objeto llamado Product.
data class Product(
    val id: String = "", // Campo para el ID unico del producto
    val name: String = "", // Campo para el nombre del producto
    val description: String = "", // Campo para la descripcion del producto,
    val price: Double = 0.0, // Campo para el precio del producto,
    val currency: String = "USD", // Campo para la moneda del precio del producto,
    val stock: Int = 0, // Campo para la cantidad de stock disponible del producto,
    val imageUrl: String = "", // Campo para la URL de la imagen del producto, que podra ser una imagen de internet o local,
//    en este caso estara almacenada en Firebase Firestore,
    val categoryId: String = "", // Campo para el ID de la categoria a la que pertenece el producto, por ej monitores, teclados, etc.
    val storeId: String = "", // Campo para el ID de la tienda a la que pertenece el producto, por ej tienda1, tienda2, etc.
    val attributes: Map<String, String> = emptyMap(), // Campo para los atributos del producto, que podran ser cualquier cosa,
//permite agregar caracteristicas personalizadas del producto, por ej color, tamaño, etc.
// Se usa Map porque almacena pares de valores, como clave-valor, ej Nombre atributo, valor del atributo.
// Por ej si el producto fuera un Laptop, podria tener atributos como (color, plata), (ram,1TB), (ssd, 512) etc..
    val storagePath: String = "" ,// Campo para la ruta interna de almacenamiento del producto en Firebase, llamado Firebase Storage,
    val uploadedAt: Long = 0L // Campo para la fecha y hora en milisegundos en la que se creo y subio el producto a Firebase,
)