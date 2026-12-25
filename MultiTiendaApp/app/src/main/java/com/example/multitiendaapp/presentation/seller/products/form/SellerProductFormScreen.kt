package com.example.multitiendaapp.presentation.seller.products.form

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.BedroomParent
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardDefaults.elevatedCardColors
import androidx.compose.material3.CheckboxDefaults.colors
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage

//Pantalla para crear o editar un producto registrado existente, en la BBDD de Firestore.
//Para eso observamos el data class Product.kt para ver que campos tiene y asi poder hacer el formulario para crear o modificar.
// Campos: imagen, nombre, descripcion, precio, stock, etc. segun el caso,
// en la BBDD de Firestore.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerProductFormScreen(
    viewModel: SellerProductFormViewModel
) {
//    Luego observamos el estado del viewmodel, SellerProductFormViewModel mediante la var SellerProductFormUiState.
    //    Para eso creamos una var uiState que almacene el estado del viewmodel: SellerProductFormViewModel:
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

//    Ahora seleccionamos imagen desde la galeria de imagenes del dispositivo:
//    Usamos el objeto Launcher que permite abrir algo externo a la app, por ej una galeria de imagenes, la camara, etc,
//    se usa Launcher.
//    Usamos rememberLauncherForActivityResult para obtener el resultado de la seleccion de imagen de la galeria:
    val imagePickerLauncher = rememberLauncherForActivityResult(
//        Un contrato define la accion a realizar, en este caso la seleccion de imagen de la galeria: Podria haber sido abrir la camara tb.
        //Aca definimos la accion a realizar, en este caso la seleccion de imagen de la galeria de forma segura con un callback:
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            viewModel.onEvent(SellerProductFormEvent.OnImageSelected(uri))
        } //Aca definimos el callback que se ejecutara cuando termine la seleccion de imagen de la galeria.
        // O sea llamamos a la fun onImageSelected() de la viewmodel SellerProductFormViewModel()
    )

//    Creamos una var context para obtener el contexto de la app y asi poder mostrar un mensaje Toast en pantalla:
    val context = LocalContext.current

//    Ahora usamos un LaunchedEffect para generar mensajes Toast en pantalla,
//    segun el efecto colateral del viewmodel SellerProductFormViewModel(),
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SellerProductFormEffect.ShowMessage -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

//    Para poner el precio debemos usar un estado temporal para el precio:
    var price by remember { mutableStateOf("") }
    // Aca creamos una var price que almacene el precio del producto.
    // Se hace como String y no Double, porque los campos de texto funcionan con String,
    // para evitar errores al momento de convertirlo a Double.

//    Generamos otra var para el stock:
    var stock by remember { mutableStateOf("") }
    // Aca creamos una var stock que almacene el stock del producto.
    // Se hace como String y no Int, porque los campos de texto funcionan con String,
    // para evitar errores al momento de convertirlo a Int.

//    Generamos otrea var de tipo val para los atributos:
//    Esta var sera una lista mutable de pares de valores, que representaran los atributos del producto.
//    Por ej. Pair("color", "rojo"), Pair("ram", "16gb"), Pair("marca", "hp"), etc.
//    El remember es para que la lista no se elimine al girar la pantalla.
    val attributes = remember { mutableStateListOf<Pair<String, String>>() }


//    Creamos un Scaffold que es el contenedor visual de la pantalla SellerProductFormScreen():
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Crear o editar producto") },
                navigationIcon = {
                    IconButton(onClick = {
                        //navController.popBackStack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Default.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                }
            )

        }
    )
    { paddingValues ->
//        Padding seguro para que el contenido no sea tapado por el TopAppBar:
//        Aca pintamos el contenido de la pantalla SellerProductFormScreen():
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()) //Aca hacemos que el contenido sea scrollable
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
            // O sea que el contenido tenga un espacio vertical de 5dp entre cada elemento de la columna.
        )
        {
//            A continuacion agregamos los campos para cada uno de los atributos del producto, lo vemos con el data class Product.kt.

//            Ahora verificamos si existe imagen seleccionada por ende si existe la uri de la imagen seleccionada por el usuario:
            if (uiState.selectUri != null) {
//                Aca pintamos la imagen seleccionada por el usuario, dentro de un Box:
                Box(
                    modifier = Modifier
                        .fillMaxWidth() //Aca hacemos que el ancho del Box sea el ancho del padre
                        .height(280.dp) //Aca hacemos que la altura del Box sea 280dp
                        .clip(RoundedCornerShape(16.dp)) //Aca hacemos que el Box sea redondeado con 16dp de radio.
                        .background(
                            color = Color.LightGray
                        )//Aca hacemos que el fondo del Box sea un color de gris claro.
                ) {
//                    Aca pintamos la imagen seleccionada por el usuario, dentro del Box.
                    //AsyncImage es una composable de la libreria coil, que permite mostrar una imagen desde una url de Firebase Storage
                    // o bien locales:
                    AsyncImage(
                        model = uiState.selectUri, // Aca le pasamos la uri de la imagen seleccionada por el usuario.
                        contentDescription = "Imagen seleccionada por el usuario",
                        modifier = Modifier
                            .fillMaxSize(), //Aca hacemos que la imagen sea del tamaño total del Box.
                        contentScale = ContentScale.Fit
                        //Aca hacemos que la imagen se ajuste en proporcion al tamaño del Box.


                    )

                }

//                Creamos un boton con borde para acciones secundarias, en este caso para borrar la imagen seleccionada por el usuario:
                OutlinedButton(
                    onClick = {
                        viewModel.onEvent(SellerProductFormEvent.OnClearSelection)
                    },
                    modifier = Modifier
                        .fillMaxWidth() //Aca hacemos que el ancho del boton sea el ancho del padre
                )
                {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Borrar imagen"
                    )

                    //Espacio entre el icono y el texto:
                    Spacer(modifier = Modifier.size(8.dp))

                    //Texto sobre el boton:
                    Text(text = "Borrar imagen")

                }
            } // Aca cerramos el if que verifica si existe imagen seleccionada por el usuario.
            else {
//                Aca pintamos la imagen por defecto, si no existe imagen seleccionada por el usuario:
                Box(
                    modifier = Modifier
                        .fillMaxWidth() //Aca hacemos que el ancho del Box sea el ancho del padre
                        .height(280.dp) //Aca hacemos que la altura del Box sea
                        .clip(RoundedCornerShape(16.dp)) //Aca hacemos que el Box sea redondeado con 16dp de radio.
                        .background(Color(0xFFEAEAEA)), //Aca hacemos que el fondo del Box sea un color de gris claro.
                    contentAlignment = Alignment.Center // Aca hacemos que el contenido del Box sea centrado.
                )
                {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                        // Aca hacemos que el contenido del Box sea centrado horizontalmente.
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = "Imagen por defecto",
                            modifier = Modifier.size(64.dp)
                        )
                        //Espacio vertical entre el icono y el texto:
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(text = "Selecciona una imagen")

                    }


                }

            } // Aca cerramos el else que verifica si existe imagen seleccionada por el usuario.

            //Espacio vertical entre el contenido de la imagen y el resto del formulario:
            Spacer(modifier = Modifier.height(5.dp))

//            Creamos un boton para seleccionar una imagen desde la galeria de imagenes del dispositivo:
            Button(
                onClick = {
                    //USamos el Launcher para abrir la galeria de imagenes del dispositivo y seleccionar una imagen:
                    imagePickerLauncher.launch("image/*")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
//                Creamos un icono para el boton de seleccion de imagen:
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Seleccionar imagen"
                )

                Spacer(modifier = Modifier.size(8.dp))

                //Texto sobre el boton:
                // Si no existe imagen seleccionada por el usuario, cambiamos el texto a "Seleccionar imagen",
                // Si ya existe imagen seleccionada por el usuario, cambiamos el texto a "Cambiar imagen",
                Text(
                    text =
                        if (uiState.selectUri == null)
                            "Seleccionar imagen"
                        else
                            "Cambiar imagen"
                )
            }

//            CAMPOS DE TEXTO PARA CREAR O EDITAR LAS CARACTERISTICAS DE UN PRODUCTO:
//            Creamos un campo de texto para poner:

//          Nombre del producto:
            OutlinedTextField(
                value = "", //Aca ponemos el valor actual del campo de texto, en este caso vacio.
                onValueChange = {}, //Aca ponemos la accion a realizar cuando el usuario cambie el valor del campo de texto.
                modifier = Modifier
                    .fillMaxWidth(), //Aca hacemos que el ancho del campo de texto sea el ancho del padre.
                label = { Text(text = "Nombre del producto") }, //Aca ponemos el texto que se mostrara en el campo de texto.
                placeholder = { Text(text = "Ingresa el nombre del producto") },
                //Aca ponemos el texto que se mostrara en el campo de texto cuando el usuario no haya escrito nada.
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Inventory2, //Aca ponemos el icono que se mostrara en el campo de texto.
                        contentDescription = "Icono del producto" //Aca ponemos el texto que se mostrara en el icono.
                    )
                },
                singleLine = true, //Aca hacemos que el campo de texto tenga una sola linea.
//                Teclado virtual que se mostrara en el dispositivo:
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Next, //Aca hacemos que el teclado del dispositivo se mueva a la siguiente linea.
                    capitalization = KeyboardCapitalization.Words //Aca hacemos que cada palabra empiece con mayuscula.
                )
            )

//          Descripcion del producto:
            OutlinedTextField(
                value = "",
                onValueChange = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(120.dp), // Aca hacemos que el campo de texto tenga una altura minima de 120dp.
                label = { Text(text = "Descripcion del producto") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = "Icono de descripcion"
                    )
                },
                placeholder = { Text(text = "Ingresa la descripcion del producto") },
                minLines = 4, //Aca hacemos que el campo de texto tenga un minimo de 4 lineas.
                maxLines = 6, //Aca hacemos que el campo de texto tenga un maximo de 6 lineas.
//                Config teclado:
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences, //Aca hacemos que cada oracion empiece con mayuscula.
                    imeAction = ImeAction.Next //Aca hacemos que el teclado del dispositivo se mueva a la siguiente linea.
                )
            )

//         Un cambio: Aca pondremos el componenete desplegable para seleccionar la categoria del producto:
            SellerCategoryDropdown(
                categories = uiState.categories, // Aca ponemos las categorias del producto, obtenidas desde Firestore, por el viewmodel SellerProductFormViewModel().
                selectedCategoryId = uiState.selectedCategoryId, //Aca va el id de la categoria seleccionada por el usuario. Permite ver que categoria esta seleccionada.
                enabled = !uiState.categoriesLoading, //Aca ponemos si el componente desplegable esta habilitado o no.
                // Si se esta cargando la lista de categorias, en el componente desplegable no se puede seleccionar ninguna categoria y viceversa.
                onSelect = { category ->
                    //Aca ponemos la accion a realizar cuando el usuario seleccione una categoria de la lista,
                    // en este caso llamamos a la fun onCategorySelected() del viewmodel SellerProductFormViewModel(),
                    // que recibe el id de la categoria seleccionada por el usuario y lo pasa como parametro
                    // para llamar a la fun onCategorySelected() del viewmodel SellerProductFormViewModel(), que actualiza el estado del viewmodel SellerProductFormViewModel():
                    viewModel.onEvent(
                        SellerProductFormEvent.OnCategorySelected(category.id))
                }
            )


//         Precio del producto:
            OutlinedTextField(
                value = price,
                onValueChange = {
                    //it es el valor actual del campo de texto. Que es el precio del producto.
//                    Con esto hacemos que el usuario solo pueda agregar numeros del 0 al 9, ademas 1 punto maximo,
                    //ademas 1 numero maximo despues del punto. Sin simbolos extraños:
                    if (it.matches(Regex("^\\d*\\.?\\d*$"))) {
                        price = it //Si se cumple la condicion, actualizamos el valor del precio.
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = "Precio del producto") },
                singleLine = true,
                //Ahora ponemos el icono que se mostrara en el campo de texto.
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Sell, //Aca ponemos el icono que se mostrara en el campo de texto.
                        contentDescription = "Icono del precio"
                    )
                },
//                Ahora ponemos el texto que se mostrara antes del campo de texto.
                prefix = {
                    Text(text = "USD") //Con prefix podemos agregar un texto antes del campo de texto, en este caso USD.
                },
                placeholder = { Text(text = "Ej. 30.90") }, //Aca ponemos el texto que se mostrara en el campo de texto cuando el usuario no haya escrito nada.
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal, //Aca hacemos que el teclado del dispositivo solo permita numeros decimales.
                    imeAction = ImeAction.Next //Aca hacemos que el teclado del dispositivo se mueva a la siguiente linea.

                )
            )

//          Sstock del producto:
            OutlinedTextField(
                value = stock,
                onValueChange = {
                    //it es el valor actual del campo de texto. Que es el stock del producto.
                    //Con esto hacemos que el usuario solo pueda agregar numeros enteros
                    if (it.matches(Regex("^\\d*$"))) {
                        stock = it //Si se cumple la condicion, actualizamos el valor del stock.
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text(text = "Stock del producto") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.BedroomParent, //Aca ponemos el icono de inventario que se mostrara en el campo de texto.
                        contentDescription = "Icono del stock" //Aca ponemos el texto que se mostrara en el icono.
                    )
                },
                placeholder = { Text(text = "Ej. 10") }, //Aca ponemos el texto que se mostrara en el campo de texto cuando el usuario no haya escrito nada.
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number, //Aca hacemos que el teclado del dispositivo solo permita numeros enteros.
                    imeAction = ImeAction.Next // Aca hacemos que el teclado del dispositivo se mueva a la siguiente linea.
                )

            )

//           Atributos o caracteristicas del producto, que podran ser cualquier cosa, por ej color, tamaño, etc.
//           Primero con la caracteristica o atribute.first:
//            Lo hacemos con una tarjeta elevada para agrupar los atributos del producto:
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth(),
                colors = elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    //Aca hacemos que la tarjeta tenga un color de superficie
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                        //Aca hacemos que la fila se alinee verticalmente al centro,
                        // en este caso el icono y el texto de la fila que se mostrara en la tarjeta.
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Checklist,
                            contentDescription = "Icono de lista de caracteristicas"
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "Caracteristicas del producto",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

//                    Fuera del Row creamos otro texto con el titulo de los atributos del producto:
                    Text(
                        text = "Agregar los detalles que describen tu producto",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

//                    Entonces ahora generamos la lista de atributos del producto, que sera una lista de pares de valores,
                    //    que representaran los atributos del producto. Por eso usamos la var attributes.
                    //    Entonces recorremos la lista de atributos con un forEachIndexed,
                    //    En que index es el indice om posicion del atributo en la lista y
                    //    el value attributes es el valor del atributo como par de valores: Pair("color", "rojo"),.
                    //    first sera la caracteristica del atributo:" Color"
                    //    y second sera el valor de la caracteristica del atributo, "Rojo"
                    //    por ej color rojo, tamaño grande, etc.:
                    attributes.forEachIndexed { index, attribute ->
//                        Creamos una fila para cada atributo del producto :
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
//                            Creamos un campo de texto solo para la caracteristica o first, no para su valor:
                            OutlinedTextField(
                                value = attribute.first,
                                onValueChange = { newName ->
//                         Por ej: atribute[0] = Pair("color", "rojo"),
//                                 atribute[0] = Pair("color principal", "rojo"),
                                    //la idea es que si el usuario quiere cambiar solo first debemos crear
//                                    otro pair que reemplace al anterior:
                                    attributes[index] = Pair(newName, attribute.second)
                                },
                                modifier = Modifier.weight(1f), //Aca hacemos que el campo de texto ocupe la mitad del espacio disponible.
                                label = { Text(text = "Caracteristica") },
                                placeholder = { Text(text = "Ej. Color") },
                                singleLine = true
                            )

//                            Ahora creamos otro campo de texto para el detalle o valor del atributo:
//                            O sea atribute.second:
                            //    el color rojo, el tamaño grande, etc.
                            OutlinedTextField(
                                value = attribute.second,
                                onValueChange = { newDetail ->
//                                    La idea es que si el usuario quiere cambiar solo second debemos crear
//                                    otro pair que reemplace al anterior:
//                         Por ej: atribute[0] = Pair("color", "rojo"),
//                                 atribute[0] = Pair("color", "azul"),
                                    attributes[index] = Pair(attribute.first, newDetail)
                                },
                                modifier = Modifier.weight(1f), //Aca hacemos que el campo de texto ocupe la otra mitad del espacio disponible.
                                label = { Text(text = "Detalle") },
                                placeholder = { Text(text = "Ej. Rojo") },
                                singleLine = true //Aca hacemos que el campo de texto tenga una sola linea.
                            )

//                            Creamos un boton de icono para eliminar el atributo o caract del producto:
                            IconButton(onClick = {
                                attributes.removeAt(index)
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Eliminar atributo",
                                    tint = MaterialTheme.colorScheme.error
                                )

                            }

//                            Creamos un nuevo boton para agregar otro atributo o caracteristica del producto:
                            OutlinedButton(
                                onClick = {
                                    // Si el usuario quiere agregar otro atributo o caracteristica del producto,
                                    // debemos crear otro pair vacio:
                                    attributes.add(Pair("", ""))
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
//                                Aca hacemos que el boton de agregar atributo, tenga un icono y un texto:
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Icono agregar atributo"
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Text(text = "Agregar atributo")
                            }
                        }
                    }

                }
            } // Aca cerramos el ElevatedCard.
        }
    }
}
