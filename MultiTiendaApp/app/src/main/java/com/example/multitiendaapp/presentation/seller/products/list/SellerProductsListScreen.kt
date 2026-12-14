package com.example.multitiendaapp.presentation.seller.products.list

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable

//Pantalla para mostrar el listado de productos registrados de una tienda en particular de un vendedor.

@Composable
fun SellerProductsListScreen(
    onGoToForm: () -> Unit // Callback para navegar a la pantalla del formulario para crear o editar un producto,
// este callback esta definido en SellerRootScreen().
) {
//    Creamos un Scaffold que es
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                onGoToForm() // Navegamos a la pantalla del formulario para crear o editar un producto
            }) {
//                Agregamos un icono al boton flotante:
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Crear nuevo producto"
                )
            }
        }


    ) {paddingValues ->


    }

}