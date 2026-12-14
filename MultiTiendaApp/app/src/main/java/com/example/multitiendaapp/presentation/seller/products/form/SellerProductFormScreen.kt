package com.example.multitiendaapp.presentation.seller.products.form

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddToQueue
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage

//Pantalla para crear o editar un producto registrado
// existente, seleccionar imagen, nombre, descripcion, precio, stock, segun el caso,
// en la BBDD de Firestore.
//
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerProductFormScreen(
    viewModel: SellerProductFormViewModel = hiltViewModel() //Inyectamos la viewmodel
) {
//    Luego observamos el estado del del viewmodel, SellerProductFormViewModel mediante la var SellerProductFormUiState.
    //    Para eso creamos una var uiState que almacene el estado del viewmodel SellerProductFormViewModel:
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


        }
    }
}
