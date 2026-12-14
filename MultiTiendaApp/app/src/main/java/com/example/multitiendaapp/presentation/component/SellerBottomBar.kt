package com.example.multitiendaapp.presentation.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.multitiendaapp.navigation.AppRoute

//Este composable corresponde a la parte inferior de la pantalla, es decir, el "Bottom bar" de la app,
// que contiene los botones para navegar entre pantallas, cuando el usuario registrado es un vendedor.
@Composable
fun SellerBottomBar(
    navController: NavController,
){
    //    Creamos una var que almacene la ruta de la pantalla actual:
    val currentRoute = navController
        .currentBackStackEntryAsState()
        .value
        ?.destination
        ?.route

//    Creamos una lista de rutas (3: SellerHome, SellerCategoriesList y SellerProductList) que rep cada item del Bottom bar,
//    en que cada elemento es una pantalla de AppRoute:
    val items = listOf(
        AppRoute.SellerHome,
        AppRoute.SellerCategoriesList,
        AppRoute.SellerProductList // Nueva ruta para la pantalla que muestra la lista de productos
    )

//    Creamos el NavigationBar que es un contenedor visual del "Bottom bar":
    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,//Esta es la ruta actual que se muestra en el Bottom bar
                onClick = {
//                   Si la ruta actual es diferente a la ruta del item, entonces navegamos a la ruta del item:
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true //Guardamos el estado de la pantalla actual
                            }
                            launchSingleTop =
                                true //Evita que se creen varias instancias de la misma pantalla
                            restoreState = true //Restaura el estado de la pantalla actual
                        }
                    }
                },
//               signamos con el icono de cada boton del Bottom bar, creado en la lista de rutas items:
                icon = {
                    when (item) {
                        AppRoute.SellerHome ->
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = "Home",
                            )

                        AppRoute.SellerCategoriesList ->
                            Icon(
                                imageVector = Icons.Default.Category,
                                contentDescription = "Categories",
                            )

                        AppRoute.SellerProductList ->
                            Icon(
                                imageVector = Icons.Default.ShoppingBag,
                                contentDescription = "Productos",
                            )

                        else -> {}
                    }

                },
//                Ahora asignamos el label de cada boton, o sea el texto que se muestra en cada boton del Bottom bar:
                label = {
                    when (item) {
                        AppRoute.SellerHome -> {
                            Text(text = "Inicio")
                        }

                        AppRoute.SellerCategoriesList -> {
                            Text(text = "Categorias")
                        }

                        AppRoute.SellerProductList -> {
                            Text(text = "Productos")
                        }


                        else -> {}
                    }
                },
            )
        }
    }

}