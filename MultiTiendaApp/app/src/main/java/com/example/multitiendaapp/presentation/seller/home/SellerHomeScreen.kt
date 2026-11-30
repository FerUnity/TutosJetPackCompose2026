package com.example.multitiendaapp.presentation.seller.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.multitiendaapp.navigation.AppRoute
import com.example.multitiendaapp.presentation.app.AppEffect
import com.example.multitiendaapp.presentation.app.AppViewModel

// Vista de la pantalla de inicio del vendedor, luego de Registrarse o Iniciar sesion:
@Composable
fun SellerHomeScreen(
    navController: NavController,
    viewModel: AppViewModel
) {
//    Creamos un LaunchedEffect que se ejecutara una sola vez.
    //    Lo que hara este efecto es que cuando se inicie la App navegara hacia la pantalla de login cuando el usuario no este logueado,
    //    o bien cuando el usuario este logueado y presione el boton de cerrar sesion:
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                AppEffect.NavigateToLogin ->
//                    Para navegar a la pantalla de login, usamos el navController:
                    navController.navigate(AppRoute.Login.route) {
                        popUpTo(0) //Para limpiar el back stack, para que no se pueda volver a la pantalla de login
                    }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    )
    {
//        Creamos un boton para cerrar sesion:
        Button(
            onClick = {
                viewModel.logout()
            }
        ) {
            Text(
                text = "Cerrar sesion",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
