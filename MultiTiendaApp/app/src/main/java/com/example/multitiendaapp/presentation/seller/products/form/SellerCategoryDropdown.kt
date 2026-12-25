package com.example.multitiendaapp.presentation.seller.products.form

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.multitiendaapp.core.model.Category

//Este componente composable, se encargara de la logica de la lista desplegable de categorias,
// en la pantalla del formulario para crear o editar un producto, en SellerProductFormScreen().
// Lo hacermos aparte para que sea mas facil de leer y de mantener el codigo,:

//Creamos la fun que desplegara la lista desplegable de categorias,
// Esta fun tendra como parametro la lista de categorias, que sera una lista de elementos de tipo Category,
//    o sea que cada elemento tendra: id, nombre e id de la tienda a la que pertenece esa categoria.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerCategoryDropdown(
    categories: List<Category>, // Aca recibimos la lista de categorias.
    selectedCategoryId: String, // Aca recibimos el id de la categoria seleccionada por el usuario.
    enabled: Boolean = true, // Aca recibimos el estado del componente DropdownMenu, si esta habilitado o no,
    // segun el estado del usuario o componenete.
    onSelect: (Category) -> Unit // Aca recibimos la funcion o Callback que se ejecutara cuando el usuario seleccione una categoria de la lista.
//O sea al seleccionar una categoria de la lista, se ejecutara la fun onSelect() y se le pasara como parametro la categoria seleccionada,
// entonces recibimos el objeto Category() completo.
) {
//    Creamos una var que almacenara el estado del componente DropdownMenu, si esta desplegado (true) o recogido (false).
    var expandedCategory by remember { mutableStateOf(false) }

//    Creamos otra var que almacenara el nombre de la categoria seleccionada por el usuario. Segun su id la buscaremos en la BBDD.
//    Si es encontrada mostraremos su nombre. Si no existe mostraremos un String vacio.
//    firstorNull: Que nos muestre el primer elemento encontrado o null si no existe:
    val selectedCategoryName: String =
        categories.firstOrNull { it.id == selectedCategoryId }?.name ?: ""

//    Ahora creamos el contenedor especial de Jetpack Compose llamado ExposedDropdownMenuBox,
//    que muestra el campo de texto y el menu desplegable con las opciones de categoria de la lista: ExposedDropdownMenu.
    ExposedDropdownMenuBox(
        expanded = expandedCategory, // Aca ponemos el estado del componente DropdownMenu, si esta desplegado (true) o recogido (false).
        onExpandedChange = {
            //Este es un callback que se ejecutara cuando el usuario pulse en el campo de texto, para que se abra o cierre el menu desplegable.
            if (enabled) expandedCategory =
                !expandedCategory // Si esta habilitado el componente, cambiamos el estado del componente DropdownMenu.
        }
    ) {
//        Aca creamos el campo de texto que se mostrara en la pantalla, que al presionarlo se mostrara el menu desplegable con las opciones de categoria de la lista:
        //y luego abajo del campo de este texto el menu desplegable con las opciones de categoria de la lista:ExposedDropdownMenu.
        OutlinedTextField(
            value = selectedCategoryName, // Aca ponemos el nombre de la categoria seleccionada por el usuario.
            onValueChange = {}, // Aca ponemos la accion a realizar cuando el usuario cambie el valor del campo de texto,
            // se deja vacio porque no queremos que el usuario pueda cambiar el nombre de la categoria manualmente sino que se selecciona de la lista.
            modifier = Modifier
                .fillMaxWidth() // Aca ponemos que use todos los espacios disponibles en el ancho del campo de texto.
                //A continuacion ponemos menuAnchor que es el menu ancla, que es el menu que se mostrara debajo del campo de texto.
                .menuAnchor(
                    type = ExposedDropdownMenuAnchorType.PrimaryEditable, // Aca ponemos el tipo de menu ancla, en este caso el menu ancla es el campo de texto.
                    enabled = true // Aca ponemos el estado del menu ancla, si esta habilitado o no, segun el estado del usuario o componenete.
                ),
            enabled = enabled, // Aca ponemos que el usuario pueda o no usar el campo de texto, en este caso si esta habilitado.
            readOnly = true, // Aca ponemos que el usuario no pueda editar el campo de texto, en este caso si esta habilitado.
            label = { Text(text = "Categoria") }, // Aca ponemos el texto que se mostrara en el campo de texto.
            trailingIcon = { // Aca ponemos el icono de flecha, que se mostrara en el campo de texto.
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expandedCategory
                    // Aca ponemos una flecha segun el estado del componente DropdownMenu,
                    // si esta desplegado (true) la flecha se apunta hacia arriba,
                    // si no esta desplegado (false) la flecha se apunta hacia abajo.
                )
            }
        ) // Aca cerramos el OutlinedTextField.

//        Ahora creamos el menu desplegable con las opciones de categoria de la lista:
        ExposedDropdownMenu(
            expanded = expandedCategory, // Aca ponemos el estado del componente DropdownMenu, si esta desplegado (true) o recogido (false).
            // Lo cual depende del valor de la var expandedCategory.
            onDismissRequest = { expandedCategory = false }
            // Aca ponemos la accion a realizar cuando el usuario presione fuera del menu desplegable o bien retroceder en el teclado.
            //Como esta en false, si el usuario presione fuera del menu desplegable o bien retroceder en el teclado, se cerrara el menu desplegable.
        ) {
//            Ahora recorremos todas las categorias de la lista y creamos un DropdownMenuItem para cada una de ellas:
            categories.forEach { category ->
                DropdownMenuItem(
                    text = { Text(text = category.name) },
                    onClick = {
                        onSelect(category) // Aca ponemos la accion a realizar cuando el usuario seleccione una categoria de la lista,
                        //En este caso llamamos a la fun o Callback, onSelect() y le pasamos como parametro la categoria seleccionada.
                        expandedCategory =
                            false // Aca ponemos que el menu desplegable se cierre cuando el usuario ya seleccionó una categoria de la lista.
                    }
                )
            }

        }

    }
}

