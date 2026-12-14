package com.example.multitiendaapp.presentation.seller.products.form

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

//Esta viewmodel se encargara de la logica de negocio de la pantalla del formulario para crear o editar un producto,
// o sea de la pantalla SellerProductFormScreen().
// En rigor operar la logica para obtener una imagen desde una url de Firebase Storage y cargarla en la pantalla de la app:

//Creamos un data class donde se guardaran los estados visuales de la pantalla del formulario para crear o editar un producto,
// para ir recomponeindola en caso de que el usuario haga cambios en los campos de texto:
data class SellerProductFormUiState(
    val selectUri: Uri? = null // Es la ruta de la img seleccionada. Puede ser nula porque inicialmente no hay imagen en la BBDD
)

//Creamos una sealde interface para los eventos del usuario que se realicen en la pantalla del formulario para crear o editar un producto:
sealed interface SellerProductFormEvent {
    //    Creamos el evento cuando el usuario selecciona una imagen de la galeria:
    data class OnImageSelected(val uri: Uri?) : SellerProductFormEvent

    //    Creamos el evento para limpiar la imagen seleccionada,
    //    por ej cuando el usuario necesita cambiar la imagen seleccionada por otra nueva que le gusto mas.
    //    Entonces habra un boton para eso que llamara a esta fun:
    data object OnClearSelection : SellerProductFormEvent

}

//Creamos otra sealed interface para los efectos colaterales del formulario para crear o editar un producto:
sealed interface SellerProductFormEffect {
    //    Creamos un efecto para mostrar un mensaje en pantalla,
    //    cuando por ej el usuario presione en el boton de crear un nuevo producto, u otra accion que genere un mensaje,
    data class ShowMessage(val message: String) : SellerProductFormEffect
}

//Aca heredamos de ViewModel para sobrevivir a la rotacion de la pantalla, u otras acciones que pueda hacer el usuario,
class SellerProductFormViewModel : ViewModel() {
    //    Estado interno de la vista de la pantalla del formulario para crear o editar un producto, solo editable desde este viewmodel:
    private val _uiState = MutableStateFlow(SellerProductFormUiState())

    //    Ahora creamos el estado publico de solo lectura, de la vista de la pantalla del formulario para crear o editar un producto,
//    para mostrar la informacion en la pantalla SellerProductFormScreen():
    val uiState: StateFlow<SellerProductFormUiState> = _uiState.asStateFlow()

    //    Ahora creamos los estados internos de los efectos colaterales del formulario para crear o editar un producto:
    private val _effect = MutableSharedFlow<SellerProductFormEffect>()

    //    Ahora creamos el estado publico de solo lectura de los efectos colaterales del formulario para crear o editar un producto:
    val effect: SharedFlow<SellerProductFormEffect> = _effect.asSharedFlow()

    //    Finalmente creamos la fun central de eventos,
//    que recibe los eventos del usuario que se realicen en la pantalla del formulario para crear o editar un producto:
    fun onEvent(e: SellerProductFormEvent) {
        when (e) {
//            Primero evaluamos si el evento es el de seleccion de imagen de la galeria:
            // Entonces llamamos a la fun que maneja la seleccion de imagen de la galeria,
            // en que recibe la uri de la imagen seleccionada por el usuario:
            is SellerProductFormEvent.OnImageSelected -> {
                onImageSelected(e.uri)
            }

//            Luego evaluamos si el evento es el de limpiar la imagen seleccionada por el usuario.
//            Entonces llamamos a la fun que maneja la limpieza de la imagen seleccionada por el usuario:
            is SellerProductFormEvent.OnClearSelection -> {
                onClearSelectedImage()
            }
        }
    }


    //    Creamos una fun para manejar la seleccion de imagen de la galeria, por el usuario.
//    Como parametro recibe la ruta de la imagen seleccionada por el usuario, que puede ser nula:
    private fun onImageSelected(uri: Uri?) {
//   Verificamos que la uri sea nula, por ej si el usuario cancelo la seleccion de imagen:
        if (uri == null) {
//        Lanzamos una corrutina para mostrar un mensaje en pantalla:
            viewModelScope.launch {
                _effect.emit(
                    SellerProductFormEffect.ShowMessage("No has seleccionado ninguna imagen o bien fue cancelada")
                )
            }
            return // Salimos de la fun para que no se ejecute el resto del codigo.
        }

//        Ahora si es que si existe la uri entonces actualizamos el estado interno de la vista de la pantalla del formulario para crear o editar un producto:
        _uiState.update { current ->
//            Aca hacemos una copia del estado interno de la vista de la pantalla del formulario para crear o editar un producto,
            //para poder actualizarlo con la nueva uri seleccionada por el usuario:
            current.copy(
                selectUri = uri // usamos como valor la uri seleccionada por el usuario, que se paso como parametro a la fun.
//            Gracias coil, nos permitira hacer una previsualizacion de la imagen seleccionada por el usuario,
                //para luego poder guardarla en la BBDD de Firestore Storage y luego mostrarla en la app.
            )

        }
    }

    //    Creamos otra fun para borrar la imagen seleccionada por el usuario:
    private fun onClearSelectedImage() {
//        Actualizamos el estado interno de la vista de la pantalla del formulario para crear o editar un producto:
//        Aca hacemos una copia del estado interno de la vista de la pantalla del formulario para crear o editar un producto,
        _uiState.update { current ->
            current.copy(
                selectUri = null // Indicamos al estado que el usuario elimno la imagen de la galeria seleccionada por el usuario.
            )
        }
//    Luego lanzamos una corrutina para mostrar un mensaje en pantalla:
        viewModelScope.launch {
            _effect.emit(
                SellerProductFormEffect.ShowMessage("Imagen eliminada de la seleccion")
            )
        }

    }


}

